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

/**
 * Theatre of Blood Nylocas: wave room (Vasilias) and Verzik’s Nylocas Ischyros / Toxobolos / Hagios.
 * Role Melee/Ranged/Magic selects that Nylocas style for highlights and menu priority (Ischyros / Toxobolos / Hagios).
 */
final class TobHelperNylocas
{
	private TobHelperNylocas()
	{
	}

	/** Ischyros (melee style) — grey. */
	static final Color NYLO_ISCHYROS_COLOR = new Color(175, 178, 188);
	/** Toxobolos (ranged style) — green. */
	static final Color NYLO_TOXOBOLOS_COLOR = new Color(75, 220, 105);
	/** Hagios (magic style) — blue. */
	static final Color NYLO_HAGIOS_COLOR = new Color(115, 175, 255);

	private enum CrabStyle
	{
		MELEE,
		RANGED,
		MAGIC
	}

	/** Spawning / transition NPCs — no fixed style for RPS. */
	private static final int[] UNSKIPPED_SPAWN = {
		8354, 10786, 10807, 10803
	};

	private static final int[] MELEE_STYLE_IDS = {
		8342, 8345, 8348, 8351,
		10774, 10777, 10780, 10783,
		10791, 10794, 10797, 10800,
		8355, 10787, 10808,
		10804
	};

	private static final int[] RANGED_STYLE_IDS = {
		8343, 8346, 8349, 8352,
		10775, 10778, 10781, 10784,
		10792, 10795, 10798, 10801,
		8357, 10789, 10810,
		10806
	};

	private static final int[] MAGIC_STYLE_IDS = {
		8344, 8347, 8350, 8353,
		10776, 10779, 10782, 10785,
		10793, 10796, 10799, 10802,
		8356, 10788, 10809,
		10805
	};

	/** Verzik fight — Nylocas Ischyros (same style IDs as wave-room melee set). */
	private static final int[] VERZIK_NYLOCAS_ISCHYROS_IDS = {
		8381, 10841, 10858
	};

	/** Verzik fight — Nylocas Toxobolos. */
	private static final int[] VERZIK_NYLOCAS_TOXOBOLOS_IDS = {
		8382, 10842, 10859
	};

	/** Verzik fight — Nylocas Hagios. */
	private static final int[] VERZIK_NYLOCAS_HAGIOS_IDS = {
		8383, 10843, 10860
	};

	/**
	 * Wave-room Nylocas whose style matches the selected role (priority for stacked-tile menu reorder).
	 */
	static boolean isPriorityTargetForRole(NylocasAttackRole role, int npcId)
	{
		if (role == null || role == NylocasAttackRole.OFF || role == NylocasAttackRole.ALL)
		{
			return false;
		}
		if (isUnstyledSpawn(npcId))
		{
			return false;
		}
		CrabStyle crab = crabStyle(npcId);
		if (crab == null)
		{
			return false;
		}
		CrabStyle want = targetCrabStyle(role);
		return crab == want;
	}

	/**
	 * True tile + menu coloring: wave room only for your priority targets when role is set; Verzik Nylocas always
	 * (all three types) so you can see them for freezes.
	 */
	static boolean shouldShowNylocasHighlight(NylocasAttackRole role, int npcId)
	{
		if (isVerzikNyloNpcId(npcId))
		{
			return true;
		}
		if (role == null || role == NylocasAttackRole.OFF)
		{
			return false;
		}
		if (role == NylocasAttackRole.ALL)
		{
			return isWaveRoomStyledNylo(npcId);
		}
		return isPriorityTargetForRole(role, npcId);
	}

	static boolean isVerzikNyloNpcId(int npcId)
	{
		return contains(VERZIK_NYLOCAS_ISCHYROS_IDS, npcId)
			|| contains(VERZIK_NYLOCAS_TOXOBOLOS_IDS, npcId)
			|| contains(VERZIK_NYLOCAS_HAGIOS_IDS, npcId);
	}

	/** Wave-room styled Nylocas only (excludes Verzik spawns; {@link #crabStyle} non-null). */
	static boolean isWaveRoomStyledNylo(int npcId)
	{
		return !isVerzikNyloNpcId(npcId) && crabStyle(npcId) != null;
	}

	/** Ischyros = grey, Toxobolos = green, Hagios = blue; {@code null} if not a known styled Nylocas. */
	static Color styleColorForNpcId(int npcId)
	{
		if (contains(VERZIK_NYLOCAS_ISCHYROS_IDS, npcId) || contains(MELEE_STYLE_IDS, npcId))
		{
			return NYLO_ISCHYROS_COLOR;
		}
		if (contains(VERZIK_NYLOCAS_TOXOBOLOS_IDS, npcId) || contains(RANGED_STYLE_IDS, npcId))
		{
			return NYLO_TOXOBOLOS_COLOR;
		}
		if (contains(VERZIK_NYLOCAS_HAGIOS_IDS, npcId) || contains(MAGIC_STYLE_IDS, npcId))
		{
			return NYLO_HAGIOS_COLOR;
		}
		return null;
	}

	private static boolean isUnstyledSpawn(int npcId)
	{
		for (int id : UNSKIPPED_SPAWN)
		{
			if (id == npcId)
			{
				return true;
			}
		}
		return false;
	}

	private static CrabStyle crabStyle(int npcId)
	{
		if (contains(MELEE_STYLE_IDS, npcId))
		{
			return CrabStyle.MELEE;
		}
		if (contains(RANGED_STYLE_IDS, npcId))
		{
			return CrabStyle.RANGED;
		}
		if (contains(MAGIC_STYLE_IDS, npcId))
		{
			return CrabStyle.MAGIC;
		}
		return null;
	}

	/** Selected role → Nylocas style to prioritize (not combat-triangle “what beats what”). */
	private static CrabStyle targetCrabStyle(NylocasAttackRole role)
	{
		switch (role)
		{
			case MELEE:
				return CrabStyle.MELEE;
			case RANGED:
				return CrabStyle.RANGED;
			case MAGIC:
				return CrabStyle.MAGIC;
			case OFF:
			case ALL:
			default:
				return null;
		}
	}

	private static boolean contains(int[] ids, int npcId)
	{
		for (int id : ids)
		{
			if (id == npcId)
			{
				return true;
			}
		}
		return false;
	}
}
