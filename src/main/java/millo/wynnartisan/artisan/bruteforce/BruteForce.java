package millo.wynnartisan.artisan.bruteforce;

import millo.wynnartisan.api.WynnIngredient;
import millo.wynnartisan.api.WynnItems;
import millo.wynnartisan.api.WynnStat;
import millo.wynnartisan.artisan.gui.widgets.crafting.CraftingGridWidget;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BruteForce {

    private CraftingGridWidget grid;

    private List<BruteForceRule> rules = new ArrayList<>();
    private WynnStat targetStat; // stat to maximize

    private boolean running = false;

    public BruteForce() {
        grid = new CraftingGridWidget(null, 0, 0);
    }

    public void run() {
        if (running) return;
        running = true;

        ArrayList<WynnIngredient> ingredients = new ArrayList<>();
        for (WynnIngredient ingredient : WynnItems.INGREDIENTS) {
            if (!ingredient.skill.contains(grid.getTargetItem().getSkill())) continue;
            for (short idIndex : ingredient.idIndices) {
                Optional<WynnStat> stat = WynnStat.fromIndex(idIndex);
                if (stat.isPresent() && stat.get() == targetStat) {
                    ingredients.add(ingredient);
                    break;
                }
            }
        }
        checkAll(ingredients, 0);


        running = false;
    }

    private void checkAll(ArrayList<WynnIngredient> ingredients, int index) {
        // todo
    }



}
