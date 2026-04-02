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

import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.coords.WorldPoint;

/**
 * Detects and tracks Zulrah NPC to identify the current rotation.
 */
@Slf4j
@Singleton
public class ZulrahDetector
{
	private static final int ZULRAH_MELEE_ID = 2043;
	private static final int ZULRAH_RANGE_ID = 2042;
	private static final int ZULRAH_MAGE_ID = 2044;

	private final Client client;

	@Getter
	private ZulrahRotations.RotationType currentRotation;

	@Getter
	private int currentPhase = 0;

	@Getter
	private NPC zulrahNpc;

	@Getter
	private ZulrahAttackType currentForm;

	private ZulrahAttackType lastForm;
	private WorldPoint lastZulrahPosition;
	private int formChangeCount = 0;

	@Inject
	private ZulrahDetector(Client client)
	{
		this.client = client;
		this.currentRotation = null;
	}

	/**
	 * Update detection each game tick.
	 */
	public void onGameTick()
	{
		findZulrah();
		if (zulrahNpc != null)
		{
			updatePhase();
		}
	}

	/**
	 * Determine which Zulrah form is currently active by checking loaded NPCs.
	 */
	private void findZulrah()
	{
		java.util.List<NPC> npcs = client.getNpcs();
		if (npcs == null)
		{
			currentForm = null;
			zulrahNpc = null;
			return;
		}

		// Check which Zulrah form ID is currently in the scene
		for (NPC npc : npcs)
		{
			int id = npc.getId();
			if (id == ZULRAH_RANGE_ID)
			{
				currentForm = ZulrahAttackType.RANGE;
				zulrahNpc = npc;
				return;
			}
			else if (id == ZULRAH_MAGE_ID)
			{
				currentForm = ZulrahAttackType.MAGE;
				zulrahNpc = npc;
				return;
			}
			else if (id == ZULRAH_MELEE_ID)
			{
				currentForm = ZulrahAttackType.MELEE;
				zulrahNpc = npc;
				return;
			}
		}
		currentForm = null;
		zulrahNpc = null;
	}

	/**
	 * Update the current phase and detect rotation if needed.
	 */
	private void updatePhase()
	{
		if (currentRotation == null)
		{
			detectRotation();
		}
	}

	/**
	 * Attempt to identify which rotation is active by comparing Zulrah's position
	 * and form against known phase positions.
	 */
	private void detectRotation()
	{
		WorldPoint currentPosition = (zulrahNpc != null) ? zulrahNpc.getWorldLocation() : null;
		boolean positionChanged = lastZulrahPosition == null ||
			(currentPosition != null && !currentPosition.equals(lastZulrahPosition));
		boolean formChanged = currentForm != null && currentForm != lastForm;

		// Update position and form tracking
		if (currentPosition != null)
		{
			lastZulrahPosition = currentPosition;
		}

		// PRIMARY: Detect phase advances by POSITION CHANGE
		// This works for all cases, including Range → Range at different location
		if (positionChanged && lastZulrahPosition != null && lastForm != null)
		{
			currentPhase++;
			log.info("Zulrah moved, advancing to phase {}", currentPhase);
		}

		// SECONDARY: Detect form changes for rotation identification
		if (formChanged)
		{
			if (lastForm == null)
			{
				// First form detection, just track it
				lastForm = currentForm;
				log.info("Initial form detected: {}", currentForm);
				return;
			}

			formChangeCount++;
			lastForm = currentForm;
			log.info("Zulrah form changed to: {} (change #{})", currentForm, formChangeCount);

			// Detect rotation at phase 1 (second form change)
			if (currentRotation == null && formChangeCount >= 2)
			{
				if (currentForm == ZulrahAttackType.MELEE)
				{
					currentRotation = ZulrahRotations.RotationType.ROTATION_1A;
					log.info("Detected ROTATION_1A or 1B");
				}
				else if (currentForm == ZulrahAttackType.MAGE)
				{
					currentRotation = ZulrahRotations.RotationType.ROTATION_3;
					log.info("Detected ROTATION_3 (TANZ)");
				}
				else if (currentForm == ZulrahAttackType.RANGE)
				{
					currentRotation = ZulrahRotations.RotationType.ROTATION_2;
					log.info("Detected ROTATION_2 (SERP)");
				}
			}
		}
	}

	/**
	 * Reset detection when leaving the instance.
	 */
	public void reset()
	{
		currentRotation = null;
		currentPhase = 0;
		zulrahNpc = null;
		currentForm = null;
		lastForm = null;
		lastZulrahPosition = null;
		formChangeCount = 0;
	}

	/**
	 * Get the Zulrah position if NPC is found.
	 */
	public WorldPoint getZulrahPosition()
	{
		if (zulrahNpc != null)
		{
			return zulrahNpc.getWorldLocation();
		}
		return null;
	}
}
