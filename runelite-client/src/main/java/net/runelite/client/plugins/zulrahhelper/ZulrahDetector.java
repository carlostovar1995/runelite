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
	private WorldPoint lastPosition;
	private WorldPoint firstPosition;
	private int formChangeCount = 0;

	@Inject
	private ZulrahDetector(Client client)
	{
		this.client = client;
		this.currentRotation = null;
	}

	public void onGameTick()
	{
		findZulrah();
		if (zulrahNpc != null)
		{
			trackPhaseAndRotation();
		}
	}

	private void findZulrah()
	{
		java.util.List<NPC> npcs = client.getNpcs();
		if (npcs == null)
		{
			currentForm = null;
			zulrahNpc = null;
			return;
		}

		for (NPC npc : npcs)
		{
			int id = npc.getId();
			WorldPoint pos = npc.getWorldLocation();

			if (id == ZULRAH_RANGE_ID)
			{
				currentForm = ZulrahAttackType.RANGE;
				zulrahNpc = npc;
				String zone = getZoneFromRelativePosition(pos);
				log.info("[RANGE] ID: {} Position: {} Zone: {}", id, pos, zone);
				return;
			}
			else if (id == ZULRAH_MAGE_ID)
			{
				currentForm = ZulrahAttackType.MAGE;
				zulrahNpc = npc;
				String zone = getZoneFromRelativePosition(pos);
				log.info("[MAGE] ID: {} Position: {} Zone: {}", id, pos, zone);
				return;
			}
			else if (id == ZULRAH_MELEE_ID)
			{
				currentForm = ZulrahAttackType.MELEE;
				zulrahNpc = npc;
				String zone = getZoneFromRelativePosition(pos);
				log.info("[MELEE] ID: {} Position: {} Zone: {}", id, pos, zone);
				return;
			}
		}
		currentForm = null;
		zulrahNpc = null;
	}

	private void trackPhaseAndRotation()
	{
		WorldPoint currentPosition = zulrahNpc.getWorldLocation();
		boolean formChanged = currentForm != null && currentForm != lastForm;
		boolean positionChanged = lastPosition != null && !lastPosition.equals(currentPosition);

		// First spawn - initialise without advancing phase
		if (lastForm == null && formChanged)
		{
			lastForm = currentForm;
			lastPosition = currentPosition;
			String zone = getZoneFromRelativePosition(currentPosition);
			log.info(">>> INITIAL FORM <<<: {} at {} | Phase: {}", currentForm, zone, currentPhase);
			return;
		}

		// Advance phase on form change OR position change (but not both at once)
		if (formChanged || positionChanged)
		{
			currentPhase++;
			lastForm = currentForm;
			lastPosition = currentPosition;
			String zone = getZoneFromRelativePosition(currentPosition);

			if (formChanged)
			{
				formChangeCount++;
				log.info(">>> FORM CHANGE <<<: {} at {} (spawn #{}, Phase: {})", currentForm, zone, formChangeCount, currentPhase);
			}
			else
			{
				log.info("*** POSITION CHANGE *** {} | Phase advanced to: {}", zone, currentPhase);
			}

			// Detect rotation at Phase 1
			if (currentRotation == null && currentPhase == 1)
			{
				String zonePhase1 = getZoneFromRelativePosition(currentPosition);

				if (currentForm == ZulrahAttackType.RANGE && "EAST".equals(zonePhase1))
				{
					currentRotation = ZulrahRotations.RotationType.ROTATION_2;
					log.info("!!! ROTATION DETECTED: ROTATION_2 (SERP) - Range EAST !!!");
				}
				else if (currentForm == ZulrahAttackType.MAGE && "EAST".equals(zonePhase1))
				{
					currentRotation = ZulrahRotations.RotationType.ROTATION_3;
					log.info("!!! ROTATION DETECTED: ROTATION_3 (TANZ) - Mage EAST !!!");
				}
				// If Melee MIDDLE, wait for Phase 3 to distinguish 1A vs 1B
			}

			// Detect 1A vs 1B at Phase 3
			if (currentRotation == null && currentPhase == 3)
			{
				String zonePhase3 = getZoneFromRelativePosition(currentPosition);

				if (currentForm == ZulrahAttackType.RANGE && "SOUTH".equals(zonePhase3))
				{
					currentRotation = ZulrahRotations.RotationType.ROTATION_1A;
					log.info("!!! ROTATION DETECTED: ROTATION_1A - Range SOUTH !!!");
				}
				else if (currentForm == ZulrahAttackType.RANGE && "WEST".equals(zonePhase3))
				{
					currentRotation = ZulrahRotations.RotationType.ROTATION_1B;
					log.info("!!! ROTATION DETECTED: ROTATION_1B - Range WEST !!!");
				}
			}
		}
		else
		{
			// No change this tick - just update last position
			lastPosition = currentPosition;
		}
	}

	private String getZoneFromRelativePosition(WorldPoint pos)
	{
		if (firstPosition == null && pos != null)
		{
			firstPosition = pos;
			log.info(">>> REFERENCE POSITION SET <<<: {} (will use this as MIDDLE)", pos);
			return "MIDDLE";
		}

		if (firstPosition == null || pos == null)
		{
			return "UNKNOWN";
		}

		int relX = pos.getX() - firstPosition.getX();
		int relY = pos.getY() - firstPosition.getY();

		if (Math.abs(relX) <= 2 && Math.abs(relY) <= 2)
		{
			return "MIDDLE";
		}
		else if (relX < -5 && relY < 5)
		{
			return "WEST";
		}
		else if (relX > 5 && relY < 5)
		{
			return "EAST";
		}
		else if (Math.abs(relX) <= 2 && relY < -5)
		{
			return "SOUTH";
		}

		return "UNKNOWN (relX:" + relX + ", relY:" + relY + ")";
	}

	public void reset()
	{
		currentRotation = null;
		currentPhase = 0;
		zulrahNpc = null;
		currentForm = null;
		lastForm = null;
		lastPosition = null;
		firstPosition = null;
		formChangeCount = 0;
	}

	public WorldPoint getZulrahPosition()
	{
		if (zulrahNpc != null)
		{
			return zulrahNpc.getWorldLocation();
		}
		return null;
	}

	public WorldPoint getFirstPosition()
	{
		return firstPosition;
	}

	public String getCurrentZone()
	{
		if (zulrahNpc != null)
		{
			return getZoneFromRelativePosition(zulrahNpc.getWorldLocation());
		}
		return "Not detected";
	}
}
