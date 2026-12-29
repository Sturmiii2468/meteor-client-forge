/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import java.util.List;
import java.util.Set;

public class MixinPlugin implements IMixinConfigPlugin {
    private static final String mixinPackage = "meteordevelopment.meteorclient.mixin";

    private static boolean loaded;

    private static boolean isOriginsPresent;
    private static boolean isIndigoPresent;
    public static boolean isSodiumPresent;
    private static boolean isCanvasPresent;
    private static boolean isLithiumPresent;
    public static boolean isIrisPresent;
    private static boolean isIndiumPresent;

    @Override
    public void onLoad(String mixinPackage) {
        if (loaded) return;

        // Forge uses ModLauncher, not Fabric's Knot classloader.
        isIndigoPresent = isModLoaded("fabric-renderer-indigo");
        isOriginsPresent = isModLoaded("origins");
        isSodiumPresent = isModLoaded("embeddium") || isModLoaded("rubidium") || isModLoaded("sodium");
        isCanvasPresent = isModLoaded("canvas");
        isLithiumPresent = isModLoaded("lithium");
        isIrisPresent = isModLoaded("oculus") || isModLoaded("iris");
        isIndiumPresent = isModLoaded("indium");

        loaded = true;
    }

    private static boolean isModLoaded(String id) {
        LoadingModList mods = LoadingModList.get();
        return mods != null && mods.getModFileById(id) != null;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!mixinClassName.startsWith(mixinPackage)) {
            throw new RuntimeException("Mixin " + mixinClassName + " is not in the mixin package");
        }
        else if (mixinClassName.endsWith("PlayerEntityRendererMixin")) {
            return !isOriginsPresent;
        }
        else if (mixinClassName.startsWith(mixinPackage + ".sodium")) {
            return false;
        }
        else if (mixinClassName.startsWith(mixinPackage + ".indigo")) {
            return false;
        }
        else if (mixinClassName.startsWith(mixinPackage + ".canvas")) {
            return false;
        }
        else if (mixinClassName.startsWith(mixinPackage + ".lithium")) {
            return false;
        }
        else if (mixinClassName.startsWith(mixinPackage + ".indium")) {
            return false;
        }


        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
