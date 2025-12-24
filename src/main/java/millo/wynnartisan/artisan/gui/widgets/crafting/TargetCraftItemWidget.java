package millo.wynnartisan.artisan.gui.widgets.crafting;

import millo.wynnartisan.api.WynnCraftableItem;
import millo.wynnartisan.artisan.gui.SelectCraftTargetScreen;
import millo.wynnartisan.artisan.gui.widgets.ItemSlotWidget;
import net.minecraft.client.MinecraftClient;

public class TargetCraftItemWidget extends ItemSlotWidget {

    WynnCraftableItem target;
    CraftingGridWidget parent;

    public TargetCraftItemWidget(CraftingGridWidget craftingGridWidget, WynnCraftableItem target, int x, int y) {
        super(x, y);
        this.parent = craftingGridWidget;
    }

    public void setTarget(WynnCraftableItem target) {
        this.target = target;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        SelectCraftTargetScreen screen = new SelectCraftTargetScreen(MinecraftClient.getInstance().currentScreen, parent);
        MinecraftClient.getInstance().setScreen(screen);
    }
}
