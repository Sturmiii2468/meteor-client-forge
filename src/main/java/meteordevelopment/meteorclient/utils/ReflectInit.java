/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.utils;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.addons.AddonManager;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

public class ReflectInit {
    private static final List<Reflections> reflections = new ArrayList<>();

    // Forge's mod filesystem is not always enumerable by Reflections.
    // Register the exact upstream 0.5.4 core initializer classes explicitly.
    private static final List<Class<?>> CORE = List.of(
        meteordevelopment.meteorclient.renderer.GL.class,
        meteordevelopment.meteorclient.renderer.Shaders.class,
        meteordevelopment.meteorclient.renderer.Fonts.class,
        meteordevelopment.meteorclient.renderer.PostProcessRenderer.class,
        meteordevelopment.meteorclient.renderer.Renderer2D.class,
        meteordevelopment.meteorclient.gui.GuiThemes.class,
        meteordevelopment.meteorclient.gui.renderer.GuiRenderer.class,
        meteordevelopment.meteorclient.gui.tabs.Tabs.class,
        meteordevelopment.meteorclient.commands.Commands.class,
        meteordevelopment.meteorclient.utils.Utils.class,
        meteordevelopment.meteorclient.utils.render.postprocess.ChamsShader.class,
        meteordevelopment.meteorclient.utils.render.postprocess.PostProcessShaders.class,
        meteordevelopment.meteorclient.utils.render.color.RainbowColors.class,
        meteordevelopment.meteorclient.utils.render.RenderUtils.class,
        meteordevelopment.meteorclient.utils.render.PlayerHeadUtils.class,
        meteordevelopment.meteorclient.utils.misc.MeteorStarscript.class,
        meteordevelopment.meteorclient.utils.misc.FakeClientPlayer.class,
        meteordevelopment.meteorclient.utils.misc.CPSUtils.class,
        meteordevelopment.meteorclient.utils.misc.Names.class,
        meteordevelopment.meteorclient.utils.world.BlockIterator.class,
        meteordevelopment.meteorclient.utils.world.BlockUtils.class,
        meteordevelopment.meteorclient.utils.player.ChatUtils.class,
        meteordevelopment.meteorclient.utils.player.DamageUtils.class,
        meteordevelopment.meteorclient.utils.player.Rotations.class,
        meteordevelopment.meteorclient.utils.player.EChestMemory.class,
        meteordevelopment.meteorclient.utils.network.Capes.class,
        meteordevelopment.meteorclient.utils.network.MeteorExecutor.class
    );

    public static void registerPackages() {
        reflections.clear();

        for (MeteorAddon addon : AddonManager.ADDONS) {
            try {
                add(addon);
            } catch (AbstractMethodError e) {
                throw new RuntimeException("Addon \"%s\" is too old and cannot be ran.".formatted(addon.name), e);
            }
        }
    }

    private static void add(MeteorAddon addon) {
        String pkg = addon.getPackage();
        if (pkg == null || pkg.isBlank()) return;
        reflections.add(new Reflections(pkg, Scanners.MethodsAnnotated));
    }

    public static void init(Class<? extends Annotation> annotation) {
        Set<Method> initTasks = new LinkedHashSet<>();
        for (Class<?> coreClass : CORE) {
            for (Method method : coreClass.getDeclaredMethods()) {
                if (method.isAnnotationPresent(annotation)) initTasks.add(method);
            }
        }
        for (Reflections reflection : reflections) {
            Set<Method> methods = reflection.getMethodsAnnotatedWith(annotation);
            if (methods != null) initTasks.addAll(methods);
        }

        Map<Class<?>, List<Method>> byClass = initTasks.stream().collect(Collectors.groupingBy(Method::getDeclaringClass));
        Set<Method> left = new LinkedHashSet<>(initTasks);
        for (Method m; (m = left.stream().findFirst().orElse(null)) != null;) {
            reflectInit(m, annotation, left, byClass);
        }
    }

    private static <T extends Annotation> void reflectInit(Method task, Class<T> annotation, Set<Method> left, Map<Class<?>, List<Method>> byClass) {
        left.remove(task);

        for (Class<?> clazz : getDependencies(task, annotation)) {
            for (Method m : byClass.getOrDefault(clazz, Collections.emptyList())) {
                if (left.contains(m)) {
                    reflectInit(m, annotation, left, byClass);
                }
            }
        }

        try {
            task.invoke(null);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Failed to initialize " + task, e);
        } catch (NullPointerException e) {
            throw new RuntimeException("Method \"%s\" using Init annotations from non-static context".formatted(task.getName()), e);
        }
    }

    private static <T extends Annotation> Class<?>[] getDependencies(Method task, Class<T> annotation) {
        T init = task.getAnnotation(annotation);

        if (init instanceof PreInit pre) {
            return pre.dependencies();
        }
        else if (init instanceof PostInit post) {
            return post.dependencies();
        }

        return new Class<?>[]{};
    }
}
