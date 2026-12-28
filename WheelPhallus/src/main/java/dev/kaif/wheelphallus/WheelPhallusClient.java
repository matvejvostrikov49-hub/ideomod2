package dev.kaif.wheelphallus;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.lwjgl.glfw.GLFW;

public final class WheelPhallusClient implements ClientModInitializer {
    private static boolean enabled;
    private static final Identifier WOOD_TEXTURE = Identifier.ofVanilla("textures/block/oak_planks.png");
    private static final Identifier RED_TEXTURE = Identifier.ofVanilla("textures/block/redstone_block.png");
    private static final ModelPart RIDE = createRide();
    private static final ModelPart RED_END = createRedEnd();

    public static boolean isEnabled() {
        return enabled;
    }

    private static ModelPart createRide() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        // Main body: 64 model units = exactly four Minecraft blocks long.
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-8.0F, -8.0F, -32.0F, 16.0F, 16.0F, 64.0F), ModelTransform.NONE);

        // One full block on each side at the far end.
        root.addChild("leftSideBlock", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-24.0F, -8.0F, 16.0F, 16.0F, 16.0F, 16.0F), ModelTransform.NONE);
        root.addChild("rightSideBlock", ModelPartBuilder.create().uv(0, 0)
                .cuboid(8.0F, -8.0F, 16.0F, 16.0F, 16.0F, 16.0F), ModelTransform.NONE);

        return TexturedModelData.of(data, 64, 64).createModel();
    }

    private static ModelPart createRedEnd() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        // Red cap on the final half-block of the four-block body.
        root.addChild("redEnd", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-8.0F, -8.0F, 24.0F, 16.0F, 16.0F, 8.0F), ModelTransform.NONE);
        return TexturedModelData.of(data, 64, 64).createModel();
    }

    @Override
    public void onInitializeClient() {
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.wheelphallus.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.wheelphallus"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) {
                enabled = !enabled;
            }
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (!enabled || client.player == null || context.matrixStack() == null || context.consumers() == null) {
                return;
            }

            var player = client.player;
            var cameraPos = context.camera().getPos();
            MatrixStack matrices = context.matrixStack();

            matrices.push();
            matrices.translate(
                    player.getX() - cameraPos.x,
                    player.getY() - cameraPos.y + 0.75,
                    player.getZ() - cameraPos.z
            );
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-player.getYaw()));
            matrices.scale(0.0625F, 0.0625F, 0.0625F);

            RIDE.render(matrices,
                    context.consumers().getBuffer(RenderLayer.getEntityCutoutNoCull(WOOD_TEXTURE)),
                    0x00F000F0, OverlayTexture.DEFAULT_UV);
            RED_END.render(matrices,
                    context.consumers().getBuffer(RenderLayer.getEntityCutoutNoCull(RED_TEXTURE)),
                    0x00F000F0, OverlayTexture.DEFAULT_UV);

            matrices.pop();
        });
    }
}
