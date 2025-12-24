package millo.wynnartisan.system;

import millo.wynnartisan.api.WynnIngredient;
import net.minecraft.text.MutableText;

public class ValueRange {

    private int min;
    private int max;

    public ValueRange(int min, int max) {
        this.min = min;
        this.max = max;
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }

    public boolean singleValue() {
        return min == max;
    }

    public ValueRange copy() {
        return new ValueRange(min, max);
    }

    public ValueRange multiply(double factor) {
        this.min = (int) Math.floor((double) this.min * factor);
        this.max = (int) Math.floor((double) this.max * factor);
        if (this.min > this.max) {
            int temp = this.min;
            this.min = this.max;
            this.max = temp;
        }
        return copy();
    }

    public ValueRange add(ValueRange other) {
        this.min += other.min;
        this.max += other.max;
        return copy();
    }

    @Override
    public String toString() {
        if (singleValue()) {
            return String.valueOf(min);
        } else {
            return "[" + min + ", " + max + "]";
        }
    }

    public MutableText toText(boolean inverted) {
        return WynnIngredient.getModifierText(min, max, inverted);
    }
}
