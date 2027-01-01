package dev.aetheris.mc189.features;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.sky.CustomSky;
import dev.aetheris.module.GuiScaleModule;
import dev.aetheris.module.StatusBarsModule;
import dev.aetheris.module.ToggleSneakModule;
import dev.aetheris.module.ViewBobbingModule;
import net.minecraft.client.Minecraft;

public final class Features {
   public static final Nametags NAMETAGS = new Nametags();
   public static final BlockOverlay BLOCK_OVERLAY = new BlockOverlay();
   public static final NickHider NICK_HIDER = new NickHider();
   public static final CustomSky SKY = new CustomSky();
   public static final Zoom ZOOM = new Zoom();
   public static final ViewBobbingModule VIEW_BOBBING = new ViewBobbingModule();
   public static final LowFire LOW_FIRE = new LowFire();
   public static final ClearGlass CLEAR_GLASS = new ClearGlass();
   public static final Hitboxes HITBOXES = new Hitboxes();
   public static final Chat CHAT = new Chat();
   public static final Scoreboard SCOREBOARD = new Scoreboard();
   public static final Titles TITLES = new Titles();
   public static final TabList TAB_LIST = new TabList();
   public static final Ambience AMBIENCE = new Ambience();
   public static final BossBar BOSS_BAR = new BossBar();
   public static final HitColor HIT_COLOR = new HitColor();
   public static final ItemSize ITEM_SIZE = new ItemSize();
   public static final CustomGlint CUSTOM_GLINT = new CustomGlint();
   public static final ItemPhysics ITEM_PHYSICS = new ItemPhysics();
   public static final ChunkBorders CHUNK_BORDERS = new ChunkBorders();
   public static final LightLevels LIGHT_LEVELS = new LightLevels();
   public static final AutoGG AUTO_GG = new AutoGG();
   public static final GameStats GAME_STATS = new GameStats();
   public static final UserLogo USER_LOGO = new UserLogo();
   public static final Waypoints WAYPOINTS = new Waypoints();
   public static final MotionBlur MOTION_BLUR = new MotionBlur();
   public static final Tooltips TOOLTIPS = new Tooltips();
   public static final Perspective PERSPECTIVE = new Perspective();
   public static final FreeLook FREE_LOOK = new FreeLook();
   public static final PlaceWhileMining PLACE_WHILE_MINING = new PlaceWhileMining();
   public static final HitParticles HIT_PARTICLES = new HitParticles();
   public static final Sounds SOUNDS = new Sounds();
   public static final QuickCommands QUICK_COMMANDS = new QuickCommands();
   public static final LowHealth LOW_HEALTH = new LowHealth();
   public static final HitSound HIT_SOUND = new HitSound();
   public static final VoidSound VOID_SOUND = new VoidSound();
   public static final SlotLock SLOT_LOCK = new SlotLock();
   public static final ShopClicks SHOP_CLICKS = new ShopClicks();
   public static final ContainerSearch CONTAINER_SEARCH = new ContainerSearch();
   public static final HungerBar HUNGER_BAR = new HungerBar();
   public static final StatusBarsModule STATUS_BARS = new StatusBarsModule();
   public static final Skins3D SKINS_3D = new Skins3D();
   public static final LocalCape CAPE = new LocalCape();
   public static final KillEffect KILL_EFFECT = new KillEffect();
   public static final DynamicLights DYNAMIC_LIGHTS = new DynamicLights();
   public static final ToggleSneakModule TOGGLE_SNEAK = new ToggleSneakModule();
   public static final GuiScaleModule GUI_SCALE = new GuiScaleModule(new Features.GameWindow());
   public static final ServerSwitch SERVER_SWITCH = new ServerSwitch();

   private Features() {
   }

   public static void register(AetherisCore core) {
      core.modules.register(NAMETAGS);
      core.modules.register(USER_LOGO);
      core.modules.register(BLOCK_OVERLAY);
      core.modules.register(NICK_HIDER);
      core.modules.register(SKY);
      core.modules.register(ZOOM);
      core.modules.register(VIEW_BOBBING);
      core.modules.register(LOW_FIRE);
      core.modules.register(CLEAR_GLASS);
      core.modules.register(HITBOXES);
      core.modules.register(CHAT);
      core.modules.register(SCOREBOARD);
      core.modules.register(TITLES);
      core.modules.register(TAB_LIST);
      core.modules.register(AMBIENCE);
      core.modules.register(BOSS_BAR);
      core.modules.register(HIT_COLOR);
      core.modules.register(ITEM_SIZE);
      core.modules.register(GUI_SCALE);
      core.modules.register(CUSTOM_GLINT);
      core.modules.register(ITEM_PHYSICS);
      core.modules.register(CHUNK_BORDERS);
      core.modules.register(LIGHT_LEVELS);
      core.modules.register(AUTO_GG);
      core.modules.register(GAME_STATS);
      core.modules.register(WAYPOINTS);
      core.modules.register(MOTION_BLUR);
      RecordingSettings.moduleInVideos = true;
      core.modules.register(TOOLTIPS);
      core.modules.register(PERSPECTIVE);
      core.modules.register(FREE_LOOK);
      core.modules.register(HIT_PARTICLES);
      core.modules.register(SOUNDS);
      core.modules.register(QUICK_COMMANDS);
      core.modules.register(LOW_HEALTH);
      core.modules.register(HIT_SOUND);
      core.modules.register(VOID_SOUND);
      core.modules.register(TOGGLE_SNEAK);
      core.modules.register(PLACE_WHILE_MINING);
      core.modules.register(SLOT_LOCK);
      core.modules.register(SHOP_CLICKS);
      core.modules.register(CONTAINER_SEARCH);
      core.modules.register(HUNGER_BAR);
      core.modules.register(STATUS_BARS);
      core.modules.register(SKINS_3D);
      core.modules.register(CAPE);
      core.modules.register(KILL_EFFECT);
      core.modules.register(DYNAMIC_LIGHTS);
   }

   public static void tick(Minecraft mc) {
      SERVER_SWITCH.tick(mc);
      Reconnect.tick(mc);
      HITBOXES.tick(mc);
      HIT_COLOR.tick();
      CLEAR_GLASS.tick(mc);
      CUSTOM_GLINT.tick();
      LOW_HEALTH.tick(mc);
      VOID_SOUND.tick(mc);
      AUTO_GG.tick(mc);
      GAME_STATS.tick(mc);
      USER_LOGO.tick(mc);
      WAYPOINTS.tick(mc);
      LIGHT_LEVELS.tick(mc);
      PERSPECTIVE.tick(mc);
      PLACE_WHILE_MINING.tick();
      CHAT.tick(mc);
      SKINS_3D.tick(mc);
      KILL_EFFECT.tick(mc);
      DYNAMIC_LIGHTS.tick(mc);
   }

   private static final class GameWindow implements GuiScaleModule.Window {
      @Override
      public int width() {
         return Minecraft.m_20213497().f_31800787;
      }

      @Override
      public int height() {
         return Minecraft.m_20213497().f_74192110;
      }

      @Override
      public int guiScale() {
         return Minecraft.m_20213497().f_58088711.f_16434998;
      }

      @Override
      public boolean unicode() {
         return Minecraft.m_20213497().m_51603172();
      }
   }
}
