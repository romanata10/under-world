package com.underworld.mod.block;

import com.underworld.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class FunFlowerBlockEntity extends BlockEntity implements GeoBlockEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public FunFlowerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FUN_FLOWER.get(), pos, state);
    }

    public FunFlowerBlock.FlowerVariant getVariant() {
        if (getBlockState().getBlock() instanceof FunFlowerBlock flower) {
            return flower.getVariant();
        }
        return FunFlowerBlock.FlowerVariant.YELLOW_DAISY;
    }

    public boolean isNightActive() {
        Level lvl = this.level;
        if (lvl == null) {
            return false;
        }
        long time = lvl.getDayTime() % 24000L;
        return time >= 12500L && time <= 23500L;
    }

    /**
     * No animation controller on purpose.
     *
     * <p>Every flower used to run a GeckoLib controller that swapped between an idle and a
     * "watch" clip, and ahead of each one there is a block entity and a renderer. In a meadow
     * that is thousands of controllers evaluated every frame for an animation that is a couple
     * of degrees of sway - it is the main reason The Fun World stuttered. The flower now gets
     * its motion from the model's per-frame head rotation alone, which costs one trig call and
     * no controller, no animation state and no keyframe lookup.
     */
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
