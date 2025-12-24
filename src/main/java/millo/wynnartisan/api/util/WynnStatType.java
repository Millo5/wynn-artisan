package millo.wynnartisan.api.util;

import millo.wynnartisan.system.ValueRange;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

import java.awt.*;

public enum WynnStatType {
    DEFAULT,
    INVERTED,
    PERCENTAGE,
    PER_3_SEC,
    PER_5_SEC,
    LEVEL,

    ;


    public Text getFormattedText(MutableText statName, ValueRange value) {
        statName.setStyle(Style.EMPTY.withItalic(false).withColor(new Color(125, 125, 125).getRGB()));

        return switch (this) {
            case DEFAULT -> value.toText(false).append(" ").append(statName);
            case INVERTED -> value.toText(true).append(" ").append(statName);
            case PERCENTAGE -> value.toText(false).append("% ").append(statName);
            case PER_3_SEC -> value.toText(false).append("/3s ").append(statName);
            case PER_5_SEC -> value.toText(false).append("/5s ").append(statName);
            case LEVEL -> statName.append(Text.literal(" " + value.getMax()).withColor(0xffffff));
        };
    }

    public Text getFormattedText(MutableText statName) {
        if (this == PERCENTAGE) return statName.append(Text.literal(" %"));;
        return statName;
    }

}
