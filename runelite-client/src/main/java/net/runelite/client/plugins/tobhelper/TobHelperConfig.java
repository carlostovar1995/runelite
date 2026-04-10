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
		name = "Sotetseg",
		description = "Sotetseg settings",
		position = 0
	)
	String SOTETSEG_SECTION = "sotetseg";

	@ConfigSection(
		name = "Maiden",
		description = "Maiden settings",
		position = 1
	)
	String MAIDEN_SECTION = "maiden";

	@ConfigSection(
		name = "Bloat",
		description = "Bloat settings",
		position = 2
	)
	String BLOAT_SECTION = "bloat";

	@ConfigSection(
		name = "Nylocas",
		description = "Nylocas settings",
		position = 3
	)
	String NYLOCAS_SECTION = "nylocas";

	// NYLOCAS SETTINGS
	@ConfigItem(
		keyName = "nylocasAttackRole",
		name = "Nylo room: your role",
		description = "When not Off, Attack is deprioritized on Theatre Nylocas that are not weak to your style "
			+ "(melee role → ranged crabs, ranged → magic, magic → melee). Helps left-click match the correct spawns. "
			+ "Does not affect Verzik’s Nylocas.",
		section = NYLOCAS_SECTION
	)
	default NylocasAttackRole nylocasAttackRole()
	{
		return NylocasAttackRole.OFF;
	}

	@ConfigItem(
		keyName = "nylocasPriorityTargetHighlights",
		name = "Priority target true tile & menu",
		description = "When your role is not Off, outlines the server true tile of Nylocas you should attack and colors "
			+ "their name in the right-click menu: red = melee, green = ranged, blue = magic.",
		section = NYLOCAS_SECTION
	)
	default boolean nylocasPriorityTargetHighlights()
	{
		return true;
	}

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

	// VERZIK SETTINGS
	@ConfigItem(
		keyName = "verzikPhase3AttackCountdown",
		name = "Phase 3 attack countdown",
		description = "7-tick attack loop while she is at 20% HP or above (0 = attack tick, then 6 down to 1). "
			+ "Under 20% HP the loop is 5 ticks (0, then 4 down to 1). Synced on phase 3 melee, magic, ranged, or powerblast animations.",
		section = VERZIK_SECTION
	)
	default boolean verzikPhase3AttackCountdown()
	{
		return true;
	}

	@ConfigItem(
		keyName = "verzikPhase3PrayerHullHighlight",
		name = "Phase 3 attack hull highlight",
		description = "Briefly outlines Verzik when she starts an attack: red = Protect from Melee, green = Range, "
			+ "blue = Magic (powerblast uses Magic). Helps swap prayer quickly.",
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
		name = "Hull highlight duration (ticks)",
		description = "How many game ticks the colored hull outline stays visible after each attack animation starts.",
		section = VERZIK_SECTION
	)
	default int verzikPhase3PrayerHullHighlightTicks()
	{
		return 3;
	}

	@Alpha
	@ConfigItem(
		keyName = "verzikP3HullMeleeColor",
		name = "Melee hull color",
		description = "Outline when Verzik uses a melee attack (Protect from Melee).",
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
		section = VERZIK_SECTION
	)
	default Color verzikP3HullRangedColor()
	{
		return new Color(70, 235, 110, 230);
	}

	@Alpha
	@ConfigItem(
		keyName = "verzikP3HullMagicColor",
		name = "Magic hull color",
		description = "Outline when Verzik uses magic or powerblast (Protect from Magic).",
		section = VERZIK_SECTION
	)
	default Color verzikP3HullMagicColor()
	{
		return new Color(115, 175, 255, 230);
	}

	// MAIDEN SETTINGS
	@ConfigItem(
		keyName = "maidenCrabFreezeFlash",
		name = "Crab freeze flash",
		description = "Brief screen flash when Maiden crosses below 75%, 55%, and 35% HP (blood spawns / freeze timing). "
			+ "Uses NPC HP from the client when available.",
		section = MAIDEN_SECTION
	)
	default boolean maidenCrabFreezeFlash()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "maidenCrabFreezeFlashColor",
		name = "Crab freeze flash color",
		description = "Flash overlay color and opacity (lower alpha = subtler).",
		section = MAIDEN_SECTION
	)
	default Color maidenCrabFreezeFlashColor()
	{
		return new Color(160, 210, 255, 55);
	}

	@ConfigItem(
		keyName = "maidenProjectileHighlights",
		name = "Highlight projectiles",
		description = "Small center dot on Maiden's blood and shadow projectiles (same projection as Sotetseg; good for testing).",
		section = MAIDEN_SECTION
	)
	default boolean maidenProjectileHighlights()
	{
		return true;
	}

	@ConfigItem(
		keyName = "maidenAttackCountdown",
		name = "Attack countdown (testing)",
		description = "6-tick attack loop (0 = attack tick, then 5 down to 1). Resyncs when Maiden plays her blood attack (8091) "
			+ "or special attack (8092) animation so the cycle recovers if it drifts.",
		section = MAIDEN_SECTION
	)
	default boolean maidenAttackCountdown()
	{
		return true;
	}

	// BLOAT SETTINGS
	@ConfigItem(
		keyName = "enabledBloatRemoveFloor",
		name = "Remove Floor",
		description = "Hides Bloat drain/grate ground objects (IDs 32941–32948). Same in entry and normal mode.",
		section = BLOAT_SECTION
	)
	default boolean enabledBloatRemoveFloor()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bloatSkyboxOverride",
		name = "Override skybox (Bloat)",
		description = "Sets the client skybox color while you are in the Bloat room (instance template map regions + nearby "
			+ "drain/grates when visible). Works with remove-floor on — detection does not rely on grate objects alone. "
			+ "117 HD in ToB only follows the client sky if you enable 117 HD \"Override sky\" and set "
			+ "\"Default sky color\" to \"RuneLite Skybox\"; otherwise only the vanilla GPU path follows this setting.",
		section = BLOAT_SECTION
	)
	default boolean bloatSkyboxOverride()
	{
		return false;
	}

	@Alpha
	@ConfigItem(
		keyName = "bloatSkyboxColor",
		name = "Bloat skybox color",
		description = "Color picker (includes alpha). With 117 HD in ToB, also set 117 HD Override sky + Default sky color: RuneLite Skybox, or this has no effect on the HD sky.",
		section = BLOAT_SECTION
	)
	default Color bloatSkyboxColor()
	{
		return new Color(200, 220, 255, 255);
	}

	@ConfigItem(
		keyName = "bloatHideLocalPlayerInArena",
		name = "Hide self (Bloat arena)",
		description = "While you stand on the Bloat combat floor (past the lobby gates), hides your player model so you can see "
			+ "through yourself. A light outline shows your position (see outline color below). Does not affect other rooms.",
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
		section = BLOAT_SECTION
	)
	default Color bloatHideLocalOutlineColor()
	{
		return new Color(220, 235, 255, 200);
	}

	@ConfigItem(
		keyName = "bloatHideOtherPlayersInArena",
		name = "Hide others (Bloat arena)",
		description = "While you stand on the Bloat combat floor, completely hides other players (3D and overhead). "
			+ "Only applies in the Bloat arena, not the outer waiting area.",
		section = BLOAT_SECTION
	)
	default boolean bloatHideOtherPlayersInArena()
	{
		return false;
	}

	@ConfigItem(
		keyName = "bloatSalveAmuletWarning",
		name = "Salve amulet warning",
		description = "Shows a warning at the top of the screen when Pestilent Bloat is alive, you are in the Bloat room, "
			+ "and no Salve amulet is equipped (any Salve / (e) / (i) / (ei) variant).",
		section = BLOAT_SECTION
	)
	default boolean bloatSalveAmuletWarning()
	{
		return true;
	}

	// SOTETSEG SETTINGS
	@ConfigItem(
		keyName = "enabledSotetseg",
		name = "Highlight Projectiles",
		description = "Highlight projectiles hidden beneath Sotetseg",
		section = SOTETSEG_SECTION
	)
	default boolean enabledSotetseg()
	{
		return true;
	}

	@Range(min = 0, max = 2048)
	@ConfigItem(
		keyName = "sotetsegHighlightHeightBoost",
		name = "Projectile highlight height boost",
		description = "Adds client height units to Z before projecting the highlight dot (Sotetseg, Maiden) so it sits "
			+ "above the boss model when needed.",
		section = SOTETSEG_SECTION
	)
	default int sotetsegHighlightHeightBoost()
	{
		return 192;
	}

	// XARPUS SETTINGS
	@ConfigItem(
		keyName = "xarpusPoisonCountdown",
		name = "Poison attack countdown",
		description = "Shows countdown above Xarpus in combat (4 ticks per loop: 0 = attack tick, then 3, 2, 1). "
			+ "Synced when his ranged poison attack animation plays.",
		section = XARPUS_SECTION
	)
	default boolean xarpusPoisonCountdown()
	{
		return true;
	}
}
