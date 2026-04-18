/*
 * Copyright (c) 2024, Carlo
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package net.runelite.client.plugins.tobhelper;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup("tobhelper")
public interface TobHelperConfig extends Config
{
	@ConfigSection(
		name = "Maiden",
		description = "Maiden settings",
		position = 0
	)
	String MAIDEN_SECTION = "maiden";

	@ConfigSection(
		name = "Bloat",
		description = "Bloat settings",
		position = 1
	)
	String BLOAT_SECTION = "bloat";

	@ConfigSection(
		name = "Nylocas",
		description = "Nylocas settings",
		position = 2
	)
	String NYLOCAS_SECTION = "nylocas";

	@ConfigSection(
		name = "Sotetseg",
		description = "Sotetseg settings",
		position = 3
	)
	String SOTETSEG_SECTION = "sotetseg";

	@ConfigSection(
		name = "Xarpus",
		description = "Xarpus settings",
		position = 4
	)
	String XARPUS_SECTION = "xarpus";

	@ConfigSection(
		name = "Verzik Vitur",
		description = "Verzik Vitur settings",
		position = 5
	)
	String VERZIK_SECTION = "verzik";

	// --- Maiden ---
	@ConfigItem(
		keyName = "maidenAttackCountdown",
		name = "Attack countdown",
		description = "10-tick attack loop (0 = attack tick, then 9 down to 1). Resyncs when Maiden plays her blood attack (8091) "
			+ "or special attack (8092) animation so the cycle recovers if it drifts.",
		position = 0,
		section = MAIDEN_SECTION
	)
	default boolean maidenAttackCountdown()
	{
		return true;
	}

	@ConfigItem(
		keyName = "maidenAttackHullHighlight",
		name = "Highlight Maiden",
		description = "Brief hull outline on Maiden when an attack starts — color follows the animation (blood vs tornado).",
		position = 1,
		section = MAIDEN_SECTION
	)
	default boolean maidenAttackHullHighlight()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "maidenAttackHullBloodColor",
		name = "Blood attack highlight",
		description = "Hull outline during the blood attack (animation 8091).",
		position = 2,
		section = MAIDEN_SECTION
	)
	default Color maidenAttackHullBloodColor()
	{
		return new Color(255, 70, 70, 230);
	}

	@Alpha
	@ConfigItem(
		keyName = "maidenAttackHullTornadoColor",
		name = "Tornado attack highlight",
		description = "Hull outline during the tornado / special attack (animation 8092).",
		position = 3,
		section = MAIDEN_SECTION
	)
	default Color maidenAttackHullTornadoColor()
	{
		return new Color(180, 100, 255, 230);
	}

	@ConfigItem(
		keyName = "maidenCrabFreezeFlash",
		name = "Crab freeze flash",
		description = "Brief screen flash when Maiden crosses below 75%, 55%, and 35% HP (blood spawns / freeze timing). "
			+ "Uses NPC HP from the client when available.",
		position = 4,
		section = MAIDEN_SECTION
	)
	default boolean maidenCrabFreezeFlash()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "maidenCrabFreezeFlashColor",
		name = "Flash color",
		description = "Flash overlay color and opacity (lower alpha = subtler).",
		position = 5,
		section = MAIDEN_SECTION
	)
	default Color maidenCrabFreezeFlashColor()
	{
		return new Color(160, 210, 255, 55);
	}

	// --- Bloat ---
	@ConfigItem(
		keyName = "bloatHideOtherPlayersInArena",
		name = "Hide others",
		description = "While you stand on the Bloat combat floor, completely hides other players (3D and overhead). "
			+ "Only applies in the Bloat arena, not the outer waiting area.",
		position = 0,
		section = BLOAT_SECTION
	)
	default boolean bloatHideOtherPlayersInArena()
	{
		return false;
	}

	@ConfigItem(
		keyName = "bloatHideLocalPlayerInArena",
		name = "Hide self",
		description = "While you stand on the Bloat combat floor (past the lobby gates), hides your player model so you can see "
			+ "through yourself. A light outline shows your position (see outline color below). Does not affect other rooms.",
		position = 1,
		section = BLOAT_SECTION
	)
	default boolean bloatHideLocalPlayerInArena()
	{
		return false;
	}

	@Alpha
	@ConfigItem(
		keyName = "bloatHideLocalOutlineColor",
		name = "Self outline color",
		description = "Outline drawn when \"Hide self\" is on (width and feather are fixed for a light silhouette).",
		position = 2,
		section = BLOAT_SECTION
	)
	default Color bloatHideLocalOutlineColor()
	{
		return new Color(220, 235, 255, 200);
	}

	@ConfigItem(
		keyName = "enabledBloatRemoveFloor",
		name = "Remove floor",
		description = "Hides Bloat drain/grate ground objects (IDs 32941–32948). Same in entry and normal mode.",
		position = 3,
		section = BLOAT_SECTION
	)
	default boolean enabledBloatRemoveFloor()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bloatSkyboxOverride",
		name = "Override skybox",
		description = "Sets the client skybox color while you are in the Bloat room (instance template map regions + nearby "
			+ "drain/grates when visible). Works with remove-floor on — detection does not rely on grate objects alone. "
			+ "117 HD in ToB only follows the client sky if you enable 117 HD \"Override sky\" and set "
			+ "\"Default sky color\" to \"RuneLite Skybox\"; otherwise only the vanilla GPU path follows this setting.",
		position = 4,
		section = BLOAT_SECTION
	)
	default boolean bloatSkyboxOverride()
	{
		return false;
	}

	@Alpha
	@ConfigItem(
		keyName = "bloatSkyboxColor",
		name = "Skybox color",
		description = "Color picker (includes alpha). With 117 HD in ToB, also set 117 HD Override sky + Default sky color: RuneLite Skybox, or this has no effect on the HD sky.",
		position = 5,
		section = BLOAT_SECTION
	)
	default Color bloatSkyboxColor()
	{
		return new Color(200, 220, 255, 255);
	}

	@ConfigItem(
		keyName = "bloatSalveAmuletWarning",
		name = "Salve amulet warning",
		description = "Shows \"Equip Salve Amulet\" at the top when Pestilent Bloat is alive, you are in the Bloat room, "
			+ "and no Salve amulet is equipped (any Salve / (e) / (i) / (ei) variant).",
		position = 6,
		section = BLOAT_SECTION
	)
	default boolean bloatSalveAmuletWarning()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bloatWalkCountdown",
		name = "Walking → down timer",
		description = "After the first time Bloat wakes from sleep, shows a simple tick counter from his stand tick: counts down "
			+ "33→0, then turns red and counts 1…12. While he is sleeping, shows a 32-tick countdown until he stands. "
			+ "Nothing is shown during the opening chase before the first down. Text only — does not outline Bloat.",
		position = 7,
		section = BLOAT_SECTION
	)
	default boolean bloatWalkCountdown()
	{
		return true;
	}

	// --- Nylocas ---
	@ConfigItem(
		keyName = "nylocasAttackRole",
		name = "Nylo room: your role",
		description = "Off: no wave-room attack tweaks. All: color every wave-room Nylocas + menu names, no reorder. "
			+ "Melee/Ranged/Magic: pick which Nylocas type to prioritize — Melee = Ischyros (grey), "
			+ "Ranged = Toxobolos (green), Magic = Hagios (blue). On stacked tiles, that style's Attack is moved to the "
			+ "top slot (same idea as Plugin Hub Nyloer); other Attacks stay normal left-click. Does not change Verzik ordering.",
		position = 0,
		section = NYLOCAS_SECTION
	)
	default NylocasAttackRole nylocasAttackRole()
	{
		return NylocasAttackRole.OFF;
	}

	@ConfigItem(
		keyName = "nylocasPriorityTargetHighlights",
		name = "Priority target true tile & menu",
		description = "Wave room: when your role is All or Melee/Ranged/Magic, outlines true tiles and colors menu names "
			+ "(grey = Ischyros, green = Toxobolos, blue = Hagios); with All, every styled wave crab is shown. Verzik: "
			+ "always outlines all three Verzik Nylocas types (role can be Off) for freezes.",
		position = 1,
		section = NYLOCAS_SECTION
	)
	default boolean nylocasPriorityTargetHighlights()
	{
		return true;
	}

	// --- Sotetseg ---
	@ConfigItem(
		keyName = "enabledSotetseg",
		name = "Highlight projectiles",
		description = "Highlight projectiles hidden beneath Sotetseg",
		position = 0,
		section = SOTETSEG_SECTION
	)
	default boolean enabledSotetseg()
	{
		return true;
	}

	@ConfigItem(
		keyName = "sotetsegOrbCounter",
		name = "Magic orb countdown (big ball)",
		description = "Shows remaining orbs before the large shared ball: starts at 10 and counts down by 1 for each magic "
			+ "or ranged orb projectile from Sotetseg (also when the client omits the projectile source actor — matched by "
			+ "spawn tile near the boss). Resets to 10 when the shared ball animation plays. The count persists through the "
			+ "maze between phases (same cycle across the fight). Drawn under Sotetseg like other boss attack overlays.",
		position = 1,
		section = SOTETSEG_SECTION
	)
	default boolean sotetsegOrbCounter()
	{
		return true;
	}

	// --- Xarpus ---
	@ConfigItem(
		keyName = "xarpusPostGraveStandCountdown",
		name = "Opening countdown",
		description = "After the exhumed/grave phase, the first time Xarpus stands (fly-up animation) he waits before ranged "
			+ "attacks — shows 9 down to 0 above him for 10 ticks (one number per tick), once per fight.",
		position = 0,
		section = XARPUS_SECTION
	)
	default boolean xarpusPostGraveStandCountdown()
	{
		return true;
	}

	@ConfigItem(
		keyName = "xarpusPoisonCountdown",
		name = "Standard countdown",
		description = "Shows countdown above Xarpus in combat (4 ticks per loop: 0 = attack tick, then 3, 2, 1). "
			+ "Synced when his ranged poison attack animation plays.",
		position = 1,
		section = XARPUS_SECTION
	)
	default boolean xarpusPoisonCountdown()
	{
		return true;
	}

	@ConfigItem(
		keyName = "xarpusPhase3RotationCountdown",
		name = "Reflect countdown",
		description = "After his \"Screeeetch\" overhead (~25% HP), shows 7 down to 0 over 8 ticks. Each time his facing "
			+ "(orientation) changes, the 8-tick cycle restarts — same animation, rotation-only.",
		position = 2,
		section = XARPUS_SECTION
	)
	default boolean xarpusPhase3RotationCountdown()
	{
		return true;
	}

	// --- Verzik ---
	@ConfigItem(
		keyName = "verzikPhase2AttackCountdown",
		name = "Phase 2 attack countdown",
		description = "4-tick attack loop (0 = attack tick, then 3, 2, 1). Syncs on phase 2 magic (blue ball), "
			+ "lightning, or melee attack animations.",
		position = 0,
		section = VERZIK_SECTION
	)
	default boolean verzikPhase2AttackCountdown()
	{
		return true;
	}

	@ConfigItem(
		keyName = "verzikPhase3AttackCountdown",
		name = "Phase 3 attack countdown",
		description = "From the first tick she is idle in phase 3 (after the P2→P3 transition) until her first attack, "
			+ "counts down 5…0 over 6 ticks, then the normal loop applies. Web spin (8127) and yellow phase (8126): counter "
			+ "hidden; when she returns to idle, counts down 10…0 over 11 ticks, then the normal 7/5-tick loop resumes. "
			+ "Pass It On green orb (projectile id 1598) also starts that same 10…0 from orb spawn. "
			+ "At 20%+ HP: 7-tick loop (0 = attack tick, then 6 down to 1). Under 20% HP: 5-tick loop (0, then 4 down to 1). "
			+ "Synced on phase 3 melee, magic, or ranged attacks (not yellow/web).",
		position = 1,
		section = VERZIK_SECTION
	)
	default boolean verzikPhase3AttackCountdown()
	{
		return true;
	}

	@ConfigItem(
		keyName = "verzikPhase3YellowTickCounter",
		name = "Yellow phase tick countdown",
		description = "When Verzik starts the yellow / powerblast animation (8126) in phase 3, counts down from 14 to 0 over "
			+ "15 game ticks. Shown on a separate line just above the phase 3 attack counter when both are visible.",
		position = 2,
		section = VERZIK_SECTION
	)
	default boolean verzikPhase3YellowTickCounter()
	{
		return true;
	}

	@ConfigItem(
		keyName = "verzikPhase3PrayerHullHighlight",
		name = "Phase 3 hull highlight",
		description = "Briefly outlines Verzik when she starts an attack: red = Protect from Melee, green = Range, "
			+ "blue = Magic (powerblast uses Magic). Helps swap prayer quickly.",
		position = 3,
		section = VERZIK_SECTION
	)
	default boolean verzikPhase3PrayerHullHighlight()
	{
		return true;
	}

	@Range(
		min = 1,
		max = 15
	)
	@ConfigItem(
		keyName = "verzikPhase3PrayerHullHighlightTicks",
		name = "Hull highlight duration",
		description = "How many game ticks the colored hull outline stays visible after each attack animation starts.",
		position = 4,
		section = VERZIK_SECTION
	)
	default int verzikPhase3PrayerHullHighlightTicks()
	{
		return 3;
	}

	@Alpha
	@ConfigItem(
		keyName = "verzikP3HullMagicColor",
		name = "Magic hull color",
		description = "Outline when Verzik uses magic or powerblast (Protect from Magic).",
		position = 5,
		section = VERZIK_SECTION
	)
	default Color verzikP3HullMagicColor()
	{
		return new Color(115, 175, 255, 230);
	}

	@Alpha
	@ConfigItem(
		keyName = "verzikP3HullMeleeColor",
		name = "Melee hull color",
		description = "Outline when Verzik uses a melee attack (Protect from Melee).",
		position = 6,
		section = VERZIK_SECTION
	)
	default Color verzikP3HullMeleeColor()
	{
		return new Color(255, 70, 70, 230);
	}

	@Alpha
	@ConfigItem(
		keyName = "verzikP3HullRangedColor",
		name = "Ranged hull color",
		description = "Outline when Verzik uses a ranged attack (Protect from Missiles).",
		position = 7,
		section = VERZIK_SECTION
	)
	default Color verzikP3HullRangedColor()
	{
		return new Color(70, 235, 110, 230);
	}
}
