package com.dysh.ironandwyrm.client.render;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.weapon.AbstractFirearmItem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

@Environment(EnvType.CLIENT)
public class FirearmGeoRenderer extends GeoItemRenderer<AbstractFirearmItem> {
    public FirearmGeoRenderer(String modelGroup) {
        super(new DefaultedItemGeoModel<>(new Identifier(IronAndWyrmMod.MOD_ID, "firearm/" + modelGroup)));
    }
}
