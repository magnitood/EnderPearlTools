package com.mag.enderpearlsolver;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class PearlSimulator {
    private static int simSteps = 200;

    // stored as [x, y, z, x, y, z, ...]
    private static List<Double> samples = new ArrayList<>(simSteps * 3);

    // Simulation state

    // avoiding Vec3 because allocating large amounts of vec3 per frame causes tremendous heap pressure
    private static double xPosition;
    private static double yPosition;
    private static double zPosition;

    private static double xDeltaMovement;
    private static double yDeltaMovement;
    private static double zDeltaMovement;

	private static MutableBlockPos blockPosition;
	private static float yRot;
	private static float xRot;
	private static float yRotO;
	private static float xRotO;

	private static Level level;
    private static boolean isInWater;

    public static List<Double> simulatePearlThrow(Player player) {
        long start = System.nanoTime();

        level = player.level;


        // constructor
        // this is a setpos call
        // blockpos is set here
        xPosition = player.getX();
        yPosition = player.getEyeY() - 0.1F;
        zPosition = player.getZ();

        xRot = player.xRot;
        yRot = player.yRot;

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

        Vec3 playerDeltaMovement = player.getDeltaMovement();
        addDeltaMovement(playerDeltaMovement.x, player.isOnGround() ? 0.0 : playerDeltaMovement.y, playerDeltaMovement.z);

        samples.clear();
        for (int i = 0; i < simSteps; i++) {

            // after super.tick()
            // ignoring hitting for now

            double d = xPosition + xDeltaMovement;
            double e = yPosition + yDeltaMovement;
            double f = zPosition + zDeltaMovement;
            updateRotation();
            float h = isInWater ? 0.8F : 0.99F;

            scaleDeltaMovement(h);
            //if (!this.isNoGravity()) {
            if (true) {
                // Vec3 vec32 = this.getDeltaMovement();
                setDeltaMovement(xDeltaMovement, yDeltaMovement - 0.03F, zDeltaMovement);
            }

            // setPos(d, e, f);
            xPosition = d;
            yPosition = e;
            zPosition = f;

            samples.add(xPosition);
            samples.add(yPosition);
            samples.add(zPosition);
        }

        long end = System.nanoTime();
        EnderPearlSolver.LOGGER.info("Time to compute: " + (end - start)/1000.0f + "us");
        return samples;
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

    public static void renderSamples() {
    }
}
