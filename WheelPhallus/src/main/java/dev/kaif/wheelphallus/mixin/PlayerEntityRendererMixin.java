package dev.kaif.wheelphallus.mixin;

import dev.kaif.wheelphallus.WheelPhallusClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
    private static final ModelPart WHEEL_RIDE = createRide();
    private static final Identifier TEXTURE = Identifier.ofVanilla("textures/block/oak_planks.png");

    private static ModelPart createRide() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-3.5F, -2.0F, -11.0F, 7.0F, 5.0F, 22.0F), ModelTransform.NONE);
        root.addChild("front", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -3.0F, -15.0F, 8.0F, 7.0F, 5.0F), ModelTransform.NONE);
        root.addChild("rear", ModelPartBuilder.create().uv(0, 0).cuboid(-3.0F, -1.0F, 10.0F, 6.0F, 4.0F, 4.0F), ModelTransform.NONE);
        root.addChild("leftWheelFront", ModelPartBuilder.create().uv(0, 0).cuboid(-9.0F, 1.0F, -8.0F, 3.0F, 6.0F, 6.0F), ModelTransform.NONE);
        root.addChild("rightWheelFront", ModelPartBuilder.create().uv(0, 0).cuboid(6.0F, 1.0F, -8.0F, 3.0F, 6.0F, 6.0F), ModelTransform.NONE);
        root.addChild("leftWheelRear", ModelPartBuilder.create().uv(0, 0).cuboid(-9.0F, 1.0F, 5.0F, 3.0F, 6.0F, 6.0F), ModelTransform.NONE);
        root.addChild("rightWheelRear", ModelPartBuilder.create().uv(0, 0).cuboid(6.0F, 1.0F, 5.0F, 3.0F, 6.0F, 6.0F), ModelTransform.NONE);
        return TexturedModelData.of(data, 64, 64).createModel();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void wheelphallus$render(AbstractClientPlayerEntity player, float yaw, float tickDelta,
                                     MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                     int light, CallbackInfo ci) {
        if (!WheelPhallusClient.isEnabled() || player != net.minecraft.client.MinecraftClient.getInstance().player) return;
        matrices.push();
        matrices.translate(0.0, 0.15, 0.0);
        matrices.scale(0.0625F, 0.0625F, 0.0625F);
        WHEEL_RIDE.render(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE)), light,  OverlayTexture.DEFAULT_UV);
        matrices.pop();
    }
}
