package com.underworld.mod.item;

import com.underworld.mod.registry.ModEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DistortedSpiderEyeItem extends Item {
    public static final FoodProperties FOOD = new FoodProperties.Builder()
            .nutrition(2)
            .saturationMod(0.3F)
            .alwaysEat()
            .effect(() -> new MobEffectInstance(ModEffects.DISGUISE_SENSE.get(), 300, 0), 1.0F)
            .build();

    public DistortedSpiderEyeItem(Properties properties) {
        super(properties.food(FOOD));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide) {
            level.playSound(null, entity.blockPosition(), SoundEvents.AMETHYST_CLUSTER_CHIME,
                    SoundSource.PLAYERS, 0.85F, 1.35F);
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
