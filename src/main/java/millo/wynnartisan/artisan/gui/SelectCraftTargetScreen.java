package millo.wynnartisan.artisan.gui;

import millo.wynnartisan.WynnArtisan;
import millo.wynnartisan.api.WynnCraftableItem;
import millo.wynnartisan.artisan.gui.widgets.ItemListWidget;
import millo.wynnartisan.artisan.gui.widgets.crafting.CraftingGridWidget;
import millo.wynnartisan.artisan.gui.wrappers.CraftableItemWrapper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;


public class SelectCraftTargetScreen extends ArtisanScreen {

    private final Screen parent;
    private final CraftingGridWidget parentGrid;


    public SelectCraftTargetScreen(Screen parent, CraftingGridWidget parentGrid) {
        super(Text.literal("Select Item to Craft"), 0xFF1bb582);
        this.parent = parent;
        this.parentGrid = parentGrid;
    }

    @Override
    protected void init() {
        ItemListWidget<CraftableItemWrapper> itemList = new ItemListWidget<>(20, topPadding + 10, this.width - 40, this.height - topPadding);

        itemList.setOnClickListener(target -> {
            parentGrid.setTargetItem(target.getCraftableItem());
            WynnArtisan.playClickSound();
            this.close();
        });
        this.addDrawableChild(itemList);

        ArrayList<CraftableItemWrapper> craftableItems = new ArrayList<>();
        for (WynnCraftableItem value : WynnCraftableItem.values()) {
            craftableItems.add(new CraftableItemWrapper(value));
        }
        itemList.setItems(craftableItems);

    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }

}
