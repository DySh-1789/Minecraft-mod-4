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
        var registry = world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE);
        var entry = registry.getEntry(BALLISTIC);
        if (entry.isPresent()) {
            return new DamageSource(entry.get(), attacker);
        }
        return attacker != null
            ? world.getDamageSources().mobProjectile(attacker, attacker instanceof net.minecraft.entity.LivingEntity living ? living : null)
            : world.getDamageSources().generic();
    }
}
