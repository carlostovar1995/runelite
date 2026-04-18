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
import javax.inject.Inject;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.Player;
import net.runelite.api.Projectile;
import net.runelite.api.WorldView;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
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
		// Nylo true-tile fills are on {@link TobHelperNyloTileOverlay} (ABOVE_SCENE). This pass is after the full scene.
		setLayer(OverlayLayer.UNDER_WIDGETS);
		setPriority(Overlay.PRIORITY_HIGH);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (config.enabledSotetseg())
		{
			renderSotetsegProjectileHighlights(graphics);
		}

		if (config.bloatHideLocalPlayerInArena() && TobHelperPlugin.isLocalPlayerOnBloatArenaCombatTile(client))
		{
			Player local = client.getLocalPlayer();
			if (local != null && config.bloatHideLocalOutlineColor().getAlpha() > 0)
			{
				modelOutlineRenderer.drawOutline(local, 2, config.bloatHideLocalOutlineColor(), 2);
			}
		}

		if (config.maidenAttackHullHighlight())
		{
			Color hull = TobHelperPlugin.getMaidenAttackHullHighlightColor();
			NPC maiden = TobHelperPlugin.findMaidenCombatNpc(client);
			if (maiden != null && hull != null && hull.getAlpha() > 0)
			{
				modelOutlineRenderer.drawOutline(maiden, 2, hull, 2);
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

		return null;
	}

	private void renderSotetsegProjectileHighlights(Graphics2D graphics)
	{
		for (Projectile projectile : client.getProjectiles())
		{
			if (projectile.getRemainingCycles() <= 0 && projectile.getEndCycle() <= client.getGameCycle())
			{
				continue;
			}

			int id = projectile.getId();
			Color ringRgb = sotetsegProjectileColor(id);
			if (ringRgb == null)
			{
				continue;
			}

			Point screenPoint = projectilePointOnCanvas(projectile);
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

	/**
	 * Screen position for the projectile "center": the client's current 3D local position ({@link Projectile#getX()},
	 * {@link Projectile#getY()}, {@link Projectile#getZ()}), projected to the viewport with
	 * {@link Perspective#localToCanvas(Client, int, int, int, int)} using the same world view as the projectile.
	 */
	private Point projectilePointOnCanvas(Projectile projectile)
	{
		int lx = (int) projectile.getX();
		int ly = (int) projectile.getY();
		int lz = (int) projectile.getZ();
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
