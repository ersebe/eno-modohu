package de.eno;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = EnoMod.MODID, value = Dist.CLIENT)
public class EnoClient {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("eno", "eno"), "main");
    static final Identifier TEXTUR = Identifier.fromNamespaceAndPath("eno", "textures/entity/eno.png");

    @SubscribeEvent
    public static void layer(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(LAYER, () -> {
            MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0F);
            PartDefinition root = mesh.getRoot();
            PartDefinition kopf = root.addOrReplaceChild("head", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F, new CubeDeformation(1.2F))
                    .texOffs(56, 0).addBox(-6.2F, -6F, -0.5F, 1F, 2F, 1F)
                    .texOffs(56, 0).addBox(5.2F, -6F, -0.5F, 1F, 2F, 1F), PartPose.ZERO);
            kopf.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
            root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48)
                    .addBox(-1F, -2F, -2F, 4F, 12F, 4F), PartPose.offset(5F, 2F, 0F));
            root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48)
                    .addBox(-2F, 0F, -2F, 4F, 12F, 4F), PartPose.offset(1.9F, 12F, 0F));
            return LayerDefinition.create(mesh, 64, 64);
        });
    }

    @SubscribeEvent
    public static void renderer(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(EnoMod.ENO.get(), ctx ->
                new HumanoidMobRenderer<EnoEntity, HumanoidRenderState, HumanoidModel<HumanoidRenderState>>(ctx, new HumanoidModel<>(ctx.bakeLayer(LAYER)), 0.3F) {
                    @Override
                    public HumanoidRenderState createRenderState() { return new HumanoidRenderState(); }

                    @Override
                    public Identifier getTextureLocation(HumanoidRenderState zustand) { return TEXTUR; }

                    @Override
                    protected void scale(HumanoidRenderState zustand, PoseStack pose) { pose.scale(0.65F, 0.65F, 0.65F); }
                });
    }
}
