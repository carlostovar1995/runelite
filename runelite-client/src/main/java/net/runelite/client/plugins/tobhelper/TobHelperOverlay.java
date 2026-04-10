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

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import javax.inject.Inject;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Perspective;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.Projectile;
import net.runelite.api.WorldView;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;

/** Overlay for ToB boss helper features */
public class TobHelperOverlay extends Overlay
{
	private static final int PROJECTILE_CENTER_DOT_DIAMETER = 8;

	@Inject
	private Client client;

	@Inject
	private TobHelperConfig config;

	@Inject
	private ModelOutlineRenderer modelOutlineRenderer;

	public TobHelperOverlay()
	{
		super(null);
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (config.enabledSotetseg() || config.maidenProjectileHighlights())
		{
			renderTobBossProjectileHighlights(graphics);
		}

		if (config.bloatHideLocalPlayerInArena() && TobHelperPlugin.isLocalPlayerOnBloatArenaCombatTile(client))
		{
			Player local = client.getLocalPlayer();
			if (local != null && config.bloatHideLocalOutlineColor().getAlpha() > 0)
			{
				modelOutlineRenderer.drawOutline(local, 2, config.bloatHideLocalOutlineColor(), 2);
			}
		}

		if (config.verzikPhase3PrayerHullHighlight() && TobHelperPlugin.isVerzikPrayerHullHighlightActive())
		{
			Color hull = TobHelperPlugin.getVerzikPrayerHullHighlightColor();
			NPC verzik = TobHelperPlugin.findVerzikPhase3Npc(client);
			if (verzik != null && hull != null && hull.getAlpha() > 0)
			{
				modelOutlineRenderer.drawOutline(verzik, 2, hull, 2);
			}
		}

		if (config.nylocasPriorityTargetHighlights() && config.nylocasAttackRole() != NylocasAttackRole.OFF)
		{
			renderNylocasPriorityTrueTiles(graphics);
		}

		if (config.maidenAttackCountdown() || config.xarpusPoisonCountdown() || config.verzikPhase3AttackCountdown())
		{
			renderTobBossAttackCountdown(graphics);
		}

		return null;
	}

	/**
	 * Server true tile for wave-room Nylocas you should hit for your role (same footprint as NPC “true tile” highlight).
	 */
	private void renderNylocasPriorityTrueTiles(Graphics2D graphics)
	{
		NylocasAttackRole role = config.nylocasAttackRole();
		for (NPC npc : client.getNpcs())
		{
			if (npc == null)
			{
				continue;
			}
			int id = npc.getId();
			if (!TobHelperNylocas.isPriorityTargetForRole(role, id))
			{
				continue;
			}
			Color c = TobHelperNylocas.styleColorForNpcId(id);
			if (c == null || c.getAlpha() == 0)
			{
				continue;
			}
			NPCComposition comp = npc.getTransformedComposition();
			if (comp == null || !comp.isInteractible())
			{
				continue;
			}
			LocalPoint lp = LocalPoint.fromWorld(client, npc.getWorldLocation());
			if (lp == null)
			{
				continue;
			}
			int size = comp.getSize();
			LocalPoint centerLp = lp.plus(
				Perspective.LOCAL_TILE_SIZE * (size - 1) / 2,
				Perspective.LOCAL_TILE_SIZE * (size - 1) / 2);
			Polygon poly = Perspective.getCanvasTileAreaPoly(client, centerLp, size);
			if (poly == null)
			{
				continue;
			}
			graphics.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 40));
			graphics.fill(poly);
			graphics.setColor(c);
			graphics.setStroke(new BasicStroke(2f));
			graphics.draw(poly);
		}
	}

	/**
	 * One countdown at a time: Maiden (testing) if present, else Xarpus, else Verzik P3.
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
					renderAttackCountdownText(graphics, maiden, value);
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
					renderAttackCountdownText(graphics, xarpus, value);
					return;
				}
			}
		}
		if (config.verzikPhase3AttackCountdown())
		{
			int value = TobHelperPlugin.getVerzikPhase3AttackCountdownDisplay();
			if (value > -2)
			{
				NPC verzik = TobHelperPlugin.findVerzikPhase3Npc(client);
				if (verzik != null)
				{
					renderAttackCountdownText(graphics, verzik, value);
				}
			}
		}
	}

	private void renderAttackCountdownText(Graphics2D graphics, NPC npc, int value)
	{
		String text = value < 0 ? "…" : Integer.toString(value);
		Point canvas = Perspective.getCanvasTextLocation(client, graphics, npc.getLocalLocation(), text, npc.getLogicalHeight() + 80);
		if (canvas != null)
		{
			OverlayUtil.renderTextLocation(graphics, canvas, text, Color.CYAN);
		}
	}

	/**
	 * Sotetseg / Maiden: small dot at {@link #projectilePointOnCanvas(Projectile, int)}.
	 */
	private void renderTobBossProjectileHighlights(Graphics2D graphics)
	{
		int boost = config.sotetsegHighlightHeightBoost();
		for (Projectile projectile : client.getProjectiles())
		{
			if (projectile.getRemainingCycles() <= 0 && projectile.getEndCycle() <= client.getGameCycle())
			{
				continue;
			}

			int id = projectile.getId();
			Color ringRgb = null;
			if (config.enabledSotetseg())
			{
				ringRgb = sotetsegProjectileColor(id);
			}
			if (ringRgb == null && config.maidenProjectileHighlights())
			{
				ringRgb = maidenProjectileColor(id);
			}
			if (ringRgb == null)
			{
				continue;
			}

			Point screenPoint = projectilePointOnCanvas(projectile, boost);
			if (screenPoint == null)
			{
				continue;
			}

			drawProjectileCenterDot(graphics, screenPoint, ringRgb);
		}
	}

	/**
	 * Vanilla Sotetseg + common projectile-override spotanims (same as {@link SpotanimID#VFX_STANDARD_PROJECTILE_MAGIC}).
	 */
	private static Color sotetsegProjectileColor(int id)
	{
		if (id == SpotanimID.TOB_SOTETSEG_MAGING || id == SpotanimID.VFX_STANDARD_PROJECTILE_MAGIC)
		{
			return new Color(90, 170, 255);
		}
		if (id == SpotanimID.TOB_SOTETSEG_RANGING || id == SpotanimID.VFX_STANDARD_PROJECTILE_RANGE)
		{
			return new Color(90, 230, 120);
		}
		return null;
	}

	private static Color maidenProjectileColor(int id)
	{
		if (id == SpotanimID.MAIDEN_SHADOW_PROJ)
		{
			return new Color(200, 120, 255);
		}
		if (id == SpotanimID.MAIDEN_BLOOD_PROJ)
		{
			return new Color(255, 90, 90);
		}
		return null;
	}

	/**
	 * Screen position for the projectile "center": the client's current 3D local position ({@link Projectile#getX()},
	 * {@link Projectile#getY()}, {@link Projectile#getZ()}), plus {@code zBoost}, projected to the viewport with
	 * {@link Perspective#localToCanvas(Client, int, int, int, int)} using the same world view as the projectile
	 * (see {@link #projectileWorldViewId(Projectile)}). That matches the engine's logical position of the projectile,
	 * not necessarily the pixel-center of the spotanim sprite.
	 */
	private Point projectilePointOnCanvas(Projectile projectile, int zBoost)
	{
		int lx = (int) projectile.getX();
		int ly = (int) projectile.getY();
		int lz = (int) projectile.getZ() + zBoost;
		int wvId = projectileWorldViewId(projectile);
		Point p = Perspective.localToCanvas(client, wvId, lx, ly, lz);
		if (p == null && wvId != WorldView.TOPLEVEL)
		{
			p = Perspective.localToCanvas(client, lx, ly, lz);
		}
		return p;
	}

	private int projectileWorldViewId(Projectile projectile)
	{
		Actor src = projectile.getSourceActor();
		if (src != null)
		{
			return src.getWorldView().getId();
		}
		Actor tgt = projectile.getTargetActor();
		if (tgt != null)
		{
			return tgt.getWorldView().getId();
		}
		Player local = client.getLocalPlayer();
		if (local != null)
		{
			return local.getWorldView().getId();
		}
		return WorldView.TOPLEVEL;
	}

	private static void drawProjectileCenterDot(Graphics2D graphics, Point center, Color base)
	{
		int x = center.getX();
		int y = center.getY();
		int d = PROJECTILE_CENTER_DOT_DIAMETER;
		int half = d / 2;
		int r = base.getRed();
		int g = base.getGreen();
		int b = base.getBlue();

		BasicStroke originalStroke = (BasicStroke) graphics.getStroke();

		graphics.setColor(new Color(r, g, b, 210));
		graphics.fillOval(x - half, y - half, d, d);
		graphics.setStroke(new BasicStroke(1f));
		graphics.setColor(new Color(r, g, b, 255));
		graphics.drawOval(x - half, y - half, d, d);

		graphics.setStroke(originalStroke);
	}
}
