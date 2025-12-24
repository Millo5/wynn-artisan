package millo.wynnartisan.api;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

import java.util.List;

public enum WynnCraftableItem {

    WAND(WynnSkill.WOODWORKING, Items.STICK),
    BOW(WynnSkill.WOODWORKING, Items.BOW),
    RELIC(WynnSkill.WOODWORKING, Items.POTION, 1667, "item_tier_normal"),
    SPEAR(WynnSkill.WEAPONSMITHING, Items.IRON_SHOVEL),
    DAGGER(WynnSkill.WEAPONSMITHING, Items.SHEARS),

    HELMET(WynnSkill.ARMOURING, Items.IRON_HELMET),
    CHESTPLATE(WynnSkill.ARMOURING, Items.IRON_CHESTPLATE),
    LEGGINGS(WynnSkill.TAILORING, Items.LEATHER_LEGGINGS),
    BOOTS(WynnSkill.TAILORING, Items.LEATHER_BOOTS),

    POTION(WynnSkill.ALCHEMISM, Items.POTION),
    FOOD(WynnSkill.COOKING, Items.COOKED_BEEF),
    SCROLL(WynnSkill.SCRIBING, Items.DIAMOND_AXE, 42),

    RING(WynnSkill.JEWELING, Items.POTION, 1346, ""),
    BRACELET(WynnSkill.JEWELING, Items.POTION, 1373, ""),
    NECKLACE(WynnSkill.JEWELING, Items.POTION, 1388, "");

    private final WynnSkill skill;
    private final Item item;
    private final ItemStack itemStack;

    WynnCraftableItem(WynnSkill skill, Item item) {
        this.skill = skill;
        this.item = item;
        itemStack = new ItemStack(item);
        itemStack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(formatName(name())).setStyle(Style.EMPTY));
    }

    WynnCraftableItem(WynnSkill wynnSkill, Item item, float floats, String strings) {
        this(wynnSkill, item);
        itemStack.set(DataComponentTypes.CUSTOM_MODEL_DATA, new CustomModelDataComponent(
                List.of(floats), List.of(), List.of(), List.of()
        ));
    }

    WynnCraftableItem(WynnSkill wynnSkill, Item item, int damage) {
        this(wynnSkill, item);
        this.itemStack.setDamage(damage);
    }

    public WynnSkill getSkill() {
        return skill;
    }

    public Item getItem() {
        return item;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    private static String formatName(String name) {
        String lower = name.toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}
