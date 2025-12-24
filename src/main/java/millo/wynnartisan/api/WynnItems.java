package millo.wynnartisan.api;

import com.google.common.reflect.TypeToken;
import com.google.gson.JsonObject;
import millo.wynnartisan.WynnArtisan;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class WynnItems {

    /* Contains everything
        *  Stats
        * Durability
         * Charges
         * Duration
        * Level
        * Mods
     */

    public static final Map<String, Integer> STAT_INDEX_MAP = new HashMap<>();
    public static WynnIngredient[] INGREDIENTS;
    public static final Map<String, Integer> INGREDIENT_INDEX_MAP = new HashMap<>();

    private static final Map<String, String> LEGACY_RESOURCES = new HashMap<>();

    public static int getStatIndex(String statName) {
        statName = statName.toLowerCase();
        if (!STAT_INDEX_MAP.containsKey(statName)) STAT_INDEX_MAP.put(statName, STAT_INDEX_MAP.size());
        return STAT_INDEX_MAP.get(statName);
    }

    public static void loadFromJson(JsonObject json) {
        ArrayList<WynnIngredient> ingredients = new ArrayList<>();

        for (String itemId : json.keySet()) {
            JsonObject itemJson = json.getAsJsonObject(itemId);
            if (!itemJson.get("type").getAsString().equals("ingredient")) continue;

            WynnIngredient item = WynnIngredient.fromJson(itemJson, ingredients.size());
            ingredients.add(item);

            INGREDIENT_INDEX_MAP.put(item.id.toLowerCase(), ingredients.size() - 1);
        }

        INGREDIENTS = ingredients.toArray(new WynnIngredient[0]);
    }

    public static WynnIngredient getIngredientByName(String name) {
        Integer idx = INGREDIENT_INDEX_MAP.get(name);
        if (idx == null) return null;
        return INGREDIENTS[idx];
    }

    public static void loadLegacyResources(Class<? extends WynnArtisan> aClass) {
        try (InputStream stream = aClass.getResourceAsStream("/data/legacy.json")) {
            if (stream == null) {
                throw new IllegalStateException("Could not load legacy resources: legacy.json found in /data/");
            }

            InputStreamReader reader = new InputStreamReader(stream);
            Type type = new TypeToken<Map<String, String>>() {}.getType();
            Map<String, String> legacyResources = WynnArtisan.GSON.fromJson(reader, type);
            LEGACY_RESOURCES.putAll(legacyResources);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static ItemStack parseLegacyItem(String legacyId) {
        String itemId = LEGACY_RESOURCES.get(legacyId);

        int damage = 0;
        if (itemId == null && legacyId.matches("\\d+:\\d+")) {
            String idWithoutDamage = legacyId.split(":")[0];
            if (LEGACY_RESOURCES.containsKey(idWithoutDamage + ":0")) {
                itemId = LEGACY_RESOURCES.get(idWithoutDamage + ":0");
                damage = Integer.parseInt(legacyId.split(":")[1]);
            }
        }

        if (itemId == null) {
            return new ItemStack(net.minecraft.item.Items.BARRIER, 1);
        }

        ItemStack item = new ItemStack(Registries.ITEM.get(Identifier.of(itemId)));
        if (damage > 0) item.setDamage(damage);
        return item;

    }

    public static String getStatNameByIndex(short id) {
        for (Map.Entry<String, Integer> entry : STAT_INDEX_MAP.entrySet()) {
            if (entry.getValue() == id) {
                return entry.getKey();
            }
        }
        return "unknown_stat_" + id;
    }

    public static int getMaxStatIndex() {
        return STAT_INDEX_MAP.size() - 1;
    }
}
