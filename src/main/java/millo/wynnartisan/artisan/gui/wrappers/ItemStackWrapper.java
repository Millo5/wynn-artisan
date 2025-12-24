package millo.wynnartisan.artisan.gui.wrappers;

import millo.wynnartisan.artisan.gui.widgets.ItemSlotWidget;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.item.ItemStack;

public class ItemStackWrapper {

    private final ItemStack itemStack;

    public ItemStackWrapper(ItemStack itemStack) {
        this.itemStack = itemStack;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public Widget createWidget(int x, int y) {
        ItemSlotWidget slot = new ItemSlotWidget(x, y);
        slot.setStack(itemStack);
        return slot;
    }
}
