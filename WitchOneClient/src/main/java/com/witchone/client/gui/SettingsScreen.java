package com.witchone.client.gui;

import com.witchone.client.config.ClientConfig;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;

public final class SettingsScreen extends GuiScreen {
    private final GuiScreen parent;
    private GuiButton backgroundButton;

    public SettingsScreen(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        buttonList.clear();
        backgroundButton = new GuiButton(1, width / 2 - 110, height / 2 - 30, 220, 24, backgroundLabel());
        buttonList.add(backgroundButton);
        buttonList.add(new GuiButton(2, width / 2 - 110, height / 2 + 2, 220, 24, "MINECRAFT OPTIONS"));
        buttonList.add(new GuiButton(0, width / 2 - 70, height - 48, 140, 24, "BACK"));
    }

    private String backgroundLabel() {
        return "HUD background: " + (ClientConfig.hudBackground ? "ON" : "OFF");
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 0) {
            mc.displayGuiScreen(parent);
        } else if (button.id == 1) {
            ClientConfig.hudBackground = !ClientConfig.hudBackground;
            ClientConfig.save();
            backgroundButton.displayString = backgroundLabel();
        } else if (button.id == 2) {
            mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings));
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "WITCHONE SETTINGS", width / 2, height / 2 - 75, 0xFFE7D2FF);
        drawCenteredString(fontRendererObj, "Display and client preferences", width / 2, height / 2 - 48, 0xFFB9A8C9);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
