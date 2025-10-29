package com.mbrams.prisonworld.Configs;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class GiveItemConfig{
    public static final GiveItemConfig CONFIG;
    public static final ModConfigSpec CONFIG_SPEC;

    // public final ModConfigSpec.ConfigValue<Boolean> haveItem;
    // public final ModConfigSpec.ConfigValue<Integer> indexWorld;

    private GiveItemConfig(ModConfigSpec.Builder builder) {
        // haveItem = builder.define("haveItem", false);
        // indexWorld = builder.define("indexWorld", -1);
    }

    static {
        Pair<GiveItemConfig, ModConfigSpec> pair =
                new ModConfigSpec.Builder().configure(GiveItemConfig::new);

        CONFIG = pair.getLeft();
        CONFIG_SPEC = pair.getRight();
    }
}