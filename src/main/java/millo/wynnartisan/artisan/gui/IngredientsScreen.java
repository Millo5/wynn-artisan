package millo.wynnartisan.artisan.gui;

import millo.wynnartisan.WynnArtisan;
import millo.wynnartisan.api.WynnSkill;
import millo.wynnartisan.artisan.gui.widgets.crafting.IngredientsFiltersWidget;
import millo.wynnartisan.artisan.gui.widgets.crafting.RecipeIngredientSlot;
import millo.wynnartisan.artisan.gui.widgets.ItemListWidget;
import millo.wynnartisan.artisan.gui.wrappers.IngredientStackWrapper;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;


public class IngredientsScreen extends ArtisanScreen {

    private final Screen parent;
    private final RecipeIngredientSlot ingredientSlot;
    private IngredientsFiltersWidget filtersWidget;

    private final int filtersWidth = 200;

    public IngredientsScreen(Screen parent, RecipeIngredientSlot ingredientSlot) {
        super(Text.literal("Ingredients"), 0xFF5c2b66);
        this.parent = parent;
        this.ingredientSlot = ingredientSlot;
    }

    @Override
    protected void init() {
        WynnSkill skill = ingredientSlot.getCrafter().getTargetItem().getSkill();

        ItemListWidget<IngredientStackWrapper> itemList = new ItemListWidget<>(20, topPadding + 10, this.width - filtersWidth - 40, this.height - topPadding);

        itemList.setOnClickListener(ingredientWrapper -> {
            ingredientSlot.setIngredient(ingredientWrapper.getIngredient());
            ingredientSlot.getCrafter().updateResult();
            WynnArtisan.playClickSound();
            this.close();
        });
        this.addDrawableChild(itemList);

        filtersWidget = new IngredientsFiltersWidget(this, this.width - filtersWidth + 1, topPadding, filtersWidth - 1, this.height - topPadding, itemList, skill);
        this.addDrawableChild(filtersWidget);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (filtersWidget.keyPressed(keyCode, scanCode, modifiers)) return true;
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }

    public RecipeIngredientSlot getIngredientSlot() {
        return ingredientSlot;
    }
}
