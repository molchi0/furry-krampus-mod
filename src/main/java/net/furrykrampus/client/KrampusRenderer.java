package net.furrykrampus.client;

import net.furrykrampus.FurryKrampusMod;
import net.furrykrampus.entity.FurryKrampus;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class KrampusRenderer extends MobRenderer<FurryKrampus, KrampusRenderState, KrampusModel> {
    private static final Identifier TEXTURE = FurryKrampusMod.id("textures/entity/furry_krampus.png");

    public KrampusRenderer(EntityRendererProvider.Context context) {
        // Модель запекается напрямую, без регистрации слоя: так меньше зависимостей от API Fabric.
        super(context, new KrampusModel(KrampusModel.createBodyLayer().bakeRoot()), 1.3F);
    }

    @Override
    public KrampusRenderState createRenderState() {
        return new KrampusRenderState();
    }

    @Override
    public void extractRenderState(FurryKrampus entity, KrampusRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.aggressive = entity.isAggressive();
    }

    @Override
    public Identifier getTextureLocation(KrampusRenderState state) {
        return TEXTURE;
    }
}
