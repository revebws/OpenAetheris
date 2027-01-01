package dev.aetheris.mc189.uitest;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.mojang.authlib.GameProfile;
import com.sun.nio.file.ExtendedOpenOption;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.Module;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.core.RendererChoice;
import dev.aetheris.core.StoredFile;
import dev.aetheris.core.VideoSettings;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudElement;
import dev.aetheris.hud.HudFaults;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.account.AccountManager;
import dev.aetheris.mc189.account.LauncherLink;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.HurtTestScene;
import dev.aetheris.mc189.arc.RendererStatus;
import dev.aetheris.mc189.arc.TextureMirror;
import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.diag.LightCost;
import dev.aetheris.mc189.features.Ambience;
import dev.aetheris.mc189.features.AutoGG;
import dev.aetheris.mc189.features.BlockOverlay;
import dev.aetheris.mc189.features.BossBar;
import dev.aetheris.mc189.features.Chat;
import dev.aetheris.mc189.features.ChunkBorders;
import dev.aetheris.mc189.features.CustomGlint;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.HitColor;
import dev.aetheris.mc189.features.ItemPhysics;
import dev.aetheris.mc189.features.ItemSize;
import dev.aetheris.mc189.features.LowFire;
import dev.aetheris.mc189.features.Nametags;
import dev.aetheris.mc189.features.NickHider;
import dev.aetheris.mc189.features.QuickCommands;
import dev.aetheris.mc189.features.WaypointStore;
import dev.aetheris.mc189.features.Waypoints;
import dev.aetheris.mc189.features.Zoom;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.Backdrop;
import dev.aetheris.mc189.gui.CornerMark;
import dev.aetheris.mc189.gui.HudEditorScreen;
import dev.aetheris.mc189.gui.MainMenuAccounts;
import dev.aetheris.mc189.gui.OptionsScreen;
import dev.aetheris.mc189.gui.PackMakerScreen;
import dev.aetheris.mc189.gui.PacksScreen;
import dev.aetheris.mc189.gui.Panorama;
import dev.aetheris.mc189.gui.PauseScreen;
import dev.aetheris.mc189.gui.RendererButton;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.gui.ScaledScreen;
import dev.aetheris.mc189.gui.ServersScreen;
import dev.aetheris.mc189.gui.ServersScreenTest;
import dev.aetheris.mc189.gui.ShadersScreen;
import dev.aetheris.mc189.gui.SkinScreen;
import dev.aetheris.mc189.gui.TitleScreen;
import dev.aetheris.mc189.gui.VanillaOptions;
import dev.aetheris.mc189.gui.VideoOptionEntries;
import dev.aetheris.mc189.gui.VideoSectionScreen;
import dev.aetheris.mc189.gui.Widgets;
import dev.aetheris.mc189.gui.WorldsScreen;
import dev.aetheris.mc189.input.FullbrightKey;
import dev.aetheris.mc189.input.MenuKey;
import dev.aetheris.mc189.input.SprintToggle;
import dev.aetheris.mc189.mixin.EntityRendererAccessor;
import dev.aetheris.mc189.mixin.GameOptionAccessor;
import dev.aetheris.mc189.mixin.GameSettingsFileAccessor;
import dev.aetheris.mc189.mixin.GuiContainerAccessor;
import dev.aetheris.mc189.mixin.GuiControlsAccessor;
import dev.aetheris.mc189.mixin.GuiKeyBindingListAccessor;
import dev.aetheris.mc189.mixin.GuiNewChatAccessor;
import dev.aetheris.mc189.mixin.GuiOptionsRowListAccessor;
import dev.aetheris.mc189.mixin.GuiOptionsRowRowAccessor;
import dev.aetheris.mc189.mixin.GuiScreenAccessor;
import dev.aetheris.mc189.mixin.KeyEntryAccessor;
import dev.aetheris.mc189.mixin.MinecraftAccessor;
import dev.aetheris.mc189.mixin.TextureAtlasSpriteAccessor;
import dev.aetheris.mc189.packs.PackMaker;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.chunk.ChunkFill;
import dev.aetheris.mc189.perf.cull.CullFlag;
import dev.aetheris.mc189.perf.light.LightSearches;
import dev.aetheris.mc189.perf.particle.DeadParticles;
import dev.aetheris.mc189.perf.particle.ParticleAir;
import dev.aetheris.mc189.perf.particle.ParticleCollide;
import dev.aetheris.mc189.perf.particle.ParticleList;
import dev.aetheris.mc189.perf.particle.ParticlePack;
import dev.aetheris.mc189.perf.particle.ParticlePlayers;
import dev.aetheris.mc189.perf.present.PresentDefer;
import dev.aetheris.mc189.perf.text.SignTextCache;
import dev.aetheris.mc189.perf.walk.TerrainWalk;
import dev.aetheris.mc189.render.CloudFog;
import dev.aetheris.mc189.render.Fullbright;
import dev.aetheris.mc189.render.HurtTint;
import dev.aetheris.mc189.render.PostEffects;
import dev.aetheris.mc189.render.RenderScale;
import dev.aetheris.mc189.render.WorldBlur;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.mc189.screenshot.Screenshots;
import dev.aetheris.mc189.settings.ClientLimits;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.mc189.sky.CustomSky;
import dev.aetheris.mc189.video.Antialiasing;
import dev.aetheris.mc189.video.BorderlessWindow;
import dev.aetheris.mc189.video.MipmapFilter;
import dev.aetheris.mc189.video.ParticleFilter;
import dev.aetheris.module.AnimationsModule;
import dev.aetheris.module.FpsCounterModule;
import dev.aetheris.module.FullbrightModule;
import dev.aetheris.module.PingCounterModule;
import dev.aetheris.module.ToggleSprintModule;
import dev.aetheris.render.blur.BlurStyle;
import dev.aetheris.replay.ExportBlur;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingStore;
import io.netty.buffer.Unpooled;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Field;
import java.nio.IntBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_02398648;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_06007608;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_11164199;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_13860305;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_21461336;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_22967193;
import net.minecraft.unmapped.C_23234924;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_27321163;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_36550219;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_39943829;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42672517;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_43588014;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_46155730;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_51413985;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_53551716;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_55401126;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_57526564;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_63482794;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_66554568;
import net.minecraft.unmapped.C_66561723;
import net.minecraft.unmapped.C_67645866;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_70668269;
import net.minecraft.unmapped.C_70699216;
import net.minecraft.unmapped.C_70759607;
import net.minecraft.unmapped.C_71122779;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_74688326;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_80955943;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_84978437;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87105418;
import net.minecraft.unmapped.C_87542771;
import net.minecraft.unmapped.C_87604186;
import net.minecraft.unmapped.C_87711245;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_90932323;
import net.minecraft.unmapped.C_92766678;
import net.minecraft.unmapped.C_93010634;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_94760802;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_02398648.C_53553981;
import net.minecraft.unmapped.C_06007608.C_36868821;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.minecraft.unmapped.C_36550219.C_66337664;
import net.minecraft.unmapped.C_39943829.C_51567898;
import net.minecraft.unmapped.C_63482794.C_03200280;
import net.minecraft.unmapped.C_66564777.C_21697872;
import net.minecraft.unmapped.C_70759607.C_20916865;
import net.minecraft.unmapped.C_76792751.C_92207510;
import net.minecraft.unmapped.C_90932323.C_14718929;
import org.apache.commons.lang3.ArrayUtils;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;

public final class UiTestController {
   static final String WORLD = "aetheris-uitest";
   private final Minecraft mc;
   final AetherisCore core;
   private final JsonObject animationsBefore = new JsonObject();
   private final boolean debugInfoBefore;
   private final int perspectiveBefore;
   private final File outFile;
   final List<UiTestController.Step> steps = new ArrayList<>();
   private final List<UiTestController.Result> results = new ArrayList<>();
   private volatile UiTestController.State state = UiTestController.State.WAIT_TITLE;
   private int ticksInState;
   private int tickCounter;
   private final long startNanos = System.nanoTime();
   private static final long SECONDS = Long.getLong("aetheris.uitest.seconds", 900L);
   private final Groups groups = new Groups(System.getProperty("aetheris.uitest.only", ""));
   private static final long GROUP_SECONDS = Long.getLong("aetheris.uitest.group.seconds", 330L);
   private static final long WORLD_SECONDS = 120L;
   private static final long HANG_SECONDS = 120L;
   private long groupStart = System.nanoTime();
   int stepIndex;
   private int waitFrames;
   private int[] pointer;
   private C_85740840 pointerScreen;
   private long pointerLost;
   private final Map<String, Integer> pointerMoves = new TreeMap<>();
   private int waitTicks;
   private long waitUntilNanos;
   private long saveUntilNanos;
   private String pendingShot;
   private int shotDelay;
   private long shotNotBefore;
   long frameCounter;
   long longestFrame;
   private volatile long lastFrame = System.nanoTime();
   private int initialW;
   private int initialH;
   private int savedKey;
   private float fovControl;
   private int fogSkippedBefore;
   private float dragStartLeft;
   private float dragStartTop;
   private float savedScale;
   private float savedOffX;
   private float savedOffY;
   private Anchor savedAnchor;
   private int opensBefore;
   private int videoEntryY;
   private int savedSprintKey = Integer.MIN_VALUE;
   private int savedForwardKey = Integer.MIN_VALUE;
   private byte[] optionsBefore;
   Runnable tickAction;
   Runnable atFinish;
   private long drawsBefore;
   private String textBefore;
   private int lightDark0;
   private int lightSky15;
   private long lightFills;
   private long glCallsBefore;
   private float gammaBefore;
   private String gammaLineBefore;
   private File debugScreenshot;
   long deadline;
   private long waitStart;
   private boolean joined;
   private String leftoverPack = System.getProperty("aetheris.uitest.leftover");
   private boolean leftoverShot;
   private boolean inStep;
   private int recSavedLimit;
   private long recTurnStart;
   private long recTurnFrames;
   private long recTurnNanos;
   private int recChatEnd;
   private ClosingChecks closing;
   private ExportJob recJob;
   private static final String TEST_PROFILE = "uitest profile";
   private SeekableByteChannel holdingProfile;
   private long longestSave;
   private boolean crosshairBefore;
   private static final String ODD_PROFILE = "uitest [odd]";
   private static final String CLEAN_PROFILE = "uitest odd";
   private static final String FOREIGN_PROFILE = "uitest foreign";
   private final String foreignCommand = "hidden " + System.currentTimeMillis();
   private int commandsBefore;
   private C_30593188 sidebar;
   private boolean hitboxesOn;
   private int zoomSlot;
   private boolean leavesFastSolid;
   private int animWater0;
   private int animLava0;
   private C_15815210[] airBefore;
   private C_32594356 airAt;
   private C_47540058 packProbe;
   private float yawBefore;
   private C_32594356 poolFrom;
   private C_32594356 poolTo;
   private float pitchBefore;
   private List<C_53553981> packsBefore;
   private File skyPack;
   private int screenshotsBefore;
   private List<C_06774341> physicsItems = new ArrayList<>();
   private File postShot;
   private C_57526564 difficultyBefore;
   private static final double MOBS_AWAY = 64.0;
   private int savedRenderDistance;
   private long msaaWorlds;
   private long msaaSwitches;
   private BufferedImage fullScaleShot;
   private int windowedWidth;
   private int windowedHeight;
   private C_87604186 sessionBefore;
   private File testSkin;
   private double[] skyBelowFrom;
   private int skyBelowRd;
   private File skyBelowFile;
   private File animShot17;
   private File animShotVanilla;
   private File packSrc1;
   private File packSrc2;
   private File packOut;
   private PackMakerScreen packMaker;
   private Recording recTest;
   private C_32594356 recBlock;
   private C_32594356 bufBase;
   private Recording bufClip;
   private final int[] sideKeysBefore = new int[2];
   private final C_88708284[] sideStacksBefore = new C_88708284[2];
   private C_12356698 sideTarget;
   private int sideItemBefore;
   private final Set<File> bufBefore = new HashSet<>();
   private long recInvAt;
   private long recMenuAt;
   private long recPostFrames;
   private String recOpenError;
   private boolean recOpened;
   private BlockRegion recMpMid;
   private BlockRegion recMpEnd;
   private long recMpMidNanos;
   private C_32594356 recMpBase;
   private Recording recMp;
   private int wrapSavedRd;
   private long recWrapWestNanos;
   private long recWrapEastNanos;
   private long recMpEndNanos;
   private int terrainPhase;
   private long terrainDeadline;
   private TerrainCheck.Result terrainKept;
   private String terrainKeptWalks;
   private boolean terrainWalkPending;
   private int savedFramerate;
   private int videoScrollUp;
   private long vsyncPresents0;
   private long vsyncFrames0;

   private UiTestController(Minecraft mc) {
      this.mc = mc;
      this.core = AetherisClient.core();
      this.core.animations.save(this.animationsBefore);
      this.debugInfoBefore = mc.f_58088711.f_63869242;
      this.perspectiveBefore = mc.f_58088711.f_33865429;
      this.outFile = new File(mc.f_25803373, "aetheris/uitest.json");
      AetherisScreen.remembers = false;
      this.groups.begin();
      this.buildSteps();
      AloneChecks.keep(this);
      if (ClosingChecks.ON) {
         this.closing = new ClosingChecks(this, this.outFile);
         this.closing.build();
      }

      if (this.groups.several()) {
         this.writeReport();
         this.watch();
      }
   }

   public static boolean requested() {
      return Boolean.getBoolean("aetheris.uitest");
   }

   public static UiTestController createIfRequested(Minecraft mc) {
      if (!requested()) {
         return null;
      } else {
         AetherisClient.LOGGER.info("[uitest] UI self-test enabled");
         return new UiTestController(mc);
      }
   }

   public void onTick() {
      this.tickCounter++;
      if (this.waitTicks > 0) {
         this.waitTicks--;
      }

      if (this.state != UiTestController.State.DONE) {
         this.ticksInState++;
         if (this.ticksInState % 20 == 0 && this.mc.f_62768796 != null) {
            this.mc.f_62768796.m_82000274();
         }

         if ((System.nanoTime() - this.startNanos) / 1000000000L > SECONDS) {
            this.check("test finished in time", false, "timed out in state " + this.state + " step " + this.stepIndex);
            this.finish();
         } else if (!this.groupLate()) {
            if (this.state == UiTestController.State.RUNNING && this.tickAction != null) {
               Runnable r = this.tickAction;
               this.tickAction = null;

               try {
                  r.run();
               } catch (RuntimeException var4) {
                  AetherisClient.LOGGER.error("[uitest] a change of world threw", var4);
                  this.check("a change of world ran without exception", false, var4.toString());
               }
            }

            switch (this.state) {
               case WAIT_TITLE:
                  if (this.leftoverPack != null) {
                     this.leftoverPackStep();
                  } else if (this.mc.f_70816363 instanceof C_95462098 && this.ticksInState >= 20) {
                     String fallback = RendererStatus.whyNot();
                     if (fallback != null && System.getProperty("aetheris.renderer.failtest") == null) {
                        this.check("the game runs on the renderer it was asked for", false, fallback);
                        this.finish();
                        return;
                     }

                     this.mc.f_58088711.f_16434998 = 0;
                     this.mc.f_58088711.f_30564865 = false;
                     this.mc.f_58088711.f_06955029 = false;
                     this.mc.m_98129977().m_45678673("aetheris-uitest");
                     C_61837504 kind = C_61837504.m_54045659(System.getProperty("aetheris.uitest.world", "flat"));
                     C_06007608 ws = new C_06007608(4242L, C_36868821.f_11202516, false, false, kind).m_53339308();
                     this.state = UiTestController.State.WORLD_LOADING;
                     this.ticksInState = 0;
                     this.mc.m_16362034("aetheris-uitest", "aetheris-uitest", ws);
                  }
                  break;
               case WORLD_LOADING:
                  if (this.mc.f_28396371 != null && this.mc.f_26407825 != null && this.mc.f_70816363 == null && this.ticksInState >= 100) {
                     this.state = UiTestController.State.RUNNING;
                     this.ticksInState = 0;
                     this.noCreatures();
                     AetherisClient.LOGGER.info("[uitest] world ready, starting" + (this.groups.several() ? " group " + this.groups.name() : ""));
                  }
               case RUNNING:
               default:
                  break;
               case NEXT_GROUP:
                  this.nextGroup();
            }
         }
      }
   }

   public void afterRender() {
      long now = System.nanoTime();
      this.longestFrame = Math.max(this.longestFrame, now - this.lastFrame);
      this.lastFrame = now;
      this.frameCounter++;
      if (!this.inStep) {
         if (!this.groupLate()) {
            if (this.pointerStays()) {
               if (this.pendingShot != null) {
                  if (--this.shotDelay <= 0 && System.nanoTime() >= this.shotNotBefore) {
                     this.shot(this.pendingShot);
                     this.pendingShot = null;
                  }
               } else if (this.state == UiTestController.State.RUNNING) {
                  if (this.waitFrames > 0) {
                     this.waitFrames--;
                  } else if ((System.nanoTime() - this.startNanos) / 1000000000L > SECONDS) {
                     this.check("test finished in time", false, "timed out in state " + this.state + " step " + this.stepIndex);
                     this.finish();
                  } else if (this.waitTicks <= 0
                     && System.nanoTime() >= this.waitUntilNanos
                     && (System.nanoTime() >= this.saveUntilNanos || !this.core.config.unsaved())) {
                     if (this.stepIndex >= this.steps.size()) {
                        this.endGroup();
                     } else {
                        this.inStep = true;

                        try {
                           this.steps.get(this.stepIndex++).run();
                        } catch (Throwable var7) {
                           AetherisClient.LOGGER.error("[uitest] step " + this.stepIndex + " threw", var7);
                           this.check("step " + this.stepIndex + " ran without exception", false, var7.toString());
                        } finally {
                           this.inStep = false;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private long groupSeconds() {
      return (System.nanoTime() - this.groupStart) / 1000000000L;
   }

   private boolean groupLate() {
      if (this.groups.several()
         && this.state != UiTestController.State.DONE
         && this.groupSeconds() > (this.state == UiTestController.State.RUNNING ? GROUP_SECONDS : 120L)) {
         this.check(
            "the group finished in time",
            false,
            "timed out after " + this.groupSeconds() + " s in state " + this.state + ", step " + this.stepIndex + ", screen " + this.mc.f_70816363
         );
         this.finish();
         return true;
      } else {
         return false;
      }
   }

   private void endGroup() {
      if (!this.groups.several()) {
         this.finish();
      } else {
         this.putBack();
         this.groups.close(this.groupSeconds());
         AetherisClient.LOGGER.info("[uitest] GROUP {}", this.groups.line());
         if (!this.groups.next()) {
            this.finish();
         } else {
            this.writeReport();
            this.groupStart = System.nanoTime();
            this.state = UiTestController.State.NEXT_GROUP;
            this.ticksInState = 0;
         }
      }
   }

   private void nextGroup() {
      this.steps.clear();
      this.stepIndex = 0;
      this.waitFrames = 0;
      this.waitTicks = 0;
      this.waitUntilNanos = 0L;
      this.saveUntilNanos = 0L;
      this.pendingShot = null;
      this.tickAction = null;
      this.longestFrame = 0L;
      if (this.mc.f_26407825 != null) {
         this.mc.f_26407825.m_99760164();
         this.mc.m_85741928(null);
      }

      if (this.mc.m_57789599()) {
         this.mc.m_87006267();
      }

      if (this.initialW > 0 && (this.mc.f_31800787 != this.initialW || this.mc.f_74192110 != this.initialH)) {
         this.changeResolution(this.initialW, this.initialH);
      }

      this.mc.f_58088711.m_70449379();
      Display.setVSyncEnabled(this.mc.f_58088711.f_70387569);
      this.mc.m_52715402(new C_95462098());
      this.groups.begin();
      this.buildSteps();
      this.writeReport();
      AetherisClient.LOGGER.info("[uitest] next group: {}", this.groups.name());
      this.state = UiTestController.State.WAIT_TITLE;
      this.ticksInState = 0;
   }

   private void watch() {
      Thread game = Thread.currentThread();
      Thread t = new Thread(
         () -> {
            while (this.state != UiTestController.State.DONE) {
               try {
                  Thread.sleep(1000L);
               } catch (InterruptedException var5) {
                  return;
               }

               long seconds = (System.nanoTime() - this.lastFrame) / 1000000000L;
               if (this.state != UiTestController.State.DONE && seconds > 120L) {
                  StackTraceElement[] at = game.getStackTrace();
                  this.check(
                     "the game goes on",
                     false,
                     "no frame for " + seconds + " s, step " + this.stepIndex + ", at " + Arrays.toString(Arrays.copyOf(at, Math.min(at.length, 16)))
                  );
                  this.groups.close(this.groupSeconds());
                  this.writeReport();
                  Runtime.getRuntime().halt(5);
               }
            }
         },
         "aetheris-uitest-watch"
      );
      t.setDaemon(true);
      t.start();
   }

   private void leftoverPackStep() {
      boolean open = this.mc.f_70816363 instanceof ShadersScreen;
      if (this.ticksInState >= (open ? 20 : 200) && this.pendingShot == null) {
         if (!this.leftoverShot) {
            this.leftoverShot = true;
            String text = open ? ((ShadersScreen)this.mc.f_70816363).testDialog() : null;
            this.check(
               "start-up: the shader pack that ended the last game is off, and a dialog names it",
               text != null
                  && text.contains(this.leftoverPack)
                  && Shaders.selected().isEmpty()
                  && !new File(this.mc.f_25803373, "aetheris/shader-compiling.txt").exists(),
               "dialog: " + text + ", selected: '" + Shaders.selected() + "'"
            );
            this.shotAfter("uitest-00-shader-pack-off.png", 3);
         } else {
            this.leftoverPack = null;
            this.ticksInState = 0;
            this.mc.m_52715402(new C_95462098());
         }
      }
   }

   private int chatLines() {
      return ((GuiNewChatAccessor)this.mc.f_28235293.m_20387035()).aetheris$lines().size();
   }

   void waitFrames(int n) {
      this.waitFrames = n;
   }

   void again() {
      this.stepIndex--;
   }

   void point(int x, int y) {
      ScaledScreen.virtualMouseY = -1;
      ScaledScreen.virtualMouseX = -1;
      KeyInjector.mouseMove(x, y);
      this.pointer = new int[]{x, y};
      this.pointerScreen = this.mc.f_70816363;
      this.pointerLost = 0L;
   }

   private void forgetPointer() {
      this.pointer = null;
      this.pointerScreen = null;
   }

   private boolean pointerStays() {
      if (this.pointer != null && (this.mc.f_70816363 != this.pointerScreen || Mouse.isGrabbed())) {
         this.forgetPointer();
      }

      if (this.pointer == null) {
         return true;
      } else if (Mouse.getX() == this.pointer[0] && Mouse.getY() == Display.getHeight() - 1 - this.pointer[1]) {
         this.pointerLost = 0L;
         return true;
      } else {
         long now = System.nanoTime();
         this.pointerMoves
            .merge(
               (now - KeyInjector.releasedNanos < 100000000L ? "after a click to " : "else to ")
                  + Mouse.getX()
                  + ", "
                  + (Display.getHeight() - 1 - Mouse.getY()),
               1,
               Integer::sum
            );
         if (this.pointerLost == 0L) {
            this.pointerLost = now;
         } else if (now - this.pointerLost > 2000000000L) {
            this.check(
               "the pointer stays where the test put it",
               false,
               "put to " + this.pointer[0] + ", " + this.pointer[1] + ", it is at " + Mouse.getX() + ", " + (Display.getHeight() - 1 - Mouse.getY())
            );
            this.forgetPointer();
            return true;
         }

         KeyInjector.mouseMove(this.pointer[0], this.pointer[1]);
         return false;
      }
   }

   void waitTicks(int n) {
      this.waitTicks = n;
   }

   void waitMillis(long ms) {
      this.waitUntilNanos = System.nanoTime() + ms * 1000000L;
   }

   private void waitSaved() {
      this.waitMillis(900L);
      this.saveUntilNanos = System.nanoTime() + 15000000000L;
   }

   void shotAfter(String name, int frames) {
      this.pendingShot = name;
      this.shotDelay = Math.max(1, frames);
      this.shotNotBefore = System.nanoTime() + 400000000L;
   }

   void shot(String name) {
      C_51413985.m_82944719(this.mc.f_25803373, name, this.mc.f_31800787, this.mc.f_74192110, this.mc.m_17688331());
      AetherisClient.LOGGER.info("[uitest] screenshot screenshots/{}", name);
   }

   void check(String name, boolean ok, String detail) {
      if (AloneChecks.leaves(name, detail)) {
         this.groups.leftAlone();
      } else {
         this.groups.checked(ok);
         UiTestController.Result r = new UiTestController.Result();
         r.group = this.groups.name();
         r.name = name;
         r.pass = ok;
         r.detail = detail;
         this.results.add(r);
         AetherisClient.LOGGER.info("[uitest] {} {} - {}", ok ? "PASS" : "FAIL", name, detail);
      }
   }

   void skipped(String name, String why) {
      this.groups.skipped(name, why);
      AetherisClient.LOGGER.info("[uitest] SKIPPED {} - {}", name, why);
   }

   private void finish() {
      if (this.state != UiTestController.State.DONE) {
         if (!HudFaults.names().isEmpty()) {
            this.check("no HUD element had an error", false, String.join(", ", HudFaults.names()));
         }

         this.state = UiTestController.State.DONE;
         this.putBack();
         if (ArcFrame.active()) {
            this.check(
               "Renderer: no command was refused in this run",
               ArcFrame.refusedCommands() == 0L,
               ArcFrame.refusedCommands() + " refused (the \"[arc] refused\" lines of the log name them)"
            );
         }

         this.groups.close(this.groupSeconds());
         int fail = this.writeReport();

         for (UiTestController.Result r : this.results) {
            AetherisClient.LOGGER.info("[uitest] {} {}", r.pass ? "PASS" : "FAIL", r.name);
         }

         if (this.groups.several()) {
            for (String line : this.groups.lines()) {
               AetherisClient.LOGGER.info("[uitest] GROUP {}", line);
            }
         }

         int exitCode = fail == 0 ? 0 : 3;
         if (this.closing == null || !this.closing.ends()) {
            this.mc.m_12353564();
         }

         new Thread(() -> {
            try {
               Thread.sleep(15000L);
            } catch (InterruptedException var2) {
            }

            Runtime.getRuntime().halt(exitCode);
         }, "aetheris-uitest-exit").start();
      }
   }

   private void putBack() {
      if (!this.pointerMoves.isEmpty()) {
         AetherisClient.LOGGER
            .info(
               "[uitest] the pointer was moved away and put back, to {} places: {}",
               this.pointerMoves.size(),
               this.pointerMoves.entrySet().stream().limit(12L).map(e -> e.getKey() + ": " + e.getValue()).collect(Collectors.joining("; "))
            );
         this.pointerMoves.clear();
      }

      this.forgetPointer();
      if (this.atFinish != null) {
         try {
            this.atFinish.run();
         } catch (Throwable var3) {
            AetherisClient.LOGGER.error("[uitest] could not put everything back", var3);
         }

         this.atFinish = null;
      }

      ScaledScreen.virtualMouseX = -1;
      ScaledScreen.virtualMouseY = -1;
      this.restoreMovementKeys();
      this.core.modules.client.resetSettings();
      this.core.modules.video.resetSettings();

      for (Module m : this.core.modules.getModules()) {
         m.resetSettings();
      }

      this.core.animations.load(this.animationsBefore);
      this.mc.f_58088711.f_63869242 = this.debugInfoBefore;
      this.mc.f_58088711.f_33865429 = this.perspectiveBefore;
      this.core.config.saveNow();
      this.restoreOptionsFile();
   }

   private int writeReport() {
      int pass = 0;
      int fail = 0;

      for (UiTestController.Result r : this.results) {
         if (r.pass) {
            pass++;
         } else {
            fail++;
         }
      }

      JsonObject root = new JsonObject();
      root.addProperty("passed", pass);
      root.addProperty("failed", fail);
      root.addProperty("resolution", this.initialW + "x" + this.initialH);
      String alone = AloneChecks.report(root);
      root.add("groups", this.groups.report());
      JsonArray arr = new JsonArray();

      for (UiTestController.Result rx : this.results) {
         JsonObject o = new JsonObject();
         o.addProperty("name", rx.name);
         o.addProperty("result", rx.pass ? "PASS" : "FAIL");
         o.addProperty("detail", rx.detail);
         if (this.groups.several()) {
            o.addProperty("group", rx.group);
         }

         arr.add(o);
      }

      root.add("checks", arr);

      try {
         Files.createDirectories(this.outFile.getParentFile().toPath());
         Gson gson = new GsonBuilder().setPrettyPrinting().create();

         try (Writer w = Files.newBufferedWriter(this.outFile.toPath(), StandardCharsets.UTF_8)) {
            gson.toJson((JsonElement)root, w);
         }
      } catch (Exception var12) {
         AetherisClient.LOGGER.error("[uitest] could not write report", var12);
      }

      if (this.state == UiTestController.State.DONE) {
         AetherisClient.LOGGER.info("[uitest] RESULT {} passed, {} failed{}{} -> {}", pass, fail, alone, this.groups.skipped(), this.outFile);
      }

      return fail;
   }

   private ScaledScreen screen() {
      C_85740840 s = this.mc.f_70816363;
      return s instanceof ScaledScreen ? (ScaledScreen)s : null;
   }

   AetherisScreen menu() {
      return this.mc.f_70816363 instanceof AetherisScreen ? (AetherisScreen)this.mc.f_70816363 : null;
   }

   private HudEditorScreen editor() {
      return this.mc.f_70816363 instanceof HudEditorScreen ? (HudEditorScreen)this.mc.f_70816363 : null;
   }

   private void cursor(ScaledScreen s, int ex, int ey) {
      ScaledScreen.virtualMouseX = ex;
      ScaledScreen.virtualMouseY = ey;
   }

   void clickUi(int[] p, int button) {
      ScaledScreen s = this.screen();
      int ex = s.physXOfUi(p[0]);
      int ey = s.physYOfUi(p[1]);
      this.cursor(s, ex, ey);
      s.injectMouseDown(ex, ey, button);
      s.injectMouseUp(ex, ey, button);
   }

   void dragUi(int[] from, int[] to) {
      ScaledScreen s = this.screen();
      int ex0 = s.physXOfUi(from[0]);
      int ey0 = s.physYOfUi(from[1]);
      int ex1 = s.physXOfUi(to[0]);
      int ey1 = s.physYOfUi(to[1]);
      this.cursor(s, ex0, ey0);
      s.injectMouseDown(ex0, ey0, 0);

      for (int i = 1; i <= 6; i++) {
         int ex = ex0 + (ex1 - ex0) * i / 6;
         int ey = ey0 + (ey1 - ey0) * i / 6;
         this.cursor(s, ex, ey);
         s.injectMouseMove(ex, ey, 0);
      }

      s.injectMouseUp(ex1, ey1, 0);
   }

   void cursorAt(ScaledScreen e, float x, float y) {
      this.cursor(e, e.physXOfHud(x), e.physYOfHud(y));
   }

   void dragHud(ScaledScreen e, float fromX, float fromY, float toX, float toY) {
      int ex0 = e.physXOfHud(fromX);
      int ey0 = e.physYOfHud(fromY);
      int ex1 = e.physXOfHud(toX);
      int ey1 = e.physYOfHud(toY);
      this.cursor(e, ex0, ey0);
      e.injectMouseDown(ex0, ey0, 0);

      for (int i = 1; i <= 8; i++) {
         int ex = ex0 + (ex1 - ex0) * i / 8;
         int ey = ey0 + (ey1 - ey0) * i / 8;
         this.cursor(e, ex, ey);
         e.injectMouseMove(ex, ey, 0);
      }

      e.injectMouseUp(ex1, ey1, 0);
   }

   private void navTo(AetherisScreen m, String label) {
      if (m.navPoint(label) == null) {
         boolean settings = label.equals("General") || label.equals("Performance") || label.equals("Controls");
         this.clickUi(m.tabPoint(label.equals("Profiles") ? "Profiles" : (settings ? "Settings" : "Modules")), 0);
      }

      int[] p = m.navPoint(label);
      if (p == null) {
         this.check("sidebar entry '" + label + "' exists", false, "page " + m.getPage());
      } else {
         this.clickUi(p, 0);
      }
   }

   private void clickRow(String label, int button) {
      AetherisScreen m = this.menu();
      Widgets.Widget r = m.findRow(label);
      if (r == null) {
         this.check("row '" + label + "' exists", false, "not found on page " + m.getPage());
      } else {
         this.clickUi(new int[]{r.x + r.w / 3, r.y + r.height() / 2}, button);
      }
   }

   private Widgets.Widget row(String label) {
      return this.menu() == null ? null : this.menu().findRow(label);
   }

   private static boolean near(float a, float b, float eps) {
      return Math.abs(a - b) <= eps;
   }

   private static String f(float v) {
      return String.format("%.3f", v);
   }

   private boolean keysOk() {
      if (!KeyInjector.available()) {
         this.check("real key events can be injected", false, KeyInjector.error());
         return false;
      } else {
         return true;
      }
   }

   private void tapKey(int key) {
      if (this.keysOk()) {
         KeyInjector.tap(key);
      }
   }

   private void openMenuByKey() {
      this.tapKey(this.core.modules.client.openGuiKey.get());
      this.waitTicks(3);
   }

   private ToggleSprintModule sprintModule() {
      return this.core.toggleSprint;
   }

   private void ensureMovementKeys() {
      C_23708450 sprint = this.mc.f_58088711.f_50204069;
      if (!KeyInjector.supports(sprint.m_31350030())) {
         this.savedSprintKey = sprint.m_31350030();
         sprint.m_05281935(29);
      }

      C_23708450 fwd = this.mc.f_58088711.f_15607202;
      if (fwd.m_31350030() != 17) {
         this.savedForwardKey = fwd.m_31350030();
         fwd.m_05281935(17);
      }

      C_23708450.m_95396469();
   }

   private void restoreMovementKeys() {
      if (KeyInjector.available()) {
         KeyInjector.up(17);
      }

      if (this.savedSprintKey != Integer.MIN_VALUE) {
         this.mc.f_58088711.f_50204069.m_05281935(this.savedSprintKey);
         this.savedSprintKey = Integer.MIN_VALUE;
      }

      if (this.savedForwardKey != Integer.MIN_VALUE) {
         this.mc.f_58088711.f_15607202.m_05281935(this.savedForwardKey);
         this.savedForwardKey = Integer.MIN_VALUE;
      }

      C_23708450.m_95396469();
   }

   private File optionsFile() {
      return new File(this.mc.f_25803373, "options.txt");
   }

   private void snapshotOptionsFile() {
      try {
         File f = this.optionsFile();
         this.optionsBefore = f.isFile() ? Files.readAllBytes(f.toPath()) : null;
      } catch (Exception var2) {
         this.optionsBefore = null;
      }
   }

   private void restoreOptionsFile() {
      try {
         File f = this.optionsFile();
         if (this.optionsBefore != null) {
            Files.write(f.toPath(), this.optionsBefore);
         } else {
            Files.deleteIfExists(f.toPath());
         }
      } catch (Exception var2) {
         AetherisClient.LOGGER.warn("[uitest] could not restore options.txt: {}", var2.toString());
      }
   }

   private static String keyText(int code) {
      return C_76792751.m_24794391(code);
   }

   private JsonObject readConfig() throws Exception {
      JsonObject var2;
      try (Reader r = Files.newBufferedReader(this.core.config.getFile(), StandardCharsets.UTF_8)) {
         var2 = new JsonParser().parse(r).getAsJsonObject();
      }

      return var2;
   }

   private String optionsLine() {
      try {
         for (String line : Files.readAllLines(new File(this.mc.f_25803373, "options.txt").toPath(), StandardCharsets.UTF_8)) {
            if (line.startsWith("key_Open Aetheris menu:")) {
               return line;
            }
         }

         return "(no line)";
      } catch (Exception var3) {
         return var3.toString();
      }
   }

   private HudElement fpsEl() {
      return this.core.fpsCounter.getElement();
   }

   private void buildSteps() {
      FpsCounterModule fps = this.core.fpsCounter;
      this.steps
         .add(
            () -> {
               this.snapshotOptionsFile();
               this.initialW = this.mc.f_31800787;
               this.initialH = this.mc.f_74192110;
               this.checkRealSize("at start");

               for (Module m : this.core.modules.getModules()) {
                  m.resetSettings();
               }

               this.core.modules.client.resetSettings();
               this.core.modules.video.resetSettings();
               fps.setEnabled(true);
               this.core.pingCounter.setEnabled(false);
               this.check(
                  "auto GUI scale active",
                  this.mc.f_58088711.f_16434998 == 0,
                  "guiScale=" + this.mc.f_58088711.f_16434998 + " vanilla factor=" + AetherisClient.hud().resolution(this.mc).m_51467571()
               );
               this.waitFrames(20);
            }
         );
      if ("multiplayer".equals(System.getProperty("aetheris.uitest.only"))) {
         this.buildFrameEndSteps();
         this.buildMultiplayerSteps();
      } else if ("replay".equals(System.getProperty("aetheris.uitest.only"))) {
         new ReplayChecks(this).build();
      } else if ("replayview".equals(System.getProperty("aetheris.uitest.only"))) {
         new ReplayViewChecks(this).build();
      } else if ("othersound".equals(System.getProperty("aetheris.uitest.only"))) {
         new OtherSoundChecks(this).build();
      } else if ("exportterrain".equals(System.getProperty("aetheris.uitest.only"))) {
         new ExportTerrainChecks(this).build();
      } else if ("inventory".equals(System.getProperty("aetheris.uitest.only"))) {
         this.buildInventoryModelSteps();
         this.buildHiddenBossSteps();
      } else if ("guiscale".equals(System.getProperty("aetheris.uitest.only"))) {
         new GuiScaleChecks(this).build(true);
      } else if ("motionblur".equals(System.getProperty("aetheris.uitest.only"))) {
         new MotionBlurChecks(this).build();
      } else if ("editor".equals(System.getProperty("aetheris.uitest.only"))) {
         new EditorChecks(this).build();
      } else if ("containersearch".equals(System.getProperty("aetheris.uitest.only"))) {
         new SearchChecks(this).build();
      } else if ("skins3d".equals(System.getProperty("aetheris.uitest.only"))) {
         new Skins3DChecks(this).build();
      } else if ("paperdoll".equals(System.getProperty("aetheris.uitest.only"))) {
         new DollChecks(this).build();
      } else if ("controls".equals(System.getProperty("aetheris.uitest.only"))) {
         new ControlsChecks(this).build();
      } else if ("details".equals(System.getProperty("aetheris.uitest.only"))) {
         new DetailChecks(this).build();
      } else if ("statusbars".equals(System.getProperty("aetheris.uitest.only"))) {
         new BarChecks(this).build();
      } else if ("profiles".equals(System.getProperty("aetheris.uitest.only"))) {
         new ProfileChecks(this).build();
      } else if ("culleffects".equals(System.getProperty("aetheris.uitest.only"))) {
         new CullEffectChecks(this).build();
      } else if ("shaderpictures".equals(System.getProperty("aetheris.uitest.only"))) {
         new ShaderPackShots(this).build();
      } else if ("reload".equals(System.getProperty("aetheris.uitest.only"))) {
         new ResourceReloadChecks(this).build();
      } else if ("shaders".equals(System.getProperty("aetheris.uitest.only"))) {
         new ShaderChecks(this).build();
      } else if ("state".equals(System.getProperty("aetheris.uitest.only"))) {
         new VanillaStateChecks(this).build();
      } else if ("exitsave".equals(System.getProperty("aetheris.uitest.only"))) {
         new ExitSaveChecks(this).build();
      } else if ("serverpacks".equals(System.getProperty("aetheris.uitest.only"))) {
         new ServerPackChecks(this, "aetheris-uitest", System.getProperty("aetheris.uitest.server", "").trim()).build();
      } else if ("freezes".equals(System.getProperty("aetheris.uitest.only"))) {
         new FreezeChecks(this, "aetheris-uitest", System.getProperty("aetheris.uitest.server", "").trim()).build();
      } else if ("recordings".equals(System.getProperty("aetheris.uitest.only"))) {
         this.buildRecordingSteps();
      } else if ("exportmin".equals(System.getProperty("aetheris.uitest.only"))) {
         new ExportMinimisedChecks(this).build();
      } else if ("modules".equals(System.getProperty("aetheris.uitest.only"))) {
         new ModuleChecks(this).build();
      } else if ("particles".equals(System.getProperty("aetheris.uitest.only"))) {
         this.buildParticlePackSteps();
      } else if ("ownparticles".equals(System.getProperty("aetheris.uitest.only"))) {
         new OwnParticleChecks(this).build();
      } else if ("cape".equals(System.getProperty("aetheris.uitest.only"))) {
         new CapeChecks(this).build();
      } else if ("reported".equals(System.getProperty("aetheris.uitest.only"))) {
         new ReportedChecks(this).build();
      } else if ("suggested".equals(System.getProperty("aetheris.uitest.only"))) {
         new SuggestedChecks(this).build();
      } else if ("packlist".equals(System.getProperty("aetheris.uitest.only"))) {
         new PackListChecks(this).build();
      } else if ("recordingstart".equals(System.getProperty("aetheris.uitest.only"))) {
         new RecordingStartChecks(this).build();
      } else if ("userlogo".equals(System.getProperty("aetheris.uitest.only"))) {
         new UserLogoChecks(this).build();
      } else if ("wishes".equals(System.getProperty("aetheris.uitest.only"))) {
         new WishChecks(this).build();
      } else if ("panorama".equals(System.getProperty("aetheris.uitest.only"))) {
         new PanoramaChecks(this).build();
      } else if ("dynamiclights".equals(System.getProperty("aetheris.uitest.only"))) {
         new DynamicLightChecks(this).build();
      } else if ("killheight".equals(System.getProperty("aetheris.uitest.only"))) {
         new KillAndHeightChecks(this).build();
      } else if ("walking".equals(System.getProperty("aetheris.uitest.only"))) {
         new WalkChecks(this, System.getProperty("aetheris.uitest.server", "").trim()).build();
      } else if ("features".equals(System.getProperty("aetheris.uitest.only"))) {
         new FeatureChecks(this).build();
      } else if ("features-cost".equals(System.getProperty("aetheris.uitest.only"))) {
         new FeatureChecks(this).buildCost();
      } else if ("title".equals(System.getProperty("aetheris.uitest.only"))) {
         this.buildAccountSteps();
      } else if ("sounds".equals(System.getProperty("aetheris.uitest.only"))) {
         new SoundChecks(this).build();
      } else if ("screenshots".equals(System.getProperty("aetheris.uitest.only"))) {
         new ShotChatChecks(this).build();
      } else if ("hudkeep".equals(System.getProperty("aetheris.uitest.only"))) {
         new HudKeepChecks(this).build();
      } else if ("textjoin".equals(System.getProperty("aetheris.uitest.only"))) {
         new TextJoinChecks(this).build();
      } else if ("cost".equals(System.getProperty("aetheris.uitest.only"))) {
         new ModuleChecks(this).buildCost();
      } else if ("switchlag".equals(System.getProperty("aetheris.uitest.only"))) {
         new SwitchLag(this).build();
      } else if ("fixes".equals(System.getProperty("aetheris.uitest.only"))) {
         new FixChecks(this).build();
      } else if ("tour".equals(System.getProperty("aetheris.uitest.only"))) {
         new ModuleChecks(this).buildTour();
      } else {
         String unknown = System.getProperty("aetheris.uitest.only", "");
         if (unknown.isEmpty() || !this.groups.several() && unknown.equals("alone")) {
            this.steps.add(() -> {
               fps.getElement().reset();
               this.shotAfter("uitest-01-hud.png", 3);
            });
            this.steps
               .add(
                  () -> {
                     this.check("menu closed before key press", this.mc.f_70816363 == null, String.valueOf(this.mc.f_70816363));
                     MenuKey k = MenuKey.get();
                     int key = this.core.modules.client.openGuiKey.get();
                     this.check(
                        "menu key is a vanilla key binding (category Aetheris)",
                        k != null && ArrayUtils.contains(this.mc.f_58088711.f_41636781, k) && "Aetheris".equals(k.m_15552056()),
                        k == null ? "missing" : "'" + k.m_82538581() + "' in " + k.m_15552056()
                     );
                     this.check(
                        "startup: binding matches config.json (config.json wins over options.txt)",
                        k != null && k.m_31350030() == key,
                        "options.txt had "
                           + keyText(MenuKey.keyFromOptionsAtStart)
                           + ", config.json "
                           + keyText(key)
                           + ", binding "
                           + (k == null ? "-" : keyText(k.m_31350030()))
                     );
                     this.opensBefore = AetherisClient.menuKeyOpens;
                     if (this.keysOk()) {
                        KeyInjector.down(key);
                     }

                     this.waitTicks(2);
                  }
               );
            this.steps.add(() -> {
               if (KeyInjector.available()) {
                  KeyInjector.up(this.core.modules.client.openGuiKey.get());
               }

               this.waitTicks(6);
            });
            this.steps
               .add(
                  () -> {
                     AetherisScreen m = this.menu();
                     this.check(
                        "GUI key opens the menu (real key event)",
                        m != null && AetherisClient.menuKeyOpens == this.opensBefore + 1,
                        this.mc.f_70816363 + ", opened " + (AetherisClient.menuKeyOpens - this.opensBefore) + "x"
                     );
                     this.check("the opening key press does not reach the menu (stays open 6 ticks later)", m != null, String.valueOf(this.mc.f_70816363));
                     if (m != null) {
                        this.check("the search field takes typing when the menu opens", m.isSearchFocused(), "");
                        float expected = ScaledScreen.scaleFor(this.mc.f_31800787, this.mc.f_74192110);
                        this.check(
                           "menu uses its own scale",
                           near(m.getUiScale(), expected, 0.001F) && m.getUiScale() < m.getHudFactor() * 1.0F + 0.001F,
                           "ui scale "
                              + m.getUiScale()
                              + " (vanilla GUI factor "
                              + m.getHudFactor()
                              + ", window "
                              + this.mc.f_31800787
                              + "x"
                              + this.mc.f_74192110
                              + ")"
                        );
                        this.check(
                           "menu space matches window / scale",
                           Math.abs(m.f_05230747 * m.getUiScale() - this.mc.f_31800787) < m.getUiScale() + 1.0F
                              && Math.abs(m.f_07021018 * m.getUiScale() - this.mc.f_74192110) < m.getUiScale() + 1.0F,
                           m.f_05230747 + "x" + m.f_07021018 + " own units"
                        );
                        this.waitFrames(15);
                     }
                  }
               );
            this.steps.add(() -> this.shotAfter("uitest-02-menu-modules.png", 20));
            this.steps.add(() -> {
               AetherisScreen m = this.menu();
               m.injectKey('/', 53);

               for (char c : "crosshair".toCharArray()) {
                  m.injectKey(c, 0);
               }

               this.check("search looks across categories", m.findRow("Crosshair") != null && m.findRow("FPS") == null, "Crosshair");
               m.injectKey('\u0000', 28);
               this.check("Enter opens the search result", m.getOpenModule() == this.core.modules.get("crosshair"), "Crosshair");
               this.waitMillis(250L);
            });
            this.steps.add(() -> {
               this.clickRow("Enabled", 0);
               this.clickRow("Center dot", 0);
               this.check("crosshair toggles", this.core.modules.get("crosshair").isEnabled(), "enabled");
               this.waitMillis(250L);
            });
            this.steps.add(() -> this.shotAfter("uitest-02b-crosshair.png", 5));
            this.steps.add(() -> {
               this.clickRow("Center dot", 0);
               this.clickRow("Enabled", 0);
               this.menu().injectKey('\u0000', 1);
               this.menu().injectKey('\u0000', 1);
               this.waitFrames(10);
            });
            this.steps.add(() -> {
               AetherisScreen m = this.menu();
               Widgets.Widget r = m.findRow("FPS");
               if (r == null) {
                  this.check("module list shows FPS", false, "row missing");
               } else {
                  int[] p = ((Widgets.ModuleCard)r).switchPoint();
                  boolean before = fps.isEnabled();
                  this.clickUi(p, 0);
                  this.check("module toggle (off)", before && !fps.isEnabled(), "enabled " + before + " -> " + fps.isEnabled());
                  this.waitFrames(25);
               }
            });
            this.steps.add(() -> this.shotAfter("uitest-03-module-off.png", 3));
            this.steps.add(() -> {
               AetherisScreen m = this.menu();
               Widgets.Widget r = m.findRow("FPS");
               this.clickUi(((Widgets.ModuleCard)r).switchPoint(), 0);
               this.check("module toggle (on)", fps.isEnabled(), "enabled=" + fps.isEnabled());
               this.waitFrames(20);
            });
            this.steps.add(() -> {
               AetherisScreen m = this.menu();
               Widgets.Widget r = m.findRow("FPS");
               this.clickUi(new int[]{r.x + 40, r.y + 14}, 0);
               this.check("module row opens its settings", m.getOpenModule() == fps, String.valueOf(m.getOpenModule()));
               this.waitFrames(10);
            });
            this.steps.add(() -> this.shotAfter("uitest-04-fps-settings.png", 20));
            this.steps.add(() -> {
               Object before = this.core.fpsCounter.format.get();
               this.clickRow("Format", 0);
               this.check("enum setting cycles", before != this.core.fpsCounter.format.get(), before + " -> " + this.core.fpsCounter.format.get());
               Widgets.Widget r = this.row("Padding");
               Widgets.Slider sl = (Widgets.Slider)r;
               int[] from = sl.pointAt(this.core.fpsCounter.padding.getFraction());
               int[] to = sl.pointAt(0.8);
               this.dragUi(from, to);
               double v = this.core.fpsCounter.padding.get();
               this.check("slider setting drags", Math.abs(v - 8.0) <= 1.0, "padding=" + v + " (target 8)");
               this.waitFrames(5);
            });
            this.steps.add(() -> {
               Widgets.Colour c = (Widgets.Colour)this.row("Text color");
               this.clickUi(c.headerPoint(), 0);
               this.check("colour row expands", c.isExpanded(), "expanded=" + c.isExpanded());
               this.waitFrames(70);
               this.waitMillis(500L);
            });
            this.steps.add(() -> this.shotAfter("uitest-05-fps-settings-color.png", 3));
            this.steps
               .add(
                  () -> {
                     Widgets.Colour c = (Widgets.Colour)this.row("Text color");
                     ColorSetting cs = this.core.fpsCounter.textColor;
                     int before = cs.get();
                     this.dragUi(c.svPoint(0.0, 1.0), c.svPoint(0.0, 0.25));
                     int after = cs.get();
                     int g = after >> 8 & 0xFF;
                     this.check(
                        "colour setting drags (value in the colour square)",
                        Math.abs(g - 64) <= 6 && (after >> 16 & 0xFF) == g && (after & 0xFF) == g,
                        String.format("0x%08X -> 0x%08X (grey 64 target)", before, after)
                     );
                     this.waitFrames(5);
                  }
               );
            this.steps.add(() -> this.shotAfter("uitest-06-fps-settings-color-edited.png", 3));
            this.steps
               .add(
                  () -> {
                     Widgets.Colour c = (Widgets.Colour)this.row("Text color");
                     this.clickUi(c.headerPoint(), 1);
                     this.check(
                        "colour setting resets (right-click)",
                        this.core.fpsCounter.textColor.get() == -1,
                        String.format("0x%08X", this.core.fpsCounter.textColor.get())
                     );
                     this.clickUi(c.headerPoint(), 0);
                     this.waitFrames(70);
                     this.waitMillis(500L);
                  }
               );
            this.steps
               .add(
                  () -> {
                     boolean before = this.core.fpsCounter.shadow.get();
                     this.clickRow("Text shadow", 0);
                     this.check(
                        "boolean setting toggles (Text shadow)",
                        before && !this.core.fpsCounter.shadow.get(),
                        before + " -> " + this.core.fpsCounter.shadow.get()
                     );
                     boolean bgBefore = this.core.fpsCounter.background.get();
                     this.clickRow("Background", 0);
                     this.check(
                        "boolean setting toggles (Background)",
                        bgBefore && !this.core.fpsCounter.background.get(),
                        bgBefore + " -> " + this.core.fpsCounter.background.get()
                     );
                     this.waitFrames(20);
                  }
               );
            this.steps.add(() -> {
               Widgets.Widget bgColor = null;
               AetherisScreen m = this.menu();

               for (String l : new String[]{"Background color", "Padding"}) {
                  bgColor = m.findRow(l);
                  this.check("dependent setting '" + l + "' hidden while Background off", bgColor == null, bgColor == null ? "hidden" : "visible");
               }

               this.shotAfter("uitest-07-fps-settings-bg-off.png", 3);
            });
            this.steps.add(() -> {
               this.menu().injectKey('\u0000', 1);
               this.check("ESC leaves the module page", this.menu() != null && this.menu().getOpenModule() == null, "page ok");
               this.menu().injectKey('\u0000', 1);
               this.check("ESC closes the menu", this.mc.f_70816363 == null, String.valueOf(this.mc.f_70816363));
               this.waitFrames(10);
            });
            this.steps.add(() -> {
               long d0 = fps.getDrawCount();
               this.waitFrames(6);
               this.savedScale = (float)d0;
            });
            this.steps
               .add(
                  () -> {
                     this.check("HUD still drawing after menu", fps.getDrawCount() > (long)this.savedScale, "draw count " + fps.getDrawCount());
                     this.check("FPS counter: no text shadow reaches the render path", !fps.lastDrawHadShadow(), "drewShadow=" + fps.lastDrawHadShadow());
                     this.check(
                        "FPS counter: no background reaches the render path",
                        !fps.lastDrawHadBackground(),
                        "drewBackground=" + fps.lastDrawHadBackground() + " size " + f(this.fpsEl().getWidth()) + "x" + f(this.fpsEl().getHeight())
                     );
                     this.shotAfter("uitest-08-hud-no-shadow-no-bg.png", 2);
                  }
               );
            this.steps.add(() -> {
               fps.shadow.set(true);
               fps.background.set(true);
               this.waitFrames(6);
            });
            this.steps
               .add(
                  () -> {
                     this.check("FPS counter: shadow back on", fps.lastDrawHadShadow(), "drewShadow=" + fps.lastDrawHadShadow());
                     this.check(
                        "FPS counter: background back on",
                        fps.lastDrawHadBackground(),
                        "drewBackground=" + fps.lastDrawHadBackground() + " size " + f(this.fpsEl().getWidth()) + "x" + f(this.fpsEl().getHeight())
                     );
                     this.shotAfter("uitest-09-hud-shadow-bg.png", 2);
                  }
               );
            this.steps.add(() -> {
               this.savedKey = this.core.modules.client.openGuiKey.get();
               this.openMenuByKey();
            });
            this.steps.add(() -> {
               AetherisScreen m = this.menu();
               this.check("menu opens again by key", m != null, String.valueOf(this.mc.f_70816363));
               this.navTo(m, "Controls");
               this.check("sidebar click switches to Controls page", m.getPage() == AetherisScreen.Page.CONTROLS, String.valueOf(m.getPage()));
               this.waitFrames(15);
            });
            this.steps.add(() -> this.shotAfter("uitest-10-client-page.png", 10));
            this.steps.add(() -> {
               this.clickRow("Open GUI key", 0);
               this.waitFrames(10);
            });
            this.steps.add(() -> this.shotAfter("uitest-11-key-listening.png", 5));
            this.steps.add(() -> {
               this.tapKey(210);
               this.waitTicks(3);
            });
            this.steps
               .add(
                  () -> {
                     this.check(
                        "menu key rebinds",
                        this.core.modules.client.openGuiKey.get() == 210,
                        this.savedKey + " -> " + this.core.modules.client.openGuiKey.get()
                     );
                     this.check(
                        "rebinding in the Aetheris menu updates the vanilla key binding",
                        MenuKey.get().m_31350030() == 210,
                        "binding " + keyText(MenuKey.get().m_31350030())
                     );
                     this.check("menu stays open while capturing the new key", this.menu() != null, String.valueOf(this.mc.f_70816363));
                     this.waitFrames(10);
                  }
               );
            this.steps.add(() -> this.shotAfter("uitest-12-key-rebound.png", 5));
            this.steps.add(() -> {
               this.tapKey(1);
               this.waitTicks(3);
            });
            this.steps.add(() -> {
               this.check("menu closes", this.mc.f_70816363 == null, String.valueOf(this.mc.f_70816363));
               this.tapKey(this.savedKey);
               this.waitTicks(3);
            });
            this.steps.add(() -> {
               this.check("old key no longer opens the menu", this.mc.f_70816363 == null, String.valueOf(this.mc.f_70816363));
               this.opensBefore = AetherisClient.menuKeyOpens;
               this.tapKey(210);
               this.waitTicks(3);
            });
            this.steps
               .add(
                  () -> {
                     this.check(
                        "new key opens the menu (tap shorter than a tick)",
                        this.menu() != null && AetherisClient.menuKeyOpens == this.opensBefore + 1,
                        String.valueOf(this.mc.f_70816363)
                     );
                     this.tapKey(210);
                     this.waitTicks(3);
                  }
               );
            this.steps
               .add(
                  () -> {
                     this.check("new key closes the menu", this.mc.f_70816363 == null, String.valueOf(this.mc.f_70816363));
                     this.check(
                        "the closing press does not reopen the menu",
                        AetherisClient.menuKeyOpens == this.opensBefore + 1,
                        "opened " + (AetherisClient.menuKeyOpens - this.opensBefore) + "x"
                     );
                     this.core.modules.client.openGuiKey.set(this.savedKey);
                     this.check(
                        "resetting the key in Aetheris restores the vanilla binding",
                        MenuKey.get().m_31350030() == this.savedKey,
                        "binding " + keyText(MenuKey.get().m_31350030())
                     );
                     this.waitTicks(2);
                  }
               );
            this.steps.add(() -> {
               this.mc.m_52715402(new C_67645866(null, this.mc.f_58088711));
               this.waitFrames(10);
            });
            this.steps
               .add(
                  () -> {
                     C_85125467 b = this.menuKeyButton();
                     this.check(
                        "Controls lists 'Open Aetheris menu' (category Aetheris)",
                        b != null,
                        b == null ? "missing" : "button '" + b.f_35112386 + "' at " + b.f_99054304 + "," + b.f_24716782
                     );
                     this.check(
                        "Controls shows the current menu key",
                        b != null && b.f_35112386.equals(keyText(this.savedKey)),
                        b == null ? "-" : "'" + b.f_35112386 + "', want '" + keyText(this.savedKey) + "'"
                     );
                     this.shotAfter("uitest-25-controls.png", 5);
                  }
               );
            this.steps.add(() -> {
               C_85125467 b = this.menuKeyButton();
               C_67645866 c = (C_67645866)this.mc.f_70816363;
               if (b != null) {
                  this.clickVanilla(c, b.f_99054304 + b.m_28570376() / 2, b.f_24716782 + 10);
               }

               this.check("clicking the key button starts listening", c.f_46607866 == MenuKey.get(), String.valueOf(c.f_46607866));
               this.tapKey(199);
               this.waitTicks(3);
            });
            this.steps
               .add(
                  () -> {
                     C_67645866 c = (C_67645866)this.mc.f_70816363;
                     this.check(
                        "rebinding in Controls updates the Aetheris setting",
                        this.core.modules.client.openGuiKey.get() == 199 && MenuKey.get().m_31350030() == 199 && c.f_46607866 == null,
                        "setting " + keyText(this.core.modules.client.openGuiKey.get()) + ", binding " + keyText(MenuKey.get().m_31350030())
                     );
                     this.waitSaved();
                  }
               );
            this.steps
               .add(
                  () -> {
                     String line = this.optionsLine();
                     this.check("Controls rebind saved to options.txt", line.equals("key_Open Aetheris menu:199"), line);

                     try {
                        int savedx = this.readConfig().getAsJsonObject("client").getAsJsonObject("settings").get("openGuiKey").getAsInt();
                        this.check("Controls rebind saved to config.json", savedx == 199, "openGuiKey=" + savedx);
                     } catch (Exception var3x) {
                        this.check("Controls rebind saved to config.json", false, var3x.toString());
                     }

                     this.mc.f_58088711.m_70449379();
                     AetherisCore fresh = new AetherisCore(this.core.config.getFile());
                     this.check(
                        "restart: options.txt and config.json agree on the new key",
                        MenuKey.get().m_31350030() == 199 && fresh.modules.client.openGuiKey.get() == 199 && this.core.modules.client.openGuiKey.get() == 199,
                        "options.txt -> " + keyText(MenuKey.get().m_31350030()) + ", config.json -> " + keyText(fresh.modules.client.openGuiKey.get())
                     );
                     this.shotAfter("uitest-26-controls-rebound.png", 5);
                  }
               );
            this.steps.add(() -> {
               this.mc.m_52715402(null);
               this.waitTicks(2);
            });
            this.steps.add(() -> {
               this.tapKey(this.savedKey);
               this.waitTicks(3);
            });
            this.steps.add(() -> {
               this.check("after the Controls rebind the old key does nothing", this.mc.f_70816363 == null, String.valueOf(this.mc.f_70816363));
               this.openMenuByKey();
            });
            this.steps
               .add(
                  () -> {
                     AetherisScreen m = this.menu();
                     this.check("the key set in Controls opens the menu", m != null, String.valueOf(this.mc.f_70816363));
                     if (m != null) {
                        this.navTo(m, "Controls");
                        this.check(
                           "Aetheris Controls page shows the key set in vanilla Controls",
                           m.findRow("Open GUI key") != null && this.core.modules.client.openGuiKey.get() == 199,
                           keyText(this.core.modules.client.openGuiKey.get())
                        );
                     }

                     this.waitFrames(10);
                  }
               );
            this.steps.add(() -> {
               this.clickRow("Open GUI key", 0);
               this.waitFrames(3);
            });
            this.steps.add(() -> {
               this.tapKey(207);
               this.waitTicks(3);
            });
            this.steps
               .add(
                  () -> {
                     this.check(
                        "Aetheris menu rebind reaches the vanilla binding", MenuKey.get().m_31350030() == 207, "binding " + keyText(MenuKey.get().m_31350030())
                     );
                     this.tapKey(207);
                     this.waitTicks(3);
                  }
               );
            this.steps.add(() -> {
               this.check("the key set in the menu closes it", this.mc.f_70816363 == null, String.valueOf(this.mc.f_70816363));
               this.mc.m_52715402(new C_67645866(null, this.mc.f_58088711));
               this.waitFrames(8);
            });
            this.steps
               .add(
                  () -> {
                     C_85125467 b = this.menuKeyButton();
                     this.check(
                        "Controls shows the key set in the Aetheris menu",
                        b != null && b.f_35112386.equals(keyText(207)),
                        b == null ? "missing" : "'" + b.f_35112386 + "'"
                     );
                     String line = this.optionsLine();
                     this.check("Aetheris menu rebind saved to options.txt", line.equals("key_Open Aetheris menu:207"), line);
                     this.shotAfter("uitest-27-controls-from-menu.png", 3);
                  }
               );
            this.steps.add(() -> {
               this.mc.m_52715402(null);
               this.core.modules.client.openGuiKey.set(this.savedKey);
               this.check("menu key back to the default", MenuKey.get().m_31350030() == this.savedKey, keyText(MenuKey.get().m_31350030()));
               this.waitTicks(2);
            });
            this.steps.add(() -> {
               this.mc.m_52715402(new C_42672517(null, this.mc.f_58088711));
               this.waitFrames(10);
            });
            this.steps
               .add(
                  () -> {
                     List<C_85125467> entries = this.videoEntries();
                     StringBuilder labels = new StringBuilder();
                     int mainOptions = 0;

                     for (Setting<?> st : this.core.modules.video.getSettings()) {
                        if (st.getSection().isEmpty()) {
                           mainOptions++;
                        }
                     }

                     int options = 0;
                     int pages = 0;
                     boolean vanillaLook = true;
                     RendererButton renderer = null;

                     for (C_85125467 b : entries) {
                        labels.append('\'').append(b.f_35112386).append("' ");
                        if (b instanceof RendererButton) {
                           renderer = (RendererButton)b;
                        } else if (b instanceof VanillaOptions.Link) {
                           pages++;
                           vanillaLook &= b.m_28570376() == 150 && b.f_35112386.endsWith("...");
                        } else {
                           options++;
                           vanillaLook &= b.m_28570376() == 150 && b.f_35112386.endsWith(": ON");
                        }
                     }

                     this.check(
                        "vanilla Video Settings lists the main Aetheris video options and the 6 page buttons (Shaders first)",
                        options == mainOptions && mainOptions >= 3 && pages == 6,
                        entries.size() + " entries: " + labels
                     );
                     this.check("entries look like vanilla options ('Name: ON' / 'Page...', 150 px)", vanillaLook, labels.toString());
                     this.checkRendererButton(renderer);
                     this.check(
                        "no separate VSync button (it is the left end of Max Framerate)",
                        !this.vanillaButtonShown(C_92207510.f_05039285),
                        "ENABLE_VSYNC listed"
                     );
                     this.check("the 'Aetheris Video...' button is gone", this.findVideoButton() == null, String.valueOf(this.findVideoButton()));
                     C_90932323 list = this.videoList();
                     if (list != null) {
                        list.m_65760331(10000);
                     }

                     this.waitFrames(5);
                  }
               );
            this.steps
               .add(
                  () -> {
                     C_85125467 dyn = this.videoEntry("Dynamic FOV");
                     int top = 32;
                     int bottom = this.mc.f_70816363.f_07021018 - 32;
                     this.videoEntryY = dyn == null ? Integer.MIN_VALUE : dyn.f_24716782;
                     this.check(
                        "entries are drawn inside the vanilla list after scrolling",
                        dyn != null && dyn.f_24716782 >= top && dyn.f_24716782 + 20 <= bottom,
                        "y=" + this.videoEntryY + ", list " + top + ".." + bottom
                     );
                     this.videoScrollUp = this.videoList() == null ? 0 : Math.min(25, this.videoList().m_27489340());
                     if (this.videoList() != null) {
                        this.videoList().m_65760331(-25);
                     }

                     this.waitFrames(4);
                  }
               );
            this.steps
               .add(
                  () -> {
                     C_85125467 dyn = this.videoEntry("Dynamic FOV");
                     int y = dyn == null ? Integer.MIN_VALUE : dyn.f_24716782;
                     this.check(
                        "entries scroll with the vanilla list",
                        this.videoScrollUp > 0 && y == this.videoEntryY + this.videoScrollUp,
                        "y " + this.videoEntryY + " -> " + y + " after scrolling " + this.videoScrollUp + " px"
                     );
                     this.videoList().m_65760331(10000);
                     this.waitFrames(4);
                  }
               );
            this.steps.add(() -> this.shotAfter("uitest-13-vanilla-video-settings.png", 2));
            this.steps
               .add(
                  () -> {
                     this.core.modules.video.dynamicFov.set(true);
                     this.mc.f_28396371.m_48388745(true);
                     this.mc.f_28396371.m_63240372(new C_30281404(C_26934808.f_83121517.f_00979005, 2000, 2));
                     this.fovControl = this.mc.f_28396371.m_92598320();
                     this.check(
                        "control: Dynamic FOV on changes the FOV while sprinting with Speed",
                        Math.abs(this.fovControl - 1.0F) > 0.01F,
                        "getFovModifier=" + f(this.fovControl)
                     );
                     this.mc.f_28396371.m_21027143(C_26934808.f_83121517.f_00979005);
                     this.mc.f_28396371.m_48388745(false);
                  }
               );
            this.steps
               .add(
                  () -> {
                     boolean before = this.core.modules.video.dynamicFov.get();
                     this.clickVideoEntry("Dynamic FOV");
                     this.check(
                        "clicking 'Dynamic FOV' in vanilla Video Settings turns it off",
                        before && !this.core.modules.video.dynamicFov.get(),
                        "dynamicFov=" + this.core.modules.video.dynamicFov.get()
                     );
                     this.mc.f_28396371.m_48388745(true);
                     this.mc.f_28396371.m_63240372(new C_30281404(C_26934808.f_83121517.f_00979005, 2000, 2));
                     float v = this.mc.f_28396371.m_92598320();
                     this.check("Dynamic FOV off: getFovModifier == 1.0 (sprint + Speed)", v == 1.0F, "getFovModifier=" + f(v));
                     this.mc.f_28396371.m_21027143(C_26934808.f_83121517.f_00979005);
                     this.mc.f_28396371.m_48388745(false);
                     this.fogSkippedBefore = AetherisClient.fogSkipped;
                     this.check("fog on: fog suppression inactive", !AetherisClient.suppressFog, "suppressFog=" + AetherisClient.suppressFog);
                     this.waitFrames(10);
                  }
               );
            this.steps
               .add(
                  () -> {
                     C_85125467 dyn = this.videoEntry("Dynamic FOV");
                     this.check(
                        "the vanilla entry shows the new value",
                        dyn != null && dyn.f_35112386.equals("Dynamic FOV: OFF"),
                        dyn == null ? "missing" : "'" + dyn.f_35112386 + "'"
                     );
                     int skippedWhileOn = AetherisClient.fogSkipped - this.fogSkippedBefore;
                     this.check("fog on: no enableFog() swallowed", skippedWhileOn == 0, "swallowed=" + skippedWhileOn);
                     boolean before = this.core.modules.video.fog.get();
                     this.clickVideoEntry("Fog");
                     this.check(
                        "clicking 'Fog' in vanilla Video Settings turns it off",
                        before && !this.core.modules.video.fog.get(),
                        "fog=" + this.core.modules.video.fog.get()
                     );
                     this.fogSkippedBefore = AetherisClient.fogSkipped;
                     this.waitFrames(10);
                  }
               );
            this.steps.add(() -> this.shotAfter("uitest-14-vanilla-video-off.png", 3));
            this.steps
               .add(
                  () -> {
                     int skipped = AetherisClient.fogSkipped - this.fogSkippedBefore;
                     this.check(
                        "Fog off: fog-disable path active",
                        AetherisClient.suppressFog && skipped > 0,
                        "suppressFog=" + AetherisClient.suppressFog + ", enableFog() swallowed " + skipped + "x"
                     );
                     this.core.modules.video.vignette.set(false);
                     this.waitFrames(3);
                  }
               );
            this.steps
               .add(
                  () -> {
                     C_85125467 vig = this.videoEntry("Vignette");
                     this.check(
                        "vanilla entry follows a change made elsewhere",
                        vig != null && vig.f_35112386.equals("Vignette: OFF"),
                        vig == null ? "missing" : "'" + vig.f_35112386 + "'"
                     );
                     this.core.modules.video.vignette.set(true);
                     C_85125467 sl = VanillaOptions.create(7799, 10, 10, this.core.fpsCounter.padding);
                     boolean pressed = sl.m_07260289(this.mc, 14 + (int)Math.round(113.60000000000001), 20);
                     sl.m_77579459(0, 0);
                     double v = this.core.fpsCounter.padding.get();
                     this.check(
                        "vanilla-style slider sets the value from the pointer",
                        pressed && Math.abs(v - 8.0) <= 0.5 && sl.f_35112386.startsWith("Padding: "),
                        "padding=" + v + " label '" + sl.f_35112386 + "'"
                     );
                     this.core.fpsCounter.padding.reset();
                     this.waitSaved();
                  }
               );
            this.steps
               .add(
                  () -> {
                     try {
                        JsonObject video = this.readConfig().getAsJsonObject("video").getAsJsonObject("settings");
                        this.check(
                           "vanilla Video Settings changes are saved to config.json",
                           !video.get("dynamicFov").getAsBoolean() && !video.get("fog").getAsBoolean(),
                           video.toString()
                        );
                     } catch (Exception var2x) {
                        this.check("vanilla Video Settings changes are saved to config.json", false, var2x.toString());
                     }

                     this.mc.m_52715402(null);
                     this.waitTicks(2);
                  }
               );
            this.steps.add(() -> this.openMenuByKey());
            this.steps.add(() -> {
               AetherisScreen m = this.menu();
               if (m != null) {
                  this.clickUi(m.tabPoint("Settings"), 0);
               }

               this.waitFrames(4);
            });
            this.steps
               .add(
                  () -> {
                     AetherisScreen m = this.menu();
                     this.check(
                        "client menu settings are General, Performance and Controls (video options live in Video Settings, accounts on the title screen)",
                        m != null
                           && m.navPoint("General") != null
                           && m.navPoint("Performance") != null
                           && m.navPoint("Controls") != null
                           && m.navPoint("Video") == null
                           && m.navPoint("Account") == null
                           && m.navPoint("Skin") == null,
                        String.valueOf(m == null ? null : m.getPage())
                     );
                     this.shotAfter("uitest-15-settings-pages.png", 10);
                  }
               );
            this.steps.add(() -> {
               this.menu().injectKey('\u0000', 1);
               this.mc.m_52715402(new C_42672517(null, this.mc.f_58088711));
               this.waitFrames(4);
            });
            this.steps.add(() -> {
               if (this.videoList() != null) {
                  this.videoList().m_65760331(10000);
               }

               this.waitFrames(4);
            });
            this.steps
               .add(
                  () -> {
                     this.clickVideoEntry("Fog");
                     this.clickVideoEntry("Dynamic FOV");
                     this.check(
                        "vanilla Video Settings turns them back on",
                        this.core.modules.video.fog.get() && this.core.modules.video.dynamicFov.get(),
                        "fog=" + this.core.modules.video.fog.get() + " dynamicFov=" + this.core.modules.video.dynamicFov.get()
                     );
                     this.waitFrames(4);
                  }
               );
            this.steps
               .add(
                  () -> {
                     C_85125467 fog = this.videoEntry("Fog");
                     C_85125467 dyn = this.videoEntry("Dynamic FOV");
                     this.check(
                        "vanilla Video Settings shows the Aetheris-side changes",
                        fog != null && dyn != null && fog.f_35112386.equals("Fog: ON") && dyn.f_35112386.equals("Dynamic FOV: ON"),
                        (fog == null ? "-" : fog.f_35112386) + ", " + (dyn == null ? "-" : dyn.f_35112386)
                     );
                     C_85125467 rendering = this.videoPageButton("Rendering");
                     this.check("vanilla Video Settings has a 'Rendering...' page button", rendering != null, String.valueOf(this.videoEntries().size()));
                     if (rendering != null) {
                        if (this.videoList() != null) {
                           this.videoList().m_65760331(10000);
                        }

                        this.waitFrames(2);
                     }
                  }
               );
            this.steps.add(() -> {
               C_85125467 rendering = this.videoPageButton("Rendering");
               if (rendering != null) {
                  this.clickVanilla(this.mc.f_70816363, rendering.f_99054304 + 75, rendering.f_24716782 + 10);
               }

               this.waitFrames(6);
            });
            this.steps
               .add(
                  () -> {
                     boolean page = this.mc.f_70816363 instanceof VideoSectionScreen
                        && ((VideoSectionScreen)this.mc.f_70816363).getSection().equals("Rendering");
                     this.check("'Rendering...' opens the Rendering page", page, String.valueOf(this.mc.f_70816363));
                     this.check(
                        "Rendering page: vanilla Mipmap Levels, then Allow tearing and Frame latency",
                        this.vanillaButtonShown(C_92207510.f_92105073) && this.videoEntry("Allow tearing") != null && this.videoEntry("Frame latency") != null,
                        this.videoEntries().size() + " entries"
                     );
                     this.shotAfter("uitest-15b-video-rendering-page.png", 3);
                  }
               );
            this.steps.add(() -> {
               this.tapKey(1);
               this.waitTicks(3);
            });
            this.steps.add(() -> {
               C_85125467 shaders = this.videoPageButton("Shaders");
               this.check("vanilla Video Settings has a 'Shaders...' button", shaders != null, String.valueOf(this.videoEntries().size()));
               if (this.videoList() != null) {
                  this.videoList().m_65760331(10000);
               }

               this.waitFrames(2);
            });
            this.steps.add(() -> {
               C_85125467 shaders = this.videoPageButton("Shaders");
               if (shaders != null) {
                  this.clickVanilla(this.mc.f_70816363, shaders.f_99054304 + 75, shaders.f_24716782 + 10);
               }

               this.waitFrames(6);
            });
            this.shaderScreenSteps();
            this.steps.add(() -> {
               this.tapKey(1);
               this.waitTicks(3);
            });
            this.steps
               .add(
                  () -> {
                     this.check("Escape on a page goes back to Video Settings", this.mc.f_70816363 instanceof C_42672517, String.valueOf(this.mc.f_70816363));
                     C_76792751 gs = this.mc.f_58088711;
                     this.savedFramerate = gs.f_35709851;
                     gs.m_87206674(C_92207510.f_94800606, 0.0F);
                     boolean leftVsync = gs.f_70387569;
                     String left = gs.m_40348875(C_92207510.f_94800606);
                     gs.m_87206674(C_92207510.f_94800606, C_92207510.f_94800606.m_82024153());
                     boolean rightVsync = gs.f_70387569;
                     String right = gs.m_40348875(C_92207510.f_94800606);
                     gs.m_87206674(C_92207510.f_94800606, 120.0F);
                     String mid = gs.m_40348875(C_92207510.f_94800606);
                     this.check(
                        "Max Framerate: VSync at the left end, Unlimited at the right; VSync off away from the left end",
                        leftVsync
                           && left.endsWith(": VSync")
                           && !rightVsync
                           && right.endsWith(C_38554624.m_54126296("options.framerateLimit.max"))
                           && !gs.f_70387569
                           && mid.endsWith(": 120 fps"),
                        "'" + left + "' " + leftVsync + ", '" + right + "' " + rightVsync + ", '" + mid + "' " + gs.f_70387569
                     );
                     C_23234924 fr = this.framerateSlider();
                     if (fr != null) {
                        fr.m_07260289(this.mc, fr.f_99054304 + 1, fr.f_24716782 + 10);
                        fr.m_77579459(fr.f_99054304 + 1, fr.f_24716782 + 10);
                        int atLeft = gs.f_35709851;
                        boolean vsyncLeft = gs.f_70387569;
                        fr.m_07260289(this.mc, fr.f_99054304 + fr.m_28570376() - 2, fr.f_24716782 + 10);
                        fr.m_77579459(fr.f_99054304 + fr.m_28570376() - 2, fr.f_24716782 + 10);
                        this.check(
                           "Max Framerate slider: its left end is VSync, its right end Unlimited with VSync off",
                           atLeft == 0 && vsyncLeft && gs.f_35709851 >= C_92207510.f_94800606.m_82024153() && !gs.f_70387569,
                           "left " + atLeft + " vsync " + vsyncLeft + ", right " + gs.f_35709851 + " vsync " + gs.f_70387569
                        );
                     } else {
                        this.check("Max Framerate slider is listed", false, "");
                     }

                     GameOptionAccessor minAccess = (GameOptionAccessor)(Object)C_92207510.f_94800606;
                     GameSettingsFileAccessor fileAccess = (GameSettingsFileAccessor)gs;
                     File realFile = fileAccess.aetheris$optionsFile();
                     minAccess.aetheris$setValueMin(10.0F);
                     gs.f_70387569 = true;
                     gs.f_35709851 = 120;
                     fileAccess.aetheris$setOptionsFile(new File(this.mc.f_25803373, "aetheris-uitest-missing-options.txt"));

                     try {
                        gs.m_70449379();
                     } finally {
                        fileAccess.aetheris$setOptionsFile(realFile);
                     }

                     this.check(
                        "without options.txt: Max Framerate still has its VSync step, and starts at Unlimited without VSync",
                        minAccess.aetheris$valueMin() == 0.0F && !gs.f_70387569 && gs.f_35709851 >= C_92207510.f_94800606.m_82024153(),
                        "min " + minAccess.aetheris$valueMin() + ", vsync " + gs.f_70387569 + ", limit " + gs.f_35709851
                     );
                     minAccess.aetheris$setValueMin(0.0F);
                     gs.m_87206674(C_92207510.f_94800606, 0.0F);
                     this.mc.m_52715402(null);
                     this.waitMillis(1000L);
                  }
               );
            AloneChecks.fromVsync(this);
            this.steps.add(() -> {
               this.vsyncPresents0 = ArcFrame.presentsTotal();
               this.vsyncFrames0 = ArcFrame.framesRenderedTotal();
               this.waitMillis(2000L);
            });
            this.steps
               .add(
                  () -> {
                     int refresh = Display.getDesktopDisplayMode().getFrequency();
                     int fpsVsync = Minecraft.m_10005242();
                     if (ArcFrame.active()) {
                        long presents = ArcFrame.presentsTotal() - this.vsyncPresents0;
                        long frames = ArcFrame.framesRenderedTotal() - this.vsyncFrames0;
                        String mode = ArcFrame.describeRenderer();
                        boolean paced = fpsVsync > 0 && fpsVsync <= refresh * 1.15 + 3.0;
                        boolean everyFrame = frames > 0L && presents >= frames * 0.95;
                        this.check(
                           "VSync on D3D11: sync interval 1, every frame presented",
                           paced || mode.contains(" vsync") && everyFrame,
                           fpsVsync
                              + " FPS at "
                              + refresh
                              + " Hz, "
                              + presents
                              + " presents / "
                              + frames
                              + " frames, "
                              + (mode.contains(" vsync") ? "swapchain in vsync mode" : "swapchain not in vsync mode")
                        );
                     } else {
                        this.check(
                           "VSync sets the GL swap interval to 1",
                           glSwapInterval() == 1,
                           "interval " + glSwapInterval() + ", " + fpsVsync + " FPS at " + refresh + " Hz"
                        );
                     }

                     this.mc.f_58088711.m_87206674(C_92207510.f_94800606, C_92207510.f_94800606.m_82024153());
                     this.waitMillis(3000L);
                  }
               );
            this.steps.add(() -> {
               int refresh = Display.getDesktopDisplayMode().getFrequency();
               int fpsFree = Minecraft.m_10005242();
               this.check("Unlimited runs above the refresh rate", fpsFree > refresh * 1.5, fpsFree + " FPS at " + refresh + " Hz");
               this.mc.f_58088711.m_87206674(C_92207510.f_94800606, this.savedFramerate);
               this.waitFrames(10);
            });
            AloneChecks.to(this);
            this.steps.add(() -> {
               fps.resetSettings();
               fps.setEnabled(true);
               this.openMenuByKey();
            });
            this.steps.add(() -> {
               AetherisScreen m = this.menu();
               this.check("menu opens for the editor test", m != null, String.valueOf(this.mc.f_70816363));
               this.navTo(m, "General");
               this.waitFrames(10);
            });
            this.steps.add(() -> {
               this.clickRow("Open HUD Editor", 0);
               this.check("HUD editor opens from the General page", this.editor() != null, String.valueOf(this.mc.f_70816363));
               this.waitFrames(15);
            });
            this.steps
               .add(
                  () -> {
                     HudEditorScreen e = this.editor();
                     if (e != null) {
                        this.check(
                           "editor uses the vanilla HUD resolution",
                           e.getHudWidth() == AetherisClient.hud().resolution(this.mc).m_39119333()
                              && e.getHudHeight() == AetherisClient.hud().resolution(this.mc).m_16103615(),
                           "HUD space "
                              + e.getHudWidth()
                              + "x"
                              + e.getHudHeight()
                              + ", editor own space "
                              + e.f_05230747
                              + "x"
                              + e.f_07021018
                              + " @"
                              + e.getUiScale()
                        );
                        this.shotAfter("uitest-16-hud-editor.png", 15);
                     }
                  }
               );
            this.steps
               .add(
                  () -> {
                     HudEditorScreen e = this.editor();
                     HudElement el = this.fpsEl();
                     float l = el.left(e.getHudWidth());
                     float t = el.top(e.getHudHeight());
                     this.dragStartLeft = l;
                     this.dragStartTop = t;
                     float cx = l + el.scaledWidth() / 2.0F;
                     float cy = t + el.scaledHeight() / 2.0F;
                     this.dragHud(e, cx, cy, cx + 140.0F, cy + 90.0F);
                     float nl = el.left(e.getHudWidth());
                     float nt = el.top(e.getHudHeight());
                     this.check(
                        "drag moves the FPS counter",
                        near(nl, l + 140.0F, 1.5F) && near(nt, t + 90.0F, 1.5F),
                        "left " + f(l) + " -> " + f(nl) + " (want " + f(l + 140.0F) + "), top " + f(t) + " -> " + f(nt) + " (want " + f(t + 90.0F) + ")"
                     );
                     this.waitFrames(10);
                  }
               );
            this.steps.add(() -> this.shotAfter("uitest-17-editor-dragged.png", 8));
            this.steps.add(() -> {
               HudEditorScreen e = this.editor();
               HudElement el = this.fpsEl();
               float l = el.left(e.getHudWidth());
               float t = el.top(e.getHudHeight());
               float cx = l + el.scaledWidth() / 2.0F;
               float cy = t + el.scaledHeight() / 2.0F;
               this.dragHud(e, cx, cy, cx - l + 2.0F, cy);
               float nl = el.left(e.getHudWidth());
               this.check("snapping to the left screen edge", near(nl, 0.0F, 0.01F), "left=" + f(nl) + " (released 2 px from the edge)");
               this.waitFrames(5);
            });
            this.steps
               .add(
                  () -> {
                     HudEditorScreen e = this.editor();
                     HudElement el = this.fpsEl();
                     float l = el.left(e.getHudWidth());
                     float t = el.top(e.getHudHeight());
                     float cx = l + el.scaledWidth() / 2.0F;
                     float cy = t + el.scaledHeight() / 2.0F;
                     float target = e.getHudWidth() / 2.0F + 1.5F;
                     this.dragHud(e, cx, cy, target, cy + 40.0F);
                     float c = el.left(e.getHudWidth()) + el.scaledWidth() / 2.0F;
                     this.check(
                        "snapping to the screen centre",
                        near(c, e.getHudWidth() / 2.0F, 0.01F),
                        "centre x=" + f(c) + " (centre line " + f(e.getHudWidth() / 2.0F) + ")"
                     );
                     this.waitFrames(5);
                  }
               );
            this.steps.add(() -> this.shotAfter("uitest-18-editor-snapped-center.png", 8));
            this.steps.add(() -> {
               HudEditorScreen e = this.editor();
               HudElement el = this.fpsEl();
               float l = el.left(e.getHudWidth());
               float t = el.top(e.getHudHeight());
               float cx = l + el.scaledWidth() / 2.0F;
               float cy = t + el.scaledHeight() / 2.0F;
               this.dragHud(e, cx, cy, cx - 90.0F, cy + 20.0F);
               float nl = el.left(e.getHudWidth());
               this.check("no snapping away from the guides", near(nl, l - 90.0F, 1.5F), "left " + f(l) + " -> " + f(nl) + " (want " + f(l - 90.0F) + ")");
               this.waitFrames(5);
            });
            this.steps
               .add(
                  () -> {
                     HudEditorScreen e = this.editor();
                     HudElement el = this.fpsEl();
                     float l = el.left(e.getHudWidth());
                     float t = el.top(e.getHudHeight());
                     float rgt = l + el.scaledWidth();
                     float bot = t + el.scaledHeight();
                     float s0 = el.getScale();
                     float wantS = Math.max((el.scaledWidth() + 60.0F) / el.getWidth(), (el.scaledHeight() + 30.0F) / el.getHeight());
                     this.dragHud(e, rgt, bot, rgt + 60.0F, bot + 30.0F);
                     float nl = el.left(e.getHudWidth());
                     float nt = el.top(e.getHudHeight());
                     this.check(
                        "corner handle resizes",
                        near(el.getScale(), wantS, 0.08F) && el.getScale() > s0,
                        "scale " + f(s0) + " -> " + f(el.getScale()) + " (want " + f(wantS) + ")"
                     );
                     this.check(
                        "corner resize keeps the opposite corner fixed",
                        near(nl, l, 1.0F) && near(nt, t, 1.0F),
                        "top-left " + f(l) + "," + f(t) + " -> " + f(nl) + "," + f(nt)
                     );
                     this.waitFrames(10);
                  }
               );
            this.steps.add(() -> this.shotAfter("uitest-19-editor-resized.png", 8));
            this.steps.add(() -> {
               HudEditorScreen e = this.editor();
               HudElement el = this.fpsEl();
               float s0 = el.getScale();
               float cx = el.left(e.getHudWidth()) + el.scaledWidth() / 2.0F;
               float cy = el.top(e.getHudHeight()) + el.scaledHeight() / 2.0F;
               int ex = e.physXOfHud(cx);
               int ey = e.physYOfHud(cy);
               this.cursor(e, ex, ey);
               e.injectWheel(ex, ey, 120);
               this.check("wheel up enlarges", near(el.getScale(), s0 + 0.1F, 0.002F), "scale " + f(s0) + " -> " + f(el.getScale()));
               e.injectWheel(ex, ey, -120);
               e.injectWheel(ex, ey, -120);
               this.check("wheel down shrinks", near(el.getScale(), s0 - 0.1F, 0.002F), "scale -> " + f(el.getScale()) + " (want " + f(s0 - 0.1F) + ")");
               e.injectWheel(ex, ey, 120);
               this.waitSaved();
            });
            this.steps
               .add(
                  () -> {
                     HudElement el = this.fpsEl();
                     this.savedScale = el.getScale();
                     this.savedOffX = el.getOffsetX();
                     this.savedOffY = el.getOffsetY();
                     this.savedAnchor = el.getAnchor();
                     File cfg = this.core.config.getFile().toFile();

                     try {
                        JsonObject root = new JsonParser().parse(Files.readString(cfg.toPath())).getAsJsonObject();
                        JsonObject hud = root.getAsJsonObject("modules").getAsJsonObject("fps").getAsJsonObject("hud");
                        boolean ok = near(hud.get("scale").getAsFloat(), this.savedScale, 1.0E-4F)
                           && near(hud.get("x").getAsFloat(), this.savedOffX, 1.0E-5F)
                           && near(hud.get("y").getAsFloat(), this.savedOffY, 1.0E-5F)
                           && hud.get("anchor").getAsString().equals(this.savedAnchor.name());
                        this.check(
                           "HUD layout saved to config.json",
                           ok,
                           hud.toString() + " vs live " + this.savedAnchor + " " + this.savedOffX + "," + this.savedOffY + " x" + this.savedScale
                        );
                     } catch (Exception var7) {
                        this.check("HUD layout saved to config.json", false, var7.toString());
                     }

                     try {
                        AetherisCore fresh = new AetherisCore(this.core.config.getFile());
                        HudElement fe = fresh.fpsCounter.getElement();
                        this.check(
                           "HUD layout reloads from config.json",
                           fe.getAnchor() == this.savedAnchor
                              && near(fe.getScale(), this.savedScale, 1.0E-4F)
                              && near(fe.getOffsetX(), this.savedOffX, 1.0E-5F)
                              && near(fe.getOffsetY(), this.savedOffY, 1.0E-5F),
                           "reloaded " + fe.getAnchor() + " x" + fe.getScale()
                        );
                     } catch (Exception var6) {
                        this.check("HUD layout reloads from config.json", false, var6.toString());
                     }
                  }
               );
            this.steps.add(() -> {
               this.changeResolution(1280, 720);
               this.waitFrames(20);
            });
            this.steps
               .add(
                  () -> {
                     HudEditorScreen e = this.editor();
                     this.check("window resized", this.mc.f_31800787 == 1280 && this.mc.f_74192110 == 720, this.mc.f_31800787 + "x" + this.mc.f_74192110);
                     if (e == null) {
                        this.check("editor survives the resize", false, String.valueOf(this.mc.f_70816363));
                     } else {
                        this.check(
                           "editor rescales with the window",
                           near(e.getUiScale(), ScaledScreen.scaleFor(1280, 720), 0.001F),
                           "ui scale " + e.getUiScale() + ", HUD space " + e.getHudWidth() + "x" + e.getHudHeight() + " (factor " + e.getHudFactor() + ")"
                        );
                        HudElement el = this.fpsEl();
                        float l = el.left(e.getHudWidth());
                        float t = el.top(e.getHudHeight());
                        this.check(
                           "element stays on screen after the resize",
                           l >= -0.01F && t >= -0.01F && l + el.scaledWidth() <= e.getHudWidth() + 0.01F && t + el.scaledHeight() <= e.getHudHeight() + 0.01F,
                           "rect "
                              + f(l)
                              + ","
                              + f(t)
                              + " "
                              + f(el.scaledWidth())
                              + "x"
                              + f(el.scaledHeight())
                              + " in "
                              + e.getHudWidth()
                              + "x"
                              + e.getHudHeight()
                        );
                        this.check(
                           "stored layout unchanged by the resize",
                           el.getAnchor() == this.savedAnchor
                              && near(el.getOffsetX(), this.savedOffX, 1.0E-5F)
                              && near(el.getOffsetY(), this.savedOffY, 1.0E-5F)
                              && near(el.getScale(), this.savedScale, 1.0E-5F),
                           el.getAnchor() + " x" + el.getScale()
                        );
                        this.shotAfter("uitest-20-editor-720p.png", 10);
                     }
                  }
               );
            this.steps
               .add(
                  () -> {
                     HudEditorScreen e = this.editor();
                     HudElement el = this.fpsEl();
                     float l = el.left(e.getHudWidth());
                     float t = el.top(e.getHudHeight());
                     float cx = l + el.scaledWidth() / 2.0F;
                     float cy = t + el.scaledHeight() / 2.0F;
                     float dx = l > e.getHudWidth() / 2.0F ? -25.0F : 25.0F;
                     this.dragHud(e, cx, cy, cx + dx, cy + 15.0F);
                     float nl = el.left(e.getHudWidth());
                     this.check(
                        "drag still lands correctly at 720p",
                        near(nl, l + dx, 2.0F) || nl == 0.0F || near(nl + el.scaledWidth(), e.getHudWidth(), 0.01F),
                        "left " + f(l) + " -> " + f(nl) + " (want " + f(l + dx) + ")"
                     );
                     this.waitFrames(8);
                  }
               );
            this.steps.add(() -> this.shotAfter("uitest-21-editor-720p-dragged.png", 8));
            this.steps.add(() -> {
               this.changeResolution(this.initialW, this.initialH);
               this.waitFrames(20);
            });
            this.steps
               .add(
                  () -> {
                     this.check(
                        "window restored (the OS may clamp the height to the work area)",
                        this.mc.f_31800787 == this.initialW && Math.abs(this.mc.f_74192110 - this.initialH) <= 60,
                        this.mc.f_31800787 + "x" + this.mc.f_74192110 + " (started at " + this.initialW + "x" + this.initialH + ")"
                     );
                     this.checkRealSize("after resizing back");
                     HudEditorScreen e = this.editor();
                     if (e != null) {
                        HudElement el = this.fpsEl();
                        this.check(
                           "element on screen after resizing back",
                           el.left(e.getHudWidth()) >= -0.01F && el.left(e.getHudWidth()) + el.scaledWidth() <= e.getHudWidth() + 0.01F,
                           "left " + f(el.left(e.getHudWidth()))
                        );
                     }

                     this.shotAfter("uitest-22-editor-back-1080p.png", 8);
                  }
               );
            this.steps
               .add(
                  () -> {
                     HudEditorScreen e = this.editor();
                     HudElement el = this.fpsEl();
                     el.placeAt(20.0F, 60.0F, e.getHudWidth(), e.getHudHeight());
                     float cx = el.left(e.getHudWidth()) + el.scaledWidth() / 2.0F;
                     float cy = el.top(e.getHudHeight()) + el.scaledHeight() / 2.0F;
                     int ex = e.physXOfHud(cx);
                     int ey = e.physYOfHud(cy);
                     this.cursor(e, ex, ey);
                     e.injectMouseDown(ex, ey, 1);
                     e.injectMouseUp(ex, ey, 1);
                     boolean def = el.getAnchor() == Anchor.TOP_LEFT
                        && near(el.getScale(), 1.0F, 1.0E-5F)
                        && near(el.getOffsetX(), 0.006F, 1.0E-5F)
                        && near(el.getOffsetY(), 0.011F, 1.0E-5F);
                     this.check(
                        "right-click resets the element", def, el.getAnchor() + " " + f(el.getOffsetX()) + "," + f(el.getOffsetY()) + " x" + f(el.getScale())
                     );
                     this.waitFrames(8);
                  }
               );
            this.steps.add(() -> this.shotAfter("uitest-23-editor-reset.png", 8));
            String[] extras = new String[]{
               "armor_hud",
               "potion_hud",
               "held_item",
               "arrows",
               "cps",
               "keystrokes",
               "health_hud",
               "hunger_hud",
               "experience_hud",
               "item_use",
               "attack_distance",
               "coordinates",
               "direction",
               "speed",
               "clock",
               "sessiontime",
               "serveraddress",
               "memory",
               "biome",
               "playercount",
               "itemcounter",
               "packdisplay",
               "combo",
               "tps"
            };
            this.steps.add(() -> {
               for (String id : extras) {
                  Module extra = this.core.modules.get(id);
                  this.check("registered HUD " + id, extra instanceof HudModule && !extra.isEnabled() && extra.getSettings().size() >= 5, id);
                  if (extra != null) {
                     extra.setEnabled(true);
                  }
               }

               this.waitTicks(3);
            });
            this.steps.add(() -> this.shotAfter("uitest-23b-extra-huds.png", 4));
            this.steps.add(() -> {
               for (String id : extras) {
                  if (this.core.modules.get(id) instanceof HudModule extra) {
                     this.check("preview has size " + id, extra.getElement().getWidth() > 1.0F && extra.getElement().getHeight() > 1.0F, id);
                     extra.setEnabled(false);
                  }
               }
            });
            this.steps
               .add(
                  () -> {
                     HudEditorScreen e = this.editor();
                     HudElement el = this.fpsEl();
                     el.setScale(2.2F);
                     el.placeAt(200.0F, 120.0F, e.getHudWidth(), e.getHudHeight());
                     fps.layoutChanged();
                     this.clickUi(e.toolbarPoint(1), 0);
                     this.check(
                        "'Reset all' needs a second click",
                        !near(el.getScale(), 1.0F, 1.0E-5F) || el.getAnchor() != Anchor.TOP_LEFT,
                        el.getAnchor() + " x" + f(el.getScale())
                     );
                     this.clickUi(e.toolbarPoint(1), 0);
                     this.check(
                        "'Reset all' button resets the layout",
                        el.getAnchor() == Anchor.TOP_LEFT && near(el.getScale(), 1.0F, 1.0E-5F),
                        el.getAnchor() + " x" + f(el.getScale())
                     );
                     this.waitMillis(900L);
                  }
               );
            this.steps
               .add(
                  () -> {
                     try {
                        JsonObject root = new JsonParser().parse(Files.readString(this.core.config.getFile())).getAsJsonObject();
                        JsonObject hud = root.getAsJsonObject("modules").getAsJsonObject("fps").getAsJsonObject("hud");
                        this.check(
                           "reset is persisted",
                           near(hud.get("scale").getAsFloat(), 1.0F, 1.0E-5F) && hud.get("anchor").getAsString().equals("TOP_LEFT"),
                           hud.toString()
                        );
                     } catch (Exception var3x) {
                        this.check("reset is persisted", false, var3x.toString());
                     }

                     HudEditorScreen e = this.editor();
                     this.clickUi(e.toolbarPoint(2), 0);
                     this.check("Done returns to the menu", this.menu() != null, String.valueOf(this.mc.f_70816363));
                     this.waitFrames(10);
                  }
               );
            this.steps.add(() -> {
               AetherisScreen m = this.menu();
               if (m != null) {
                  this.clickUi(m.closeButtonPoint(), 0);
               }

               this.check("Close button closes the menu", this.mc.f_70816363 == null, String.valueOf(this.mc.f_70816363));
               this.waitFrames(5);
            });
            this.steps.add(() -> this.shotAfter("uitest-24-hud-final.png", 3));
            C_88708284[] saved = new C_88708284[6];
            this.steps
               .add(
                  () -> {
                     C_87542771 inventory = this.mc.f_28396371.f_29439708;
                     C_98888256[] gear = new C_98888256[]{
                        C_97448347.f_26066323, C_97448347.f_96083412, C_97448347.f_28179182, C_97448347.f_79843933, C_97448347.f_77207181
                     };

                     for (int i = 0; i < gear.length; i++) {
                        int slot = i == 4 ? inventory.f_13682807 : 36 + i;
                        saved[i] = inventory.m_87969967(slot);
                        C_88708284 stack = HurtTestScene.enchanted(gear[i]);
                        stack.m_88755881(stack.m_74550539() * (i + 1) / 6);
                        inventory.m_33431716(slot, stack);
                     }

                     saved[5] = inventory.m_87969967(19);
                     inventory.m_33431716(19, new C_88708284(C_97448347.f_33874951, 32));
                     this.mc.f_28396371.m_63240372(new C_30281404(C_26934808.f_83121517.f_00979005, 1800, 1));

                     for (String id : extras) {
                        this.core.modules.get(id).setEnabled(true);
                     }

                     this.core.modules.get("crosshair").setEnabled(true);
                     this.waitTicks(6);
                  }
               );
            this.steps.add(() -> this.shotAfter("uitest-24b-active-huds.png", 3));
            this.steps.add(() -> {
               AetherisScreen screen = new AetherisScreen(null);
               this.mc.m_52715402(screen);
               screen.openModule(this.core.modules.get("armor_hud"));
               this.waitMillis(300L);
            });
            this.steps.add(() -> this.shotAfter("uitest-24c-armor.png", 4));
            this.steps.add(() -> {
               this.check("armor preview opens", this.menu() != null && this.menu().getOpenModule() == this.core.modules.get("armor_hud"), "armor");
               HudElement armor = ((HudModule)this.core.modules.get("armor_hud")).getElement();
               Widgets.Slider scale = (Widgets.Slider)this.row("Scale");
               this.dragUi(scale.pointAt(0.16666666666666666), scale.pointAt(0.5));
               this.check("preview scale updates armor HUD", near(armor.getScale(), 2.2F, 0.051F), f(armor.getScale()));
               this.clickUi(scale.pointAt(0.5), 1);
               this.check("reset restores armor HUD scale", near(armor.getScale(), 1.0F, 1.0E-5F), f(armor.getScale()));
               this.mc.m_52715402(null);
               C_87542771 inventory = this.mc.f_28396371.f_29439708;

               for (int i = 0; i < 4; i++) {
                  inventory.m_33431716(36 + i, saved[i]);
               }

               inventory.m_33431716(inventory.f_13682807, saved[4]);
               inventory.m_33431716(19, saved[5]);
               this.mc.f_28396371.m_21027143(C_26934808.f_83121517.f_00979005);

               for (String id : extras) {
                  this.core.modules.get(id).setEnabled(false);
               }

               this.core.modules.get("crosshair").setEnabled(false);
            });
            this.buildMenuPageSteps();
            this.buildToggleSprintSteps();
            this.buildPingCounterSteps();
            this.buildFullbrightSteps();
            this.buildAnimationsSteps();
            this.buildFeatureSteps();
            this.buildMoreModuleSteps();
            new ModuleChecks(this).build();
            new FeatureChecks(this).build();
            new ReportedChecks(this).build();
            new SuggestedChecks(this).build();
            new WishChecks(this).build();
            new UserLogoChecks(this).build();
            new PackListChecks(this).build();
            new SoundChecks(this).build();
            new HudKeepChecks(this).build();
            new TextJoinChecks(this).build();
            new ShotChatChecks(this).build();
            new GuiScaleChecks(this).build(false);
            this.buildAccountSteps();
            this.buildClientMenuSteps();
            this.buildRecordingSteps();
            this.buildPackMakerSteps();
            this.buildMultiplayerSteps();
         } else {
            this.steps.add(() -> this.check("this version has a part '" + unknown + "'", false, "nothing was tested"));
         }
      }
   }

   private boolean profileHasCrosshair() {
      return StoredFile.of(this.testProfile()).newestJson(1).getAsJsonObject("modules").getAsJsonObject("crosshair").get("enabled").getAsBoolean();
   }

   private Path testProfile() {
      return this.core.profiles.getDirectory().resolve("uitest profile.json");
   }

   void shaderScreenSteps() {
      this.steps
         .add(
            () -> {
               this.check("'Shaders...' opens the Shaders screen", this.mc.f_70816363 instanceof ShadersScreen, String.valueOf(this.mc.f_70816363));
               if (this.mc.f_70816363 instanceof ShadersScreen ss) {
                  String[] labels = new String[]{
                     "Antialiasing", "Normal Map", "Specular Map", "Render Quality", "Shadow Quality", "Hand Depth", "Old Hand Light", "Old Lighting"
                  };
                  StringBuilder shown = new StringBuilder();
                  boolean all = true;

                  for (String l : labels) {
                     String v = ss.testSetting(l);
                     all &= v != null && !v.isEmpty();
                     shown.append(l).append('=').append(v).append(' ');
                  }

                  this.check("the Shaders screen shows OptiFine's 8 global shader settings", all, shown.toString().trim());
               }

               this.shotAfter("uitest-15c-shaders.png", 3);
            }
         );
      UiTestController.Step packOff = () -> {
         Shaders.notice = new Shaders.Notice(
            "Test Pack v1.0",
            "The game closed while it was compiling the shader pack Test Pack v1.0. The pack is off now, so that this does not happen at every start."
         );
         this.waitTicks(3);
      };
      this.steps.add(packOff);
      this.steps
         .add(
            () -> {
               String text = this.mc.f_70816363 instanceof ShadersScreen ? ((ShadersScreen)this.mc.f_70816363).testDialog() : null;
               this.check(
                  "a shader pack that was turned off is named in a dialog",
                  text != null && text.contains("Test Pack v1.0") && Shaders.notice == null,
                  String.valueOf(text)
               );
               this.shotAfter("uitest-15d-shader-pack-off.png", 12);
            }
         );
      this.steps.add(() -> {
         this.tapKey(1);
         this.waitTicks(3);
      });
      this.steps
         .add(
            () -> this.check(
               "Escape closes the dialog, not the Shaders screen",
               this.mc.f_70816363 instanceof ShadersScreen && ((ShadersScreen)this.mc.f_70816363).testDialog() == null,
               String.valueOf(this.mc.f_70816363)
            )
         );
      this.steps.add(packOff);
      this.steps
         .add(
            () -> {
               String before = Shaders.selected();
               boolean clicked = this.mc.f_70816363 instanceof ShadersScreen && ((ShadersScreen)this.mc.f_70816363).testDialogClick("Turn it on again");
               String after = Shaders.selected();
               this.check(
                  "one click in the dialog turns the pack on again",
                  clicked && before.isEmpty() && after.equals("Test Pack v1.0") && ((ShadersScreen)this.mc.f_70816363).testDialog() == null,
                  "clicked " + clicked + ", selected '" + before + "' then '" + after + "'"
               );
               Shaders.select(before);
               this.waitTicks(3);
            }
         );
   }

   private void buildMenuPageSteps() {
      Module crosshair = this.core.modules.get("crosshair");
      this.steps.add(() -> {
         this.crosshairBefore = crosshair.isEnabled();

         try {
            this.core.profiles.delete("uitest profile");
         } catch (IOException var3x) {
            this.check("old test profile removed", false, String.valueOf(var3x));
         }

         this.mc.m_52715402(new AetherisScreen(null));
         this.waitFrames(5);
      });
      this.steps
         .add(
            () -> {
               AetherisScreen m = this.menu();
               this.navTo(m, "Performance");
               this.check(
                  "Settings › Performance lists the performance options",
                  m.getPage() == AetherisScreen.Page.PERFORMANCE
                     && m.findRow("Limit FPS when unfocused") != null
                     && m.findRow("Entity distance") != null
                     && m.findRow("Open GUI key") == null,
                  String.valueOf(m.getPage())
               );
               this.navTo(m, "Controls");
               this.check(
                  "Settings › Controls lists the keys and raw input",
                  m.getPage() == AetherisScreen.Page.CONTROLS
                     && m.findRow("Open GUI key") != null
                     && m.findRow("Raw Mouse Input") != null
                     && m.findRow("Crosshair") != null,
                  String.valueOf(m.getPage())
               );
               m.injectKey('/', 53);

               for (char c : "entity".toCharArray()) {
                  m.injectKey(c, 0);
               }

               this.check(
                  "settings search finds an option from another page",
                  m.findRow("Entity distance") != null && m.findRow("Open GUI key") == null,
                  "query entity"
               );

               for (int i = 0; i < 6; i++) {
                  m.injectKey('\u0000', 14);
               }

               for (char c : "fog".toCharArray()) {
                  m.injectKey(c, 0);
               }

               this.check("settings search does not list video options (they are in Video Settings)", m.findRow("Fog") == null, "query fog");
               m.injectKey('\u0000', 1);
               this.waitFrames(3);
            }
         );
      this.steps
         .add(
            () -> {
               AetherisScreen m = this.menu();
               this.check(
                  "Escape clears the settings search",
                  m != null && m.findRow("Open GUI key") != null,
                  m == null ? String.valueOf(this.mc.f_70816363) : String.valueOf(m.getPage())
               );
               if (m != null) {
                  this.clickRow("Crosshair", 0);
                  this.waitFrames(3);
               }
            }
         );
      this.steps.add(() -> {
         this.tapKey(36);
         this.waitTicks(3);
      });
      this.steps.add(() -> {
         this.check("module key rebinds from Settings › Controls", crosshair.toggleKey.get() == 36, String.valueOf(crosshair.toggleKey.get()));
         this.shotAfter("uitest-13-controls-page.png", 5);
      });
      this.steps.add(() -> {
         this.mc.m_52715402(null);
         this.waitTicks(3);
      });
      this.steps.add(() -> {
         this.tapKey(36);
         this.waitTicks(3);
      });
      this.steps
         .add(
            () -> {
               this.check(
                  "module key toggles the module in game", crosshair.isEnabled() != this.crosshairBefore, this.crosshairBefore + " -> " + crosshair.isEnabled()
               );
               this.mc.m_52715402(new AetherisScreen(null));
               this.tapKey(36);
               this.waitTicks(3);
            }
         );
      this.steps.add(() -> {
         this.check("module key does nothing while a menu is open", crosshair.isEnabled() != this.crosshairBefore, String.valueOf(crosshair.isEnabled()));
         crosshair.toggleKey.set(0);
         crosshair.setEnabled(true);
         AetherisScreen m = this.menu();
         this.navTo(m, "Profiles");
         this.check("Profiles tab opens", m.getPage() == AetherisScreen.Page.PROFILES, String.valueOf(m.getPage()));
         this.clickRow("Name", 0);

         for (char c : "uitest profile".toCharArray()) {
            m.injectKey(c, 0);
         }

         this.clickRow("Save profile", 0);
         this.waitFrames(3);
      });
      this.steps.add(() -> {
         this.check("Save profile writes a named profile", this.core.profiles.exists("uitest profile"), "uitest profile");
         crosshair.setEnabled(false);
         int[] load = this.menu().profileLoadPoint("uitest profile");
         this.check("saved profile is listed", load != null, "uitest profile");
         if (load != null) {
            this.clickUi(load, 0);
         }

         this.waitFrames(3);
      });
      this.steps.add(() -> {
         this.check("Load restores the saved module state", crosshair.isEnabled(), String.valueOf(crosshair.isEnabled()));
         crosshair.setEnabled(false);
         this.clickUi(this.menu().profileSavePoint("uitest profile"), 0);
         this.waitFrames(3);
      });
      this.steps.add(() -> {
         crosshair.setEnabled(true);
         boolean kept = this.profileHasCrosshair();
         crosshair.setEnabled(false);
         this.clickUi(this.menu().profileSavePoint("uitest profile"), 0);
         boolean replaced = !this.profileHasCrosshair();
         this.check("a profile's Save replaces it on the second click", kept && replaced, kept + ", " + replaced);
         crosshair.setEnabled(true);
         this.shotAfter("uitest-14-profiles.png", 20);
      });
      this.steps.add(() -> {
         StoredFile.flushAll();

         try {
            this.holdingProfile = Files.newByteChannel(this.testProfile(), StandardOpenOption.READ, ExtendedOpenOption.NOSHARE_DELETE);
         } catch (IOException var4) {
            this.check("the test profile can be held open", false, String.valueOf(var4));
         }

         this.longestSave = 0L;

         for (int i = 0; i < 2; i++) {
            long t = System.nanoTime();
            this.clickUi(this.menu().profileSavePoint("uitest profile"), 0);
            this.longestSave = Math.max(this.longestSave, System.nanoTime() - t);
         }

         this.waitMillis(2600L);
      });
      this.steps.add(() -> {
         String problem = StoredFile.problem();
         this.check("saving a profile another program has open does not hold the game up", this.longestSave < 100000000L, this.longestSave / 1000L + " us");
         this.check("the menu says that it could not be saved yet", problem != null && problem.contains("uitest profile"), String.valueOf(problem));
         this.shotAfter("uitest-14b-profile-held.png", 3);
      });
      this.steps
         .add(
            () -> {
               try {
                  this.holdingProfile.close();
               } catch (IOException var2x) {
                  this.check("the test profile is let go", false, String.valueOf(var2x));
               }

               boolean kept = this.profileHasCrosshair();
               StoredFile.flushAll();
               this.check(
                  "it is saved once the other program lets go",
                  kept && this.profileHasCrosshair() && StoredFile.of(this.testProfile()).pending() == null && StoredFile.problem() == null,
                  String.valueOf(StoredFile.problem())
               );
            }
         );
      this.steps
         .add(
            () -> {
               crosshair.setEnabled(false);
               this.core.profiles.save("uitest odd");
               crosshair.setEnabled(true);
               this.core.profiles.save("uitest [odd]");
               JsonObject foreign = this.core.profiles.snapshot();
               foreign.getAsJsonObject("modules")
                  .getAsJsonObject("quickcommands")
                  .add("commands", new JsonParser().parse("[{\"key\": 65, \"text\": \"/uitest §4" + this.foreignCommand + "\"}]"));
               StoredFile.flushAll();

               try {
                  Files.writeString(this.core.profiles.getDirectory().resolve("uitest foreign.json"), foreign.toString());
               } catch (IOException var4) {
                  this.check("a foreign profile can be put into the folder", false, String.valueOf(var4));
               }

               crosshair.setEnabled(false);
               this.commandsBefore = Features.QUICK_COMMANDS.commands().size();
               this.clickUi(this.menu().tabPoint("Modules"), 0);
               this.navTo(this.menu(), "Profiles");
               this.waitFrames(3);
            }
         );
      this.steps
         .add(
            () -> {
               int[] load = this.menu().profileLoadPoint("uitest [odd]");
               if (load != null) {
                  this.clickUi(load, 0);
               }

               this.check("Load takes exactly the file shown, whatever its name", load != null && crosshair.isEnabled(), "uitest [odd]");

               try {
                  boolean deleted = this.core.profiles.delete("uitest [odd]");
                  this.check(
                     "Delete removes that file and not the one with the cleaned name",
                     deleted && !this.core.profiles.exists("uitest [odd]") && this.core.profiles.exists("uitest odd"),
                     ""
                  );
               } catch (IOException var4) {
                  this.check("Delete removes that file and not the one with the cleaned name", false, String.valueOf(var4));
               }

               crosshair.setEnabled(false);
               this.clickUi(this.menu().profileLoadPoint("uitest foreign"), 0);
               this.waitFrames(3);
            }
         );
      this.steps
         .add(
            () -> {
               this.check(
                  "a foreign profile with a chat command asks before anything is loaded",
                  this.menu().profileAnswerPoint(false) != null && !crosshair.isEnabled(),
                  ""
               );
               this.shotAfter("uitest-14c-profile-asks.png", 10);
            }
         );
      this.steps
         .add(
            () -> {
               this.clickUi(this.menu().profileAnswerPoint(false), 0);
               List<QuickCommands.Command> commands = Features.QUICK_COMMANDS.commands();
               this.check("Leave them off loads the rest and no command", crosshair.isEnabled() && commands.size() == this.commandsBefore, "");
               this.clickUi(this.menu().profileLoadPoint("uitest foreign"), 0);
               this.clickUi(this.menu().profileAnswerPoint(true), 0);
               this.check(
                  "Use them takes the command, without the section sign",
                  commands.size() == 1 && commands.get(0).text.get().equals("/uitest 4" + this.foreignCommand),
                  commands.size() + " commands"
               );

               while (!commands.isEmpty()) {
                  Features.QUICK_COMMANDS.remove(commands.get(0));
               }

               this.waitFrames(3);
            }
         );
      this.steps.add(() -> {
         try {
            this.core.profiles.delete("uitest profile");
            this.core.profiles.delete("uitest odd");
            this.core.profiles.delete("uitest foreign");
         } catch (IOException var3x) {
            this.check("test profile removed", false, String.valueOf(var3x));
         }

         crosshair.setEnabled(this.crosshairBefore);
         this.mc.m_52715402(null);
         this.waitTicks(2);
      });
      this.steps.add(() -> {
         int before = this.particleCount();
         this.spawnCrit();
         int on = this.particleCount() - before;
         this.core.modules.video.particleCrits.set(false);
         ParticleFilter.refresh(this.core.modules.video);
         before = this.particleCount();
         this.spawnCrit();
         int off = this.particleCount() - before;
         this.check("Particles page: Critical hits off spawns no crit particle, on spawns it", on == 1 && off == 0, "on +" + on + ", off +" + off);
         this.core.modules.video.particleCrits.set(true);
         ParticleFilter.refresh(this.core.modules.video);
         this.core.modules.video.animWater.set(false);
         this.waitTicks(2);
      });
      this.steps
         .add(
            () -> {
               if (!Opt.applied().contains("particlecollide")) {
                  this.check("Particle collision: the opt is applied", false, "applied " + Opt.applied());
               } else {
                  C_64041439 w = this.mc.f_26407825;
                  C_47540058 fx = this.mc
                     .f_49464910
                     .m_10518121(
                        C_53395757.f_80134774.m_95688027(),
                        this.mc.f_28396371.f_78826675,
                        this.mc.f_28396371.f_31030949 + 0.5,
                        this.mc.f_28396371.f_97691941 + 2.0,
                        0.0,
                        0.0,
                        0.0
                     );
                  if (fx == null) {
                     this.check("Particle collision: a particle to move", false, "no particle was made");
                  } else {
                     C_82690114 sweep = fx.m_41837471().m_92810883(0.0, -1.5, 0.0);
                     String[] plain = collisionBoxes(w, fx, sweep);
                     C_13860305 boat = new C_13860305(w, fx.f_78826675, fx.f_31030949 - 0.8, fx.f_97691941);
                     w.m_09670988(boat);
                     String[] withBoat = collisionBoxes(w, fx, sweep);
                     w.m_28736857(boat);
                     this.check(
                        "Particle collision: no entity search without boats or minecarts, same boxes",
                        "true".equals(plain[2]) && plain[0].equals(plain[1]) && !plain[0].isEmpty(),
                        "skipped " + plain[2] + ", opt " + plain[0] + ", vanilla " + plain[1]
                     );
                     this.check(
                        "Particle collision: a boat turns the search back on and its box is added",
                        "false".equals(withBoat[2]) && withBoat[0].equals(withBoat[1]) && withBoat[0].length() > plain[0].length(),
                        "skipped " + withBoat[2] + ", opt " + withBoat[0] + ", vanilla " + withBoat[1]
                     );
                     this.waitTicks(2);
                  }
               }
            }
         );
      this.buildParticlePackSteps();

      for (int round = 0; round < 16; round++) {
         int r = round;
         this.steps.add(() -> this.particleAirRound(r));
      }

      this.steps
         .add(
            () -> {
               long[] c = ParticleAir.testCounts();
               this.optIsOn("Particle moves in air", ParticleAir.offReason());
               this.check(
                  "Particle moves in air: same result as vanilla's move",
                  c[0] > 1000L && c[1] > 1000L && c[3] == c[0] && c[4] == 0L,
                  c[0] + " fast, " + c[1] + " with a block in reach, " + c[2] + " others, " + c[3] + " compared, " + c[4] + " different"
               );
               ParticleAir.test(false);
               this.airBlocks(null);
               this.mc.f_49464910.m_86295162(this.mc.f_26407825);
               this.waitTicks(2);
            }
         );
      this.steps.add(() -> new IdleStandChecks(this.mc, this::check).run());
      new SceneStandChecks(this).build();
      this.steps.add(this::lightChanges);
      if (LightCost.ON) {
         this.steps.add(this::lightCounter);
      }

      this.steps.add(() -> {
         if (!Opt.applied().contains("particleplayer")) {
            this.check("Particle players: the opt is applied", false, "applied " + Opt.applied());
         } else {
            String[] rx = this.closestPlayers();
            this.check("Particle players: same closest player as vanilla, ties and the two block edge included", "true".equals(rx[0]), rx[1]);
            this.waitTicks(2);
         }
      });
      this.steps
         .add(
            () -> {
               if (!Opt.applied().contains("chunkfill")) {
                  this.check("Chunk fill: the opt is applied", false, "applied " + Opt.applied());
               } else {
                  Minecraft mc = Minecraft.m_20213497();
                  String[] rx = ChunkFill.selfTest(
                     mc.f_26407825, C_45510667.m_80489169(mc.f_28396371.f_78826675) >> 4, C_45510667.m_80489169(mc.f_28396371.f_97691941) >> 4, 4
                  );
                  this.check("Chunk fill: same block counts and height maps as vanilla", "true".equals(rx[0]), rx[1]);
                  this.waitTicks(2);
               }
            }
         );
      this.steps.add(() -> {
         this.animWater0 = this.spriteFrame("minecraft:blocks/water_still");
         this.animLava0 = this.spriteFrame("minecraft:blocks/lava_still");
         this.waitTicks(40);
      });
      this.steps
         .add(
            () -> {
               int water = this.spriteFrame("minecraft:blocks/water_still");
               int lava = this.spriteFrame("minecraft:blocks/lava_still");
               this.check(
                  "Texture Animations: water off keeps its frame, lava still animates",
                  water == this.animWater0 && lava != this.animLava0,
                  "water " + this.animWater0 + " -> " + water + ", lava " + this.animLava0 + " -> " + lava
               );
               this.core.modules.video.animWater.set(true);
               this.core.modules.video.cloudHeight.set(200.0);
               float clouds = this.mc.f_26407825.f_00524883.m_46261785();
               this.core.modules.video.cloudHeight.reset();
               float cloudsDefault = this.mc.f_26407825.f_00524883.m_46261785();
               this.check("Details: Cloud height moves the cloud layer", clouds == 200.0F && cloudsDefault == 128.0F, clouds + " / default " + cloudsDefault);
               this.core.modules.video.leaves.set(VideoSettings.Leaves.FAST);
               this.waitTicks(3);
            }
         );
      this.steps.add(() -> {
         boolean fastSolid = C_53524147.f_47832045.m_57757663();
         this.core.modules.video.leaves.set(VideoSettings.Leaves.FANCY);
         this.leavesFastSolid = fastSolid;
         this.waitTicks(3);
      });
      this.steps
         .add(
            () -> {
               boolean fancySeeThrough = !C_53524147.f_47832045.m_57757663();
               this.check(
                  "Details: Leaves Fast are solid, Fancy see-through (chunks rebuilt)",
                  this.leavesFastSolid && fancySeeThrough,
                  "fast opaque " + this.leavesFastSolid + ", fancy opaque " + !fancySeeThrough
               );
               this.core.modules.video.leaves.reset();
               this.waitTicks(3);
            }
         );
      AloneChecks.fromZoom(this);
      this.steps.add(() -> {
         this.zoomSlot = this.mc.f_28396371.f_29439708.f_13682807;
         if (this.keysOk()) {
            KeyInjector.down(46);
         }

         this.waitMillis(600L);
      });
      this.steps
         .add(
            () -> {
               float level = Features.ZOOM.level();
               this.check("Zoom: holding C zooms in (4x by default, eased)", Math.abs(level - 4.0F) < 0.05F, "level " + f(level));
               boolean took = Features.ZOOM.scrolled(1);
               this.check(
                  "Zoom: the wheel adjusts the zoom while zoomed, the hotbar slot stays",
                  took && this.mc.f_28396371.f_29439708.f_13682807 == this.zoomSlot,
                  took + ", slot " + this.mc.f_28396371.f_29439708.f_13682807
               );
               this.waitMillis(600L);
            }
         );
      this.steps.add(() -> {
         float level = Features.ZOOM.level();
         this.check("Zoom: one notch in zooms 1.25x further", Math.abs(level - 5.0F) < 0.05F, "level " + f(level));
         if (this.keysOk()) {
            KeyInjector.up(46);
         }

         this.waitMillis(600L);
      });
      this.steps.add(() -> {
         float level = Features.ZOOM.level();
         boolean took = Features.ZOOM.scrolled(1);
         this.check("Zoom: releasing C zooms out; the wheel is the hotbar's again", level == 1.0F && !took, "level " + f(level) + ", wheel taken " + took);
         Zoom zoom = Features.ZOOM;
         zoom.speed.set(25.0);
         zoom.hand.set(false);
         if (this.keysOk()) {
            KeyInjector.down(46);
         }

         this.waitMillis(250L);
      });
      this.steps.add(() -> {
         Zoom zoom = Features.ZOOM;
         float level = zoom.level();
         this.check("Zoom: at 25% speed the zoom is still easing in after 0.25 s", level > 1.3F && level < 3.5F, "level " + f(level));
         this.check("Zoom: Show hand off leaves the hand out while zoomed", zoom.hideHand(), "level " + f(level));
         this.shotAfter("uitest-zoom-nohand.png", 2);
      });
      this.steps.add(() -> {
         if (this.keysOk()) {
            KeyInjector.up(46);
         }

         this.deadline = System.nanoTime() + 5000000000L;
         this.waitMillis(500L);
      });
      this.steps.add(() -> {
         Zoom zoom = Features.ZOOM;
         if (zoom.level() != 1.0F && System.nanoTime() < this.deadline) {
            this.stepIndex--;
            this.waitMillis(100L);
         } else {
            this.check("Zoom: the hand is back once zoomed out", !zoom.hideHand() && zoom.level() == 1.0F, "level " + f(zoom.level()));
            zoom.speed.set(400.0);
            if (this.keysOk()) {
               KeyInjector.down(46);
            }

            this.waitMillis(250L);
         }
      });
      this.steps.add(() -> {
         Zoom zoom = Features.ZOOM;
         float level = zoom.level();
         this.check("Zoom: at 400% speed the zoom has settled within 0.25 s", level > 3.95F, "level " + f(level));
         if (this.keysOk()) {
            KeyInjector.up(46);
         }

         this.waitMillis(400L);
      });
      AloneChecks.to(this);
      this.steps
         .add(
            () -> {
               Zoom zoom = Features.ZOOM;
               zoom.speed.reset();
               zoom.hand.reset();
               LowFire fire = Features.LOW_FIRE;
               float vanillaY = fire.flameY(-0.3F);
               fire.setEnabled(true);
               float lowY = fire.flameY(-0.3F);
               float alpha = fire.flameAlpha(0.9F);
               fire.setEnabled(false);
               this.check(
                  "Low Fire: flames 30% lower, vanilla when off",
                  near(vanillaY, -0.3F, 1.0E-6F) && near(lowY, -0.6F, 1.0E-6F) && near(alpha, 0.9F, 1.0E-6F),
                  "off " + f(vanillaY) + ", on " + f(lowY) + ", alpha " + f(alpha)
               );
               Features.HITBOXES.setEnabled(true);
               this.waitTicks(2);
            }
         );
      this.steps.add(() -> {
         boolean on = this.mc.m_64046137().m_06540705();
         Features.HITBOXES.setEnabled(false);
         this.hitboxesOn = on;
         this.waitTicks(2);
      });
      this.steps.add(() -> {
         boolean off = !this.mc.m_64046137().m_06540705();
         this.check("Hitboxes: on with the module, off again after it", this.hitboxesOn && off, "on " + this.hitboxesOn + ", off " + off);
         this.chatChecks();
         C_73166169 board = this.mc.f_26407825.m_63054104();
         this.sidebar = board.m_33408372("uitest", C_66561723.f_36934639);
         this.sidebar.m_54775007("Aetheris");
         String[] names = new String[]{"Kills: 3", "Mode: Solo", "aetheris.dev"};

         for (int i = 0; i < names.length; i++) {
            board.m_82461954(names[i], this.sidebar).m_75787907(names.length - i);
         }

         board.m_17466462(1, this.sidebar);
         Features.SCOREBOARD.setEnabled(true);
         this.mc.f_28235293.m_80802341(null, null, 0, 200, 0);
         this.mc.f_28235293.m_80802341("Victory", null, -1, -1, -1);
         this.mc.f_28235293.m_80802341(null, "Aetheris", -1, -1, -1);
         Features.TITLES.setEnabled(true);
         this.shotAfter("uitest-24-scoreboard-module.png", 3);
      });
      this.steps.add(() -> {
         Features.SCOREBOARD.setEnabled(false);
         Features.TITLES.setEnabled(false);
         this.shotAfter("uitest-24b-scoreboard-vanilla.png", 3);
      });
      this.steps.add(() -> {
         this.mc.f_28235293.m_80802341(null, null, -1, -1, -1);
         this.mc.f_26407825.m_63054104().m_17466462(0, this.sidebar);
         this.mc.f_28235293.m_27426891().m_10755339(new C_69136080("Aetheris header"));
         this.mc.f_28235293.m_27426891().m_89181476(new C_69136080("Aetheris footer"));
         Features.TAB_LIST.setEnabled(true);
         Features.TAB_LIST.header.set(false);
         if (this.keysOk()) {
            KeyInjector.down(15);
         }

         this.shotAfter("uitest-25-tablist-module.png", 5);
      });
      this.steps.add(() -> {
         boolean shown = this.mc.f_58088711.f_34423269.m_70603120();
         this.check("Tab list: held Tab shows the list", shown, "key down " + shown);
         Features.TAB_LIST.header.set(true);
         Features.TAB_LIST.setEnabled(false);
         this.shotAfter("uitest-25b-tablist-vanilla.png", 5);
      });
      this.steps.add(() -> {
         if (this.keysOk()) {
            KeyInjector.up(15);
         }

         this.mc.f_28235293.m_27426891().m_17236365();
         this.mc.f_26407825.m_63054104().m_17466462(0, null);
         this.ambienceChecks();
         this.waitTicks(2);
      });
      this.steps
         .add(
            () -> {
               this.mc.f_28235293.m_80802341(null, null, -1, -1, -1);
               this.mc.f_28235293.m_78505560();
               this.mc.f_26407825.m_63054104().m_17466462(1, null);
               this.mc.f_26407825.m_63054104().m_03546530(this.sidebar);
               this.check(
                  "Scoreboard: numbers hidden only while the module is on",
                  !Features.SCOREBOARD.isEnabled() && Features.SCOREBOARD.numbers(new int[]{1, 2, 3}),
                  "see uitest-24 screenshots"
               );
            }
         );
   }

   private void ambienceChecks() {
      Ambience ambience = Features.AMBIENCE;
      C_64041439 server = this.mc.m_37046522().m_54705229(0);
      float clientBefore = this.mc.f_26407825.m_15038091(1.0F);
      float serverBefore = server.m_15038091(1.0F);
      float rain = this.mc.f_26407825.m_77661568(1.0F);
      this.mc.f_26407825.m_04000603(1.0F);
      ambience.time.set(18000.0);
      ambience.weather.set(Ambience.Weather.CLEAR);
      ambience.setEnabled(true);
      float clientFixed = this.mc.f_26407825.m_15038091(1.0F);
      float expected = this.mc.f_26407825.f_00524883.m_49698348(18000L, 0.0F);
      float serverDuring = server.m_15038091(1.0F);
      float rainDuring = this.mc.f_26407825.m_77661568(1.0F);
      ambience.setEnabled(false);
      float rainAfter = this.mc.f_26407825.m_77661568(1.0F);
      float clientAfter = this.mc.f_26407825.m_15038091(1.0F);
      this.mc.f_26407825.m_04000603(rain);
      ambience.time.reset();
      ambience.weather.reset();
      this.check(
         "Ambience: midnight and clear skies on the client, server world untouched",
         near(clientFixed, expected, 1.0E-6F)
            && near(serverDuring, serverBefore, 0.01F)
            && rainDuring == 0.0F
            && rainAfter == 1.0F
            && near(clientAfter, clientBefore, 0.01F),
         "client "
            + f(clientBefore)
            + " -> "
            + f(clientFixed)
            + " (want "
            + f(expected)
            + ") -> "
            + f(clientAfter)
            + ", server "
            + f(serverBefore)
            + "/"
            + f(serverDuring)
            + ", rain "
            + f(rainDuring)
            + "/"
            + f(rainAfter)
      );
   }

   private void chatChecks() {
      Chat chat = Features.CHAT;
      C_51094326 gui = this.mc.f_28235293.m_20387035();

      List<C_46155730> lines;
      try {
         Field f = C_51094326.class.getDeclaredField("chatLines");
         f.setAccessible(true);
         lines = (List<C_46155730>)f.get(gui);
      } catch (ReflectiveOperationException var8) {
         this.check("Chat: lines readable", false, var8.toString());
         return;
      }

      boolean wasStack = chat.stack.get();
      boolean wasTime = chat.timestamps.get();

      for (int i = 0; i < 150; i++) {
         gui.m_01836522(new C_69136080("uitest history " + i));
      }

      this.check("Chat: unlimited history keeps more than vanilla's 100 lines", chat.isEnabled() && lines.size() >= 150, lines.size() + " lines");
      chat.stack.set(true);

      for (int i = 0; i < 3; i++) {
         gui.m_01836522(new C_69136080("uitest repeat"));
      }

      String top = lines.get(0).m_15183391().m_30058393();
      String below = lines.get(1).m_15183391().m_30058393();
      this.check(
         "Chat: three repeats stack into one line with (x3)",
         top.equals("uitest repeat (x3)") && below.equals("uitest history 149"),
         "'" + top + "' above '" + below + "'"
      );
      chat.stack.set(wasStack);
      chat.timestamps.set(true);
      gui.m_01836522(new C_69136080("uitest time"));
      top = lines.get(0).m_15183391().m_30058393();
      chat.timestamps.set(wasTime);
      this.check("Chat: timestamps put the time in front", top.matches("\\[\\d\\d:\\d\\d\\] uitest time"), "'" + top + "'");
      gui.m_41669221();
   }

   private int particleCount() {
      try {
         return Integer.parseInt(this.mc.f_49464910.m_34722691().trim());
      } catch (NumberFormatException var2) {
         return -1;
      }
   }

   private static String[] collisionBoxes(C_64041439 w, C_42232651 fx, C_82690114 sweep) {
      ParticleCollide.begin(w);
      boolean skipped = ParticleCollide.skip(w, fx);
      String inTick = boxes(w.m_96987242(fx, sweep));
      ParticleCollide.end();
      String vanilla = boxes(w.m_96987242(fx, sweep));
      return new String[]{inTick, vanilla, String.valueOf(skipped)};
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private String[] closestPlayers() {
      C_34399650 w = this.mc.f_26407825;
      double bx = Math.floor(this.mc.f_28396371.f_78826675) + 0.5;
      double by = Math.floor(this.mc.f_28396371.f_31030949);
      double bz = Math.floor(this.mc.f_28396371.f_97691941) + 6.5;
      double[][] at = new double[][]{{1.0, 0.0, 0.0}, {0.0, 0.0, 0.0}, {2.0, 0.0, 0.0}, {0.0, 0.0, 3.0}};
      int[] ids = new int[]{-900101, -900102, -900103, -900104};
      C_40996800[] added = new C_40996800[at.length];

      for (int i = 0; i < at.length; i++) {
         GameProfile profile = new GameProfile(UUID.nameUUIDFromBytes(("aetheris-uitest-" + i).getBytes(StandardCharsets.UTF_8)), "uitest" + i);
         C_54810664 p = new C_54810664(w, profile);
         p.m_03000503(bx + at[i][0], by + at[i][1], bz + at[i][2], 0.0F, 0.0F);
         w.m_34714727(ids[i], p);
         added[i] = p;
      }

      C_47540058 fx = this.mc.f_49464910.m_10518121(C_53395757.f_77407737.m_95688027(), bx, by + 1.0, bz, 0.0, 0.0, 0.0);
      int points = 0;
      int same = 0;
      int found = 0;
      int ties = 0;
      String first = "";
      boolean var30 = false /* VF: Semaphore variable */;

      String[] var37;
      label263: {
         try {
            var30 = true;
            if (fx == null) {
               var37 = new String[]{"false", "no cloud particle was made"};
               var30 = false;
               break label263;
            }

            List<double[]> pts = new ArrayList<>();

            for (double gx = -3.0; gx <= 5.0; gx += 0.25) {
               for (double gz = -2.5; gz <= 5.5; gz += 0.5) {
                  for (double gy = -0.5; gy <= 2.0; gy++) {
                     pts.add(new double[]{bx + gx, by + gy, bz + gz});
                  }
               }
            }

            pts.add(new double[]{bx + 0.5, by, bz});
            pts.add(new double[]{bx + 1.5, by, bz});
            pts.add(new double[]{bx + 2.0, by, bz + 3.0});
            pts.add(new double[]{bx - 2.0, by, bz + 3.0});
            pts.add(new double[]{Double.NaN, by, bz});
            pts.add(new double[]{bx, Double.NaN, bz});

            for (double[] p : pts) {
               fx.f_78826675 = p[0];
               fx.f_31030949 = p[1];
               fx.f_97691941 = p[2];
               ParticlePlayers.begin(w);
               C_40996800 fast = ParticlePlayers.closest(w, fx, 2.0);
               ParticlePlayers.end();
               C_40996800 vanilla = w.m_16246103(fx, 2.0);
               points++;
               if (fast == vanilla) {
                  same++;
               } else if (first.isEmpty()) {
                  first = String.format(
                     Locale.ROOT,
                     " first difference at %.2f %.2f %.2f: %s vs %s",
                     p[0] - bx,
                     p[1] - by,
                     p[2] - bz,
                     fast == null ? "none" : fast.m_98997855(),
                     vanilla == null ? "none" : vanilla.m_98997855()
                  );
               }

               if (vanilla != null) {
                  found++;
               }
            }

            fx.f_78826675 = bx + 0.5;
            fx.f_31030949 = by;
            fx.f_97691941 = bz;
            ParticlePlayers.begin(w);
            if (ParticlePlayers.closest(w, fx, 2.0) == added[0]) {
               ties++;
            }

            fx.f_78826675 = bx + 1.5;
            if (ParticlePlayers.closest(w, fx, 2.0) == added[0]) {
               ties++;
            }

            ParticlePlayers.end();
            var30 = false;
         } finally {
            if (var30) {
               if (fx != null) {
                  fx.m_96197347();
               }

               for (int id : ids) {
                  w.m_89704395(id);
               }
            }
         }

         if (fx != null) {
            fx.m_96197347();
         }

         for (int id : ids) {
            w.m_89704395(id);
         }

         boolean ok = points > 0 && same == points && found > points / 10 && found < points && ties == 2;
         return new String[]{
            String.valueOf(ok), same + " of " + points + " points the same, " + found + " with a player, ties to the earlier player " + ties + " of 2" + first
         };
      }

      if (fx != null) {
         fx.m_96197347();
      }

      for (int id : ids) {
         w.m_89704395(id);
      }

      return var37;
   }

   private static String boxes(List<C_82690114> list) {
      StringBuilder sb = new StringBuilder();

      for (C_82690114 b : list) {
         sb.append(b.f_87518512)
            .append(',')
            .append(b.f_80314167)
            .append(',')
            .append(b.f_85940458)
            .append(',')
            .append(b.f_89130367)
            .append(',')
            .append(b.f_98553650)
            .append(',')
            .append(b.f_24562106)
            .append(';');
      }

      return sb.toString();
   }

   private void airBlocks(Function<C_32594356, C_15815210> pick) {
      for (int i = 0; i < 150; i++) {
         C_32594356 d = new C_32594356(i % 5, i / 25, i / 5 % 5);
         this.mc.f_26407825.m_19433688(this.airAt.m_77833549(d), pick == null ? this.airBefore[i] : pick.apply(d));
      }
   }

   private void lightChanges() {
      LightSearches.pair(false);
      List<Long> vanilla = this.lightStory();
      LightSearches.pair(true);
      long before = LightSearches.testCount();
      List<Long> ours = this.lightStory();
      long answered = LightSearches.testCount() - before;
      if (!LightCost.ON) {
         this.optIsOn("Light search", LightSearches.offReason());
         this.check(
            "Light search: blocks placed and removed leave the same light",
            vanilla.equals(ours) && answered > 50L && new HashSet<>(vanilla).size() > 10,
            vanilla.size()
               + " changes, "
               + new HashSet<>(vanilla).size()
               + " different states of light, "
               + answered
               + " searches, "
               + (vanilla.equals(ours) ? "all the same" : "differ")
         );
      }
   }

   private List<Long> lightStory() {
      C_64041439 w = this.mc.f_26407825;
      C_32594356 at = new C_32594356(this.mc.f_28396371.f_78826675 + 6.0, this.mc.f_28396371.f_31030949 + 4.0, this.mc.f_28396371.f_97691941 + 6.0);
      C_81592558[] kinds = new C_81592558[]{
         C_53524147.f_54372102,
         C_53524147.f_55862445,
         C_53524147.f_49757434,
         C_53524147.f_21368115,
         C_53524147.f_47832045,
         C_53524147.f_43271121,
         C_53524147.f_01150505,
         C_53524147.f_75048302
      };
      List<Long> all = new ArrayList<>();

      for (int i = 0; i < 2 * kinds.length; i++) {
         boolean place = i < kinds.length;
         w.m_38188749(at.m_78204897(i % kinds.length % 3, i % kinds.length / 3, i % 2), place ? kinds[i].m_52891069() : C_53524147.f_11276734.m_52891069(), 2);
         long h = 1L;

         for (C_32594356 p : C_32594356.m_84075973(at.m_78204897(-20, -8, -20), at.m_78204897(20, 20, 20))) {
            h = h * 1000003L + w.m_15475075(C_92766678.f_02629467, p) * 16 + w.m_15475075(C_92766678.f_19924308, p);
         }

         all.add(h);
      }

      return all;
   }

   private void lightCounter() {
      C_64041439 w = this.mc.f_26407825;
      C_32594356 at = new C_32594356(this.mc.f_28396371.f_78826675, this.mc.f_28396371.f_31030949 + 12.0, this.mc.f_28396371.f_97691941);
      int sky = w.m_15475075(C_92766678.f_02629467, at);
      int block = w.m_15475075(C_92766678.f_19924308, at);
      w.m_35880932(C_92766678.f_02629467, at, 3);
      w.m_35880932(C_92766678.f_19924308, at, 9);
      long[] before = LightCost.testCounts(0);
      LightCost.jobStart(0, w, null);
      w.m_85064200(at);
      LightCost.jobEnd();
      long[] after = LightCost.testCounts(0);
      long[] n = new long[after.length];

      for (int i = 0; i < n.length; i++) {
         n[i] = after[i] - before[i];
      }

      boolean right = w.m_15475075(C_92766678.f_02629467, at) == sky && w.m_15475075(C_92766678.f_19924308, at) == block;
      this.check(
         "Light counter: two wrong values are found, counted and put right",
         right && n[0] == 2L && n[1] >= 2L && n[2] == 2L && n[3] >= 2L && n[3] >= n[4] && n[4] >= 2L,
         "light "
            + sky
            + " and "
            + block
            + (right ? " again" : " lost")
            + "; searches "
            + n[0]
            + ", visited "
            + n[1]
            + ", different "
            + n[2]
            + ", sections marked "
            + n[3]
            + ", needed "
            + n[4]
      );
   }

   private void keepAirBlocks() {
      this.airBefore = new C_15815210[150];

      for (int i = 0; i < 150; i++) {
         this.airBefore[i] = this.mc.f_26407825.m_77852500(this.airAt.m_78204897(i % 5, i / 25, i / 5 % 5));
      }
   }

   private void particleAirRound(int round) {
      C_15815210 air = C_53524147.f_11276734.m_52891069();
      C_15815210 stone = C_53524147.f_55862445.m_52891069();
      if (round == 0) {
         this.airAt = new C_32594356(this.mc.f_28396371.f_78826675 - 2.0, this.mc.f_28396371.f_31030949 + 3.0, this.mc.f_28396371.f_97691941 + 2.0);
         this.keepAirBlocks();
         ParticleAir.test(true);
      }

      C_53395757[] types = new C_53395757[]{
         C_53395757.f_62557606,
         C_53395757.f_85838187,
         C_53395757.f_87351005,
         C_53395757.f_05956287,
         C_53395757.f_77407737,
         C_53395757.f_80134774,
         C_53395757.f_31285650,
         C_53395757.f_81171346
      };
      Random random = new Random(round);

      for (int i = 0; i < 400; i++) {
         this.mc
            .f_49464910
            .m_10518121(
               types[i % types.length].m_95688027(),
               this.airAt.m_32364273() + random.nextDouble() * 5.0,
               this.airAt.m_62825721() + random.nextDouble() * 6.0,
               this.airAt.m_23514936() + random.nextDouble() * 5.0,
               random.nextGaussian() * 0.1,
               random.nextGaussian() * 0.1,
               random.nextGaussian() * 0.1,
               1
            );
      }

      switch (round % 4) {
         case 0:
            this.airBlocks(d -> d.m_62825721() == 0 ? stone : air);
            break;
         case 1:
            this.airBlocks(
               d -> d.m_32364273() == 2 && d.m_62825721() > 0
                  ? new C_81592558[]{C_53524147.f_47302624, C_53524147.f_45012908, C_53524147.f_43271121, C_53524147.f_39022749, C_53524147.f_31212988}[d.m_23514936()]
                     .m_52891069()
                  : air
            );
            break;
         case 2:
            this.airBlocks(d -> air);
            break;
         default:
            C_14917579 chunk = this.mc.f_26407825.m_41814513(this.airAt);
            C_56057114[] s = (C_56057114[])chunk.m_38475086().clone();

            for (int k = this.airAt.m_62825721() >> 4; k <= this.airAt.m_62825721() + 5 >> 4; k++) {
               C_56057114 n = new C_56057114(k << 4, true);
               if (s[k] != null) {
                  n.m_02455448((char[])s[k].m_62107772().clone());
                  n.m_80294759(s[k].m_43392600());
                  n.m_02853044(s[k].m_00079949());
               }

               for (int i = 0; i < 150; i++) {
                  C_32594356 p = this.airAt.m_78204897(i % 5, i / 25, i / 5 % 5);
                  if (p.m_62825721() >> 4 == k && p.m_32364273() >> 4 == chunk.f_61945954 && p.m_23514936() >> 4 == chunk.f_46577147 && i % 5 < 2) {
                     n.m_30778245(p.m_32364273() & 15, p.m_62825721() & 15, p.m_23514936() & 15, stone);
                  }
               }

               n.m_66489635();
               s[k] = n;
            }

            chunk.m_11372706(s);
      }

      this.waitTicks(3);
   }

   private void optIsOn(String name, String offReason) {
      this.check(
         name + ": the opt is in use",
         offReason == null,
         offReason == null ? "on" : "off: " + offReason + (offReason.contains("dev.aetheris.") ? " (check it against the opt, then add it to KNOWN)" : "")
      );
   }

   private void deadFault() {
      List<C_47540058> all = new ArrayList<>();

      for (int i = 0; i < 12; i++) {
         all.add(
            new C_21697872()
               .m_17974287(0, this.mc.f_26407825, this.mc.f_28396371.f_78826675, this.mc.f_28396371.f_31030949, this.mc.f_28396371.f_97691941, 0.0, 0.0, 0.0)
         );
      }

      List<Object> dead = List.of(all.get(2), all.get(5), all.get(6), all.get(11));
      DeadParticles.test(true, true);
      List<C_47540058> list = new ArrayList<>(all);
      DeadParticles.remove(list, dead);
      long noticed = DeadParticles.testCounts()[3];
      DeadParticles.test(true, false);
      list = new ArrayList<>(all);
      list.remove(all.get(2));
      DeadParticles.remove(list, dead);
      long[] c = DeadParticles.testCounts();
      this.check("Dead particles in order: a dead one left behind is noticed", noticed == 1L, noticed + " noticed");
      this.check(
         "Dead particles in order: one that changed its list does not hold the others up",
         list.size() == 8 && c[1] == 1L && c[3] == 0L,
         list.size() + " stay, " + c[1] + " by id, " + c[3] + " different"
      );
      DeadParticles.test(true, false);
      C_47540058 again = all.get(1);
      DeadParticles.added(again);
      boolean onBefore = DeadParticles.offReason() == null;
      DeadParticles.added(again);
      List<C_47540058> var11 = new ArrayList<>(all);
      var11.add(again);
      DeadParticles.remove(var11, List.of(again));
      c = DeadParticles.testCounts();
      this.check(
         "Dead particles in order: a particle added twice switches it off in the same tick",
         onBefore && DeadParticles.offReason() != null && var11.size() == 11 && c[0] == 0L && c[3] == 0L,
         var11.size() + " stay, " + c[0] + " lists in order, " + c[3] + " different"
      );
      DeadParticles.test(false, false);
   }

   private void buildParticlePackSteps() {
      this.steps.add(() -> ParticleList.pair(false));

      for (int round = 0; round < 12; round++) {
         int r = round;
         this.steps.add(() -> this.particlePackRound(r));
      }

      this.steps
         .add(
            () -> {
               long[] c = ParticlePack.testCounts();
               this.optIsOn("Packed particles", ParticlePack.offReason());
               this.optIsOn("Dead particles in order", DeadParticles.offReason());
               long[] dead = DeadParticles.testCounts();
               this.check(
                  "Dead particles in order: the same lists as vanilla's",
                  dead[0] > 10L && dead[2] > 50L && dead[3] == 0L,
                  dead[2] + " particles from " + dead[0] + " lists, " + dead[1] + " of them with some left over, " + dead[3] + " different"
               );
               this.deadFault();
               this.check(
                  "Packed particles: same vertices and light as from the particles themselves",
                  c[0] > 10000L && c[1] > 100L && c[2] == c[0] + c[1] && c[3] == 0L,
                  c[0] + " drawn from records, " + c[1] + " from their objects, " + c[2] + " compared, " + c[3] + " lists different"
               );
               ParticlePack.test(true);
            }
         );

      for (int round = 0; round < 6; round++) {
         this.steps.add(() -> {
            if (ParticlePack.testCounts()[3] == 0L && this.packProbe != null) {
               this.packProbe.m_92890268(this.packProbe.m_44703648() > 0.5F ? 0.1F : 0.9F, 0.5F, 0.5F);
            }

            this.waitFrames(2);
         });
      }

      this.steps.add(() -> {
         long[] c = ParticlePack.testCounts();
         this.check("Packed particles: the comparison notices a changed particle", c[3] > 0L, c[3] + " lists different");
         ParticlePack.test(false);
         this.packProbe = null;
         this.mc.f_49464910.m_86295162(this.mc.f_26407825);
         ParticleList.pair(true);
         this.waitTicks(2);
      });

      for (int round = 0; round < 12; round++) {
         int r = round;
         this.steps.add(() -> {
            if (ArcFrame.full()) {
               this.particlePackRound(r);
            }
         });
      }

      this.steps
         .add(
            () -> {
               if (ArcFrame.full()) {
                  long[] c = ParticlePack.testCounts();
                  String off = ParticleList.offReason();
                  this.check("Particles in the renderer: in use", off == null, off == null ? "on" : off);
                  this.check(
                     "Particles in the renderer: the same quads as from the particles themselves",
                     c[4] > 10000L && c[4] == c[0] && c[1] == 0L && c[2] == c[4] && c[3] == 0L,
                     c[4]
                        + " drawn from the renderer's records, "
                        + c[0]
                        + " from any, "
                        + c[1]
                        + " from their objects, "
                        + c[2]
                        + " compared, "
                        + c[3]
                        + " lists different"
                  );
                  long followed = ParticlePack.testFollowed();
                  if (followed >= 0L) {
                     this.check("Particles in the renderer: the records of a tick come from the thread behind it", followed > 0L, followed + " lists");
                  }

                  ParticlePack.test(true);
               }
            }
         );

      for (int round = 0; round < 6; round++) {
         this.steps.add(() -> {
            if (ParticlePack.testCounts()[3] == 0L && this.packProbe != null) {
               this.packProbe.m_92890268(this.packProbe.m_44703648() > 0.5F ? 0.1F : 0.9F, 0.5F, 0.5F);
            }

            this.waitFrames(2);
         });
      }

      this.steps.add(() -> {
         if (ArcFrame.full()) {
            long[] c = ParticlePack.testCounts();
            this.check("Particles in the renderer: the comparison notices a changed particle", c[3] > 0L, c[3] + " lists different");
         }

         ParticlePack.test(false);
         this.packProbe = null;
         this.mc.f_49464910.m_86295162(this.mc.f_26407825);
         this.waitTicks(2);
      });
   }

   private void particlePackRound(int round) {
      C_94584382 look = this.mc.f_28396371.m_95361306(1.0F);
      double x = this.mc.f_28396371.f_78826675 + look.f_96140729 * 4.0;
      double y = this.mc.f_28396371.f_31030949 + this.mc.f_28396371.m_75246573() + look.f_95060918 * 4.0;
      double z = this.mc.f_28396371.f_97691941 + look.f_88390642 * 4.0;
      C_32594356 lamp = new C_32594356(x, y + 2.0, z);
      if (round == 0) {
         ParticlePack.test(true);
         DeadParticles.test(true, false);
      }

      if (round == 9) {
         this.mc.f_49464910.m_86295162(this.mc.f_26407825);
      }

      for (C_53395757 type : C_53395757.values()) {
         int[] args = new int[type.m_29480625()];
         if (args.length > 0) {
            args[0] = 1;
         }

         for (int i = 0; i < 4; i++) {
            C_47540058 fx = this.mc.f_49464910.m_10518121(type.m_95688027(), x + i * 0.4 - 0.6, y + i * 0.2 - 0.3, z, 0.02 * i, 0.03, 0.01, args);
            if (fx != null && i == 1) {
               fx.m_92890268(0.3F, 0.6F, 0.9F);
            }

            if (fx != null && type == C_53395757.f_62557606 && i == 2) {
               this.packProbe = fx;
               if (round == 6) {
                  fx.m_32426142(0.5F);
               }
            }
         }
      }

      if (round == 3 || round == 5) {
         this.mc.f_26407825.m_19433688(lamp, round == 3 ? C_53524147.f_54372102.m_52891069() : C_53524147.f_11276734.m_52891069());
      }

      if (round == 7) {
         for (int i = 0; i < 4100; i++) {
            this.mc.f_49464910.m_10518121(C_53395757.f_62557606.m_95688027(), x + i % 40 * 0.05 - 1.0, y + i / 40 * 0.02 - 1.0, z, 0.0, 0.0, 0.0);
         }
      }

      if (round % 2 == 0) {
         this.waitFrames(3);
      } else {
         this.waitTicks(3);
      }
   }

   private void spawnCrit() {
      this.mc
         .f_48619021
         .m_90456491(
            C_53395757.f_80134774.m_95688027(),
            true,
            this.mc.f_28396371.f_78826675,
            this.mc.f_28396371.f_31030949 + 1.0,
            this.mc.f_28396371.f_97691941 + 2.0,
            0.0,
            0.0,
            0.0
         );
   }

   private int spriteFrame(String name) {
      C_74688326 sprite = this.mc.m_62864302().m_09307214(name);
      return ((TextureAtlasSpriteAccessor)sprite).aetheris$frameCounter();
   }

   private void buildMoreModuleSteps() {
      BossBar boss = Features.BOSS_BAR;
      ItemSize size = Features.ITEM_SIZE;
      CustomGlint glint = Features.CUSTOM_GLINT;
      ItemPhysics physics = Features.ITEM_PHYSICS;
      ChunkBorders borders = Features.CHUNK_BORDERS;
      HitColor hit = Features.HIT_COLOR;
      AutoGG gg = Features.AUTO_GG;
      this.steps.add(() -> {
         this.mc.f_28396371.f_03549461 = 0.0F;
         C_93010634.f_04281774 = "Ui Boss";
         C_93010634.f_54671275 = 0.5F;
         C_93010634.f_91711528 = 1000000;
         boss.setEnabled(true);
         this.shotAfter("uitest-60-bossbar.png", 3);
      });
      this.steps.add(() -> {
         int left = C_93010634.f_91711528;
         this.check("Boss Bar: vanilla's frame timer still runs while the module draws", left > 0 && left < 1000000, left + " frames left");
         float w = boss.getElement().getWidth();
         float h = boss.getElement().getHeight();
         this.check("Boss Bar: the element is the bar with its name above", w == 182.0F && h == 15.0F, w + " x " + h);
         boss.setEnabled(false);
         C_93010634.f_91711528 = 1000000;
         this.shotAfter("uitest-60b-bossbar-vanilla.png", 3);
      });
      this.steps.add(() -> {
         C_93010634.f_91711528 = 0;
         C_93010634.f_04281774 = null;
         boss.resetSettings();
         this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = HurtTestScene.enchanted(C_97448347.f_77207181);
         size.size.set(150.0);
         size.x.set(-20.0);
         size.y.set(10.0);
         size.setEnabled(true);
         glint.color.set(-13566112);
         glint.speed.set(0.0);
         glint.setEnabled(true);
         this.waitTicks(10);
      });
      this.steps.add(() -> this.shotAfter("uitest-61-itemsize-glint.png", 3));
      this.steps
         .add(
            () -> {
               size.swingSpeed.set(200.0);
               int fast = size.swingTicks(6);
               size.swingSpeed.set(50.0);
               int slow = size.swingTicks(6);
               this.check("Item Size: swing speed changes the local swing length", fast == 3 && slow == 12, fast + " / " + slow);
               this.check(
                  "Custom Glint: the item glint takes the chosen colour",
                  glint.itemColor(-8372020) == -13566112,
                  Integer.toHexString(glint.itemColor(-8372020))
               );
               this.check("Custom Glint: armour glint is the colour at 76%", near(glint.armorChannel(1, 0.19F), 0.76F, 0.001F), f(glint.armorChannel(1, 0.19F)));
               size.resetSettings();
               glint.resetSettings();
               this.check(
                  "Item Size and Custom Glint off: vanilla values",
                  size.swingTicks(6) == 6 && glint.itemColor(-8372020) == -8372020 && glint.itemTime(1234L) == 1234L,
                  ""
               );
               this.shotAfter("uitest-61b-item-vanilla.png", 3);
            }
         );
      this.steps
         .add(
            () -> {
               this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = null;
               C_70668269 server = this.mc.m_37046522().m_54705229(0);
               double yaw = Math.toRadians(this.mc.f_28396371.f_80130373);
               double fx = -Math.sin(yaw);
               double fz = Math.cos(yaw);
               C_88708284[] stacks = new C_88708284[]{
                  new C_88708284(C_97448347.f_74174800), new C_88708284(C_53524147.f_20454299), new C_88708284(C_97448347.f_38743102, 12)
               };
               this.physicsItems.clear();

               for (int i = 0; i < stacks.length; i++) {
                  double side = (i - 1) * 0.9;
                  C_06774341 e = new C_06774341(
                     server,
                     this.mc.f_28396371.f_78826675 + fx * 2.6 - fz * side,
                     this.mc.f_28396371.f_31030949 + 0.5,
                     this.mc.f_28396371.f_97691941 + fz * 2.6 + fx * side,
                     stacks[i]
                  );
                  e.f_24826402 = e.f_35148123 = e.f_21201587 = 0.0;
                  e.m_86927822();
                  e.m_53614114();
                  server.m_09670988(e);
                  this.physicsItems.add(e);
               }

               this.mc.f_28396371.f_03549461 = 40.0F;
               physics.setEnabled(true);
               this.waitTicks(40);
            }
         );
      this.steps.add(() -> {
         int seen = 0;

         for (C_42232651 e : this.mc.f_26407825.f_97717459) {
            if (e instanceof C_06774341 && e.m_22973163(this.mc.f_28396371) < 5.0F) {
               seen++;
            }
         }

         this.check("Item Physics test: the dropped stacks reached the client", seen >= 3, seen + " items");
         this.shotAfter("uitest-62-item-physics.png", 3);
      });
      this.steps.add(() -> {
         physics.setEnabled(false);
         this.shotAfter("uitest-62b-items-vanilla.png", 3);
      });
      this.steps.add(() -> {
         for (C_06774341 e : this.physicsItems) {
            e.m_96197347();
         }

         this.physicsItems.clear();
         physics.resetSettings();
         this.mc.f_28396371.f_03549461 = 25.0F;
         borders.setEnabled(true);
         this.shotAfter("uitest-63-chunk-borders.png", 3);
      });
      this.steps.add(() -> {
         borders.resetSettings();
         hit.color.set(-2144288513);
         hit.setEnabled(true);
         this.waitTicks(2);
      });
      this.steps
         .add(
            () -> {
               this.check(
                  "Hit Color: the renderers get the chosen colour",
                  near(HurtTint.r, 0.1882353F, 0.001F) && near(HurtTint.b, 1.0F, 0.001F) && near(HurtTint.a, 0.5019608F, 0.001F),
                  f(HurtTint.r) + "," + f(HurtTint.g) + "," + f(HurtTint.b) + "," + f(HurtTint.a)
               );
               this.mc.f_58088711.f_33865429 = 2;
               this.mc.f_28396371.f_03549461 = 10.0F;
               this.mc.f_28396371.f_08273840 = 1000000;
               this.mc.f_28396371.f_51635995 = 1000;
               this.shotAfter("uitest-64-hit-color.png", 3);
            }
         );
      this.steps.add(() -> {
         hit.resetSettings();
         this.waitTicks(2);
      });
      this.steps.add(() -> {
         this.check("Hit Color off: vanilla's red at 30%", HurtTint.r == 1.0F && HurtTint.g == 0.0F && HurtTint.a == 0.3F, "");
         this.shotAfter("uitest-64b-hit-vanilla.png", 3);
      });
      this.steps.add(() -> {
         this.mc.f_28396371.f_51635995 = 0;
         this.mc.f_28396371.f_08273840 = 10;
         this.mc.f_58088711.f_33865429 = this.perspectiveBefore;
         this.mc.f_28396371.f_03549461 = 0.0F;
         AutoGG.testAnyServer = true;
         gg.clearForTest();
         gg.delay.set(0.0);
         gg.setEnabled(true);
         gg.onChat(this.mc, "[MVP+] Someone: 1st Killer - me - 9");
         gg.tick(this.mc);
         boolean chatIgnored = gg.lastSent() == null;
         gg.onChat(this.mc, "                        1st Killer - [MVP+] Someone - 9");
         gg.tick(this.mc);
         boolean sent = "gg".equals(gg.lastSent());
         gg.clearForTest();
         gg.onChat(this.mc, "                     Winner: Red");
         gg.tick(this.mc);
         boolean second = "gg".equals(gg.lastSent());
         gg.onChat(this.mc, "                     2nd Killer - Other - 4");
         this.check("Auto GG: a player typing the words does not count", chatIgnored, "");
         this.check("Auto GG: a centred end-of-game line sends the message once", sent && second, sent + " / " + second);
         AutoGG.testAnyServer = false;
         gg.clearForTest();
         gg.onChat(this.mc, "                        1st Killer - [MVP+] Someone - 9");
         gg.tick(this.mc);
         this.check("Auto GG: only on Hypixel", gg.lastSent() == null, "local world");
         gg.resetSettings();
         this.core.modules.video.signText.set(16.0);
         this.waitTicks(2);
      });
      this.steps.add(() -> {
         double limited = SignTextCache.textDistanceSq();
         this.core.modules.video.signText.reset();
         this.waitTicks(2);
         this.check("Sign text distance reaches the sign renderer", limited == 256.0, String.valueOf(limited));
      });
      this.steps
         .add(
            () -> {
               double back = SignTextCache.textDistanceSq();
               this.check("Sign text distance Default draws text as far as the sign", back == Double.POSITIVE_INFINITY, String.valueOf(back));
               Waypoints wp = Features.WAYPOINTS;
               wp.setEnabled(true);

               for (WaypointStore.Waypoint p : new ArrayList<>(wp.current(this.mc))) {
                  wp.remove(this.mc, p);
               }

               WaypointStore.Waypoint here = wp.addHere(this.mc, "Base");
               boolean atPlayer = here != null
                  && here.x == C_45510667.m_80489169(this.mc.f_28396371.f_78826675)
                  && here.z == C_45510667.m_80489169(this.mc.f_28396371.f_97691941)
                  && here.dimension == this.mc.f_28396371.f_11819711;
               this.check("Waypoints: Add puts a point at the player's block", atPlayer, here == null ? "none" : here.x + "," + here.y + "," + here.z);
               if (here != null) {
                  wp.remove(this.mc, here);
               }

               String world = Waypoints.worldKey(this.mc);
               double yaw = Math.toRadians(this.mc.f_28396371.f_80130373);
               int bx = C_45510667.m_80489169(this.mc.f_28396371.f_78826675);
               int by = C_45510667.m_80489169(this.mc.f_28396371.f_31030949);
               int bz = C_45510667.m_80489169(this.mc.f_28396371.f_97691941);
               wp.store
                  .add(
                     world,
                     new WaypointStore.Waypoint(
                        "Far point",
                        bx + (int)Math.round(-Math.sin(yaw - 0.25) * 40.0),
                        by,
                        bz + (int)Math.round(Math.cos(yaw - 0.25) * 40.0),
                        this.mc.f_28396371.f_11819711,
                        16106818
                     )
                  );
               wp.store
                  .add(
                     world,
                     new WaypointStore.Waypoint(
                        "Near point",
                        bx + (int)Math.round(-Math.sin(yaw + 0.35) * 12.0),
                        by,
                        bz + (int)Math.round(Math.cos(yaw + 0.35) * 12.0),
                        this.mc.f_28396371.f_11819711,
                        4906624
                     )
                  );
               this.mc.f_28396371.f_03549461 = 5.0F;
               this.shotAfter("uitest-65-waypoints.png", 3);
            }
         );
      this.steps
         .add(
            () -> {
               Path saved = this.core.config.getFile().toAbsolutePath().getParent().resolve("waypoints.json");
               Features.WAYPOINTS.store.flush();

               String text;
               try {
                  text = Files.readString(saved);
               } catch (IOException var4x) {
                  text = "";
               }

               this.check(
                  "Waypoints: saved for this world",
                  text.contains("Far point") && text.contains("Near point") && text.contains("singleplayer/"),
                  saved.getFileName().toString()
               );
               AetherisScreen screen = new AetherisScreen(null);
               this.mc.m_52715402(screen);
               screen.openModule(Features.WAYPOINTS);
               this.waitMillis(300L);
            }
         );
      this.steps.add(() -> {
         if (this.menu() != null) {
            this.menu().scrollToEnd();
         }

         this.shotAfter("uitest-66-waypoints-page.png", 4);
      });
      this.steps.add(() -> {
         Waypoints wp = Features.WAYPOINTS;
         Widgets.Widget far = this.row("Far point");
         this.check("Waypoints page lists the world's points", far != null && this.row("Near point") != null, "");
         this.shotAfter("uitest-66b-waypoints-reduced.png", 4);
         this.mc.f_58088711.f_03906757 = true;
      });
      this.steps.add(() -> {
         Waypoints wp = Features.WAYPOINTS;
         Widgets.Widget far = this.row("Far point");
         this.mc.f_58088711.f_03906757 = false;
         if (far != null) {
            int cy = far.y + far.height() / 2;
            far.mouseDown(far.x + far.w - 67, cy, 0);
            boolean hidden = !wp.current(this.mc).get(0).visible;
            far.mouseDown(far.x + far.w - 31, cy, 0);
            int afterOne = wp.current(this.mc).size();
            far.mouseDown(far.x + far.w - 31, cy, 0);
            int afterTwo = wp.current(this.mc).size();
            this.check("Waypoints page: the eye hides a point", hidden, "");
            this.check("Waypoints page: delete needs a second click", afterOne == 2 && afterTwo == 1, afterOne + " -> " + afterTwo);
         }

         this.mc.m_52715402(null);

         for (WaypointStore.Waypoint p : new ArrayList<>(wp.current(this.mc))) {
            wp.remove(this.mc, p);
         }

         wp.resetSettings();
         this.mc.f_28396371.f_03549461 = 0.0F;
      });
      this.buildPostEffectSteps();
      this.buildFullscreenModeSteps();
      this.buildMenuOpacitySteps();
      this.buildFrameEndSteps();
      this.buildInventoryModelSteps();
      this.buildHiddenBossSteps();
      new CullEffectChecks(this).build();
      new VanillaStateChecks(this).build();
      this.buildRenderScaleSteps();
      this.buildMipmapFilterSteps();
      this.buildAntialiasingSteps();
   }

   void withoutMobs() {
      this.steps.add(() -> {
         this.difficultyBefore = this.mc.f_26407825.m_94969461();
         C_29144146 server = this.mc.m_37046522();
         server.m_78135006(() -> {
            server.m_92698909(C_57526564.f_55214254);
            C_49202226 player = server.m_49852985().m_26937057(this.mc.f_28396371.m_90846921());

            for (Object o : new ArrayList<>(player.f_94306729.f_97717459)) {
               if (o instanceof C_21461336 mob && mob.m_22973163(player) < 64.0) {
                  mob.m_96197347();
               }
            }
         });
         this.waitTicks(20);
      });
   }

   void mobsAgain() {
      this.steps.add(() -> {
         C_29144146 server = this.mc.m_37046522();
         server.m_78135006(() -> server.m_92698909(this.difficultyBefore));
      });
   }

   String mobsNear() {
      int n = 0;

      for (Object o : this.mc.f_26407825.f_97717459) {
         if (o instanceof C_21461336 mob && mob.m_22973163(this.mc.f_28396371) < 64.0) {
            n++;
         }
      }

      return n + " mobs near";
   }

   private void buildPostEffectSteps() {
      this.steps.add(() -> {
         VideoSettings video = this.core.modules.video;
         PostEffects.resetForTest();
         this.mc.f_28396371.f_03549461 = -30.0F;
         video.saturation.set(0.0);
         this.postShot = new File(new File(this.mc.f_25803373, "screenshots"), "uitest-67-saturation-0.png");

         try {
            Files.deleteIfExists(this.postShot.toPath());
         } catch (IOException var3) {
         }

         this.shotAfter(this.postShot.getName(), 3);
         this.deadline = System.nanoTime() + 5000000000L;
      });
      this.steps
         .add(
            () -> {
               BufferedImage image = null;
               if (this.postShot.isFile()) {
                  try {
                     image = ImageIO.read(this.postShot);
                  } catch (IOException var8) {
                  }
               }

               if (image == null && System.nanoTime() < this.deadline) {
                  this.stepIndex--;
                  this.waitMillis(50L);
               } else {
                  int worst = -1;
                  if (image != null) {
                     worst = 0;

                     for (int ix = 0; ix < 9; ix++) {
                        int rgb = image.getRGB(image.getWidth() * (35 + ix * 4) / 100, image.getHeight() / 6);
                        int r = rgb >> 16 & 0xFF;
                        int g = rgb >> 8 & 0xFF;
                        int b = rgb & 0xFF;
                        worst = Math.max(worst, Math.abs(r - g) + Math.abs(g - b));
                     }
                  }

                  this.check("Saturation 0% turns the world grey", worst >= 0 && worst <= 6, "colour spread " + worst);
                  this.check(
                     "Saturation runs the post pass",
                     PostEffects.frames > 0L && PostEffects.lastSaturation == 0.0F && (!CompatRecorder.full() || CompatRecorder.postsTotal() > 0L),
                     PostEffects.frames + " frames, " + CompatRecorder.postsTotal() + " ARC posts"
                  );
                  this.core.modules.video.saturation.set(160.0);
                  this.core.modules.video.contrast.set(130.0);
                  this.shotAfter("uitest-67b-saturation-160-contrast-130.png", 3);
               }
            }
         );
      this.steps.add(() -> {
         this.core.modules.video.saturation.reset();
         this.core.modules.video.contrast.reset();
         this.mc.f_28396371.f_03549461 = 0.0F;
         PostEffects.resetForTest();
         this.waitTicks(3);
      });
      this.steps.add(() -> {
         this.check("Neutral colour, no blur: the post pass is skipped", PostEffects.frames == 0L, PostEffects.frames + " frames");
         this.check("Motion Blur off: no pass of it", WorldBlur.motions == 0L && WorldBlur.means == 0L, WorldBlur.motions + " and " + WorldBlur.means);
         Features.MOTION_BLUR.setEnabled(true);
         Features.MOTION_BLUR.length.set(33.0);
         this.waitTicks(2);
      });

      for (BlurStyle style : BlurStyle.values()) {
         this.steps.add(() -> {
            Features.MOTION_BLUR.style.set(style);
            WorldBlur.resetForTest();
         });

         for (int i = 0; i < 6; i++) {
            this.steps.add(() -> {
               this.mc.f_28396371.f_80130373 += 12.0F;
               this.waitTicks(1);
            });
         }

         this.steps
            .add(
               () -> {
                  boolean means = style != BlurStyle.CAMERA;
                  this.check(
                     "Motion Blur, " + style + ": blurs a turn",
                     WorldBlur.motions > 0L && WorldBlur.means > 0L == means && WorldBlur.lastWay > 5.0F,
                     WorldBlur.motions
                        + " camera passes, "
                        + WorldBlur.means
                        + " means, "
                        + f(WorldBlur.lastWay)
                        + " px, "
                        + WorldBlur.lastSamples
                        + " moments twice"
                  );
                  this.mc.f_28396371.f_80130373 += 12.0F;
                  this.shotAfter("uitest-68-motion-blur-" + style.name().toLowerCase(Locale.ROOT) + ".png", 1);
               }
            );
      }

      this.steps.add(() -> {
         Features.MOTION_BLUR.style.set(BlurStyle.CAMERA);
         Features.MOTION_BLUR.turning.set(0.0);
         Features.MOTION_BLUR.moving.set(0.0);
         WorldBlur.resetForTest();
         this.mc.f_28396371.f_80130373 += 12.0F;
         this.waitTicks(2);
      });
      this.steps
         .add(
            () -> {
               this.check(
                  "Motion Blur, neither turning nor moving: no pass of it",
                  WorldBlur.motions == 0L && WorldBlur.lastWay == 0.0F,
                  WorldBlur.motions + " camera passes"
               );
               Features.MOTION_BLUR.turning.reset();
               Features.MOTION_BLUR.moving.reset();
               this.waitTicks(3);
            }
         );
      this.steps.add(() -> {
         WorldBlur.clearForTest();
         this.mc.f_58088711.f_33865429 = 1;
         this.waitTicks(2);
      });
      this.steps.add(() -> {
         this.check("Motion Blur, another perspective: no smear", WorldBlur.motions == 0L && WorldBlur.longestWay < 1.0F, f(WorldBlur.longestWay) + " px");
         this.mc.f_58088711.f_33865429 = 0;
         this.waitTicks(1);
      });
      this.steps.add(() -> {
         Features.MOTION_BLUR.resetSettings();
         Features.MOTION_BLUR.setEnabled(false);
         this.core.modules.client.menuBlur.set(true);
         this.core.modules.client.menuBlurStrength.set(8.0);
         PostEffects.resetForTest();
         this.mc.m_52715402(new C_63704535());
         this.waitTicks(4);
      });
      this.steps.add(() -> {
         this.check("Menu blur leaves chat sharp", PostEffects.frames == 0L, PostEffects.frames + " frames");
         this.mc.m_52715402(new C_55401126());
         this.waitMillis(300L);
      });
      this.steps.add(() -> {
         float expect = Math.min(8.0F, 8.0F * this.mc.f_74192110 / 1080.0F);
         this.check("Menu blur behind the pause menu", near(PostEffects.lastBlur, expect, 0.01F), f(PostEffects.lastBlur) + " px");
         this.shotAfter("uitest-69-menu-blur.png", 3);
      });
      this.steps.add(() -> {
         this.mc.m_52715402(null);
         this.core.modules.client.menuBlur.reset();
         this.core.modules.client.menuBlurStrength.reset();
         this.waitTicks(2);
      });
      this.steps.add(() -> {
         this.savedRenderDistance = this.mc.f_58088711.f_97289845;
         this.mc.f_58088711.f_97289845 = 4;
         this.mc.f_28396371.f_03549461 = -12.0F;
         CloudFog.lastEnd = -1.0F;
         this.shotAfter("uitest-70-clouds-render-distance.png", 3);
      });
      this.steps.add(() -> {
         this.check("Cloud distance Render distance keeps vanilla's cloud fog", CloudFog.lastEnd == 0.0F, f(CloudFog.lastEnd));
         this.core.modules.video.cloudDistance.set(16.0);
         this.shotAfter("uitest-70b-clouds-16-chunks.png", 3);
      });
      this.steps.add(() -> {
         this.check("Cloud distance 16 chunks fogs clouds at 256 blocks", CloudFog.lastEnd == 256.0F, f(CloudFog.lastEnd));
         this.core.modules.video.cloudDistance.reset();
         this.mc.f_58088711.f_97289845 = this.savedRenderDistance;
         this.mc.f_28396371.f_03549461 = 0.0F;
         this.waitTicks(2);
      });
   }

   BufferedImage postShotOrRetry() {
      BufferedImage image = null;
      if (this.postShot.isFile()) {
         try {
            image = ImageIO.read(this.postShot);
         } catch (IOException var3) {
         }
      }

      if (image == null && System.nanoTime() < this.deadline) {
         this.stepIndex--;
         this.waitMillis(50L);
      }

      return image;
   }

   void postShotNamed(String name) {
      this.postShot = new File(new File(this.mc.f_25803373, "screenshots"), name);

      try {
         Files.deleteIfExists(this.postShot.toPath());
      } catch (IOException var3) {
      }

      this.shotAfter(name, 3);
      this.deadline = System.nanoTime() + 5000000000L;
   }

   private int[] menuShadePixel(BufferedImage image) {
      if (image == null) {
         return new int[]{-1, -1, -1};
      } else {
         int rgb = image.getRGB(image.getWidth() * 4 / 100, image.getHeight() * 35 / 100);
         return new int[]{rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF};
      }
   }

   private void buildFrameEndSteps() {
      HudModule keys = (HudModule)this.core.modules.get("keystrokes");
      HudElement quarter = keys.getElement();
      int[][] sky = new int[1][];
      boolean[] lit = new boolean[1];
      int cloudsBefore = this.mc.f_58088711.f_03019041;
      this.steps.add(() -> {
         this.mc.f_58088711.f_03019041 = 0;
         this.mc.f_28396371.f_03549461 = -30.0F;
         this.mc.f_28396371.f_45219594 = -30.0F;
         this.core.modules.client.menuOpacity.set(0.0);
         this.mc.m_52715402(new C_80147496(this.mc.f_28396371.f_29439708, new C_22967193("Chest", false, 27)) {
            @Override
            public void m_93956703(int mouseX, int mouseY, float partialTicks) {
               super.m_93956703(mouseX, mouseY, partialTicks);
               lit[0] = UiTestController.itemLights();
            }
         });
         this.postShotNamed("uitest-frame-end-mark.png");
      });
      this.steps.add(() -> {
         BufferedImage image = this.postShotOrRetry();
         if (image != null || System.nanoTime() >= this.deadline) {
            sky[0] = this.menuShadePixel(image);
            this.check("the corner mark finds a place beside a chest", CornerMark.shown(), String.valueOf(this.mc.f_70816363));
            keys.setEnabled(true);
            quarter.setScale(4.0F);
            this.waitFrames(5);
         }
      });
      this.steps.add(() -> {
         C_43718703 sr = AetherisClient.hud().resolution(this.mc);
         float w = sr.m_39119333();
         float h = sr.m_16103615();
         quarter.placeAt(w - quarter.scaledWidth(), h - quarter.scaledHeight(), w, h);
         this.postShotNamed("uitest-frame-end-no-mark.png");
      });
      this.steps
         .add(
            () -> {
               BufferedImage image = this.postShotOrRetry();
               if (image != null || System.nanoTime() >= this.deadline) {
                  int[] c = this.menuShadePixel(image);
                  this.check(
                     "a full lower right quarter leaves the corner mark out, and the game goes on",
                     !CornerMark.shown(),
                     quarter.scaledWidth() + "x" + quarter.scaledHeight()
                  );
                  this.check(
                     "a chest ends with the item lights on, and its frame with them off, without the mark too",
                     lit[0] && !itemLights(),
                     "on after the chest " + lit[0] + ", at the end of the frame " + itemLights()
                  );
                  int[] s = sky[0];
                  this.check(
                     "the sky beside a chest has the same colour without the mark",
                     c[2] >= 100 && Math.abs(c[0] - s[0]) <= 3 && Math.abs(c[1] - s[1]) <= 3 && Math.abs(c[2] - s[2]) <= 3,
                     s[0] + "," + s[1] + "," + s[2] + " with the mark, " + c[0] + "," + c[1] + "," + c[2] + " without"
                  );
                  keys.resetSettings();
                  quarter.reset();
                  this.core.modules.client.menuOpacity.reset();
                  this.mc.f_58088711.f_03019041 = cloudsBefore;
                  this.mc.m_52715402(null);
                  this.mc.f_28396371.f_25936683 = this.mc.f_28396371.f_67740326;
                  this.mc.f_28396371.f_03549461 = 0.0F;
                  this.waitTicks(2);
               }
            }
         );
   }

   private static boolean itemLights() {
      return ArcFrame.full() ? CompatGl.lighting() : GL11.glIsEnabled(2896);
   }

   private static boolean depthTest() {
      return ArcFrame.full() ? CompatGl.depthTest() : GL11.glIsEnabled(2929);
   }

   private void buildInventoryModelSteps() {
      HudModule armor = (HudModule)this.core.modules.get("armor_hud");
      boolean before = armor.isEnabled();
      C_88708284[] worn = new C_88708284[4];
      int[][] model = new int[3][];
      UiTestController.StillInventory[] screen = new UiTestController.StillInventory[1];
      C_57526564[] difficulty = new C_57526564[1];
      this.steps.add(() -> {
         difficulty[0] = this.mc.f_26407825.m_94969461();
         this.difficulty(C_57526564.f_55214254);
         this.gameMode(C_36868821.f_41548459);
         this.waitTicks(10);
      });
      this.steps.add(() -> {
         C_88708284[] slots = this.mc.f_28396371.f_29439708.f_52412003;
         C_98888256[] iron = new C_98888256[]{C_97448347.f_01813703, C_97448347.f_38604565, C_97448347.f_28179182, C_97448347.f_21812242};

         for (int i = 0; i < 4; i++) {
            worn[i] = slots[i];
            slots[i] = new C_88708284(iron[i]);
         }

         armor.setEnabled(false);
      });
      String[] names = new String[]{"uitest-inventory-no-icons.png", "uitest-inventory-icons.png", "uitest-inventory-no-depth.png"};

      for (int k = 0; k < 3; k++) {
         int shot = k;
         this.steps.add(() -> {
            armor.setEnabled(shot == 1);
            screen[0] = new UiTestController.StillInventory(this.mc.f_28396371, shot == 2);
            this.mc.m_52715402(screen[0]);
            this.waitTicks(3);
         });
         this.steps.add(() -> this.postShotNamed(names[shot]));
         this.steps
            .add(
               () -> {
                  BufferedImage image = this.postShotOrRetry();
                  if (image != null || System.nanoTime() >= this.deadline) {
                     model[shot] = this.playerBox(image);
                     if (shot == 1) {
                        this.check(
                           "a screen starts with the depth test on, also after item icons in the HUD",
                           screen[0].depthBefore && armor.getElement().scaledWidth() > 16.0F,
                           "depth test " + screen[0].depthBefore + ", Armor HUD " + armor.getElement().scaledWidth() + " wide"
                        );
                     }
                  }
               }
            );
      }

      this.steps
         .add(
            () -> {
               int icons = different(model[0], model[1]);
               this.check(
                  "the player in the inventory looks the same with Armor HUD on",
                  icons == 0,
                  icons + " of " + (model[0] == null ? 0 : model[0].length) + " pixels different"
               );
               int without = different(model[0], model[2]);
               this.check("the comparison would notice a missing depth test", model[2] != null && without > 100, without + " pixels different without one");

               for (int i = 0; i < 4; i++) {
                  this.mc.f_28396371.f_29439708.f_52412003[i] = worn[i];
               }

               armor.resetSettings();
               armor.setEnabled(before);
               this.mc.m_52715402(null);
               this.gameMode(C_36868821.f_11202516);
               this.difficulty(difficulty[0]);
               this.waitTicks(10);
            }
         );
   }

   private void buildHiddenBossSteps() {
      C_21461336[] mobs = new C_21461336[2];
      Map<C_32594356, C_15815210> before = new LinkedHashMap<>();
      float[] looked = new float[2];
      this.steps.add(() -> {
         C_57778754 player = this.mc.f_28396371;
         looked[0] = player.f_80130373;
         looked[1] = player.f_03549461;
         player.f_80130373 = player.f_74900774 = 0.0F;
         player.f_03549461 = player.f_45219594 = 0.0F;
         C_32594356 feet = new C_32594356(player.f_78826675, player.f_31030949 + 0.5, player.f_97691941);

         for (int x = -6; x <= 6; x++) {
            for (int y = 0; y < 8; y++) {
               C_32594356 pos = feet.m_78204897(x, y, 5);
               before.put(pos, this.mc.f_26407825.m_77852500(pos));
               this.mc.f_26407825.m_19433688(pos, C_53524147.f_55862445.m_52891069());
            }
         }

         mobs[0] = new C_27321163(this.mc.f_26407825);
         mobs[1] = new C_87105418(this.mc.f_26407825);

         for (int i = 0; i < 2; i++) {
            mobs[i].m_42239683(true);
            mobs[i].m_12877971(player.f_78826675 - 1.0 + i * 3, player.f_31030949, player.f_97691941 + 14.0, 180.0F, 0.0F);
            this.mc.f_26407825.m_34714727(-7100 - i, mobs[i]);
         }

         mobs[0].m_19867908("A line of text");
         this.waitTicks(20);
      });
      this.steps.add(() -> {
         C_93010634.f_91711528 = 0;
         C_93010634.f_04281774 = null;
         this.waitFrames(250);
      });
      this.steps.add(() -> this.shotAfter("uitest-boss-hidden.png", 3));
      this.steps
         .add(
            () -> {
               boolean hidden = ((CullFlag)mobs[1]).aetheris$isOccluded();
               int left = C_93010634.f_91711528;
               String text = C_93010634.f_04281774;
               this.check(
                  "a wither behind a wall keeps the boss bar and its text",
                  hidden && left > 90 && text != null && text.contains("A line of text"),
                  "pig hidden " + hidden + ", " + left + " frames left, text " + text
               );

               for (C_21461336 mob : mobs) {
                  this.mc.f_26407825.m_89704395(mob.m_27036738());
               }

               for (Entry<C_32594356, C_15815210> e : before.entrySet()) {
                  this.mc.f_26407825.m_19433688(e.getKey(), e.getValue());
               }

               C_93010634.f_91711528 = 0;
               C_93010634.f_04281774 = null;
               this.mc.f_28396371.f_80130373 = looked[0];
               this.mc.f_28396371.f_03549461 = looked[1];
               this.waitTicks(2);
            }
         );
   }

   void noCreatures() {
      C_29144146 server = this.mc.m_37046522();
      server.m_78135006(() -> {
         for (C_70668269 world : server.f_58488472) {
            world.m_18124683().m_96008584("doMobSpawning", "false");

            for (Object e : new ArrayList<>(world.f_97717459)) {
               if (e instanceof C_21461336 creature) {
                  creature.m_96197347();
               }
            }
         }
      });
   }

   private void difficulty(C_57526564 difficulty) {
      C_29144146 server = this.mc.m_37046522();
      server.m_78135006(() -> server.m_92698909(difficulty));
   }

   private void gameMode(C_36868821 mode) {
      C_29144146 server = this.mc.m_37046522();
      server.m_78135006(() -> server.m_49852985().m_26937057(this.mc.f_28396371.m_90846921()).m_51816941(mode));
   }

   private int[] playerBox(BufferedImage image) {
      if (image != null && this.mc.f_70816363 instanceof GuiContainerAccessor c) {
         int var4 = new C_43718703(this.mc).m_51467571();
         return image.getRGB((c.aetheris$guiLeft() + 26) * var4, (c.aetheris$guiTop() + 8) * var4, 50 * var4, 69 * var4, null, 0, 50 * var4);
      } else {
         return null;
      }
   }

   private static int different(int[] a, int[] b) {
      if (a != null && b != null && a.length == b.length) {
         int n = 0;

         for (int i = 0; i < a.length; i++) {
            if (Math.abs((a[i] >> 16 & 0xFF) - (b[i] >> 16 & 0xFF)) > 3
               || Math.abs((a[i] >> 8 & 0xFF) - (b[i] >> 8 & 0xFF)) > 3
               || Math.abs((a[i] & 0xFF) - (b[i] & 0xFF)) > 3) {
               n++;
            }
         }

         return n;
      } else {
         return Integer.MAX_VALUE;
      }
   }

   private void buildMenuOpacitySteps() {
      this.steps.add(() -> {
         this.mc.f_28396371.f_03549461 = -30.0F;
         this.mc.f_28396371.f_45219594 = -30.0F;
         this.core.modules.client.clientMenus.set(false);
         this.core.modules.client.menuOpacity.set(100.0);
         this.mc.m_52715402(new C_55401126());
         this.postShotNamed("uitest-72-menu-opacity-100.png");
      });
      this.steps
         .add(
            () -> {
               BufferedImage image = this.postShotOrRetry();
               if (image != null || System.nanoTime() >= this.deadline) {
                  int[] c = this.menuShadePixel(image);
                  this.check(
                     "Menu background opacity 100% hides the world",
                     Math.abs(c[0] - 16) <= 3 && Math.abs(c[1] - 16) <= 3 && Math.abs(c[2] - 16) <= 3,
                     c[0] + "," + c[1] + "," + c[2]
                  );
                  this.core.modules.client.menuOpacity.set(0.0);
                  this.postShotNamed("uitest-72b-menu-opacity-0.png");
               }
            }
         );
      this.steps
         .add(
            () -> {
               BufferedImage image = this.postShotOrRetry();
               if (image != null || System.nanoTime() >= this.deadline) {
                  int[] c = this.menuShadePixel(image);
                  this.check("Menu background opacity 0% shows the sky as it is", c[2] >= 150 && c[2] > c[0], c[0] + "," + c[1] + "," + c[2]);
                  this.core.modules.client.menuOpacity.reset();
                  int top = Backdrop.colour(-1072689136);
                  int bottom = Backdrop.colour(-804253680);
                  this.check(
                     "Menu background opacity default 60% is lighter than vanilla's shade",
                     top == -1710223344 && bottom == -1508896752,
                     Integer.toHexString(top) + " " + Integer.toHexString(bottom)
                  );
                  this.core.modules.client.menuOpacity.set(75.0);
                  top = Backdrop.colour(-1072689136);
                  bottom = Backdrop.colour(-804253680);
                  int own = Backdrop.colour(-1610349305);
                  this.check(
                     "Menu background opacity 75% keeps vanilla's and the client's shades",
                     top == -1072689136 && bottom == -804253680 && own == -1610349305,
                     Integer.toHexString(top) + " " + Integer.toHexString(bottom) + " " + Integer.toHexString(own)
                  );
                  this.core.modules.client.menuOpacity.reset();
                  this.core.modules.client.clientMenus.reset();
                  this.mc.m_52715402(null);
                  this.mc.f_28396371.f_03549461 = 0.0F;
                  this.waitTicks(2);
               }
            }
         );
   }

   private float glFreshTextureAnisotropy(float value) {
      int prev = GL11.glGetInteger(32873);
      int fresh = GL11.glGenTextures();
      GL11.glBindTexture(3553, fresh);
      GL11.glTexParameterf(3553, 34046, value);
      float read = GL11.glGetTexParameterf(3553, 34046);
      GL11.glBindTexture(3553, prev);
      GL11.glDeleteTextures(fresh);
      return read;
   }

   private float[] atlasFilters() {
      int atlas = this.mc.m_62864302().m_94041999();
      if (TextureMirror.active) {
         float[] f = TextureMirror.recordedFilters(atlas);
         return f == null ? new float[]{-1.0F, -1.0F} : f;
      } else {
         int prev = GL11.glGetInteger(32873);
         GL11.glBindTexture(3553, atlas);
         float min = GL11.glGetTexParameteri(3553, 10241);
         float aniso = MipmapFilter.glAnisotropic() ? GL11.glGetTexParameterf(3553, 34046) : 1.0F;
         GL11.glBindTexture(3553, prev);
         return new float[]{min, aniso};
      }
   }

   private void buildMipmapFilterSteps() {
      this.steps.add(() -> {
         if (this.mc.f_58088711.f_91103671 == 0) {
            this.skipped("mipmap type and anisotropy", "Mipmap Levels is 0");
         } else {
            this.core.modules.video.mipmapType.set(VideoSettings.MipmapType.TRILINEAR);
            this.mc.f_28396371.f_03549461 = 12.0F;
            this.shotAfter("uitest-74a-trilinear.png", 3);
         }
      });
      this.steps.add(() -> {
         if (this.mc.f_58088711.f_91103671 != 0) {
            this.core.modules.video.mipmapType.reset();
            this.core.modules.video.anisotropicFiltering.set(4.0);
            this.shotAfter("uitest-74b-linear-anisotropic-16x.png", 3);
         }
      });
      this.steps.add(() -> {
         if (this.mc.f_58088711.f_91103671 != 0) {
            this.core.modules.video.mipmapType.set(VideoSettings.MipmapType.TRILINEAR);
            MipmapFilter.anisotropySets = 0L;
            MipmapFilter.strays = 0L;
            this.shotAfter("uitest-74-trilinear-anisotropic-16x.png", 3);
         }
      });
      this.steps
         .add(
            () -> {
               if (this.mc.f_58088711.f_91103671 != 0) {
                  float[] f = this.atlasFilters();
                  boolean mirror = TextureMirror.active;
                  float want = mirror ? 16.0F : Math.min(16.0F, MipmapFilter.glMaxAnisotropy());
                  String detail = "filter "
                     + (int)f[0]
                     + ", anisotropy "
                     + f[1]
                     + " (GL limit "
                     + want
                     + "), "
                     + MipmapFilter.anisotropySets
                     + " sets, last "
                     + MipmapFilter.lastValue
                     + " for a mipmapped texture "
                     + MipmapFilter.lastMipmap;
                  boolean given = MipmapFilter.anisotropySets > 0L && MipmapFilter.lastValue == 16.0F && MipmapFilter.lastMipmap;
                  boolean ok = f[0] == 9987.0F && given && (want < 1.0F || f[1] == want);
                  if (!mirror && f[0] == 9987.0F && given && want >= 1.0F && f[1] != want) {
                     float fresh = this.glFreshTextureAnisotropy(16.0F);
                     if (fresh == 1.0F) {
                        ok = true;
                        detail = detail
                           + "; the GL driver keeps anisotropy at 1 (a new texture also reads "
                           + fresh
                           + " after 16 is set): the driver's own setting, not checked here";
                     }
                  }

                  this.check("Mipmap type Trilinear and 16x anisotropy reach the block atlas", ok, detail);
                  if (mirror) {
                     this.check("They reach no other texture", MipmapFilter.strays == 0L, MipmapFilter.strays + " filters set while another texture was bound");
                  }

                  this.core.modules.video.mipmapType.reset();
                  this.core.modules.video.anisotropicFiltering.reset();
                  this.waitTicks(3);
               }
            }
         );
      this.steps
         .add(
            () -> {
               if (this.mc.f_58088711.f_91103671 != 0) {
                  float[] f = this.atlasFilters();
                  this.check(
                     "Mipmap type Linear and anisotropy Off restore vanilla's filter",
                     f[0] == 9986.0F && f[1] == 1.0F,
                     "filter " + (int)f[0] + ", anisotropy " + f[1]
                  );
                  this.shotAfter("uitest-74c-linear.png", 2);
               }
            }
         );
      this.steps.add(() -> {
         this.mc.f_28396371.f_03549461 = 0.0F;
         this.waitTicks(2);
      });
   }

   private void buildAntialiasingSteps() {
      this.steps.add(() -> {
         this.msaaWorlds = Antialiasing.worlds;
         this.msaaSwitches = CompatRecorder.multisamplesTotal();
         this.core.modules.video.antialiasing.set(2.0);
         this.mc.f_28396371.f_03549461 = 0.0F;
         this.shotAfter("uitest-75-antialiasing-4x.png", 3);
      });
      this.steps.add(() -> {
         long worlds = Antialiasing.worlds - this.msaaWorlds;
         int samples = Antialiasing.lastSamples;
         boolean d3d = CompatRecorder.full();
         String detail = worlds + " worlds at " + samples + " samples";
         boolean ok = worlds > 0L;
         if (d3d) {
            long switches = CompatRecorder.multisamplesTotal() - this.msaaSwitches;
            String desc = ArcFrame.describeRenderer();
            int at = desc == null ? -1 : desc.indexOf("msaa ");
            String native_ = at < 0 ? "no msaa in the renderer's description" : desc.substring(at, Math.min(desc.length(), desc.indexOf(41, at) + 1));
            ok &= samples == 4 && switches >= 2L * worlds && at >= 0 && desc.startsWith("4x", at + 5);
            detail = detail + ", " + switches + " switches, " + native_;
         } else {
            ok &= samples >= 2 && samples <= 4;
         }

         this.check("Antialiasing 4x draws the world multisampled", ok, detail);
         this.core.modules.video.antialiasing.reset();
         this.waitTicks(2);
      });
      this.steps.add(() -> {
         this.msaaWorlds = Antialiasing.worlds;
         this.waitTicks(3);
      });
      this.steps.add(() -> {
         long worlds = Antialiasing.worlds - this.msaaWorlds;
         this.check("Antialiasing Off draws the world without samples", worlds == 0L, worlds + " multisampled worlds");
      });
   }

   private void buildRenderScaleSteps() {
      this.withoutMobs();
      this.steps.add(() -> {
         this.mc.f_28396371.f_03549461 = 0.0F;
         this.postShotNamed("uitest-73-render-scale-100.png");
      });
      this.steps.add(() -> {
         BufferedImage image = this.postShotOrRetry();
         if (image != null || System.nanoTime() >= this.deadline) {
            this.fullScaleShot = image;
            RenderScale.frames = 0L;
            this.core.modules.video.renderScale.set(50.0);
            this.postShotNamed("uitest-73b-render-scale-50.png");
         }
      });
      this.steps
         .add(
            () -> {
               BufferedImage image = this.postShotOrRetry();
               if (image != null || System.nanoTime() >= this.deadline) {
                  int w = Math.round(this.mc.f_31800787 * 0.5F);
                  int h = Math.round(this.mc.f_74192110 * 0.5F);
                  this.check(
                     "Render scale 50% draws the world into half the width and height",
                     RenderScale.frames > 0L && RenderScale.lastWidth == w && RenderScale.lastHeight == h,
                     RenderScale.frames
                        + " frames, "
                        + RenderScale.lastWidth
                        + "x"
                        + RenderScale.lastHeight
                        + ", window "
                        + this.mc.f_31800787
                        + "x"
                        + this.mc.f_74192110
                  );
                  double same = meanDifference(this.fullScaleShot, image, false);
                  double corner = meanDifference(this.fullScaleShot, image, true);
                  this.check(
                     "Render scale 50% stretches the world over the whole window",
                     same >= 0.0 && same < 20.0 && corner > same,
                     String.format(Locale.ROOT, "difference %.1f, against a world left in the corner %.1f, ", same, corner) + this.mobsNear()
                  );
                  this.core.modules.video.renderScale.reset();
                  this.fullScaleShot = null;
                  this.waitTicks(2);
               }
            }
         );
      this.mobsAgain();
   }

   private static double meanDifference(BufferedImage a, BufferedImage b, boolean corner) {
      if (a != null && b != null && a.getWidth() == b.getWidth() && a.getHeight() == b.getHeight()) {
         int w = a.getWidth();
         int h = a.getHeight();
         long sum = 0L;
         int n = 0;

         for (int gy = 1; gy <= 8; gy++) {
            for (int gx = 1; gx <= 15; gx++) {
               int x = w * gx / 16;
               int y = h * gy / 10;
               int bx = corner ? x / 2 : x;
               int by = corner ? h / 2 + y / 2 : y;
               int p = a.getRGB(x, y);
               int q = b.getRGB(bx, Math.min(h - 1, by));
               sum += Math.abs((p >> 16 & 0xFF) - (q >> 16 & 0xFF)) + Math.abs((p >> 8 & 0xFF) - (q >> 8 & 0xFF)) + Math.abs((p & 0xFF) - (q & 0xFF));
               n += 3;
            }
         }

         return (double)sum / n;
      } else {
         return -1.0;
      }
   }

   private void buildFullscreenModeSteps() {
      this.steps.add(() -> {
         this.windowedWidth = this.mc.f_31800787;
         this.windowedHeight = this.mc.f_74192110;
         this.core.modules.video.fullscreenMode.set(VideoSettings.FullscreenMode.BORDERLESS);
         if (!this.mc.m_57789599()) {
            this.mc.m_87006267();
         }

         this.waitTicks(3);
      });
      this.steps
         .add(
            () -> {
               DisplayMode desk = Display.getDesktopDisplayMode();
               String detail = this.mc.f_31800787
                  + "x"
                  + this.mc.f_74192110
                  + " at "
                  + Display.getX()
                  + ","
                  + Display.getY()
                  + ", monitor "
                  + desk.getWidth()
                  + "x"
                  + desk.getHeight()
                  + ", LWJGL fullscreen "
                  + Display.isFullscreen();
               if (BorderlessWindow.arcNow()) {
                  this.check(
                     "Fullscreen mode Borderless leaves the D3D11 renderer's own fullscreen alone",
                     this.mc.m_57789599() && !BorderlessWindow.active() && !Display.isFullscreen(),
                     detail
                  );
               } else {
                  this.check(
                     "Fullscreen mode Borderless: an undecorated window over the monitor",
                     this.mc.m_57789599()
                        && this.mc.f_58088711.f_68731069
                        && BorderlessWindow.active()
                        && !Display.isFullscreen()
                        && !Display.isResizable()
                        && this.mc.f_31800787 == desk.getWidth()
                        && this.mc.f_74192110 == desk.getHeight()
                        && Display.getX() == 0
                        && Display.getY() == 0,
                     detail
                  );
               }

               this.shotAfter("uitest-71-borderless-fullscreen.png", 3);
            }
         );
      this.steps.add(() -> {
         this.mc.m_87006267();
         this.waitTicks(3);
      });
      this.steps
         .add(
            () -> {
               this.check(
                  "Leaving borderless fullscreen restores the window",
                  !this.mc.m_57789599()
                     && !this.mc.f_58088711.f_68731069
                     && !BorderlessWindow.active()
                     && Display.isResizable()
                     && this.mc.f_31800787 == this.windowedWidth
                     && this.mc.f_74192110 == this.windowedHeight,
                  this.mc.f_31800787 + "x" + this.mc.f_74192110 + ", was " + this.windowedWidth + "x" + this.windowedHeight
               );
               this.core.modules.video.fullscreenMode.reset();
               this.waitTicks(2);
            }
         );
   }

   private void buildFeatureSteps() {
      NickHider nick = Features.NICK_HIDER;
      Nametags tags = Features.NAMETAGS;
      BlockOverlay overlay = Features.BLOCK_OVERLAY;
      CustomSky sky = Features.SKY;
      this.steps
         .add(
            () -> {
               this.yawBefore = this.mc.f_28396371.f_80130373;
               this.pitchBefore = this.mc.f_28396371.f_03549461;
               this.mc.m_37046522().f_58488472[0].m_44107872(6000L);
               String name = this.mc.m_69521290().m_46001946();
               String line = "<" + name + "> hello from " + name.toLowerCase(Locale.ROOT) + ", not " + name + "x";
               int before = this.mc.f_21497584.m_09235706(name);
               nick.nick.set("Tester");
               nick.setEnabled(true);
               String shown = nick.apply(line);
               this.check(
                  "Nick Hider replaces the account name (any case, whole names only)",
                  shown.equals("<Tester> hello from Tester, not " + name + "x"),
                  shown.replace(name, "<name>")
               );
               this.check(
                  "Nick Hider: measured width follows the shown name",
                  this.mc.f_21497584.m_09235706(name) == this.mc.f_21497584.m_09235706("Tester"),
                  before + " -> " + this.mc.f_21497584.m_09235706(name)
               );
               this.mc.f_28235293.m_20387035().m_01836522(new C_69136080(line));
               tags.setEnabled(true);
               tags.showOwn.set(true);
               tags.textShadow.set(true);
               this.mc.f_58088711.f_33865429 = 2;
               this.mc.f_28396371.f_03549461 = 45.0F;
               this.check("Nametags shows your own tag in third person", tags.showsOwn(this.mc.f_28396371, this.mc.m_64046137()), "");
               this.shotAfter("uitest-44-nametags-nick.png", 4);
            }
         );
      this.steps.add(() -> {
         this.mc.f_58088711.f_33865429 = 0;
         this.mc.f_28396371.f_03549461 = 10.0F;
         this.check("Nametags keeps your own tag hidden in first person", !tags.showsOwn(this.mc.f_28396371, this.mc.m_64046137()), "");
         tags.resetSettings();
         nick.resetSettings();
         this.check("Nick Hider off restores the name", nick.apply("x " + this.mc.m_69521290().m_46001946()).endsWith(this.mc.m_69521290().m_46001946()), "");
         overlay.setEnabled(true);
         overlay.fillColor.set(1080851967);
         overlay.outlineColor.set(-9667073);
         overlay.width.set(4.0);
         this.mc.f_28396371.f_03549461 = 60.0F;
         this.waitTicks(3);
      });
      this.steps
         .add(
            () -> {
               this.check(
                  "Block Overlay test aims at a block",
                  this.mc.f_81460813 != null && this.mc.f_81460813.f_92820457 == C_25850426.f_13890456,
                  String.valueOf(this.mc.f_81460813)
               );
               this.shotAfter("uitest-45-block-overlay.png", 3);
            }
         );
      this.steps.add(() -> {
         overlay.resetSettings();

         try {
            this.skyPack = new File(this.mc.f_25803373, "resourcepacks/aetheris-uitest-sky");
            File dir = new File(this.skyPack, "assets/minecraft/mcpatcher/sky/world0");
            dir.mkdirs();
            Files.writeString(new File(this.skyPack, "pack.mcmeta").toPath(), "{\"pack\":{\"pack_format\":1,\"description\":\"Aetheris UI test sky\"}}");
            Files.writeString(new File(dir, "sky1.properties").toPath(), "blend=replace\nrotate=false\n");
            ImageIO.write(skyTemplate(), "png", new File(dir, "sky1.png"));
            Files.writeString(new File(dir, "sun.properties").toPath(), "source=./sun_ring.png\nblend=alpha\n");
            ImageIO.write(sunRing(), "png", new File(dir, "sun_ring.png"));
            Files.writeString(new File(dir, "moon_phases.properties").toPath(), "blend=screen\n");
         } catch (IOException var7) {
            this.check("sky test pack written", false, var7.toString());
            return;
         }

         C_02398648 repo = this.mc.m_21067396();
         this.packsBefore = new ArrayList<>(repo.m_23972443());
         repo.m_62580839();
         ArrayList<C_53553981> with = new ArrayList<>(this.packsBefore);

         for (C_53553981 e : repo.m_08797075()) {
            if (e.m_46157105().equals("aetheris-uitest-sky")) {
               with.add(e);
            }
         }

         repo.m_59621098(with);
         this.mc.m_16950819();
         this.check("Custom Sky loads the pack's layer", sky.layers(0) == 1, sky.layers(0) + " layers");
         this.check("Custom Sky loads the pack's sun (texture and blend)", sky.overrides(0, true), "");
         this.check("Custom Sky loads the pack's moon (blend only)", sky.overrides(0, false), "");
         this.mc.f_28396371.f_80130373 = 180.0F;
         this.mc.f_28396371.f_03549461 = -15.0F;
         this.shotAfter("uitest-46-sky-north.png", 4);
      });
      this.steps.add(() -> {
         this.mc.f_28396371.f_80130373 = 90.0F;
         this.shotAfter("uitest-47-sky-west.png", 3);
      });
      this.steps
         .add(
            () -> {
               this.skyBelowFrom = new double[]{this.mc.f_28396371.f_78826675, this.mc.f_28396371.f_31030949, this.mc.f_28396371.f_97691941};
               this.skyBelowRd = this.mc.f_58088711.f_97289845;
               this.mc.f_58088711.f_97289845 = 6;
               this.mc.f_28396371.f_77844715.f_86452611 = true;
               this.mc
                  .f_28396371
                  .m_83442988(
                     String.format(
                        Locale.ROOT,
                        "/tp %s %.1f -30 %.1f 90 20",
                        this.mc.f_28396371.m_98997855(),
                        this.mc.f_28396371.f_78826675,
                        this.mc.f_28396371.f_97691941
                     )
                  );
               this.waitMillis(2000L);
            }
         );
      this.steps.add(() -> this.skyBelowShot("uitest-47b-sky-below.png"));
      this.steps.add(() -> this.skyBelowCheck("with fog"));
      this.steps.add(() -> {
         this.core.modules.video.fog.set(false);
         this.skyBelowShot("uitest-47c-sky-below-nofog.png");
      });
      this.steps.add(() -> this.skyBelowCheck("with fog off"));
      this.steps
         .add(
            () -> {
               this.core.modules.video.fog.set(true);
               this.mc.f_58088711.f_97289845 = this.skyBelowRd;
               this.mc
                  .f_28396371
                  .m_83442988(
                     String.format(
                        Locale.ROOT,
                        "/tp %s %.2f %.2f %.2f 90 -15",
                        this.mc.f_28396371.m_98997855(),
                        this.skyBelowFrom[0],
                        this.skyBelowFrom[1],
                        this.skyBelowFrom[2]
                     )
                  );
               this.mc.f_28396371.f_77844715.f_86452611 = false;
               this.waitMillis(1500L);
            }
         );
      this.steps.add(() -> {
         this.mc.f_28396371.f_80130373 = 180.0F;
         this.mc.f_28396371.f_03549461 = -90.0F;
         this.shotAfter("uitest-48-sky-up.png", 3);
      });
      this.steps.add(() -> {
         sky.setEnabled(false);
         this.shotAfter("uitest-49-sky-off.png", 3);
      });
      this.steps.add(() -> {
         sky.setEnabled(true);
         this.mc.m_21067396().m_59621098(this.packsBefore);
         this.mc.m_16950819();
         this.check("Custom Sky is empty again without the pack", sky.layers(0) == 0, sky.layers(0) + " layers");
         this.check("Custom Sky drops the sun and moon overrides with the pack", !sky.overrides(0, true) && !sky.overrides(0, false), "");
         deleteTree(this.skyPack);
         this.mc.f_28396371.f_80130373 = this.yawBefore;
         this.mc.f_28396371.f_03549461 = 0.0F;
      });
      this.steps.add(() -> {
         C_32594356 top = this.mc.f_26407825.m_97500331(new C_32594356(this.mc.f_28396371)).m_23145905();
         this.poolFrom = top.m_78204897(-4, 0, -12);
         this.poolTo = top.m_78204897(4, 0, -4);

         for (C_32594356 p : C_32594356.m_81842564(this.poolFrom, this.poolTo)) {
            if (this.mc.f_26407825.m_77852500(p).m_41958956() != C_53524147.f_49062041) {
               this.poolFrom = null;
               AetherisClient.LOGGER.info("[uitest] no water picture: " + this.mc.f_26407825.m_77852500(p) + " at " + p);
               return;
            }
         }

         this.serverCommand("/fill " + at(this.poolFrom) + " " + at(this.poolTo) + " minecraft:water");
         this.mc.f_28396371.f_80130373 = 180.0F;
         this.mc.f_28396371.f_03549461 = 25.0F;
         this.waitMillis(1500L);
      });
      this.steps.add(() -> {
         if (this.poolFrom != null) {
            this.shotAfter("uitest-49b-water.png", 3);
         }
      });
      this.steps.add(() -> {
         this.mc.m_52715402(new C_63704535("typed, not sent"));
         this.shotAfter("uitest-49c-chat.png", 3);
      });
      this.steps.add(() -> {
         this.mc.m_52715402(null);
         if (this.poolFrom != null) {
            this.serverCommand("/fill " + at(this.poolFrom) + " " + at(this.poolTo) + " minecraft:grass");
         }

         this.mc.f_28396371.f_80130373 = this.yawBefore;
         this.mc.f_28396371.f_03549461 = 0.0F;
         this.waitTicks(4);
      });
      this.steps.add(() -> {
         this.mc.f_28396371.m_63240372(new C_30281404(C_26934808.f_83121517.f_00979005, 600, 0));
         this.mc.m_52715402(new C_85589673(this.mc.f_28396371));
         this.waitTicks(2);
      });
      this.steps
         .add(
            () -> {
               C_85740840 gui = this.mc.f_70816363;
               if (gui instanceof GuiContainerAccessor c) {
                  int centred = (gui.f_05230747 - c.aetheris$xSize()) / 2;
                  this.check(
                     "inventory stays centred with a potion effect",
                     c.aetheris$guiLeft() == centred,
                     "guiLeft " + c.aetheris$guiLeft() + ", centred " + centred
                  );
               } else {
                  this.check("inventory opened for the potion check", false, String.valueOf(gui));
               }

               this.shotAfter("uitest-50-inventory-effect.png", 3);
            }
         );
      this.steps.add(() -> {
         C_76792751 gs = this.mc.f_58088711;
         C_87542771 inv = this.mc.f_28396371.f_29439708;
         this.sideItemBefore = inv.f_13682807;

         for (int i = 0; i < 2; i++) {
            this.sideKeysBefore[i] = gs.f_81621289[3 + i].m_31350030();
            this.sideStacksBefore[i] = inv.m_87969967(3 + i);
            inv.m_33431716(3 + i, null);
         }

         gs.f_81621289[3].m_05281935(-97);
         gs.f_81621289[4].m_05281935(-96);
         C_23708450.m_95396469();
         this.sideTarget = null;
         if (KeyInjector.available() && this.mc.f_70816363 instanceof C_87711245 g && g instanceof GuiContainerAccessor c) {
            for (C_12356698 slot : g.f_76651046.f_84566804) {
               if (slot.m_66326040() && slot.f_76989145 != inv) {
                  this.sideTarget = slot;
                  break;
               }
            }

            if (this.sideTarget != null) {
               int scale = new C_43718703(this.mc).m_51467571();
               this.point((c.aetheris$guiLeft() + this.sideTarget.f_95205544 + 8) * scale, (c.aetheris$guiTop() + this.sideTarget.f_40293340 + 8) * scale);
            }
         }

         this.deadline = System.nanoTime() + 3000000000L;
         this.waitMillis(100L);
      });
      this.steps
         .add(
            () -> {
               if (this.sideTarget == null) {
                  this.check(
                     "Side buttons: an inventory slot with an item to hover",
                     false,
                     KeyInjector.available() ? String.valueOf(this.mc.f_70816363) : KeyInjector.error()
                  );
               } else {
                  GuiContainerAccessor c = (GuiContainerAccessor)this.mc.f_70816363;
                  int scale = new C_43718703(this.mc).m_51467571();
                  this.point((c.aetheris$guiLeft() + this.sideTarget.f_95205544 + 8) * scale, (c.aetheris$guiTop() + this.sideTarget.f_40293340 + 8) * scale);
                  KeyInjector.sideButton(1, true, 0);
                  KeyInjector.sideButton(1, false, 0);
                  this.waitTicks(3);
               }
            }
         );
      this.steps
         .add(
            () -> {
               if (this.sideTarget != null) {
                  C_88708284 got = this.mc.f_28396371.f_29439708.m_87969967(3);
                  C_88708284 want = this.sideTarget.m_96527510();
                  this.check(
                     "Side buttons: in an inventory the button bound to slot 4 moves the hovered item into it",
                     got != null && want != null && got.m_23235460() == want.m_23235460() && this.mc.f_28396371.f_29439708.m_54140007() == null,
                     "slot 4 " + got + ", hovered " + want
                  );
                  this.mc.m_52715402(null);
                  this.mc.f_28396371.f_29439708.f_13682807 = 0;
                  if (KeyInjector.available()) {
                     KeyInjector.sideButton(1, true, 1);
                     KeyInjector.sideButton(1, false, 1);
                  }

                  this.waitTicks(3);
               }
            }
         );
      this.steps
         .add(
            () -> {
               C_76792751 gs = this.mc.f_58088711;
               int slot = this.mc.f_28396371.f_29439708.f_13682807;
               this.check(
                  "Side buttons: the back button selects its slot while the left button is held",
                  slot == 3 && !gs.f_81621289[3].m_70603120() && !gs.f_81621289[4].m_70603120(),
                  "slot " + (slot + 1) + ", held " + gs.f_81621289[3].m_70603120() + "/" + gs.f_81621289[4].m_70603120()
               );
               if (KeyInjector.available()) {
                  KeyInjector.sideButton(2, true, 6);
                  KeyInjector.sideButton(2, false, 6);
               }

               this.waitTicks(3);
            }
         );
      this.steps.add(() -> {
         int slot = this.mc.f_28396371.f_29439708.f_13682807;
         this.check("Side buttons: the forward button selects its slot while the right button and Shift are held", slot == 4, "slot " + (slot + 1));
         if (KeyInjector.available()) {
            KeyInjector.sideButton(1, true, 8);
            KeyInjector.sideButton(1, false, 8);
         }

         this.waitTicks(3);
      });
      this.steps
         .add(
            () -> {
               C_76792751 gs = this.mc.f_58088711;
               C_87542771 inv = this.mc.f_28396371.f_29439708;
               int slot = inv.f_13682807;
               this.check(
                  "Side buttons: the back button selects its slot while Ctrl is held",
                  slot == 3 && !gs.f_81621289[3].m_70603120() && !gs.f_81621289[4].m_70603120(),
                  "slot " + (slot + 1)
               );

               for (int i = 0; i < 2; i++) {
                  gs.f_81621289[3 + i].m_05281935(this.sideKeysBefore[i]);
                  inv.m_33431716(3 + i, this.sideStacksBefore[i]);
                  this.mc.f_17639899.m_40375207(this.sideStacksBefore[i], 39 + i);
               }

               C_23708450.m_95396469();
               inv.f_13682807 = this.sideItemBefore;
               this.mc.m_52715402(new C_85589673(this.mc.f_28396371));
               this.waitTicks(2);
            }
         );
      this.steps.add(() -> {
         if (this.keysOk()) {
            KeyInjector.down(this.mc.f_58088711.f_15607202.m_31350030());
         }

         this.waitTicks(2);
      });
      this.steps
         .add(
            () -> {
               this.check("forward is released while the inventory is open", !this.mc.f_58088711.f_15607202.m_70603120(), "");
               this.mc.m_52715402(null);
               this.check(
                  "modern keybinds: a key held through the inventory counts at once",
                  this.mc.f_58088711.f_15607202.m_70603120(),
                  "forward " + this.mc.f_58088711.f_15607202.m_70603120() + ", focused " + Display.isActive()
               );
               this.mc.m_52715402(new C_85589673(this.mc.f_28396371));
               this.waitTicks(2);
            }
         );
      this.steps.add(() -> {
         this.core.modules.client.modernKeybinds.set(false);
         this.mc.m_52715402(null);
         this.check("vanilla keybinds (setting off): the held key waits for a new press", !this.mc.f_58088711.f_15607202.m_70603120(), "");
         this.core.modules.client.modernKeybinds.set(true);
         if (KeyInjector.available()) {
            KeyInjector.up(this.mc.f_58088711.f_15607202.m_31350030());
         }

         this.mc.f_28396371.m_21027143(C_26934808.f_83121517.f_00979005);
         File[] shots = new File(this.mc.f_25803373, "screenshots").listFiles(f -> f.length() > 0L);
         this.screenshotsBefore = shots == null ? 0 : shots.length;
         Screenshots.lastDecorated = null;
         this.tapKey(60);
         this.waitTicks(3);
      });
      this.steps
         .add(
            () -> {
               C_95231345 msg = Screenshots.lastDecorated;
               String text = msg == null ? "" : msg.m_30058393();
               this.check(
                  "F2 message has Copy / Open / Folder / Delete",
                  text.contains("[Copy]") && text.contains("[Open]") && text.contains("[Folder]") && text.contains("[Delete]"),
                  text
               );
               int ours = 0;
               Set<C_49122968> colours = new LinkedHashSet<>();

               for (C_95231345 part : msg == null ? List.<C_95231345>of() : msg.m_45452323()) {
                  if (part.m_07293437().m_71913557() instanceof Screenshots.Action) {
                     ours++;
                     colours.add(part.m_07293437().m_41062769());
                  }
               }

               this.check("screenshot buttons carry the client's own click event", ours == 4, ours + " buttons");
               this.check("each screenshot button has its own colour", colours.size() == 4 && !colours.contains(null), colours.toString());
               C_63482794 serverLike = new C_63482794(C_03200280.f_59553737, "x.png");
               this.check("a click event from chat data is not a screenshot button", !Screenshots.handle(serverLike), "");
               this.waitMillis(1500L);
            }
         );
      this.steps.add(() -> {
         File[] shots = new File(this.mc.f_25803373, "screenshots").listFiles(f -> f.length() > 0L);
         int now = shots == null ? 0 : shots.length;
         this.check("F2 screenshot written in the background", now == this.screenshotsBefore + 1, this.screenshotsBefore + " -> " + now + " files");
         this.core.config.saveNow();
      });
   }

   private void clickTitle(int[] p) {
      if (p != null) {
         this.clickVanilla(this.mc.f_70816363, p[0], p[1]);
      }
   }

   private void buildClientMenuSteps() {
      int[] serversBefore = new int[]{0};
      this.steps.add(() -> {
         this.mc.m_52715402(new C_55401126());
         this.waitFrames(4);
      });
      this.steps.add(() -> {
         this.check("Client menus: the pause menu is the client's", this.mc.f_70816363 instanceof PauseScreen, String.valueOf(this.mc.f_70816363));
         this.shotAfter("uitest-80-pause.png", 8);
      });
      this.steps.add(() -> {
         if (this.mc.f_70816363 instanceof PauseScreen pause) {
            this.clickUi(pause.buttonPoint("Options"), 0);
         }

         this.waitFrames(4);
      });
      this.steps
         .add(
            () -> {
               this.check(
                  "Client menus: Options in the pause menu opens the client's options",
                  this.mc.f_70816363 instanceof OptionsScreen,
                  String.valueOf(this.mc.f_70816363)
               );
               this.shotAfter("uitest-81-options.png", 8);
            }
         );
      this.steps.add(() -> {
         if (this.mc.f_70816363 instanceof OptionsScreen options) {
            this.clickUi(options.groupPoint("Video"), 0);
         }

         this.waitFrames(4);
      });
      this.steps.add(() -> {
         this.check("Client menus: the Video card opens Video Settings", this.mc.f_70816363 instanceof C_42672517, String.valueOf(this.mc.f_70816363));
         this.mc.m_52715402(new C_84978437(new C_95462098()));
         this.waitFrames(4);
      });
      this.steps.add(() -> {
         boolean ok = this.mc.f_70816363 instanceof ServersScreen;
         this.check("Client menus: Multiplayer is the client's server list", ok, String.valueOf(this.mc.f_70816363));
         if (ok) {
            ServersScreen s = (ServersScreen)this.mc.f_70816363;
            serversBefore[0] = s.serverCount();
            s.testAdd("Aetheris UI test", "127.0.0.1:25599");
         }

         this.shotAfter("uitest-82-servers.png", 10);
      });
      this.steps
         .add(
            () -> {
               if (this.mc.f_70816363 instanceof ServersScreen s) {
                  int n = s.serverCount();
                  this.check(
                     "Client menus: Add server saves the server to the list",
                     n == serversBefore[0] + 1 && "Aetheris UI test".equals(s.serverName(n - 1)),
                     n + " servers"
                  );
                  s.testDelete(n - 1);
                  this.check("Client menus: Delete removes it again", s.serverCount() == serversBefore[0], s.serverCount() + " servers");
                  this.check("Client menus: a bad port is refused", ServersScreenTest.badPortRefused(), "");
               }

               this.mc.m_52715402(new C_43588014(new C_95462098()));
               this.waitFrames(4);
            }
         );
      this.steps
         .add(
            () -> {
               boolean ok = this.mc.f_70816363 instanceof WorldsScreen;
               this.check("Client menus: Singleplayer is the client's world list", ok, String.valueOf(this.mc.f_70816363));
               if (ok) {
                  WorldsScreen w = (WorldsScreen)this.mc.f_70816363;
                  this.check(
                     "Client menus: the world list shows the test world",
                     w.worldCount() >= 1 && w.selectedWorld() != null,
                     w.worldCount() + " worlds, selected " + w.selectedWorld()
                  );
               }

               this.shotAfter("uitest-83-worlds.png", 8);
            }
         );
      this.steps.add(() -> {
         this.mc.m_52715402(new C_80955943(new C_95462098()));
         this.waitFrames(4);
      });
      this.steps.add(() -> {
         boolean ok = this.mc.f_70816363 instanceof PacksScreen;
         this.check("Client menus: Resource packs is the client's pack screen", ok, String.valueOf(this.mc.f_70816363));
         this.shotAfter("uitest-84-packs.png", 8);
      });
      this.steps.add(() -> {
         if (this.mc.f_70816363 instanceof PacksScreen packs) {
            this.check("Client menus: leaving the pack screen unchanged reloads nothing", !packs.isChanged(), "");
         }

         this.mc.m_52715402(new C_95462098());
         this.waitFrames(6);
         this.deadline = System.nanoTime() + 10000000000L;
      });
      this.steps.add(() -> {
         if (Panorama.landscape() == null && System.nanoTime() < this.deadline) {
            this.again();
            this.waitMillis(50L);
         }
      });
      this.steps.add(() -> {
         this.check("Client menus: the title screen is the client's", this.mc.f_70816363 instanceof TitleScreen, String.valueOf(this.mc.f_70816363));
         PresentDefer.blitSkipAbOff = true;
         this.postShotNamed("uitest-85-title.png");
      });
      this.steps.add(() -> {
         BufferedImage image = this.postShotOrRetry();
         if (image != null || System.nanoTime() >= this.deadline) {
            this.fullScaleShot = image;
            PresentDefer.blitSkipAbOff = false;
            this.postShotNamed("uitest-85b-title-not-presented.png");
         }
      });
      this.steps
         .add(
            () -> {
               BufferedImage image = this.postShotOrRetry();
               if (image != null || System.nanoTime() >= this.deadline) {
                  double difference = meanDifference(this.fullScaleShot, image, false);
                  this.fullScaleShot = null;
                  this.check(
                     "Client menus: the panorama is there in frames that are not presented too",
                     difference >= 0.0 && difference < 12.0,
                     String.format(Locale.ROOT, "difference %.1f", difference)
                  );
               }
            }
         );
      this.steps.add(() -> {
         this.core.modules.client.clientMenus.set(false);
         this.mc.m_52715402(new C_95462098());
         this.waitFrames(4);
      });
      this.steps
         .add(
            () -> {
               this.check(
                  "Client menus off: vanilla's title screen",
                  this.mc.f_70816363 != null && this.mc.f_70816363.getClass() == C_95462098.class,
                  String.valueOf(this.mc.f_70816363)
               );
               this.mc.m_52715402(new C_55401126());
               this.waitFrames(2);
            }
         );
      this.steps
         .add(
            () -> {
               this.check(
                  "Client menus off: vanilla's pause menu",
                  this.mc.f_70816363 != null && this.mc.f_70816363.getClass() == C_55401126.class,
                  String.valueOf(this.mc.f_70816363)
               );
               this.core.modules.client.clientMenus.reset();
               this.mc.m_52715402(null);
               this.waitTicks(2);
            }
         );
   }

   private void buildAccountSteps() {
      for (AetherisScreen.Page page : new AetherisScreen.Page[]{AetherisScreen.Page.RECORDINGS, AetherisScreen.Page.MODULES}) {
         String label = page == AetherisScreen.Page.MODULES ? "Client" : "Recordings";
         this.steps.add(() -> {
            this.core.modules.client.clientMenus.set(false);
            this.mc.m_52715402(new C_95462098());
            this.shotAfter("uitest-50-title-buttons.png", 6);
         });
         this.steps.add(() -> {
            this.clickTitle(MainMenuAccounts.linkPoint(this.mc.f_70816363, label));
            this.waitFrames(3);
         });
         this.steps
            .add(
               () -> {
                  this.check(
                     "the title screen's " + label + " button opens the client's menu there",
                     this.mc.f_70816363 instanceof AetherisScreen m && m.getPage() == page,
                     String.valueOf(this.mc.f_70816363)
                  );
                  if (this.mc.f_70816363 instanceof AetherisScreen mx) {
                     mx.injectKey('\u0000', 1);
                  }

                  this.waitMillis(500L);
               }
            );
         this.steps.add(() -> {
            this.check("Escape goes back to the title screen from " + label, this.mc.f_70816363 instanceof C_95462098, String.valueOf(this.mc.f_70816363));
            this.core.modules.client.clientMenus.reset();
            this.mc.m_52715402(null);
         });
      }

      this.steps.add(() -> {
         this.mc.m_52715402(new C_95462098());
         this.waitFrames(4);
      });
      this.steps
         .add(
            () -> {
               this.check(
                  "the client's title screen has each button once",
                  this.mc.f_70816363 instanceof TitleScreen
                     && MainMenuAccounts.linkPoint(this.mc.f_70816363, "Skin") != null
                     && MainMenuAccounts.linkPoint(this.mc.f_70816363, "Recordings") == null
                     && MainMenuAccounts.linkPoint(this.mc.f_70816363, "Client") == null,
                  String.valueOf(this.mc.f_70816363)
               );
               this.mc.m_52715402(null);
            }
         );
      if (!LauncherLink.available()) {
         this.steps.add(() -> this.skipped("account panel", "no launcher (-Paetheris.launcher)"));
      } else {
         AccountManager am = AccountManager.get();
         this.steps.add(() -> {
            this.sessionBefore = this.mc.m_69521290();
            this.mc.m_52715402(new C_95462098());
            this.waitFrames(4);
         });
         this.steps
            .add(
               () -> {
                  this.check(
                     "the title screen opens with the account panel closed",
                     this.mc.f_70816363 instanceof C_95462098 && !MainMenuAccounts.isOpen(),
                     String.valueOf(this.mc.f_70816363)
                  );
                  this.shotAfter("uitest-50-title-account.png", 6);
               }
            );
         this.steps.add(() -> {
            this.clickTitle(MainMenuAccounts.chipPoint(this.mc.f_70816363));
            this.check("the account button opens the panel", MainMenuAccounts.isOpen(), "");
            this.waitMillis(800L);
         });
         this.steps
            .add(
               () -> {
                  this.check(
                     "the panel lists the launcher's accounts",
                     am.isLoaded() && am.accounts().isEmpty(),
                     "loaded " + am.isLoaded() + ", " + am.accounts().size() + " accounts, " + am.message()
                  );
                  MainMenuAccounts.addOfflineAccount("UiAltOne");
                  this.waitMillis(400L);
               }
            );
         this.steps.add(() -> {
            MainMenuAccounts.addOfflineAccount("UiAltTwo");
            this.waitMillis(400L);
         });
         this.steps.add(() -> {
            this.check("offline accounts are added through the launcher", am.accounts().size() == 2, am.accounts().size() + " accounts, " + am.message());
            this.waitFrames(4);
         });
         this.steps.add(() -> {
            int[] use = MainMenuAccounts.usePoint(this.mc.f_70816363, "UiAltTwo");
            this.check("UiAltTwo has a Use button", use != null, "");
            this.clickTitle(use);
            this.waitMillis(400L);
         });
         this.steps
            .add(
               () -> {
                  this.check(
                     "Use signs the game in as that account",
                     "UiAltTwo".equals(this.mc.m_69521290().m_46001946()) && this.mc.m_69521290().m_27174212().length() == 32,
                     this.mc.m_69521290().m_46001946()
                  );
                  this.shotAfter("uitest-51-accounts.png", 8);
               }
            );
         this.steps.add(() -> {
            int[] bin = MainMenuAccounts.removePoint(this.mc.f_70816363, "UiAltOne");
            this.clickTitle(bin);
            this.check("one click on Remove only asks", am.accounts().size() == 2, am.accounts().size() + " accounts");
            this.clickTitle(bin);
            this.waitMillis(400L);
         });
         this.steps
            .add(
               () -> {
                  this.check(
                     "a second click removes the account",
                     am.accounts().size() == 1 && "UiAltTwo".equals(am.accounts().get(0).name),
                     am.accounts().size() + " accounts"
                  );

                  try {
                     File dir = new File(this.mc.f_25803373, "aetheris/skins");
                     dir.mkdirs();
                     this.testSkin = new File(dir, "uitest-steve.png");

                     try (InputStream in = this.mc.m_11332062().m_47960211(new C_22168528("textures/entity/steve.png")).m_96038928()) {
                        Files.copy(in, this.testSkin.toPath(), StandardCopyOption.REPLACE_EXISTING);
                     }
                  } catch (IOException var8) {
                     this.check("test skin written", false, var8.toString());
                  }

                  this.waitFrames(4);
               }
            );
         this.steps.add(() -> {
            this.clickTitle(MainMenuAccounts.linkPoint(this.mc.f_70816363, "Skin"));
            this.waitFrames(3);
         });
         this.steps.add(() -> {
            SkinScreen skin = this.mc.f_70816363 instanceof SkinScreen ? (SkinScreen)this.mc.f_70816363 : null;
            this.check("the Skin button opens the skin screen", skin != null, String.valueOf(this.mc.f_70816363));
            this.check("offline session: the skin screen asks for a Microsoft account", skin != null && skin.findRow("Use this skin") == null, "");
            this.shotAfter("uitest-52-skin.png", 8);
         });
         this.steps.add(() -> {
            if (this.mc.f_70816363 instanceof SkinScreen) {
               ((SkinScreen)this.mc.f_70816363).injectKey('\u0000', 1);
            }

            this.waitFrames(3);
         });
         this.steps.add(() -> {
            this.check("Escape on the skin screen goes back to the title screen", this.mc.f_70816363 instanceof C_95462098, String.valueOf(this.mc.f_70816363));
            this.mc.m_52715402(null);
            ((MinecraftAccessor)this.mc).aetheris$setSession(this.sessionBefore);
            if (this.testSkin != null) {
               this.testSkin.delete();
            }
         });
      }
   }

   private static BufferedImage sunRing() {
      BufferedImage img = new BufferedImage(32, 32, 2);

      for (int y = 0; y < 32; y++) {
         for (int x = 0; x < 32; x++) {
            double d = Math.hypot(x - 15.5, y - 15.5);
            if (d >= 9.0 && d <= 15.0) {
               img.setRGB(x, y, -14622656);
            }
         }
      }

      return img;
   }

   private void skyBelowShot(String name) {
      this.mc.f_28396371.f_80130373 = 90.0F;
      this.mc.f_28396371.f_03549461 = 20.0F;
      this.skyBelowFile = new File(new File(this.mc.f_25803373, "screenshots"), name);

      try {
         Files.deleteIfExists(this.skyBelowFile.toPath());
      } catch (IOException var3) {
      }

      this.shotAfter(name, 4);
      this.deadline = System.nanoTime() + 5000000000L;
   }

   private void skyBelowCheck(String when) {
      BufferedImage image = null;
      if (this.skyBelowFile.isFile()) {
         try {
            image = ImageIO.read(this.skyBelowFile);
         } catch (IOException var14) {
         }
      }

      if (image == null && System.nanoTime() < this.deadline) {
         this.stepIndex--;
         this.waitMillis(50L);
      } else {
         int bad = -1;
         StringBuilder seen = new StringBuilder();
         if (image != null) {
            bad = 0;
            int[][] at = new int[][]{{20, 45}, {35, 62}, {62, 40}, {80, 48}};

            for (int[] p : at) {
               int rgb = image.getRGB(image.getWidth() * p[0] / 100, image.getHeight() * p[1] / 100);
               int r = rgb >> 16 & 0xFF;
               int g = rgb >> 8 & 0xFF;
               int b = rgb & 0xFF;
               if (r < 100 || g < 100 || b > 60 || Math.abs(r - g) > 40) {
                  bad++;
               }

               seen.append(String.format(" %06x", rgb & 16777215));
            }
         }

         this.check("Custom Sky shows the pack's sky below the horizon (" + when + ")", bad == 0, image == null ? "no screenshot" : "pixels" + seen);
      }
   }

   private static BufferedImage skyTemplate() {
      int c = 128;
      BufferedImage img = new BufferedImage(3 * c, 2 * c, 1);
      Graphics2D g = img.createGraphics();
      String[] names = new String[]{"Bottom", "Top", "South", "West", "North", "East"};
      int[] colours = new int[]{52428, 14492194, 13378252, 13421568, 2241501, 2276130};
      g.setFont(new Font("SansSerif", 1, 22));

      for (int i = 0; i < 6; i++) {
         int x = i % 3 * c;
         int y = i / 3 * c;
         g.setColor(new Color(colours[i]));
         g.fillRect(x, y, c, c);
         if (i >= 2) {
            g.setColor(new Color(0, 0, 0, 70));
            g.fillRect(x, y + c / 2, c, c / 2);
         }

         g.setColor(Color.WHITE);
         FontMetrics fm = g.getFontMetrics();
         g.drawString(names[i], x + (c - fm.stringWidth(names[i])) / 2, y + c / 2 + 8);
         if (i == 0) {
            g.drawString("N", x + c / 2 - 7, y + 24);
         } else if (i == 1) {
            g.drawString("N", x + c / 2 - 7, y + c - 8);
         }
      }

      g.dispose();
      return img;
   }

   static void deleteTree(File f) {
      if (f != null) {
         File[] kids = f.listFiles();
         if (kids != null) {
            for (File k : kids) {
               deleteTree(k);
            }
         }

         f.delete();
      }
   }

   private void buildToggleSprintSteps() {
      ToggleSprintModule ts = this.sprintModule();
      this.steps.add(() -> {
         ts.resetSettings();
         this.ensureMovementKeys();
         this.openMenuByKey();
      });
      this.steps
         .add(
            () -> {
               AetherisScreen m = this.menu();
               if (m == null) {
                  this.check("menu opens for Toggle Sprint", false, String.valueOf(this.mc.f_70816363));
               } else {
                  this.navTo(m, "Gameplay");
                  Widgets.Widget r = m.findRow("Toggle Sprint");
                  this.check(
                     "Gameplay page lists Toggle Sprint (off by default)", r != null && !ts.isEnabled(), "row " + (r != null) + ", enabled " + ts.isEnabled()
                  );
                  if (r != null) {
                     this.clickUi(((Widgets.ModuleCard)r).switchPoint(), 0);
                  }

                  this.check("Toggle Sprint enables from the menu", ts.isEnabled(), "enabled=" + ts.isEnabled());
                  this.waitFrames(20);
               }
            }
         );
      this.steps.add(() -> this.shotAfter("uitest-28-menu-toggle-sprint.png", 15));
      this.steps.add(() -> {
         Widgets.Widget r = this.row("Toggle Sprint");
         this.clickUi(new int[]{r.x + 40, r.y + 14}, 0);
         this.waitFrames(15);
      });
      this.steps.add(() -> {
         this.check("Toggle Sprint HUD defaults on", ts.isHudEnabled(), "showHud=" + ts.showHud.get());
         this.clickRow("Toggle Sprint HUD", 0);
         this.check("HUD switch leaves Toggle Sprint enabled", ts.isEnabled() && !ts.isHudEnabled(), "showHud=" + ts.showHud.get());
         this.waitMillis(400L);
      });
      this.steps.add(() -> this.shotAfter("uitest-28b-sprint-settings.png", 3));
      this.steps.add(() -> {
         this.clickRow("Toggle Sprint HUD", 0);
         this.check("HUD switch restores indicator", ts.isHudEnabled(), "showHud=" + ts.showHud.get());
         this.menu().injectKey('\u0000', 1);
         this.waitFrames(5);
      });
      this.steps.add(() -> {
         this.menu().injectKey('\u0000', 1);
         this.waitFrames(6);
      });
      this.steps
         .add(
            () -> {
               this.check(
                  "indicator hidden while sprint is not toggled",
                  this.mc.f_70816363 == null && ts.getDrawCount() > 0L && !ts.lastDrawShowedText(),
                  "draws " + ts.getDrawCount() + ", showed " + ts.lastDrawShowedText()
               );
               this.tapKey(this.mc.f_58088711.f_50204069.m_31350030());
               this.waitTicks(4);
            }
         );
      this.steps
         .add(
            () -> {
               C_23708450 sprint = this.mc.f_58088711.f_50204069;
               this.check(
                  "sprint key tap toggles sprint on",
                  ts.isSprintToggled() && SprintToggle.isHolding(),
                  "toggled " + ts.isSprintToggled() + ", holding " + SprintToggle.isHolding()
               );
               this.check(
                  "toggled sprint keeps the vanilla sprint key held",
                  sprint.m_70603120(),
                  "keyBindSprint.isKeyDown()=" + sprint.m_70603120() + " (physical key released)"
               );
               this.check("not sprinting while standing still", !this.mc.f_28396371.m_27780286(), "sprinting=" + this.mc.f_28396371.m_27780286());
               if (this.keysOk()) {
                  KeyInjector.down(17);
               }

               this.waitTicks(5);
            }
         );
      this.steps
         .add(
            () -> {
               this.check(
                  "toggled: player sprints while moving forward",
                  this.mc.f_28396371.m_27780286(),
                  "sprinting=" + this.mc.f_28396371.m_27780286() + ", moveForward=" + this.mc.f_28396371.f_92990329.f_81168741
               );
               this.check("indicator shown while toggled", ts.lastDrawShowedText(), "showed " + ts.lastDrawShowedText());
               this.shotAfter("uitest-29-hud-toggle-sprint.png", 2);
            }
         );
      this.steps.add(() -> {
         ts.showHud.set(false);
         this.drawsBefore = ts.getDrawCount();
         this.waitTicks(2);
      });
      this.steps
         .add(
            () -> {
               this.check(
                  "sprint stays active without the HUD",
                  ts.getDrawCount() == this.drawsBefore && SprintToggle.isHolding() && this.mc.f_28396371.m_27780286() && ts.isSprintToggled(),
                  "draws=" + (ts.getDrawCount() - this.drawsBefore) + " sprinting=" + this.mc.f_28396371.m_27780286()
               );
               this.shotAfter("uitest-29b-sprint-hidden.png", 2);
            }
         );
      this.steps.add(() -> {
         ts.showHud.set(true);
         this.waitFrames(4);
      });
      this.steps
         .add(
            () -> this.check(
               "HUD returns without another key press",
               ts.getDrawCount() > this.drawsBefore && ts.lastDrawShowedText() && ts.isSprintToggled(),
               "showHud=" + ts.showHud.get()
            )
         );
      this.steps.add(() -> {
         KeyInjector.up(17);
         this.waitTicks(4);
      });
      this.steps.add(() -> {
         this.check("releasing forward stops sprinting (vanilla rule)", !this.mc.f_28396371.m_27780286(), "sprinting=" + this.mc.f_28396371.m_27780286());
         this.mc.f_28396371.m_63240372(new C_30281404(C_26934808.f_80991810.f_00979005, 400, 0));
         KeyInjector.down(17);
         this.waitTicks(5);
      });
      this.steps.add(() -> {
         this.check("no sprinting while blind (vanilla rule)", !this.mc.f_28396371.m_27780286(), "sprinting=" + this.mc.f_28396371.m_27780286());
         this.mc.f_28396371.m_21027143(C_26934808.f_80991810.f_00979005);
         this.waitTicks(4);
      });
      this.steps.add(() -> {
         this.check("sprinting resumes once vanilla allows it", this.mc.f_28396371.m_27780286(), "sprinting=" + this.mc.f_28396371.m_27780286());
         KeyInjector.up(17);
         this.tapKey(this.mc.f_58088711.f_50204069.m_31350030());
         this.waitTicks(4);
      });
      this.steps
         .add(
            () -> {
               C_23708450 sprint = this.mc.f_58088711.f_50204069;
               this.check(
                  "second tap toggles sprint off and releases the key",
                  !ts.isSprintToggled() && !SprintToggle.isHolding() && !sprint.m_70603120(),
                  "toggled " + ts.isSprintToggled() + ", holding " + SprintToggle.isHolding() + ", key down " + sprint.m_70603120()
               );
               this.check("indicator hidden again", !ts.lastDrawShowedText(), "showed " + ts.lastDrawShowedText());
               ts.setEnabled(false);
               this.tapKey(sprint.m_31350030());
               this.waitTicks(3);
            }
         );
      this.steps.add(() -> {
         this.check("disabled module ignores the sprint key", !ts.isSprintToggled() && !SprintToggle.isHolding(), "toggled " + ts.isSprintToggled());
         ts.setEnabled(true);
         this.waitTicks(2);
      });
      this.steps.add(() -> {
         this.check("presses made while disabled do not toggle later", !ts.isSprintToggled(), "toggled " + ts.isSprintToggled());
         ts.alwaysSprint.set(true);
         KeyInjector.down(17);
         this.waitTicks(6);
      });
      this.steps
         .add(
            () -> {
               this.check(
                  "Always Sprint holds the sprint key while moving forward",
                  SprintToggle.isHolding() && this.mc.f_28396371.m_27780286() && ts.lastDrawShowedText(),
                  "holding " + SprintToggle.isHolding() + ", sprinting " + this.mc.f_28396371.m_27780286() + ", showed " + ts.lastDrawShowedText()
               );
               KeyInjector.up(17);
               ts.alwaysSprint.set(false);
               this.waitTicks(3);
            }
         );
      this.steps
         .add(
            () -> {
               this.check(
                  "Always Sprint off releases the key",
                  !SprintToggle.isHolding() && !this.mc.f_58088711.f_50204069.m_70603120(),
                  "holding " + SprintToggle.isHolding()
               );
               this.openMenuByKey();
            }
         );
      this.steps.add(() -> {
         AetherisScreen m = this.menu();
         if (m != null) {
            this.navTo(m, "General");
         }

         this.waitFrames(8);
      });
      this.steps.add(() -> {
         this.clickRow("Open HUD Editor", 0);
         this.waitFrames(10);
      });
      this.steps
         .add(
            () -> {
               HudEditorScreen e = this.editor();
               this.check(
                  "indicator placeholder drawn in the HUD editor",
                  e != null && ts.lastDrawShowedText(),
                  this.mc.f_70816363 + ", showed " + ts.lastDrawShowedText()
               );
               if (e != null) {
                  HudElement el = ts.getElement();
                  float l = el.left(e.getHudWidth());
                  float t = el.top(e.getHudHeight());
                  float cx = l + el.scaledWidth() / 2.0F;
                  float cy = t + el.scaledHeight() / 2.0F;
                  this.dragHud(e, cx, cy, cx + 70.0F, cy + 45.0F);
                  float nl = el.left(e.getHudWidth());
                  float nt = el.top(e.getHudHeight());
                  this.check(
                     "drag moves the Toggle Sprint indicator",
                     near(nl, l + 70.0F, 1.5F) && near(nt, t + 45.0F, 1.5F),
                     "left " + f(l) + " -> " + f(nl) + ", top " + f(t) + " -> " + f(nt)
                  );
                  this.waitFrames(5);
               }
            }
         );
      this.steps
         .add(
            () -> {
               HudEditorScreen e = this.editor();
               if (e != null) {
                  HudElement el = ts.getElement();
                  float l = el.left(e.getHudWidth());
                  float t = el.top(e.getHudHeight());
                  float rgt = l + el.scaledWidth();
                  float bot = t + el.scaledHeight();
                  float s0 = el.getScale();
                  float wantS = Math.max((el.scaledWidth() + 40.0F) / el.getWidth(), (el.scaledHeight() + 12.0F) / el.getHeight());
                  this.dragHud(e, rgt, bot, rgt + 40.0F, bot + 12.0F);
                  this.check(
                     "corner handle resizes the Toggle Sprint indicator",
                     el.getScale() > s0 && near(el.getScale(), wantS, 0.08F),
                     "scale " + f(s0) + " -> " + f(el.getScale()) + " (want " + f(wantS) + ")"
                  );
                  this.waitFrames(8);
               }
            }
         );
      this.steps.add(() -> this.shotAfter("uitest-30-editor-toggle-sprint.png", 8));
      this.steps.add(() -> {
         this.tapKey(this.core.modules.client.openGuiKey.get());
         this.waitTicks(3);
      });
      this.steps.add(() -> {
         this.check("menu key closes the HUD editor (back to the menu)", this.editor() == null && this.menu() != null, String.valueOf(this.mc.f_70816363));
         this.tapKey(this.core.modules.client.openGuiKey.get());
         this.waitTicks(3);
      });
      this.steps.add(() -> {
         this.check("menu key closes the menu (real key event)", this.mc.f_70816363 == null, String.valueOf(this.mc.f_70816363));
         ts.resetSettings();
         this.restoreMovementKeys();
         this.waitFrames(5);
      });
   }

   private void buildPingCounterSteps() {
      PingCounterModule ping = this.core.pingCounter;
      this.steps.add(() -> {
         ping.resetSettings();
         this.openMenuByKey();
      });
      this.steps
         .add(
            () -> {
               AetherisScreen m = this.menu();
               if (m == null) {
                  this.check("menu opens for the Ping", false, String.valueOf(this.mc.f_70816363));
               } else {
                  this.navTo(m, "HUD");
                  Widgets.Widget r = m.findRow("Ping");
                  this.check(
                     "HUD page lists Ping (on by default, like the FPS)", r != null && ping.isEnabled(), "row " + (r != null) + ", enabled " + ping.isEnabled()
                  );
                  if (r != null) {
                     this.clickUi(((Widgets.ModuleCard)r).switchPoint(), 0);
                  }

                  this.check("Ping toggles off from the menu", !ping.isEnabled(), "enabled=" + ping.isEnabled());
                  this.waitFrames(15);
               }
            }
         );
      this.steps.add(() -> {
         Widgets.Widget r = this.row("Ping");
         if (r != null) {
            this.clickUi(((Widgets.ModuleCard)r).switchPoint(), 0);
         }

         this.check("Ping toggles on from the menu", ping.isEnabled(), "enabled=" + ping.isEnabled());
         this.waitFrames(15);
      });
      this.steps
         .add(
            () -> {
               Widgets.Widget r = this.row("Ping");
               if (r != null) {
                  this.clickUi(new int[]{r.x + 40, r.y + 14}, 0);
               }

               this.check(
                  "Ping row opens its settings",
                  this.menu() != null && this.menu().getOpenModule() == ping,
                  this.menu() == null ? "-" : String.valueOf(this.menu().getOpenModule())
               );
               this.waitFrames(10);
            }
         );
      this.steps
         .add(
            () -> {
               Object before = ping.format.get();
               this.clickRow("Format", 0);
               this.check(
                  "Ping format cycles ('42 ms' -> 'Ping: 42 ms')",
                  before == PingCounterModule.Format.NUMBER_MS && ping.format.get() == PingCounterModule.Format.PING_NUMBER_MS,
                  before + " -> " + ping.format.get()
               );
               this.clickRow("Text shadow", 0);
               this.clickRow("Background", 0);
               this.check(
                  "Ping: Text shadow and Background toggle off in its settings",
                  !ping.shadow.get() && !ping.background.get(),
                  "shadow " + ping.shadow.get() + ", background " + ping.background.get()
               );
               this.waitFrames(15);
            }
         );
      this.steps.add(() -> this.shotAfter("uitest-31-ping-settings.png", 10));
      this.steps.add(() -> {
         this.menu().injectKey('\u0000', 1);
         this.menu().injectKey('\u0000', 1);
         this.drawsBefore = ping.getDrawCount();
         this.waitFrames(8);
      });
      this.steps
         .add(
            () -> {
               this.check(
                  "singleplayer: Ping hidden in game (no network ping)",
                  this.mc.f_70816363 == null
                     && this.mc.m_10057689()
                     && ping.getPing() == -1
                     && ping.getDrawCount() > this.drawsBefore
                     && !ping.lastDrawShowedText(),
                  "singleplayer "
                     + this.mc.m_10057689()
                     + ", ping "
                     + ping.getPing()
                     + ", draws "
                     + (ping.getDrawCount() - this.drawsBefore)
                     + ", showed "
                     + ping.lastDrawShowedText()
               );
               this.openMenuByKey();
            }
         );
      this.steps.add(() -> {
         AetherisScreen m = this.menu();
         if (m != null) {
            this.navTo(m, "General");
         }

         this.waitFrames(8);
      });
      this.steps.add(() -> {
         this.clickRow("Open HUD Editor", 0);
         this.waitFrames(10);
      });
      this.steps
         .add(
            () -> {
               HudEditorScreen e = this.editor();
               this.check(
                  "HUD editor draws the Ping placeholder ('Ping: -- ms')",
                  e != null && ping.lastDrawShowedText() && "Ping: -- ms".equals(ping.getText()),
                  this.mc.f_70816363 + ", showed " + ping.lastDrawShowedText() + ", text '" + ping.getText() + "'"
               );
               this.check(
                  "HUD editor: Ping drawn without shadow and background (its settings reach the render path)",
                  ping.lastDrawShowedText() && !ping.lastDrawHadShadow() && !ping.lastDrawHadBackground(),
                  "drewShadow " + ping.lastDrawHadShadow() + ", drewBackground " + ping.lastDrawHadBackground()
               );
               ping.shadow.set(true);
               ping.background.set(true);
               this.waitFrames(6);
            }
         );
      this.steps
         .add(
            () -> {
               this.check(
                  "HUD editor: Ping shadow and background back on",
                  ping.lastDrawHadShadow() && ping.lastDrawHadBackground(),
                  "drewShadow " + ping.lastDrawHadShadow() + ", drewBackground " + ping.lastDrawHadBackground()
               );
               HudEditorScreen e = this.editor();
               if (e != null) {
                  HudElement el = ping.getElement();
                  float l = el.left(e.getHudWidth());
                  float t = el.top(e.getHudHeight());
                  float cx = l + el.scaledWidth() / 2.0F;
                  float cy = t + el.scaledHeight() / 2.0F;
                  boolean snapping = this.core.modules.client.hudSnapping.get();
                  this.core.modules.client.hudSnapping.set(false);
                  this.dragHud(e, cx, cy, cx + 60.0F, cy + 35.0F);
                  this.core.modules.client.hudSnapping.set(snapping);
                  float nl = el.left(e.getHudWidth());
                  float nt = el.top(e.getHudHeight());
                  this.check(
                     "drag moves the Ping",
                     near(nl, l + 60.0F, 1.5F) && near(nt, t + 35.0F, 1.5F),
                     "left " + f(l) + " -> " + f(nl) + ", top " + f(t) + " -> " + f(nt)
                  );
                  this.waitFrames(5);
               }
            }
         );
      this.steps
         .add(
            () -> {
               HudEditorScreen e = this.editor();
               if (e != null) {
                  HudElement el = ping.getElement();
                  float l = el.left(e.getHudWidth());
                  float t = el.top(e.getHudHeight());
                  float rgt = l + el.scaledWidth();
                  float bot = t + el.scaledHeight();
                  float s0 = el.getScale();
                  float wantS = Math.max((el.scaledWidth() + 40.0F) / el.getWidth(), (el.scaledHeight() + 12.0F) / el.getHeight());
                  this.dragHud(e, rgt, bot, rgt + 40.0F, bot + 12.0F);
                  this.check(
                     "corner handle resizes the Ping",
                     el.getScale() > s0 && near(el.getScale(), wantS, 0.08F),
                     "scale " + f(s0) + " -> " + f(el.getScale()) + " (want " + f(wantS) + ")"
                  );
                  this.waitFrames(8);
                  this.waitSaved();
               }
            }
         );
      this.steps.add(() -> this.shotAfter("uitest-32-editor-ping.png", 8));
      this.steps
         .add(
            () -> {
               HudElement el = ping.getElement();

               try {
                  JsonObject p = this.readConfig().getAsJsonObject("modules").getAsJsonObject("ping");
                  JsonObject hud = p.getAsJsonObject("hud");
                  JsonObject s = p.getAsJsonObject("settings");
                  boolean ok = p.get("enabled").getAsBoolean()
                     && near(hud.get("scale").getAsFloat(), el.getScale(), 1.0E-4F)
                     && near(hud.get("x").getAsFloat(), el.getOffsetX(), 1.0E-5F)
                     && near(hud.get("y").getAsFloat(), el.getOffsetY(), 1.0E-5F)
                     && hud.get("anchor").getAsString().equals(el.getAnchor().name())
                     && s.get("shadow").getAsBoolean()
                     && s.get("background").getAsBoolean()
                     && "PING_NUMBER_MS".equals(s.get("format").getAsString());
                  this.check("Ping settings and layout saved to config.json", ok, p.toString());
               } catch (Exception var8) {
                  this.check("Ping settings and layout saved to config.json", false, var8.toString());
               }

               try {
                  PingCounterModule fresh = (new AetherisCore(this.core.config.getFile())).pingCounter;
                  HudElement fe = fresh.getElement();
                  this.check(
                     "Ping reloads from config.json",
                     fresh.isEnabled()
                        && fresh.format.get() == ping.format.get()
                        && fe.getAnchor() == el.getAnchor()
                        && near(fe.getScale(), el.getScale(), 1.0E-4F)
                        && near(fe.getOffsetX(), el.getOffsetX(), 1.0E-5F)
                        && near(fe.getOffsetY(), el.getOffsetY(), 1.0E-5F),
                     "reloaded " + fe.getAnchor() + " " + f(fe.getOffsetX()) + "," + f(fe.getOffsetY()) + " x" + f(fe.getScale())
                  );
               } catch (Exception var7) {
                  this.check("Ping reloads from config.json", false, var7.toString());
               }

               this.tapKey(this.core.modules.client.openGuiKey.get());
               this.waitTicks(3);
            }
         );
      this.steps.add(() -> {
         this.tapKey(this.core.modules.client.openGuiKey.get());
         this.waitTicks(3);
      });
      this.steps.add(() -> {
         this.check("Ping section ends with the menu closed", this.mc.f_70816363 == null, String.valueOf(this.mc.f_70816363));
         ping.resetSettings();
         this.waitFrames(5);
      });
   }

   private void buildFullbrightSteps() {
      FullbrightModule fb = this.core.fullbright;
      this.steps.add(() -> {
         if (ArcFrame.full()) {
            C_94760802 part = new C_94760802(new C_71122779(16), 0, 0);
            part.m_10355419(-2.0F, -2.0F, -2.0F, 4, 4, 4);
            int before = CompatRecorder.capturedLists();
            long calls = ArcFrame.glCallsCounted();
            part.m_33570678(0.0625F);
            part.m_33570678(0.0625F);
            int added = CompatRecorder.capturedLists() - before;
            long gl = ArcFrame.glCallsCounted() - calls;
            this.check("fresh model compiles once without GL", added == 1 && gl == 0L, added + " captured lists, " + gl + " GL calls");
         }
      });
      this.steps.add(() -> {
         fb.resetSettings();
         this.gammaBefore = this.mc.f_58088711.f_38408446;
         this.gammaLineBefore = this.optionsLineStarting("gamma:");
         this.setServerTime(18000L);
         this.waitTicks(50);
      });
      this.steps
         .add(
            () -> {
               int[] lm = this.lightmap();
               this.lightDark0 = lm[0];
               this.lightSky15 = lm[240];
               this.lightFills = Fullbright.lightmapFills;
               this.check(
                  "control: with Fullbright off the lightmap is vanilla's (dark caves, dark sky at midnight)",
                  !fb.isEnabled() && !isWhite(lm[0]) && !isWhite(lm[240]) && this.mc.f_26407825.m_08839739() % 24000L > 13000L,
                  "no light " + hex(lm[0]) + ", open sky " + hex(lm[240]) + ", time " + this.mc.f_26407825.m_08839739() % 24000L
               );
               this.shotAfter("uitest-33-fullbright-off-night.png", 2);
            }
         );
      this.steps.add(() -> this.openMenuByKey());
      this.steps.add(() -> {
         AetherisScreen m = this.menu();
         if (m == null) {
            this.check("menu opens for Fullbright", false, String.valueOf(this.mc.f_70816363));
         } else {
            this.navTo(m, "Visual");
            Widgets.Widget r = m.findRow("Fullbright");
            this.check("Visual page lists Fullbright (off by default)", r != null && !fb.isEnabled(), "row " + (r != null) + ", enabled " + fb.isEnabled());
            this.waitFrames(15);
         }
      });
      this.steps.add(() -> this.shotAfter("uitest-34-menu-visual.png", 10));
      this.steps.add(() -> {
         this.glCallsBefore = ArcFrame.full() ? ArcFrame.glCallsCounted() : 0L;
         Widgets.Widget r = this.row("Fullbright");
         if (r != null) {
            this.clickUi(((Widgets.ModuleCard)r).switchPoint(), 0);
         }

         this.check("Fullbright enables from the menu", fb.isEnabled(), "enabled=" + fb.isEnabled());
         this.waitFrames(10);
      });
      this.steps.add(() -> {
         this.menu().injectKey('\u0000', 1);
         this.waitTicks(4);
      });
      this.steps
         .add(
            () -> {
               int[] lm = this.lightmap();
               this.check(
                  "Fullbright: every lightmap texel is full white",
                  allWhite(lm) && Fullbright.lightmapFills > this.lightFills,
                  "darkest " + hex(darkest(lm)) + ", lightmap updates replaced " + (Fullbright.lightmapFills - this.lightFills)
               );
               this.check(
                  "Fullbright raises the dark texels (no light; open sky at midnight)",
                  luma(lm[0]) > luma(this.lightDark0) && luma(lm[240]) > luma(this.lightSky15),
                  hex(this.lightDark0) + " -> " + hex(lm[0]) + ", " + hex(this.lightSky15) + " -> " + hex(lm[240])
               );
               if (ArcFrame.full()) {
                  String diff = ArcFrame.checkLightmapMirror();
                  String r = ArcFrame.rendererName();
                  String api = ArcFrame.apiName();
                  this.check(
                     r + ": the " + api + " lightmap (texture mirror) holds the full-white colours",
                     diff == null && allWhite(lm),
                     diff == null ? api + " texture == EntityRenderer's colours (256 texels, read back from the GPU)" : diff
                  );
                  long gl = ArcFrame.glCallsCounted() - this.glCallsBefore;
                  this.check(r + ": no GL call in the frames while Fullbright is switched on and applied", gl == 0L, gl + " GL calls");
               } else {
                  int[] g = this.glLightmap();
                  this.check(
                     "GL: the GL lightmap texture holds the full-white colours",
                     g != null && allWhite(g) && Arrays.equals(g, lm),
                     g == null ? "size mismatch" : "darkest GL texel " + hex(darkest(g))
                  );
               }

               this.check(
                  "Fullbright leaves the gamma option alone (game settings and options.txt)",
                  this.mc.f_58088711.f_38408446 == this.gammaBefore
                     && String.valueOf(this.gammaLineBefore).equals(String.valueOf(this.optionsLineStarting("gamma:"))),
                  "gamma "
                     + this.gammaBefore
                     + " -> "
                     + this.mc.f_58088711.f_38408446
                     + ", options.txt '"
                     + this.gammaLineBefore
                     + "' -> '"
                     + this.optionsLineStarting("gamma:")
                     + "'"
               );
               this.shotAfter("uitest-35-fullbright-on-night.png", 2);
            }
         );
      this.steps
         .add(
            () -> {
               FullbrightKey k = FullbrightKey.get();
               this.check(
                  "Controls has 'Toggle Fullbright' (category Aetheris), unbound by default",
                  k != null
                     && ArrayUtils.contains(this.mc.f_58088711.f_41636781, k)
                     && "Aetheris".equals(k.m_15552056())
                     && k.m_34830082() == 0
                     && k.m_31350030() == 0,
                  k == null
                     ? "missing"
                     : "'" + k.m_82538581() + "' in " + k.m_15552056() + ", key " + keyText(k.m_31350030()) + ", default " + keyText(k.m_34830082())
               );
               if (k != null) {
                  k.m_05281935(34);
                  C_23708450.m_95396469();
               }

               this.tapKey(34);
               this.waitTicks(4);
            }
         );
      this.steps
         .add(
            () -> {
               int[] lm = this.lightmap();
               this.check("the Fullbright key (bound to G) turns it off", !fb.isEnabled(), "enabled=" + fb.isEnabled());
               this.check(
                  "Fullbright off gives vanilla's lightmap back",
                  lm[0] == this.lightDark0 && !allWhite(lm),
                  "no light " + hex(lm[0]) + " (before " + hex(this.lightDark0) + ")"
               );
               this.tapKey(34);
               this.waitTicks(4);
            }
         );
      this.steps.add(() -> {
         this.check("the Fullbright key turns it on again", fb.isEnabled() && allWhite(this.lightmap()), "enabled=" + fb.isEnabled());
         this.waitSaved();
      });
      this.steps
         .add(
            () -> {
               try {
                  JsonObject m = this.readConfig().getAsJsonObject("modules").getAsJsonObject("fullbright");
                  this.check(
                     "Fullbright state saved to config.json",
                     m.get("enabled").getAsBoolean() && (new AetherisCore(this.core.config.getFile())).fullbright.isEnabled(),
                     m.toString()
                  );
               } catch (Exception var3) {
                  this.check("Fullbright state saved to config.json", false, var3.toString());
               }

               FullbrightKey.get().m_05281935(0);
               C_23708450.m_95396469();
               fb.resetSettings();
               this.setServerTime(6000L);
               this.waitTicks(30);
            }
         );
   }

   private void buildAnimationsSteps() {
      AnimationsModule animations = this.core.animations;
      String backend = Opt.arcFullAsked() ? ArcFrame.rendererName() : "opengl";
      JsonObject itemSizeBefore = new JsonObject();
      JsonObject titleBefore = new JsonObject();
      JsonObject hurtCamBefore = new JsonObject();
      this.steps.add(() -> {
         Features.ITEM_SIZE.save(itemSizeBefore);
         Features.TITLES.save(titleBefore);
         this.core.hurtCam.save(hurtCamBefore);
         this.openMenuByKey();
      });
      this.steps
         .add(
            () -> {
               AetherisScreen m = this.menu();
               if (m != null) {
                  this.navTo(m, "Visual");
               }

               Widgets.Widget entry = this.row("1.7 Animations");
               this.check(
                  "Visual lists 1.7 Animations disabled by default",
                  entry instanceof Widgets.ModuleCard && !animations.isEnabled(),
                  "row " + (entry != null) + ", enabled " + animations.isEnabled()
               );
               if (entry instanceof Widgets.ModuleCard) {
                  this.clickUi(((Widgets.ModuleCard)entry).switchPoint(), 0);
                  this.clickRow("1.7 Animations", 0);
               }

               this.check(
                  "1.7 Animations switch enables the module and the row opens its settings",
                  animations.isEnabled() && m != null && m.getOpenModule() == animations,
                  "enabled " + animations.isEnabled() + ", module " + (m == null ? null : m.getOpenModule())
               );
            }
         );
      this.steps.add(() -> this.shotAfter("uitest-38-animations-" + backend + ".png", 12));
      this.steps
         .add(
            () -> {
               if (this.menu() != null && this.menu().getOpenModule() == animations) {
                  this.check(
                     "1.7 Animations groups its options under First person, Players and Camera and HUD",
                     this.row("First person") instanceof Widgets.Header
                        && this.row("Players") instanceof Widgets.Header
                        && this.row("Camera and HUD") instanceof Widgets.Header,
                     "section headers"
                  );
                  this.clickRow("Block hitting", 0);
                  this.clickRow("Wide arms", 0);
                  this.check(
                     "1.7 Animations toggles change the preferences",
                     !animations.block.get() && animations.wideArms.get(),
                     "block hitting " + animations.block.get() + ", wide arms " + animations.wideArms.get()
                  );
                  this.check(
                     "1.7 Animations no longer holds the options other modules took over",
                     this.row("Shake Intensity") == null
                        && this.row("No Shake") == null
                        && this.row("Left Handed") == null
                        && this.row("Item Scale X") == null
                        && this.row("Movable Titles") == null,
                     "old rows"
                  );
                  this.waitMillis(900L);
               }
            }
         );
      this.steps
         .add(
            () -> {
               JsonObject expected = new JsonObject();
               animations.save(expected);
               JsonObject saved = this.readConfig().getAsJsonObject("modules").getAsJsonObject("animations");
               JsonObject restored = new JsonObject();
               (new AetherisCore(this.core.config.getFile())).animations.save(restored);
               this.check(
                  "1.7 Animations preferences and enabled state survive a config reload",
                  animations.isEnabled() && expected.equals(saved) && expected.equals(restored),
                  String.valueOf(saved)
               );
               animations.block.reset();
               animations.wideArms.reset();
               AetherisScreen m = this.menu();
               if (m != null) {
                  m.openModule(this.core.hurtCam);
               }
            }
         );
      this.steps
         .add(
            () -> {
               Widgets.Widget intensity = this.row("Intensity");
               this.check(
                  "HurtCam opens with its intensity at 0 (no tilt)",
                  intensity instanceof Widgets.Slider && this.core.hurtCam.intensity.get() == 0.0,
                  String.valueOf(this.core.hurtCam.intensity.get())
               );
               if (intensity instanceof Widgets.Slider) {
                  this.clickUi(((Widgets.Slider)intensity).pointAt(1.0), 0);
               }

               this.check(
                  "HurtCam's intensity reaches 1 (vanilla's tilt)", this.core.hurtCam.intensity.get() == 1.0, String.valueOf(this.core.hurtCam.intensity.get())
               );
               AetherisScreen m = this.menu();
               if (m != null) {
                  m.openModule(Features.ITEM_SIZE);
               }
            }
         );
      this.steps
         .add(
            () -> {
               this.check(
                  "Item Size holds the item's width, height and depth, the left hand and steady buckets",
                  this.row("Shape") instanceof Widgets.Header
                     && this.row("Width") instanceof Widgets.Slider
                     && this.row("Height") instanceof Widgets.Slider
                     && this.row("Depth") instanceof Widgets.Slider
                     && this.row("Left hand") != null
                     && this.row("Steady buckets") != null,
                  "rows"
               );
               AetherisScreen m = this.menu();
               if (m != null) {
                  m.openModule(Features.TITLES);
               }
            }
         );
      this.steps
         .add(
            () -> {
               this.check(
                  "Title can move the titles",
                  this.row("Left and right") instanceof Widgets.Slider && this.row("Up and down") instanceof Widgets.Slider,
                  "rows"
               );
               this.mc.m_52715402(null);
               this.mc.f_58088711.f_33865429 = 0;
               this.mc.f_58088711.f_63869242 = true;
               this.waitFrames(3);
            }
         );
      this.steps
         .add(
            () -> {
               this.checkDebugRenderer();
               this.check(
                  "F3 is open in game with 1.7 Animations enabled",
                  this.mc.f_70816363 == null && this.mc.f_58088711.f_63869242 && animations.isEnabled(),
                  "1.7 Animations " + animations.isEnabled()
               );
               this.debugScreenshot = new File(new File(this.mc.f_25803373, "screenshots"), "uitest-39-f3-" + backend + ".png");
               Files.deleteIfExists(this.debugScreenshot.toPath());
               this.shotAfter(this.debugScreenshot.getName(), 2);
               this.deadline = System.nanoTime() + 5000000000L;
            }
         );
      this.steps
         .add(
            () -> {
               BufferedImage image = readShot(this.debugScreenshot);
               if (image == null && System.nanoTime() < this.deadline) {
                  this.stepIndex--;
                  this.waitMillis(50L);
               } else {
                  this.check(
                     "F3 screenshot saved at the game resolution",
                     image != null && image.getWidth() == this.mc.f_31800787 && image.getHeight() == this.mc.f_74192110,
                     String.valueOf(this.debugScreenshot)
                  );
                  this.mc.f_58088711.f_63869242 = false;
                  this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = new C_88708284(C_97448347.f_77207181);
                  this.waitTicks(10);
               }
            }
         );
      this.withoutMobs();
      this.steps.add(() -> this.animShot17 = this.animShot("uitest-40-sword-17-" + backend + ".png"));
      this.steps.add(() -> {
         animations.setEnabled(false);
         this.animShotVanilla = this.animShot("uitest-40b-sword-18-" + backend + ".png");
      });
      this.steps.add(() -> {
         if (this.animShotsCompared("1.7 Animations holds the sword in first person unlike 1.8", this.animShot17, this.animShotVanilla)) {
            animations.setEnabled(true);
            ItemSize items = Features.ITEM_SIZE;
            items.setEnabled(true);
            items.leftHand.set(true);
            this.animShotVanilla = this.animShot("uitest-41-left-" + backend + ".png");
         }
      });
      this.steps.add(() -> {
         if (this.animShotsCompared("Item Size's left hand mirrors the item", this.animShot17, this.animShotVanilla)) {
            Features.ITEM_SIZE.load(itemSizeBefore);
            C_88708284 sword = HurtTestScene.enchanted(C_97448347.f_77207181);
            this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = sword;
            this.waitTicks(10);
         }
      });
      this.mobsAgain();
      this.steps.add(() -> {
         C_88708284 stack = this.mc.f_28396371.m_68650840();
         this.check("1.7 Animations fixture holds an enchanted sword", stack != null && stack.m_37020759(), "item ready");
         this.shotAfter("uitest-41b-glint-" + backend + ".png", 2);
      });
      this.steps.add(() -> {
         C_88708284 stack = this.mc.f_28396371.m_68650840();
         if (stack != null) {
            C_23708450.m_57566831(this.mc.f_58088711.f_49149367.m_31350030(), true);
            this.mc.f_28396371.m_66233697(stack, stack.m_56605398());
            this.mc.f_28396371.m_68509015();
            this.shotAfter("uitest-42-block-" + backend + ".png", 1);
         }
      });
      this.steps.add(() -> {
         this.check("Enchanted sword blocks while 1.7 Animations is enabled", this.mc.f_28396371.m_12809585() && animations.isEnabled(), "blocking pose");
         this.mc.f_58088711.f_33865429 = 2;
         this.shotAfter("uitest-43-block-third-" + backend + ".png", 3);
      });
      this.steps.add(() -> {
         this.mc.f_58088711.f_33865429 = 0;
         C_23708450.m_57566831(this.mc.f_58088711.f_49149367.m_31350030(), false);
         this.mc.f_28396371.m_76118449();
         this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = new C_88708284(C_53524147.f_59963875);
         this.waitTicks(10);
      });
      this.steps.add(() -> this.shotAfter("uitest-44-furnace-" + backend + ".png", 2));
      this.steps.add(() -> {
         this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = new C_88708284(C_97448347.f_09748618);
         this.waitTicks(10);
      });
      this.steps.add(() -> {
         C_88708284 stack = this.mc.f_28396371.m_68650840();
         if (stack != null) {
            C_23708450.m_57566831(this.mc.f_58088711.f_49149367.m_31350030(), true);
            this.mc.f_28396371.m_66233697(stack, stack.m_56605398());
            this.waitTicks(12);
         }
      });
      this.steps.add(() -> this.shotAfter("uitest-45-bow-" + backend + ".png", 1));
      this.steps.add(() -> {
         C_23708450.m_57566831(this.mc.f_58088711.f_49149367.m_31350030(), false);
         this.mc.f_28396371.m_76118449();
         this.mc.f_58088711.f_33865429 = this.perspectiveBefore;
         this.mc.f_58088711.f_63869242 = this.debugInfoBefore;
         this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = null;
         animations.load(this.animationsBefore);
         Features.ITEM_SIZE.load(itemSizeBefore);
         Features.TITLES.load(titleBefore);
         this.core.hurtCam.load(hurtCamBefore);
         this.core.config.saveNow();
      });
   }

   private File animShot(String name) {
      File f = new File(new File(this.mc.f_25803373, "screenshots"), name);

      try {
         Files.deleteIfExists(f.toPath());
      } catch (IOException var4) {
      }

      this.shotAfter(name, 3);
      this.deadline = System.nanoTime() + 5000000000L;
      return f;
   }

   private static BufferedImage readShot(File f) {
      if (f != null && f.isFile()) {
         try {
            return ImageIO.read(f);
         } catch (IOException var2) {
            return null;
         }
      } else {
         return null;
      }
   }

   private boolean animShotsCompared(String name, File a, File b) {
      BufferedImage ia = readShot(a);
      BufferedImage ib = readShot(b);
      if ((ia == null || ib == null) && System.nanoTime() < this.deadline) {
         this.stepIndex--;
         this.waitMillis(50L);
         return false;
      } else {
         double share = -1.0;
         if (ia != null && ib != null && ia.getWidth() == ib.getWidth() && ia.getHeight() == ib.getHeight()) {
            int w = ia.getWidth();
            int h = ia.getHeight();
            int changed = 0;
            int all = 0;

            for (int y = h * 45 / 100; y < h * 95 / 100; y += 2) {
               for (int x = w / 2; x < w; x += 2) {
                  int p = ia.getRGB(x, y);
                  int q = ib.getRGB(x, y);
                  int d = Math.max(
                     Math.abs((p >> 16 & 0xFF) - (q >> 16 & 0xFF)), Math.max(Math.abs((p >> 8 & 0xFF) - (q >> 8 & 0xFF)), Math.abs((p & 0xFF) - (q & 0xFF)))
                  );
                  if (d > 24) {
                     changed++;
                  }

                  all++;
               }
            }

            share = (double)changed / all;
         }

         this.check(name, share > 0.02, share < 0.0 ? "screenshots missing" : String.format(Locale.ROOT, "%.1f%% of the hand's corner differs", share * 100.0));
         return true;
      }
   }

   private void checkDebugRenderer() {
      boolean arc = ArcFrame.full();
      String backend = Opt.vulkanFullAsked() ? "Vulkan" : (ArcFrame.rendererName().equals("d3d12") ? "DirectX 12" : "DirectX 11");
      this.check(
         "F3 renderer test uses the requested backend",
         arc == Opt.arcFullAsked() && (!arc || Opt.autoAsked() || ArcFrame.rendererName().equals(System.getProperty("aetheris.renderer"))),
         arc ? ArcFrame.rendererName() : "OpenGL"
      );

      class DebugOverlay extends C_53551716 {
         DebugOverlay() {
            super(UiTestController.this.mc);
         }

         List<String> right() {
            return this.m_06346766();
         }

         List<String> left() {
            return this.m_05947706();
         }
      }

      DebugOverlay overlay = new DebugOverlay();
      long glCalls = arc ? ArcFrame.glCallsCounted() : 0L;
      List<String> left = overlay.left();
      this.check(
         "F3 left keeps the same frame line on both backends",
         left.size() > 2
            && left.get(2).matches("Aetheris: [0-9]+ fps rendered \\(GPU (marker|fence)\\), [0-9]+ presents/s")
            && left.stream().filter(line -> line.startsWith("Aetheris: ")).count() == 1L
            && left.stream().noneMatch(line -> line.startsWith("Renderer: ")),
         "left rows: " + left.size()
      );
      List<String> right = overlay.right();
      int display = 0;

      while (display < right.size() && !right.get(display).startsWith("Display: ")) {
         display++;
      }

      List<String> identity = display + 2 < right.size() ? right.subList(display, display + 3) : Collections.emptyList();
      if (arc) {
         String version = Opt.vulkanFullAsked() ? "Vulkan [0-9]+\\.[0-9]+ \\| \\S+ x[0-9]+" : backend + " FL [0-9]+\\.[0-9]+";
         boolean valid = identity.size() == 3
            && identity.get(0).endsWith(")")
            && identity.get(1) != null
            && !identity.get(1).isBlank()
            && !identity.get(1).equals("Unknown adapter")
            && identity.get(2) != null
            && identity.get(2).matches(version);
         this.check("F3 right shows the " + backend + " adapter and version", valid, right.toString());
         long calls = ArcFrame.glCallsCounted() - glCalls;
         this.check("F3 right leaves OpenGL idle on " + backend, calls == 0L, calls + " GL calls");
      } else {
         String vendor = GL11.glGetString(7936);
         String renderer = GL11.glGetString(7937);
         String version = GL11.glGetString(7938);
         this.check(
            "F3 right preserves the OpenGL vendor, renderer and version",
            identity.size() == 3
               && vendor != null
               && renderer != null
               && version != null
               && identity.get(0).endsWith("(" + vendor + ")")
               && renderer.equals(identity.get(1))
               && version.equals(identity.get(2)),
            right.toString()
         );
      }
   }

   private static byte[] testPng(int rgb) throws IOException {
      BufferedImage img = new BufferedImage(16, 16, 2);

      for (int y = 0; y < 16; y++) {
         for (int x = 0; x < 16; x++) {
            img.setRGB(x, y, 0xFF000000 | rgb);
         }
      }

      ByteArrayOutputStream out = new ByteArrayOutputStream();
      ImageIO.write(img, "png", out);
      return out.toByteArray();
   }

   private static void testZip(File f, String[] names, byte[][] data) throws IOException {
      try (ZipOutputStream z = new ZipOutputStream(new FileOutputStream(f))) {
         z.putNextEntry(new ZipEntry("pack.mcmeta"));
         z.write("{\"pack\":{\"pack_format\":1,\"description\":\"uitest\"}}".getBytes(StandardCharsets.UTF_8));
         z.closeEntry();

         for (int i = 0; i < names.length; i++) {
            z.putNextEntry(new ZipEntry(names[i]));
            z.write(data[i]);
            z.closeEntry();
         }
      }
   }

   private static byte[] zipEntry(File f, String name) {
      try {
         byte[] var5;
         try (ZipFile z = new ZipFile(f)) {
            ZipEntry e = z.getEntry(name);
            if (e == null) {
               return null;
            }

            try (InputStream in = z.getInputStream(e)) {
               var5 = in.readAllBytes();
            }
         }

         return var5;
      } catch (IOException var11) {
         return null;
      }
   }

   private void buildPackMakerSteps() {
      String sword = "assets/minecraft/textures/items/diamond_sword.png";
      String iron = "assets/minecraft/textures/items/iron_sword.png";
      String stone = "assets/minecraft/textures/blocks/stone.png";
      byte[][] png = new byte[3][];
      this.steps
         .add(
            () -> {
               File dir = this.mc.m_21067396().m_08141491();
               this.packSrc1 = new File(dir, "aetheris-uitest-base.zip");
               this.packSrc2 = new File(dir, "aetheris-uitest-swords.zip");
               this.packOut = new File(dir, "aetheris-uitest-mix.zip");

               try {
                  png[0] = testPng(3170496);
                  png[1] = testPng(12595248);
                  png[2] = testPng(3194976);
                  testZip(
                     this.packSrc1,
                     new String[]{
                        "assets/minecraft/textures/items/diamond_sword.png",
                        "assets/minecraft/textures/items/iron_sword.png",
                        "assets/minecraft/textures/blocks/stone.png"
                     },
                     new byte[][]{png[0], png[0], png[2]}
                  );
                  testZip(
                     this.packSrc2,
                     new String[]{"assets/minecraft/textures/items/diamond_sword.png", "assets/minecraft/textures/blocks/dirt.png"},
                     new byte[][]{png[1], png[1]}
                  );
               } catch (IOException var4x) {
                  this.check("Pack maker: test packs written", false, var4x.toString());
               }

               PacksScreen packs = new PacksScreen(null);
               this.packMaker = new PackMakerScreen(packs);
               this.mc.m_52715402(this.packMaker);
               this.waitFrames(4);
            }
         );
      this.steps.add(() -> {
         boolean listed = this.packMaker.testPacks().contains(this.packSrc1) && this.packMaker.testPacks().contains(this.packSrc2);
         this.check("Pack maker: lists the installed packs", listed, String.valueOf(this.packMaker.testPacks()));
         this.packMaker.testMake("aetheris-uitest-mix", this.packSrc1, PackMaker.Part.SWORDS, this.packSrc2);
         this.deadline = System.nanoTime() + 20000000000L;
         this.waitFrames(2);
      });
      this.steps
         .add(
            () -> {
               if (this.packMaker.testWorking() && System.nanoTime() < this.deadline) {
                  this.stepIndex--;
                  this.waitFrames(5);
               } else {
                  byte[] s = zipEntry(this.packOut, "assets/minecraft/textures/items/diamond_sword.png");
                  byte[] i = zipEntry(this.packOut, "assets/minecraft/textures/items/iron_sword.png");
                  byte[] b = zipEntry(this.packOut, "assets/minecraft/textures/blocks/stone.png");
                  byte[] d = zipEntry(this.packOut, "assets/minecraft/textures/blocks/dirt.png");
                  byte[] meta = zipEntry(this.packOut, "pack.mcmeta");
                  boolean ok = s != null
                     && Arrays.equals(s, png[1])
                     && i != null
                     && Arrays.equals(i, png[0])
                     && b != null
                     && Arrays.equals(b, png[2])
                     && d == null
                     && meta != null
                     && new String(meta, StandardCharsets.UTF_8).contains("\"pack_format\":1");
                  this.check(
                     "Pack maker: swords from one pack, the rest from the base pack",
                     ok,
                     this.packMaker.testStatus()
                        + " (sword "
                        + (s == null ? "missing" : (Arrays.equals(s, png[1]) ? "from swords pack" : "wrong"))
                        + ", iron "
                        + (i != null)
                        + ", stone "
                        + (b != null)
                        + ", dirt left out "
                        + (d == null)
                        + ")"
                  );
                  long before = this.packOut.lastModified();
                  this.packMaker.testMake("aetheris-uitest-mix", this.packSrc2, null, null);
                  this.check(
                     "Pack maker: an existing pack is only replaced on a second click",
                     !this.packMaker.testWorking()
                        && this.packMaker.testStatus().contains("exists")
                        && this.packOut.lastModified() == before
                        && zipEntry(this.packOut, "assets/minecraft/textures/blocks/stone.png") != null,
                     this.packMaker.testStatus()
                  );
                  this.shotAfter("uitest-92-packmaker.png", 8);
               }
            }
         );
      this.steps.add(() -> {
         this.packMaker.testMake("aetheris-uitest-mix", this.packSrc2, null, null);
         this.deadline = System.nanoTime() + 20000000000L;
         this.waitFrames(2);
      });
      this.steps
         .add(
            () -> {
               if (this.packMaker.testWorking() && System.nanoTime() < this.deadline) {
                  this.stepIndex--;
                  this.waitFrames(5);
               } else {
                  this.check(
                     "Pack maker: the second click replaces it",
                     zipEntry(this.packOut, "assets/minecraft/textures/blocks/stone.png") == null
                        && zipEntry(this.packOut, "assets/minecraft/textures/items/diamond_sword.png") != null,
                     this.packMaker.testStatus()
                  );
               }
            }
         );
      this.steps.add(() -> {
         this.mc.m_52715402(null);

         for (File f : new File[]{this.packSrc1, this.packSrc2, this.packOut}) {
            if (f != null && f.exists() && !f.delete()) {
               f.deleteOnExit();
            }
         }

         this.waitTicks(2);
      });
   }

   private static String streamText(File stream) {
      try {
         String var2;
         try (InputStream in = new InflaterInputStream(new FileInputStream(stream), new Inflater(true))) {
            var2 = new String(in.readAllBytes(), StandardCharsets.ISO_8859_1);
         }

         return var2;
      } catch (IOException var6) {
         return "";
      }
   }

   private void buildRecordingSteps() {
      RecordingSettings rs = this.core.modules.recording;
      this.steps.add(() -> {
         rs.resetSettings();
         rs.mode.set(RecordingSettings.Mode.MANUAL);
         this.mc.m_52715402(null);
         Recorder.requestToggle();
         this.waitTicks(5);
      });
      this.steps.add(() -> {
         this.check("Recordings: manual recording starts", Recorder.isRecording(), "error " + Recorder.lastError());
         C_32594356 p = new C_32594356(this.mc.f_28396371).m_78204897(3, 0, 0);
         this.recBlock = p;
         this.mc.f_28396371.m_83442988("/time set 6000");
         this.mc.f_28396371.m_83442988("/setblock " + p.m_32364273() + " " + p.m_62825721() + " " + p.m_23514936() + " minecraft:gold_block");
         this.mc.f_28396371.m_68509015();
         this.waitMillis(1500L);
      });
      this.steps.add(() -> {
         this.mc.f_28396371.f_80130373 += 40.0F;
         this.mc.m_52715402(new C_70699216(this.mc.f_28396371));
         this.recInvAt = Recorder.recordedMillis();
         this.waitMillis(800L);
      });
      this.steps
         .add(
            () -> {
               this.mc.m_52715402(new C_63704535("hello from the test"));
               List<Recording> list = RecordingStore.list();
               this.check(
                  "Recordings: a running recording can be starred",
                  !list.isEmpty() && RecordingStore.setStarred(list.get(0), true),
                  list.size() + " recordings"
               );
               this.waitMillis(600L);
            }
         );
      this.steps.add(() -> {
         this.mc.m_52715402(new C_63704535("/login uitest-secret"));
         this.waitMillis(300L);
      });
      this.steps.add(() -> {
         this.mc.m_52715402(new AetherisScreen(null));
         this.recMenuAt = Recorder.recordedMillis();
         this.waitMillis(700L);
      });
      this.steps
         .add(
            () -> {
               this.mc.m_52715402(null);
               this.mc
                  .f_28396371
                  .m_83442988(
                     "/setblock "
                        + this.recBlock.m_32364273()
                        + " "
                        + (this.recBlock.m_62825721() + 1)
                        + " "
                        + this.recBlock.m_23514936()
                        + " minecraft:diamond_block"
                  );
               this.mc.f_28396371.f_80130373 -= 80.0F;
               this.waitMillis(1000L);
            }
         );
      this.steps.add(() -> {
         this.recSavedLimit = this.mc.f_58088711.f_35709851;
         this.mc.f_58088711.f_35709851 = 60;
         this.waitMillis(300L);
      });
      this.steps.add(() -> {
         this.recTurnStart = Recorder.recordedMillis();
         this.recTurnFrames = this.frameCounter;
         this.recTurnNanos = System.nanoTime();
         this.waitFrames(1);
      });
      this.steps.add(() -> {
         if (System.nanoTime() - this.recTurnNanos < 1000000000L) {
            this.mc.f_28396371.f_80130373++;
            this.mc.f_28396371.f_03549461 = 10.0F * (float)Math.sin((System.nanoTime() - this.recTurnNanos) / 2.0E8);
            this.stepIndex--;
            this.waitFrames(1);
         } else {
            double fps = (this.frameCounter - this.recTurnFrames) / ((System.nanoTime() - this.recTurnNanos) / 1.0E9);
            this.mc.f_58088711.f_35709851 = this.recSavedLimit;
            this.check("Recordings: the turn is recorded at a capped frame rate", fps < 100.0, String.format("%.0f FPS", fps));
            this.waitMillis(500L);
         }
      });
      this.steps.add(() -> {
         Recorder.requestToggle();
         this.deadline = System.nanoTime() + 10000000000L;
         this.waitTicks(10);
      });
      this.steps
         .add(
            () -> {
               if (Recorder.finishing() && System.nanoTime() < this.deadline) {
                  this.stepIndex--;
                  this.waitTicks(1);
               } else {
                  List<Recording> list = RecordingStore.list();
                  this.recTest = list.isEmpty() ? null : list.get(0);
                  boolean ok = !Recorder.isRecording()
                     && this.recTest != null
                     && this.recTest.complete
                     && this.recTest.frames > 60L
                     && this.recTest.durationMs >= 4000L
                     && this.recTest.stream().isFile();
                  this.check(
                     "Recordings: stopping keeps a complete recording",
                     ok,
                     this.recTest == null
                        ? "none"
                        : this.recTest.name
                           + ", "
                           + this.recTest.durationMs
                           + " ms, "
                           + this.recTest.frames
                           + " frames, "
                           + this.recTest.ticks
                           + " ticks, "
                           + this.recTest.size()
                           + " bytes, complete "
                           + this.recTest.complete
                  );
                  this.check("Recordings: the star set while recording is kept", this.recTest != null && this.recTest.starred, "");
                  String stream = this.recTest == null ? "" : streamText(this.recTest.stream());
                  this.check(
                     "Recordings: of a typed command only its name is stored",
                     stream.contains("hello from the test") && stream.contains("/login ***") && !stream.contains("uitest-secret"),
                     stream.length() + " bytes"
                  );
                  this.mc.m_52715402(new AetherisScreen(null, AetherisScreen.Page.RECORDINGS));
                  this.shotAfter("uitest-90-recordings.png", 12);
               }
            }
         );
      this.steps.add(() -> {
         this.mc.m_52715402(null);
         this.bufClip = null;
         rs.buffer.set(true);
         rs.bufferSeconds.set(5.0);
         rs.bufferKey.set(22);
         this.bufBase = this.recBlock.m_78204897(0, 0, 3);
         this.waitMillis(1000L);
      });
      this.steps.add(() -> {
         this.check("Replay buffer: it runs in the world once switched on", Recorder.bufferMillis() >= 0L, "error " + Recorder.lastError());
         this.mc.f_28396371.m_83442988("/setblock " + at(this.bufBase) + " minecraft:emerald_block");
         this.waitMillis(5000L);
      });
      this.steps.add(() -> {
         long held = Recorder.bufferMillis();
         this.check("Replay buffer: after 6 s it holds the kept 5 s", held >= 4900L && held <= 5000L, held + " ms");
         this.mc.f_28396371.m_83442988("/setblock " + at(this.bufBase.m_61542932()) + " minecraft:lapis_block");
         this.waitMillis(1500L);
      });
      this.steps.add(() -> {
         this.bufBefore.clear();

         for (Recording r : RecordingStore.list()) {
            this.bufBefore.add(r.dir);
         }

         this.tapKey(22);
         this.deadline = System.nanoTime() + 20000000000L;
         this.waitMillis(200L);
      });
      this.steps
         .add(
            () -> {
               String notice = Recorder.saveNotice();
               if ((notice == null || notice.startsWith("Saving")) && System.nanoTime() < this.deadline) {
                  this.stepIndex--;
                  this.waitMillis(100L);
               } else {
                  for (Recording r : RecordingStore.list()) {
                     if (!this.bufBefore.contains(r.dir)) {
                        this.bufClip = r;
                     }
                  }

                  this.check(
                     "Replay buffer: the save key saves the last 5 s as a recording",
                     notice != null
                        && notice.startsWith("Saved the last 0:05")
                        && this.bufClip != null
                        && this.bufClip.complete
                        && this.bufClip.durationMs >= 4500L
                        && this.bufClip.durationMs <= 5200L
                        && this.bufClip.frames > 20L
                        && this.bufClip.stream().isFile(),
                     notice
                        + "; "
                        + (
                           this.bufClip == null
                              ? "no recording"
                              : this.bufClip.durationMs
                                 + " ms, "
                                 + this.bufClip.frames
                                 + " frames, "
                                 + this.bufClip.ticks
                                 + " ticks, "
                                 + this.bufClip.size()
                                 + " bytes"
                        )
                  );
                  this.mc.m_52715402(new AetherisScreen(null, AetherisScreen.Page.CAPTURE));
                  this.shotAfter("uitest-90b-buffer.png", 12);
               }
            }
         );
      this.steps
         .add(
            () -> {
               this.check(
                  "Replay buffer: the Recording page lists its options and a save button",
                  this.row("Replay buffer") != null
                     && this.row("Keep the last") instanceof Widgets.Slider
                     && this.row("Save key") != null
                     && this.row("Save the replay buffer") != null,
                  "rows"
               );
               rs.buffer.set(false);
               this.mc.m_52715402(null);
               this.waitTicks(3);
            }
         );
      this.steps.add(() -> this.check("Replay buffer: switching it off frees it", Recorder.bufferMillis() < 0L, String.valueOf(Recorder.bufferMillis())));
      ReplayChecks replays = new ReplayChecks(this);
      replays.record();
      this.steps.add(() -> {
         this.tickAction = () -> {
            this.mc.f_26407825.m_99760164();
            this.mc.m_85741928(null);
            this.mc.m_52715402(new C_95462098());
         };
         this.waitTicks(20);
      });
      this.steps.add(() -> {
         if (this.recTest != null) {
            this.recOpened = false;
            this.recOpenError = null;
            Replay.openAsync(this.recTest, p -> {}, err -> {
               this.recOpenError = err;
               this.recOpened = true;
               if (err == null) {
                  this.mc.m_52715402(new ReplayScreen(new C_95462098()));
               }
            });
            this.deadline = System.nanoTime() + 30000000000L;
            this.waitMillis(250L);
         }
      });
      this.steps
         .add(
            () -> {
               if (this.recTest != null) {
                  ReplaySession s = Replay.session();
                  boolean ready = this.recOpened && s != null && this.mc.f_26407825 != null && this.mc.f_28396371 != null && !s.catchingUp();
                  if (!ready && this.recOpenError == null && System.nanoTime() < this.deadline) {
                     this.stepIndex--;
                     this.waitMillis(250L);
                  } else {
                     this.check(
                        "Recordings: a recording opens as a world with the recorded player",
                        ready && this.mc.f_28396371.getClass().getSimpleName().equals("ReplayPlayer") && this.mc.f_70816363 instanceof ReplayScreen,
                        "error "
                           + this.recOpenError
                           + ", world "
                           + (this.mc.f_26407825 != null)
                           + ", player "
                           + this.mc.f_28396371
                           + ", screen "
                           + this.mc.f_70816363
                     );
                     if (s != null) {
                        s.post(() -> s.setPlaying(true));
                     }

                     this.waitMillis(1800L);
                  }
               }
            }
         );
      this.steps
         .add(
            () -> {
               ReplaySession s = Replay.session();
               if (s != null) {
                  this.check(
                     "Recordings: playing moves through the recording",
                     s.position() > 1000000000L && s.error() == null,
                     "at " + s.position() / 1000000L + " ms of " + s.duration() / 1000000L + ", error " + s.error()
                  );
                  this.shotAfter("uitest-91-replay.png", 6);
               }
            }
         );
      this.steps.add(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            s.post(() -> {
               s.setPlaying(false);
               s.seek(s.duration());
            });
            this.deadline = System.nanoTime() + 20000000000L;
            this.waitMillis(150L);
         }
      });
      this.steps
         .add(
            () -> {
               ReplaySession s = Replay.session();
               if (s != null) {
                  if (s.catchingUp() && System.nanoTime() < this.deadline) {
                     this.stepIndex--;
                     this.waitMillis(150L);
                  } else {
                     C_81592558 gold = this.mc.f_26407825 == null ? null : this.mc.f_26407825.m_77852500(this.recBlock).m_41958956();
                     C_81592558 diamond = this.mc.f_26407825 == null ? null : this.mc.f_26407825.m_77852500(this.recBlock.m_61542932()).m_41958956();
                     long time = this.mc.f_26407825 == null ? -1L : this.mc.f_26407825.m_08839739() % 24000L;
                     this.check(
                        "Recordings: at the end the recorded world changes are there",
                        gold == C_53524147.f_44006784 && diamond == C_53524147.f_17806193 && time >= 6000L && time < 6400L,
                        "block " + gold + ", above " + diamond + ", time " + time
                     );
                     this.recChatEnd = this.chatLines();
                     s.post(() -> s.seek(0L));
                     this.deadline = System.nanoTime() + 20000000000L;
                     this.waitMillis(150L);
                  }
               }
            }
         );
      this.steps
         .add(
            () -> {
               ReplaySession s = Replay.session();
               if (s != null) {
                  if ((s.catchingUp() || this.mc.f_26407825 == null) && System.nanoTime() < this.deadline) {
                     this.stepIndex--;
                     this.waitMillis(150L);
                  } else {
                     C_81592558 gold = this.mc.f_26407825 == null ? null : this.mc.f_26407825.m_77852500(this.recBlock).m_41958956();
                     this.check(
                        "Recordings: seeking back to the start shows the world as it was",
                        s.position() == 0L && gold != C_53524147.f_44006784,
                        "at " + s.position() + ", block " + gold
                     );
                     int chat = this.chatLines();
                     this.check(
                        "Recordings: seeking back also takes back the chat",
                        chat < this.recChatEnd,
                        chat + " lines at the start, " + this.recChatEnd + " at the end"
                     );
                     rs.frameRate.set(RecordingSettings.FrameRate.FPS60);
                     String err = s.startExport(1000000000L, 3000000000L);
                     this.recJob = s.export();
                     this.check("Recordings: an export starts", err == null, String.valueOf(err));
                     this.deadline = System.nanoTime() + 120000000000L;
                     this.waitMillis(250L);
                  }
               }
            }
         );
      this.steps.add(() -> this.waitForExport("Recordings: a 2 s part exports at 60 FPS", 120));
      this.steps.add(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            rs.frameRate.set(RecordingSettings.FrameRate.FPS240);
            long from = Math.max(0L, this.recTurnStart) * 1000000L + 100000000L;
            String err = s.startExport(from, from + 500000000L);
            this.recJob = s.export();
            this.check("Recordings: a 240 FPS export starts", err == null, String.valueOf(err));
            this.deadline = System.nanoTime() + 120000000000L;
            this.waitMillis(250L);
         }
      });
      this.steps.add(() -> this.waitForExport("Recordings: half a second exports as 120 frames at 240 FPS", 120));
      this.steps
         .add(
            () -> {
               ReplaySession s = Replay.session();
               if (s != null) {
                  SliderSetting fps = rs.customFps;
                  fps.setFraction(1.0);
                  int top = fps.getInt();
                  fps.setFraction(Math.log(23.6) / Math.log(409.6));
                  int near240 = fps.getInt();
                  fps.set(60.0);
                  double at60 = fps.getFraction();
                  this.check(
                     "Recordings: the frame-rate slider reaches 4096 FPS and keeps low rates fine",
                     top == 4096 && near240 == 240 && at60 > 0.25 && at60 < 0.35,
                     "end " + top + ", drag near 240 lands on " + near240 + ", 60 FPS at " + String.format(Locale.ROOT, "%.3f", at60)
                  );
                  fps.reset();
                  rs.frameRate.set(RecordingSettings.FrameRate.FPS4096);
                  long from = Math.max(0L, this.recTurnStart) * 1000000L + 200000000L;
                  String err = s.startExport(from, from + 125000000L);
                  this.recJob = s.export();
                  this.check("Recordings: a 4096 FPS export starts", err == null, String.valueOf(err));
                  this.deadline = System.nanoTime() + 180000000000L;
                  this.waitMillis(250L);
               }
            }
         );
      this.steps.add(() -> this.waitForExport("Recordings: an eighth of a second exports as 512 frames at 4096 FPS", 512));
      this.steps
         .add(
            () -> {
               ReplaySession s = Replay.session();
               if (s != null) {
                  rs.advanced.set(true);
                  rs.customFps.set(60.0);
                  rs.blurMode.set(RecordingSettings.BlurMode.FRAME_BLEND);
                  rs.blendFps.set(960.0);
                  int blend = rs.exportSamples();
                  double blendShutter = rs.exportShutter();
                  rs.blurMode.set(RecordingSettings.BlurMode.MOTION_BLUR);
                  int motion = rs.exportSamples();
                  double motionShutter = rs.exportShutter();
                  float[] smooth = new ExportBlur(8, 1.0, RecordingSettings.Weighting.SMOOTH, 1.0, 1.0, ExportBlur.Sharp.AUTO, false).weights();
                  float[] trail = new ExportBlur(8, 1.0, RecordingSettings.Weighting.TRAIL, 1.0, 1.0, ExportBlur.Sharp.AUTO, false).weights();
                  this.check(
                     "Recordings: blur settings give the renders per frame and weights they describe",
                     blend == 16
                        && blendShutter == 1.0
                        && motion == 12
                        && motionShutter == 0.5
                        && smooth[0] == smooth[7]
                        && smooth[3] > smooth[0]
                        && trail[7] > trail[0],
                     "frame blend " + blend + " x " + blendShutter + ", motion blur " + motion + " x " + motionShutter
                  );
                  rs.advanced.set(false);
                  rs.blurMode.reset();
                  rs.blendFps.reset();
                  rs.customFps.reset();
                  StringBuilder presets = new StringBuilder();
                  boolean presetsOk = true;
                  int[] expected = new int[]{1, 4, 8, 16, 20, 32};
                  RecordingSettings.Blur[] blurs = RecordingSettings.Blur.values();

                  for (int i = 0; i < blurs.length; i++) {
                     rs.blur.set(blurs[i]);
                     presets.append(blurs[i]).append('=').append(rs.exportSamples()).append('x').append(rs.exportShutter()).append(' ');
                     presetsOk &= i < expected.length && rs.exportSamples() == expected[i] && rs.exportShutter() == (i == 0 ? 0.0 : 1.0);
                  }

                  presetsOk &= blurs.length == expected.length && !rs.exportBlur().linear() && rs.exportBlur().weighting() == RecordingSettings.Weighting.EQUAL;
                  this.check(
                     "Recordings: the simple motion blur presets blend 4, 8, 16, 20 and 32 equal renders over each frame, as editors do",
                     presetsOk,
                     presets.toString().trim()
                  );
                  StringBuilder loaded = new StringBuilder();

                  for (String old : new String[]{"LIGHT", "MEDIUM", "STRONG"}) {
                     rs.blur.load(new JsonPrimitive(old));
                     loaded.append(old).append("->").append(rs.blur.get()).append(' ');
                  }

                  this.check(
                     "Recordings: saved Light, Medium and Strong motion blur load as 4x, 8x and 16x",
                     loaded.toString().equals("LIGHT->4x MEDIUM->8x STRONG->16x "),
                     loaded.toString().trim()
                  );
                  rs.frameRate.set(RecordingSettings.FrameRate.FPS60);
                  rs.blur.set(RecordingSettings.Blur.X32);
                  long from = Math.max(0L, this.recTurnStart) * 1000000L + 100000000L;
                  String err = s.startExport(from, from + 250000000L);
                  this.recJob = s.export();
                  this.check("Recordings: a motion blur export starts", err == null && rs.exportSamples() == 32, String.valueOf(err));
                  this.deadline = System.nanoTime() + 180000000000L;
                  this.waitMillis(250L);
               }
            }
         );
      this.steps.add(() -> this.waitForExport("Recordings: a quarter second with 32x motion blur exports as 15 frames", 15));
      this.steps.add(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            this.core.modules.client.menuBlur.set(true);
            this.core.modules.client.menuBlurStrength.set(8.0);
            s.post(() -> {
               s.setPlaying(false);
               s.seek((this.recMenuAt + 350L) * 1000000L);
            });
            this.deadline = System.nanoTime() + 20000000000L;
            this.waitMillis(150L);
         }
      });
      this.steps.add(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            if (s.catchingUp() && System.nanoTime() < this.deadline) {
               this.stepIndex--;
               this.waitMillis(150L);
            } else {
               this.recPostFrames = PostEffects.frames;
               this.waitFrames(10);
            }
         }
      });
      this.steps
         .add(
            () -> {
               ReplaySession s = Replay.session();
               if (s != null) {
                  long post = PostEffects.frames - this.recPostFrames;
                  this.check(
                     "Recordings: no menu blur while the recording shows the client's menu (not shown)",
                     s.recordedScreen() == 5 && post == 0L,
                     "screen " + s.recordedScreen() + ", " + post + " post frames"
                  );
                  this.shotAfter("uitest-92-replay-menu.png", 3);
                  s.post(() -> s.seek((this.recInvAt + 350L) * 1000000L));
                  this.deadline = System.nanoTime() + 20000000000L;
                  this.waitMillis(150L);
               }
            }
         );
      this.steps.add(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            if (s.catchingUp() && System.nanoTime() < this.deadline) {
               this.stepIndex--;
               this.waitMillis(150L);
            } else {
               this.recPostFrames = PostEffects.frames;
               this.waitFrames(10);
            }
         }
      });
      this.steps
         .add(
            () -> {
               ReplaySession s = Replay.session();
               if (s != null) {
                  long post = PostEffects.frames - this.recPostFrames;
                  float want = Math.min(8.0F, 8.0F * this.mc.f_74192110 / 1080.0F);
                  if (!Opt.vulkanFullAsked()) {
                     this.check(
                        "Recordings: the menu blur is behind the recorded inventory at full strength",
                        s.recordedScreen() == 2 && post > 0L && near(PostEffects.lastBlur, want, 0.01F),
                        "screen " + s.recordedScreen() + ", " + post + " post frames, blur " + PostEffects.lastBlur + " (want " + want + ")"
                     );
                  }

                  this.core.modules.client.menuBlur.reset();
                  this.core.modules.client.menuBlurStrength.reset();
               }
            }
         );
      this.steps.add(() -> {
         Replay.close();
         this.mc.m_52715402(new C_95462098());
         rs.resetSettings();
         this.waitMillis(500L);
      });
      AloneChecks.fromTitle(this);
      this.steps.add(() -> this.waitMillis(1300L));
      this.steps
         .add(
            () -> {
               int cap = this.mc.m_53086118();
               int hz = ClientLimits.refreshHz();
               boolean focused = Display.isActive();
               int fps = Minecraft.m_10005242();
               int want = ClientLimits.limit(ClientLimits.menuLimit(this.mc.f_58088711.f_35709851));
               this.check(
                  "screens without a world follow the display refresh rate instead of vanilla's 30 FPS",
                  this.mc.f_26407825 == null && this.mc.f_70816363 instanceof C_95462098 && cap == want && (!focused || hz < 50 || cap > 30 && fps > 39),
                  "cap "
                     + cap
                     + ", refresh "
                     + hz
                     + " Hz, limit "
                     + this.mc.f_58088711.f_35709851
                     + ", focused "
                     + focused
                     + ", title screen "
                     + fps
                     + " FPS, world "
                     + (this.mc.f_26407825 != null)
               );
            }
         );
      AloneChecks.to(this);
      this.steps.add(() -> {
         if (this.bufClip != null) {
            this.recOpened = false;
            this.recOpenError = null;
            Replay.openAsync(this.bufClip, p -> {}, err -> {
               this.recOpenError = err;
               this.recOpened = true;
               if (err == null) {
                  this.mc.m_52715402(new ReplayScreen(new C_95462098()));
               }
            });
            this.deadline = System.nanoTime() + 30000000000L;
            this.waitMillis(250L);
         }
      });
      this.steps
         .add(
            () -> {
               if (this.bufClip != null) {
                  ReplaySession s = Replay.session();
                  boolean ready = this.recOpened && s != null && this.mc.f_26407825 != null && this.mc.f_28396371 != null && !s.catchingUp();
                  if (!ready && this.recOpenError == null && System.nanoTime() < this.deadline) {
                     this.stepIndex--;
                     this.waitMillis(250L);
                  } else {
                     C_81592558 before = !ready ? null : this.mc.f_26407825.m_77852500(this.bufBase).m_41958956();
                     C_81592558 inside = !ready ? null : this.mc.f_26407825.m_77852500(this.bufBase.m_61542932()).m_41958956();
                     long length = s == null ? -1L : s.duration() / 1000000L;
                     this.check(
                        "Replay buffer: the clip opens on the world as it was 5 s before the save",
                        ready && s.position() == 0L && before == C_53524147.f_28383203 && inside != C_53524147.f_20060080 && length >= 4500L && length <= 5200L,
                        "error " + this.recOpenError + ", block " + before + ", above " + inside + ", " + length + " ms"
                     );
                     this.shotAfter("uitest-91b-buffer-replay.png", 6);
                     if (s != null) {
                        s.post(() -> {
                           s.setPlaying(false);
                           s.seek(s.duration());
                        });
                     }

                     this.deadline = System.nanoTime() + 20000000000L;
                     this.waitMillis(150L);
                  }
               }
            }
         );
      this.steps
         .add(
            () -> {
               ReplaySession s = Replay.session();
               if (this.bufClip != null && s != null) {
                  if (s.catchingUp() && System.nanoTime() < this.deadline) {
                     this.stepIndex--;
                     this.waitMillis(150L);
                  } else {
                     C_81592558 inside = this.mc.f_26407825 == null ? null : this.mc.f_26407825.m_77852500(this.bufBase.m_61542932()).m_41958956();
                     this.check(
                        "Replay buffer: at the clip's end the block placed in it is there",
                        inside == C_53524147.f_20060080 && s.error() == null,
                        "above " + inside + ", error " + s.error()
                     );
                     Replay.close();
                     this.mc.m_52715402(new C_95462098());
                     this.check("Replay buffer: the clip can be deleted", RecordingStore.delete(this.bufClip), this.bufClip.dir.getName());
                     this.waitMillis(500L);
                  }
               }
            }
         );
      replays.watch();
      this.steps
         .add(
            () -> {
               this.check(
                  "Recordings: closing the recording leaves no world",
                  !Replay.active() && this.mc.f_26407825 == null && !this.mc.f_58088711.f_06955029 && this.mc.f_58088711.f_33865429 == 0,
                  "world " + (this.mc.f_26407825 != null) + ", hideGUI " + this.mc.f_58088711.f_06955029 + ", view " + this.mc.f_58088711.f_33865429
               );
               if (this.recTest != null) {
                  this.check("Recordings: the test recording can be deleted", RecordingStore.delete(this.recTest), this.recTest.dir.getName());
               }

               this.openWorldAgain();
               this.deadline = System.nanoTime() + 60000000000L;
               this.waitTicks(20);
            }
         );
      this.steps.add(() -> {
         boolean back = this.mc.f_28396371 != null && this.mc.f_26407825 != null && this.mc.f_70816363 == null;
         if (!back && System.nanoTime() < this.deadline) {
            this.stepIndex--;
            this.waitTicks(10);
         } else {
            this.check("Recordings: back in the test world afterwards", back, String.valueOf(this.mc.f_70816363));
            this.waitTicks(40);
         }
      });
   }

   void openWorldAgain() {
      this.tickAction = () -> {
         C_06007608 ws = new C_06007608(4242L, C_36868821.f_11202516, false, false, C_61837504.f_74160535).m_53339308();
         this.mc.m_16362034("aetheris-uitest", "aetheris-uitest", ws);
      };
   }

   private void waitForExport(String name, int frames) {
      ReplaySession s = Replay.session();
      if (s != null) {
         ExportJob job = this.recJob;
         boolean running = job != null && (job.active() || job.state() == ExportJob.State.FINISHING);
         if (running && System.nanoTime() < this.deadline) {
            this.stepIndex--;
            this.waitMillis(250L);
         } else {
            boolean ok = job != null && job.state() == ExportJob.State.DONE && job.out.isFile() && job.out.length() > 1000L && job.frames() == frames;
            DisplayMode screen = Display.getDesktopDisplayMode();
            ok &= job != null && job.videoWidth() == (screen.getWidth() & -2) && job.videoHeight() == (screen.getHeight() & -2);
            this.check(
               name,
               ok,
               job == null
                  ? "no export"
                  : job.state()
                     + ", "
                     + job.frames()
                     + "/"
                     + job.total()
                     + " frames, "
                     + job.videoWidth()
                     + "x"
                     + job.videoHeight()
                     + " (window "
                     + this.mc.f_31800787
                     + "x"
                     + this.mc.f_74192110
                     + "), "
                     + job.out.getName()
                     + " "
                     + job.out.length()
                     + " bytes, error "
                     + job.error()
            );
         }
      }
   }

   private void buildMultiplayerSteps() {
      String server = System.getProperty("aetheris.uitest.server", "").trim();
      if (server.isEmpty()) {
         this.steps.add(() -> this.skipped("multiplayer checks", "no -Daetheris.uitest.server=host:port"));
      } else {
         int colon = server.lastIndexOf(58);
         String host = colon > 0 ? server.substring(0, colon) : server;
         int port = colon > 0 ? Integer.parseInt(server.substring(colon + 1)) : 25565;
         PingCounterModule ping = this.core.pingCounter;
         ServerJoinChecks joins = new ServerJoinChecks(this, server);
         this.steps.add(() -> {
            ping.resetSettings();
            joins.prepare();
            this.tickAction = () -> {
               this.mc.f_26407825.m_99760164();
               this.mc.m_85741928(null);
               this.mc.m_52715402(new C_95462098());
            };
            this.waitTicks(20);
         });
         this.steps.add(() -> {
            this.tickAction = () -> this.mc.m_52715402(new C_43496149(new C_95462098(), this.mc, host, port));
            this.deadline = System.nanoTime() + 90000000000L;
            this.waitTicks(20);
         });
         this.steps
            .add(
               () -> {
                  this.joined = this.mc.f_26407825 != null
                     && this.mc.f_28396371 != null
                     && this.mc.f_70816363 == null
                     && !this.mc.m_10057689()
                     && this.mc.m_55181026() != null;
                  if (!this.joined && System.nanoTime() < this.deadline) {
                     this.stepIndex--;
                     this.waitTicks(10);
                  } else {
                     this.check(
                        "joined the local bench server " + server + " (multiplayer)",
                        this.joined,
                        "screen " + this.mc.f_70816363 + ", world " + (this.mc.f_26407825 != null) + ", singleplayer " + this.mc.m_10057689()
                     );
                     if (this.joined) {
                        joins.loaded("started with its address, as --server does");
                        joins.hidden();
                     }

                     this.waitTicks(40);
                  }
               }
            );
         this.steps
            .add(
               () -> {
                  if (this.joined) {
                     int tab = this.tabListPing();
                     this.check(
                        "multiplayer: Ping shows the local player's tab-list ping",
                        tab >= 0 && ping.getPing() == tab && ping.lastDrawShowedText() && ping.getText().equals(tab + " ms"),
                        "tab list " + tab + " ms, counter " + ping.getPing() + ", text '" + ping.getText() + "', shown " + ping.lastDrawShowedText()
                     );
                     this.shotAfter("uitest-36-mp-ping.png", 2);
                  }
               }
            );
         this.steps.add(() -> {
            if (this.joined) {
               try {
                  latencyUpdate(this.mc.f_28396371.m_90846921(), 123).m_99991903(this.mc.m_55181026());
               } catch (Exception var2x) {
                  this.check("latency update packet", false, var2x.toString());
               }

               this.waitTicks(3);
            }
         });
         this.steps
            .add(
               () -> {
                  if (this.joined) {
                     this.check(
                        "multiplayer: a player-list latency update (123 ms) reaches the counter",
                        this.tabListPing() == 123 && ping.getPing() == 123 && ping.getText().equals("123 ms"),
                        "tab list " + this.tabListPing() + " ms, counter " + ping.getPing() + ", text '" + ping.getText() + "'"
                     );
                     this.textBefore = ping.getText();
                     this.drawsBefore = ping.getDrawCount();
                     this.waitFrames(30);
                  }
               }
            );
         this.steps
            .add(
               () -> {
                  if (this.joined) {
                     this.check(
                        "multiplayer: the text is not rebuilt while the ping is unchanged (same string over 30 frames)",
                        ping.getText() == this.textBefore && ping.getDrawCount() >= this.drawsBefore + 30L,
                        "draws " + (ping.getDrawCount() - this.drawsBefore)
                     );
                     ping.format.set(PingCounterModule.Format.PING_NUMBER_MS);
                     ping.shadow.set(false);
                     ping.background.set(false);
                     this.waitFrames(6);
                  }
               }
            );
         this.steps
            .add(
               () -> {
                  if (this.joined) {
                     this.check(
                        "multiplayer: format, shadow and background reach the in-game draw",
                        ping.getText().equals("Ping: 123 ms") && ping.lastDrawShowedText() && !ping.lastDrawHadShadow() && !ping.lastDrawHadBackground(),
                        "text '" + ping.getText() + "', shadow " + ping.lastDrawHadShadow() + ", background " + ping.lastDrawHadBackground()
                     );
                     this.shotAfter("uitest-37-mp-ping-format.png", 2);
                     ping.resetSettings();
                     this.deadline = System.nanoTime() + 40000000000L;
                     this.waitStart = System.nanoTime();
                  }
               }
            );
         this.steps
            .add(
               () -> {
                  if (this.joined) {
                     int tab = this.tabListPing();
                     if (tab == 123 && System.nanoTime() < this.deadline) {
                        this.stepIndex--;
                        this.waitTicks(10);
                     } else {
                        this.check(
                           "multiplayer: the server's periodic latency update reaches the counter",
                           tab != 123 && tab >= 0 && ping.getPing() == tab && ping.getText().equals(tab + " ms"),
                           "tab list " + tab + " ms, counter " + ping.getPing() + " after " + (System.nanoTime() - this.waitStart) / 1000000000L + " s"
                        );
                     }
                  }
               }
            );
         this.buildServerRecordingSteps(joins);
         joins.build();
      }
   }

   private void serverCommand(String command) {
      this.mc.f_28396371.m_83442988(command);
   }

   private void placeOn(C_32594356 ground) {
      this.mc
         .f_17639899
         .m_10759796(
            this.mc.f_28396371,
            this.mc.f_26407825,
            this.mc.f_28396371.m_68650840(),
            ground,
            C_28786548.f_59813843,
            new C_94584382(ground.m_32364273() + 0.5, ground.m_62825721() + 1.0, ground.m_23514936() + 0.5)
         );
   }

   private void breakBlock(C_32594356 pos) {
      this.mc.f_17639899.m_60676490(pos, C_28786548.f_59813843);
   }

   private static String at(C_32594356 p) {
      return p.m_32364273() + " " + p.m_62825721() + " " + p.m_23514936();
   }

   private void buildServerRecordingSteps(ServerJoinChecks joins) {
      RecordingSettings rs = this.core.modules.recording;
      C_15815210 red = C_53524147.f_06064716.m_28027445(14);
      C_15815210 blue = C_53524147.f_06064716.m_28027445(11);
      C_15815210 air = C_53524147.f_11276734.m_52891069();
      this.steps.add(() -> {
         if (this.joined) {
            rs.resetSettings();
            rs.mode.set(RecordingSettings.Mode.MANUAL);
            this.mc.m_52715402(null);
            this.recMpBase = new C_32594356(this.mc.f_28396371);
            C_88708284 wool = new C_88708284(C_53524147.f_06064716, 64, 11);
            int slot = this.mc.f_28396371.f_29439708.f_13682807;
            this.mc.f_28396371.f_29439708.m_33431716(slot, wool);
            this.mc.f_17639899.m_40375207(wool, 36 + slot);
            Recorder.requestToggle();
            this.waitTicks(5);
         }
      });
      this.steps
         .add(
            () -> {
               if (this.joined) {
                  this.check("Recordings (server): a recording starts mid-session", Recorder.isRecording(), "error " + Recorder.lastError());
                  C_32594356 b = this.recMpBase;
                  int x0 = (b.m_32364273() >> 4) + 1 << 4;
                  int z0 = b.m_23514936() >> 4 << 4;
                  this.serverCommand("/setblock " + at(b.m_78204897(3, 20, 0)) + " minecraft:wool 14");
                  this.serverCommand("/fill " + at(b.m_78204897(-3, 22, 2)) + " " + at(b.m_78204897(-3, 22, 5)) + " minecraft:wool 14");
                  this.serverCommand(
                     "/fill " + x0 + " " + (b.m_62825721() + 6) + " " + z0 + " " + (x0 + 7) + " " + (b.m_62825721() + 9) + " " + (z0 + 7) + " minecraft:stone"
                  );

                  for (int i = 0; i < 6; i++) {
                     this.serverCommand("/setblock " + at(b.m_78204897(-6 - i, 25 + i / 2, -6 - i)) + " minecraft:wool 14");
                  }

                  this.waitMillis(800L);
               }
            }
         );
      this.steps.add(() -> {
         if (this.joined) {
            C_32594356 b = this.recMpBase;

            for (int i = 0; i < 5; i++) {
               this.placeOn(b.m_78204897(2, -1, i - 2));
            }

            this.placeOn(b.m_78204897(12, -1, 0));
            this.waitTicks(6);
         }
      });
      this.steps.add(() -> {
         if (this.joined) {
            this.breakBlock(this.recMpBase.m_78204897(2, 0, -2));
            this.breakBlock(this.recMpBase.m_78204897(2, 0, 0));
            this.waitMillis(1500L);
         }
      });
      this.steps
         .add(
            () -> {
               if (this.joined) {
                  C_32594356 b = this.recMpBase;
                  this.recMpMid = BlockRegion.capture(this.mc.f_26407825, b.m_32364273() >> 4, b.m_23514936() >> 4, 2);
                  this.recMpMidNanos = Recorder.recordedMillis() * 1000000L;
                  boolean ok = this.recMpMid.get(b.m_32364273() + 3, b.m_62825721() + 20, b.m_23514936()) == red
                     && this.recMpMid.get(b.m_32364273() - 11, b.m_62825721() + 27, b.m_23514936() - 11) == red
                     && this.recMpMid.get(b.m_32364273() + 2, b.m_62825721(), b.m_23514936() - 1) == blue
                     && this.recMpMid.get(b.m_32364273() + 2, b.m_62825721(), b.m_23514936()) == air
                     && this.recMpMid.get(b.m_32364273() + 12, b.m_62825721(), b.m_23514936()) == air;
                  this.check(
                     "Recordings (server): the server's and the player's block changes reached the live world",
                     ok,
                     this.recMpMid.loadedChunks()
                        + " chunks, "
                        + this.recMpMid.solidBlocks()
                        + " blocks; server block "
                        + this.recMpMid.get(b.m_32364273() + 3, b.m_62825721() + 20, b.m_23514936())
                        + ", placed "
                        + this.recMpMid.get(b.m_32364273() + 2, b.m_62825721(), b.m_23514936() - 1)
                        + ", broken "
                        + this.recMpMid.get(b.m_32364273() + 2, b.m_62825721(), b.m_23514936())
                        + ", refused "
                        + this.recMpMid.get(b.m_32364273() + 12, b.m_62825721(), b.m_23514936())
                  );
                  this.waitMillis(1200L);
               }
            }
         );
      this.steps.add(() -> {
         if (this.joined) {
            this.terrainMatches("live, in the middle", this.recMpBase, null);
         }
      });
      this.steps.add(() -> {
         if (this.joined) {
            this.wrapSavedRd = this.mc.f_58088711.f_97289845;
            this.mc.f_58088711.f_97289845 = 2;
            this.serverCommand("/tp " + this.mc.f_28396371.m_98997855() + " " + at(this.recMpBase) + " 90 20");
            this.waitMillis(3000L);
         }
      });
      this.steps.add(() -> {
         if (this.joined) {
            this.recWrapWestNanos = Recorder.recordedMillis() * 1000000L;
            this.serverCommand("/tp " + this.mc.f_28396371.m_98997855() + " " + at(this.recMpBase.m_78204897(16, 0, 0)) + " -90 20");
            this.waitMillis(2500L);
         }
      });
      this.steps.add(() -> {
         if (this.joined) {
            if (this.recWrapEastNanos == 0L) {
               this.recWrapEastNanos = Recorder.recordedMillis() * 1000000L;
            }

            this.terrainMatches("live, after moving a chunk at render distance 2", this.recMpBase.m_78204897(16, 0, 0), () -> {
               this.mc.f_58088711.f_97289845 = this.wrapSavedRd;
               this.serverCommand("/tp " + this.mc.f_28396371.m_98997855() + " " + at(this.recMpBase) + " 0 0");
            });
         }
      });
      this.steps.add(() -> this.waitMillis(2500L));
      this.steps.add(() -> {
         if (this.joined) {
            this.serverCommand("/tp " + this.mc.f_28396371.m_98997855() + " " + at(this.recMpBase.m_78204897(240, 0, 0)));
            this.waitMillis(2500L);
         }
      });
      this.steps
         .add(
            () -> {
               if (this.joined) {
                  C_32594356 b = this.recMpBase;
                  int x0 = (b.m_32364273() >> 4) + 1 << 4;
                  int z0 = b.m_23514936() >> 4 << 4;
                  this.check(
                     "Recordings (server): far away, the area's chunks are unloaded",
                     this.mc.f_26407825.m_27928573(b.m_32364273() >> 4, b.m_23514936() >> 4).m_44951106(),
                     "player at " + new C_32594356(this.mc.f_28396371)
                  );
                  this.serverCommand(
                     "/fill "
                        + x0
                        + " "
                        + (b.m_62825721() + 10)
                        + " "
                        + z0
                        + " "
                        + (x0 + 3)
                        + " "
                        + (b.m_62825721() + 10)
                        + " "
                        + (z0 + 3)
                        + " minecraft:gold_block"
                  );

                  for (int i = 0; i < 3; i++) {
                     this.serverCommand("/setblock " + at(b.m_78204897(-6 - i, 25 + i / 2, -6 - i)) + " minecraft:air");
                  }

                  this.waitMillis(800L);
               }
            }
         );
      this.steps.add(() -> {
         if (this.joined) {
            this.serverCommand("/tp " + this.mc.f_28396371.m_98997855() + " " + at(this.recMpBase));
            this.waitMillis(3500L);
         }
      });
      this.steps.add(() -> {
         if (this.joined) {
            C_32594356 b = this.recMpBase;
            this.serverCommand("/setblock " + at(b.m_78204897(3, 20, 0)) + " minecraft:air");
            this.breakBlock(b.m_78204897(2, 0, 1));
            this.placeOn(b.m_78204897(-2, -1, 0));
            this.waitMillis(1500L);
         }
      });
      this.steps
         .add(
            () -> {
               if (this.joined) {
                  C_32594356 b = this.recMpBase;
                  this.recMpEnd = BlockRegion.capture(this.mc.f_26407825, b.m_32364273() >> 4, b.m_23514936() >> 4, 2);
                  this.recMpEndNanos = Recorder.recordedMillis() * 1000000L;
                  int x0 = (b.m_32364273() >> 4) + 1 << 4;
                  boolean ok = this.recMpEnd.get(x0, b.m_62825721() + 10, b.m_23514936() >> 4 << 4) == C_53524147.f_44006784.m_52891069()
                     && this.recMpEnd.get(b.m_32364273() - 6, b.m_62825721() + 25, b.m_23514936() - 6) == air
                     && this.recMpEnd.get(b.m_32364273() - 2, b.m_62825721(), b.m_23514936()) == blue;
                  this.check(
                     "Recordings (server): coming back, the area holds what changed while away",
                     ok,
                     this.recMpEnd.loadedChunks() + " chunks, " + this.recMpEnd.solidBlocks() + " blocks"
                  );
                  this.waitMillis(800L);
               }
            }
         );
      this.steps.add(() -> {
         if (this.joined) {
            this.terrainMatches("live, after coming back", this.recMpBase, null);
         }
      });
      this.steps.add(() -> {
         if (this.joined) {
            Recorder.requestToggle();
            this.deadline = System.nanoTime() + 10000000000L;
            this.waitTicks(10);
         }
      });
      this.steps
         .add(
            () -> {
               if (this.joined) {
                  if (Recorder.finishing() && System.nanoTime() < this.deadline) {
                     this.stepIndex--;
                     this.waitTicks(1);
                  } else {
                     List<Recording> list = RecordingStore.list();
                     this.recMp = list.isEmpty() ? null : list.get(0);
                     this.check(
                        "Recordings (server): stopping keeps a complete recording",
                        this.recMp != null && this.recMp.complete && !this.recMp.singleplayer,
                        this.recMp == null ? "none" : this.recMp.name + ", " + this.recMp.durationMs + " ms"
                     );
                     this.tickAction = () -> {
                        this.mc.f_26407825.m_99760164();
                        this.mc.m_85741928(null);
                        this.mc.m_52715402(new C_95462098());
                     };
                     this.waitTicks(20);
                  }
               }
            }
         );
      this.steps.add(() -> {
         if (this.recMp != null && this.recMpEnd != null) {
            this.recOpened = false;
            this.recOpenError = null;
            Replay.openAsync(this.recMp, p -> {}, err -> {
               this.recOpenError = err;
               this.recOpened = true;
               if (err == null) {
                  this.mc.m_52715402(new ReplayScreen(new C_95462098()));
               }
            });
            this.deadline = System.nanoTime() + 30000000000L;
            this.waitMillis(250L);
         }
      });
      this.steps.add(() -> {
         if (this.recMp != null && this.recMpEnd != null) {
            ReplaySession s = Replay.session();
            boolean ready = this.recOpened && s != null && this.mc.f_26407825 != null && !s.catchingUp();
            if (!ready && this.recOpenError == null && System.nanoTime() < this.deadline) {
               this.stepIndex--;
               this.waitMillis(250L);
            } else {
               this.check("Recordings (server): the recording opens", ready, "error " + this.recOpenError);
               if (s != null) {
                  s.post(() -> {
                     s.setPlaying(false);
                     s.seek(this.recMpEndNanos);
                  });
               }

               this.deadline = System.nanoTime() + 30000000000L;
               this.waitMillis(250L);
            }
         }
      });
      this.steps.add(() -> {
         if (this.recMp != null && this.recMpEnd != null) {
            joins.watched("opened");
         }
      });
      this.steps.add(() -> this.serverReplayMatches("at the end", this.recMpEnd, 0L, null));
      this.steps.add(() -> this.replayTerrainMatches("in the replay at the end", () -> {
         ReplaySession s = Replay.session();
         s.post(() -> s.seek(this.recMpMidNanos));
      }));
      this.steps.add(() -> this.serverReplayMatches("in the middle (seeking back)", this.recMpMid, 0L, null));
      this.steps.add(() -> this.replayTerrainMatches("in the replay in the middle (seeking back)", () -> {
         ReplaySession s = Replay.session();
         rs.frameRate.set(RecordingSettings.FrameRate.FPS60);
         String err = s.startExport(this.recMpMidNanos - 800000000L, this.recMpMidNanos);
         this.recJob = s.export();
         this.check("Recordings (server): an export up to the middle starts", err == null, String.valueOf(err));
      }));
      this.steps.add(() -> {
         if (this.recJob != null) {
            this.deadline = System.nanoTime() + 120000000000L;
            this.waitMillis(250L);
         }
      });
      this.steps.add(() -> {
         if (this.recJob != null) {
            this.waitForExport("Recordings (server): 0.8 s up to the middle exports at 60 FPS", 48);
         }
      });
      this.steps.add(() -> this.serverReplayMatches("after the export", this.recMpMid, 0L, null));
      this.steps.add(() -> this.replayTerrainMatches("in the replay after the export", () -> {
         ReplaySession s = Replay.session();
         if (this.recWrapWestNanos > 0L) {
            this.wrapSavedRd = this.mc.f_58088711.f_97289845;
            this.mc.f_58088711.f_97289845 = 2;
            s.post(() -> s.seek(this.recWrapWestNanos - 1000000000L));
            this.deadline = System.nanoTime() + 30000000000L;
         }
      }));
      this.steps.add(() -> {
         ReplaySession s = Replay.session();
         if (s != null && this.recWrapWestNanos != 0L) {
            if (s.catchingUp() && System.nanoTime() < this.deadline) {
               this.stepIndex--;
               this.waitMillis(100L);
            } else {
               this.waitMillis(1500L);
            }
         }
      });
      this.steps.add(() -> {
         ReplaySession s = Replay.session();
         if (s != null && this.recWrapWestNanos > 0L) {
            s.post(() -> s.seek(this.recWrapEastNanos));
            this.deadline = System.nanoTime() + 30000000000L;
            this.waitMillis(250L);
         }
      });
      this.steps
         .add(
            () -> {
               ReplaySession s = Replay.session();
               if (s != null && this.recWrapWestNanos != 0L) {
                  if (s.catchingUp() && System.nanoTime() < this.deadline) {
                     this.stepIndex--;
                     this.waitMillis(100L);
                  } else {
                     this.replayTerrainMatches(
                        "in the replay after moving a chunk at render distance 2",
                        this.recMpBase.m_78204897(16, 0, 0),
                        () -> this.mc.f_58088711.f_97289845 = this.wrapSavedRd
                     );
                  }
               }
            }
         );
      this.steps.add(() -> {
         if (Replay.session() != null) {
            joins.watched("wound back, and exported");
            Replay.close();
            this.mc.m_52715402(new C_95462098());
         }

         rs.resetSettings();
         this.waitMillis(500L);
      });
   }

   private void serverReplayMatches(String when, BlockRegion live, long extraNanos, Runnable next) {
      ReplaySession s = Replay.session();
      if (s != null && live != null) {
         if ((s.catchingUp() || this.mc.f_26407825 == null || s.export() != null && s.export().active()) && System.nanoTime() < this.deadline) {
            this.stepIndex--;
            this.waitMillis(150L);
         } else {
            StringBuilder detail = new StringBuilder();
            int differ = this.mc.f_26407825 == null ? -1 : live.diff(this.mc.f_26407825, detail);
            this.check(
               "Recordings (server): the replayed world holds the live world's blocks " + when,
               differ == 0,
               differ + " blocks differ of " + live.solidBlocks() + " in " + live.loadedChunks() + " chunks at " + s.position() / 1000000L + " ms;" + detail
            );
            if (next != null) {
               next.run();
            }

            this.deadline = System.nanoTime() + 30000000000L;
            this.waitMillis(250L + extraNanos / 1000000L);
         }
      }
   }

   private void replayTerrainMatches(String when, Runnable next) {
      this.replayTerrainMatches(when, this.recMpBase, next);
   }

   private void replayTerrainMatches(String when, C_32594356 center, Runnable next) {
      if (Replay.session() != null) {
         this.terrainMatches(when, center, next);
      }
   }

   private void terrainMatches(String when, C_32594356 center, Runnable next) {
      String name = (!when.startsWith("in the replay") && !when.startsWith("live,") ? "Terrain (server)" : "Recordings (server)")
         + ": the terrain drawn "
         + when
         + " matches the world's blocks";
      if (this.mc.f_26407825 != null && center != null && TerrainCheck.available(this.mc)) {
         long now = System.nanoTime();
         if (this.terrainDeadline == 0L) {
            this.terrainDeadline = now + 15000000000L;
         }

         boolean timeUp = now > this.terrainDeadline;
         int cx = center.m_32364273() >> 4;
         int cz = center.m_23514936() >> 4;
         if (!TerrainCheck.queuesEmpty(this.mc) && !timeUp) {
            this.stepIndex--;
            this.waitMillis(100L);
         } else {
            boolean walkPending = this.terrainPhase == 0 && Opt.applied().contains("terrainwalk") && TerrainWalk.changePending();
            if (walkPending && !timeUp) {
               this.stepIndex--;
               this.waitMillis(100L);
            } else {
               TerrainCheck.Result r = TerrainCheck.run(this.mc, cx, cz, 2);
               if (r.unsettled > 0 && !timeUp) {
                  this.stepIndex--;
                  this.waitMillis(100L);
               } else if (this.terrainPhase == 0) {
                  this.terrainKept = r;
                  this.terrainKeptWalks = Opt.applied().contains("terrainwalk") ? TerrainWalk.recent() : "";
                  this.terrainWalkPending = walkPending;
                  this.terrainPhase = 1;
                  this.mc.f_48619021.m_75387701();
                  this.stepIndex--;
                  this.waitFrames(3);
               } else {
                  this.terrainPhase = 0;
                  this.terrainDeadline = 0L;
                  TerrainCheck.Result kept = this.terrainKept;
                  Set<Long> leftOut = new HashSet<>(r.visible);
                  leftOut.removeAll(kept.visible);
                  Set<Long> keptWrongly = new HashSet<>(kept.visible);
                  keptWrongly.removeAll(r.visible);
                  boolean ok = kept.checked > 0
                     && kept.differ == 0
                     && r.differ == 0
                     && kept.unsettled == 0
                     && r.unsettled == 0
                     && leftOut.isEmpty()
                     && keptWrongly.isEmpty();
                  this.check(
                     name,
                     ok,
                     kept.checked
                        + " sections drawn, "
                        + kept.differ
                        + " differ;"
                        + kept.detail
                        + " after a fresh walk "
                        + r.checked
                        + " drawn, "
                        + r.differ
                        + " differ;"
                        + r.detail
                        + " the kept walk left out "
                        + leftOut.size()
                        + " and kept "
                        + keptWrongly.size()
                        + " sections a fresh walk did not"
                        + (kept.unsettled + r.unsettled > 0 ? "; still building after 15 s: " + kept.unsettled + " / " + r.unsettled : "")
                        + (
                           ok
                              ? ""
                              : "; kept walk "
                                 + kept.walked
                                 + " sections ("
                                 + kept.walkedGone
                                 + " no longer in the grid), fresh "
                                 + r.walked
                                 + (this.terrainWalkPending ? ", walk change pending after 15 s" : "")
                                 + "; camera in chunk "
                                 + ((int)Math.floor(this.mc.m_67314413().f_78826675) >> 4)
                                 + ","
                                 + ((int)Math.floor(this.mc.m_67314413().f_97691941) >> 4)
                                 + ", square around "
                                 + cx
                                 + ","
                                 + cz
                                 + (Opt.applied().contains("terrainwalk") ? "; " + this.terrainKeptWalks : "")
                        )
                  );
                  if (next != null) {
                     next.run();
                  }

                  this.deadline = System.nanoTime() + 30000000000L;
                  this.waitMillis(250L);
               }
            }
         }
      } else {
         AetherisClient.LOGGER.info("[uitest] not checked (no world or the terrain is not drawn through ARC): {}", name);
         if (next != null) {
            next.run();
         }
      }
   }

   private void setServerTime(long time) {
      C_29144146 s = this.mc.m_37046522();
      if (s != null) {
         s.m_78135006(() -> {
            for (C_70668269 w : s.f_58488472) {
               w.m_44107872(time);
            }
         });
      }
   }

   private int[] lightmap() {
      return ((EntityRendererAccessor)this.mc.f_19113424).aetheris$lightmapTexture().m_64648215();
   }

   private int[] glLightmap() {
      C_66554568 t = ((EntityRendererAccessor)this.mc.f_19113424).aetheris$lightmapTexture();
      int n = t.m_64648215().length;
      int prev = GL11.glGetInteger(32873);
      C_37925375.m_20466433(t.m_94041999());
      int w = GL11.glGetTexLevelParameteri(3553, 0, 4096);
      int h = GL11.glGetTexLevelParameteri(3553, 0, 4097);
      int[] out = null;
      if (w * h == n) {
         IntBuffer buf = BufferUtils.createIntBuffer(n);
         GL11.glGetTexImage(3553, 0, 32993, 33639, buf);
         out = new int[n];
         buf.get(out);
      }

      C_37925375.m_20466433(prev);
      return out;
   }

   private static boolean isWhite(int argb) {
      return argb == -1;
   }

   private static boolean allWhite(int[] a) {
      for (int v : a) {
         if (!isWhite(v)) {
            return false;
         }
      }

      return a.length > 0;
   }

   private static int luma(int argb) {
      return (argb >> 16 & 0xFF) + (argb >> 8 & 0xFF) + (argb & 0xFF);
   }

   private static int darkest(int[] a) {
      int best = a.length == 0 ? 0 : a[0];

      for (int v : a) {
         if (luma(v) < luma(best)) {
            best = v;
         }
      }

      return best;
   }

   private static String hex(int argb) {
      return String.format("0x%08X", argb);
   }

   private String optionsLineStarting(String prefix) {
      try {
         for (String line : Files.readAllLines(this.optionsFile().toPath(), StandardCharsets.UTF_8)) {
            if (line.startsWith(prefix)) {
               return line;
            }
         }

         return null;
      } catch (Exception var4) {
         return var4.toString();
      }
   }

   private int tabListPing() {
      C_88014908 net = this.mc.m_55181026();
      C_97147141 info = net != null && this.mc.f_28396371 != null ? net.m_00890679(this.mc.f_28396371.m_90846921()) : null;
      return info == null ? Integer.MIN_VALUE : info.m_77971615();
   }

   private static C_70759607 latencyUpdate(UUID id, int ms) throws IOException {
      C_04635774 buf = new C_04635774(Unpooled.buffer());
      buf.m_54378485(C_20916865.f_34018823);
      buf.m_33842999(1);
      buf.m_68229041(id);
      buf.m_33842999(ms);
      C_70759607 p = new C_70759607();
      p.m_13296744(buf);
      return p;
   }

   private C_85125467 findVideoButton() {
      for (C_85125467 b : ((GuiScreenAccessor)this.mc.f_70816363).aetheris$getButtonList()) {
         if (b.f_92999450 == 7650 || b.f_35112386.startsWith("Aetheris")) {
            return b;
         }
      }

      return null;
   }

   private static int glSwapInterval() {
      try {
         Field f = Display.class.getDeclaredField("swap_interval");
         f.setAccessible(true);
         return f.getInt(null);
      } catch (RuntimeException | ReflectiveOperationException var1) {
         return -1;
      }
   }

   private C_85125467 videoPageButton(String page) {
      for (C_85125467 b : this.videoEntries()) {
         if (b instanceof VanillaOptions.Link && b.f_35112386.equals(page + "...")) {
            return b;
         }
      }

      return null;
   }

   private C_23234924 framerateSlider() {
      C_90932323 list = this.videoList();
      if (!(list instanceof C_39943829)) {
         return null;
      } else {
         for (C_51567898 row : ((GuiOptionsRowListAccessor)list).aetheris$rows()) {
            for (C_85125467 b : Arrays.asList(((GuiOptionsRowRowAccessor)row).aetheris$first(), ((GuiOptionsRowRowAccessor)row).aetheris$second())) {
               if (b instanceof C_23234924 s && b.f_92999450 == C_92207510.f_94800606.m_55948318()) {
                  return s;
               }
            }
         }

         return null;
      }
   }

   private boolean vanillaButtonShown(C_92207510 option) {
      C_90932323 list = this.videoList();
      if (!(list instanceof C_39943829)) {
         return false;
      } else {
         for (C_51567898 row : ((GuiOptionsRowListAccessor)list).aetheris$rows()) {
            for (C_85125467 b : Arrays.asList(((GuiOptionsRowRowAccessor)row).aetheris$first(), ((GuiOptionsRowRowAccessor)row).aetheris$second())) {
               if (b instanceof C_11164199 && ((C_11164199)b).m_69150396() == option) {
                  return true;
               }

               if (b instanceof C_23234924 && b.f_92999450 == option.m_55948318()) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   private List<C_85125467> videoEntries() {
      return this.mc.f_70816363 instanceof VideoOptionEntries ? ((VideoOptionEntries)this.mc.f_70816363).aetheris$videoEntries() : Collections.emptyList();
   }

   private C_90932323 videoList() {
      return this.mc.f_70816363 instanceof VideoOptionEntries ? ((VideoOptionEntries)this.mc.f_70816363).aetheris$optionsList() : null;
   }

   private void checkRendererButton(RendererButton b) {
      String now = RendererStatus.running().label;
      if (b != null && !System.getProperty("aetheris.renderer", "").isEmpty() && System.getProperty("aetheris.renderer.at") != null) {
         String first = b.f_35112386;
         Path file = this.mc.f_25803373.toPath().resolve("aetheris/renderer-choice.json");
         StringBuilder seen = new StringBuilder(first);
         boolean written = true;
         String id = "";

         for (int i = 0; i < RendererChoice.Renderer.offered().size(); i++) {
            b.m_07260289(this.mc, b.f_99054304 + 5, b.f_24716782 + 5);
            seen.append(" > ").append(b.f_35112386);
            JsonObject o = StoredFile.of(file).newestJson(5);
            String next = o == null ? "" : o.get("renderer").getAsString();
            written &= !next.isEmpty() && !next.equals(id);
            id = next;
         }

         this.check(
            "the renderer button goes through all renderers, writes each for the launcher and comes back",
            first.equals("Renderer: " + now) && first.equals(b.f_35112386) && written && seen.toString().contains(", after a restart"),
            seen + ", " + id
         );
      } else {
         this.check(
            "Video Settings shows the renderer",
            b != null && b.f_35112386.startsWith("Renderer: " + now) && b.m_28570376() == 310 && !b.help().isEmpty(),
            b == null ? "no button" : "'" + b.f_35112386 + "', runs on " + now
         );
      }
   }

   private C_85125467 videoEntry(String name) {
      for (C_85125467 b : this.videoEntries()) {
         if (b.f_35112386.startsWith(name + ": ")) {
            return b;
         }
      }

      return null;
   }

   private void clickVideoEntry(String name) {
      C_85125467 b = this.videoEntry(name);
      if (b == null) {
         this.check("vanilla entry '" + name + "' exists", false, "missing");
      } else {
         this.clickVanilla(this.mc.f_70816363, b.f_99054304 + b.m_28570376() / 2, b.f_24716782 + 10);
      }
   }

   private C_85125467 menuKeyButton() {
      if (!(this.mc.f_70816363 instanceof C_67645866)) {
         return null;
      } else {
         C_36550219 list = ((GuiControlsAccessor)this.mc.f_70816363).aetheris$keyBindingList();

         for (C_14718929 entry : ((GuiKeyBindingListAccessor)list).aetheris$entries()) {
            if (entry instanceof C_66337664 && ((KeyEntryAccessor)entry).aetheris$keyBinding() == MenuKey.get()) {
               return ((KeyEntryAccessor)entry).aetheris$changeButton();
            }
         }

         return null;
      }
   }

   private void clickVanilla(C_85740840 s, int x, int y) {
      ((GuiScreenAccessor)s).aetheris$mouseClicked(x, y, 0);
      ((GuiScreenAccessor)s).aetheris$mouseReleased(x, y, 0);
   }

   private void checkRealSize(String when) {
      this.check(
         "the game uses the window's real size " + when,
         this.mc.f_31800787 == Display.getWidth() && this.mc.f_74192110 == Display.getHeight(),
         this.mc.f_31800787 + "x" + this.mc.f_74192110 + ", window " + Display.getWidth() + "x" + Display.getHeight()
      );
   }

   void changeResolution(int w, int h) {
      try {
         Display.setDisplayMode(new DisplayMode(w, h));
      } catch (Exception var4) {
         AetherisClient.LOGGER.warn("[uitest] Display.setDisplayMode failed: {}", var4.toString());
      }

      if (this.mc.f_31800787 != w || this.mc.f_74192110 != h) {
         ((MinecraftAccessor)this.mc).aetheris$resize(w, h);
      }
   }

   private static final class Result {
      String name;
      boolean pass;
      String detail;
      String group;
   }

   private static enum State {
      WAIT_TITLE,
      WORLD_LOADING,
      RUNNING,
      NEXT_GROUP,
      DONE;
   }

   interface Step {
      void run() throws Exception;
   }

   private static final class StillInventory extends C_85589673 {
      private final boolean noDepth;
      private boolean depthBefore;

      StillInventory(C_40996800 player, boolean noDepth) {
         super(player);
         this.noDepth = noDepth;
      }

      @Override
      public void m_93956703(int mouseX, int mouseY, float partialTicks) {
         this.depthBefore = UiTestController.depthTest();
         if (this.noDepth) {
            C_37925375.m_21251773();
         }

         int age = this.f_78495264.f_28396371.f_41909716;
         this.f_78495264.f_28396371.f_41909716 = 1000;

         try {
            super.m_93956703(this.f_05230747 / 2 + 60, this.f_07021018 / 2 - 60, partialTicks);
         } finally {
            this.f_78495264.f_28396371.f_41909716 = age;
         }
      }
   }
}
