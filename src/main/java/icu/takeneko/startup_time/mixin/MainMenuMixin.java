package icu.takeneko.startup_time.mixin;

import icu.takeneko.startup_time.Mod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.client.toast.ToastManager;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.management.ManagementFactory;
import java.util.Locale;

@Mixin(MinecraftClient.class)
public class MainMenuMixin {

    @Unique
    private static final Logger STARTUP_TIME_LOGGER = LoggerFactory.getLogger("startup_time");
    @Unique
    private static boolean isStartup = true;
    @Shadow @Final private ToastManager toastManager;

    @Inject(method = "onFinishedLoading", at = @At("RETURN"))
    void inj(MinecraftClient.LoadingContext loadingContext, CallbackInfo ci) {
        if (!isStartup) {
            return;
        }
        long timeMillis = ManagementFactory.getRuntimeMXBean().getUptime();
        String seconds = String.format(Locale.ROOT, "%.1f", timeMillis / 1000.0);
        Text title = Text.translatable("startup_time.time", seconds);
        Text content = Text.of("");
        SystemToast.show(this.toastManager, Mod.TYPE, title, content);
        STARTUP_TIME_LOGGER.info("Game startup took {} seconds", seconds);
        isStartup = false;
    }
}
