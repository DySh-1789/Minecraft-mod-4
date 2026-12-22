package com.dysh.ironandwyrm.entity.creature.dragon;

import com.dysh.ironandwyrm.registry.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class IceDragonEntity extends AbstractDragonEntity {
    public IceDragonEntity(EntityType<? extends IceDragonEntity> type, World world) {
        super(type, world, BossBar.Color.BLUE);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return createBaseDragonAttributes(340.0, 14.0, 16.0);
    }

    @Override
    public DragonElement getElement() {
        return DragonElement.ICE;
    }

    @Override
    protected Item getScaleItem() {
        return ModItems.ICE_DRAGON_SCALE;
    }

    @Override
    protected Item getHeartItem() {
        return ModItems.ICE_DRAGON_HEART;
    }

    @Override
    protected float getBreathDamage() {
        return 13.0f;
    }
}
