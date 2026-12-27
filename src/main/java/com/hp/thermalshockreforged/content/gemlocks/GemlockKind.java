package com.hp.thermalshockreforged.content.gemlocks;

import com.hp.thermalshockreforged.content.MaterialContent;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.MaterialColor;

public enum GemlockKind {
    RUBY("ruby", MaterialColor.COLOR_RED),
    MALACHITE("malachite", MaterialColor.COLOR_GREEN),
    BISMUTH("bismuth", MaterialColor.METAL),
    PHOBOTITE("phobotite", MaterialColor.COLOR_PURPLE);
    public final String gem;
    public final String id;
    public final MaterialColor mapColor;
    GemlockKind(String gem, MaterialColor mapColor) { this.gem = gem; id = gem + "_gemlock"; this.mapColor = mapColor; }
    public Item item() { return MaterialContent.items().get(gem).get(); }
}
