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

import static net.runelite.api.gameval.NpcID.TOB_BLOAT;
import static net.runelite.api.gameval.NpcID.TOB_BLOAT_HARD;
import static net.runelite.api.gameval.NpcID.TOB_BLOAT_STORY;
import static net.runelite.api.gameval.NpcID.TOB_XARPUS_COMBAT;
import static net.runelite.api.gameval.NpcID.TOB_XARPUS_COMBAT_HARD;
import static net.runelite.api.gameval.NpcID.TOB_XARPUS_COMBAT_STORY;
import static net.runelite.api.gameval.NpcID.VERZIK_PHASE3;
import static net.runelite.api.gameval.NpcID.VERZIK_PHASE3_HARD;
import static net.runelite.api.gameval.NpcID.VERZIK_PHASE3_STORY;

import com.google.inject.Provides;
import java.awt.Color;
import java.awt.TrayIcon;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.Constants;
import net.runelite.api.GameState;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.GroundObject;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.ItemID;
import net.runelite.api.MenuEntry;
import net.runelite.api.NPC;
import net.runelite.api.NpcID;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.Renderable;
import net.runelite.api.Scene;
import net.runelite.api.Tile;
import net.runelite.api.WorldEntity;
import net.runelite.api.WorldView;
import net.runelite.api.ChatMessageType;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.hooks.DrawCallbacks;
import net.runelite.client.Notifier;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.callback.RenderCallback;
import net.runelite.client.callback.RenderCallbackManager;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.config.FlashNotification;
import net.runelite.client.config.Notification;
import net.runelite.client.config.NotificationSound;
import net.runelite.client.config.RequestFocusType;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ColorUtil;
import net.runelite.client.util.Text;

/** Carlos' ToB Helper plugin with features for all Theatre of Blood bosses */
@PluginDescriptor(
	name = "Carlos' ToB Helper",
	description = "Helper features for Theatre of Blood bosses",
	tags = {"tob", "theatre", "sotetseg", "projectile"}
)
@Slf4j
public class TobHelperPlugin extends Plugin
{
	/** Xarpus poison: 4 ticks per loop → display 0, 3, 2, 1. */
	private static final int ATTACK_CD_XARPUS_TICKS = 4;
	/** Maiden blood attack: 6 ticks per loop → display 0, 5, 4, 3, 2, 1. */
	private static final int ATTACK_CD_MAIDEN_TICKS = 6;
	/** Verzik phase 3 (≥20% HP): 7 ticks per loop → display 0, 6, …, 1. */
	private static final int ATTACK_CD_VERZIK_P3_TICKS = 7;
	/** Verzik phase 3 (&lt;20% HP): 5 ticks per loop → display 0, 4, …, 1. */
	private static final int ATTACK_CD_VERZIK_P3_ENRAGE_TICKS = 5;

	private static TobHelperPlugin pluginInstance;

	/**
	 * Scene tiles around the player checked for Bloat template regions / grates (same neighbor idea as Maiden template checks).
	 */
	private static final int BLOAT_SKYBOX_NEIGHBOR_RADIUS = 4;

	private static final int SCENE_ZONE_COUNT = Constants.EXTENDED_SCENE_SIZE >> 3;

	/** Bloat drain + grate ground objects — unique to that room. */
	private static final int[] BLOAT_FLOOR_OBJECTS = {
		32941, 32942, 32943, 32944, 32945, 32946, 32947, 32948
	};

	/**
	 * Template map region IDs for Pestilent Bloat's room (from RLHD {@code TOB_ROOM_BLOAT} SW–NE corners in template space).
	 * Stable in ToB instances when derived from {@link #getTemplateRegionForTile}; does not depend on ground objects, so sky
	 * override works with remove-floor enabled.
	 */
	private static final int[] BLOAT_TEMPLATE_REGION_IDS = {
		12869, 13125, 13381
	};

	@Inject
	private Client client;

	@Inject
	private TobHelperConfig config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private TobHelperOverlay overlay;

	@Inject
	private TobHelperBloatSalveOverlay bloatSalveOverlay;

	@Inject
	private RenderCallbackManager renderCallbackManager;

	@Inject
	private ClientThread clientThread;

	@Inject
	private PluginManager pluginManager;

	@Inject
	private Notifier notifier;

	/**
	 * Same approach as Plugin Hub "Ground Object Hider": mutate the tile during {@code drawTile} so the
	 * ground object is not uploaded. {@code drawObject} alone did not reliably hide in this client build.
	 */
	private final RenderCallback renderCallback = new RenderCallback()
	{
		@Override
		public boolean addEntity(Renderable renderable, boolean ui)
		{
			if (!(renderable instanceof Player))
			{
				return true;
			}
			Player p = (Player) renderable;
			if (p.getName() == null)
			{
				return true;
			}
			if (!config.bloatHideLocalPlayerInArena() && !config.bloatHideOtherPlayersInArena())
			{
				return true;
			}
			Player local = client.getLocalPlayer();
			if (local == null)
			{
				return true;
			}
			WorldView wv = client.getTopLevelWorldView();
			if (wv == null)
			{
				return true;
			}
			Scene scene = wv.getScene();
			if (scene == null || !playerFeetOnBloatArenaCombatTile(scene, local))
			{
				return true;
			}
			if (p == local)
			{
				if (!config.bloatHideLocalPlayerInArena())
				{
					return true;
				}
				// Hide 3D model only; keep 2D (overheads) so the outline is enough for position.
				return ui;
			}
			if (!config.bloatHideOtherPlayersInArena())
			{
				return true;
			}
			return false;
		}

		@Override
		public boolean drawTile(Scene scene, Tile tile)
		{
			try
			{
				applyGroundObjectHiding(scene, tile);
			}
			catch (Exception e)
			{
				log.error("Error in applyGroundObjectHiding", e);
			}
			return true;
		}
	};
	private boolean hideBloatFloor;
	private int originalSkyboxColor;

	/** One hint per plugin session when Bloat skybox + 117 HD are both active. */
	private boolean rlhdSkyboxCooperationHintShown;

	/** Previous Maiden HP percent; {@code -1} when unknown or boss absent. */
	private double maidenLastHpPercent = -1;

	/** Game tick when the matching attack animation last synced; {@code -1} if never. */
	private int maidenAttackSyncTick = -1;

	private int xarpusPoisonSyncTick = -1;

	private int verzikP3AttackSyncTick = -1;

	/** Exclusive end tick for Verzik hull prayer highlight; {@code -1} when inactive. */
	private int verzikHullHighlightUntilTick = -1;

	private Color verzikHullHighlightColor;

	@Override
	protected void startUp() throws Exception
	{
		pluginInstance = this;
		overlayManager.add(overlay);
		overlayManager.add(bloatSalveOverlay);
		renderCallbackManager.register(renderCallback);
		originalSkyboxColor = client.getSkyboxColor();
		hideBloatFloor = config.enabledBloatRemoveFloor();
		maidenLastHpPercent = -1;
		verzikHullHighlightUntilTick = -1;
		verzikHullHighlightColor = null;
		scheduleSceneReload();
		maybeHintRlhdSkyboxCooperation();
	}

	@Override
	protected void shutDown() throws Exception
	{
		overlayManager.remove(overlay);
		overlayManager.remove(bloatSalveOverlay);
		renderCallbackManager.unregister(renderCallback);
		client.setSkyboxColor(originalSkyboxColor);
		maidenLastHpPercent = -1;
		maidenAttackSyncTick = -1;
		xarpusPoisonSyncTick = -1;
		verzikP3AttackSyncTick = -1;
		verzikHullHighlightUntilTick = -1;
		verzikHullHighlightColor = null;
		pluginInstance = null;
		scheduleSceneReload();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() != GameState.LOGGED_IN)
		{
			maidenLastHpPercent = -1;
			maidenAttackSyncTick = -1;
			xarpusPoisonSyncTick = -1;
			verzikP3AttackSyncTick = -1;
			verzikHullHighlightUntilTick = -1;
			verzikHullHighlightColor = null;
		}
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		Actor actor = event.getActor();
		if (!(actor instanceof NPC))
		{
			return;
		}
		NPC npc = (NPC) actor;
		int id = npc.getId();
		int anim = npc.getAnimation();
		int tick = client.getTickCount();

		if (config.maidenAttackCountdown() && isMaidenNpc(id) && isMaidenAttackCountdownSyncAnimation(anim))
		{
			maidenAttackSyncTick = tick;
		}
		if (config.xarpusPoisonCountdown() && isXarpusCombatNpcId(id) && anim == AnimationID.TOB_XARPUS_ATTACK_RANGED)
		{
			xarpusPoisonSyncTick = tick;
		}
		if (isVerzikPhase3NpcId(id))
		{
			if (config.verzikPhase3AttackCountdown() && isVerzikPhase3AttackAnimation(anim))
			{
				verzikP3AttackSyncTick = tick;
			}
			if (config.verzikPhase3PrayerHullHighlight())
			{
				Color hull = verzikPrayerHullColorForVerzikAttack(anim);
				if (hull != null && hull.getAlpha() > 0)
				{
					verzikHullHighlightUntilTick = tick + config.verzikPhase3PrayerHullHighlightTicks();
					verzikHullHighlightColor = hull;
				}
			}
		}
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		NylocasAttackRole role = config.nylocasAttackRole();
		if (role == NylocasAttackRole.OFF)
		{
			return;
		}
		MenuEntry entry = event.getMenuEntry();
		NPC npc = entry.getNpc();
		if (npc != null && config.nylocasPriorityTargetHighlights()
			&& TobHelperNylocas.isPriorityTargetForRole(role, npc.getId()))
		{
			Color menuColor = TobHelperNylocas.styleColorForNpcId(npc.getId());
			if (menuColor != null)
			{
				String target = Text.removeTags(entry.getTarget());
				entry.setTarget(ColorUtil.wrapWithColorTag(target, menuColor));
			}
		}
		if (!"Attack".equalsIgnoreCase(entry.getOption()))
		{
			return;
		}
		if (npc == null)
		{
			return;
		}
		if (TobHelperNylocas.shouldDeprioritizeAttack(role, npc.getId()))
		{
			entry.setDeprioritized(true);
		}
	}

	/**
	 * @param cycleTicks loop length in game ticks; phase 0 shows {@code 0} (attack tick), then {@code cycleTicks - 1}
	 * down to {@code 1}.
	 */
	private static int attackCountdownDisplay(boolean featureEnabled, int syncTick, int cycleTicks)
	{
		if (pluginInstance == null || !featureEnabled)
		{
			return -2;
		}
		if (syncTick < 0)
		{
			return -1;
		}
		if (cycleTicks < 2)
		{
			return -1;
		}
		int phase = Math.floorMod(pluginInstance.client.getTickCount() - syncTick, cycleTicks);
		return phase == 0 ? 0 : (cycleTicks - phase);
	}

	static int getMaidenAttackCountdownDisplay()
	{
		return attackCountdownDisplay(
			pluginInstance != null && pluginInstance.config.maidenAttackCountdown(),
			pluginInstance == null ? -1 : pluginInstance.maidenAttackSyncTick,
			ATTACK_CD_MAIDEN_TICKS);
	}

	/**
	 * Display value for Xarpus poison countdown overlay: {@code -2} feature off, {@code -1} not yet synced, else 0–3.
	 */
	static int getXarpusPoisonCountdownDisplay()
	{
		return attackCountdownDisplay(
			pluginInstance != null && pluginInstance.config.xarpusPoisonCountdown(),
			pluginInstance == null ? -1 : pluginInstance.xarpusPoisonSyncTick,
			ATTACK_CD_XARPUS_TICKS);
	}

	static int getVerzikPhase3AttackCountdownDisplay()
	{
		if (pluginInstance == null || !pluginInstance.config.verzikPhase3AttackCountdown())
		{
			return -2;
		}
		if (pluginInstance.verzikP3AttackSyncTick < 0)
		{
			return -1;
		}
		int cycle = ATTACK_CD_VERZIK_P3_TICKS;
		NPC verzik = findVerzikPhase3Npc(pluginInstance.client);
		if (verzik != null && isNpcHpPercentStrictlyBelow(verzik, 20.0))
		{
			cycle = ATTACK_CD_VERZIK_P3_ENRAGE_TICKS;
		}
		return attackCountdownDisplay(true, pluginInstance.verzikP3AttackSyncTick, cycle);
	}

	/** Blood (8091) and special (8092) — both reset the 6-tick loop if the countdown drifts. */
	private static boolean isMaidenAttackCountdownSyncAnimation(int anim)
	{
		return anim == AnimationID.MAIDEN_ATTACK_BLOOD || anim == AnimationID.MAIDEN_ATTACK_SPECIAL;
	}

	private static boolean isVerzikPhase3AttackAnimation(int anim)
	{
		return anim == AnimationID.VERZIK_PHASE3_ATTACK_MELEE
			|| anim == AnimationID.VERZIK_PHASE3_ATTACK_MAGIC
			|| anim == AnimationID.VERZIK_PHASE3_ATTACK_RANGED
			|| anim == AnimationID.VERZIK_PHASE3_ATTACK_POWERBLAST;
	}

	/**
	 * Prayer-relevant phase 3 animations only (excludes web spin etc.).
	 */
	private Color verzikPrayerHullColorForVerzikAttack(int anim)
	{
		if (anim == AnimationID.VERZIK_PHASE3_ATTACK_MELEE)
		{
			return config.verzikP3HullMeleeColor();
		}
		if (anim == AnimationID.VERZIK_PHASE3_ATTACK_RANGED)
		{
			return config.verzikP3HullRangedColor();
		}
		if (anim == AnimationID.VERZIK_PHASE3_ATTACK_MAGIC || anim == AnimationID.VERZIK_PHASE3_ATTACK_POWERBLAST)
		{
			return config.verzikP3HullMagicColor();
		}
		return null;
	}

	static boolean isVerzikPrayerHullHighlightActive()
	{
		if (pluginInstance == null || pluginInstance.verzikHullHighlightUntilTick < 0)
		{
			return false;
		}
		return pluginInstance.client.getTickCount() < pluginInstance.verzikHullHighlightUntilTick;
	}

	static Color getVerzikPrayerHullHighlightColor()
	{
		return pluginInstance == null ? null : pluginInstance.verzikHullHighlightColor;
	}

	/**
	 * @return true when NPC HP from ratio/scale is strictly below {@code percentThreshold}, or false if unknown.
	 */
	private static boolean isNpcHpPercentStrictlyBelow(NPC npc, double percentThreshold)
	{
		int ratio = npc.getHealthRatio();
		int scale = npc.getHealthScale();
		if (scale <= 0 || ratio < 0)
		{
			return false;
		}
		return (ratio * 100.0 / scale) < percentThreshold;
	}

	static NPC findMaidenCombatNpc(Client client)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return null;
		}
		for (NPC n : client.getNpcs())
		{
			if (n != null && isMaidenNpc(n.getId()))
			{
				return n;
			}
		}
		return null;
	}

	static NPC findVerzikPhase3Npc(Client client)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return null;
		}
		for (NPC n : client.getNpcs())
		{
			if (n != null && isVerzikPhase3NpcId(n.getId()))
			{
				return n;
			}
		}
		return null;
	}

	private static boolean isVerzikPhase3NpcId(int id)
	{
		return id == VERZIK_PHASE3 || id == VERZIK_PHASE3_STORY || id == VERZIK_PHASE3_HARD;
	}

	static NPC findXarpusCombatNpc(Client client)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return null;
		}
		for (NPC n : client.getNpcs())
		{
			if (n != null && isXarpusCombatNpcId(n.getId()))
			{
				return n;
			}
		}
		return null;
	}

	private static boolean isXarpusCombatNpcId(int id)
	{
		return id == TOB_XARPUS_COMBAT || id == TOB_XARPUS_COMBAT_STORY || id == TOB_XARPUS_COMBAT_HARD;
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (!config.maidenCrabFreezeFlash() || client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		NPC maiden = findMaidenNpcInstance();
		if (maiden == null)
		{
			maidenLastHpPercent = -1;
			return;
		}

		int scale = maiden.getHealthScale();
		int ratio = maiden.getHealthRatio();
		if (scale <= 0)
		{
			return;
		}

		double pct = 100.0 * ratio / scale;
		if (maidenLastHpPercent >= 0)
		{
			tryMaidenCrabFreezeFlash(maidenLastHpPercent, pct, 75);
			tryMaidenCrabFreezeFlash(maidenLastHpPercent, pct, 55);
			tryMaidenCrabFreezeFlash(maidenLastHpPercent, pct, 35);
		}
		maidenLastHpPercent = pct;
	}

	private void tryMaidenCrabFreezeFlash(double previousPct, double currentPct, int threshold)
	{
		if (previousPct > threshold && currentPct <= threshold)
		{
			notifier.notify(maidenCrabFreezeNotification(), "Maiden below " + threshold + "% (freeze crabs)");
		}
	}

	private Notification maidenCrabFreezeNotification()
	{
		return new Notification()
			.withEnabled(true)
			.withInitialized(true)
			.withOverride(true)
			.withTray(false)
			.withTrayIconType(TrayIcon.MessageType.NONE)
			.withRequestFocus(RequestFocusType.OFF)
			.withSound(NotificationSound.OFF)
			.withVolume(0)
			.withTimeout(0)
			.withGameMessage(false)
			.withFlash(FlashNotification.FLASH_TWO_SECONDS)
			.withFlashColor(config.maidenCrabFreezeFlashColor())
			.withSendWhenFocused(true);
	}

	private NPC findMaidenNpcInstance()
	{
		return findMaidenCombatNpc(client);
	}

	/**
	 * All Maiden of Sugadinti combat NPC ids (normal and entry / variants).
	 */
	private static boolean isMaidenNpc(int id)
	{
		if (id >= NpcID.THE_MAIDEN_OF_SUGADINTI && id <= NpcID.THE_MAIDEN_OF_SUGADINTI_8365)
		{
			return true;
		}
		if (id >= NpcID.THE_MAIDEN_OF_SUGADINTI_10814 && id <= NpcID.THE_MAIDEN_OF_SUGADINTI_10819)
		{
			return true;
		}
		if (id >= NpcID.THE_MAIDEN_OF_SUGADINTI_10822 && id <= NpcID.THE_MAIDEN_OF_SUGADINTI_10827)
		{
			return true;
		}
		return id == NpcID.THE_MAIDEN_OF_SUGADINTI_11183 || id == NpcID.THE_MAIDEN_OF_SUGADINTI_11958;
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (event.getGroup().equals("tobhelper"))
		{
			if (event.getKey().equals("enabledBloatRemoveFloor"))
			{
				hideBloatFloor = config.enabledBloatRemoveFloor();
				log.info("Bloat floor removal: {}", hideBloatFloor);
				scheduleSceneReload();
			}
			else if (event.getKey().equals("bloatSkyboxOverride")
				|| event.getKey().equals("bloatSkyboxColor"))
			{
				scheduleSceneReload();
				maybeHintRlhdSkyboxCooperation();
			}
		}
	}

	/**
	 * 117 HD applies ToB fog from its own environment data; it only samples {@link Client#getSkyboxColor()} when 117 HD
	 * has Override sky enabled and Default sky color set to RuneLite Skybox. This hint avoids chasing event order — the
	 * limitation is how RLHD chooses sky/fog, not Subscribe priority.
	 */
	private void maybeHintRlhdSkyboxCooperation()
	{
		if (!config.bloatSkyboxOverride() || rlhdSkyboxCooperationHintShown || !is117HdRunning())
		{
			return;
		}
		rlhdSkyboxCooperationHintShown = true;
		clientThread.invokeLater(() ->
		{
			if (client.getGameState() == GameState.LOGGED_IN)
			{
				client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
					"ToB Helper: For Bloat sky color with 117 HD in ToB, enable 117 HD \"Override sky\" and set "
						+ "\"Default sky color\" to \"RuneLite Skybox\".",
					null);
			}
		});
	}

	private boolean is117HdRunning()
	{
		for (Plugin p : pluginManager.getPlugins())
		{
			if (p != null && "rs117.hd.HdPlugin".equals(p.getClass().getName()) && pluginManager.isPluginEnabled(p))
			{
				return true;
			}
		}
		return false;
	}

	/**
	 * Low (negative) priority runs after default ({@code 0}) subscribers so this runs after core Skybox and other
	 * plugins that set skybox in BeforeRender. 117 HD still replaces ToB sky/fog unless its settings delegate to the
	 * client skybox (see {@link #maybeHintRlhdSkyboxCooperation()}).
	 */
	@Subscribe(priority = -2_000_000f)
	public void onBeforeRender(BeforeRender event)
	{
		applyBloatSkyboxOverrideFromConfig();
	}

	/**
	 * Applies Bloat skybox color when override is on and the player is in the Bloat room (template regions and/or grates).
	 * Invoked every frame after other skybox plugins, and during scene reload after config / plugin toggles.
	 */
	private void applyBloatSkyboxOverrideFromConfig()
	{
		if (client.getGameState() != GameState.LOGGED_IN || !config.bloatSkyboxOverride())
		{
			return;
		}

		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return;
		}

		WorldView wv = client.getTopLevelWorldView();
		if (wv == null)
		{
			return;
		}

		Scene scene = wv.getScene();
		if (scene == null)
		{
			return;
		}

		if (!playerIsNearBloatRoomTerrain(scene, player))
		{
			return;
		}

		client.setSkyboxColor(config.bloatSkyboxColor().getRGB());
	}

	/**
	 * True in the Bloat room: any neighbor tile maps to a Bloat template region (works with remove-floor), or nearby grate
	 * ground objects when those are still present on tiles.
	 */
	private static boolean playerIsNearBloatRoomTerrain(Scene scene, Player player)
	{
		if (playerIsNearBloatTemplateTerrain(scene, player))
		{
			return true;
		}
		Tile[][][] tiles = scene.getTiles();
		if (tiles == null)
		{
			return false;
		}

		LocalPoint lp = player.getLocalLocation();
		if (lp == null)
		{
			return false;
		}

		int plane = player.getWorldLocation().getPlane();
		if (plane < 0 || plane >= tiles.length)
		{
			return false;
		}

		int px = lp.getSceneX();
		int py = lp.getSceneY();
		int r = BLOAT_SKYBOX_NEIGHBOR_RADIUS;
		for (int dx = -r; dx <= r; dx++)
		{
			for (int dy = -r; dy <= r; dy++)
			{
				int sx = px + dx;
				int sy = py + dy;
				if (sx < 0 || sx >= tiles[plane].length || sy < 0 || sy >= tiles[plane][sx].length)
				{
					continue;
				}
				Tile t = tiles[plane][sx][sy];
				if (t == null)
				{
					continue;
				}
				GroundObject go = t.getGroundObject();
				if (go != null && isBloatFloorObject(go.getId()))
				{
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * True if any tile within {@link #BLOAT_SKYBOX_NEIGHBOR_RADIUS} uses a Bloat-room template map region (instance chunks).
	 */
	private static boolean playerIsNearBloatTemplateTerrain(Scene scene, Player player)
	{
		Tile[][][] tiles = scene.getTiles();
		if (tiles == null)
		{
			return false;
		}

		LocalPoint lp = player.getLocalLocation();
		if (lp == null)
		{
			return false;
		}

		int plane = player.getWorldLocation().getPlane();
		if (plane < 0 || plane >= tiles.length)
		{
			return false;
		}

		int px = lp.getSceneX();
		int py = lp.getSceneY();
		int r = BLOAT_SKYBOX_NEIGHBOR_RADIUS;
		for (int dx = -r; dx <= r; dx++)
		{
			for (int dy = -r; dy <= r; dy++)
			{
				int sx = px + dx;
				int sy = py + dy;
				if (sx < 0 || sx >= tiles[plane].length || sy < 0 || sy >= tiles[plane][sx].length)
				{
					continue;
				}
				Tile t = tiles[plane][sx][sy];
				if (t != null && isBloatTemplateTile(scene, t))
				{
					return true;
				}
			}
		}
		return false;
	}

	private static boolean isBloatTemplateTile(Scene scene, Tile tile)
	{
		int tr = getTemplateRegionForTile(scene, tile);
		for (int id : BLOAT_TEMPLATE_REGION_IDS)
		{
			if (tr == id)
			{
				return true;
			}
		}
		return false;
	}

	/**
	 * True when the given player's feet tile uses a Bloat combat-room template chunk (past the lobby; excludes corridor
	 * tiles that only match the neighbor-based "near Bloat room" check).
	 */
	private static boolean playerFeetOnBloatArenaCombatTile(Scene scene, Player player)
	{
		if (!scene.isInstance())
		{
			return false;
		}
		Tile[][][] tiles = scene.getTiles();
		if (tiles == null)
		{
			return false;
		}
		LocalPoint lp = player.getLocalLocation();
		if (lp == null)
		{
			return false;
		}
		int plane = player.getWorldLocation().getPlane();
		if (plane < 0 || plane >= tiles.length)
		{
			return false;
		}
		int sx = lp.getSceneX();
		int sy = lp.getSceneY();
		if (sx < 0 || sx >= tiles[plane].length || sy < 0 || sy >= tiles[plane][sx].length)
		{
			return false;
		}
		Tile t = tiles[plane][sx][sy];
		return t != null && isBloatTemplateTile(scene, t);
	}

	/**
	 * Used by {@link TobHelperOverlay} for the local-player outline when the model is hidden.
	 */
	static boolean isLocalPlayerOnBloatArenaCombatTile(Client client)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return false;
		}
		Player local = client.getLocalPlayer();
		if (local == null)
		{
			return false;
		}
		WorldView wv = client.getTopLevelWorldView();
		if (wv == null)
		{
			return false;
		}
		Scene scene = wv.getScene();
		return scene != null && playerFeetOnBloatArenaCombatTile(scene, local);
	}

	static boolean shouldShowBloatSalveWarning(Client client)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return false;
		}
		if (!isPestilentBloatAlive(client) || !isPlayerNearBloatRoom(client))
		{
			return false;
		}
		return !isWearingSalveAmulet(client);
	}

	private static boolean isPestilentBloatNpcId(int id)
	{
		return id == TOB_BLOAT || id == TOB_BLOAT_STORY || id == TOB_BLOAT_HARD;
	}

	private static boolean isPestilentBloatAlive(Client client)
	{
		for (NPC n : client.getNpcs())
		{
			if (n != null && isPestilentBloatNpcId(n.getId()) && !n.isDead())
			{
				return true;
			}
		}
		return false;
	}

	static boolean isPlayerNearBloatRoom(Client client)
	{
		Player local = client.getLocalPlayer();
		if (local == null)
		{
			return false;
		}
		WorldView wv = client.getTopLevelWorldView();
		if (wv == null)
		{
			return false;
		}
		Scene scene = wv.getScene();
		return scene != null && playerIsNearBloatRoomTerrain(scene, local);
	}

	static boolean isWearingSalveAmulet(Client client)
	{
		ItemContainer eq = client.getItemContainer(InventoryID.EQUIPMENT);
		if (eq == null)
		{
			return false;
		}
		Item amulet = eq.getItem(EquipmentInventorySlot.AMULET.getSlotIdx());
		return amulet != null && isSalveAmuletId(amulet.getId());
	}

	private static boolean isSalveAmuletId(int id)
	{
		switch (id)
		{
			case ItemID.SALVE_AMULET:
			case ItemID.SALVE_AMULET_E:
			case ItemID.SALVE_AMULETI:
			case ItemID.SALVE_AMULETEI:
			case ItemID.SALVE_AMULETI_25250:
			case ItemID.SALVE_AMULETEI_25278:
			case ItemID.SALVE_AMULETI_26763:
			case ItemID.SALVE_AMULETEI_26782:
				return true;
			default:
				return false;
		}
	}

	/**
	 * After toggling the plugin or Remove floor options, rebuild GPU meshes and force a short loading-state reload
	 * (same idea as Plugin Hub Ground Object Hider) so hidden tiles come back reliably.
	 */
	private void scheduleSceneReload()
	{
		clientThread.invokeLater(this::reloadSceneIfLoggedIn);
	}

	private void reloadSceneIfLoggedIn()
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		applyBloatSkyboxOverrideFromConfig();
		invalidateAllGpuZones();
		client.setGameState(GameState.LOADING);
	}

	/**
	 * GPU caches static meshes; invalidate zones before {@link GameState#LOADING} so the next upload is fresh.
	 */
	private void invalidateAllGpuZones()
	{
		DrawCallbacks callbacks = client.getDrawCallbacks();
		if (callbacks == null)
		{
			return;
		}
		WorldView top = client.getTopLevelWorldView();
		if (top != null)
		{
			invalidateZonesRecursive(callbacks, top);
		}
	}

	private static void invalidateZonesRecursive(DrawCallbacks callbacks, WorldView wv)
	{
		Scene scene = wv.getScene();
		if (scene != null)
		{
			for (int zx = 0; zx < SCENE_ZONE_COUNT; ++zx)
			{
				for (int zz = 0; zz < SCENE_ZONE_COUNT; ++zz)
				{
					callbacks.invalidateZone(scene, zx, zz);
				}
			}
		}
		for (WorldEntity we : wv.worldEntities())
		{
			WorldView sub = we.getWorldView();
			if (sub != null)
			{
				invalidateZonesRecursive(callbacks, sub);
			}
		}
	}

	private void applyGroundObjectHiding(Scene scene, Tile tile)
	{
		GroundObject groundObject = tile.getGroundObject();
		if (groundObject == null)
		{
			return;
		}

		int objectId = groundObject.getId();

		if (hideBloatFloor && isBloatFloorObject(objectId))
		{
			tile.setGroundObject(null);
		}
	}

	/**
	 * Map region ID from cache files (stable across raid instances). For non-instanced scenes, world region matches.
	 */
	private static int getTemplateRegionForTile(Scene scene, Tile tile)
	{
		if (!scene.isInstance())
		{
			return tile.getWorldLocation().getRegionID();
		}

		int[][][] templates = scene.getInstanceTemplateChunks();
		if (templates == null)
		{
			return -1;
		}

		int plane = tile.getPlane();
		if (plane < 0 || plane >= templates.length)
		{
			return -1;
		}

		Point sp = tile.getSceneLocation();
		int cx = sp.getX() / Constants.CHUNK_SIZE;
		int cy = sp.getY() / Constants.CHUNK_SIZE;
		int[][] planeChunks = templates[plane];
		if (cx < 0 || cx >= planeChunks.length || cy < 0 || cy >= planeChunks[cx].length)
		{
			return -1;
		}

		int chunkData = planeChunks[cx][cy];
		if (chunkData == -1)
		{
			return -1;
		}

		int templateY = (chunkData >> 3 & 0x7FF) * Constants.CHUNK_SIZE;
		int templateX = (chunkData >> 14 & 0x3FF) * Constants.CHUNK_SIZE;
		return ((templateX >> 6) << 8) | (templateY >> 6);
	}

	private static boolean isBloatFloorObject(int objectId)
	{
		for (int id : BLOAT_FLOOR_OBJECTS)
		{
			if (objectId == id)
			{
				return true;
			}
		}
		return false;
	}

	@Provides
	TobHelperConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(TobHelperConfig.class);
	}
}
