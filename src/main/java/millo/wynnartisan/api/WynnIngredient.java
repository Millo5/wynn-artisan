package millo.wynnartisan.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import millo.wynnartisan.api.util.WynnStatCategory;
import millo.wynnartisan.system.ValueRange;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Map;
import java.util.Optional;

public class WynnIngredient {

    public final String name;
    public final String id;
    public final int index;
    public final int tier;
    public final ItemStack itemStack;

    public final EnumSet<WynnSkill> skill;
    public final short[] idIndices;
    public final int[] idValuesMax;
    public final int[] idValuesMin;

    public WynnIngredient(String name, int index, int tier, ItemStack itemStack, EnumSet<WynnSkill> skill, short[] idIndices, int[] idValues, int[] idValuesMin) {
        this.name = name;
        this.id = name.toLowerCase();
        this.index = index;
        this.tier = tier;
        this.itemStack = itemStack;
        this.skill = skill;
        this.idIndices = idIndices;
        this.idValuesMax = idValues;
        this.idValuesMin = idValuesMin;
    }



    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(id).append("{");
        for (int i = 0; i < idIndices.length; i++) {
            int finalI = i;
            sb.append(WynnItems.STAT_INDEX_MAP.entrySet().stream()
                    .filter(entry -> entry.getValue() == idIndices[finalI])
                    .map(Map.Entry::getKey)
                    .findFirst()
                    .orElse("unknown"));
            sb.append(": ");
            if (idValuesMin[i] != idValuesMax[i]) {
                sb.append(idValuesMin[i]).append(" - ").append(idValuesMax[i]);
            } else {
                sb.append(idValuesMax[i]);
            }
            if (i < idIndices.length - 1) sb.append(", ");
        }

        // append skills
        sb.append(", skills: [");
        int count = 0;
        for (WynnSkill s : skill) {
            sb.append(s.name());
            if (count < skill.size() - 1) sb.append(", ");
            count++;
        }
        sb.append("]");

        sb.append("}");
        return sb.toString();
    }

    /*
    e.g.
        "Blueshift Beacon": {
        "internalName": "Blueshift Beacon",
        "type": "ingredient",
        "requirements": {
          "level": 105,
          "skills": [
            "armouring",
            "tailoring"
          ]
        },
        "icon": {
          "format": "skin",
          "value": "3fd996356b3571e94d32287f8f520f340174ec75214927519395b25e38fc67d8"
        },
        "identifications": {
          "damage": {
            "min": 21,
            "raw": 21,
            "max": 21
          },
          "rawHealth": {
            "min": -1500,
            "raw": -1500,
            "max": -1400
          }
        },
        "tier": 3,
        "consumableOnlyIDs": {
          "duration": 0,
          "charges": 0
        },
        "ingredientPositionModifiers": {
          "left": 0,
          "right": 0,
          "above": 0,
          "under": 0,
          "touching": 0,
          "not_touching": 0
        },
        "itemOnlyIDs": {
          "durabilityModifier": -179000,
          "strengthRequirement": 38,
          "dexterityRequirement": 0,
          "intelligenceRequirement": 0,
          "defenceRequirement": 0,
          "agilityRequirement": 0
        }

        -- possible changes
        "icon": {
          "format": "attribute",
          "value": {
            "id": "minecraft:potion",
            "customModelData": {
              "rangeDispatch": [1216]
            },
            "name": "profession.gemDernic"
          }
        }

        "icon": {
          "format": "legacy",
          "value": "410:0"
        }

     */
    public static WynnIngredient fromJson(JsonObject json, int id) {
        String name = json.get("internalName").getAsString();

        JsonObject requirements = json.getAsJsonObject("requirements");
        JsonArray skillsArray = requirements.getAsJsonArray("skills");
        EnumSet<WynnSkill> skills = EnumSet.noneOf(WynnSkill.class);
        for (int i = 0; i < skillsArray.size(); i++) {
            String skillName = skillsArray.get(i).getAsString();
            WynnSkill skill = WynnSkill.fromString(skillName);
            if (skill != null) skills.add(skill);
        }

        // itemOnlyIDs are prefixed with i_
        // consumableOnlyIDs are prefixed with c_
        // ingredientPositionModifiers are prefixed with m_
        // we only care about the max values
        JsonObject identifications = json.getAsJsonObject("identifications");
        JsonObject itemOnlyIDs = json.getAsJsonObject("itemOnlyIDs");
        JsonObject consumableOnlyIDs = json.getAsJsonObject("consumableOnlyIDs");
        JsonObject positionModifiers = json.getAsJsonObject("ingredientPositionModifiers");

        if (identifications == null) identifications = new JsonObject();
        if (itemOnlyIDs == null) itemOnlyIDs = new JsonObject();
        if (consumableOnlyIDs == null) consumableOnlyIDs = new JsonObject();
        if (positionModifiers == null) positionModifiers = new JsonObject();

        // filter out zero values
        identifications.entrySet().removeIf(entry -> {
            JsonObject idJson = entry.getValue().getAsJsonObject();
            short value = idJson.get("max").getAsShort();
            return value == 0;
        });
        itemOnlyIDs.entrySet().removeIf(entry -> entry.getValue().getAsShort() == 0);
        consumableOnlyIDs.entrySet().removeIf(entry -> entry.getValue().getAsShort() == 0);
        positionModifiers.entrySet().removeIf(entry -> entry.getValue().getAsShort() == 0);

        int totalIDs = identifications.keySet().size() + itemOnlyIDs.keySet().size() +
                consumableOnlyIDs.keySet().size() + positionModifiers.keySet().size() + 1; // +1 for level

        short[] idIndices = new short[totalIDs];
        int[] idValuesMax = new int[totalIDs];
        int[] idValuesMin = new int[totalIDs];
        int index = 0;
        for (String idName : identifications.keySet()) {
            JsonObject idJson = identifications.getAsJsonObject(idName);
            idIndices[index] = (short) WynnItems.getStatIndex(idName);
            idValuesMin[index] = idJson.get("min").getAsInt();
            idValuesMax[index++] = idJson.get("max").getAsInt();
        }
        for (String idName : itemOnlyIDs.keySet()) {
            idIndices[index] = (short) WynnItems.getStatIndex("i_" + idName);
            idValuesMin[index] = itemOnlyIDs.get(idName).getAsInt();
            idValuesMax[index++] = itemOnlyIDs.get(idName).getAsInt();
            // special case for durabilityModifier to store / 1000
            if (idName.equals("durabilityModifier")) {
                idValuesMax[index - 1] = (itemOnlyIDs.get(idName).getAsInt() / 1000);
                idValuesMin[index - 1] = (itemOnlyIDs.get(idName).getAsInt() / 1000);
            }
        }
        for (String idName : consumableOnlyIDs.keySet()) {
            idIndices[index] = (short) WynnItems.getStatIndex("c_" + idName);
            idValuesMin[index] = consumableOnlyIDs.get(idName).getAsInt();
            idValuesMax[index++] = consumableOnlyIDs.get(idName).getAsInt();
        }
        for (String idName : positionModifiers.keySet()) {
            idIndices[index] = (short) WynnItems.getStatIndex("m_" + idName);
            idValuesMin[index] = positionModifiers.get(idName).getAsInt();
            idValuesMax[index++] = positionModifiers.get(idName).getAsInt();
        }
        // add level at the end
        int level = requirements.get("level").getAsInt();
        idIndices[index] = (short) WynnItems.getStatIndex("level");
        idValuesMax[index] = (short) level;
        idValuesMin[index] = (short) level;

        ItemStack itemStack;
        JsonObject icon = json.getAsJsonObject("icon");
        String format = icon.get("format").getAsString();
        switch (format) {
            case "skin" -> itemStack = new ItemStack(Items.PLAYER_HEAD, 1);
            case "attribute" -> {
                String itemId = icon.getAsJsonObject("value").get("id").getAsString();
                itemStack = new ItemStack(Registries.ITEM.get(Identifier.of(itemId)), 1);
            }
            case "legacy" -> itemStack = WynnItems.parseLegacyItem(icon.get("value").getAsString());
            default -> itemStack = new ItemStack(Items.TURTLE_SCUTE, 1);
        }

        if (itemStack.isEmpty()) {
            itemStack = new ItemStack(Items.TURTLE_SCUTE, 1);
            System.err.println("WynnIngredient: Unknown item for ingredient " + name + ", using turtle scute as fallback.");
        }

        int tier = json.get("tier").getAsInt();

        return new WynnIngredient(name, id, tier, itemStack, skills, idIndices, idValuesMax, idValuesMin);
    }

    public ItemStack getDisplayStack() {
        return getDisplayStack(100);
    }

    public ItemStack getDisplayStack(int proficiency) {
        var item = this.itemStack.copy();

        MutableText name = Text.literal(this.name).setStyle(Style.EMPTY
                .withColor(0xffffff)
                .withItalic(false));

        // 3 stars always, colored amount acording to tier
        String stars = "⭐".repeat(tier);
        String remaining = "⭐".repeat(3 - tier);

        name.append(Text.literal(" [").setStyle(Style.EMPTY.withColor(0xaaaaaa).withItalic(false)));
        name.append(Text.literal(stars).setStyle(Style.EMPTY.withColor(getTierColor()).withItalic(false)));
        name.append(Text.literal(remaining).setStyle(Style.EMPTY.withColor(0x555555).withItalic(false)));
        name.append(Text.literal("]").setStyle(Style.EMPTY.withColor(0xaaaaaa).withItalic(false)));

        item.set(DataComponentTypes.CUSTOM_NAME, name);

        ArrayList<Text> loreLines = new ArrayList<>();
//        for (int i = 0; i < idIndices.length; i++) {
//            String idName = WynnItems.getStatNameByIndex(idIndices[i]);
//            WynnStat stat = WynnStat.fromString(idName).orElse(null);
//
//            if (stat != null) {
//                ValueRange valueRange = new ValueRange(idValuesMin[i], idValuesMax[i]);
//                if (stat.affectedByProficiency()) {
//                    valueRange.multiply(proficiency / 100.0);
//                }
//                loreLines.add(stat.getDisplayName(valueRange));
//                continue;
//            }
//
//            loreLines.add(getModifierText(idValuesMin[i], idValuesMax[i], false)
//                    .append(Text.literal(" " + idName).setStyle(Style.EMPTY.withItalic(false).withColor(0xFFcccccc))));
//
//        }

        for (WynnStatCategory category : WynnStatCategory.values()) {
//            boolean anyInCategory = false;
            int amountInCategory = 0;
            for (WynnStat stat : category.stats) {
                for (int i = 0; i < idIndices.length; i++) {
                    String idName = WynnItems.getStatNameByIndex(idIndices[i]);
                    if (stat.name().equalsIgnoreCase(idName)) {
                        amountInCategory++;
                        ValueRange valueRange = new ValueRange(idValuesMin[i], idValuesMax[i]);
                        if (stat.affectedByProficiency()) {
                            valueRange.multiply(proficiency / 100.0);
                        }
                        loreLines.add(stat.getDisplayName(valueRange));
                    }
                }
            }
            if (amountInCategory > 1) {
                loreLines.add(Text.literal("")); // empty line between categories
            }
        }
        if (!loreLines.isEmpty() && loreLines.getLast().getString().isEmpty()) {
            loreLines.removeLast(); // remove last empty line
        }

        loreLines.add(Text.literal(""));
        int levelIndex = WynnItems.getStatIndex("level");
        for (int i = 0; i < idIndices.length; i++) {
            if (idIndices[i] == levelIndex) {
                loreLines.add(WynnStat.LEVEL.getDisplayName(new ValueRange(idValuesMin[i], idValuesMax[i])));
            }
        }

        item.set(DataComponentTypes.LORE, new LoreComponent(loreLines));

        return item;
    }


    public static MutableText getModifierText(int min, int max, boolean inverted) {
        int minColor = (inverted ? -1 : 1) * min < 0 ? 0xFFff5555 : 0xFF55ff55;
        int maxColor = (inverted ? -1 : 1) * max < 0 ? 0xFFff5555 : 0xFF55ff55;
//        Text.literal(String.valueOf(min)).setStyle(Style.EMPTY.withItalic(false).withColor(minColor));

        String minSign = min > 0 ? "+" : "";
        String maxSign = max > 0 ? "+" : "";

        if (min != max) {
            return Text.literal(minSign + min)
                    .setStyle(Style.EMPTY.withItalic(false).withColor(minColor))
                    .append(Text.literal(" to ").setStyle(Style.EMPTY.withItalic(false).withColor(0xFF888888)))
                    .append(Text.literal(maxSign + max)
                            .setStyle(Style.EMPTY.withItalic(false).withColor(maxColor)));
        } else {
            return Text.literal(maxSign + max)
                    .setStyle(Style.EMPTY.withItalic(false).withColor(maxColor));
        }

    }

    public int getTierColor() {
        return switch (tier) {
            case 1 -> 0xAAfff23d;
            case 2 -> 0xAAea42ed;
            case 3 -> 0xAA2fc3e0;
            default -> 0xCC333333;
        };
    }

    public Optional<ValueRange> get(String key) {
        return get(WynnItems.getStatIndex(key));
    }

    public Optional<ValueRange> get(int targetIndex) {
        for (int i = 0; i < idIndices.length; i++) {
            if (idIndices[i] == targetIndex) {
                return Optional.of(new ValueRange(idValuesMin[i], idValuesMax[i]));
            }
        }
        return Optional.empty();
    }

}
