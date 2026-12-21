package com.witchone.client.gui;

import com.witchone.client.config.ClientConfig;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;

public final class HudEditorScreen extends GuiScreen {
    private final GuiScreen parent;
    private boolean dragging;
    private int dragOffsetX;
    private int dragOffsetY;

    public HudEditorScreen(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawRect(0, 0, width, 34, 0xC70A0613);
        drawString(fontRendererObj, "WITCHONE HUD EDITOR  •  Drag the panel  •  ESC to save and exit",
            12, 12, 0xFFE9D9FF);

        int x = ClientConfig.hudX;
        int y = ClientConfig.hudY;
        int boxWidth = 136;
        int boxHeight = 82;
        drawRect(x - 5, y - 5, x + boxWidth, y + boxHeight, 0xCC120A20);
        drawRect(x - 5, y - 5, x + boxWidth, y - 4, 0xFFB52EFF);
        drawString(fontRendererObj, "WitchOne Client", x + 3, y + 2, 0xFFE5C8FF);
        drawString(fontRendererObj, "CPS: 4 | 2", x + 3, y + 18, 0xFFFFFFFF);
        drawString(fontRendererObj, "FPS: " + net.minecraft.client.Minecraft.getDebugFPS(), x + 3, y + 31, 0xFFFFFFFF);
        drawString(fontRendererObj, "XYZ: 120 64 -32", x + 3, y + 44, 0xFFFFFFFF);
        drawString(fontRendererObj, "PING: 42 ms", x + 3, y + 57, 0xFFFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0 && mouseX >= ClientConfig.hudX - 5 && mouseX <= ClientConfig.hudX + 136
            && mouseY >= ClientConfig.hudY - 5 && mouseY <= ClientConfig.hudY + 82) {
            dragging = true;
            dragOffsetX = mouseX - ClientConfig.hudX;
            dragOffsetY = mouseY - ClientConfig.hudY;
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (dragging) {
            ClientConfig.hudX = Math.max(0, Math.min(width - 140, mouseX - dragOffsetX));
            ClientConfig.hudY = Math.max(35, Math.min(height - 90, mouseY - dragOffsetY));
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        dragging = false;
        ClientConfig.save();
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1) {
            ClientConfig.save();
            mc.displayGuiScreen(parent);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public void onGuiClosed() {
        ClientConfig.save();
    }
}
