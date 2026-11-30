package com.underworld.mod.registry;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.fluid.PlasticBallsFluidType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, UnderWorldMod.MOD_ID);

    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(ForgeRegistries.FLUIDS, UnderWorldMod.MOD_ID);

    public static final RegistryObject<FluidType> PLASTIC_BALLS_TYPE = FLUID_TYPES.register("plastic_balls",
            () -> new PlasticBallsFluidType(FluidType.Properties.create()
                    .descriptionId("block.under_world.plastic_balls")
                    .density(900)
                    .viscosity(1800)
                    .motionScale(0.012D)
                    .canSwim(true)
                    .canDrown(false)
                    .supportsBoating(false)
                    .fallDistanceModifier(0.0F)
                    .canExtinguish(false)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));

    public static final RegistryObject<FlowingFluid> PLASTIC_BALLS_SOURCE = FLUIDS.register("plastic_balls",
            () -> new ForgeFlowingFluid.Source(ModFluids.PLASTIC_BALLS_PROPERTIES));

    public static final RegistryObject<FlowingFluid> PLASTIC_BALLS_FLOWING = FLUIDS.register("flowing_plastic_balls",
            () -> new ForgeFlowingFluid.Flowing(ModFluids.PLASTIC_BALLS_PROPERTIES));

    public static final ForgeFlowingFluid.Properties PLASTIC_BALLS_PROPERTIES =
            new ForgeFlowingFluid.Properties(PLASTIC_BALLS_TYPE, PLASTIC_BALLS_SOURCE, PLASTIC_BALLS_FLOWING)
                    .slopeFindDistance(3)
                    .levelDecreasePerBlock(2)
                    .tickRate(12)
                    .block(ModBlocks.PLASTIC_BALLS_BLOCK)
                    .bucket(ModItems.PLASTIC_BALLS_BUCKET);

    private ModFluids() {}

    public static boolean isPlasticBalls(FluidState state) {
        if (state == null || state.isEmpty()) {
            return false;
        }
        Fluid f = state.getType();
        return f == PLASTIC_BALLS_SOURCE.get() || f == PLASTIC_BALLS_FLOWING.get();
    }

    public static boolean isPlasticBalls(BlockState state) {
        return state != null && isPlasticBalls(state.getFluidState());
    }
}
