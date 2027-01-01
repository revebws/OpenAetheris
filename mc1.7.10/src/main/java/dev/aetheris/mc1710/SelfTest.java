package dev.aetheris.mc1710;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.Module;
import dev.aetheris.core.VideoSettings;
import dev.aetheris.mc1710.bench.AbShot;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.ArcTerrainBridge;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.HudEditorScreen;
import dev.aetheris.mc189.gui.OptionsScreen;
import dev.aetheris.mc189.gui.PacksScreen;
import dev.aetheris.mc189.gui.PauseScreen;
import dev.aetheris.mc189.gui.VideoSectionScreen;
import dev.aetheris.mc189.gui.WorldsScreen;
import dev.aetheris.mc189.perf.font.LogoGlyph;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_42672517;
import net.minecraft.unmapped.C_43232316;
import net.minecraft.unmapped.C_51413985;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_67645866;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_83211847;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_92207510;
import net.minecraft.unmapped.C_97448347;
import org.lwjgl.opengl.GL11;

public final class SelfTest {
   static final String PICTURE = "t1710-";
   private final Minecraft mc = Minecraft.m_20213497();
   private final AetherisCore core = AetherisClient.core();
   private final List<Runnable> steps = new ArrayList<>();
   private final JsonArray checks = new JsonArray();
   int next;
   private int wait;
   private String home;
   boolean frames;
   private long until;
   private int passed;
   private int failed;
   String now = "start";
   private JsonObject before;
   private static final String[] ROWS = new String[]{
      "tallgrass 1,red_flower 0,double_plant 0,deadbush,web,torch 5,redstone_wire,rail,golden_rail 8,snow_layer 2,carpet 14,stone_pressure_plate,wheat 7,lever 5",
      "chest 2,ender_chest 2,trapped_chest 2,standing_sign 8 replace {Text1:Aetheris,Text2:1.7.10},skull 1 replace {SkullType:4},enchanting_table,mob_spawner,beacon,end_portal_frame,brewing_stand,cauldron 3,hopper,anvil,flower_pot 1",
      "glass,stained_glass 14,stained_glass 11,ice,portal 1,glass_pane,stained_glass_pane 4,iron_bars,fence,cobblestone_wall,nether_brick_fence,fence_gate,cake,dragon_egg",
      "leaves 0,leaves 1,leaves 3,leaves2 1,cactus,reeds,oak_stairs 2,stone_slab 3,piston 1,sticky_piston 2,redstone_torch 5,cocoa 10,bed 8,wooden_door 1",
      "stone,grass,mycelium,log 0,log2 1,bookshelf,crafting_table,lit_furnace 2,tnt,pumpkin 2,melon_block,glowstone,lit_redstone_lamp,bedrock"
   };

   public static SelfTest ifAsked() {
      return Boolean.getBoolean("aetheris.uitest") ? new SelfTest() : null;
   }

   private SelfTest() {
      this.world();
      String only = System.getProperty("aetheris.uitest.only", "");
      if (only.isEmpty()) {
         this.modules();
         this.figures();
         this.screens();
         this.blocks();
         this.saved();
      }

      if (!only.equals("recording")) {
         new LightsTest(this).build();
      }

      if (!only.equals("lights")) {
         new RecordingTest(this).build();
      }
   }

   public void onTickEnd() {
      if (!this.frames && (this.next != 0 || this.mc.f_28396371 != null && this.mc.f_26407825 != null && this.mc.f_70816363 == null)) {
         this.run();
      }
   }

   public void onLoopStart() {
      if (this.frames && System.nanoTime() - this.until >= 0L) {
         this.run();
      }
   }

   void ticks(int n) {
      this.wait = n;
   }

   void home() {
      this.mc.f_28396371.f_77844715.f_86452611 = false;
      this.mc.f_28396371.m_11118191();
      this.say(this.home);
      this.wait = 60;
   }

   void millis(long time) {
      this.until = System.nanoTime() + time * 1000000L;
   }

   private void run() {
      int error = GL11.glGetError();
      if (error != 0) {
         this.check(this.now + ": no error of OpenGL", false, "0x" + Integer.toHexString(error));
      }

      if (this.wait > 0) {
         this.wait--;
      } else if (!ArcFrame.screenshotBusy()) {
         if (this.next < this.steps.size()) {
            try {
               this.steps.get(this.next++).run();
            } catch (Throwable var3) {
               AetherisClient.LOGGER.error("[uitest] {}", this.now, var3);
               this.check(this.now, false, var3.toString());
            }

            if (this.next == this.steps.size()) {
               this.finish();
            }
         }
      }
   }

   void step(Runnable r) {
      this.steps.add(r);
   }

   void picture(String name) {
      C_51413985.m_82944719(this.mc.f_25803373, "t1710-" + name + ".png", this.mc.f_31800787, this.mc.f_74192110, this.mc.m_17688331());
   }

   void check(String name, boolean ok, String detail) {
      if (ok) {
         this.passed++;
      } else {
         this.failed++;
      }

      JsonObject c = new JsonObject();
      c.addProperty("name", name);
      c.addProperty("pass", ok);
      c.addProperty("detail", detail);
      this.checks.add(c);
      AetherisClient.LOGGER.info("[uitest] {} {} ({})", ok ? "PASS" : "FAIL", name, detail);
   }

   private void world() {
      this.step(() -> {
         this.before = new JsonParser().parse(this.core.config.snapshot().toString()).getAsJsonObject();
         this.mc.f_58088711.f_30564865 = false;
         this.home = "/tp " + this.mc.f_28396371.f_78826675 + " " + this.mc.f_28396371.f_00583773.f_80314167 + " " + this.mc.f_28396371.f_97691941;
         this.say("/gamemode 1");
         this.say("/time set 6000");
         this.mc.f_28396371.f_64157656.m_43500316(new C_43232316(C_83211847.f_80764515));
         this.wait = 40;
      });
      this.step(
         () -> {
            this.check("creative mode from the test's server", this.mc.f_17639899.m_87073809(), "for the items");
            C_88708284 sword = new C_88708284(C_97448347.f_77207181);
            sword.m_46809080(C_24720596.f_73649798, 5);
            C_88708284 chest = new C_88708284(C_97448347.f_28179182, 1, 200);
            chest.m_46809080(C_24720596.f_88357557, 4);
            C_88708284[] bar = new C_88708284[]{
               sword,
               new C_88708284(C_97448347.f_09748618),
               new C_88708284(C_53524147.f_55862445, 64),
               new C_88708284(C_97448347.f_75193511, 5, 1),
               new C_88708284(C_97448347.f_31382395, 1, 16389),
               new C_88708284(C_97448347.f_52156681),
               new C_88708284(C_97448347.f_97447813),
               new C_88708284(C_97448347.f_33874951, 64),
               new C_88708284(C_53524147.f_49757434, 32)
            };

            for (int i = 0; i < bar.length; i++) {
               this.put(36 + i, bar[i]);
            }

            this.put(5, new C_88708284(C_97448347.f_03425956, 1, 30));
            this.put(6, chest);
            this.put(7, new C_88708284(C_97448347.f_03865408));
            this.put(8, new C_88708284(C_97448347.f_93923235));
            this.mc.f_28396371.f_29439708.f_13682807 = 0;
            this.say("/effect Bench 1 600 1");
            this.say("/effect Bench 12 30 0");
            this.say("/summon Villager ~2 ~ ~4 {CustomName:\"Named\",CustomNameVisible:1,NoAI:1}");
            this.say("/summon Item ~-1 ~1 ~3 {Item:{id:1,Count:20,Damage:0},Age:-6000}");
            this.say("/summon Item ~1 ~1 ~2 {Item:{id:276,Count:1,Damage:0,tag:{ench:[{id:16,lvl:1}]}},Age:-6000}");
            this.mc.f_28396371.f_80130373 = 0.0F;
            this.mc.f_28396371.f_03549461 = 25.0F;
            this.wait = 60;
         }
      );
      this.step(() -> this.picture("0-start"));
      this.step(() -> this.check("the player wears what the test gave", this.mc.f_28396371.f_29439708.f_52412003[2] != null, "chestplate"));
   }

   void put(int slot, C_88708284 stack) {
      this.mc.f_28396371.f_67740326.m_89372629(slot).m_06487241(stack);
      this.mc.f_17639899.m_40375207(stack, slot);
   }

   void say(String text) {
      this.mc.f_28396371.m_52386447(text);
   }

   private void modules() {
      List<Module> all = this.core.modules.getModules();
      Set<Module> on = new HashSet<>();
      this.step(() -> {
         this.now = "modules off";

         for (Module mx : all) {
            if (mx.isEnabled()) {
               on.add(mx);
            }

            mx.setEnabled(false);
         }

         this.wait = 12;
      });
      this.step(() -> this.picture("1-off"));

      for (Module m : all) {
         this.step(() -> {
            this.now = "module " + m.getId();
            m.setEnabled(true);
            this.wait = 8;
         });
         this.step(() -> this.picture("m-" + m.getId()));
         this.step(() -> {
            this.check(this.now, m.isEnabled() && this.mc.f_28396371 != null, "on by itself");
            m.setEnabled(false);
            this.wait = 1;
         });
      }

      this.step(() -> {
         this.now = "all modules";

         for (Module mx : all) {
            mx.setEnabled(true);
         }

         this.wait = 40;
      });
      this.step(() -> this.picture("2-all"));
      this.step(() -> {
         this.check(this.now, this.mc.f_28396371 != null, all.size() + " modules on together");

         for (Module mx : all) {
            mx.setEnabled(on.contains(mx));
         }

         this.wait = 5;
      });
      this.step(() -> {
         this.now = "fog off";
         VideoSettings video = this.core.modules.video;
         video.fog.set(false);
         this.wait = 10;
      });
      this.step(() -> this.picture("3-nofog"));
      this.step(() -> {
         this.check(this.now, AetherisClient.fogSkipped > 0, "fog left out " + AetherisClient.fogSkipped + " times");
         this.core.modules.video.fog.set(true);
      });
   }

   private void figures() {
      this.step(() -> {
         this.now = "other view";
         this.on("hitboxes", "nametags", "paperdoll", "cape", "userlogo", "coordinates", "skins3d", "minimap");
         Features.USER_LOGO.pretend(Set.of(this.mc.f_28396371.m_90846921()));
         this.mc.f_58088711.f_33865429 = 1;
         this.mc.f_28396371.f_80130373 = 0.0F;
         this.mc.f_28396371.f_03549461 = 10.0F;
         this.wait = 60;
      });
      this.step(() -> this.picture("4-behind"));
      this.step(
         () -> {
            C_23014920 font = this.mc.f_21497584;
            int without = font.m_09235706("Name");
            int with = font.m_09235706("\udffeName");
            this.check("the logo is a letter with its own width", with == without + 10, without + " to " + with);
            this.check("the logo's picture is there", LogoGlyph.ready(), "ready");
            this.check("the own name tag begins with the logo", Features.USER_LOGO.tag(this.mc.f_28396371, "x").equals("\udffex"), "tag");
            double feet = this.mc.f_28396371.f_31030949 - Game.overFeet(this.mc.f_28396371);
            this.check(
               "the player's feet are on the ground",
               Math.abs(feet - this.mc.f_28396371.f_00583773.f_80314167) < 0.01,
               feet + " " + this.mc.f_28396371.f_31030949
            );
            this.mc.f_58088711.f_33865429 = 2;
            this.wait = 10;
         }
      );
      this.step(() -> this.picture("5-front"));
      this.step(() -> {
         this.mc.f_58088711.f_33865429 = 0;
         C_23708450.m_57566831(this.mc.f_58088711.f_34423269.m_31350030(), true);
         this.wait = 10;
      });
      this.step(() -> this.picture("6-list"));
      this.step(() -> {
         C_23708450.m_57566831(this.mc.f_58088711.f_34423269.m_31350030(), false);
         this.check(this.now, this.mc.f_28396371 != null, "drawn from behind, from the front and with the list");
         Features.USER_LOGO.pretend(null);
         this.on();
         this.wait = 5;
      });
   }

   private void on(String... ids) {
      List<String> wanted = Arrays.asList(ids);

      for (Module m : this.core.modules.getModules()) {
         m.setEnabled(wanted.contains(m.getId()));
      }
   }

   private void screens() {
      this.step(() -> {
         this.now = "menu key";
         C_23708450.m_48437315(this.core.modules.client.openGuiKey.get());
         this.wait = 14;
      });
      this.step(() -> {
         this.check(this.now, AetherisClient.menuKeyOpens == 1 && this.mc.f_70816363 instanceof AetherisScreen, "opens the client menu");
         this.mc.m_52715402(null);
      });

      for (AetherisScreen.Page page : AetherisScreen.Page.values()) {
         this.screen("menu-" + page.name().toLowerCase(), () -> new AetherisScreen(null, page));
      }

      for (Module m : this.core.modules.getModules()) {
         this.step(() -> {
            this.now = "settings of " + m.getId();
            AetherisScreen menu = new AetherisScreen(null);
            this.mc.m_52715402(menu);
            menu.openModule(m);
            this.wait = 6;
         });
         this.step(() -> this.picture("s-" + m.getId()));
         this.step(() -> {
            this.check(this.now, this.mc.f_70816363 instanceof AetherisScreen, "open");
            this.mc.m_52715402(null);
         });
      }

      this.screen("editor", () -> new HudEditorScreen(null));
      this.screen("options", () -> new OptionsScreen(null));
      this.screen("video", () -> new C_42672517(null, this.mc.f_58088711));

      for (String section : VideoSettings.SECTIONS) {
         this.screen("video-" + section.toLowerCase().replace(' ', '-'), () -> new VideoSectionScreen(null, section));
      }

      this.screen("controls", () -> new C_67645866(null, this.mc.f_58088711));
      this.screen("packs", () -> new PacksScreen(null));
      this.screen("pause", PauseScreen::new);
      this.screen("chat", () -> new C_63704535("hello"));
      this.screen("inventory", () -> new C_85589673(this.mc.f_28396371));
      this.screen("worlds", () -> new WorldsScreen(null));
   }

   private void screen(String name, Supplier<C_85740840> make) {
      C_85740840[] shown = new C_85740840[1];
      this.step(() -> {
         this.now = "page " + name;
         shown[0] = make.get();
         this.mc.m_52715402(shown[0]);
         shown[0] = this.mc.f_70816363;
         this.wait = 14;
      });
      this.step(() -> this.picture("p-" + name));
      this.step(
         () -> {
            this.check(
               this.now, shown[0] != null && this.mc.f_70816363 == shown[0], String.valueOf(shown[0] == null ? null : shown[0].getClass().getSimpleName())
            );
            this.mc.m_52715402(null);
         }
      );
   }

   private void blocks() {
      int x = 200;
      int z = 200;
      int distance = this.mc.f_58088711.f_97289845;
      boolean fancy = this.mc.f_58088711.f_76039125;
      int smooth = this.mc.f_58088711.f_27112824;
      this.step(() -> {
         this.now = "blocks";
         this.on();
         this.say("/effect Bench clear");
         this.say("/gamerule doDaylightCycle false");
         this.say("/gamerule doMobSpawning false");
         this.say("/gamerule doFireTick false");
         this.say("/gamerule doTileDrops false");
         this.say("/time set 6000");
         this.say("/tp 200.5 9 200.5");
         this.mc.f_28396371.f_77844715.f_86452611 = true;
         this.mc.f_28396371.m_11118191();
         this.mc.f_58088711.f_06955029 = true;
         this.wait = 100;
      });

      for (int row = 0; row < ROWS.length; row++) {
         String[] line = ROWS[row].split(",(?![^{]*})");
         int at = 204 + 2 * row;
         int y = row == ROWS.length - 1 ? 5 : 4;
         this.step(() -> {
            for (int i = 0; i < line.length; i++) {
               if (line[i].startsWith("wheat")) {
                  this.say("/setblock " + (207 - i) + " 3 " + at + " farmland 7");
               }

               if (line[i].startsWith("cactus")) {
                  this.say("/setblock " + (207 - i) + " 3 " + at + " sand");
               }

               if (!line[i].equals(".")) {
                  this.say("/setblock " + (207 - i) + " " + y + " " + at + " " + line[i]);
               }
            }

            this.wait = 10;
         });
      }

      this.step(() -> {
         for (int i = 0; i < 9; i++) {
            this.say("/setblock " + (191 - i % 3) + " 3 " + (206 + i / 3) + " water");
            this.say("/setblock " + (209 + i % 3) + " 3 " + (206 + i / 3) + " lava");
         }

         this.say("/setblock 190 4 207 waterlily");
         this.say("/setblock 191 5 206 stained_glass 5");
         this.say("/setblock 209 4 211 netherrack");
         this.say("/setblock 209 5 211 fire");
         this.say("/summon MinecartChest 191 4 211");
         this.say("/summon Boat 189 4 211");
         this.say("/summon EnderCrystal 187 5 213");
         this.look(0.0F, 32.0F);
         this.wait = 60;
      });
      this.view("day", 0.5, 9.0, 0.5, 0.0F, 32.0F, () -> {});
      this.oneMesh("day");
      this.view("close", 4.5, 6.2, 2.5, -20.0F, 28.0F, () -> {});
      this.oneMesh("close");
      this.view("water", -7.5, 6.0, 3.5, 35.0F, 25.0F, () -> {});
      this.view("behind", 0.5, 7.0, 15.5, 180.0F, 25.0F, () -> {});
      this.oneMesh("behind");
      this.view("inside", -9.5, 2.1, 7.5, 0.0F, -10.0F, () -> {});
      this.view("fast", 0.5, 9.0, 0.5, 0.0F, 32.0F, () -> this.graphics(distance, false, 0));
      this.view("near", 0.5, 9.0, 0.5, 90.0F, 10.0F, () -> this.graphics(4, true, 1));
      this.view("night", 0.5, 9.0, 0.5, 0.0F, 32.0F, () -> {
         this.graphics(distance, true, 2);
         this.say("/time set 18000");
      });
      this.view("nightvision", 0.5, 9.0, 0.5, 0.0F, 32.0F, () -> this.say("/effect Bench 16 60 0"));
      this.view("dawn", 0.5, 9.0, 0.5, -90.0F, 5.0F, () -> {
         this.say("/effect Bench 16 0 0");
         this.say("/time set 23100");
      });
      this.view("rain", 0.5, 9.0, 0.5, 0.0F, 20.0F, () -> {
         this.say("/time set 6000");
         this.say("/weather rain");
         this.wait = 160;
      });
      this.step(
         () -> {
            this.check(
               this.now,
               this.mc.f_26407825.m_33234383(197, 4, 206) == C_53524147.f_11987800 || this.mc.f_26407825.m_33234383(206, 4, 206) == C_53524147.f_11987800,
               "are there"
            );
            this.say("/weather clear");
            this.graphics(distance, fancy, smooth);
            this.mc.f_58088711.f_06955029 = false;
            this.wait = 5;
         }
      );
   }

   private void oneMesh(String name) {
      if (ArcFrame.REQUESTED) {
         String file = "t1710-one-" + name;
         this.step(() -> {
            this.now = "quads without holes, " + name;
            AbShot.pair(file, () -> this.mesh(true), () -> this.mesh(false));
            this.wait = 20;
         });
         this.step(() -> {
            Path folder = this.mc.f_25803373.toPath().resolve("screenshots");
            int[] d = differences(folder.resolve(file + "-on.png"), folder.resolve(file + "-off.png"));
            this.check(this.now, d[0] == 0, d[0] + " pixels differ, by up to " + d[1] + "; " + ArcTerrainBridge.wholeQuads());
         });
      }
   }

   private void mesh(boolean one) {
      ArcTerrainBridge.oneMesh = one;
      this.mc.f_48619021.m_12518137();
   }

   private static int[] differences(Path a, Path b) {
      try {
         BufferedImage x = ImageIO.read(a.toFile());
         BufferedImage y = ImageIO.read(b.toFile());
         int w = x.getWidth();
         int h = x.getHeight();
         int many = 0;
         int most = 0;
         if (y.getWidth() == w && y.getHeight() == h) {
            for (int i = 0; i < w * h; i++) {
               int p = x.getRGB(i % w, i / w);
               int q = y.getRGB(i % w, i / w);
               int d = 0;

               for (int c = 0; c < 24; c += 8) {
                  d = Math.max(d, Math.abs((p >> c & 0xFF) - (q >> c & 0xFF)));
               }

               if (d > 0) {
                  many++;
               }

               most = Math.max(most, d);
            }

            return new int[]{many, most};
         } else {
            return new int[]{-1, -1};
         }
      } catch (RuntimeException | IOException var13) {
         AetherisClient.LOGGER.warn("[uitest] {}", a, var13);
         return new int[]{-1, -1};
      }
   }

   private void graphics(int distance, boolean fancy, int smooth) {
      this.mc.f_58088711.f_97289845 = distance;
      this.mc.f_58088711.f_76039125 = fancy;
      this.mc.f_58088711.f_27112824 = smooth;
      this.mc.f_48619021.m_12518137();
   }

   private void look(float yaw, float pitch) {
      this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = yaw;
      this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = pitch;
   }

   private void view(String name, double x, double y, double z, float yaw, float pitch, Runnable first) {
      this.step(() -> {
         this.now = "blocks, " + name;
         this.wait = 50;
         first.run();
         this.say("/tp " + (200.0 + x) + " " + y + " " + (200.0 + z));
         this.mc.f_28396371.m_04637244(0.0, 0.0, 0.0);
         this.look(yaw, pitch);
      });
      this.step(() -> {
         this.look(yaw, pitch);
         this.wait = 2;
      });
      this.step(() -> this.picture("w-" + name));
   }

   private void saved() {
      this.step(() -> {
         this.now = "settings on the disk";
         boolean was = this.core.modules.video.fog.get();
         this.core.modules.video.fog.set(!was);
         this.core.config.saveNow();
         this.wait = 20;
      });
      this.step(() -> {
         try {
            String text = Files.readString(this.core.config.getFile(), StandardCharsets.UTF_8);
            this.check(this.now, new JsonParser().parse(text).isJsonObject() && text.contains("\"fog\": false"), text.length() + " letters");
         } catch (IOException var2) {
            this.check(this.now, false, var2.toString());
         }

         this.core.config.apply(this.before);
         this.core.config.saveNow();
         this.wait = 20;
      });
      this.step(
         () -> {
            this.now = "the slider's VSync step on the disk";
            C_76792751 g = this.mc.f_58088711;
            C_92207510 limit = C_92207510.f_94800606;
            float was = g.m_10524145(limit);
            g.m_87206674(limit, 0.0F);
            g.m_18664673();

            try {
               String text = Files.readString(this.mc.f_25803373.toPath().resolve("options.txt"), StandardCharsets.UTF_8);
               g.m_70449379();
               this.check(
                  this.now,
                  text.contains("maxFps:260") && text.contains("enableVsync:true") && g.f_35709851 == 0 && g.f_70387569,
                  "read back as " + g.f_35709851 + ", " + g.f_70387569
               );
            } catch (IOException var5) {
               this.check(this.now, false, var5.toString());
            }

            g.m_87206674(limit, was);
            g.m_18664673();
         }
      );
   }

   private void finish() {
      try {
         Path file = this.core.config.getFile().resolveSibling("uitest.json");
         JsonObject o = new JsonObject();
         o.addProperty("passed", this.passed);
         o.addProperty("failed", this.failed);
         o.add("checks", this.checks);
         Files.write(file, Arrays.asList(new GsonBuilder().setPrettyPrinting().create().toJson((JsonElement)o)), StandardCharsets.UTF_8);
      } catch (IOException var3) {
         AetherisClient.LOGGER.error("[uitest] no report", var3);
      }

      AetherisClient.LOGGER.info("[uitest] {} passed, {} failed", this.passed, this.failed);
      this.mc.m_12353564();
   }
}
