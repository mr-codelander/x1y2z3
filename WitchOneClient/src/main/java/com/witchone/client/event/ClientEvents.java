package com.witchone.client.event;

import com.witchone.client.config.ClientConfig;
import com.witchone.client.gui.ClickGuiScreen;
import com.witchone.client.gui.HudEditorScreen;
import com.witchone.client.module.ModuleManager;
import com.witchone.client.util.KeyBindings;
import com.witchone.client.util.WindowIcon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent.MouseInputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.lang.reflect.Field;

public final class ClientEvents {
    private final Deque<Long> leftClicks = new ArrayDeque<Long>();
    private final Deque<Long> rightClicks = new ArrayDeque<Long>();

    private static Field tntFuseField;
    private static boolean tntFuseLookupDone;

    private float oldGamma = -1.0F;
    private float oldFov = -1.0F;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        WindowIcon.applyIfPossible();

        if (mc.currentScreen == null) {
            if (KeyBindings.MODULES.isPressed()) {
                mc.displayGuiScreen(new ClickGuiScreen(null));
            } else if (KeyBindings.HUD_EDITOR.isPressed()) {
                mc.displayGuiScreen(new HudEditorScreen(null));
            }
        }

        if (mc.thePlayer == null || mc.theWorld == null) {
            restoreGamma(mc);
            restoreFov(mc);
            return;
        }

        updateFullBright(mc);
        updateZoom(mc);

        if (ModuleManager.isEnabled("timechanger")) {
            mc.theWorld.setWorldTime(6000L);
        }
        if (ModuleManager.isEnabled("weatherchanger")) {
            mc.theWorld.setRainStrength(0.0F);
            mc.theWorld.setThunderStrength(0.0F);
        }
    }

    private void updateFullBright(Minecraft mc) {
        if (ModuleManager.isEnabled("fullbright")) {
            if (oldGamma < 0.0F) oldGamma = mc.gameSettings.gammaSetting;
            mc.gameSettings.gammaSetting = 100.0F;
        } else {
            restoreGamma(mc);
        }
    }

    private void restoreGamma(Minecraft mc) {
        if (oldGamma >= 0.0F) {
            mc.gameSettings.gammaSetting = oldGamma;
            oldGamma = -1.0F;
        }
    }

    private void updateZoom(Minecraft mc) {
        boolean zooming = ModuleManager.isEnabled("zoom") && KeyBindings.ZOOM.isKeyDown();
        if (zooming) {
            if (oldFov < 0.0F) oldFov = mc.gameSettings.fovSetting;
            mc.gameSettings.fovSetting = Math.max(10.0F, oldFov * 0.25F);
        } else {
            restoreFov(mc);
        }
    }

    private void restoreFov(Minecraft mc) {
        if (oldFov >= 0.0F) {
            mc.gameSettings.fovSetting = oldFov;
            oldFov = -1.0F;
        }
    }

    @SubscribeEvent
    public void onMouseInput(MouseInputEvent event) {
        if (Minecraft.getMinecraft().currentScreen != null) return;
        int button = Mouse.getEventButton();
        if (button < 0 || !Mouse.getEventButtonState()) return;

        long now = System.currentTimeMillis();
        if (button == 0) leftClicks.addLast(now);
        if (button == 1) rightClicks.addLast(now);
        trimClicks(now);
    }

    @SubscribeEvent
    public void onOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (event.type == RenderGameOverlayEvent.ElementType.CROSSHAIRS
            && ModuleManager.isEnabled("crosshair")) {
            event.setCanceled(true);
            ScaledResolution resolution = new ScaledResolution(Minecraft.getMinecraft());
            int centerX = resolution.getScaledWidth() / 2;
            int centerY = resolution.getScaledHeight() / 2;
            int color = 0xFFE06BFF;
            Gui.drawRect(centerX - 7, centerY - 1, centerX - 3, centerY + 1, color);
            Gui.drawRect(centerX + 3, centerY - 1, centerX + 7, centerY + 1, color);
            Gui.drawRect(centerX - 1, centerY - 7, centerX + 1, centerY - 3, color);
            Gui.drawRect(centerX - 1, centerY + 3, centerX + 1, centerY + 7, color);
        }
    }

    @SubscribeEvent
    public void onOverlayText(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;

        trimClicks(System.currentTimeMillis());
        List<String> lines = new ArrayList<String>();

        if (ModuleManager.isEnabled("cps")) {
            lines.add("CPS: " + leftClicks.size() + " | " + rightClicks.size());
        }
        if (ModuleManager.isEnabled("fps")) {
            lines.add("FPS: " + Minecraft.getDebugFPS());
        }
        if (ModuleManager.isEnabled("coordinates")) {
            lines.add(String.format("XYZ: %.1f  %.1f  %.1f",
                mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ));
        }
        if (ModuleManager.isEnabled("ping")) {
            int ping = -1;
            try {
                if (mc.getNetHandler() != null && mc.thePlayer.getUniqueID() != null
                    && mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID()) != null) {
                    ping = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID()).getResponseTime();
                }
            } catch (Exception ignored) {
            }
            lines.add(ping >= 0 ? "PING: " + ping + " ms" : "PING: --");
        }
        if (ModuleManager.isEnabled("tnttimer")) {
            String tnt = getNearestTntText(mc);
            if (tnt != null) lines.add(tnt);
        }
        if (ModuleManager.isEnabled("potions")) {
            for (Object object : mc.thePlayer.getActivePotionEffects()) {
                PotionEffect effect = (PotionEffect) object;
                Potion potion = Potion.potionTypes[effect.getPotionID()];
                if (potion != null) {
                    String name = StatCollector.translateToLocal(potion.getName());
                    lines.add(name + " " + Potion.getDurationString(effect));
                }
            }
        }

        int x = ClientConfig.hudX;
        int y = ClientConfig.hudY;
        int maxWidth = 0;
        for (String line : lines) maxWidth = Math.max(maxWidth, mc.fontRendererObj.getStringWidth(line));
        if (ClientConfig.hudBackground && !lines.isEmpty()) {
            Gui.drawRect(x - 4, y - 4, x + maxWidth + 5, y + lines.size() * 11 + 3, 0x870A0615);
            Gui.drawRect(x - 4, y - 4, x + maxWidth + 5, y - 3, 0xFF9E35D2);
        }
        int lineY = y;
        for (String line : lines) {
            mc.fontRendererObj.drawStringWithShadow(line, x, lineY, 0xFFE8D9FF);
            lineY += 11;
        }

        if (ModuleManager.isEnabled("scoreboard")) drawCompactScoreboard(mc);
        if (ModuleManager.isEnabled("keystrokes")) drawKeystrokes(mc);
    }

    private void drawKeystrokes(Minecraft mc) {
        ScaledResolution resolution = new ScaledResolution(mc);
        int x = resolution.getScaledWidth() - 92;
        int y = resolution.getScaledHeight() - 86;
        drawKeyBox(x + 28, y, "W", Keyboard.isKeyDown(Keyboard.KEY_W));
        drawKeyBox(x, y + 28, "A", Keyboard.isKeyDown(Keyboard.KEY_A));
        drawKeyBox(x + 28, y + 28, "S", Keyboard.isKeyDown(Keyboard.KEY_S));
        drawKeyBox(x + 56, y + 28, "D", Keyboard.isKeyDown(Keyboard.KEY_D));
        drawKeyBox(x, y + 56, "L", Mouse.isButtonDown(0));
        drawKeyBox(x + 28, y + 56, "R", Mouse.isButtonDown(1));
        drawKeyBox(x + 56, y + 56, "SP", Keyboard.isKeyDown(Keyboard.KEY_SPACE));
    }

    private void drawKeyBox(int x, int y, String label, boolean pressed) {
        int fill = pressed ? 0xFF6922A2 : 0xAA100A1D;
        int border = pressed ? 0xFFE06BFF : 0xFF70577E;
        Gui.drawRect(x, y, x + 25, y + 23, fill);
        Gui.drawRect(x, y, x + 25, y + 1, border);
        Gui.drawRect(x, y + 22, x + 25, y + 23, border);
        Minecraft.getMinecraft().fontRendererObj.drawString(label, x + 5, y + 7, 0xFFFFFFFF);
    }

    private void drawCompactScoreboard(Minecraft mc) {
        try {
            Scoreboard scoreboard = mc.theWorld.getScoreboard();
            ScoreObjective objective = scoreboard.getObjectiveInDisplaySlot(1);
            if (objective == null) return;

            List<Score> scores = new ArrayList<Score>(scoreboard.getSortedScores(objective));
            Collections.reverse(scores);
            ScaledResolution resolution = new ScaledResolution(mc);
            int x = resolution.getScaledWidth() - 112;
            int y = 12;
            mc.fontRendererObj.drawStringWithShadow(objective.getDisplayName(), x, y, 0xFFE8C9FF);
            y += 13;

            int shown = 0;
            for (Score score : scores) {
                if (score.getPlayerName().startsWith("#")) continue;
                mc.fontRendererObj.drawStringWithShadow(score.getPlayerName() + ": " + score.getScorePoints(),
                    x, y, 0xFFFFFFFF);
                y += 11;
                if (++shown >= 8) break;
            }
        } catch (Exception ignored) {
        }
    }

    private String getNearestTntText(Minecraft mc) {
        EntityTNTPrimed nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (entity instanceof EntityTNTPrimed) {
                double distance = entity.getDistanceSqToEntity(mc.thePlayer);
                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    nearest = (EntityTNTPrimed) entity;
                }
            }
        }
        if (nearest == null || nearestDistance > 64.0D) return null;
        int fuse = readTntFuse(nearest);
        if (fuse < 0) return "TNT: --";
        double seconds = Math.max(0.0D, fuse / 20.0D);
        return String.format("TNT: %.1fs", seconds);
    }

    private int readTntFuse(EntityTNTPrimed tnt) {
        if (!tntFuseLookupDone) {
            tntFuseLookupDone = true;
            String[] candidates = new String[] {"fuse", "fuseTicks", "field_70516_a", "a"};
            for (String candidate : candidates) {
                try {
                    tntFuseField = EntityTNTPrimed.class.getDeclaredField(candidate);
                    tntFuseField.setAccessible(true);
                    break;
                } catch (Exception ignored) {
                }
            }
        }
        if (tntFuseField == null) return -1;
        try {
            return tntFuseField.getInt(tnt);
        } catch (Exception ignored) {
            return -1;
        }
    }

    private void trimClicks(long now) {
        while (!leftClicks.isEmpty() && now - leftClicks.peekFirst() > 1000L) leftClicks.removeFirst();
        while (!rightClicks.isEmpty() && now - rightClicks.peekFirst() > 1000L) rightClicks.removeFirst();
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (!ModuleManager.isEnabled("hitboxplus")) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) return;

        RenderManager renderManager = mc.getRenderManager();
        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glLineWidth(1.7F);
        GL11.glColor4f(0.78F, 0.20F, 1.0F, 0.92F);

        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (!(entity instanceof EntityPlayer) || entity == mc.thePlayer || entity.isInvisible()) continue;
            AxisAlignedBB box = entity.getEntityBoundingBox().expand(0.06D, 0.06D, 0.06D)
                .offset(
    -mc.getRenderManager().viewerPosX,
    -mc.getRenderManager().viewerPosY,
    -mc.getRenderManager().viewerPosZ
);
        }

        GL11.glDepthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private void drawBoundingBox(AxisAlignedBB box) {
        double x1 = box.minX, y1 = box.minY, z1 = box.minZ;
        double x2 = box.maxX, y2 = box.maxY, z2 = box.maxZ;

        GL11.glBegin(GL11.GL_LINES);
        line(x1, y1, z1, x2, y1, z1);
        line(x2, y1, z1, x2, y1, z2);
        line(x2, y1, z2, x1, y1, z2);
        line(x1, y1, z2, x1, y1, z1);

        line(x1, y2, z1, x2, y2, z1);
        line(x2, y2, z1, x2, y2, z2);
        line(x2, y2, z2, x1, y2, z2);
        line(x1, y2, z2, x1, y2, z1);

        line(x1, y1, z1, x1, y2, z1);
        line(x2, y1, z1, x2, y2, z1);
        line(x2, y1, z2, x2, y2, z2);
        line(x1, y1, z2, x1, y2, z2);
        GL11.glEnd();
    }

    private void line(double x1, double y1, double z1, double x2, double y2, double z2) {
        GL11.glVertex3d(x1, y1, z1);
        GL11.glVertex3d(x2, y2, z2);
    }
}
