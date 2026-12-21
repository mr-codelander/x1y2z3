package com.witchone.client.util;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.Display;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;

public final class WindowIcon {
    private static boolean applied;

    private WindowIcon() {}

    public static void applyIfPossible() {
        if (applied || !Display.isCreated()) return;
        try {
            ByteBuffer small = readIcon("/assets/witchone/textures/gui/icon16.png");
            ByteBuffer large = readIcon("/assets/witchone/textures/gui/icon32.png");
            if (small != null && large != null) {
                Display.setIcon(new ByteBuffer[] { large, small });
                applied = true;
            }
        } catch (Throwable ignored) {
            // Some window managers do not support runtime icon changes.
        }
    }

    private static ByteBuffer readIcon(String path) throws Exception {
        InputStream input = WindowIcon.class.getResourceAsStream(path);
        if (input == null) return null;
        BufferedImage image;
        try {
            image = ImageIO.read(input);
        } finally {
            input.close();
        }
        if (image == null) return null;

        ByteBuffer buffer = BufferUtils.createByteBuffer(image.getWidth() * image.getHeight() * 4);
        for (int y = image.getHeight() - 1; y >= 0; y--) {
            for (int x = 0; x < image.getWidth(); x++) {
                int pixel = image.getRGB(x, y);
                buffer.put((byte) ((pixel >> 16) & 0xFF));
                buffer.put((byte) ((pixel >> 8) & 0xFF));
                buffer.put((byte) (pixel & 0xFF));
                buffer.put((byte) ((pixel >> 24) & 0xFF));
            }
        }
        buffer.flip();
        return buffer;
    }
}
