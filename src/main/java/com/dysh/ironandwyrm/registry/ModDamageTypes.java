package com.dysh.ironandwyrm.registry;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.entity.Entity;
import org.jetbrains.annotations.Nullable;

public final class ModDamageTypes {
    public static final RegistryKey<DamageType> BALLISTIC = RegistryKey.of(
        RegistryKeys.DAMAGE_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "ballistic")
    );

    public static final TagKey<EntityType<?>> DRAGONS = TagKey.of(
        RegistryKeys.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "dragons")
    );

    private ModDamageTypes() {
    }

    public static DamageSource ballistic(ServerWorld world, @Nullable Entity attacker) {
        return new DamageSource(
            world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).entryOf(BALLISTIC),
            attacker
        );
    }
}
