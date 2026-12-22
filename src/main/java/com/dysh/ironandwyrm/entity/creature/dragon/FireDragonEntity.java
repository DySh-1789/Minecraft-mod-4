package com.dysh.ironandwyrm.entity.creature.dragon;

import com.dysh.ironandwyrm.registry.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class FireDragonEntity extends AbstractDragonEntity {
    public FireDragonEntity(EntityType<? extends FireDragonEntity> type, World world) {
        super(type, world, BossBar.Color.RED);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return createBaseDragonAttributes(360.0, 12.0, 18.0);
    }

    @Override
    public DragonElement getElement() {
        return DragonElement.FIRE;
    }

    @Override
    protected Item getScaleItem() {
        return ModItems.FIRE_DRAGON_SCALE;
    }

    @Override
    protected Item getHeartItem() {
        return ModItems.FIRE_DRAGON_HEART;
    }

    @Override
    protected float getBreathDamage() {
        return 14.0f;
    }
}
