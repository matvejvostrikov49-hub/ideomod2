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
    private static final Identifier TEXTURE = Identifier.ofVanilla("textures/block/oak_planks.png");
    private static final ModelPart RIDE = createRide();

    public static boolean isEnabled() {
        return enabled;
    }

    private static ModelPart createRide() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-3.5F, -2.0F, -11.0F, 7.0F, 5.0F, 22.0F), ModelTransform.NONE);
        root.addChild("front", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-4.0F, -3.0F, -15.0F, 8.0F, 7.0F, 5.0F), ModelTransform.NONE);
        root.addChild("rear", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-3.0F, -1.0F, 10.0F, 6.0F, 4.0F, 4.0F), ModelTransform.NONE);
        root.addChild("leftWheelFront", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-9.0F, 1.0F, -8.0F, 3.0F, 6.0F, 6.0F), ModelTransform.NONE);
        root.addChild("rightWheelFront", ModelPartBuilder.create().uv(0, 0)
                .cuboid(6.0F, 1.0F, -8.0F, 3.0F, 6.0F, 6.0F), ModelTransform.NONE);
        root.addChild("leftWheelRear", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-9.0F, 1.0F, 5.0F, 3.0F, 6.0F, 6.0F), ModelTransform.NONE);
        root.addChild("rightWheelRear", ModelPartBuilder.create().uv(0, 0)
                .cuboid(6.0F, 1.0F, 5.0F, 3.0F, 6.0F, 6.0F), ModelTransform.NONE);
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

        // Use Fabric's supported world-render event instead of injecting into the player renderer.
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

            RIDE.render(
                    matrices,
                    context.consumers().getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE)),
                    0x00F000F0,
                    OverlayTexture.DEFAULT_UV
            );
            matrices.pop();
        });
    }
}
