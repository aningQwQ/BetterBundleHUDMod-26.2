package betterbundle.mixin;

import betterbundle.gui.BundlePanelRenderer;
import betterbundle.gui.SortButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class InventoryScreenMixin {

    // 26.4 起 extractContents 去掉坐标/partialTick 参数,渲染状态改从 GuiGraphicsExtractor 获取。
    //? if >=26.4 {
    /*@Inject(method = "extractContents", at = @At("TAIL"))
    private void onExtractContents(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        betterbundle$onExtractContents(graphics, graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
    }
    *///?} else {
    @Inject(method = "extractContents", at = @At("TAIL"))
    private void onExtractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        betterbundle$onExtractContents(graphics, mouseX, mouseY, partialTick);
    }
    //?}

    private void betterbundle$onExtractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        AbstractContainerScreen<?> self = (AbstractContainerScreen<?>) (Object) this;
        Minecraft mc = Minecraft.getInstance();
        boolean creative = betterbundle.util.CreativeGuard.isCreative(mc.player, mc.gui.screen());

        // 创造模式：只绘制“不支持”提示，其余面板内容/按钮一律不画。
        BundlePanelRenderer.render(graphics,
                self.leftPos,
                self.topPos,
                self.imageHeight,
                mouseX, mouseY, partialTick);
        // 创造模式：保留面板开关按钮，但不绘制面板内容/悬浮放大/整理按钮。
        if (creative) {
            renderToggleButton(graphics, self.leftPos + self.imageWidth, self.topPos + 5, mouseX, mouseY);
            return;
        }

        // Enlarge the bundle icon for the hovered panel item
        int bundleSlot = BundlePanelRenderer.getHoveredBundleSlot();
        if (bundleSlot >= 0) {
            Slot slot = self.getMenu().getSlot(bundleSlot);
            if (slot != null && slot.hasItem()) {
                int sx = self.leftPos + slot.x;
                int sy = self.topPos + slot.y;
                var pose = graphics.pose();
                pose.pushMatrix();
                pose.translate(sx + 8, sy + 8);
                float scale = 19f / 16f;
                pose.scale(scale, scale);
                pose.translate(-8, -8);
                graphics.item(slot.getItem(), 0, 0);
                pose.popMatrix();
            }
        }

        renderToggleButton(graphics, self.leftPos + self.imageWidth, self.topPos + 5, mouseX, mouseY);

        if (BundlePanelRenderer.isEffectivelyVisible()) {
            SortButton.render(graphics, Minecraft.getInstance().font,
                    self.leftPos, self.topPos, self.imageHeight, mouseX, mouseY);
        }
    }

    private static void renderToggleButton(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY) {
        boolean hovered = mouseX >= x && mouseX < x + 20 && mouseY >= y && mouseY < y + 20;
        if (hovered) graphics.fill(x, y, x + 20, y + 20, 0x40FFFFFF);
        if (BundlePanelRenderer.visible) graphics.fill(x + 2, y + 17, x + 18, y + 18, 0xFF80B0FF);
        ItemStack icon = new ItemStack(Items.BUNDLE);
        graphics.item(icon, x + 1, y + 2);
    }
}
