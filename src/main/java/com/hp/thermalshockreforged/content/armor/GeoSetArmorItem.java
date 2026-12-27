package com.hp.thermalshockreforged.content.armor;

import com.hp.thermalshockreforged.animation.GeoItem;
import com.hp.thermalshockreforged.animation.ItemAnimations;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public final class GeoSetArmorItem extends ArmorItem implements GeoItem {
    private final ArmorCache animations = new ArmorCache(this);
    private final Style style;

    public GeoSetArmorItem(ArmorMaterial material, com.hp.thermalshockreforged.content.armor.SuitMaterial.Part type, boolean carbon, Properties properties) {
        this(material, type, carbon ? Style.CARBORUNDUM : Style.RUBY, properties);
    }

    public GeoSetArmorItem(ArmorMaterial material, com.hp.thermalshockreforged.content.armor.SuitMaterial.Part type, Style style, Properties properties) {
        super(material, type.slot, properties);
        this.style = style;
    }

    public String modelName() { return style.model; }
    public String textureName() { return style.texture; }

    public enum Style {
        STRANGESILK("stranger_armor", "strangearmor", ""),
        CORRIAL_DIVING("corrial_diving_helmet", "corrialdivinghelmet", "tooltip.thermal_shock_reforged.armor.corrial_diving"),
        DEV_SCARF("voidflare_scarf", "voidflarescarf", "tooltip.thermal_shock_reforged.armor.dev_scarf", "idle"),
        RUSTSILK("stranger_armor", "dweller_armor", ""),
        RUBY("rubyarmor", "rubyarmor", "tooltip.thermal_shock_reforged.armor.ruby"),
        CARBORUNDUM("carborundum_armor", "carborundum_armor", "tooltip.thermal_shock_reforged.armor.carborundum"),
        SCOUT("carborundum_armor", "carborundum_scout_helmet", "item.thermal_shock_reforged.carborundum_scout_helmet_helmet.description_0"),
        GOOPACK("goopack", "goopack_alt", "item.thermal_shock_reforged.goopack_chestplate.description_0"),
        RUBY_ZENITH("rubyarmor", "rubyarmorzenith", "tooltip.thermal_shock_reforged.armor.ruby_zenith"),
        BLOOD_ZENITH("bloodarmor", "bloodarmorzenith", "tooltip.thermal_shock_reforged.armor.blood_zenith"),
        BLOOD("bloodarmor", "bloodarmor", "tooltip.thermal_shock_reforged.armor.blood"),
        SENTRY("sentry_armor", "sentryarmor", "tooltip.thermal_shock_reforged.armor.sentry", "idle");

        private final String model;
        private final String texture;
        private final String tooltipKey;
        private final String defaultAnimation;
        Style(String model, String texture, String tooltipKey) {
            this(model, texture, tooltipKey, "0");
        }
        Style(String model, String texture, String tooltipKey, String defaultAnimation) {
            this.model = model;
            this.texture = texture;
            this.tooltipKey = tooltipKey;
            this.defaultAnimation = defaultAnimation;
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level instanceof ServerLevel serverLevel) GeoItem.getOrAssignId(stack, serverLevel);
    }

    public long prepareInstance(LivingEntity owner, ItemStack stack, EquipmentSlot slot) {
        long key = ((long) owner.getId() << 4) | slot.ordinal();
        long logicalId = GeoItem.getId(stack);
        Playback active = animations.bindings.get(key);
        if (active != null && (active.owner.get() != owner || active.logicalId != logicalId
                || (logicalId == Long.MAX_VALUE && active.stack.get() != stack))) {
            animations.bindings.remove(key);
            animations.managersRemove(key);
            active = null;
        }
        if (active == null) animations.bindings.put(key, new Playback(owner, stack, slot, logicalId));
        return key;
    }

    public long renderInstance(LivingEntity owner, ItemStack stack, EquipmentSlot slot) {
        long key = prepareInstance(owner, stack, slot);
        animations.bindings.get(key).lastRendered = System.nanoTime();
        return key;
    }

    public void observeAnimation(LivingEntity owner, ItemStack stack, EquipmentSlot slot, String animation) {
        Playback active = animations.bindings.get(prepareInstance(owner, stack, slot));
        if (active.observed.equals(animation)) return;
        active.observed = animation;
        if (animation.isEmpty()) return;
        if (animation.equals("empty")) {
            active.pending = "";
            active.playing = false;
            active.current = "";
        } else if (!active.playing || !active.current.equals(animation)) {
            active.pending = animation;
        }
    }

    public void pruneInstances(Level level) { animations.prune(level); }
    public void clearInstances() { animations.bindings.clear(); animations.clearManagers(); }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        if (style == Style.CARBORUNDUM && getSlot() != EquipmentSlot.HEAD) {
            lines.add(Component.translatable("tooltip.thermal_shock_reforged.armor.carborundum_body"));
        } else if (!style.tooltipKey.isEmpty()) lines.add(Component.translatable(style.tooltipKey));
    }

    private Playback playback(AnimationEvent<GeoSetArmorItem> state) {
        Entity owner = ClipController.extra(state, net.minecraft.world.entity.Entity.class);
        ItemStack stack = ClipController.extra(state, net.minecraft.world.item.ItemStack.class);
        EquipmentSlot slot = ClipController.extra(state, net.minecraft.world.entity.EquipmentSlot.class);
        if (!(owner instanceof LivingEntity living) || stack == null || slot == null) return null;
        return animations.bindings.get(prepareInstance(living, stack, slot));
    }

    @Override
    public void registerControllers(AnimationData registrar) {
        registrar.addAnimationController(new ClipController<>(this, "controller", 5, state -> {
            Playback active = playback(state);
            return active == null || !active.playing ? ClipController.play(state, new AnimationBuilder().loop(style.defaultAnimation)) : PlayState.STOP;
        }));
        registrar.addAnimationController(new ClipController<>(this, "procedureController", 5, state -> {
            Playback active = playback(state);
            if (active == null) return PlayState.STOP;
            if (!active.pending.isEmpty()) {
                state.getController().markNeedsReload();
                state.getController().setAnimation(new AnimationBuilder().playOnce(active.pending));
                active.current = active.pending;
                active.pending = "";
                active.playing = true;
                return PlayState.CONTINUE;
            }
            if (active.playing && state.getController().getAnimationState() != software.bernie.geckolib3.core.AnimationState.Stopped) return PlayState.CONTINUE;
            active.playing = false;
            active.current = "";
            return PlayState.STOP;
        }));
    }

    @Override
    public AnimationFactory getFactory() { return animations; }

    private static final class Playback {
        private final WeakReference<LivingEntity> owner;
        private final WeakReference<ItemStack> stack;
        private final EquipmentSlot slot;
        private final long logicalId;
        private String observed = "";
        private String pending = "";
        private String current = "";
        private boolean playing;
        private long lastRendered;

        private Playback(LivingEntity owner, ItemStack stack, EquipmentSlot slot, long logicalId) {
            this.owner = new WeakReference<>(owner);
            this.stack = new WeakReference<>(stack);
            this.slot = slot;
            this.logicalId = logicalId;
        }
    }

    private static final class ArmorCache extends ItemAnimations {
        private final Map<Long, Playback> bindings = new HashMap<>();
        private ArmorCache(GeoSetArmorItem item) { super(item); }
        private void managersRemove(long key) { managers.remove(key); }
        private void clearManagers() { managers.clear(); }

        private void prune(Level level) {
            var iterator = bindings.entrySet().iterator();
            while (iterator.hasNext()) {
                var entry = iterator.next();
                Playback state = entry.getValue();
                LivingEntity owner = state.owner.get();
                boolean obsolete = owner == null || owner.isRemoved() || owner.getLevel() != level;
                if (!obsolete) {
                    ItemStack equipped = owner.getItemBySlot(state.slot);
                    obsolete = equipped.getItem() != animatable || GeoItem.getId(equipped) != state.logicalId
                            || (state.logicalId == Long.MAX_VALUE && state.stack.get() != equipped);
                }
                if (obsolete && System.nanoTime() - state.lastRendered > 5_000_000_000L) {
                    managers.remove(entry.getKey().longValue());
                    iterator.remove();
                }
            }
        }
    }
}
