package millo.wynnartisan.client;

import millo.wynnartisan.client.command.CommandArtisan;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;

public class WynnartisanClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(new CommandArtisan().getCommandBuilder());
        });

    }

}
