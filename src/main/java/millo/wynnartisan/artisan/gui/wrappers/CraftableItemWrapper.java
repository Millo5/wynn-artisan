package millo.wynnartisan.artisan.gui.wrappers;

import millo.wynnartisan.api.WynnCraftableItem;

public class CraftableItemWrapper extends ItemStackWrapper {

    private final WynnCraftableItem craftableItem;

    public CraftableItemWrapper(WynnCraftableItem craftableItem) {
        super(craftableItem.getItemStack());
        this.craftableItem = craftableItem;
    }

    public WynnCraftableItem getCraftableItem() {
        return craftableItem;
    }
}
