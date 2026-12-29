/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.mixin;

import net.minecraft.entity.EntityType;
import net.minecraft.item.EntityBucketItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.function.Supplier;

@Mixin(EntityBucketItem.class)
public interface EntityBucketItemAccessor {
    // Forge replaces the vanilla entityType field with a registry supplier.
    @Accessor(value = "entityTypeSupplier", remap = false)
    Supplier<? extends EntityType<?>> meteor$getEntityTypeSupplier();

    default EntityType<?> getEntityType() {
        return meteor$getEntityTypeSupplier().get();
    }
}
