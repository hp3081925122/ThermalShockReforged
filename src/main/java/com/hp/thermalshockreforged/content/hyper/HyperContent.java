package com.hp.thermalshockreforged.content.hyper;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.remainingutility.SnowMelterItem;
import com.hp.thermalshockreforged.content.weapons.SickleItem;
import net.minecraft.core.Registry;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class HyperContent {
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<BloodysuckleBeam>> BLOODYSUCKLE_BEAM = TYPES.register("bloodysuckle_beam",
            () -> EntityType.Builder.<BloodysuckleBeam>of(BloodysuckleBeam::new, MobCategory.MISC).sized(.5F, .5F)
                    .clientTrackingRange(64).updateInterval(1).build(ThermalShockReforged.MOD_ID + ":bloodysuckle_beam"));
    public static final RegistryObject<Item> GUMDROP = ITEMS.register("gumdrop", () -> new Item(new Item.Properties().stacksTo(16)
            .food(new FoodProperties.Builder().nutrition(1).saturationMod(0).alwaysEat().build())) {
        @Override public int getUseDuration(ItemStack stack) { return 4; }
        @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
            ItemStack result = super.finishUsingItem(stack, level, user);
            if (!level.isClientSide) user.addEffect(new MobEffectInstance(MobEffects.HEAL, 1, 0, false, false));
            return result;
        }
    });

    static {
        ITEMS.register("shpsm", () -> new SnowMelterItem(true));
        ITEMS.register("sweetspice_sickle", () -> new SickleItem("sweetspice_sickle", 1200, 10, "sweetspice", 6, 21));
        ITEMS.register("thermal_blade", () -> new DownstrikeBlade(true));
        ITEMS.register("shock_blade", () -> new DownstrikeBlade(false));
    }

    private HyperContent() { }
    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        TYPES.register(bus);
    }
}
