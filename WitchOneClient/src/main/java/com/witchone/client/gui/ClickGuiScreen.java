package com.witchone.client.gui;

import com.witchone.client.module.ClientModule;
import com.witchone.client.module.FeatureStatus;
import com.witchone.client.module.ModuleCategory;
import com.witchone.client.module.ModuleManager;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;
import java.util.List;

public final class ClickGuiScreen extends GuiScreen {
    private final GuiScreen parent;
    private ModuleCategory selected = ModuleCategory.HUD;

    public ClickGuiScreen(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawRect(18, 18, width - 18, height - 18, 0xE9090713);
        drawRect(18, 18, width - 18, 45, 0xFF211038);
        drawString(fontRendererObj, "WITCHONE  /  MODULES", 30, 28, 0xFFE9D9FF);
        drawString(fontRendererObj, "Right Shift: open modules", width - 180, 28, 0xFFB79ACD);

        int categoryY = 62;
        for (ModuleCategory category : ModuleCategory.values()) {
            boolean active = category == selected;
            int color = active ? 0xFFB52EFF : 0xFF5C456F;
            drawRect(28, categoryY - 5, 147, categoryY + 18, active ? 0xFF32154A : 0xFF171020);
            drawString(fontRendererObj, category.getDisplayName(), 38, categoryY + 2, active ? 0xFFFFFFFF : 0xFFBDAEC8);
            categoryY += 31;
        }

        drawRect(160, 54, width - 30, height - 32, 0xAA120C1E);
        drawString(fontRendererObj, selected.getDisplayName().toUpperCase() + " MODULES", 176, 64, 0xFFE5C8FF);

        List<ClientModule> modules = ModuleManager.getModules(selected);
        int rowY = 86;
        for (ClientModule module : modules) {
            int rowBottom = rowY + 34;
            drawRect(172, rowY, width - 44, rowBottom, 0xCC21182D);
            int stateColor;
            String state;
            if (module.getStatus() == FeatureStatus.PLANNED) {
                stateColor = 0xFFFFB45C;
                state = "IN DEV";
            } else if (module.isEnabled()) {
                stateColor = 0xFF68E69A;
                state = "ON";
            } else {
                stateColor = 0xFF9B8AA8;
                state = "OFF";
            }
            drawString(fontRendererObj, module.getName(), 184, rowY + 5, 0xFFF4ECFF);
            drawString(fontRendererObj, module.getDescription(), 184, rowY + 19, 0xFFB7A9C6);
            drawString(fontRendererObj, state, width - 101, rowY + 11, stateColor);
            rowY += 39;
        }

        drawString(fontRendererObj, "Click a row to toggle READY/EXPERIMENTAL modules. Planned items are locked.",
            30, height - 29, 0xFF9E8DAE);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0) {
            int categoryY = 57;
            for (ModuleCategory category : ModuleCategory.values()) {
                if (mouseX >= 28 && mouseX <= 147 && mouseY >= categoryY && mouseY <= categoryY + 23) {
                    selected = category;
                    return;
                }
                categoryY += 31;
            }

            List<ClientModule> modules = ModuleManager.getModules(selected);
            int rowY = 86;
            for (ClientModule module : modules) {
                if (mouseX >= 172 && mouseX <= width - 44 && mouseY >= rowY && mouseY <= rowY + 34) {
                    ModuleManager.toggle(module.getId());
                    return;
                }
                rowY += 39;
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1) {
            mc.displayGuiScreen(parent);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }
}
