package millo.wynnartisan.artisan.gui.widgets.tabs;

import millo.wynnartisan.artisan.gui.CrafterScreen;
import millo.wynnartisan.artisan.gui.widgets.ArtisanButtonWidget;
import millo.wynnartisan.artisan.gui.widgets.crafting.CraftingGridWidget;
import net.minecraft.client.gui.Element;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

import java.util.ArrayList;

public class CraftingGridsTab extends Tab {

    private static final ArrayList<CraftingGridWidget> craftingGrids = new ArrayList<>();
    private final ArtisanButtonWidget addGridButton;

    private final CrafterScreen screen;
    public CraftingGridsTab(CrafterScreen screen, Text title, Item icon) {
        super(title, icon);
        this.screen = screen;
        addGridButton = ArtisanButtonWidget.builder(Text.literal("New"), btn -> screen.addNewCraftingGrid())
                .dimensions(screen.width - 70, screen.height - 30, 40, 20).build();
        add(addGridButton);
    }

    @Override
    public void init() {
        if (craftingGrids.isEmpty()) {
            craftingGrids.add(new CraftingGridWidget(screen, screen.width/2, screen.height/2));
        } else {
            craftingGrids.forEach(grid -> {
                grid.setScreen(screen);
            });
        }
        addGridButton.setPosition(screen.width - 70, screen.height - 30);
        add(addGridButton);

        super.init();
    }

    @Override
    public ArrayList<Element> getChildren() {
        ArrayList<Element> allChildren = new ArrayList<>(super.getChildren());
        allChildren.addAll(craftingGrids);
        return allChildren;
    }

    public void removeCraftingGrid(CraftingGridWidget target) {
        craftingGrids.remove(target);
        getChildren().remove(target);
    }

    public void addCraftingGridCopy(CraftingGridWidget craftingGridWidget) {
        CraftingGridWidget newGrid = new CraftingGridWidget(screen, craftingGridWidget.getX() + 120, craftingGridWidget.getY());
        newGrid.copyFrom(craftingGridWidget);
        newGrid.init();
        craftingGrids.add(newGrid);
        add(newGrid);
    }

    public void addNewCraftingGrid() {
        CraftingGridWidget newGrid = new CraftingGridWidget(screen, screen.width/2, screen.height/2);
        craftingGrids.add(newGrid);
        add(newGrid);
    }

    //    public void addCraftingGrid(CraftingGridWidget target) {
//        craftingGrids.add(target);
//        add(target);
//    }
//
//    public void removeCraftingGrid(CraftingGridWidget target) {
//        craftingGrids.remove(target);
//        getChildren().remove(target);
//    }
}
