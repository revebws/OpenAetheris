package dev.aetheris.core;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class VideoSettings extends SettingsGroup {
   public static final String FIELD_OF_VIEW = "Field of View";
   public static final String PARTICLES = "Particles";
   public static final String TEXTURE_ANIMATIONS = "Texture Animations";
   public static final String DETAILS = "Details";
   public static final String RENDERING = "Rendering";
   public static final List<String> SECTIONS = Collections.unmodifiableList(
      Arrays.asList("Field of View", "Particles", "Texture Animations", "Details", "Rendering")
   );
   public final BooleanSetting dynamicFov = this.add(new BooleanSetting("dynamicFov", "Dynamic FOV", true))
      .describe("When off, the field of view no longer changes with sprinting, speed effects, slowness or bow pull.");
   public final BooleanSetting fog = this.add(new BooleanSetting("fog", "Fog", true))
      .describe("When off, distance and terrain fog is not rendered. Underwater, lava and blindness fog are kept.");
   public final BooleanSetting vignette = this.add(new BooleanSetting("vignette", "Vignette", true))
      .describe("When off, the darkened screen edges of Fancy graphics are not drawn. Saves a full-screen pass on weak GPUs.");
   public final SliderSetting fovSprint = this.fov("fovSprint", "Sprinting", "15% wider in vanilla.");
   public final SliderSetting fovSpeed = this.fov("fovSpeed", "Speed and Slowness", "Potions and other speed boosts.");
   public final SliderSetting fovBow = this.fov("fovBow", "Drawing a bow", "Up to 15% narrower in vanilla.");
   public final SliderSetting fovFlying = this.fov("fovFlying", "Flying", "10% wider in vanilla.");
   public final BooleanSetting particleBlocks = this.add(new BooleanSetting("particleBlocks", "Block breaking", true))
      .describe("Bits of the block while mining and when a block breaks.")
      .section("Particles");
   public final BooleanSetting particleCrits = this.add(new BooleanSetting("particleCrits", "Critical hits", true))
      .describe("The stars of critical hits.")
      .section("Particles");
   public final BooleanSetting particleEnchantedHits = this.add(new BooleanSetting("particleEnchantedHits", "Enchanted hits", true))
      .describe("The blue stars of hits with an enchanted weapon.")
      .section("Particles");
   public final BooleanSetting particleExplosions = this.add(new BooleanSetting("particleExplosions", "Explosions", true))
      .describe("Explosions and the puff when a mob dies.")
      .section("Particles");
   public final BooleanSetting particleSmoke = this.add(new BooleanSetting("particleSmoke", "Smoke", true))
      .describe("Smoke from torches, furnaces, fire and lava.")
      .section("Particles");
   public final BooleanSetting particleFlames = this.add(new BooleanSetting("particleFlames", "Flames and lava", true))
      .describe("Torch and spawner flames, lava pops and lava drips.")
      .section("Particles");
   public final BooleanSetting particleWater = this.add(new BooleanSetting("particleWater", "Water", true))
      .describe("Bubbles, splashes, fishing wakes and water drips.")
      .section("Particles");
   public final BooleanSetting particleRain = this.add(new BooleanSetting("particleRain", "Rain splashes", true))
      .describe("The drops where rain hits the ground.")
      .section("Particles");
   public final BooleanSetting particlePotions = this.add(new BooleanSetting("particlePotions", "Potion effects", true))
      .describe("The swirls around players and mobs with an effect, and splash potions.")
      .section("Particles");
   public final BooleanSetting particleFireworks = this.add(new BooleanSetting("particleFireworks", "Fireworks", true))
      .describe("Firework trails and bursts.")
      .section("Particles");
   public final BooleanSetting particlePortal = this.add(new BooleanSetting("particlePortal", "Portals and Ender", true))
      .describe("Nether portals, Endermen, Ender pearls and dragon eggs.")
      .section("Particles");
   public final BooleanSetting particleEnchanting = this.add(new BooleanSetting("particleEnchanting", "Enchanting table", true))
      .describe("The letters flying into an enchanting table.")
      .section("Particles");
   public final BooleanSetting particleRedstone = this.add(new BooleanSetting("particleRedstone", "Redstone", true))
      .describe("Dust over powered redstone, and colored dust some servers use.")
      .section("Particles");
   public final BooleanSetting particleHearts = this.add(new BooleanSetting("particleHearts", "Hearts and villagers", true))
      .describe("Breeding hearts and villager emotions.")
      .section("Particles");
   public final BooleanSetting particleNotes = this.add(new BooleanSetting("particleNotes", "Note blocks", true))
      .describe("The notes over a playing note block.")
      .section("Particles");
   public final BooleanSetting particleItems = this.add(new BooleanSetting("particleItems", "Item breaking and eating", true))
      .describe("Bits of food while eating and of tools that break.")
      .section("Particles");
   public final BooleanSetting particleSnow = this.add(new BooleanSetting("particleSnow", "Snowballs and slime", true))
      .describe("Snowball and slime bits.")
      .section("Particles");
   public final BooleanSetting particleOther = this.add(new BooleanSetting("particleOther", "Other", true))
      .describe("Footsteps, mycelium, barriers and the Elder Guardian.")
      .section("Particles");
   public final BooleanSetting animWater = this.add(new BooleanSetting("animWater", "Water", true))
      .describe("Still and flowing water.")
      .section("Texture Animations");
   public final BooleanSetting animLava = this.add(new BooleanSetting("animLava", "Lava", true))
      .describe("Still and flowing lava.")
      .section("Texture Animations");
   public final BooleanSetting animFire = this.add(new BooleanSetting("animFire", "Fire", true))
      .describe("Fire on blocks and burning mobs.")
      .section("Texture Animations");
   public final BooleanSetting animPortal = this.add(new BooleanSetting("animPortal", "Nether portal", true))
      .describe("The swirl of a Nether portal.")
      .section("Texture Animations");
   public final BooleanSetting animOther = this.add(new BooleanSetting("animOther", "Other", true))
      .describe("Sea lanterns, prismarine and animated textures from resource packs. Clocks and compasses always move.")
      .section("Texture Animations");
   public final SliderSetting cloudHeight = this.add(new SliderSetting("cloudHeight", "Cloud height", 128.0, 96.0, 256.0, 4.0))
      .valueText(v -> Math.round(v) == 128L ? "Default" : Long.toString(Math.round(v)))
      .describe("The height of the cloud layer in blocks. Default is 128.")
      .section("Details");
   public final SliderSetting cloudDistance = this.add(new SliderSetting("cloudDistance", "Cloud distance", 0.0, 0.0, 16.0, 1.0))
      .valueText(v -> Math.round(v) == 0L ? "Default" : Math.round(v) + " chunks")
      .describe("How far clouds reach before they fade into the fog. Render distance is vanilla's.")
      .section("Details");
   public final BooleanSetting sky = this.add(new BooleanSetting("sky", "Sky", true))
      .describe("The sky's color and the sunrise glow. Off leaves the plain fog color.")
      .section("Details");
   public final BooleanSetting sunMoon = this.add(new BooleanSetting("sunMoon", "Sun and moon", true)).describe("The sun and the moon.").section("Details");
   public final BooleanSetting stars = this.add(new BooleanSetting("stars", "Stars", true)).describe("The stars at night.").section("Details");
   public final BooleanSetting weather = this.add(new BooleanSetting("weather", "Rain and snow", true))
      .describe("Falling rain and snow. The sky still darkens and rain is still heard.")
      .section("Details");
   public final EnumSetting<VideoSettings.Leaves> leaves = this.add(new EnumSetting<>("leaves", "Leaves", VideoSettings.Leaves.GRAPHICS))
      .describe("Fast leaves are solid, Fancy leaves are see-through. Graphics follows the Graphics setting.")
      .section("Details");
   public final BooleanSetting glint = this.add(new BooleanSetting("glint", "Enchantment glint", true))
      .describe("The shimmer on enchanted items and armor.")
      .section("Details");
   public final SliderSetting signText = this.add(new SliderSetting("signText", "Sign text distance", 64.0, 8.0, 64.0, 4.0))
      .valueText(v -> Math.round(v) >= 64L ? "Default" : Math.round(v) + " blocks")
      .describe("Signs farther away show no text. Default shows it as far as the sign itself (64 blocks).")
      .section("Details");
   public final EnumSetting<VideoSettings.FullscreenMode> fullscreenMode = this.add(
         new EnumSetting<>("fullscreenMode", "Fullscreen mode", VideoSettings.FullscreenMode.EXCLUSIVE)
      )
      .describe(
         "Borderless covers the screen with a window, so switching to other windows is instant. Exclusive is vanilla's. OpenGL only: DirectX is always borderless."
      )
      .section("Rendering");
   public final SliderSetting renderScale = this.add(new SliderSetting("renderScale", "Render scale", 100.0, 50.0, 100.0, 5.0))
      .suffix("%")
      .describe(
         "Draws the world at this share of the window's width and height, then stretches it to fill the window. Lower is faster when the graphics card is the limit. The HUD and menus stay sharp."
      )
      .section("Rendering");
   public final SliderSetting antialiasing = this.add(new SliderSetting("antialiasing", "Antialiasing", 0.0, 0.0, 3.0, 1.0))
      .valueText(v -> antialiasingText(Math.round(v) == 0L ? 0 : 1 << (int)Math.round(v)))
      .describe(
         "Smooths the jagged edges of blocks and entities in the world (multisampling). Higher values cost more graphics card time. The edges inside leaves and grass, the HUD and menus are not affected."
      )
      .section("Rendering");
   public final EnumSetting<VideoSettings.MipmapType> mipmapType = this.add(new EnumSetting<>("mipmapType", "Mipmap type", VideoSettings.MipmapType.LINEAR))
      .describe(
         "How distant block textures use their smaller copies. Linear is vanilla's. Bilinear and Trilinear also smooth each copy, which reduces shimmering far away, but can show thin lines between blocks in the distance: vanilla keeps all block textures side by side in one image. Needs Mipmap Levels above 0."
      )
      .section("Rendering");
   public final SliderSetting anisotropicFiltering = this.add(new SliderSetting("anisotropicFiltering", "Anisotropic filtering", 0.0, 0.0, 4.0, 1.0))
      .valueText(v -> Math.round(v) == 0L ? "Off" : (1 << (int)Math.round(v)) + "x")
      .describe(
         "Keeps block textures sharp on surfaces seen at a shallow angle, such as the ground far ahead. Textures up close stay pixelated. Like Bilinear and Trilinear, it can show thin lines between blocks in the distance. Needs Mipmap Levels above 0."
      )
      .section("Rendering");
   public final SliderSetting saturation = this.add(new SliderSetting("saturation", "Saturation", 100.0, 0.0, 200.0, 5.0))
      .suffix("%")
      .describe("Color strength of the world. 0% is black and white. The HUD and menus keep their colors.")
      .section("Rendering");
   public final SliderSetting contrast = this.add(new SliderSetting("contrast", "Contrast", 100.0, 50.0, 150.0, 5.0))
      .suffix("%")
      .describe("Difference between dark and bright parts of the world. The HUD and menus are not changed.")
      .section("Rendering");
   public final BooleanSetting tearing = this.add(new BooleanSetting("tearing", "Allow tearing", true))
      .describe(
         "With VSync off, each frame shows as soon as it is ready. Off waits for the screen's next refresh, which avoids tearing and adds a little delay. DirectX only."
      )
      .section("Rendering");
   public final SliderSetting frameLatency = this.add(new SliderSetting("frameLatency", "Frame latency", 2.0, 1.0, 3.0, 1.0))
      .valueText(v -> Math.round(v) == 1L ? "1 frame" : Math.round(v) + " frames")
      .describe("Frames that may wait to be shown. 1 lowers input delay but costs FPS. DirectX only.")
      .section("Rendering");
   private static volatile int samplesAsked;
   private static volatile int samplesUsed;

   private SliderSetting fov(String id, String name, String what) {
      return this.add(new SliderSetting(id, name, 100.0, 0.0, 100.0, 5.0))
         .suffix("%")
         .describe(what + " 100% is vanilla, 0% none. Needs Dynamic FOV.")
         .section("Field of View")
         .usableWhen(this.dynamicFov::get);
   }

   public static void antialiasingInUse(int asked, int used) {
      samplesUsed = used;
      samplesAsked = asked;
   }

   static String antialiasingText(int samples) {
      String wanted = samples == 0 ? "Off" : samples + "x";
      int used = samplesUsed;
      return samples != 0 && samples == samplesAsked && used != samples ? wanted + " (in use: " + (used == 0 ? "Off" : used + "x") + ")" : wanted;
   }

   public VideoSettings() {
      super("video", "Video", "Rendering options.");
   }

   public static enum FullscreenMode {
      BORDERLESS("Borderless"),
      EXCLUSIVE("Exclusive");

      private final String text;

      private FullscreenMode(String text) {
         this.text = text;
      }

      @Override
      public String toString() {
         return this.text;
      }
   }

   public static enum Leaves {
      GRAPHICS("Graphics"),
      FAST("Fast"),
      FANCY("Fancy");

      private final String text;

      private Leaves(String text) {
         this.text = text;
      }

      @Override
      public String toString() {
         return this.text;
      }
   }

   public static enum MipmapType {
      NEAREST("Nearest"),
      LINEAR("Linear"),
      BILINEAR("Bilinear"),
      TRILINEAR("Trilinear");

      private final String text;

      private MipmapType(String text) {
         this.text = text;
      }

      @Override
      public String toString() {
         return this.text;
      }
   }
}
