package com.mag.enderpearlsolver;

import imgui.type.ImBoolean;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;

public class PearlSimulator {
    private static int simSteps = 200;

    // stored as [x, y, z, x, y, z, ...]
    public static float[] samples = new float[simSteps * 3];
    public static int samplesSize = 0;

    // marks the last sample as hitted
    public static boolean pearlHitted = false;

    public static ImBoolean simulateEntityCollision = new ImBoolean(true);
    public static ImBoolean simulateBlockCollision = new ImBoolean(true);

    //////////////////////
    // Simulation state //
    //////////////////////

    // avoiding Vec3 because allocating large amounts of vec3 per frame causes heap pressure
    private static double xPosition;
    private static double yPosition;
    private static double zPosition;

    private static double xDeltaMovement;
    private static double yDeltaMovement;
    private static double zDeltaMovement;

    // private static MutableBlockPos blockPosition;
    private static float yRot;
    private static float xRot;
    private static float yRotO;
    private static float xRotO;
    private static AABB bb;

    private static Level level;
    private static boolean wasTouchingWater;

    // debug diagnostics
    public static long nanoSimulationTime = 0;

    public static float[] simulatePearlThrow(
        Level level_,
        Player player,
        double xPlayerPosition, double yPlayerPosition, double zPlayerPosition,
        float xPlayerRot, float yPlayerRot,
        double xPlayerDeltaMovement, double yPlayerDeltaMovement, double zPlayerDeltaMovement,
        boolean playerIsOnGround
    ) {
        long start = System.nanoTime();

        wasTouchingWater = false;
        pearlHitted = false;
        PearlSimulator.level = level_;

        // constructor
        // this is a setpos call
        // blockpos is set here
        setPos(xPlayerPosition, yPlayerPosition + player.getEyeHeight() - 0.1F, zPlayerPosition);

        xRot = xPlayerRot;
        yRot = yPlayerRot;

        float k = -Mth.sin(yRot * (float) (Math.PI / 180.0)) * Mth.cos(xRot * (float) (Math.PI / 180.0));
        float l = -Mth.sin((xRot) * (float) (Math.PI / 180.0));
        float m = Mth.cos(yRot * (float) (Math.PI / 180.0)) * Mth.cos(xRot * (float) (Math.PI / 180.0));

        setDeltaMovement(k, l, m);
        normalizeDeltaMovement();
        scaleDeltaMovement(1.5F);

        float xz_len = Mth.sqrt(getHorizontalDistanceSqr(xDeltaMovement, yDeltaMovement, zDeltaMovement));
        xRot = (float)(Mth.atan2(xDeltaMovement, zDeltaMovement) * 180.0F / (float)Math.PI);
        yRot = (float)(Mth.atan2(yDeltaMovement, xz_len) * 180.0F / (float)Math.PI);
        xRotO = xRot;
        yRotO = yRot;

        // Vec3 playerDeltaMovement = player.getDeltaMovement();
        addDeltaMovement(xPlayerDeltaMovement, playerIsOnGround ? 0.0 : yPlayerDeltaMovement, zPlayerDeltaMovement);

        clearSamples();
        for (int i = 0; i < simSteps; i++) {

            // super tick relevant things
            // this.handleNetherPortal(); // TODO(mag): implement this in solver stage
            // this.updateInWaterStateAndDoFluidPushing(); // this is the hard one
            // if (this.getY() < -64.0) {
            //     this.outOfWorld();
            // }

            HitResult hitResult = getHitResult();
            if (hitResult.getType() != HitResult.Type.MISS) {
                pearlHitted = true;
                pushSample((float)xPosition, (float)yPosition, (float)zPosition);
                break;
            }

            // ignoring hitting for now
            double d = xPosition + xDeltaMovement;
            double e = yPosition + yDeltaMovement;
            double f = zPosition + zDeltaMovement;
            updateRotation();
            float h = wasTouchingWater ? 0.8F : 0.99F;

            scaleDeltaMovement(h);

            setDeltaMovement(xDeltaMovement, yDeltaMovement - 0.03F, zDeltaMovement);

            setPos(d, e, f);

            pushSample((float) xPosition, (float) yPosition, (float) zPosition);
        }

        long end = System.nanoTime();

        nanoSimulationTime = end - start;
        return samples;
    }

    private static HitResult getHitResult() {
        if (!simulateBlockCollision.get())
            return new BlockHitResult(true, null, null, null, false);

        ClipContext.Block block = ClipContext.Block.OUTLINE;
        Vec3 from = new Vec3(xPosition, yPosition, zPosition);
        Vec3 to = new Vec3(xPosition + xDeltaMovement, yPosition + yDeltaMovement, zPosition + zDeltaMovement);


        CollisionContext colisionContext = new EntityCollisionContext(false, yPosition, Items.AIR, fluid -> false);
        ClipContext c = new ClipContext(from, to, block, Fluid.NONE, null);
        c.collisionContext = colisionContext;

        HitResult blockHitResult = level.clip(c);
        if (blockHitResult.getType() != HitResult.Type.MISS) {
            to = blockHitResult.getLocation();
        }

        HitResult entityHitResult = null;
        if (simulateEntityCollision.get()) {
            entityHitResult = ProjectileUtil.getEntityHitResult(
                level, null, from, to, bb.expandTowards(xDeltaMovement, yDeltaMovement, zDeltaMovement).inflate(1.0), entity -> true
            );
        }

        return (entityHitResult != null) ? entityHitResult : blockHitResult;
    }

    private static void setPos(double x, double y, double z) {
        xPosition = x;
        yPosition = y;
        zPosition = z;

        float g = EntityType.ENDER_PEARL.getWidth()/2;
        float h = EntityType.ENDER_PEARL.getHeight();
        bb = new AABB(x - g, y, z - g, x + g, y + h, z + g);

        // TODO(mag): set blockpos here if needed later
    }

    // public void throwableProjectileTick() {
    // super.tick();
    // HitResult hitResult = ProjectileUtil.getHitResult(this, this::canHitEntity, ClipContext.Block.OUTLINE);
    //     boolean bl = false;
    //     if (hitResult.getType() == HitResult.Type.BLOCK) {
    //         BlockPos blockPos = ((BlockHitResult)hitResult).getBlockPos();
    //         BlockState blockState = this.level.getBlockState(blockPos);
    //         if (blockState.is(Blocks.NETHER_PORTAL)) {
    //             this.handleInsidePortal(blockPos);
    //             bl = true;
    //         } else if (blockState.is(Blocks.END_GATEWAY)) {
    //             BlockEntity blockEntity = this.level.getBlockEntity(blockPos);
    //             if (blockEntity instanceof TheEndGatewayBlockEntity) {
    //                 ((TheEndGatewayBlockEntity)blockEntity).teleportEntity(this);
    //             }

    //             bl = true;
    //         }
    //     }

    //     if (hitResult.getType() != HitResult.Type.MISS && !bl) {
    //         this.onHit(hitResult);
    //     }

    //     Vec3 vec3 = this.getDeltaMovement();
    //     double d = this.getX() + vec3.x;
    //     double e = this.getY() + vec3.y;
    //     double f = this.getZ() + vec3.z;
    //     this.updateRotation();
    //     float h;
    //     if (this.isInWater()) {
    //         for (int i = 0; i < 4; i++) {
    //             float g = 0.25F;
    //             this.level.addParticle(ParticleTypes.BUBBLE, d - vec3.x * 0.25, e - vec3.y * 0.25, f - vec3.z * 0.25, vec3.x, vec3.y, vec3.z);
    //         }

    //         h = 0.8F;
    //     } else {
    //         h = 0.99F;
    //     }

    //     this.setDeltaMovement(vec3.scale(h));
    //     if (!this.isNoGravity()) {
    //         Vec3 vec32 = this.getDeltaMovement();
    //         this.setDeltaMovement(vec32.x, vec32.y - this.getGravity(), vec32.z);
    //     }

    //     this.setPos(d, e, f);
    // }

    private static void setDeltaMovement(double i, double j, double k) {
        xDeltaMovement = i;
        yDeltaMovement = j;
        zDeltaMovement = k;
    }

    private static void scaleDeltaMovement(double s) {
        xDeltaMovement *= s;
        yDeltaMovement *= s;
        zDeltaMovement *= s;
    }

    private static void normalizeDeltaMovement() {
        double d = Mth.sqrt(xDeltaMovement * xDeltaMovement + yDeltaMovement * yDeltaMovement + zDeltaMovement * zDeltaMovement);
        if (d < 1.0E-4) {
            xDeltaMovement = 0;
            yDeltaMovement = 0;
            zDeltaMovement = 0;
        } else {
            xDeltaMovement /= d;
            yDeltaMovement /= d;
            zDeltaMovement /= d;
        }
    }

    private static void addDeltaMovement(double a, double b, double c) {
        xDeltaMovement += a;
        yDeltaMovement += b;
        zDeltaMovement += c;
    }

    private static double getHorizontalDistanceSqr(double a, double b, double c) {
        return a*a + c*c;
    }

    private static void updateRotation() {
        float f = Mth.sqrt(getHorizontalDistanceSqr(xDeltaMovement, yDeltaMovement, zDeltaMovement));
        xRot = lerpRotation(xRotO, (float)(Mth.atan2(yDeltaMovement, f) * 180.0F / (float)Math.PI));
        yRot = lerpRotation(yRotO, (float)(Mth.atan2(xDeltaMovement, zDeltaMovement) * 180.0F / (float)Math.PI));
    }

    private static float lerpRotation(float f, float g) {
        while (g - f < -180.0F) {
            f -= 360.0F;
        }

        while (g - f >= 180.0F) {
            f += 360.0F;
        }

        return Mth.lerp(0.2F, f, g);
    }

    public static int getSimSteps() {
        return simSteps;
    }

    public static void setSimSteps(int s) {
        simSteps = s;
        samples = new float[simSteps * 3];
    }

    private static void clearSamples() {
        samplesSize = 0;
    }

    private static void pushSample(float x, float y, float z) {
        samples[samplesSize++] = x;
        samples[samplesSize++] = y;
        samples[samplesSize++] = z;
    }
}
