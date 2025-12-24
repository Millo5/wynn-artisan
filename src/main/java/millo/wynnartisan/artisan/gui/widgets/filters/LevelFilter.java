package millo.wynnartisan.artisan.gui.widgets.filters;

import millo.wynnartisan.WynnArtisan;
import millo.wynnartisan.api.WynnIngredient;
import millo.wynnartisan.artisan.gui.widgets.crafting.IngredientsFiltersWidget;
import millo.wynnartisan.system.ValueRange;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.TextFieldWidget;

public class LevelFilter extends IngredientFilter {

    private int minLevel = 1;
    private int maxLevel = 106;

    private TextFieldWidget minLevelField;
    private TextFieldWidget maxLevelField;


    public LevelFilter(IngredientsFiltersWidget screen, int width) {
        super(screen, 0, 0, width, 20);

        minLevelField = new TextFieldWidget(WynnArtisan.MC.textRenderer, 5, 5, (width - 15) / 2, 20, null);
        minLevelField.setText(String.valueOf(minLevel));
        minLevelField.setChangedListener((s) -> {
            try {
                minLevel = Integer.parseInt(s);
                minLevel = Math.max(1, Math.min(minLevel, maxLevel));
                getFilterWidget().applyFilters();
            } catch (NumberFormatException ignored) {
            }
        });

        maxLevelField = new TextFieldWidget(WynnArtisan.MC.textRenderer, 10 + (width - 15) / 2, 5, (width - 15) / 2, 20, null);
        maxLevelField.setText(String.valueOf(maxLevel));
        maxLevelField.setChangedListener((s) -> {
            try {
                maxLevel = Integer.parseInt(s);
                maxLevel = Math.min(106, Math.max(maxLevel, minLevel));
                getFilterWidget().applyFilters();
            } catch (NumberFormatException ignored) {
            }
        });

    }

    @Override
    public boolean test(WynnIngredient ingredient) {
        int ingredientLevel = ingredient.get("level").orElse(new ValueRange(0, 0)).getMax();
        return ingredientLevel >= minLevel && ingredientLevel <= maxLevel;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        minLevelField.render(context, mouseX, mouseY, delta);
        maxLevelField.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void setX(int x) {
        super.setX(x);
        minLevelField.setX(x);
        maxLevelField.setX(x + 5 + (getWidth() - 15) / 2);
    }

    @Override
    public void setY(int y) {
        super.setY(y);
        minLevelField.setY(y);
        maxLevelField.setY(y);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (minLevelField.mouseClicked(mouseX, mouseY, button)) {
            getFilterWidget().setFocused(minLevelField);
            return false;
        }
        if (maxLevelField.mouseClicked(mouseX, mouseY, button)) {
            getFilterWidget().setFocused(maxLevelField);
        }
        return false;
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {

    }
}
