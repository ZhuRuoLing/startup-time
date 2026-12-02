package icu.takeneko.startup_time.mixin;

import icu.takeneko.startup_time.Mod;
import net.minecraft.client.GameLoadCookie;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.management.ManagementFactory;
import java.util.Locale;

@Mixin(Minecraft.class)
public abstract class MainMenuMixin {

    @Shadow
    @Final
    public Gui gui;
    @Shadow
    @Final
    private static Logger LOGGER;
    @Unique
    private static boolean isStartup = true;

    @Inject(method = "onResourceLoadFinished", at = @At("RETURN"))
    void inj(GameLoadCookie loadCookie, CallbackInfo ci) {
        if (!isStartup) {
            return;
        }
        long timeMillis = ManagementFactory.getRuntimeMXBean().getUptime();
        String seconds = String.format(Locale.ROOT, "%.1f", timeMillis / 1000.0);
        Component title = Component.translatable("startup_time.time", seconds);
        Component content = Component.literal("");
        SystemToast.add(this.gui.toastManager(), Mod.TYPE, title, content);
        LOGGER.info("Game startup took {} seconds", seconds);
        isStartup = false;
    }
}
