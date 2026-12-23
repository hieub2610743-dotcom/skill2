package com.example.riftvfx.client;

import com.example.riftvfx.entity.RiftVfxEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.util.RenderUtils;

public class RiftVfxRenderer extends GeoEntityRenderer<RiftVfxEntity> {
    // Thong so do truc tiep tu rift_vfx.geo.json & rift_vfx.animation.json (don vi: block)
    private static final float BASE_RIFT_Y = 3.0f;            // rift_body pivot y = 48.0 px / 16
    private static final float BASE_RIFT_LENGTH = 3.0f;       // y: 24..72 -> 48.0 px / 16 (xoay -90X thanh truc Z)
    private static final float BASE_COIN_SPAWN_Y = 2.953125f; // ~47.25 px / 16 (tam xu luc xuat phat)
    private static final float BASE_COIN_MIN_Y = 0.059375f;   // 0.95 px / 16 (tam xu luc cham san goc)
    private static final float COIN_HALF_HEIGHT = 0.125f;     // ban kinh dung dong xu: 2.0 px / 16

    // Kich thuoc muc tieu (co the tuy chinh tai day)
    private static final float TARGET_RIFT_Y = 25.0f;         // vet nut lo lung cao 25 block so voi vi tri spawn
    private static final float TARGET_LENGTH = 20.0f;         // chieu dai vet nut (block)

    private static final float SCALE_LENGTH = TARGET_LENGTH / BASE_RIFT_LENGTH; // 20 / 3 ~= 6.6667f
    // Giu nguyen ti le texture goc (mat phang 10x20 block). Doi thanh 2.0f..3.0f neu muon khe hep hon.
    private static final float SCALE_WIDTH = SCALE_LENGTH;
    // Giu kich thuoc dong xu nguyen ban khong bi meo. Tang len 2.0f neu nhin tu duoi dat thay xu nho.
    private static final float COIN_SCALE = 1.0f;

    public RiftVfxRenderer(EntityRendererFactory.Context renderManager) {
        super(renderManager, new RiftVfxModel());
        this.shadowRadius = 0.0f;
    }

    @Override
    public RenderLayer getRenderType(RiftVfxEntity animatable, Identifier texture,
                                     @Nullable VertexConsumerProvider bufferSource, float partialTick) {
        return RenderLayer.getEntityTranslucentEmissive(texture);
    }

    @Override
    public void render(RiftVfxEntity entity, float entityYaw, float partialTick,
                       MatrixStack poseStack, VertexConsumerProvider bufferSource, int packedLight) {
        // Nam song song mat dat: giu co dinh theo huong yaw luc spawn (khong xoay theo camera)
        poseStack.push();
        poseStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-entityYaw));
        super.render(entity, 0.0f, partialTick, poseStack, bufferSource, LightmapTextureManager.MAX_LIGHT_COORDINATE);
        poseStack.pop();
    }

    @Override
    public void renderRecursively(
            MatrixStack poseStack,
            RiftVfxEntity animatable,
            GeoBone bone,
            RenderLayer renderType,
            VertexConsumerProvider bufferSource,
            VertexConsumer buffer,
            boolean isReRender,
            float partialTick,
            int packedLight,
            int packedOverlay,
            float red, float green, float blue, float alpha
    ) {
        String name = bone.getName();

        // 1. Vet nut (rift_body): nang tu y=3 len y=25 va keo dai thanh 20 block
        if (name.equals("rift_body")) {
            poseStack.push();
            poseStack.translate(0.0f, TARGET_RIFT_Y - BASE_RIFT_Y, 0.0f);
            RenderUtils.translateMatrixToBone(poseStack, bone);
            RenderUtils.translateToPivotPoint(poseStack, bone);
            RenderUtils.rotateMatrixAroundBone(poseStack, bone);
            RenderUtils.scaleMatrixForBone(poseStack, bone);
            poseStack.scale(SCALE_WIDTH, SCALE_LENGTH, 1.0f);
            RenderUtils.translateAwayFromPivotPoint(poseStack, bone);

            if (!bone.isHidden()) {
                this.renderCubesOfBone(poseStack, bone, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            }
            this.renderChildBones(poseStack, animatable, bone, renderType, bufferSource, buffer,
                    isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
            poseStack.pop();
            return;
        }

        // 2. Tia lua (nam trong rift_body -> sparks): giu vi tri doc theo vet nut 20 block, khu meo cube
        if (name.startsWith("spark_")) {
            poseStack.push();
            RenderUtils.translateMatrixToBone(poseStack, bone);
            RenderUtils.translateToPivotPoint(poseStack, bone);
            poseStack.scale(1.0f / SCALE_WIDTH, 1.0f / SCALE_LENGTH, 1.0f);
            RenderUtils.rotateMatrixAroundBone(poseStack, bone);
            RenderUtils.scaleMatrixForBone(poseStack, bone);
            RenderUtils.translateAwayFromPivotPoint(poseStack, bone);

            if (!bone.isHidden()) {
                this.renderCubesOfBone(poseStack, bone, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            }
            poseStack.pop();
            return;
        }

        // 3. Dong xu (coin_01..coin_44): anh xa chieu cao tu y=24.85 -> dung mat dat, giu tron xu khong meo
        if (name.startsWith("coin_")) {
            float groundY = animatable.getGroundOffsetY();
            float baseSpan = BASE_COIN_SPAWN_Y - BASE_COIN_MIN_Y;
            float targetMinY = groundY + COIN_HALF_HEIGHT * COIN_SCALE;
            float targetSpawnY = TARGET_RIFT_Y - 0.15f;
            float fallSpan = Math.max(0.25f, targetSpawnY - targetMinY);
            float scaleY = fallSpan / baseSpan;

            poseStack.push();
            poseStack.translate(0.0f, targetMinY - BASE_COIN_MIN_Y * scaleY, 0.0f);
            poseStack.scale(SCALE_WIDTH, scaleY, SCALE_LENGTH);
            RenderUtils.translateMatrixToBone(poseStack, bone);
            RenderUtils.translateToPivotPoint(poseStack, bone);
            poseStack.scale(COIN_SCALE / SCALE_WIDTH, COIN_SCALE / scaleY, COIN_SCALE / SCALE_LENGTH);
            RenderUtils.rotateMatrixAroundBone(poseStack, bone);
            RenderUtils.scaleMatrixForBone(poseStack, bone);
            RenderUtils.translateAwayFromPivotPoint(poseStack, bone);

            if (!bone.isHidden()) {
                this.renderCubesOfBone(poseStack, bone, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            }
            this.renderChildBones(poseStack, animatable, bone, renderType, bufferSource, buffer,
                    isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
            poseStack.pop();
            return;
        }

        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer,
                isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
