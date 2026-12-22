package com.dysh.ironandwyrm.registry;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.entity.projectile.DynamiteEntity;
import com.dysh.ironandwyrm.entity.projectile.PlasmaBoltEntity;
import com.dysh.ironandwyrm.entity.projectile.RocketEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModEntities {
    public static final EntityType<RocketEntity> ROCKET = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "rocket"),
        FabricEntityTypeBuilder.<RocketEntity>create(SpawnGroup.MISC, RocketEntity::new)
            .dimensions(EntityDimensions.fixed(0.35f, 0.35f))
            .trackRangeBlocks(96)
            .trackedUpdateRate(2)
            .build()
    );

    public static final EntityType<PlasmaBoltEntity> PLASMA_BOLT = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "plasma_bolt"),
        FabricEntityTypeBuilder.<PlasmaBoltEntity>create(SpawnGroup.MISC, PlasmaBoltEntity::new)
            .dimensions(EntityDimensions.fixed(0.45f, 0.45f))
            .trackRangeBlocks(96)
            .trackedUpdateRate(2)
            .build()
    );

    public static final EntityType<DynamiteEntity> DYNAMITE = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "dynamite"),
        FabricEntityTypeBuilder.<DynamiteEntity>create(SpawnGroup.MISC, DynamiteEntity::new)
            .dimensions(EntityDimensions.fixed(0.25f, 0.25f))
            .trackRangeBlocks(64)
            .trackedUpdateRate(3)
            .build()
    );

    private ModEntities() {
    }

    public static void register() {
        IronAndWyrmMod.LOGGER.debug("Registered projectile entities for {}", IronAndWyrmMod.MOD_ID);
    }
}
