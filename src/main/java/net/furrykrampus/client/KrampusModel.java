package net.furrykrampus.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Мохнатый крампус: широкое тело (около 2 блоков), короткие толстые ножки, длинные лапы до земли,
 * большая голова с гривой, рожками и ушками. Текстура 128x128: мех на всём, лицо (красные глаза,
 * кривая улыбка с зубами) на передней грани головы.
 */
public class KrampusModel extends EntityModel<KrampusRenderState> {
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart earLeft;
    private final ModelPart earRight;

    public KrampusModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.earLeft = this.head.getChild("ear_left");
        this.earRight = this.head.getChild("ear_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Голова: лицо на передней грани (текстура 14,14). Грива сверху и сзади, борода снизу.
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-7.0F, -12.0F, -10.0F, 14.0F, 13.0F, 14.0F)
                        .texOffs(60, 0).addBox(-8.0F, -14.0F, -4.0F, 16.0F, 8.0F, 12.0F)
                        .texOffs(60, 22).addBox(-5.0F, 1.0F, -9.0F, 10.0F, 4.0F, 5.0F),
                PartPose.offset(0.0F, 2.0F, -8.0F));

        // Рожки: основание вверх и наружу, кончик загибается вперёд и внутрь.
        PartDefinition hornLeft = head.addOrReplaceChild("horn_left",
                CubeListBuilder.create().texOffs(0, 30).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(5.5F, -12.0F, -3.0F, 0.0F, 0.0F, 0.6F));
        hornLeft.addOrReplaceChild("horn_left_tip",
                CubeListBuilder.create().texOffs(14, 30).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.6F, 0.0F, -0.5F));
        PartDefinition hornRight = head.addOrReplaceChild("horn_right",
                CubeListBuilder.create().texOffs(0, 30).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(-5.5F, -12.0F, -3.0F, 0.0F, 0.0F, -0.6F));
        hornRight.addOrReplaceChild("horn_right_tip",
                CubeListBuilder.create().texOffs(14, 30).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.6F, 0.0F, 0.5F));

        // Мохнатые ушки по бокам головы, торчат наружу и вверх.
        head.addOrReplaceChild("ear_left",
                CubeListBuilder.create().texOffs(24, 30).addBox(0.0F, -5.0F, -1.5F, 6.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(6.5F, -6.0F, -1.0F, 0.0F, 0.0F, -0.5F));
        head.addOrReplaceChild("ear_right",
                CubeListBuilder.create().texOffs(24, 30).addBox(-6.0F, -5.0F, -1.5F, 6.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(-6.5F, -6.0F, -1.0F, 0.0F, 0.0F, 0.5F));

        // Туловище: широкое, с гривой на плечах, меховой юбкой на бёдрах, грудью и пучками на спине.
        root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-12.0F, -9.0F, -9.0F, 24.0F, 18.0F, 18.0F)
                        .texOffs(0, 78).addBox(-14.0F, -11.0F, -6.0F, 28.0F, 6.0F, 14.0F)
                        .texOffs(0, 40).addBox(-13.0F, 6.0F, -10.0F, 26.0F, 5.0F, 19.0F)
                        .texOffs(0, 100).addBox(-9.0F, -4.0F, -11.0F, 18.0F, 10.0F, 3.0F)
                        .texOffs(0, 115).addBox(-8.0F, -12.0F, 6.0F, 4.0F, 5.0F, 4.0F)
                        .texOffs(0, 115).addBox(2.0F, -13.0F, 5.0F, 5.0F, 5.0F, 4.0F)
                        .texOffs(0, 115).addBox(-3.0F, -4.0F, 9.0F, 5.0F, 5.0F, 3.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        // Длинные лапы: почти до земли, меховые манжеты.
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(88, 40).addBox(-3.5F, -2.0F, -3.5F, 7.0F, 22.0F, 7.0F)
                        .texOffs(88, 100).addBox(-4.5F, 10.0F, -4.5F, 9.0F, 9.0F, 9.0F),
                PartPose.offset(-15.5F, 1.0F, 0.0F));
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(88, 70).addBox(-3.5F, -2.0F, -3.5F, 7.0F, 22.0F, 7.0F)
                        .texOffs(88, 100).addBox(-4.5F, 10.0F, -4.5F, 9.0F, 9.0F, 9.0F),
                PartPose.offset(15.5F, 1.0F, 0.0F));

        // Короткие толстые ножки с мохнатыми «унтами».
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(44, 100).addBox(-5.0F, 0.0F, -5.0F, 10.0F, 7.0F, 10.0F)
                        .texOffs(44, 113).addBox(-5.5F, 3.0F, -5.5F, 11.0F, 4.0F, 11.0F),
                PartPose.offset(-6.5F, 17.0F, 0.0F));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(44, 100).addBox(-5.0F, 0.0F, -5.0F, 10.0F, 7.0F, 10.0F)
                        .texOffs(44, 113).addBox(-5.5F, 3.0F, -5.5F, 11.0F, 4.0F, 11.0F),
                PartPose.offset(6.5F, 17.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(KrampusRenderState state) {
        super.setupAnim(state);
        float walk = state.walkAnimationPos;
        float speed = state.walkAnimationSpeed;
        float age = state.ageInTicks;

        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;

        // Короткие ножки топают тяжело и неторопливо.
        float swing = Mth.cos(walk * 0.6662F) * 1.1F * speed;
        this.rightLeg.xRot = swing;
        this.leftLeg.xRot = -swing;

        if (state.aggressive) {
            // Бьёт: лапы подняты вперёд и по очереди бьют сверху вниз.
            float pound = Mth.sin(age * 0.5F) * 0.45F;
            this.rightArm.xRot = -1.2F - pound;
            this.leftArm.xRot = -1.2F + pound;
            this.rightArm.yRot = -0.15F;
            this.leftArm.yRot = 0.15F;
        } else {
            // Лапы свисают и качаются в такт шагам.
            float sway = Mth.sin(age * 0.07F) * 0.05F;
            this.rightArm.xRot = -swing * 0.7F + sway;
            this.leftArm.xRot = swing * 0.7F - sway;
            this.rightArm.yRot = 0.0F;
            this.leftArm.yRot = 0.0F;
        }
        this.rightArm.zRot = 0.06F;
        this.leftArm.zRot = -0.06F;

        // Ушки подёргиваются.
        float flap = Mth.sin(age * 0.11F) * 0.08F;
        this.earLeft.zRot = -0.5F - flap;
        this.earRight.zRot = 0.5F + flap;
    }
}
