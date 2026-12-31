package ir.pawbis.client.module;

import ir.pawbis.client.modules.chat.ChatBackgroundModule;
import ir.pawbis.client.modules.chat.ChatFilterModule;
import ir.pawbis.client.modules.chat.ChatTimestampsModule;
import ir.pawbis.client.modules.chat.CompactChatModule;
import ir.pawbis.client.modules.chat.CopyChatModule;
import ir.pawbis.client.modules.hud.ArrowCounterModule;
import ir.pawbis.client.modules.hud.BossBarModule;
import ir.pawbis.client.modules.hud.CoinsCounterModule;
import ir.pawbis.client.modules.hud.FriendsOnlineModule;
import ir.pawbis.client.modules.hud.LightLevelModule;
import ir.pawbis.client.modules.hud.NowPlayingModule;
import ir.pawbis.client.modules.hud.ServerTpsModule;
import ir.pawbis.client.modules.hud.SessionOverviewModule;
import ir.pawbis.client.modules.hud.ScoreboardModule;
import ir.pawbis.client.modules.hud.TabListModule;
import ir.pawbis.client.modules.inventory.InventorySearchModule;
import ir.pawbis.client.modules.inventory.ItemDurabilityModule;
import ir.pawbis.client.modules.inventory.ShulkerPreviewModule;
import ir.pawbis.client.modules.visual.ClearWaterModule;
import ir.pawbis.client.modules.visual.GlintColorModule;
import ir.pawbis.client.modules.visual.HitColorModule;
import ir.pawbis.client.modules.visual.HitboxesModule;
import ir.pawbis.client.modules.visual.LowFireModule;
import ir.pawbis.client.modules.visual.MotionBlurModule;
import ir.pawbis.client.modules.visual.ParticlesModule;
import ir.pawbis.client.modules.visual.TimeWeatherModule;
import ir.pawbis.client.modules.world.CopyCoordsModule;
import ir.pawbis.client.modules.world.MinimapModule;
import ir.pawbis.client.modules.world.WaypointsModule;
import ir.pawbis.client.modules.world.WorldMapModule;
import ir.pawbis.client.modules.social.FriendsModule;
import ir.pawbis.client.modules.AutoGGModule;
import ir.pawbis.client.modules.CustomFontModule;
import ir.pawbis.client.modules.EntityShadowsModule;
import ir.pawbis.client.modules.HealthIndicatorModule;
import ir.pawbis.client.modules.HitIndicatorModule;
import ir.pawbis.client.modules.HitSoundModule;
import ir.pawbis.client.modules.ScreenShakeModule;
import ir.pawbis.client.modules.SensitivityProfilesModule;
import ir.pawbis.client.modules.SmoothCameraModule;
import ir.pawbis.client.modules.hud.AttackCooldownModule;
import ir.pawbis.client.modules.hud.BiomeModule;
import ir.pawbis.client.modules.hud.ChunkModule;
import ir.pawbis.client.modules.hud.CooldownsModule;
import ir.pawbis.client.modules.hud.DeathCounterModule;
import ir.pawbis.client.modules.hud.DirectionModule;
import ir.pawbis.client.modules.hud.DurabilityWarningModule;
import ir.pawbis.client.modules.hud.EntityCounterModule;
import ir.pawbis.client.modules.hud.HealthModule;
import ir.pawbis.client.modules.hud.HeldItemModule;
import ir.pawbis.client.modules.hud.KillCounterModule;
import ir.pawbis.client.modules.hud.PackDisplayModule;
import ir.pawbis.client.modules.hud.SaturationModule;
import ir.pawbis.client.modules.hud.TotemCounterModule;
import ir.pawbis.client.modules.perf.CpuModule;
import ir.pawbis.client.modules.perf.FpsLimiterModule;
import ir.pawbis.client.modules.perf.FrameTimeModule;
import ir.pawbis.client.modules.perf.HideFarEntitiesModule;
import ir.pawbis.client.modules.perf.XpBottleOptimizerModule;
import ir.pawbis.client.modules.perf.StutterMonitorModule;
import ir.pawbis.client.modules.social.DiscordStatusModule;
import ir.pawbis.client.modules.social.MentionAlertsModule;
import ir.pawbis.client.modules.world.DeathWaypointModule;
import ir.pawbis.client.modules.world.DistanceModule;
import ir.pawbis.client.modules.world.JourneyModule;
import ir.pawbis.client.modules.world.WorldBorderModule;
import ir.pawbis.client.modules.ClientSettingsModule;
import ir.pawbis.client.modules.CustomCrosshairModule;
import ir.pawbis.client.modules.FreelookModule;
import ir.pawbis.client.modules.FullbrightModule;
import ir.pawbis.client.modules.HudTweaksModule;
import ir.pawbis.client.modules.NoHurtCamModule;
import ir.pawbis.client.modules.ZoomModule;
import ir.pawbis.client.modules.hud.ArmorStatusModule;
import ir.pawbis.client.modules.hud.ClockModule;
import ir.pawbis.client.modules.hud.ComboCounterModule;
import ir.pawbis.client.modules.hud.CompassModule;
import ir.pawbis.client.modules.hud.CoordinatesModule;
import ir.pawbis.client.modules.hud.CpsModule;
import ir.pawbis.client.modules.hud.FpsModule;
import ir.pawbis.client.modules.hud.ItemCounterModule;
import ir.pawbis.client.modules.hud.KeystrokesModule;
import ir.pawbis.client.modules.hud.LowHealthWarningModule;
import ir.pawbis.client.modules.hud.MemoryModule;
import ir.pawbis.client.modules.hud.PingModule;
import ir.pawbis.client.modules.hud.PotionEffectsModule;
import ir.pawbis.client.modules.hud.ReachDisplayModule;
import ir.pawbis.client.modules.hud.ServerAddressModule;
import ir.pawbis.client.modules.hud.SessionTimeModule;
import ir.pawbis.client.modules.hud.SpeedModule;
import ir.pawbis.client.modules.hud.ToggleSprintModule;
import ir.pawbis.client.modules.hud.WatermarkModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Holds every module. Frequently used ones have direct fields for the mixins and renderer. */
public final class ModuleManager {
	private final List<Module> modules = new ArrayList<Module>();
	private final List<HudModule> hud = new ArrayList<HudModule>();

	public final ClientSettingsModule client = add(new ClientSettingsModule());
	public final ZoomModule zoom = add(new ZoomModule());
	public final FreelookModule freelook = add(new FreelookModule());
	public final FullbrightModule fullbright = add(new FullbrightModule());
	public final CustomCrosshairModule crosshair = add(new CustomCrosshairModule());
	public final HudTweaksModule hudTweaks = add(new HudTweaksModule());
	public final AutoGGModule autoGG = add(new AutoGGModule());
	public final LowHealthWarningModule lowHealth = add(new LowHealthWarningModule());
	public final NoHurtCamModule noHurtCam = add(new NoHurtCamModule());
	public final CustomFontModule customFont;
	// chat
	public final ChatTimestampsModule chatTimestamps;
	public final ChatFilterModule chatFilter;
	public final CopyChatModule copyChat;
	public final ChatBackgroundModule chatBackground;
	public final CompactChatModule compactChat;
	// visuals
	public final LowFireModule lowFire;
	public final ClearWaterModule clearWater;
	public final MotionBlurModule motionBlur;
	public final TimeWeatherModule timeWeather;
	public final ParticlesModule particles;
	public final HitColorModule hitColor;
	public final GlintColorModule glintColor;
	public final HitboxesModule hitboxes;
	public final ir.pawbis.client.cosmetics.PawbisCosmeticsModule cosmetics;
	public final HideFarEntitiesModule hideFarEntities;
	public final XpBottleOptimizerModule xpBottles;
	public final HealthIndicatorModule healthIndicator;
	// inventory
	public final ItemDurabilityModule itemDurability;
	public final ShulkerPreviewModule shulkerPreview;
	public final InventorySearchModule inventorySearch;
	// HUD replacements
	public final ScoreboardModule scoreboard;
	public final BossBarModule bossBar;
	public final TabListModule tabList;
	// world
	public final WaypointsModule waypoints;
	public final WorldMapModule worldMap;
	public final FriendsModule friendsPanel;
	public final CopyCoordsModule copyCoords;
	public final MinimapModule minimap;

	public ModuleManager() {
		add(new WatermarkModule());
		add(new FpsModule());
		add(new CpsModule());
		add(new PingModule());
		add(new KeystrokesModule());
		add(new ArmorStatusModule());
		add(new PotionEffectsModule());
		add(new ToggleSprintModule());
		add(new CoordinatesModule());
		add(new CompassModule());
		add(new ClockModule());
		add(new ServerAddressModule());
		add(new SpeedModule());
		add(new ReachDisplayModule());
		add(new ComboCounterModule());
		add(new ItemCounterModule());
		add(new SessionTimeModule());
		add(new MemoryModule());
		// HUD & information
		add(new BiomeModule());
		add(new DirectionModule());
		add(new ChunkModule());
		add(new EntityCounterModule());
		add(new HeldItemModule());
		add(new HealthModule());
		add(new SaturationModule());
		add(new DurabilityWarningModule());
		add(new PackDisplayModule());
		scoreboard = add(new ScoreboardModule());
		bossBar = add(new BossBarModule());
		tabList = add(new TabListModule());
		add(new SessionOverviewModule());
		add(new FriendsOnlineModule());
		add(new CoinsCounterModule());
		add(new ArrowCounterModule());
		add(new LightLevelModule());
		add(new ServerTpsModule());
		add(new NowPlayingModule());
		// visual
		add(new SmoothCameraModule());
		add(new EntityShadowsModule());
		lowFire = add(new LowFireModule());
		clearWater = add(new ClearWaterModule());
		motionBlur = add(new MotionBlurModule());
		timeWeather = add(new TimeWeatherModule());
		particles = add(new ParticlesModule());
		hitColor = add(new HitColorModule());
		glintColor = add(new GlintColorModule());
		hitboxes = add(new HitboxesModule());
		cosmetics = add(new ir.pawbis.client.cosmetics.PawbisCosmeticsModule());
		// combat
		add(new HitIndicatorModule());
		healthIndicator = add(new HealthIndicatorModule());
		add(new HitSoundModule());
		add(new AttackCooldownModule());
		add(new CooldownsModule());
		add(new TotemCounterModule());
		add(new KillCounterModule());
		add(new DeathCounterModule());
		// world
		add(new DeathWaypointModule());
		add(new JourneyModule());
		add(new WorldBorderModule());
		add(new DistanceModule());
		waypoints = add(new WaypointsModule());
		worldMap = add(new WorldMapModule());
		friendsPanel = add(new FriendsModule());
		copyCoords = add(new CopyCoordsModule());
		minimap = add(new MinimapModule());
		// social
		add(new MentionAlertsModule());
		add(new DiscordStatusModule());
		chatTimestamps = add(new ChatTimestampsModule());
		chatFilter = add(new ChatFilterModule());
		copyChat = add(new CopyChatModule());
		chatBackground = add(new ChatBackgroundModule());
		compactChat = add(new CompactChatModule());
		// inventory
		itemDurability = add(new ItemDurabilityModule());
		shulkerPreview = add(new ShulkerPreviewModule());
		inventorySearch = add(new InventorySearchModule());
		// performance
		add(new FpsLimiterModule());
		add(new FrameTimeModule());
		add(new CpuModule());
		add(new StutterMonitorModule());
		hideFarEntities = add(new HideFarEntitiesModule());
		xpBottles = add(new XpBottleOptimizerModule());
		// accessibility
		add(new ScreenShakeModule());
		add(new SensitivityProfilesModule());
		// customization
		customFont = add(new CustomFontModule());
	}

	private <M extends Module> M add(M module) {
		modules.add(module);
		if (module instanceof HudModule) hud.add((HudModule) module);
		return module;
	}

	public List<Module> all() {
		return Collections.unmodifiableList(modules);
	}

	public List<HudModule> hud() {
		return Collections.unmodifiableList(hud);
	}

	public Module byId(String id) {
		for (Module m : modules) if (m.id().equals(id)) return m;
		return null;
	}
}
