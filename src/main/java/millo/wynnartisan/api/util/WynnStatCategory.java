package millo.wynnartisan.api.util;

import millo.wynnartisan.api.WynnStat;

public enum WynnStatCategory {

    LONGEVITY(
            WynnStat.C_DURATION,
            WynnStat.C_CHARGES,
            WynnStat.I_DURABILITYMODIFIER
    ),
    REQUIREMENTS(
            WynnStat.I_STRENGTHREQUIREMENT,
            WynnStat.I_DEXTERITYREQUIREMENT,
            WynnStat.I_INTELLIGENCEREQUIREMENT,
            WynnStat.I_DEFENCEREQUIREMENT,
            WynnStat.I_AGILITYREQUIREMENT
    ),
    RAW_SKILLS(
            WynnStat.RAWSTRENGTH,
            WynnStat.RAWDEXTERITY,
            WynnStat.RAWINTELLIGENCE,
            WynnStat.RAWDEFENCE,
            WynnStat.RAWAGILITY
    ),
    SURVIVAL(
            WynnStat.RAWHEALTH,
            WynnStat.HEALINGEFFICIENCY,
            WynnStat.HEALTHREGEN,
            WynnStat.HEALTHREGENRAW,
            WynnStat.LIFESTEAL,
            WynnStat.MANAREGEN,
            WynnStat.MANASTEAL,
            WynnStat.POISON,
            WynnStat.REFLECTION,
            WynnStat.THORNS
    ),
    DEFENCES(
            WynnStat.AIRDEFENCE,
            WynnStat.EARTHDEFENCE,
            WynnStat.ELEMENTALDEFENCE,
            WynnStat.FIREDEFENCE,
            WynnStat.THUNDERDEFENCE,
            WynnStat.WATERDEFENCE
    ),
    DAMAGE_GENERIC(
            WynnStat.DAMAGE,
            WynnStat.ELEMENTALDAMAGE,
            WynnStat.MAINATTACKDAMAGE,
            WynnStat.RAWMAINATTACKDAMAGE,
            WynnStat.SPELLDAMAGE,
            WynnStat.RAWSPELLDAMAGE,
            WynnStat.EXPLODING,
            WynnStat.RAWATTACKSPEED
    ),
    DAMAGE_ELEMENTAL(
            WynnStat.AIRDAMAGE,
            WynnStat.EARTHDAMAGE,
            WynnStat.FIREDAMAGE,
            WynnStat.THUNDERDAMAGE,
            WynnStat.WATERDAMAGE,

            WynnStat.RAWNEUTRALDAMAGE,
            WynnStat.RAWTHUNDERDAMAGE,
            WynnStat.RAWFIREDAMAGE,
            WynnStat.RAWWATERDAMAGE,
            WynnStat.RAWAIRDAMAGE
//            WynnStat.RAWEARTHDAMAGE
    ),
    DAMAGE_ELEMENTAL_SPELL( // missing a couple lol
            WynnStat.AIRSPELLDAMAGE,
            WynnStat.EARTHSPELLDAMAGE,
            WynnStat.FIRESPELLDAMAGE,
            // WynnStat.THUNDERSPELLDAMAGE,
            WynnStat.WATERSPELLDAMAGE,

            WynnStat.RAWFIRESPELLDAMAGE,
            WynnStat.RAWEARTHSPELLDAMAGE,
            WynnStat.RAWWATERSPELLDAMAGE
            // WynnStat.RAWTHUNDERSPELLDAMAGE
            // WynnStat.RAWAIRSPELLDAMAGE
    ),
    DAMAGE_ELEMENTAL_MAIN(
            WynnStat.RAWEARTHMAINATTACKDAMAGE,
            WynnStat.RAWFIREMAINATTACKDAMAGE,
            WynnStat.RAWNEUTRALMAINATTACKDAMAGE,
            WynnStat.RAWTHUNDERMAINATTACKDAMAGE,
            WynnStat.RAWWATERMAINATTACKDAMAGE
    ),
    LOOT(
            WynnStat.LOOTBONUS,
            WynnStat.LOOTQUALITY,
            WynnStat.RAWMAXMANA,
            WynnStat.XPBONUS,
            WynnStat.GATHERXPBONUS,
            WynnStat.GATHERSPEED,
            WynnStat.STEALING
    ),
    MOBILITY(
            WynnStat.JUMPHEIGHT,
            WynnStat.KNOCKBACK,
            WynnStat.SPRINT,
            WynnStat.SPRINTREGEN,
            WynnStat.WALKSPEED
    ),
    EFFECTIVENESS(
            WynnStat.M_TOUCHING,
            WynnStat.M_NOT_TOUCHING,
            WynnStat.M_ABOVE,
            WynnStat.M_UNDER,
            WynnStat.M_LEFT,
            WynnStat.M_RIGHT
    ),


    ;

    public final WynnStat[] stats;
    WynnStatCategory(WynnStat... stats) {
        this.stats = stats;
    }



}
