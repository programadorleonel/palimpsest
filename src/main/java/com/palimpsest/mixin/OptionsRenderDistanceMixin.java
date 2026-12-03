package com.palimpsest.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Unlocks Minecraft's Render Distance option from 32 chunks up to 128 chunks
 * right before Options.load() reads options.txt!
 */
@Mixin(Options.class)
public abstract class OptionsRenderDistanceMixin {

    @Shadow @Final @Mutable
    private OptionInstance<Integer> renderDistance;

    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;load()V"))
    private void palimpsest$unlock128Chunks(Minecraft mc, java.io.File gameDir, CallbackInfo ci) {
        this.renderDistance = new OptionInstance<>(
                "options.renderDistance",
                OptionInstance.noTooltip(),
                (caption, value) -> Options.genericValueLabel(caption, Component.translatable("options.chunks", value)),
                new OptionInstance.IntRange(2, 128, false),
                12,
                val -> {
                    Minecraft inst = Minecraft.getInstance();
                    if (inst != null && inst.levelRenderer != null) {
                        inst.levelRenderer.needsUpdate();
                    }
                }
        );
    }
}
