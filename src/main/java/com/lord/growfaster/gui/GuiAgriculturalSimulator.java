package com.lord.growfaster.gui;

import com.lord.growfaster.inventory.ContainerAgriculturalSimulator;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.GlStateManager;
import java.util.Collections;

public class GuiAgriculturalSimulator extends GuiContainer {
    public static final int ARROW_X = 64, ARROW_Y = 48, ARROW_W = 24, ARROW_H = 16;
    private static final int FE_X = 20, FE_Y = 35, FE_W = 14, FE_H = 42;
    private static final ResourceLocation FE = new ResourceLocation("growfaster", "textures/gui/fe.png");
    private static final ResourceLocation PROGRESS = new ResourceLocation("growfaster", "textures/gui/progress.png");
    private final ContainerAgriculturalSimulator machine;

    public GuiAgriculturalSimulator(ContainerAgriculturalSimulator machine) {
        super(machine);
        this.machine = machine;
        xSize = 190;
        ySize = 200;
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        renderHoveredToolTip(mouseX, mouseY);
        if (inside(mouseX, mouseY, ARROW_X, ARROW_Y, ARROW_W, ARROW_H))
            drawHoveringText(Collections.singletonList(I18n.format("growfaster.simulator.progress", machine.progressPercent)), mouseX, mouseY);
        else if (inside(mouseX, mouseY, FE_X, FE_Y, FE_W, FE_H))
            drawHoveringText(Collections.singletonList(I18n.format("growfaster.simulator.energy", machine.energyPercent)), mouseX, mouseY);
    }

    private boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= guiLeft + x && mx < guiLeft + x + w && my >= guiTop + y && my < guiTop + y + h;
    }

    @Override protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format("growfaster.simulator.title");
        fontRenderer.drawString(title, (xSize - fontRenderer.getStringWidth(title)) / 2, 7, 0x404040);
        fontRenderer.drawString(I18n.format("container.inventory"), 14, 107, 0x404040);
    }

    @Override protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int x = guiLeft, y = guiTop;
        drawRect(x, y, x + xSize, y + ySize, 0xFF222222);
        drawRect(x+1, y+1, x+xSize-1, y+ySize-1, 0xFFFFFFFF);
        drawRect(x+3, y+3, x+xSize-1, y+ySize-1, 0xFF555555);
        drawRect(x+3, y+3, x+xSize-3, y+ySize-3, 0xFFC6C6C6);
        for (Slot slot : machine.inventorySlots) {
            int sx = x + slot.xPos - 1, sy = y + slot.yPos - 1;
            drawRect(sx, sy, sx+18, sy+18, 0xFF555555);
            drawRect(sx+1, sy+1, sx+18, sy+18, 0xFFFFFFFF);
            drawRect(sx+1, sy+1, sx+17, sy+17, 0xFF8B8B8B);
        }
        GlStateManager.color(1F, 1F, 1F, 1F);
        mc.getTextureManager().bindTexture(PROGRESS);
        drawModalRectWithCustomSizedTexture(x+ARROW_X, y+ARROW_Y, 0, 0, ARROW_W, ARROW_H, 48, 16);
        int progress = ARROW_W * machine.progressPercent / 100;
        if (progress > 0) drawModalRectWithCustomSizedTexture(x+ARROW_X, y+ARROW_Y, ARROW_W, 0, progress, ARROW_H, 48, 16);
        mc.getTextureManager().bindTexture(FE);
        drawModalRectWithCustomSizedTexture(x+FE_X, y+FE_Y, 0, 0, FE_W, FE_H, FE_W * 2, FE_H);
        int fill = FE_H * machine.energyPercent / 100;
        if (fill > 0) drawModalRectWithCustomSizedTexture(x+FE_X, y+FE_Y+FE_H-fill, FE_W, FE_H-fill, FE_W, fill, FE_W * 2, FE_H);
    }
}
