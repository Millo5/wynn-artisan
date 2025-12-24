package millo.wynnartisan.api;

import millo.wynnartisan.api.util.WynnStatType;
import millo.wynnartisan.system.ValueRange;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Optional;

public enum WynnStat {


    LEVEL(WynnStatType.LEVEL, true, false),

    M_TOUCHING(WynnStatType.PERCENTAGE, true, false),
    M_NOT_TOUCHING(WynnStatType.PERCENTAGE,true, false),
    M_ABOVE(WynnStatType.PERCENTAGE,true, false),
    M_UNDER(WynnStatType.PERCENTAGE,true, false),
    M_LEFT(WynnStatType.PERCENTAGE,true, false),
    M_RIGHT(WynnStatType.PERCENTAGE,true, false),

    C_DURATION(false, false),
    C_CHARGES(false, false),
    I_DURABILITYMODIFIER(false, false),

    I_AGILITYREQUIREMENT(WynnStatType.INVERTED),
    I_DEFENCEREQUIREMENT(WynnStatType.INVERTED),
    I_DEXTERITYREQUIREMENT(WynnStatType.INVERTED),
    I_INTELLIGENCEREQUIREMENT(WynnStatType.INVERTED),
    I_STRENGTHREQUIREMENT(WynnStatType.INVERTED),

    RAWAGILITY,
    RAWDEFENCE,
    RAWDEXTERITY,
    RAWINTELLIGENCE,
    RAWSTRENGTH,

    RAWHEALTH,
    HEALINGEFFICIENCY,
    HEALTHREGEN(WynnStatType.PERCENTAGE),
    HEALTHREGENRAW,
    LIFESTEAL(WynnStatType.PER_3_SEC),
    MANAREGEN(WynnStatType.PER_5_SEC),
    MANASTEAL(WynnStatType.PER_3_SEC),
    POISON(WynnStatType.PER_3_SEC),
    REFLECTION(WynnStatType.PERCENTAGE),
    THORNS,

    AIRDEFENCE,
    EARTHDEFENCE,
    ELEMENTALDEFENCE,
    FIREDEFENCE,
    THUNDERDEFENCE,
    WATERDEFENCE,

    DAMAGE(WynnStatType.PERCENTAGE),
    ELEMENTALDAMAGE(WynnStatType.PERCENTAGE),
    MAINATTACKDAMAGE(WynnStatType.PERCENTAGE),
    RAWSPELLDAMAGE,
    SPELLDAMAGE(WynnStatType.PERCENTAGE),
    EXPLODING(WynnStatType.PERCENTAGE),
    RAWATTACKSPEED,

    AIRDAMAGE(WynnStatType.PERCENTAGE),
    EARTHDAMAGE(WynnStatType.PERCENTAGE),
    FIREDAMAGE(WynnStatType.PERCENTAGE),
    THUNDERDAMAGE(WynnStatType.PERCENTAGE),
    WATERDAMAGE(WynnStatType.PERCENTAGE),
    RAWNEUTRALDAMAGE,
    RAWTHUNDERDAMAGE,
    RAWFIREDAMAGE,
    RAWWATERDAMAGE,
    RAWAIRDAMAGE,
//    RAWEARTHDAMAGE,
    RAWMAINATTACKDAMAGE,

    RAWEARTHMAINATTACKDAMAGE,
    RAWFIREMAINATTACKDAMAGE,
    RAWNEUTRALMAINATTACKDAMAGE,
    RAWTHUNDERMAINATTACKDAMAGE,
    RAWWATERMAINATTACKDAMAGE,

    AIRSPELLDAMAGE(WynnStatType.PERCENTAGE),
    EARTHSPELLDAMAGE(WynnStatType.PERCENTAGE),
    FIRESPELLDAMAGE(WynnStatType.PERCENTAGE),
    WATERSPELLDAMAGE(WynnStatType.PERCENTAGE),
    RAWFIRESPELLDAMAGE,
    //    THUNDERSPELLDAMAGE,
    RAWEARTHSPELLDAMAGE,
    RAWWATERSPELLDAMAGE,

    LOOTBONUS(WynnStatType.PERCENTAGE),
    LOOTQUALITY(WynnStatType.PERCENTAGE),
    RAWMAXMANA,
    XPBONUS(WynnStatType.PERCENTAGE),
    GATHERXPBONUS(WynnStatType.PERCENTAGE),
    GATHERSPEED(WynnStatType.PERCENTAGE),
    STEALING(WynnStatType.PERCENTAGE),

    JUMPHEIGHT,
    KNOCKBACK(WynnStatType.PERCENTAGE),
    SPRINT(WynnStatType.PERCENTAGE),
    SPRINTREGEN(WynnStatType.PERCENTAGE),
    WALKSPEED(WynnStatType.PERCENTAGE),



    ;

    private boolean hideInResult, affectedByProficiency;
    private int index;
    private WynnStatType type = WynnStatType.DEFAULT;


    WynnStat() {
        this(false, true);
    }

    WynnStat(WynnStatType type, boolean hideInResult) {
        this(hideInResult, true);
        this.type = type;
    }

    WynnStat(boolean hideInResult, boolean affectedByProficiency) {
        this.hideInResult = hideInResult;
        this.affectedByProficiency = affectedByProficiency;
        this.index = WynnItems.getStatIndex(this.name());
    }

    WynnStat(WynnStatType type, boolean hideInResult, boolean affectedByProficiency) {
        this.hideInResult = hideInResult;
        this.affectedByProficiency = affectedByProficiency;
        this.type = type;
        this.index = WynnItems.getStatIndex(this.name());
    }

    WynnStat(WynnStatType type) {
        this(false, true);
        this.type = type;
    }


    private static WynnStat[] cachedIndexValues = null;
    public static Optional<WynnStat> fromIndex(short id) {
        if (id < 0) return Optional.empty();
        if (cachedIndexValues == null) {
            cachedIndexValues = new WynnStat[WynnItems.getMaxStatIndex() + 1];
            for (WynnStat stat : values()) {
                int statIndex = WynnItems.getStatIndex(stat.name());
                if (statIndex >= 0 && statIndex < cachedIndexValues.length) {
                    cachedIndexValues[statIndex] = stat;
                }
            }
        }
        if (id >= cachedIndexValues.length) return Optional.empty();
        return Optional.ofNullable(cachedIndexValues[id]);
    }


    public boolean hideInResult() {
        return hideInResult;
    }

    public boolean affectedByProficiency() {
        return affectedByProficiency;
    }


    public MutableText getTranslatedName() {
        return Text.translatable("wynnartisan.stat." + this.name().toLowerCase());
    }

    public Text getDisplayName(ValueRange value) {
        return type.getFormattedText(getTranslatedName(), value);
    }

    public Text getDisplayName() {
        return type.getFormattedText(getTranslatedName());
    }

    public int getIndex() {
        return index;
    }

    private static final HashMap<String, WynnStat> stringToEnum = new HashMap<>();
    static {
        for (WynnStat rule : values()) {
            stringToEnum.put(rule.name().toLowerCase(), rule);
        }
    }

    public static Optional<WynnStat> fromString(String str) {
        return Optional.ofNullable(stringToEnum.get(str.toLowerCase()));
    }


    public Text toLoreEntry(int min, int max) {
        return getDisplayName(new ValueRange(min, max));
    }
}
