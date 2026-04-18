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

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.NpcDespawned;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

/**
 * Zulrah Helper plugin that displays tile overlays for current and next Zulrah positions.
 */
@Slf4j
@PluginDescriptor(
	name = "Zulrah Solver",
	description = "Shows tiles for current and next Zulrah position with prayer hints",
	tags = {"zulrah", "boss", "pvm", "overlay"},
	enabledByDefault = true
)
public class ZulrahPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ZulrahConfig config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ZulrahOverlay overlay;

	@Inject
	private ZulrahInfoBox infoBox;

	@Inject
	private ZulrahDetector detector;

	@Inject
	private EventBus eventBus;

	@Override
	protected void startUp() throws Exception
	{
		log.info("========================================");
		log.info("Zulrah Solver ENABLED - Ready to log!");
		log.info("========================================");
		log.info("Detector initialized: {}", detector);
		overlayManager.add(overlay);
		overlayManager.add(infoBox);
		eventBus.register(this);
	}

	@Override
	protected void shutDown() throws Exception
	{
		log.info("Zulrah Helper stopped!");
		overlayManager.remove(overlay);
		overlayManager.remove(infoBox);
		detector.reset();
		eventBus.unregister(this);
	}

	@Subscribe
	public void onGameTick(GameTick tick)
	{
		detector.onGameTick();
		if (detector.getZulrahNpc() != null)
		{
			log.info("Zulrah found at {}, form: {}", detector.getZulrahPosition(), detector.getCurrentForm());
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN || event.getGameState() == GameState.LOGGING_IN)
		{
			log.info("Logged out - resetting detector state");
			detector.reset();
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		if (detector.getZulrahNpc() == event.getNpc())
		{
			log.info("Zulrah killed - resetting detector state");
			detector.reset();
		}
	}

	@Provides
	ZulrahConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ZulrahConfig.class);
	}
}
