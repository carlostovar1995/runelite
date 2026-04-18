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
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Perspective;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Nylo true-tile polygons — {@link OverlayLayer#ABOVE_SCENE} with {@link Overlay#PRIORITY_MED} (same as core Tile
 * Indicators) so draw order matches other tile highlights. With the GPU plugin, actors usually composite after this
 * pass; if highlights still cover models, that is a client/GPU ordering limitation.
 */
public class TobHelperNyloTileOverlay extends Overlay
{
	@Inject
	private Client client;

	@Inject
	private TobHelperConfig config;

	TobHelperNyloTileOverlay()
	{
		super(null);
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
		setPriority(Overlay.PRIORITY_MED);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.nylocasPriorityTargetHighlights())
		{
			return null;
		}
		renderNylocasTrueTileHighlights(graphics);
		return null;
	}

	/**
	 * Server true tile: wave room — priority targets for your role; Verzik — all three Nylocas styles (freeze callouts).
	 */
	private void renderNylocasTrueTileHighlights(Graphics2D graphics)
	{
		NylocasAttackRole role = config.nylocasAttackRole();
		for (NPC npc : client.getNpcs())
		{
			if (npc == null)
			{
				continue;
			}
			int id = npc.getId();
			if (!TobHelperNylocas.shouldShowNylocasHighlight(role, id))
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
}
