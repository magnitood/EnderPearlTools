package com.mag.enderpearlsolver;

import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class PearlSimulator {
    public static int simSteps = 10;

    public static void simulatePearlThrow(Player player) {
        float xRot = player.xRot;
        float yRot = player.yRot;

        Vec3 shootPosition = new Vec3(player.getX(), player.getEyeY() - 0.1F, player.getZ());

		float k = -Mth.sin(yRot * (float) (Math.PI / 180.0)) * Mth.cos(xRot * (float) (Math.PI / 180.0));
		float l = -Mth.sin((xRot) * (float) (Math.PI / 180.0));
		float m = Mth.cos(yRot * (float) (Math.PI / 180.0)) * Mth.cos(xRot * (float) (Math.PI / 180.0));

        Vec3 playerDeltaMovement = player.getDeltaMovement();
		Vec3 shootMovement = new Vec3(k, l, m)
			.normalize()
			.scale(1.5F);

		float shootMovementLength = Mth.sqrt(Entity.getHorizontalDistanceSqr(shootMovement));
		float pearlXRot = (float)(Mth.atan2(shootMovement.x, shootMovement.z) * 180.0F / (float)Math.PI);
		float pearlYRot = (float)(Mth.atan2(shootMovement.y, shootMovementLength) * 180.0F / (float)Math.PI);

        shootMovement = shootMovement
            .add(playerDeltaMovement.x, player.isOnGround() ? 0.0 : playerDeltaMovement.y, playerDeltaMovement.z);

        List<Vec3> samples = player.enderpearlsolver$getEnderPearlSimSamples();
        for (int i = 0; i < simSteps; i++) {

            // after super.tick()
            // HitResult hitResult = ProjectileUtil.getHitResult(this, this::canHitEntity, ClipContext.Block.OUTLINE);
        }
    }

    // public static void getHitResult() {
    // }

    // public void throwableProjectileTick() {
    //     HitResult hitResult = ProjectileUtil.getHitResult(this, this::canHitEntity, ClipContext.Block.OUTLINE);
	// 	boolean bl = false;
	// 	if (hitResult.getType() == HitResult.Type.BLOCK) {
	// 		BlockPos blockPos = ((BlockHitResult)hitResult).getBlockPos();
	// 		BlockState blockState = this.level.getBlockState(blockPos);
	// 		if (blockState.is(Blocks.NETHER_PORTAL)) {
	// 			this.handleInsidePortal(blockPos);
	// 			bl = true;
	// 		} else if (blockState.is(Blocks.END_GATEWAY)) {
	// 			BlockEntity blockEntity = this.level.getBlockEntity(blockPos);
	// 			if (blockEntity instanceof TheEndGatewayBlockEntity) {
	// 				((TheEndGatewayBlockEntity)blockEntity).teleportEntity(this);
	// 			}

	// 			bl = true;
	// 		}
	// 	}

	// 	if (hitResult.getType() != HitResult.Type.MISS && !bl) {
	// 		this.onHit(hitResult);
	// 	}

	// 	Vec3 vec3 = this.getDeltaMovement();
	// 	double d = this.getX() + vec3.x;
	// 	double e = this.getY() + vec3.y;
	// 	double f = this.getZ() + vec3.z;
	// 	this.updateRotation();
	// 	float h;
	// 	if (this.isInWater()) {
	// 		for (int i = 0; i < 4; i++) {
	// 			float g = 0.25F;
	// 			this.level.addParticle(ParticleTypes.BUBBLE, d - vec3.x * 0.25, e - vec3.y * 0.25, f - vec3.z * 0.25, vec3.x, vec3.y, vec3.z);
	// 		}

	// 		h = 0.8F;
	// 	} else {
	// 		h = 0.99F;
	// 	}

	// 	this.setDeltaMovement(vec3.scale(h));
	// 	if (!this.isNoGravity()) {
	// 		Vec3 vec32 = this.getDeltaMovement();
	// 		this.setDeltaMovement(vec32.x, vec32.y - this.getGravity(), vec32.z);
	// 	}

	// 	this.setPos(d, e, f);
    // }
}
