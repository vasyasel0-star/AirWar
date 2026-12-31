package com.stxmods.airwar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.stxmods.airwar.AirWar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.joml.Matrix4f;

import java.util.Random;

/**
 * First-person remote: renders the user's real remote_control_3d.json model
 * and paints LINKED / SIGNAL LOST status directly onto its "screen_glass" face.
 */
@EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class RemoteRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation MODEL_ID = ResourceLocation.fromNamespaceAndPath(AirWar.ID, "item/remote_control_3d");
    private static final int FULL = 0x00F000F0;
    private static final int W = 96;
    private static final int H = 64;
    private static RemoteRenderer instance;
    private final Random random = new Random();

    private RemoteRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static RemoteRenderer get() {
        if (instance == null) instance = new RemoteRenderer();
        return instance;
    }

    @SubscribeEvent
    public static void registerModel(ModelEvent.RegisterAdditional event) {
        event.register(ModelResourceLocation.standalone(MODEL_ID));
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        BakedModel body = mc.getModelManager().getModel(ModelResourceLocation.standalone(MODEL_ID));
        mc.getItemRenderer().renderModelLists(body, stack, light, overlay, pose, buffers.getBuffer(Sheets.cutoutBlockSheet()));

        // The status belongs to this player only
        if (!context.firstPerson() && (mc.player == null || (stack != mc.player.getMainHandItem() && stack != mc.player.getOffhandItem()))) {
            return;
        }
        RemoteLinkState.Mode mode = RemoteLinkState.mode();
        if (mode == RemoteLinkState.Mode.IDLE) {
            return;
        }
        float fade = RemoteLinkState.fadeAlpha();
        if (fade < 0.05F) {
            return;
        }
        boolean linked = mode == RemoteLinkState.Mode.LINKED;
        pose.pushPose();
        // Exact front face of "screen_glass" in remote_control_3d.json
        pose.translate(3.9F / 16.0F, 10.0F / 16.0F, 9.68F / 16.0F);
        float scale = 8.2F / 16.0F / W;
        pose.scale(scale, -scale, scale);
        Matrix4f m = pose.last().pose();
        VertexConsumer out = buffers.getBuffer(RenderType.textBackground());
        int frameColor = linked ? 0x22C55E : 0xEF4444;
        rect(out, m, 0, 0, W, H, 0.0F, 0xFF000000 | 0x05080B);
        rect(out, m, 0, 0, W, 2, 0.2F, shade(frameColor, fade));
        rect(out, m, 0, H - 2, W, H, 0.2F, shade(frameColor, fade));
        rect(out, m, 0, 2, 2, H - 2, 0.2F, shade(frameColor, fade));
        rect(out, m, W - 2, 2, W, H - 2, 0.2F, shade(frameColor, fade));
        if (!linked) {
            this.random.setSeed(System.currentTimeMillis() / 40L);
            for (int i = 0; i < 34; i++) {
                int x = 2 + this.random.nextInt(W - 18);
                int y = 2 + this.random.nextInt(H - 5);
                int gray = 90 + this.random.nextInt(150);
                rect(out, m, x, y, x + 2 + this.random.nextInt(14), y + 1, 0.4F, shade(gray * 0x010101, fade));
            }
            rect(out, m, 2, 26, W - 2, 39, 0.6F, shade(0x3A0C0C, fade));
        } else {
            int bars = Math.min(4, 1 + (int) (RemoteLinkState.progress() * 10.0F));
            for (int i = 0; i < bars; i++) {
                rect(out, m, 38 + i * 6, 20 - i * 4, 42 + i * 6, 22, 0.4F, shade(0x38E58C, fade));
            }
        }
        Font font = mc.font;
        String text = Component.translatable(linked ? "hud.airwar.remote.linked_short" : "hud.airwar.remote.lost_short").getString();
        pose.translate(0.0F, 0.0F, 1.0F);
        font.drawInBatch(text, (W - font.width(text)) / 2.0F, 29.0F, shade(linked ? 0x38E58C : 0xFF6060, fade), false,
                pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, FULL);
        pose.popPose();
    }

    private static int shade(int rgb, float fade) {
        int r = (int) (5 + ((rgb >> 16 & 255) - 5) * fade);
        int g = (int) (8 + ((rgb >> 8 & 255) - 8) * fade);
        int b = (int) (11 + ((rgb & 255) - 11) * fade);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static void rect(VertexConsumer out, Matrix4f m, float x0, float y0, float x1, float y1, float z, int argb) {
        int a = argb >>> 24;
        int r = argb >> 16 & 255;
        int gr = argb >> 8 & 255;
        int b = argb & 255;
        out.addVertex(m, x0, y0, z).setColor(r, gr, b, a).setLight(FULL);
        out.addVertex(m, x0, y1, z).setColor(r, gr, b, a).setLight(FULL);
        out.addVertex(m, x1, y1, z).setColor(r, gr, b, a).setLight(FULL);
        out.addVertex(m, x1, y0, z).setColor(r, gr, b, a).setLight(FULL);
    }
}
