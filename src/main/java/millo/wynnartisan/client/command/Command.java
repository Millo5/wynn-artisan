package millo.wynnartisan.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

public abstract class Command{

    public abstract LiteralArgumentBuilder<?> getCommandBuilder();

}
