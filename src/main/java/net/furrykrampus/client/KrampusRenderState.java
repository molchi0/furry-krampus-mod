package net.furrykrampus.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Состояние для отрисовки: бьёт ли крампус (тогда поднимает лапы). */
public class KrampusRenderState extends LivingEntityRenderState {
    public boolean aggressive;
}
