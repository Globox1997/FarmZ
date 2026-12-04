package net.farmz.entity;

import net.farmz.init.SoundInit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

public class BeethuutEntity extends PathfinderMob {

    public BeethuutEntity(EntityType<? extends PathfinderMob> entityType, Level world) {
        super(entityType, world);
        this.xpReward = 2;
    }

    @Override
    public void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25D, Ingredient.of(Items.BEETROOT_SEEDS), true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(3, (new HurtByTargetGoal(this, new Class[0])).setAlertOthers());
    }

    public static AttributeSupplier.Builder createBeethuutAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0D).add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 30.0D);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level() instanceof ServerLevel serverWorld && serverWorld.getGameTime() % 20 == 0 && this.getRandom().nextFloat() <= 0.05f) {
            BlockPos cropPos = this.blockPosition().above();
            BlockState cropState = serverWorld.getBlockState(cropPos);
            if (serverWorld.getBlockState(this.blockPosition()).is(Blocks.FARMLAND) && cropState.getBlock() instanceof CropBlock cropBlock && cropBlock.getAge(cropState) < cropBlock.getMaxAge()) {
                cropBlock.performBonemeal(serverWorld, this.getRandom(), cropPos, cropState, BonemealSource.MOB);
                serverWorld.sendParticles(ParticleTypes.HAPPY_VILLAGER, cropPos.getX() + 0.5D, cropPos.getY() + 0.5D, cropPos.getZ() + 0.5D, 5, 0.25D, 0.25D, 0.25D, 0.0D);
                this.playSound(SoundInit.BEETHUUT_IDLE_EVENT, 1.0f, 1.0f);
            } else if (this.getRandom().nextFloat() < 0.01f) {
                this.spawnAtLocation(serverWorld, new ItemStack(Items.BEETROOT_SEEDS));
                this.playSound(SoundInit.BEETHUUT_IDLE_EVENT, 1.0f, 1.0f);
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundInit.BEETHUUT_IDLE_EVENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundInit.BEETHUUT_HURT_EVENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundInit.BEETHUUT_DEATH_EVENT;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.WOLF_STEP.value(), 0.15F, 1.0F);
    }
}
