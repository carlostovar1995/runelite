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
package net.runelite.client.plugins.zulrahhelper;

import java.util.HashMap;
import java.util.Map;
import net.runelite.api.coords.WorldPoint;

/**
 * Stores tile positions for all 4 Zulrah rotation patterns using relative offsets.
 */
public class ZulrahRotations
{
	public enum RotationType
	{
		ROTATION_1A,
		ROTATION_1B,
		ROTATION_2,
		ROTATION_3
	}

	private static final Map<RotationType, WorldPoint[]> ROTATIONS = new HashMap<>();

	static
	{
		// Tile marker positions are absolute world coordinates
		// NPC detection uses relative offsets separately

		// Rotation 1A
		ROTATIONS.put(RotationType.ROTATION_1A, new WorldPoint[]{
			new WorldPoint(2272, 3078, 0),   // Phase 0: Range
			new WorldPoint(2272, 3078, 0),   // Phase 1: Melee
			new WorldPoint(2272, 3078, 0),   // Phase 2: Mage
			new WorldPoint(2264, 3072, 0),   // Phase 3: Range
			new WorldPoint(2264, 3072, 0),   // Phase 4: Melee
			new WorldPoint(2268, 3069, 0),   // Phase 5: Mage
			new WorldPoint(2272, 3072, 0),   // Phase 6: Range
			new WorldPoint(2272, 3072, 0),   // Phase 7: Mage
			new WorldPoint(2264, 3072, 0),   // Phase 8: Jad
			new WorldPoint(2272, 3078, 0),   // Phase 9: Melee
			new WorldPoint(2272, 3078, 0)    // Phase 10: Range
		});

		// Rotation 1B
		ROTATIONS.put(RotationType.ROTATION_1B, new WorldPoint[]{
			new WorldPoint(2272, 3078, 0),   // Phase 0: Range
			new WorldPoint(2272, 3078, 0),   // Phase 1: Melee
			new WorldPoint(2272, 3078, 0),   // Phase 2: Mage
			new WorldPoint(2264, 3072, 0),   // Phase 3: Range
			new WorldPoint(2264, 3072, 0),   // Phase 4: Mage
			new WorldPoint(2264, 3072, 0),   // Phase 5: Melee
			new WorldPoint(2268, 3069, 0),   // Phase 6: Range
			new WorldPoint(2264, 3072, 0),   // Phase 7: Mage
			new WorldPoint(2264, 3072, 0),   // Phase 8: Jad
			new WorldPoint(2272, 3078, 0),   // Phase 9: Melee
			new WorldPoint(2272, 3078, 0)    // Phase 10: Range
		});

		// Rotation 2 (SERP)
		ROTATIONS.put(RotationType.ROTATION_2, new WorldPoint[]{
			new WorldPoint(2272, 3078, 0),   // Phase 0: Range
			new WorldPoint(2272, 3078, 0),   // Phase 1: Range
			new WorldPoint(2272, 3072, 0),   // Phase 2: Melee
			new WorldPoint(2268, 3069, 0),   // Phase 3: Mage
			new WorldPoint(2268, 3069, 0),   // Phase 4: Range
			new WorldPoint(2268, 3069, 0),   // Phase 5: Mage
			new WorldPoint(2264, 3072, 0),   // Phase 6: Range
			new WorldPoint(2264, 3072, 0),   // Phase 7: Range
			new WorldPoint(2272, 3072, 0),   // Phase 8: Mage
			new WorldPoint(2272, 3072, 0),   // Phase 9: Jad
			new WorldPoint(2272, 3078, 0),   // Phase 10: Mage
			new WorldPoint(2272, 3078, 0)    // Phase 11: Range
		});

		// Rotation 3 (TANZ)
		ROTATIONS.put(RotationType.ROTATION_3, new WorldPoint[]{
			new WorldPoint(2272, 3078, 0),   // Phase 0: Range
			new WorldPoint(2272, 3078, 0),   // Phase 1: Mage
			new WorldPoint(2264, 3072, 0),   // Phase 2: Range
			new WorldPoint(2264, 3072, 0),   // Phase 3: Mage
			new WorldPoint(2272, 3072, 0),   // Phase 4: Melee
			new WorldPoint(2272, 3072, 0),   // Phase 5: Range
			new WorldPoint(2272, 3072, 0),   // Phase 6: Range
			new WorldPoint(2264, 3072, 0),   // Phase 7: Mage
			new WorldPoint(2272, 3072, 0),   // Phase 8: Range
			new WorldPoint(2272, 3072, 0),   // Phase 9: Mage
			new WorldPoint(2272, 3072, 0),   // Phase 10: Jad
			new WorldPoint(2272, 3078, 0),   // Phase 11: Mage
			new WorldPoint(2272, 3078, 0)    // Phase 12: Range
		});
	}

	/**
	 * Get the relative offset for a given rotation and phase.
	 */
	public static WorldPoint getTileOffsetForPhase(RotationType rotation, int phase)
	{
		WorldPoint[] positions = ROTATIONS.get(rotation);
		if (positions == null || phase < 0 || phase >= positions.length)
		{
			return null;
		}
		return positions[phase];
	}

	/**
	 * Get the attack type for a given rotation and phase.
	 * Based on the decompiled rotation patterns.
	 */
	public static ZulrahAttackType getAttackTypeForPhase(RotationType rotation, int phase)
	{
		// Define attack type sequences for each rotation
		switch (rotation)
		{
			case ROTATION_1A:
				return getPhaseAttack(phase, new ZulrahAttackType[]{
					ZulrahAttackType.RANGE,  // 0
					ZulrahAttackType.MELEE,  // 1
					ZulrahAttackType.MAGE,   // 2
					ZulrahAttackType.RANGE,  // 3
					ZulrahAttackType.MELEE,  // 4
					ZulrahAttackType.MAGE,   // 5
					ZulrahAttackType.RANGE,  // 6
					ZulrahAttackType.MAGE,   // 7
					ZulrahAttackType.JAD,    // 8
					ZulrahAttackType.MELEE,  // 9
					ZulrahAttackType.RANGE   // 10
				});
			case ROTATION_1B:
				return getPhaseAttack(phase, new ZulrahAttackType[]{
					ZulrahAttackType.RANGE,  // 0
					ZulrahAttackType.MELEE,  // 1
					ZulrahAttackType.MAGE,   // 2
					ZulrahAttackType.RANGE,  // 3
					ZulrahAttackType.MAGE,   // 4
					ZulrahAttackType.MELEE,  // 5
					ZulrahAttackType.RANGE,  // 6
					ZulrahAttackType.MAGE,   // 7
					ZulrahAttackType.JAD,    // 8
					ZulrahAttackType.MELEE,  // 9
					ZulrahAttackType.RANGE   // 10
				});
			case ROTATION_2:
				return getPhaseAttack(phase, new ZulrahAttackType[]{
					ZulrahAttackType.RANGE,  // 0
					ZulrahAttackType.RANGE,  // 1
					ZulrahAttackType.MELEE,  // 2
					ZulrahAttackType.MAGE,   // 3
					ZulrahAttackType.RANGE,  // 4
					ZulrahAttackType.MAGE,   // 5
					ZulrahAttackType.RANGE,  // 6
					ZulrahAttackType.RANGE,  // 7
					ZulrahAttackType.MAGE,   // 8
					ZulrahAttackType.JAD,    // 9
					ZulrahAttackType.MAGE,   // 10
					ZulrahAttackType.RANGE   // 11
				});
			case ROTATION_3:
				return getPhaseAttack(phase, new ZulrahAttackType[]{
					ZulrahAttackType.RANGE,  // 0
					ZulrahAttackType.MAGE,   // 1
					ZulrahAttackType.RANGE,  // 2
					ZulrahAttackType.MAGE,   // 3
					ZulrahAttackType.MELEE,  // 4
					ZulrahAttackType.RANGE,  // 5
					ZulrahAttackType.RANGE,  // 6
					ZulrahAttackType.MAGE,   // 7
					ZulrahAttackType.RANGE,  // 8
					ZulrahAttackType.MAGE,   // 9
					ZulrahAttackType.JAD,    // 10
					ZulrahAttackType.MAGE,   // 11
					ZulrahAttackType.RANGE   // 12
				});
			default:
				return null;
		}
	}

	private static ZulrahAttackType getPhaseAttack(int phase, ZulrahAttackType[] sequence)
	{
		if (phase < 0 || phase >= sequence.length)
		{
			return null;
		}
		return sequence[phase];
	}

	/**
	 * Get all rotation types.
	 */
	public static RotationType[] getAllRotations()
	{
		return RotationType.values();
	}
}
