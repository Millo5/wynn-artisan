package millo.wynnartisan.client.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import millo.wynnartisan.WynnArtisan;
import millo.wynnartisan.api.WynnAPI;
import millo.wynnartisan.api.WynnIngredient;
import millo.wynnartisan.api.WynnItems;
import millo.wynnartisan.artisan.gui.CrafterScreen;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class CommandArtisan extends Command {

    @Override
    public LiteralArgumentBuilder<FabricClientCommandSource> getCommandBuilder() {
        return ClientCommandManager.literal("artisan")
                .executes(context -> {
                    WynnArtisan.MC.send(() -> WynnArtisan.MC.setScreen(new CrafterScreen()));
                    return 1;
                })
                .then(ClientCommandManager.literal("load")
                        .executes(context -> {
                            WynnAPI.get().fetchItems(() -> {
                                ClientPlayerEntity player = WynnArtisan.MC.player;
                                if (player == null) return;

                                player.sendMessage(Text.literal("WynnArtisan: Item database loaded."), false);
                            });
                            return 1;
                        })
                )
                .then(ClientCommandManager.literal("view").then(ClientCommandManager.argument("item_id", StringArgumentType.greedyString())
                        .executes(context -> {
                            String itemId = StringArgumentType.getString(context, "item_id");
                            WynnIngredient ing = WynnItems.getIngredientByName(itemId);

                            ClientPlayerEntity player = WynnArtisan.MC.player;
                            if (player == null) return 1;

                            if (ing != null) {
                                player.sendMessage(Text.literal("Ingredient: " + ing), false);
                            } else {
                                player.sendMessage(Text.literal("Ingredient not found: " + itemId), false);
                            }

                            return 1;
                        })
                ))
                .then(ClientCommandManager.literal("getitem").then(ClientCommandManager.argument("item_id", StringArgumentType.greedyString())
                        .executes(context -> {
                            String itemId = StringArgumentType.getString(context, "item_id");
                            WynnIngredient ing = WynnItems.getIngredientByName(itemId);
                            ClientPlayerEntity player = WynnArtisan.MC.player;
                            if (player == null) return 1;

                            if (ing == null) {
                                player.sendMessage(Text.literal("Ingredient not found: " + itemId), false);
                                return 1;
                            }

                            player.getInventory().insertStack(ing.getDisplayStack());


//                            Optional<Item> itemOptional = WynnItems.getInstance().get(itemId);
//                            if (itemOptional.isEmpty()) {
//                                ClientPlayerEntity player = WynnArtisan.MC.player;
//                                if (player == null) return 1;
//
//                                player.sendMessage(Text.literal("Item not found: " + itemId), false);
//                                return 1;
//                            }
//
//                            Item item = itemOptional.get();
//                            ItemStack stack = WynnItems.getInstance().createItemStack(item, 1);
//
//                            ClientPlayerEntity player = WynnArtisan.MC.player;
//                            if (player == null) return 1;
//
//                            player.getInventory().insertStack(stack);

                            return 1;
                        })
                ))
                .then(ClientCommandManager.literal("testrecipe")
                        .executes(context -> {
                            ItemStack item = WynnArtisan.MC.player.getInventory().getMainHandStack();
                            System.out.println(item);
                            System.out.println(item.get(DataComponentTypes.CUSTOM_MODEL_DATA));
                            System.out.println(item.get(DataComponentTypes.DAMAGE));

//                            BruteForce bruteForce = new BruteForce(WynnSkill.ARMOURING);
//                            bruteForce.addParameter(new BruteForceIdentificationParameter("xpBonus", 1));
//                            bruteForce.addParameter(new BruteForceDurabilityRule(d -> false));
//                            bruteForce.addParameter(new BruteForceLevelRule(20));
//                            bruteForce.go();

                            return 1;
                        })
                )
                .then(ClientCommandManager.literal("ingredients")
                        .executes(context -> {
//                            WynnItems.getInstance().getIngredients().forEach(ingredient -> {
//                                ClientPlayerEntity player = WynnArtisan.MC.player;
//                                if (player == null) return;
//
//                                player.sendMessage(Text.literal(ingredient), false);
//                            });
                            return 1;
                        })
                );
    }


    private void execute(CommandContext<FabricClientCommandSource> context) {
        ClientPlayerEntity player = WynnArtisan.MC.player;
        if (player == null) return;

//        if (!WynnItems.getInstance().isLoaded()) WynnAPI.get().fetchItems(() -> {
//            WynnItems.getInstance().getIngredients().forEach(ingredient -> {
//                player.sendMessage(Text.literal(ingredient), false);
//            });
//        });
    }


}
