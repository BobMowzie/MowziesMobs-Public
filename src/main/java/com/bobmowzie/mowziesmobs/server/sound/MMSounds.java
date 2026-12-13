package com.bobmowzie.mowziesmobs.server.sound;

import net.minecraft.core.registries.BuiltInRegistries;
import com.bobmowzie.mowziesmobs.MMCommon;
import com.google.common.collect.ImmutableList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.JukeboxSong;
import com.bobmowzie.mowziesmobs.platform.DeferredHolder;
import com.bobmowzie.mowziesmobs.platform.DeferredRegister;

public final class MMSounds {
    public static final DeferredRegister<SoundEvent> REG = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, MMCommon.MODID);

    // Generic
    public static final DeferredHolder<SoundEvent, SoundEvent> LASER = create("laser");
    public static final DeferredHolder<SoundEvent, SoundEvent> SUNSTRIKE = create("sunstrike");

    // Wroughtnaut
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_PRE_SWING_1 = create("wroughtnaut.pre_swing1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_PRE_SWING_2 = create("wroughtnaut.pre_swing2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_PRE_SWING_3 = create("wroughtnaut.pre_swing3");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_CREAK = create("wroughtnaut.creak");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_SWING_1 = create("wroughtnaut.swing1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_SWING_2 = create("wroughtnaut.swing2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_SWING_3 = create("wroughtnaut.swing3");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_SHOUT_1 = create("wroughtnaut.shout1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_SHOUT_2 = create("wroughtnaut.shout2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_SHOUT_3 = create("wroughtnaut.shout3");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_PULL_1 = create("wroughtnaut.pull1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_PULL_2 = create("wroughtnaut.pull2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_PULL_5 = create("wroughtnaut.pull5");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_RELEASE_2 = create("wroughtnaut.release2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_WHOOSH = create("wroughtnaut.whoosh");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_HURT_1 = create("wroughtnaut.hurt1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_SCREAM = create("wroughtnaut.scream");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_GRUNT_1 = create("wroughtnaut.grunt1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_GRUNT_2 = create("wroughtnaut.grunt2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_GRUNT_3 = create("wroughtnaut.grunt3");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_AMBIENT = create("wroughtnaut.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_STEP = create("wroughtnaut.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_UNDAMAGED = create("wroughtnaut.undamaged");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_AXE_LAND = create("wroughtnaut.axe_land");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_WROUGHT_AXE_HIT = create("wroughtnaut.axe_hit");

    // Umvuthana
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_INHALE = create("umvuthana.inhale");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_BLOWDART = create("umvuthana.blowdart");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_EMERGE = create("umvuthana.emerge");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_RETRACT = create("umvuthana.retract");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_HURT = create("umvuthana.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_RATTLE = create("umvuthana.rattle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_DIE = create("umvuthana.die");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_ROAR = create("umvuthana.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_ALERT = create("umvuthana.alert");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_IDLE_1 = create("umvuthana.idle1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_IDLE_2 = create("umvuthana.idle2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_IDLE_3 = create("umvuthana.idle3");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_IDLE_4 = create("umvuthana.idle4");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_IDLE_5 = create("umvuthana.idle5");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_IDLE_6 = create("umvuthana.idle6");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_IDLE_7 = create("umvuthana.idle7");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_IDLE_8 = create("umvuthana.idle8");
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> ENTITY_UMVUTHANA_IDLE = ImmutableList.of(
            ENTITY_UMVUTHANA_IDLE_1,
            ENTITY_UMVUTHANA_IDLE_2,
            ENTITY_UMVUTHANA_IDLE_3,
            ENTITY_UMVUTHANA_IDLE_4,
            ENTITY_UMVUTHANA_IDLE_5,
            ENTITY_UMVUTHANA_IDLE_6,
            ENTITY_UMVUTHANA_IDLE_7,
            ENTITY_UMVUTHANA_IDLE_8
    );
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_ATTACK_1 = create("umvuthana.attack1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_ATTACK_2 = create("umvuthana.attack2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_ATTACK_3 = create("umvuthana.attack3");
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> ENTITY_UMVUTHANA_ATTACK = ImmutableList.of(
            ENTITY_UMVUTHANA_ATTACK_1,
            ENTITY_UMVUTHANA_ATTACK_2,
            ENTITY_UMVUTHANA_ATTACK_3
    );
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_ATTACK_BIG = create("umvuthana.attack_big");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_HEAL_START_1 = create("umvuthana.healstart1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_HEAL_START_2 = create("umvuthana.healstart2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_HEAL_START_3 = create("umvuthana.healstart3");
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> ENTITY_UMVUTHANA_HEAL_START = ImmutableList.of(
            ENTITY_UMVUTHANA_HEAL_START_1,
            ENTITY_UMVUTHANA_HEAL_START_2,
            ENTITY_UMVUTHANA_HEAL_START_3
    );
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_TELEPORT_1 = create("umvuthana.teleport1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_TELEPORT_2 = create("umvuthana.teleport2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_TELEPORT_3 = create("umvuthana.teleport3");
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> ENTITY_UMVUTHANA_TELEPORT = ImmutableList.of(
            ENTITY_UMVUTHANA_TELEPORT_1,
            ENTITY_UMVUTHANA_TELEPORT_2,
            ENTITY_UMVUTHANA_TELEPORT_3
    );

    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHANA_HEAL_LOOP = create("umvuthana.healloop");

    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHI_BELLY = create("umvuthi.belly");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHI_BURST = create("umvuthi.burst");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHI_ROAR = create("umvuthi.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SUPERNOVA_START = create("supernova.start");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SUPERNOVA_BLACKHOLE = create("supernova.blackhole");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SUPERNOVA_END = create("supernova.end");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHI_ATTACK = create("umvuthi.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHI_HURT = create("umvuthi.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHI_DIE = create("umvuthi.die");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHI_BLESS = create("umvuthi.bless");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_UMVUTHI_IDLE = create("umvuthi.idle");

    // Foliaath
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FOLIAATH_GRUNT = create("foliaath.grunt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FOLIAATH_RUSTLE = create("foliaath.rustle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FOLIAATH_MERGE = create("foliaath.emerge");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FOLIAATH_RETREAT = create("foliaath.retreat");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FOLIAATH_PANT_1 = create("foliaath.pant1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FOLIAATH_PANT_2 = create("foliaath.pant2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FOLIAATH_BITE_1 = create("foliaath.bite1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FOLIAATH_HURT = create("foliaath.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FOLIAATH_DIE = create("foliaath.die");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FOLIAATH_BABY_EAT = create("foliaath.baby.eat");

    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_ROAR = create("frostmaw.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_DIE = create("frostmaw.die");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_WHOOSH = create("frostmaw.whoosh");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_ICEBREATH = create("frostmaw.icebreath");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_ICEBREATH_START = create("frostmaw.icebreathstart");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_ICEBALL_CHARGE = create("frostmaw.iceballcharge");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_ICEBALL_SHOOT = create("frostmaw.iceballshoot");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_FROZEN_CRASH = create("frostmaw.frozencrash");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_STEP = create("frostmaw.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_LAND = create("frostmaw.land");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_ATTACK_1 = create("frostmaw.attack1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_ATTACK_2 = create("frostmaw.attack2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_ATTACK_3 = create("frostmaw.attack3");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_ATTACK_4 = create("frostmaw.attack4");
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> ENTITY_FROSTMAW_ATTACK = ImmutableList.of(
            ENTITY_FROSTMAW_ATTACK_1,
            ENTITY_FROSTMAW_ATTACK_2,
            ENTITY_FROSTMAW_ATTACK_3,
            ENTITY_FROSTMAW_ATTACK_4
    );
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_BREATH_1 = create("frostmaw.breath1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_BREATH_2 = create("frostmaw.breath2");
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> ENTITY_FROSTMAW_BREATH = ImmutableList.of(
            ENTITY_FROSTMAW_BREATH_1,
            ENTITY_FROSTMAW_BREATH_2
    );
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_LIVING_1 = create("frostmaw.living1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_LIVING_2 = create("frostmaw.living2");
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> ENTITY_FROSTMAW_LIVING = ImmutableList.of(
            ENTITY_FROSTMAW_LIVING_1,
            ENTITY_FROSTMAW_LIVING_2
    );
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTMAW_WAKEUP = create("frostmaw.wakeup");

    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_GROTTOL_STEP = create("grottol.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_GROTTOL_UNDAMAGED = create("grottol.undamaged");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_GROTTOL_BURROW = create("grottol.burrow");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_GROTTOL_DIE = create("grottol.die");

    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_LANTERN_POP = create("lantern.pop");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_LANTERN_PUFF = create("lantern.puff");

    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_NAGA_ACID_CHARGE = create("naga.acidcharge");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_NAGA_ACID_HIT = create("naga.acidhit");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_NAGA_ACID_SPIT = create("naga.acidspit");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_NAGA_ACID_SPIT_HISS = create("naga.acidspithiss");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_NAGA_FLAP_1 = create("naga.flap1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_NAGA_GROWL_1 = create("naga.growl1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_NAGA_GROWL_2 = create("naga.growl2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_NAGA_GROWL_3 = create("naga.growl3");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_NAGA_GRUNT_1 = create("naga.grunt1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_NAGA_GRUNT_2 = create("naga.grunt2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_NAGA_GRUNT_3 = create("naga.grunt3");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_NAGA_ROAR_1 = create("naga.roar1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_NAGA_ROAR_2 = create("naga.roar2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_NAGA_ROAR_3 = create("naga.roar3");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_NAGA_ROAR_4 = create("naga.roar4");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_NAGA_SWOOP = create("naga.swoop");
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> ENTITY_NAGA_ROAR = ImmutableList.of(
            ENTITY_NAGA_ROAR_1,
            ENTITY_NAGA_ROAR_2,
            ENTITY_NAGA_ROAR_3,
            ENTITY_NAGA_ROAR_4
    );
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> ENTITY_NAGA_GRUNT = ImmutableList.of(
            ENTITY_NAGA_GRUNT_1,
            ENTITY_NAGA_GRUNT_2,
            ENTITY_NAGA_GRUNT_3
    );
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> ENTITY_NAGA_GROWL = ImmutableList.of(
            ENTITY_NAGA_GROWL_1,
            ENTITY_NAGA_GROWL_2,
            ENTITY_NAGA_GROWL_3
    );

    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_AH = create("sculptor.ah");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_GREETING = create("sculptor.greeting");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_HM = create("sculptor.hm");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_LAUGH = create("sculptor.laugh");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_TEST_START = create("sculptor.test_start");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_DISAPPOINT = create("sculptor.disappoint");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_CONGRATS = create("sculptor.congrats");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_DEATH = create("sculptor.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_HURT = create("sculptor.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_ATTACK = create("sculptor.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_MAKE_GAUNTLET = create("sculptor.make_gauntlet");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_MAKE_GAUNTLET_EFFECTS = create("sculptor.make_gauntlet_effects");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_MAKE_GAUNTLET_PIECE = create("sculptor.make_gauntlet_piece");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_DISAPPEAR = create("sculptor.disappear");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_DISAPPEAR_EFFECTS = create("sculptor.disappear_effects");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_CLAP = create("sculptor.clap");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_SCULPTOR_PLATFORM_CRUMBLE = create("sculptor.platform_crumble");

    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_DAY_DEATH = create("elokosa.day.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_DAY_HURT1 = create("elokosa.day.hurt1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_DAY_HURT2 = create("elokosa.day.hurt2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_DAY_IDLE1 = create("elokosa.day.idle1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_DAY_IDLE2 = create("elokosa.day.idle2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_DAY_IDLE3 = create("elokosa.day.idle3");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_DAY_IDLE4 = create("elokosa.day.idle4");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_DAY_IDLE5 = create("elokosa.day.idle5");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_DAY_TRANSFORM = create("elokosa.day.transform");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_NIGHT_ATTACK1 = create("elokosa.night.attack1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_NIGHT_ATTACK2 = create("elokosa.night.attack2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_NIGHT_ATTACK_BIG = create("elokosa.night.attack_big");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_NIGHT_DEATH = create("elokosa.night.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_NIGHT_HURT2 = create("elokosa.night.hurt2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_NIGHT_HURT3 = create("elokosa.night.hurt3");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_NIGHT_IDLE1 = create("elokosa.night.idle1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_NIGHT_IDLE2 = create("elokosa.night.idle2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_NIGHT_IDLE3 = create("elokosa.night.idle3");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_NIGHT_IDLE4 = create("elokosa.night.idle4");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_NIGHT_IDLE5 = create("elokosa.night.idle5");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_NIGHT_SCREAM_LONG = create("elokosa.night.scream.long");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_NIGHT_SCREAM_SHORT1 = create("elokosa.night.scream.short1");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_NIGHT_SCREAM_SHORT2 = create("elokosa.night.scream.short2");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_NIGHT_TRANSFORM = create("elokosa.night.transform");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ELOKOSA_PAW = create("elokosa.paw");
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> ENTITY_ELOKOSA_DAY_HURT = ImmutableList.of(
            ENTITY_ELOKOSA_DAY_HURT1,
            ENTITY_ELOKOSA_DAY_HURT2
    );
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> ENTITY_ELOKOSA_DAY_IDLE = ImmutableList.of(
            ENTITY_ELOKOSA_DAY_IDLE1,
            ENTITY_ELOKOSA_DAY_IDLE2,
            ENTITY_ELOKOSA_DAY_IDLE3,
            ENTITY_ELOKOSA_DAY_IDLE4,
            ENTITY_ELOKOSA_DAY_IDLE5
    );
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> ENTITY_ELOKOSA_NIGHT_ATTACK = ImmutableList.of(
            ENTITY_ELOKOSA_NIGHT_ATTACK1,
            ENTITY_ELOKOSA_NIGHT_ATTACK2
    );
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> ENTITY_ELOKOSA_NIGHT_HURT = ImmutableList.of(
            ENTITY_ELOKOSA_NIGHT_HURT2,
            ENTITY_ELOKOSA_NIGHT_HURT3
    );
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> ENTITY_ELOKOSA_NIGHT_IDLE = ImmutableList.of(
            ENTITY_ELOKOSA_NIGHT_IDLE1,
            ENTITY_ELOKOSA_NIGHT_IDLE2,
            ENTITY_ELOKOSA_NIGHT_IDLE3,
            ENTITY_ELOKOSA_NIGHT_IDLE4,
            ENTITY_ELOKOSA_NIGHT_IDLE5
    );
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> ENTITY_ELOKOSA_NIGHT_SCREAM = ImmutableList.of(
            ENTITY_ELOKOSA_NIGHT_SCREAM_SHORT1,
            ENTITY_ELOKOSA_NIGHT_SCREAM_SHORT2
    );

    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_BLUFF_ATTACK = create("bluff.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_BLUFF_DEATH = create("bluff.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_BLUFF_HURT = create("bluff.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_BLUFF_IDLE = create("bluff.idle");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_BLUFF_SPIKE_EMERGE = create("bluff.spike_emerge");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_BLUFF_SPIKE_EXPLODE = create("bluff.spike_explode");

    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_SMALL_CRASH = create("geomancy.smallcrash");
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_MAGIC_SMALL = create("geomancy.hitsmall");
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_MAGIC_BIG = create("geomancy.hitbig");
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_BREAK_LARGE_1 = create("geomancy.breaklarge");
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_BREAK_LARGE_2 = create("geomancy.breaklarge2");
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_BREAK_MEDIUM_1 = create("geomancy.breakmedium");
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_BREAK_MEDIUM_2 = create("geomancy.breakmedium2");
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_BREAK_MEDIUM_3 = create("geomancy.breakmedium3");
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> EFFECT_GEOMANCY_BREAK_MEDIUM = ImmutableList.of(
            EFFECT_GEOMANCY_BREAK_MEDIUM_1,
            EFFECT_GEOMANCY_BREAK_MEDIUM_2,
            EFFECT_GEOMANCY_BREAK_MEDIUM_3
    );
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_HIT = create("geomancy.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_HIT_MEDIUM_1 = create("geomancy.hitmedium");
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_HIT_MEDIUM_2 = create("geomancy.hitmedium2");
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> EFFECT_GEOMANCY_HIT_MEDIUM = ImmutableList.of(
            EFFECT_GEOMANCY_HIT_MEDIUM_1,
            EFFECT_GEOMANCY_HIT_MEDIUM_2
    );
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_BREAK = create("geomancy.rockbreak");
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_CRASH = create("geomancy.rockcrash1");
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_CRUMBLE = create("geomancy.rockcrumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_RUMBLE_1 = create("geomancy.rumble1");
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_RUMBLE_2 = create("geomancy.rumble2");
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_RUMBLE_3 = create("geomancy.rumble3");
    public static final ImmutableList<DeferredHolder<SoundEvent, SoundEvent>> EFFECT_GEOMANCY_RUMBLE = ImmutableList.of(
            EFFECT_GEOMANCY_RUMBLE_1,
            EFFECT_GEOMANCY_RUMBLE_2,
            EFFECT_GEOMANCY_RUMBLE_3
    );
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_RUMBLE_LOOP = create("geomancy.rumble_loop");

    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_HIT_SMALL = create("geomancy.smallrockhit");
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_BOULDER_CHARGE = create("geomancy.bouldercharge");
    public static final DeferredHolder<SoundEvent, SoundEvent> EFFECT_GEOMANCY_MAGIC_CHARGE_SMALL = create("geomancy.magicchargesmall");

    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_GONG = create("block.gong");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_RAKE_SAND = create("block.rakesand");

    public static final DeferredHolder<SoundEvent, SoundEvent> MISC_GROUNDHIT_1 = create("misc.groundhit1");
    public static final DeferredHolder<SoundEvent, SoundEvent> MISC_GROUNDHIT_2 = create("misc.groundhit2");
    public static final DeferredHolder<SoundEvent, SoundEvent> MISC_METAL_IMPACT = create("misc.metal_impact");

    // Jukebox Songs
    public static ResourceKey<JukeboxSong> JUKEBOX_PETIOLE = ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.fromNamespaceAndPath(MMCommon.MODID, "14"));

    // Music
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_BLACK_PINK = create("music.black_pink");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_PETIOLE = create("music.petiole");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_UMVUTHI_THEME = create("music.umvuthi_theme");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_FERROUS_WROUGHTNAUT_THEME = create("music.ferrous_wroughtnaut_theme");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_FROSTMAW_THEME = create("music.frostmaw_theme");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_SCULPTOR_THEME_INTRO = create("music.sculptor_theme_intro");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_SCULPTOR_THEME_LEVEL1_1 = create("music.sculptor_theme_level1_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_SCULPTOR_THEME_LEVEL1_2 = create("music.sculptor_theme_level1_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_SCULPTOR_THEME_LEVEL2_1 = create("music.sculptor_theme_level2_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_SCULPTOR_THEME_LEVEL2_2 = create("music.sculptor_theme_level2_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_SCULPTOR_THEME_TRANSITION = create("music.sculptor_theme_transition");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_SCULPTOR_THEME_LEVEL3_1 = create("music.sculptor_theme_level3_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_SCULPTOR_THEME_LEVEL3_2 = create("music.sculptor_theme_level3_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_SCULPTOR_THEME_ENDING = create("music.sculptor_theme_ending");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_SCULPTOR_THEME_OUTRO = create("music.sculptor_theme_outro");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_SCULPTOR_THEME_COMBAT = create("music.sculptor_theme_combat");

    private static DeferredHolder<SoundEvent, SoundEvent> create(String name) {
        return REG.register(name, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(MMCommon.MODID, name)));
    }
}