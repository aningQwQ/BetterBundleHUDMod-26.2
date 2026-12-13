package betterbundle.mixin;

import betterbundle.gui.BundlePanelRenderer;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 26.4 KeyboardHandler.keyPress 对「选择键」(空格/回车/小键盘回车)置
 * InputType.KEYBOARD_SELECTION,GUI 随之切到键盘选择模式(隐藏鼠标、高亮最后一次键盘移动位置)。
 * 该切换发生在输入分发层、早于任何屏幕,屏幕级拦截无法阻止。
 * 容器界面且面板有效可见时空格整体让位本 mod(跳过输入类型切换与后续分发);
 * 回车/小键盘回车、非容器界面(聊天框空格输入等)不受影响。
 */
@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {

    //? if >=26.4 {
    /*@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void betterbundle$onKeyPress(long window, int scanCode, KeyEvent event, CallbackInfo ci) {
        if (event.input() == InputConstants.KEY_SPACE
                && Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen<?>
                && BundlePanelRenderer.isEffectivelyVisible()) {
            ci.cancel();
        }
    }
    *///?}
}