package betterbundle.mixin;

import betterbundle.gui.BundlePanelInteraction;
import betterbundle.gui.BundlePanelRenderer;
import betterbundle.sort.exec.SortStateMachine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 箱子等普通容器没有覆写 charTyped，字符事件走 ContainerEventHandler 的默认实现。 */
@Mixin(ContainerEventHandler.class)
public interface ContainerEventHandlerMixin {

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void betterbundle$onCharTyped(CharacterEvent event, CallbackInfoReturnable<Boolean> cir) {
        Minecraft client = Minecraft.getInstance();
        if (client.gui.screen() instanceof AbstractContainerScreen<?> && BundlePanelRenderer.isSearchFocused()) {
            BundlePanelRenderer.handleSearchChar(event);
            cir.setReturnValue(true);
        }
    }

    // 26.4 起 AbstractContainerScreen 不再覆写 mouseScrolled,滚轮事件走 ContainerEventHandler 默认实现(26.3 的注入点在 AbstractContainerScreenMixin)。
    //? if >=26.4 {
    /*@Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void betterbundle$onMouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY,
                                              CallbackInfoReturnable<Boolean> cir) {
        Minecraft client = Minecraft.getInstance();
        if (!(client.gui.screen() instanceof AbstractContainerScreen<?> self)) return;
        SortStateMachine.get().abortByUser();
        if (!BundlePanelRenderer.isEffectivelyVisible()) return;
        if (BundlePanelInteraction.isInsidePanel(mouseX, mouseY,
                self.leftPos, self.topPos, self.imageHeight)) {
            boolean handled = BundlePanelInteraction.handleScroll(mouseX, mouseY, scrollY,
                    self.leftPos, self.topPos, self.imageHeight);
            if (handled) cir.setReturnValue(true);
        }
    }
    *///?}
}
