/*
 * Copyright © Magnus Ihse Bursie 2026.
 * This file is released under LGPLv3. See LICENSE for full license details.
 */
package se.icus.mag.immersiveloading;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;

public class BackgroundRenderer {
    public void render(
            GuiGraphics graphics, int screenWidth, int screenHeight, int screenshotWidth, int screenshotHeight) {
        double scale = screenHeight / (double) screenshotHeight;
        int renderWidth = (int) Math.round(screenshotWidth * scale);
        int x = (screenWidth - renderWidth) / 2;

        // Black background in case scale does not match
        drawBlackBackground(graphics, screenWidth, screenHeight);
        drawScreenshotQuad(graphics, x, 0, renderWidth, screenHeight, screenshotWidth, screenshotHeight);

        graphics.flush();
    }

    private void drawBlackBackground(GuiGraphics graphics, int screenWidth, int screenHeight) {
        graphics.fill(0, 0, screenWidth, screenHeight, 0xFF000000);
    }

    private void drawScreenshotQuad(
            GuiGraphics graphics,
            int x,
            int y,
            int renderWidth,
            int renderHeight,
            int screenshotWidth,
            int screenshotHeight) {
        // Negative v height since the texture is upside down
        graphics.blit(
                RenderType::guiTextured,
                WorldScreenshot.SCREENSHOT,
                x,
                y,
                0.0F,
                (float) screenshotHeight,
                renderWidth,
                renderHeight,
                screenshotWidth,
                -screenshotHeight,
                screenshotWidth,
                screenshotHeight);
    }

    public void updateTexture(RenderTarget target) {
        GpuTexture source = target.getColorTexture();
        if (source == null) {
            throw new IllegalStateException("Tried to capture screenshot of an incomplete framebuffer");
        }

        GpuTextureSnapshot screenshot = new GpuTextureSnapshot(source);
        RenderSystem.getDevice()
                .createCommandEncoder()
                .copyTextureToTexture(source, screenshot.getTexture(), 0, 0, 0, 0, 0, target.width, target.height);
        Minecraft.getInstance().getTextureManager().register(WorldScreenshot.SCREENSHOT, screenshot);
    }

    private static class GpuTextureSnapshot extends AbstractTexture {
        GpuTextureSnapshot(GpuTexture source) {
            GpuDevice device = RenderSystem.getDevice();
            texture = device.createTexture(
                    WorldScreenshot.SCREENSHOT::toString,
                    source.getFormat(),
                    source.getWidth(0),
                    source.getHeight(0),
                    1);
            setFilter(false, false);
        }
    }
}
