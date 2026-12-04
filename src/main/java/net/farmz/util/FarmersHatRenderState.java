package net.farmz.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

@Environment(EnvType.CLIENT)
public class FarmersHatRenderState {

    public static final RenderStateDataKey<Boolean> FARMERS_HAT_FOIL = RenderStateDataKey.create(() -> "farmz:farmers_hat_foil");
}
