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
import static net.runelite.api.gameval.NpcID.TOB_XARPUS_FEEDING;
import static net.runelite.api.gameval.NpcID.TOB_XARPUS_FEEDING_HARD;
import static net.runelite.api.gameval.NpcID.TOB_XARPUS_FEEDING_STORY;
import static net.runelite.api.gameval.NpcID.TOB_XARPUS_STATIC;
import static net.runelite.api.gameval.NpcID.TOB_XARPUS_STATIC_HARD;
import static net.runelite.api.gameval.NpcID.TOB_XARPUS_STATIC_STORY;
import static net.runelite.api.gameval.NpcID.XARPUS_DEATH;
import static net.runelite.api.gameval.NpcID.XARPUS_DEATH_HARD;
import static net.runelite.api.gameval.NpcID.XARPUS_DEATH_STORY;
import static net.runelite.api.gameval.NpcID.VERZIK_PHASE2;
import static net.runelite.api.gameval.NpcID.VERZIK_PHASE2_HARD;
import static net.runelite.api.gameval.NpcID.VERZIK_PHASE2_STORY;
import static net.runelite.api.gameval.NpcID.VERZIK_PHASE3;
import static net.runelite.api.gameval.NpcID.VERZIK_PHASE3_HARD;
import static net.runelite.api.gameval.NpcID.VERZIK_PHASE3_STORY;
import static net.runelite.api.gameval.NpcID.TOB_SOTETSEG_COMBAT;
import static net.runelite.api.gameval.NpcID.TOB_SOTETSEG_COMBAT_HARD;
import static net.runelite.api.gameval.NpcID.TOB_SOTETSEG_COMBAT_STORY;

import com.google.inject.Provides;
import java.awt.Color;
import java.awt.TrayIcon;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
import net.runelite.api.Menu;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.NPC;
import net.runelite.api.Projectile;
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
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.MenuOpened;
import net.runelite.api.events.PostMenuSort;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.SpotanimID;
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
	tags = {"tob", "theatre", "maiden", "bloat", "verzik"}
)
@Slf4j
public class TobHelperPlugin extends Plugin
{
	/** Xarpus poison: 4 ticks per loop → display 0, 3, 2, 1. Sync on ranged attack ({@link AnimationID#TOB_XARPUS_ATTACK_RANGED}, 8059). */
	private static final int ATTACK_CD_XARPUS_TICKS = 4;

	/** Ticks to show after {@link AnimationID#TOB_XARPUS_FLY_UP} (8061): display 9, 8, …, 0 (one number per tick). */
	private static final int XARPUS_POST_GRAVE_STAND_DISPLAY_TICKS = 10;

	/** Phase 3 rotation window after screech / orientation snap: display 7, 6, …, 0 (8 ticks). */
	private static final int XARPUS_P3_ROTATION_CYCLE_TICKS = 8;
	/** Maiden blood attack: 10 ticks per loop → display 0, then 9 down to 1. */
	private static final int ATTACK_CD_MAIDEN_TICKS = 10;

	/** Maiden hull outline duration after blood/special attack animation starts (matches Verzik hull default). */
	private static final int MAIDEN_ATTACK_HULL_HIGHLIGHT_TICKS = 3;
	/** Verzik phase 3 (≥20% HP): 7 ticks per loop → display 0, 6, …, 1. */
	private static final int ATTACK_CD_VERZIK_P3_TICKS = 7;
	/** Verzik phase 3 (&lt;20% HP): 5 ticks per loop → display 0, 4, …, 1. */
	private static final int ATTACK_CD_VERZIK_P3_ENRAGE_TICKS = 5;
	/** Verzik phase 2: attack loop length (sync on magic / lightning / melee). */
	private static final int ATTACK_CD_VERZIK_P2_TICKS = 4;
	/**
	 * After the phase-2→3 transition, from the first tick phase-3 Verzik is idle ({@code animation == -1}) until her first
	 * attack animation syncs — show {@code 5…0} over this many ticks (then the normal 7/5-tick loop takes over).
	 */
	private static final int VERZIK_P3_PRE_FIRST_ATTACK_COUNTDOWN_TICKS = 6;
	/**
	 * After web spin ({@link AnimationID#VERZIK_PHASE3_ATTACK_WEBSPIN}, 8127) or yellow phase
	 * ({@link AnimationID#VERZIK_PHASE3_ATTACK_POWERBLAST}, 8126), Verzik idles and follows for 10 ticks; on the 11th tick
	 * her attack cycle resumes. Show {@code 10…0} over these many game ticks (then normal 7/5-tick display).
	 */
	private static final int VERZIK_P3_POST_SPECIAL_PHASE_FOLLOW_COUNTDOWN_TICKS = 11;

	/** Pass It On green orb — matches {@link Projectile#getId()} when the orb spawns (vanilla). */
	private static final int VERZIK_P3_GREEN_ORB_PROJECTILE_ID = 1598;

	/**
	 * Yellow phase ({@link AnimationID#VERZIK_PHASE3_ATTACK_POWERBLAST}, 8126): 15 game ticks showing {@code 14…0} from
	 * animation start.
	 */
	private static final int VERZIK_P3_YELLOW_COUNTDOWN_TICKS = 15;

	private static TobHelperPlugin pluginInstance;

	/**
	 * Scene tiles around the player checked for Bloat template regions / grates (same neighbor idea as Maiden template checks).
	 */
	private static final int BLOAT_SKYBOX_NEIGHBOR_RADIUS = 8;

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
	private TobHelperNyloTileOverlay nyloTileOverlay;

	@Inject
	private TobHelperBloatSalveOverlay bloatSalveOverlay;

	@Inject
	private TobHelperBloatWalkOverlay bloatWalkOverlay;

	@Inject
	private TobHelperAttackCountdownOverlay attackCountdownOverlay;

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
			if (scene == null || !playerFeetOnBloatArenaCombatTile(scene, local)
				|| pluginInstance == null || pluginInstance.shouldSuppressBloatRoomEffects()
				|| !pluginInstance.isBloatRoomTerrainStable())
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

	/**
	 * Consecutive game ticks where {@link #playerIsNearBloatRoomTerrain} was true. Used to avoid skybox / player-hide / salve
	 * false positives while a ToB instance's template chunks are still settling after entry.
	 */
	private int bloatRoomTerrainRawStreak;

	private static final int BLOAT_ROOM_TERRAIN_STABLE_STREAK = 2;

	/**
	 * After LOADING / HOPPING → LOGGED_IN, ignore Bloat-room terrain for this many ticks so instance template chunks are
	 * reliable (fixes false Bloat on raid entry and after scene reload).
	 */
	private static final int BLOAT_TERRAIN_SUPPRESS_TICKS_AFTER_LOAD = 15;

	/** Inclusive upper bound (client tick) while {@link #BLOAT_TERRAIN_SUPPRESS_TICKS_AFTER_LOAD} applies; {@code -1} when inactive. */
	private int bloatTerrainSuppressUntilTick = -1;

	/**
	 * When true, Maiden has been defeated this instanced raid — {@link #shouldSuppressBloatRoomEffects} may allow Bloat-room
	 * terrain. Reset in non-instance scenes and on logout.
	 */
	private boolean maidenDefeatedAllowBloatRoomDetection = false;

	/** Previous game state; used to detect LOADING/HOPPING → LOGGED_IN for {@link #bloatTerrainSuppressUntilTick}. */
	private GameState bloatLastGameState = GameState.UNKNOWN;

	/** One hint per plugin session when Bloat skybox + 117 HD are both active. */
	private boolean rlhdSkyboxCooperationHintShown;

	/** Previous Maiden HP percent; {@code -1} when unknown or boss absent. */
	private double maidenLastHpPercent = -1;

	/** Game tick when the matching attack animation last synced; {@code -1} if never. */
	private int maidenAttackSyncTick = -1;

	private int xarpusPoisonSyncTick = -1;

	/**
	 * Tick when {@link AnimationID#TOB_XARPUS_FLY_UP} (8061) began (start set from {@link #onGameTick} on a rising edge);
	 * {@code -1} when inactive. Display {@code 9…0} for {@link #XARPUS_POST_GRAVE_STAND_DISPLAY_TICKS} ticks, first
	 * transition per fight only.
	 */
	private int xarpusPostGraveStandStartTick = -1;

	/** Previous combat Xarpus {@link NPC#getAnimation()} for post-grave edge detection; {@link Integer#MIN_VALUE} when none. */
	private int xarpusPostGravePrevAnim = Integer.MIN_VALUE;

	/** After the first 9→0 stand window completes, do not restart until Xarpus combat NPC is gone (next raid/attempt). */
	private boolean xarpusPostGraveStandCountdownConsumed;

	/** Set when overhead text matches his screech (phase 3). */
	private boolean xarpusP3RotationActive;

	/** Start tick for the current 7→0 window; {@code -1} when none. */
	private int xarpusP3RotationCycleStartTick = -1;

	/** Last orientation to detect facing changes without animation swaps. */
	private int xarpusP3LastOrientation = -1;

	private int verzikP2AttackSyncTick = -1;
	private int verzikP3AttackSyncTick = -1;
	/**
	 * First phase-3 idle after transition: {@link NPC#getAnimation()} {@code -1} while {@link #verzikP3AttackSyncTick}
	 * is still unset; {@code -1} when inactive.
	 */
	private int verzikP3PreFirstAttackIdleStartTick = -1;
	/**
	 * First idle ({@code -1}) after web spin or yellow phase ends; {@code -1} when inactive. Drives {@code 10…0} before the
	 * attack cycle resumes.
	 */
	private int verzikP3PostWebIdleStartTick = -1;
	/** Previous {@link NPC#getAnimation()} for phase-3 Verzik (see {@link #updateVerzikP3WebPhaseAndPostWebIdle}). */
	private int verzikP3PreviousAnimation = -2;

	/** Start tick for yellow-phase countdown (see {@link #updateVerzikP3YellowCountdown}); {@code -1} when inactive. */
	private int verzikP3YellowCountdownStartTick = -1;

	/** Edge detect for {@link AnimationID#VERZIK_PHASE3_ATTACK_POWERBLAST}; {@code -2} when unset. */
	private int verzikP3YellowEdgePrevAnim = -2;
	/** Dedupe {@link Projectile#getStartCycle()} + id for green-orb spawn (see {@link #onProjectileMoved}). */
	private final Set<Long> verzikP3GreenOrbProjectileDedupe = new HashSet<>();

	/** Exclusive end tick for Verzik hull prayer highlight; {@code -1} when inactive. */
	private int verzikHullHighlightUntilTick = -1;

	private Color verzikHullHighlightColor;

	/** Exclusive end tick for Maiden attack hull highlight; {@code -1} when inactive. */
	private int maidenHullHighlightUntilTick = -1;

	/** Which attack triggered the hull highlight: {@link AnimationID#MAIDEN_ATTACK_BLOOD} or {@link AnimationID#MAIDEN_ATTACK_SPECIAL}. */
	private int maidenHullHighlightAttackAnim = -1;

	private static final int SOTETSEG_MAGIC_ORB_START = 10;

	/**
	 * Chebyshev tiles from Sotetseg for accepting an orb when we fall back to position (boss {@link WorldPoint} is a corner;
	 * projectiles can spawn from the far side of the model). Uses the better of source vs target distance to the boss.
	 */
	private static final int SOTETSEG_ORB_SOURCE_MAX_DISTANCE = 8;

	/** Remaining magic orbs before the big shared ball; decremented on magic/ranged orb projectiles. Persists when Sotetseg despawns (maze). */
	private int sotetsegMagicOrbRemaining = SOTETSEG_MAGIC_ORB_START;

	/** Dedupe {@link Projectile#getStartCycle()} + id for Sotetseg orb spawns. */
	private final Set<Long> sotetsegMagicProjectileDedupe = new HashSet<>();

	/** Bloat stays down (sleep animation) for this many game ticks before standing into walk. */
	private static final int BLOAT_DOWN_DURATION_TICKS = 32;

	/** After standing from sleep: show {@code 33 − elapsed} until 0, then red count-up 1…12. */
	private static final int BLOAT_WALK_PRE_ZERO_TICKS = 33;

	private static final int BLOAT_WALK_POST_ZERO_COUNT_UP = 12;

	private static final Color BLOAT_COUNTDOWN_PEACH = new Color(255, 180, 120);

	private int bloatLastAnim = -1;
	private boolean bloatInDownAnimation = false;
	/** Tick when Bloat's sleep (down) phase began; {@code -1} when not in down countdown. */
	private int bloatDownStartTick = -1;
	/** Game tick when Bloat left sleep into walk/chase; walk display is {@code now - anchor}. */
	private int bloatWalkSegmentAnchorTick = -1;
	/** Set on first wake from sleep; no walk numbers before the first down phase completes. */
	private boolean bloatCompletedFirstWakeFromDown = false;

	@Override
	protected void startUp() throws Exception
	{
		pluginInstance = this;
		overlayManager.add(overlay);
		overlayManager.add(nyloTileOverlay);
		overlayManager.add(attackCountdownOverlay);
		overlayManager.add(bloatSalveOverlay);
		overlayManager.add(bloatWalkOverlay);
		renderCallbackManager.register(renderCallback);
		originalSkyboxColor = client.getSkyboxColor();
		bloatRoomTerrainRawStreak = 0;
		bloatTerrainSuppressUntilTick = -1;
		maidenDefeatedAllowBloatRoomDetection = false;
		bloatLastGameState = client.getGameState();
		hideBloatFloor = config.enabledBloatRemoveFloor();
		maidenLastHpPercent = -1;
		verzikHullHighlightUntilTick = -1;
		verzikHullHighlightColor = null;
		maidenHullHighlightUntilTick = -1;
		maidenHullHighlightAttackAnim = -1;
		resetBloatWalkCountdownState();
		sotetsegMagicOrbRemaining = SOTETSEG_MAGIC_ORB_START;
		sotetsegMagicProjectileDedupe.clear();
		xarpusPostGraveStandStartTick = -1;
		xarpusPostGraveStandCountdownConsumed = false;
		xarpusPostGravePrevAnim = Integer.MIN_VALUE;
		resetXarpusPhase3RotationState();
		scheduleSceneReload();
		maybeHintRlhdSkyboxCooperation();
	}

	@Override
	protected void shutDown() throws Exception
	{
		overlayManager.remove(overlay);
		overlayManager.remove(nyloTileOverlay);
		overlayManager.remove(attackCountdownOverlay);
		overlayManager.remove(bloatSalveOverlay);
		overlayManager.remove(bloatWalkOverlay);
		renderCallbackManager.unregister(renderCallback);
		client.setSkyboxColor(originalSkyboxColor);
		bloatRoomTerrainRawStreak = 0;
		bloatTerrainSuppressUntilTick = -1;
		maidenDefeatedAllowBloatRoomDetection = false;
		maidenLastHpPercent = -1;
		maidenAttackSyncTick = -1;
		xarpusPoisonSyncTick = -1;
		verzikP2AttackSyncTick = -1;
		verzikP3AttackSyncTick = -1;
		verzikP3PreFirstAttackIdleStartTick = -1;
		verzikP3PostWebIdleStartTick = -1;
		verzikP3PreviousAnimation = -2;
		verzikP3YellowCountdownStartTick = -1;
		verzikP3YellowEdgePrevAnim = -2;
		verzikP3GreenOrbProjectileDedupe.clear();
		verzikHullHighlightUntilTick = -1;
		verzikHullHighlightColor = null;
		maidenHullHighlightUntilTick = -1;
		maidenHullHighlightAttackAnim = -1;
		resetBloatWalkCountdownState();
		sotetsegMagicOrbRemaining = SOTETSEG_MAGIC_ORB_START;
		sotetsegMagicProjectileDedupe.clear();
		xarpusPostGraveStandStartTick = -1;
		xarpusPostGraveStandCountdownConsumed = false;
		xarpusPostGravePrevAnim = Integer.MIN_VALUE;
		resetXarpusPhase3RotationState();
		pluginInstance = null;
		scheduleSceneReload();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState newState = event.getGameState();
		if (newState == GameState.LOGGED_IN
			&& (bloatLastGameState == GameState.LOADING || bloatLastGameState == GameState.HOPPING))
		{
			bloatTerrainSuppressUntilTick = client.getTickCount() + BLOAT_TERRAIN_SUPPRESS_TICKS_AFTER_LOAD;
			bloatRoomTerrainRawStreak = 0;
		}
		bloatLastGameState = newState;

		if (event.getGameState() != GameState.LOGGED_IN)
		{
			maidenLastHpPercent = -1;
			maidenAttackSyncTick = -1;
			xarpusPoisonSyncTick = -1;
			verzikP2AttackSyncTick = -1;
			verzikP3AttackSyncTick = -1;
			verzikP3PreFirstAttackIdleStartTick = -1;
			verzikP3PostWebIdleStartTick = -1;
			verzikP3PreviousAnimation = -2;
			verzikP3YellowCountdownStartTick = -1;
			verzikP3YellowEdgePrevAnim = -2;
			verzikP3GreenOrbProjectileDedupe.clear();
			verzikHullHighlightUntilTick = -1;
			verzikHullHighlightColor = null;
			maidenHullHighlightUntilTick = -1;
			maidenHullHighlightAttackAnim = -1;
			resetBloatWalkCountdownState();
			sotetsegMagicOrbRemaining = SOTETSEG_MAGIC_ORB_START;
			sotetsegMagicProjectileDedupe.clear();
			xarpusPostGraveStandStartTick = -1;
			xarpusPostGraveStandCountdownConsumed = false;
			xarpusPostGravePrevAnim = Integer.MIN_VALUE;
			resetXarpusPhase3RotationState();
			bloatRoomTerrainRawStreak = 0;
			bloatTerrainSuppressUntilTick = -1;
			maidenDefeatedAllowBloatRoomDetection = false;
		}
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		Projectile p = event.getProjectile();

		if (config.verzikPhase3AttackCountdown())
		{
			if (p.getId() == VERZIK_P3_GREEN_ORB_PROJECTILE_ID && findVerzikPhase3Npc(client) != null)
			{
				long key = ((long) p.getStartCycle() << 32) | (p.getId() & 0xFFFFFFFFL);
				if (verzikP3GreenOrbProjectileDedupe.add(key))
				{
					verzikP3PostWebIdleStartTick = client.getTickCount();
				}
			}
		}

		if (config.sotetsegOrbCounter())
		{
			processSotetsegOrbProjectile(p);
		}
	}

	/**
	 * Counts down on Sotetseg magic and ranged orb spotanims. Ranged was missing before; magic often had no
	 * {@link Projectile#getSourceActor()}, so we also match projectiles whose source tile is near the boss.
	 */
	private void processSotetsegOrbProjectile(Projectile p)
	{
		int sid = p.getId();
		if (!isSotetsegOrbProjectileSpotanim(sid))
		{
			return;
		}
		if (!isSotetsegOrbProjectileFromBoss(p))
		{
			return;
		}
		long key = ((long) p.getStartCycle() << 32) | (sid & 0xFFFFFFFFL);
		if (!sotetsegMagicProjectileDedupe.add(key))
		{
			return;
		}
		if (sotetsegMagicOrbRemaining > 0)
		{
			sotetsegMagicOrbRemaining--;
		}
	}

	private static boolean isSotetsegOrbProjectileSpotanim(int sid)
	{
		return sid == SpotanimID.TOB_SOTETSEG_MAGING
			|| sid == SpotanimID.TOB_SOTETSEG_RANGING
			|| sid == SpotanimID.VFX_STANDARD_PROJECTILE_MAGIC
			|| sid == SpotanimID.VFX_STANDARD_PROJECTILE_RANGE;
	}

	private boolean isSotetsegOrbProjectileFromBoss(Projectile p)
	{
		Actor src = p.getSourceActor();
		if (src instanceof NPC && isSotetsegCombatNpcId(((NPC) src).getId()))
		{
			return true;
		}
		NPC sot = findSotetsegCombatNpc(client);
		if (sot == null)
		{
			return false;
		}
		WorldPoint boss = sot.getWorldLocation();
		int d = minChebyshevDistanceOrbToBoss(p, boss);
		return d <= SOTETSEG_ORB_SOURCE_MAX_DISTANCE;
	}

	/**
	 * Minimum Chebyshev distance from boss to projectile source or target tile (whichever is closer). Handles cases where
	 * {@link Projectile#getSourceActor()} is null, a player, or a non-Sotetseg NPC — previously we rejected those without
	 * trying proximity, and source-only distance was too small for large boss tiles.
	 */
	private static int minChebyshevDistanceOrbToBoss(Projectile p, WorldPoint boss)
	{
		int best = Integer.MAX_VALUE;
		WorldPoint from = p.getSourcePoint();
		if (from.getPlane() == boss.getPlane())
		{
			best = Math.min(best, from.distanceTo2D(boss));
		}
		WorldPoint tgt = p.getTargetPoint();
		if (tgt != null && tgt.getPlane() == boss.getPlane())
		{
			best = Math.min(best, tgt.distanceTo2D(boss));
		}
		return best;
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

		if (config.sotetsegOrbCounter() && isSotetsegCombatNpcId(id) && anim == AnimationID.TOB_SOTETSEG_SHARED_PROJECTILE)
		{
			sotetsegMagicOrbRemaining = SOTETSEG_MAGIC_ORB_START;
			sotetsegMagicProjectileDedupe.clear();
		}

		if (config.maidenAttackCountdown() && isMaidenNpc(id) && isMaidenAttackCountdownSyncAnimation(anim))
		{
			maidenAttackSyncTick = tick;
		}
		if (config.maidenAttackHullHighlight() && isMaidenNpc(id) && isMaidenAttackCountdownSyncAnimation(anim))
		{
			maidenHullHighlightUntilTick = tick + MAIDEN_ATTACK_HULL_HIGHLIGHT_TICKS;
			maidenHullHighlightAttackAnim = anim;
		}
		if (config.xarpusPoisonCountdown() && isXarpusCombatNpcId(id) && anim == AnimationID.TOB_XARPUS_ATTACK_RANGED)
		{
			xarpusPoisonSyncTick = tick;
		}
		if (isVerzikPhase2NpcId(id))
		{
			if (config.verzikPhase2AttackCountdown() && isVerzikPhase2AttackAnimation(anim))
			{
				verzikP2AttackSyncTick = tick;
			}
		}
		else if (isVerzikPhase3NpcId(id))
		{
			if (config.verzikPhase3AttackCountdown() && isVerzikPhase3AttackSyncAnimation(anim))
			{
				verzikP3AttackSyncTick = tick;
				verzikP3PreFirstAttackIdleStartTick = -1;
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
		if (config.bloatWalkCountdown() && isPestilentBloatNpcId(id))
		{
			processBloatWalkAnimation(bloatLastAnim, anim, tick);
			bloatLastAnim = anim;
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
		MenuEntry entry = event.getMenuEntry();
		NPC npc = npcForMenuEntry(client, entry);
		if (npc != null && config.nylocasPriorityTargetHighlights()
			&& TobHelperNylocas.shouldShowNylocasHighlight(role, npc.getId()))
		{
			Color menuColor = TobHelperNylocas.styleColorForNpcId(npc.getId());
			if (menuColor != null)
			{
				String target = Text.removeTags(entry.getTarget());
				entry.setTarget(ColorUtil.wrapWithColorTag(target, menuColor));
			}
		}
	}

	/**
	 * Reorders Attack on stacked wave-room Nylos: priority style to the UI "first" slot (last array index). Matches
	 * {@link Text#removeTags} on options; groups stacks by scene tile + world view. PostMenuSort applies when the full
	 * menu is not open (left-click default); {@link MenuOpened} applies when the right-click menu is open.
	 */
	private boolean reorderNylocasAttackEntries(MenuEntry[] entries, NylocasAttackRole role)
	{
		if (entries == null || entries.length < 2)
		{
			return false;
		}

		final int topIdx = entries.length - 1;

		Map<String, List<Integer>> tileToAttackIndices = new HashMap<>();
		for (int i = 0; i < entries.length; i++)
		{
			MenuEntry e = entries[i];
			if (!isNylocasAttackMenuOption(e))
			{
				continue;
			}
			NPC npc = npcForMenuEntry(client, e);
			if (npc == null)
			{
				continue;
			}
			if (!TobHelperNylocas.isWaveRoomStyledNylo(npc.getId()))
			{
				continue;
			}
			String key = nylocasAttackStackKey(e, npc);
			if (key == null)
			{
				continue;
			}
			tileToAttackIndices.computeIfAbsent(key, k -> new ArrayList<>()).add(i);
		}

		boolean changed = false;
		for (List<Integer> group : tileToAttackIndices.values())
		{
			if (group.size() < 2)
			{
				continue;
			}
			int priorityIdx = -1;
			for (int idx : group)
			{
				NPC n = npcForMenuEntry(client, entries[idx]);
				if (n != null && TobHelperNylocas.isPriorityTargetForRole(role, n.getId()))
				{
					priorityIdx = idx;
					break;
				}
			}
			if (priorityIdx < 0)
			{
				continue;
			}
			int swapTarget = group.contains(topIdx)
				? topIdx
				: group.stream().mapToInt(Integer::intValue).max().orElse(-1);
			if (swapTarget < 0 || priorityIdx == swapTarget)
			{
				continue;
			}
			swapNylocasMenuEntries(entries, priorityIdx, swapTarget);
			changed = true;
		}

		return changed;
	}

	/**
	 * Instances (e.g. ToB) often use {@link MenuAction#WORLD_ENTITY_FIRST_OPTION}…{@code FIFTH} for NPC ops, not
	 * {@link MenuAction#NPC_FIRST_OPTION}… — Hub "Hotkeyable Menu Swaps" and core MES operate on the same menu array.
	 */
	private static boolean isNpcOrWorldEntityOptionType(MenuAction t)
	{
		return t == MenuAction.NPC_FIRST_OPTION
			|| t == MenuAction.NPC_SECOND_OPTION
			|| t == MenuAction.NPC_THIRD_OPTION
			|| t == MenuAction.NPC_FOURTH_OPTION
			|| t == MenuAction.NPC_FIFTH_OPTION
			|| t == MenuAction.WORLD_ENTITY_FIRST_OPTION
			|| t == MenuAction.WORLD_ENTITY_SECOND_OPTION
			|| t == MenuAction.WORLD_ENTITY_THIRD_OPTION
			|| t == MenuAction.WORLD_ENTITY_FOURTH_OPTION
			|| t == MenuAction.WORLD_ENTITY_FIFTH_OPTION;
	}

	private static boolean isNylocasAttackMenuOption(MenuEntry e)
	{
		String opt = e.getOption();
		if (opt == null)
		{
			return false;
		}
		if (!"attack".equals(Text.removeTags(opt).trim().toLowerCase()))
		{
			return false;
		}
		return isNpcOrWorldEntityOptionType(e.getType());
	}

	/**
	 * {@link MenuEntry#getNpc()} is not always populated at {@link PostMenuSort} / {@link MenuOpened} time; fall back to
	 * {@link MenuEntry#getActor()} or NPC index ({@link MenuEntry#getIdentifier()} vs {@link NPC#getIndex()}).
	 */
	private static NPC npcForMenuEntry(Client client, MenuEntry e)
	{
		NPC npc = e.getNpc();
		if (npc != null)
		{
			return npc;
		}
		Actor actor = e.getActor();
		if (actor instanceof NPC)
		{
			return (NPC) actor;
		}
		if (!isNpcOrWorldEntityOptionType(e.getType()))
		{
			return null;
		}
		int npcIndex = e.getIdentifier();
		WorldView wv = client.getWorldView(e.getWorldViewId());
		if (wv != null)
		{
			NPC n = wv.npcs().byIndex(npcIndex);
			if (n != null)
			{
				return n;
			}
		}
		return findNpcByIndexInWorldViews(client.getTopLevelWorldView(), npcIndex);
	}

	/**
	 * NPC cache index → {@link NPC} in instanced ToB (nested {@link WorldView}s). {@link Client#getNpcs()} is top-level only.
	 */
	private static NPC findNpcByIndexInWorldViews(WorldView wv, int npcIndex)
	{
		if (wv == null)
		{
			return null;
		}
		NPC n = wv.npcs().byIndex(npcIndex);
		if (n != null)
		{
			return n;
		}
		for (WorldEntity we : wv.worldEntities())
		{
			WorldView sub = we.getWorldView();
			if (sub != null)
			{
				NPC found = findNpcByIndexInWorldViews(sub, npcIndex);
				if (found != null)
				{
					return found;
				}
			}
		}
		return null;
	}

	/** Groups Nylos on the same tile; menu world view + scene tile (instances). */
	private static String nylocasAttackStackKey(MenuEntry e, NPC npc)
	{
		LocalPoint lp = npc.getLocalLocation();
		if (lp == null)
		{
			return null;
		}
		WorldPoint wp = npc.getWorldLocation();
		int plane = wp != null ? wp.getPlane() : 0;
		return e.getWorldViewId() + ":" + plane + ":" + lp.getSceneX() + ":" + lp.getSceneY();
	}

	private static void swapNylocasMenuEntries(MenuEntry[] entries, int index1, int index2)
	{
		MenuEntry entry1 = entries[index1];
		MenuEntry entry2 = entries[index2];
		entries[index1] = entry2;
		entries[index2] = entry1;
		if (entry1.getType() == MenuAction.CC_OP_LOW_PRIORITY)
		{
			entry1.setType(MenuAction.CC_OP);
		}
		if (entry2.getType() == MenuAction.CC_OP_LOW_PRIORITY)
		{
			entry2.setType(MenuAction.CC_OP);
		}
	}

	/**
	 * Run after {@link net.runelite.client.plugins.menuentryswapper.MenuEntrySwapperPlugin} (priority 0), Hub menu plugins,
	 * and other {@link PostMenuSort} handlers so our ordering is not overwritten. Uses the same {@link Menu} array as core;
	 * also calls {@link Client#setMenuEntries} like Hub plugins so the client applies the reorder reliably.
	 */
	@Subscribe(priority = -8_000_000f)
	public void onPostMenuSort(PostMenuSort event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		NylocasAttackRole role = config.nylocasAttackRole();
		if (role == NylocasAttackRole.OFF || role == NylocasAttackRole.ALL)
		{
			return;
		}
		if (client.isMenuOpen())
		{
			return;
		}
		Menu menu = client.getMenu();
		if (menu == null)
		{
			return;
		}
		MenuEntry[] entries = menu.getMenuEntries();
		if (reorderNylocasAttackEntries(entries, role))
		{
			menu.setMenuEntries(entries);
			client.setMenuEntries(entries);
		}
	}

	@Subscribe(priority = -8_000_000f)
	public void onMenuOpened(MenuOpened event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		NylocasAttackRole role = config.nylocasAttackRole();
		if (role == NylocasAttackRole.OFF || role == NylocasAttackRole.ALL)
		{
			return;
		}
		Menu menu = client.getMenu();
		if (menu == null)
		{
			return;
		}
		MenuEntry[] entries = menu.getMenuEntries();
		if (reorderNylocasAttackEntries(entries, role))
		{
			menu.setMenuEntries(entries);
			client.setMenuEntries(entries);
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

	/**
	 * First stand after grave: {@code -2} off, {@code -1} inactive, else {@code 9} down to {@code 0} over
	 * {@link #XARPUS_POST_GRAVE_STAND_DISPLAY_TICKS} ticks after {@link AnimationID#TOB_XARPUS_FLY_UP} (start tick set in
	 * {@link #onGameTick} when the animation is first seen).
	 */
	static int getXarpusPostGraveStandCountdownDisplay()
	{
		if (pluginInstance == null || !pluginInstance.config.xarpusPostGraveStandCountdown())
		{
			return -2;
		}
		if (pluginInstance.xarpusPostGraveStandStartTick < 0)
		{
			return -1;
		}
		int elapsed = pluginInstance.client.getTickCount() - pluginInstance.xarpusPostGraveStandStartTick;
		if (elapsed < 0 || elapsed >= XARPUS_POST_GRAVE_STAND_DISPLAY_TICKS)
		{
			return -1;
		}
		return XARPUS_POST_GRAVE_STAND_DISPLAY_TICKS - 1 - elapsed;
	}

	/**
	 * Phase 3: {@code -2} off, {@code -1} hidden or expired, else {@code 7} down to {@code 0} over 8 ticks from screech or
	 * orientation change (cycle start is anchored to the next game tick so the first shown value is {@code 7}).
	 */
	static int getXarpusP3RotationCountdownDisplay()
	{
		if (pluginInstance == null || !pluginInstance.config.xarpusPhase3RotationCountdown())
		{
			return -2;
		}
		if (!pluginInstance.xarpusP3RotationActive || pluginInstance.xarpusP3RotationCycleStartTick < 0)
		{
			return -1;
		}
		int elapsed = pluginInstance.client.getTickCount() - pluginInstance.xarpusP3RotationCycleStartTick;
		if (elapsed < 0 || elapsed >= XARPUS_P3_ROTATION_CYCLE_TICKS)
		{
			return -1;
		}
		return (XARPUS_P3_ROTATION_CYCLE_TICKS - 1) - elapsed;
	}

	static int getVerzikPhase2AttackCountdownDisplay()
	{
		return attackCountdownDisplay(
			pluginInstance != null && pluginInstance.config.verzikPhase2AttackCountdown(),
			pluginInstance == null ? -1 : pluginInstance.verzikP2AttackSyncTick,
			ATTACK_CD_VERZIK_P2_TICKS);
	}

	static int getVerzikPhase3AttackCountdownDisplay()
	{
		if (pluginInstance == null || !pluginInstance.config.verzikPhase3AttackCountdown())
		{
			return -2;
		}
		NPC verzik = findVerzikPhase3Npc(pluginInstance.client);
		if (verzik == null)
		{
			return -1;
		}
		int anim = verzik.getAnimation();
		if (isVerzikPhase3SpecialPhaseAnimation(anim))
		{
			return -1;
		}
		if (pluginInstance.verzikP3PostWebIdleStartTick >= 0)
		{
			int elapsed = pluginInstance.client.getTickCount() - pluginInstance.verzikP3PostWebIdleStartTick;
			if (elapsed >= 0 && elapsed < VERZIK_P3_POST_SPECIAL_PHASE_FOLLOW_COUNTDOWN_TICKS)
			{
				return 10 - elapsed;
			}
		}
		if (pluginInstance.verzikP3AttackSyncTick >= 0)
		{
			int cycle = ATTACK_CD_VERZIK_P3_TICKS;
			if (isNpcHpPercentStrictlyBelow(verzik, 20.0))
			{
				cycle = ATTACK_CD_VERZIK_P3_ENRAGE_TICKS;
			}
			return attackCountdownDisplay(true, pluginInstance.verzikP3AttackSyncTick, cycle);
		}
		if (pluginInstance.verzikP3PreFirstAttackIdleStartTick >= 0)
		{
			int elapsed = pluginInstance.client.getTickCount() - pluginInstance.verzikP3PreFirstAttackIdleStartTick;
			if (elapsed >= 0 && elapsed < VERZIK_P3_PRE_FIRST_ATTACK_COUNTDOWN_TICKS)
			{
				return (VERZIK_P3_PRE_FIRST_ATTACK_COUNTDOWN_TICKS - 1) - elapsed;
			}
		}
		return -1;
	}

	/**
	 * Yellow / powerblast phase: {@code -2} off, {@code -1} inactive, else {@code 14} down to {@code 0} over
	 * {@link #VERZIK_P3_YELLOW_COUNTDOWN_TICKS} ticks from {@link AnimationID#VERZIK_PHASE3_ATTACK_POWERBLAST} start.
	 */
	static int getVerzikPhase3YellowCountdownDisplay()
	{
		if (pluginInstance == null || !pluginInstance.config.verzikPhase3YellowTickCounter())
		{
			return -2;
		}
		if (pluginInstance.verzikP3YellowCountdownStartTick < 0)
		{
			return -1;
		}
		int elapsed = pluginInstance.client.getTickCount() - pluginInstance.verzikP3YellowCountdownStartTick;
		if (elapsed < 0 || elapsed >= VERZIK_P3_YELLOW_COUNTDOWN_TICKS)
		{
			return -1;
		}
		return VERZIK_P3_YELLOW_COUNTDOWN_TICKS - 1 - elapsed;
	}

	/** Blood (8091) and special (8092) — both reset the 10-tick loop if the countdown drifts. */
	private static boolean isMaidenAttackCountdownSyncAnimation(int anim)
	{
		return anim == AnimationID.MAIDEN_ATTACK_BLOOD || anim == AnimationID.MAIDEN_ATTACK_SPECIAL;
	}

	private static boolean isVerzikPhase2AttackAnimation(int anim)
	{
		return anim == AnimationID.VERZIK_PHASE2_ATTACK_MAGIC
			|| anim == AnimationID.VERZIK_PHASE2_LIGHTNING_SPOT
			|| anim == AnimationID.VERZIK_PHASE2_ATTACK_MELEE;
	}

	/**
	 * Web spin (8127) or yellow phase (8126, {@link AnimationID#VERZIK_PHASE3_ATTACK_POWERBLAST}): hide the attack counter
	 * and use {@link #updateVerzikP3WebPhaseAndPostWebIdle} for the follow-up {@code 10…0} countdown.
	 */
	private static boolean isVerzikPhase3SpecialPhaseAnimation(int anim)
	{
		return anim == AnimationID.VERZIK_PHASE3_ATTACK_WEBSPIN
			|| anim == AnimationID.VERZIK_PHASE3_ATTACK_POWERBLAST;
	}

	/**
	 * Animations that sync the normal 7/5-tick phase-3 attack loop — excludes yellow phase and web (handled separately).
	 */
	private static boolean isVerzikPhase3AttackSyncAnimation(int anim)
	{
		return anim == AnimationID.VERZIK_PHASE3_ATTACK_MELEE
			|| anim == AnimationID.VERZIK_PHASE3_ATTACK_MAGIC
			|| anim == AnimationID.VERZIK_PHASE3_ATTACK_RANGED;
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

	private static boolean isMaidenAttackHullHighlightActive()
	{
		if (pluginInstance == null || pluginInstance.maidenHullHighlightUntilTick < 0)
		{
			return false;
		}
		return pluginInstance.client.getTickCount() < pluginInstance.maidenHullHighlightUntilTick;
	}

	static Color getMaidenAttackHullHighlightColor()
	{
		if (pluginInstance == null || !isMaidenAttackHullHighlightActive())
		{
			return null;
		}
		if (pluginInstance.maidenHullHighlightAttackAnim == AnimationID.MAIDEN_ATTACK_SPECIAL)
		{
			return pluginInstance.config.maidenAttackHullTornadoColor();
		}
		return pluginInstance.config.maidenAttackHullBloodColor();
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
		return findMaidenCombatNpcInWorldView(client.getTopLevelWorldView());
	}

	private static NPC findMaidenCombatNpcInWorldView(WorldView wv)
	{
		if (wv == null)
		{
			return null;
		}
		for (NPC n : wv.npcs())
		{
			if (n != null && isMaidenNpc(n.getId()))
			{
				return n;
			}
		}
		for (WorldEntity we : wv.worldEntities())
		{
			WorldView sub = we.getWorldView();
			if (sub != null)
			{
				NPC found = findMaidenCombatNpcInWorldView(sub);
				if (found != null)
				{
					return found;
				}
			}
		}
		return null;
	}

	static NPC findVerzikPhase2Npc(Client client)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return null;
		}
		for (NPC n : client.getNpcs())
		{
			if (n != null && isVerzikPhase2NpcId(n.getId()))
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

	private static boolean isVerzikPhase2NpcId(int id)
	{
		return id == VERZIK_PHASE2 || id == VERZIK_PHASE2_STORY || id == VERZIK_PHASE2_HARD;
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

	static NPC findSotetsegCombatNpc(Client client)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return null;
		}
		NPC n = findSotetsegCombatNpcInWorldView(client.getTopLevelWorldView());
		if (n != null)
		{
			return n;
		}
		Player local = client.getLocalPlayer();
		if (local != null)
		{
			WorldView wv = local.getWorldView();
			if (wv != null)
			{
				n = findSotetsegCombatNpcInWorldView(wv);
				if (n != null)
				{
					return n;
				}
			}
		}
		return null;
	}

	private static NPC findSotetsegCombatNpcInWorldView(WorldView wv)
	{
		if (wv == null)
		{
			return null;
		}
		for (NPC n : wv.npcs())
		{
			if (n != null && isSotetsegCombatNpcId(n.getId()) && !n.isDead())
			{
				return n;
			}
		}
		for (WorldEntity we : wv.worldEntities())
		{
			WorldView sub = we.getWorldView();
			if (sub != null)
			{
				NPC found = findSotetsegCombatNpcInWorldView(sub);
				if (found != null)
				{
					return found;
				}
			}
		}
		return null;
	}

	private static boolean isSotetsegCombatNpcId(int id)
	{
		return id == TOB_SOTETSEG_COMBAT || id == TOB_SOTETSEG_COMBAT_STORY || id == TOB_SOTETSEG_COMBAT_HARD;
	}

	/**
	 * Remaining magic orbs until the large shared ball: {@code -2} feature off, else {@code 0}–{@link #SOTETSEG_MAGIC_ORB_START}.
	 */
	static int getSotetsegMagicOrbCountdownDisplay()
	{
		if (pluginInstance == null || !pluginInstance.config.sotetsegOrbCounter())
		{
			return -2;
		}
		return pluginInstance.sotetsegMagicOrbRemaining;
	}

	/**
	 * True while any Xarpus encounter NPC exists in the scene (feeding, combat, cutscenes, etc.).
	 */
	static boolean isXarpusEncounterActive(Client client)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return false;
		}
		for (NPC n : client.getNpcs())
		{
			if (n != null && isXarpusEncounterNpcId(n.getId()))
			{
				return true;
			}
		}
		return false;
	}

	private static boolean isXarpusEncounterNpcId(int id)
	{
		return id == TOB_XARPUS_STATIC || id == TOB_XARPUS_FEEDING || id == TOB_XARPUS_COMBAT || id == XARPUS_DEATH
			|| id == TOB_XARPUS_STATIC_STORY || id == TOB_XARPUS_FEEDING_STORY || id == TOB_XARPUS_COMBAT_STORY || id == XARPUS_DEATH_STORY
			|| id == TOB_XARPUS_STATIC_HARD || id == TOB_XARPUS_FEEDING_HARD || id == TOB_XARPUS_COMBAT_HARD || id == XARPUS_DEATH_HARD;
	}

	/**
	 * Hides the attack counter during web spin and yellow phase; when either ends and she goes idle ({@code -1}),
	 * starts {@link #verzikP3PostWebIdleStartTick} for a {@code 10…0} countdown until the attack cycle resumes.
	 */
	private void updateVerzikP3WebPhaseAndPostWebIdle()
	{
		if (!config.verzikPhase3AttackCountdown())
		{
			return;
		}
		NPC p3 = findVerzikPhase3Npc(client);
		if (p3 == null)
		{
			verzikP3PostWebIdleStartTick = -1;
			verzikP3PreviousAnimation = -2;
			verzikP3GreenOrbProjectileDedupe.clear();
			return;
		}
		int tick = client.getTickCount();
		int cur = p3.getAnimation();
		if (isVerzikPhase3SpecialPhaseAnimation(cur))
		{
			verzikP3PostWebIdleStartTick = -1;
		}
		else if (isVerzikPhase3SpecialPhaseAnimation(verzikP3PreviousAnimation) && cur == -1)
		{
			verzikP3PostWebIdleStartTick = tick;
		}
		if (verzikP3PostWebIdleStartTick >= 0)
		{
			int elapsed = tick - verzikP3PostWebIdleStartTick;
			if (elapsed >= VERZIK_P3_POST_SPECIAL_PHASE_FOLLOW_COUNTDOWN_TICKS)
			{
				verzikP3PostWebIdleStartTick = -1;
			}
		}
		verzikP3PreviousAnimation = cur;
	}

	/**
	 * After P2 ends, phase-3 Verzik may briefly use a transform animation; once she is idle ({@code -1}) and we have not
	 * yet seen a P3 attack animation, anchor {@link #verzikP3PreFirstAttackIdleStartTick} for the 5→0 pre-first-attack
	 * countdown.
	 */
	private void updateVerzikP3PreFirstAttackIdleStart()
	{
		if (!config.verzikPhase3AttackCountdown())
		{
			return;
		}
		NPC p3 = findVerzikPhase3Npc(client);
		if (p3 == null)
		{
			verzikP3PreFirstAttackIdleStartTick = -1;
			return;
		}
		if (verzikP3AttackSyncTick >= 0)
		{
			verzikP3PreFirstAttackIdleStartTick = -1;
			return;
		}
		if (p3.getAnimation() != -1)
		{
			return;
		}
		if (verzikP3PreFirstAttackIdleStartTick < 0)
		{
			verzikP3PreFirstAttackIdleStartTick = client.getTickCount();
		}
	}

	/**
	 * On rising edge of {@link AnimationID#VERZIK_PHASE3_ATTACK_POWERBLAST}, start {@link #verzikP3YellowCountdownStartTick}
	 * (next tick = elapsed 0 → 14, matching overlay timing).
	 */
	private void updateVerzikP3YellowCountdown()
	{
		if (!config.verzikPhase3YellowTickCounter())
		{
			verzikP3YellowCountdownStartTick = -1;
			verzikP3YellowEdgePrevAnim = -2;
			return;
		}
		NPC p3 = findVerzikPhase3Npc(client);
		if (p3 == null)
		{
			verzikP3YellowCountdownStartTick = -1;
			verzikP3YellowEdgePrevAnim = -2;
			return;
		}
		int anim = p3.getAnimation();
		int tick = client.getTickCount();
		if (verzikP3YellowEdgePrevAnim != AnimationID.VERZIK_PHASE3_ATTACK_POWERBLAST
			&& anim == AnimationID.VERZIK_PHASE3_ATTACK_POWERBLAST)
		{
			verzikP3YellowCountdownStartTick = tick + 1;
		}
		verzikP3YellowEdgePrevAnim = anim;
		if (verzikP3YellowCountdownStartTick >= 0)
		{
			int elapsed = tick - verzikP3YellowCountdownStartTick;
			if (elapsed >= VERZIK_P3_YELLOW_COUNTDOWN_TICKS)
			{
				verzikP3YellowCountdownStartTick = -1;
			}
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		updateMaidenDefeatedGateForBloatRoomDetection();
		updateBloatRoomTerrainStability();
		NPC xarpusNpc = findXarpusCombatNpc(client);
		if (xarpusNpc == null)
		{
			xarpusPostGraveStandStartTick = -1;
			xarpusPostGraveStandCountdownConsumed = false;
			xarpusPostGravePrevAnim = Integer.MIN_VALUE;
			resetXarpusPhase3RotationState();
		}
		else
		{
			int xAnim = xarpusNpc.getAnimation();
			if (config.xarpusPostGraveStandCountdown() && !xarpusPostGraveStandCountdownConsumed
				&& xarpusPostGravePrevAnim != AnimationID.TOB_XARPUS_FLY_UP && xAnim == AnimationID.TOB_XARPUS_FLY_UP)
			{
				xarpusPostGraveStandStartTick = client.getTickCount();
			}
			xarpusPostGravePrevAnim = xAnim;
		}
		if (xarpusNpc != null && xarpusPostGraveStandStartTick >= 0)
		{
			int elapsed = client.getTickCount() - xarpusPostGraveStandStartTick;
			if (elapsed >= XARPUS_POST_GRAVE_STAND_DISPLAY_TICKS)
			{
				xarpusPostGraveStandStartTick = -1;
				xarpusPostGraveStandCountdownConsumed = true;
			}
		}
		if (xarpusNpc != null)
		{
			updateXarpusPhase3RotationCountdown(xarpusNpc);
		}
		if (config.bloatWalkCountdown() && !isPlayerInBloatWalkCountdownScope(client))
		{
			resetBloatWalkCountdownState();
		}
		updateVerzikP3WebPhaseAndPostWebIdle();
		updateVerzikP3PreFirstAttackIdleStart();
		updateVerzikP3YellowCountdown();

		if (config.sotetsegOrbCounter())
		{
			for (Projectile pr : client.getProjectiles())
			{
				processSotetsegOrbProjectile(pr);
			}
		}

		if (!config.maidenCrabFreezeFlash())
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

		if (shouldSuppressBloatRoomEffects() || !isBloatRoomTerrainStable())
		{
			return;
		}

		client.setSkyboxColor(config.bloatSkyboxColor().getRGB());
	}

	private void updateBloatRoomTerrainStability()
	{
		Player local = client.getLocalPlayer();
		if (local == null)
		{
			bloatRoomTerrainRawStreak = 0;
			return;
		}
		WorldView wv = client.getTopLevelWorldView();
		if (wv == null)
		{
			bloatRoomTerrainRawStreak = 0;
			return;
		}
		Scene scene = wv.getScene();
		if (scene == null)
		{
			bloatRoomTerrainRawStreak = 0;
			return;
		}
		if (shouldSuppressBloatRoomEffects())
		{
			bloatRoomTerrainRawStreak = 0;
			return;
		}
		if (playerIsNearBloatRoomTerrain(scene, local))
		{
			bloatRoomTerrainRawStreak++;
		}
		else
		{
			bloatRoomTerrainRawStreak = 0;
		}
	}

	private boolean isBloatRoomTerrainStable()
	{
		return bloatRoomTerrainRawStreak >= BLOAT_ROOM_TERRAIN_STABLE_STREAK;
	}

	/**
	 * Bloat-room visuals: off until Maiden is defeated this instance; also suppressed while instance chunks settle after load.
	 */
	private boolean shouldSuppressBloatRoomEffects()
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return true;
		}
		if (bloatTerrainSuppressUntilTick >= 0 && client.getTickCount() < bloatTerrainSuppressUntilTick)
		{
			return true;
		}
		return !maidenDefeatedAllowBloatRoomDetection;
	}

	/**
	 * Sets {@link #maidenDefeatedAllowBloatRoomDetection} from Maiden combat NPC state; resets when not in an instance.
	 */
	private void updateMaidenDefeatedGateForBloatRoomDetection()
	{
		WorldView wv = client.getTopLevelWorldView();
		Scene scene = wv != null ? wv.getScene() : null;
		if (scene == null || !scene.isInstance())
		{
			maidenDefeatedAllowBloatRoomDetection = false;
			return;
		}
		NPC maiden = findMaidenCombatNpc(client);
		if (maiden != null)
		{
			maidenDefeatedAllowBloatRoomDetection = maiden.isDead();
		}
	}

	/**
	 * True in the Bloat room: any neighbor tile maps to a Bloat template region (works with remove-floor), or nearby grate
	 * ground objects when those are still present on tiles.
	 */
	private static boolean playerIsNearBloatRoomTerrain(Scene scene, Player player)
	{
		if (!scene.isInstance())
		{
			return false;
		}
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
		if (!scene.isInstance())
		{
			return false;
		}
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
		if (scene == null || !playerFeetOnBloatArenaCombatTile(scene, local))
		{
			return false;
		}
		return pluginInstance != null && !pluginInstance.shouldSuppressBloatRoomEffects()
			&& pluginInstance.isBloatRoomTerrainStable();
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

	private void resetBloatWalkCountdownState()
	{
		bloatLastAnim = -1;
		bloatInDownAnimation = false;
		bloatDownStartTick = -1;
		bloatWalkSegmentAnchorTick = -1;
		bloatCompletedFirstWakeFromDown = false;
	}

	/** True while Bloat is alive or the player is near the Bloat room (keeps timers from resetting if checks flap). */
	private static boolean isPlayerInBloatWalkCountdownScope(Client client)
	{
		if (findPestilentBloatNpc(client) != null)
		{
			return true;
		}
		return isPlayerNearBloatRoom(client);
	}

	private void processBloatWalkAnimation(int prev, int cur, int tick)
	{
		final int sleep = AnimationID.TOB_BLOAT_SLEEP;
		if (cur == sleep && prev != sleep)
		{
			bloatInDownAnimation = true;
			bloatDownStartTick = tick;
		}
		if (prev == sleep && cur != sleep)
		{
			bloatInDownAnimation = false;
			bloatDownStartTick = -1;
			bloatWalkSegmentAnchorTick = tick;
			bloatCompletedFirstWakeFromDown = true;
		}
	}

	/**
	 * Down-phase remaining ticks while sleeping, else walk segment counter (33→0, then red 1…12). {@code null} if hidden.
	 */
	static String getBloatWalkCountdownLabel(NPC bloat)
	{
		if (pluginInstance == null || !pluginInstance.config.bloatWalkCountdown() || bloat == null)
		{
			return null;
		}
		int now = pluginInstance.client.getTickCount();
		TobHelperPlugin p = pluginInstance;
		if (bloat.getAnimation() == AnimationID.TOB_BLOAT_SLEEP && p.bloatDownStartTick >= 0)
		{
			int rem = BLOAT_DOWN_DURATION_TICKS - (now - p.bloatDownStartTick);
			return Integer.toString(Math.max(0, rem));
		}
		if (!p.bloatCompletedFirstWakeFromDown || p.bloatWalkSegmentAnchorTick < 0)
		{
			return null;
		}
		int el = now - p.bloatWalkSegmentAnchorTick;
		return bloatWalkCountdownTextFromWalkElapsed(el);
	}

	static Color getBloatWalkCountdownColor(NPC bloat)
	{
		if (pluginInstance == null || !pluginInstance.config.bloatWalkCountdown() || bloat == null)
		{
			return null;
		}
		int now = pluginInstance.client.getTickCount();
		TobHelperPlugin p = pluginInstance;
		if (bloat.getAnimation() == AnimationID.TOB_BLOAT_SLEEP && p.bloatDownStartTick >= 0)
		{
			return BLOAT_COUNTDOWN_PEACH;
		}
		if (!p.bloatCompletedFirstWakeFromDown || p.bloatWalkSegmentAnchorTick < 0)
		{
			return null;
		}
		int el = now - p.bloatWalkSegmentAnchorTick;
		if (el >= BLOAT_WALK_PRE_ZERO_TICKS)
		{
			return Color.RED;
		}
		return BLOAT_COUNTDOWN_PEACH;
	}

	private static String bloatWalkCountdownTextFromWalkElapsed(int el)
	{
		if (el < 0)
		{
			return null;
		}
		if (el <= BLOAT_WALK_PRE_ZERO_TICKS)
		{
			return Integer.toString(BLOAT_WALK_PRE_ZERO_TICKS - el);
		}
		int post = el - BLOAT_WALK_PRE_ZERO_TICKS;
		if (post <= BLOAT_WALK_POST_ZERO_COUNT_UP)
		{
			return Integer.toString(post);
		}
		return null;
	}

	static NPC findPestilentBloatNpc(Client client)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return null;
		}
		return findPestilentBloatNpcInWorldView(client.getTopLevelWorldView());
	}

	private static NPC findPestilentBloatNpcInWorldView(WorldView wv)
	{
		if (wv == null)
		{
			return null;
		}
		for (NPC n : wv.npcs())
		{
			if (n != null && isPestilentBloatNpcId(n.getId()) && !n.isDead())
			{
				return n;
			}
		}
		for (WorldEntity we : wv.worldEntities())
		{
			WorldView sub = we.getWorldView();
			if (sub != null)
			{
				NPC found = findPestilentBloatNpcInWorldView(sub);
				if (found != null)
				{
					return found;
				}
			}
		}
		return null;
	}

	private static boolean isPestilentBloatAlive(Client client)
	{
		return findPestilentBloatNpc(client) != null;
	}

	static boolean isPlayerNearBloatRoom(Client client)
	{
		return pluginInstance != null && pluginInstance.isBloatRoomTerrainStable()
			&& !pluginInstance.shouldSuppressBloatRoomEffects();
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

	private void resetXarpusPhase3RotationState()
	{
		xarpusP3RotationActive = false;
		xarpusP3RotationCycleStartTick = -1;
		xarpusP3LastOrientation = -1;
	}

	private void updateXarpusPhase3RotationCountdown(NPC xarpus)
	{
		if (!config.xarpusPhase3RotationCountdown())
		{
			return;
		}
		int tick = client.getTickCount();
		if (!xarpusP3RotationActive)
		{
			String oh = xarpus.getOverheadText();
			if (oh != null && isXarpusScreechOverhead(oh))
			{
				xarpusP3RotationActive = true;
				// Next tick = elapsed 0 → 7 (overlay often runs after GameTick; anchoring to tick+1 avoids skipping 7).
				xarpusP3RotationCycleStartTick = tick + 1;
				xarpusP3LastOrientation = xarpus.getOrientation();
			}
			return;
		}
		int o = xarpus.getOrientation();
		if (xarpusP3LastOrientation != -1 && o != xarpusP3LastOrientation)
		{
			xarpusP3RotationCycleStartTick = tick + 1;
		}
		xarpusP3LastOrientation = o;
	}

	private static boolean isXarpusScreechOverhead(String raw)
	{
		if (raw == null || raw.isEmpty())
		{
			return false;
		}
		return Text.removeTags(raw).toLowerCase().contains("scree");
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
