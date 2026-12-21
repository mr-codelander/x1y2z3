package com.witchone.client.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;

public final class AccountScreen extends GuiScreen {
    private final GuiScreen parent;

    public AccountScreen(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        buttonList.clear();
        buttonList.add(new GuiButton(0, width / 2 - 70, height - 48, 140, 24, "BACK"));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 0) mc.displayGuiScreen(parent);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawRect(width / 2 - 190, 65, width / 2 + 190, height - 65, 0xE9090713);
        drawCenteredString(fontRendererObj, "WITCHONE ACCOUNTS", width / 2, 82, 0xFFE7D2FF);
        drawCenteredString(fontRendererObj, "Microsoft account: not connected", width / 2, 126, 0xFFFFC46B);
        drawCenteredString(fontRendererObj, "Offline profile: UI placeholder; local session switching is not wired yet.",
            width / 2, 151, 0xFFDBD0E8);
        drawCenteredString(fontRendererObj, "WitchOne account: waiting for the future WitchOne auth service.",
            width / 2, 176, 0xFFDBD0E8);
        drawCenteredString(fontRendererObj, "Microsoft sign-in must use the official authorization flow.",
            width / 2, 218, 0xFF9C8BAE);
        drawCenteredString(fontRendererObj, "Never enter or store your Microsoft password in this client.",
            width / 2, 234, 0xFFFFA0A0);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
