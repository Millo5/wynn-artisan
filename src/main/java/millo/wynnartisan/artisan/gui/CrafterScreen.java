package millo.wynnartisan.artisan.gui;

import millo.wynnartisan.WynnArtisan;
import millo.wynnartisan.api.WynnIngredient;
import millo.wynnartisan.api.WynnItems;
import millo.wynnartisan.artisan.gui.widgets.crafting.CraftingGridWidget;
import millo.wynnartisan.artisan.gui.widgets.crafting.RecipeIngredientSlot;
import millo.wynnartisan.artisan.gui.widgets.tabs.CraftingGridsTab;
import millo.wynnartisan.artisan.gui.widgets.tabs.Tab;
import millo.wynnartisan.artisan.gui.widgets.tabs.TabBarWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import java.util.Optional;

public class CrafterScreen extends ArtisanScreen {

    public final int leftPadding = 25;

    private final CraftingGridsTab craftingGridsTab; // Crafting Grids
    private final Tab bruteForceTab; // Brute Force
    private final TabBarWidget tabBarWidget;

    public CrafterScreen() {
        super(Text.literal("Wynn Artisan"), 0xFFE3AE3B);

        craftingGridsTab = new CraftingGridsTab(this, Text.literal("Crafting"), Items.CRAFTING_TABLE);
        bruteForceTab = new Tab(Text.literal("Brute Force"), Items.STRIPPED_WARPED_HYPHAE);

//        mainTab.add(new TextWidget(
//                leftPadding + 10,
//                topPadding + 10,
//                300,
//                20,
//                Text.literal("Manage your crafting grids here."),
//                WynnArtisan.MC.textRenderer
//        ));

        bruteForceTab.add(new TextWidget(
                leftPadding + 10,
                topPadding + 10,
                300,
                20,
                Text.literal("Brute force crafting recipes here."),
                WynnArtisan.MC.textRenderer
        ));

        tabBarWidget = new TabBarWidget(this);
        tabBarWidget.addTab(craftingGridsTab);
        tabBarWidget.addTab(bruteForceTab);
    }

    @Override
    protected void init() {
        tabBarWidget.setDimensions(width, height);
        tabBarWidget.init();
        addDrawableChild(tabBarWidget);

//        clearChildren();
//
//        ArtisanButtonWidget button = ArtisanButtonWidget.builder(Text.literal("New Craft"), btn -> {
//                    craftingGrids.add(new CraftingGridWidget(this, this.width / 2 - 88, this.height / 2 - 88));
//                    init();
//                })
//                .dimensions(width / 2 - 50, height - 40, 100, 20)
//                .build();
//        addDrawableChild(button);
//
//        if (craftingGrids.isEmpty()) {
//            craftingGrids.add(new CraftingGridWidget(this, this.width / 2 - 88, this.height / 2 - 88));
//        }
//
//        for (CraftingGridWidget craftingGrid : craftingGrids) {
//            craftingGrid.init(craftingGrid.getX(), craftingGrid.getY());
//            addDrawableChild(craftingGrid);
//        }

    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
//        context.fill(0, topPadding+1, leftPadding, height, 0xCC000000);
//        context.drawVerticalLine(leftPadding, topPadding, this.height, 0xFFFFFFFF);
    }

    public static void copyCraftingGrid(CraftingGridWidget toCopy) {
        RecipeIngredientSlot[] ingredients = toCopy.getIngredients();
        StringBuilder sb = new StringBuilder();

        for (int row = 0; row < 3; row++) {
            int base = row * 2;
            String left = getIdSafe(ingredients, base);
            String right = getIdSafe(ingredients, base + 1);
            sb.append(left).append(" | ").append(right);
            if (row < 2) sb.append("\n");
        }

        WynnArtisan.MC.keyboard.setClipboard(sb.toString());
    }

    public static Optional<WynnIngredient[]> getClipboard() {
        String data = WynnArtisan.MC.keyboard.getClipboard();

        String[] lines = data.split("\n");
        WynnIngredient[] ingredients = new WynnIngredient[6];
        int index=  0;

        for (String line : lines) {
            String[] parts = line.split("\\|");
            for (String part : parts) {
                String id = part.trim();
                if (!id.equals("empty") && index < ingredients.length) {
                    ingredients[index] = WynnItems.getIngredientByName(id);
                }
                index++;
            }
        }

        return Optional.of(ingredients);
    }

    private static String getIdSafe(RecipeIngredientSlot[] ingredients, int index) {
        if (index < ingredients.length && ingredients[index].getIngredient() != null) {
            return ingredients[index].getIngredient().id;
        } else {
            return "empty";
        }
    }

    public void removeCraftingGrid(CraftingGridWidget target) {
        craftingGridsTab.removeCraftingGrid(target);
    }

    public void addCraftingGridCopy(CraftingGridWidget craftingGridWidget) {
        craftingGridsTab.addCraftingGridCopy(craftingGridWidget);
    }

    public void addNewCraftingGrid() {
        craftingGridsTab.addNewCraftingGrid();
    }
}
