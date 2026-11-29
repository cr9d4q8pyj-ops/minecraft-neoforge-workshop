package com.vicoleagues.betterpets.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vicoleagues.betterpets.pet.PetDecorations;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.DyeColor;

/** One blanket style, fitted to each species; all colors use vanilla wool textures. */
public final class PetCarpetLayer<T extends TamableAnimal, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[16];
    static {
        for (var color : DyeColor.values()) TEXTURES[color.getId()] = ResourceLocation.withDefaultNamespace(
                "textures/block/" + color.getName() + "_wool.png");
    }
    private final M poseModel;
    private final ModelPart animatedBody;
    private final ModelPart blanket;
    public PetCarpetLayer(RenderLayerParent<T, M> parent, M poseModel, ModelPart body, boolean cat) {
        super(parent);
        this.poseModel = poseModel;
        this.animatedBody = body;
        this.blanket = createBlanket(cat);
    }
    private static ModelPart createBlanket(boolean cat) {
        // Body-local positive Z points up when standing; the side panels extend towards negative Z.
        float halfWidth = cat ? 2.3F : 3.4F;
        float start = cat ? 6.0F : -1.0F;
        float length = cat ? 9.0F : 7.5F;
        float back = cat ? -1.6F : 3.4F;
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("blanket", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-halfWidth, start, back, halfWidth * 2, length, 0.35F)
                .texOffs(0, 0).addBox(-halfWidth - 0.2F, start, back - 2.7F, 0.35F, length, 3.0F)
                .texOffs(0, 0).addBox(halfWidth - 0.15F, start, back - 2.7F, 0.35F, length, 3.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 16, 16).bakeRoot().getChild("blanket");
    }
    @Override
    public void render(PoseStack stack, MultiBufferSource buffers, int light, T pet,
            float limbSwing, float limbAmount, float partialTick, float age, float yaw, float pitch) {
        int color = PetDecorations.colorId(pet);
        if (color < 0 || color >= TEXTURES.length || !pet.isTame() || pet.isInvisible()) return;
        getParentModel().copyPropertiesTo(poseModel);
        poseModel.prepareMobModel(pet, limbSwing, limbAmount, partialTick);
        poseModel.setupAnim(pet, limbSwing, limbAmount, age, yaw, pitch);
        blanket.copyFrom(animatedBody);
        stack.pushPose();
        if (pet.isBaby()) {
            stack.scale(0.5F, 0.5F, 0.5F);
            stack.translate(0, 1.5, 0);
        }
        blanket.render(stack, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURES[color])),
                light, OverlayTexture.NO_OVERLAY, -1);
        stack.popPose();
    }
}
