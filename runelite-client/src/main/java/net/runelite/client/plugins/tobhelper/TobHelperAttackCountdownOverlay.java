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
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

/**
 * Attack countdown for Maiden, Sotetseg orb, Xarpus, and Verzik P2/P3 (optional yellow line above P3). Drawn in
 * {@link OverlayLayer#ALWAYS_ON_TOP} so it stays above 3D.
 */
class TobHelperAttackCountdownOverlay extends Overlay
{
	@Inject
	private Client client;

	@Inject
	private TobHelperConfig config;

	TobHelperAttackCountdownOverlay()
	{
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ALWAYS_ON_TOP);
		setPriority(Overlay.PRIORITY_HIGH);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.maidenAttackCountdown() && !config.sotetsegOrbCounter() && !config.xarpusPostGraveStandCountdown()
			&& !config.xarpusPhase3RotationCountdown()
			&& !config.xarpusPoisonCountdown()
			&& !config.verzikPhase2AttackCountdown()
			&& !config.verzikPhase3AttackCountdown() && !config.verzikPhase3YellowTickCounter())
		{
			return null;
		}

		renderTobBossAttackCountdown(graphics);
		return null;
	}

	/**
	 * One countdown at a time: Maiden if present, else Sotetseg, else Xarpus, else Verzik P2, else Verzik P3.
	 */
	private void renderTobBossAttackCountdown(Graphics2D graphics)
	{
		if (config.maidenAttackCountdown())
		{
			int value = TobHelperPlugin.getMaidenAttackCountdownDisplay();
			if (value > -2)
			{
				NPC maiden = TobHelperPlugin.findMaidenCombatNpc(client);
				if (maiden != null)
				{
					renderAttackCountdownText(graphics, maiden, countdownText(value), Color.CYAN);
					return;
				}
			}
		}
		if (config.sotetsegOrbCounter())
		{
			int s = TobHelperPlugin.getSotetsegMagicOrbCountdownDisplay();
			if (s > -2)
			{
				NPC sot = TobHelperPlugin.findSotetsegCombatNpc(client);
				if (sot != null)
				{
					renderAttackCountdownText(graphics, sot, countdownText(s), new Color(200, 130, 255));
					return;
				}
			}
		}
		if (config.xarpusPostGraveStandCountdown())
		{
			int stand = TobHelperPlugin.getXarpusPostGraveStandCountdownDisplay();
			if (stand >= 0)
			{
				NPC xarpus = TobHelperPlugin.findXarpusCombatNpc(client);
				if (xarpus != null)
				{
					renderAttackCountdownText(graphics, xarpus, Integer.toString(stand), new Color(255, 200, 90));
					return;
				}
			}
		}
		if (config.xarpusPhase3RotationCountdown())
		{
			int p3 = TobHelperPlugin.getXarpusP3RotationCountdownDisplay();
			if (p3 >= 0)
			{
				NPC xarpus = TobHelperPlugin.findXarpusCombatNpc(client);
				if (xarpus != null)
				{
					renderAttackCountdownText(graphics, xarpus, Integer.toString(p3), new Color(130, 255, 170));
					return;
				}
			}
		}
		if (config.xarpusPoisonCountdown())
		{
			int value = TobHelperPlugin.getXarpusPoisonCountdownDisplay();
			if (value > -2)
			{
				NPC xarpus = TobHelperPlugin.findXarpusCombatNpc(client);
				if (xarpus != null)
				{
					renderAttackCountdownText(graphics, xarpus, countdownText(value), Color.CYAN);
					return;
				}
			}
		}
		if (config.verzikPhase2AttackCountdown())
		{
			int value = TobHelperPlugin.getVerzikPhase2AttackCountdownDisplay();
			if (value > -2)
			{
				NPC verzik = TobHelperPlugin.findVerzikPhase2Npc(client);
				if (verzik != null)
				{
					renderAttackCountdownText(graphics, verzik, countdownText(value), Color.CYAN);
					return;
				}
			}
		}
		if (config.verzikPhase3AttackCountdown() || config.verzikPhase3YellowTickCounter())
		{
			renderVerzikPhase3Countdowns(graphics);
		}
	}

	private static final Color VERZIK_P3_YELLOW_COUNTDOWN_COLOR = new Color(255, 220, 100);

	private void renderVerzikPhase3Countdowns(Graphics2D graphics)
	{
		NPC verzik = TobHelperPlugin.findVerzikPhase3Npc(client);
		if (verzik == null)
		{
			return;
		}
		boolean showAttack = config.verzikPhase3AttackCountdown();
		boolean showYellow = config.verzikPhase3YellowTickCounter();
		int attackVal = TobHelperPlugin.getVerzikPhase3AttackCountdownDisplay();
		int yellowVal = TobHelperPlugin.getVerzikPhase3YellowCountdownDisplay();
		if (showAttack && attackVal <= -2 && (!showYellow || yellowVal < 0))
		{
			return;
		}
		if (!showAttack && (!showYellow || yellowVal < 0))
		{
			return;
		}

		FontMetrics fm = graphics.getFontMetrics();
		int lineHeight = fm.getHeight();
		int gap = 2;

		String mainStr = null;
		if (showAttack && attackVal > -2)
		{
			mainStr = attackVal < 0 ? "…" : Integer.toString(attackVal);
		}
		String yellowStr = showYellow && yellowVal >= 0 ? Integer.toString(yellowVal) : null;

		LocalPoint loc = verzik.getLocalLocation();

		if (mainStr != null && yellowStr != null)
		{
			Point mainPt = Perspective.getCanvasTextLocation(client, graphics, loc, mainStr, 0);
			if (mainPt == null)
			{
				return;
			}
			int yellowY = mainPt.getY() - lineHeight - gap;
			int yellowX = mainPt.getX() + (fm.stringWidth(mainStr) - fm.stringWidth(yellowStr)) / 2;
			OverlayUtil.renderTextLocation(graphics, new Point(yellowX, yellowY), yellowStr, VERZIK_P3_YELLOW_COUNTDOWN_COLOR);
			OverlayUtil.renderTextLocation(graphics, mainPt, mainStr, Color.CYAN);
			return;
		}
		if (mainStr != null)
		{
			renderAttackCountdownText(graphics, verzik, mainStr, Color.CYAN);
			return;
		}
		if (yellowStr != null)
		{
			renderAttackCountdownText(graphics, verzik, yellowStr, VERZIK_P3_YELLOW_COUNTDOWN_COLOR);
		}
	}

	private static String countdownText(int value)
	{
		return value < 0 ? "…" : Integer.toString(value);
	}

	private void renderAttackCountdownText(Graphics2D graphics, NPC npc, String text, Color color)
	{
		Point canvas = Perspective.getCanvasTextLocation(client, graphics, npc.getLocalLocation(), text, 0);
		if (canvas == null)
		{
			return;
		}

		Point lifted = new Point(canvas.getX(), canvas.getY());
		OverlayUtil.renderTextLocation(graphics, lifted, text, color);
	}
}
