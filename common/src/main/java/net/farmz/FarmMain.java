package net.farmz;

import net.farmz.init.*;
import net.farmz.platform.Services;
import net.minecraft.resources.Identifier;

public class FarmMain {

    public static final String MOD_ID = "farmz";

    public static final boolean isLevelzLoaded = Services.PLATFORM.isModLoaded("levelz");

    public static void init() {
        ConfigInit.init();
        EventInit.init();
        CompatInit.init();
    }

    public static Identifier identifierOf(String name) {
        return Identifier.fromNamespaceAndPath(MOD_ID, name);
    }

}
