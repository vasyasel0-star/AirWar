package com.stxmods.airwar.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.opengl.GL11;

/** A copy of the picture drawn so far, for effects that bend it. */
final class ScreenCopy {
    private static TextureTarget copy;

    private ScreenCopy() {}

    /** Reads whatever framebuffer is bound (shader packs and GUI mods may use their own) and binds it back. */
    static int grab(GuiGraphics g) {
        g.flush();
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        int bound = GL11.glGetInteger(0x8CA6); // GL_DRAW_FRAMEBUFFER_BINDING
        if (copy == null || copy.width != main.width || copy.height != main.height) {
            if (copy != null) copy.destroyBuffers();
            copy = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX);
            copy.setFilterMode(9729);
        }
        GlStateManager._glBindFramebuffer(36008, bound);
        GlStateManager._glBindFramebuffer(36009, copy.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, main.width, main.height, 16384, 9728);
        copy.bindWrite(false);
        RenderSystem.colorMask(false, false, false, true); // make the copy opaque
        RenderSystem.clearColor(0.0f, 0.0f, 0.0f, 1.0f);
        RenderSystem.clear(16384, Minecraft.ON_OSX);
        RenderSystem.colorMask(true, true, true, true);
        GlStateManager._glBindFramebuffer(36160, bound);
        return copy.getColorTextureId();
    }
}
