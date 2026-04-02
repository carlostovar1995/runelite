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

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

/**
 * Represents a Zulrah rotation pattern with attack sequence and positions.
 */
public class ZulrahRotation
{
	@Getter
	private final List<ZulrahPhase> phases;

	@Getter
	private int currentPhaseIndex;

	public ZulrahRotation(List<ZulrahPhase> phases)
	{
		this.phases = phases;
		this.currentPhaseIndex = 0;
	}

	public ZulrahPhase getCurrentPhase()
	{
		if (currentPhaseIndex < phases.size())
		{
			return phases.get(currentPhaseIndex);
		}
		return null;
	}

	public ZulrahPhase getNextPhase()
	{
		int nextIndex = currentPhaseIndex + 1;
		if (nextIndex < phases.size())
		{
			return phases.get(nextIndex);
		}
		return null;
	}

	public void nextPhase()
	{
		if (currentPhaseIndex < phases.size() - 1)
		{
			currentPhaseIndex++;
		}
	}

	public static List<ZulrahRotation> getRotations()
	{
		List<ZulrahRotation> rotations = new ArrayList<>();

		// Pattern 1: Range -> Mage -> Range
		List<ZulrahPhase> pattern1 = new ArrayList<>();
		pattern1.add(new ZulrahPhase(ZulrahAttackType.RANGE));
		pattern1.add(new ZulrahPhase(ZulrahAttackType.MAGE));
		pattern1.add(new ZulrahPhase(ZulrahAttackType.RANGE));
		pattern1.add(new ZulrahPhase(ZulrahAttackType.JAD));
		rotations.add(new ZulrahRotation(pattern1));

		// Pattern 2: Mage -> Range -> Mage
		List<ZulrahPhase> pattern2 = new ArrayList<>();
		pattern2.add(new ZulrahPhase(ZulrahAttackType.MAGE));
		pattern2.add(new ZulrahPhase(ZulrahAttackType.RANGE));
		pattern2.add(new ZulrahPhase(ZulrahAttackType.MAGE));
		pattern2.add(new ZulrahPhase(ZulrahAttackType.JAD));
		rotations.add(new ZulrahRotation(pattern2));

		// Pattern 3: Range -> Melee -> Range
		List<ZulrahPhase> pattern3 = new ArrayList<>();
		pattern3.add(new ZulrahPhase(ZulrahAttackType.RANGE));
		pattern3.add(new ZulrahPhase(ZulrahAttackType.MELEE));
		pattern3.add(new ZulrahPhase(ZulrahAttackType.RANGE));
		pattern3.add(new ZulrahPhase(ZulrahAttackType.JAD));
		rotations.add(new ZulrahRotation(pattern3));

		// Pattern 4: Mage -> Melee -> Mage
		List<ZulrahPhase> pattern4 = new ArrayList<>();
		pattern4.add(new ZulrahPhase(ZulrahAttackType.MAGE));
		pattern4.add(new ZulrahPhase(ZulrahAttackType.MELEE));
		pattern4.add(new ZulrahPhase(ZulrahAttackType.MAGE));
		pattern4.add(new ZulrahPhase(ZulrahAttackType.JAD));
		rotations.add(new ZulrahRotation(pattern4));

		return rotations;
	}
}
