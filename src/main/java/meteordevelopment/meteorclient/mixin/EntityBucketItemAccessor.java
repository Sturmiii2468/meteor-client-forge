/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.mixin;

import net.minecraft.entity.EntityType;
import net.minecraft.item.EntityBucketItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntityBucketItem.class)
public interface EntityBucketItemAccessor {
    // Forge provides this method to resolve its deferred entity type supplier.
    @Invoker(value = "getFishType", remap = false)
    EntityType<?> getEntityType();
}
