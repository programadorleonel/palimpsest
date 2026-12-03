package com.palimpsest.item;

import com.palimpsest.client.renderer.PalimpsestArmorRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Consumer;

/**
 * 3D Sculpted GeckoLib Armor Piece for all 12 Sector-Progression Armor Sets!
 */
public class PalimpsestGeoArmorItem extends ArmorItem implements GeoItem {

    private final String setKey;
    private final int tier;
    private final String sectorOrigin;
    private final String setBonusText;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final RawAnimation idleAnim;

    public PalimpsestGeoArmorItem(
            String setKey, int tier, String sectorOrigin, String setBonusText,
            Holder<ArmorMaterial> material, ArmorItem.Type type, Properties props
    ) {
        super(material, type, props);
        this.setKey = setKey;
        this.tier = tier;
        this.sectorOrigin = sectorOrigin;
        this.setBonusText = setBonusText;
        this.idleAnim = RawAnimation.begin().thenLoop("animation.armor_" + setKey + ".idle");
    }

    public String getSetKey() { return setKey; }
    public int getTier() { return tier; }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        final String key = this.setKey;
        consumer.accept(new GeoRenderProvider() {
            private PalimpsestArmorRenderer renderer;

            @Override
            public <T extends LivingEntity> HumanoidModel<?> getGeoArmorRenderer(
                    T livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<T> original
            ) {
                if (this.renderer == null) {
                    this.renderer = new PalimpsestArmorRenderer(key);
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "armor_controller", 4, state -> {
            state.setAndContinue(idleAnim);
            return PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Armadura 3D — Tier " + tier + " | Origem: " + sectorOrigin).withStyle(ChatFormatting.GOLD));
        tip.add(Component.literal("Bônus Conjunto Completo (4/4): " + setBonusText).withStyle(ChatFormatting.AQUA));
    }
}
