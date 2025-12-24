package millo.wynnartisan.artisan.gui.wrappers;

import millo.wynnartisan.api.WynnIngredient;
import millo.wynnartisan.artisan.gui.widgets.crafting.IngredientSlot;
import net.minecraft.client.gui.widget.Widget;

public class IngredientStackWrapper extends ItemStackWrapper {

    private final WynnIngredient ingredient;

    public IngredientStackWrapper(WynnIngredient ingredient) {
        super(ingredient.getDisplayStack());
        this.ingredient = ingredient;
    }

    public WynnIngredient getIngredient() {
        return ingredient;
    }

    @Override
    public Widget createWidget(int x, int y) {
        IngredientSlot slot = new IngredientSlot(x, y);
        slot.setIngredient(ingredient);
        return slot;
    }
}
