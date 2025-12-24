package millo.wynnartisan.artisan.gui.widgets.filters;

import millo.wynnartisan.api.WynnIngredient;
import millo.wynnartisan.artisan.gui.widgets.crafting.IngredientsFiltersWidget;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

public abstract class IngredientFilter extends ClickableWidget {

    private IngredientsFiltersWidget screen;

    public IngredientFilter(IngredientsFiltersWidget screen, int x, int y, int width, int height) {
        super(x, y, width, height, Text.literal("Ingredient Filter"));
        this.screen = screen;
    }

    public IngredientsFiltersWidget getFilterWidget() {
        return screen;
    }

    public abstract boolean test(WynnIngredient ingredient);


    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {}
}
