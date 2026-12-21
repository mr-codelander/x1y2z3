package com.witchone.client.gui;

import com.witchone.client.util.WitchOneResources;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;

public final class MainMenuScreen extends GuiScreen {
    private static final int SINGLEPLAYER = 1;
    private static final int MULTIPLAYER = 2;
    private static final int SETTINGS = 3;
    private static final int ACCOUNTS = 4;
    private static final int HUD = 5;
    private static final int MODULES = 6;
    private static final int CLOSE = 7;

    @Override
    public void initGui() {
        buttonList.clear();
        int center = width / 2;
        int buttonY = height - 76;

        buttonList.add(new WitchButton(SINGLEPLAYER, center - 166, buttonY, 156, 34, "SINGLEPLAYER"));
        buttonList.add(new WitchButton(MULTIPLAYER, center + 10, buttonY, 156, 34, "MULTIPLAYER"));

        int top = 12;
        buttonList.add(new WitchButton(MODULES, width - 294, top, 58, 25, "MOD"));
        buttonList.add(new WitchButton(HUD, width - 230, top, 52, 25, "HUD"));
        buttonList.add(new WitchButton(ACCOUNTS, width - 172, top, 58, 25, "ACC"));
        buttonList.add(new WitchButton(SETTINGS, width - 108, top, 58, 25, "SET"));
        buttonList.add(new WitchButton(CLOSE, width - 42, top, 30, 25, "X"));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawBackgroundImage();
        drawGradientRect(0, height - 112, width, height, 0x00000000, 0xB8000611);
        drawCenteredString(fontRendererObj, "CUSTOM CLIENT  •  MINECRAFT 1.8.9", width / 2, height - 119, 0xFFE0D4FF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawBackgroundImage() {
        Minecraft.getMinecraft().getTextureManager().bindTexture(WitchOneResources.BACKGROUND);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        drawModalRectWithCustomSizedTexture(0, 0, 0, 0, width, height, width, height);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case SINGLEPLAYER:
                mc.displayGuiScreen(new GuiSelectWorld(this));
                break;
            case MULTIPLAYER:
                mc.displayGuiScreen(new GuiMultiplayer(this));
                break;
            case SETTINGS:
                mc.displayGuiScreen(new SettingsScreen(this));
                break;
            case ACCOUNTS:
                mc.displayGuiScreen(new AccountScreen(this));
                break;
            case HUD:
                mc.displayGuiScreen(new HudEditorScreen(this));
                break;
            case MODULES:
                mc.displayGuiScreen(new ClickGuiScreen(this));
                break;
            case CLOSE:
                mc.shutdown();
                break;
            default:
                break;
        }
    }

    private static final class WitchButton extends GuiButton {
        WitchButton(int id, int x, int y, int width, int height, String text) {
            super(id, x, y, width, height, text);
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY) {
            if (!visible) return;
            boolean hovered = mouseX >= xPosition && mouseY >= yPosition
                && mouseX < xPosition + width && mouseY < yPosition + height;
            int fill = hovered ? 0xEE4B138B : 0xCC120A24;
            int border = hovered ? 0xFFCB42FF : 0xFF7022A7;
            drawRect(xPosition, yPosition, xPosition + width, yPosition + height, fill);
            drawRect(xPosition, yPosition, xPosition + width, yPosition + 1, border);
            drawRect(xPosition, yPosition + height - 1, xPosition + width, yPosition + height, border);
            drawRect(xPosition, yPosition, xPosition + 1, yPosition + height, border);
            drawRect(xPosition + width - 1, yPosition, xPosition + width, yPosition + height, border);
            int color = enabled ? (hovered ? 0xFFFFFFFF : 0xFFE8DFFF) : 0xFF777777;
            drawCenteredString(mc.fontRendererObj, displayString, xPosition + width / 2,
                yPosition + (height - 8) / 2, color);
        }
    }
}
