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
 * Theatre of Blood Nylocas wave room only (not Verzik spawns). Melee kills ranged, ranged kills magic, magic kills melee.
 */
final class TobHelperNylocas
{
	private TobHelperNylocas()
	{
	}

	static final Color NYLO_STYLE_MELEE_COLOR = new Color(250, 75, 75);
	static final Color NYLO_STYLE_RANGED_COLOR = new Color(75, 220, 105);
	static final Color NYLO_STYLE_MAGIC_COLOR = new Color(115, 175, 255);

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

	static boolean shouldDeprioritizeAttack(NylocasAttackRole role, int npcId)
	{
		if (role == null || role == NylocasAttackRole.OFF)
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
		return crab != want;
	}

	/**
	 * Wave-room Nylocas that match your role’s target style (same crabs that are not deprioritized on Attack).
	 */
	static boolean isPriorityTargetForRole(NylocasAttackRole role, int npcId)
	{
		if (role == null || role == NylocasAttackRole.OFF)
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

	/** Red = melee, green = ranged, blue = magic; {@code null} if not a styled wave-room Nylocas. */
	static Color styleColorForNpcId(int npcId)
	{
		CrabStyle crab = crabStyle(npcId);
		if (crab == null)
		{
			return null;
		}
		switch (crab)
		{
			case MELEE:
				return NYLO_STYLE_MELEE_COLOR;
			case RANGED:
				return NYLO_STYLE_RANGED_COLOR;
			case MAGIC:
				return NYLO_STYLE_MAGIC_COLOR;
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

	private static CrabStyle targetCrabStyle(NylocasAttackRole role)
	{
		switch (role)
		{
			case MELEE:
				return CrabStyle.RANGED;
			case RANGED:
				return CrabStyle.MAGIC;
			case MAGIC:
				return CrabStyle.MELEE;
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
