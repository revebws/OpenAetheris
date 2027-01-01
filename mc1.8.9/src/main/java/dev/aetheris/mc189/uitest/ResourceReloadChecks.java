package dev.aetheris.mc189.uitest;

import com.mojang.authlib.GameProfile;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.TextureMirror;
import dev.aetheris.mc189.perf.mixin.arcentity.MinecraftTimerAccessor;
import dev.aetheris.mc189.shaders.Shaders;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_02398648;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45915694;
import net.minecraft.unmapped.C_52359403;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_66554568;
import net.minecraft.unmapped.C_70668269;
import net.minecraft.unmapped.C_88095733;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_02398648.C_53553981;

final class ResourceReloadChecks {
   private static final String SOLID = "aetheris-uitest-solid";
   private static final String HOLES = "aetheris-uitest-holes";
   private static final String SHADERS = "aetheris-uitest-reload";
   private static final String PAINTINGS = "textures/painting/paintings_kristoffer_zetterstrand.png";
   private static final Pattern DRAWN = Pattern.compile("near depth: (\\d+) frames");
   private static final long LIMIT = 20000000000L;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final Map<String, BufferedImage> images = new HashMap<>();
   private final Map<C_32594356, C_15815210> before = new LinkedHashMap<>();
   private List<C_53553981> chosen;
   private C_54810664 player;
   private String selected;
   private String daylight;
   private float speed;
   private float yaw;
   private float pitch;
   private final List<C_66554568> others = new ArrayList<>();
   private int handle;
   private long frames;
   private long deadline;
   private static final int OTHERS = 24;

   ResourceReloadChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.armour();
      this.shaderPack();
   }

   void armour() {
      this.t.steps.add(this::packs);
      this.t
         .steps
         .add(
            () -> {
               this.mc.m_52715402(null);
               this.mc.f_58088711.f_06955029 = true;
               this.yaw = this.mc.f_28396371.f_80130373;
               this.pitch = this.mc.f_28396371.f_03549461;
               this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = 0.0F;
               this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = 0.0F;
               this.daylight = this.mc.m_37046522().f_58488472[0].m_18124683().m_05177213("doDaylightCycle");
               this.mc.m_37046522().m_78135006(() -> {
                  C_70668269 world = this.mc.m_37046522().f_58488472[0];
                  world.m_18124683().m_96008584("doMobSpawning", "false");
                  world.m_18124683().m_96008584("doDaylightCycle", "false");

                  for (C_42232651 e : new ArrayList<>(world.f_97717459)) {
                     if (!(e instanceof C_40996800)) {
                        e.m_96197347();
                     }
                  }
               });
               C_32594356 feet = new C_32594356(this.mc.f_28396371.f_78826675, this.mc.f_28396371.f_31030949 + 0.5, this.mc.f_28396371.f_97691941);

               for (int x = -6; x <= 6; x++) {
                  for (int y = 0; y < 7; y++) {
                     this.put(feet.m_78204897(x, y, 5), C_53524147.f_62043790.m_52891069());
                  }
               }

               this.player = new C_54810664(
                  this.mc.f_26407825, new GameProfile(UUID.nameUUIDFromBytes("aetheris-uitest-armour".getBytes(StandardCharsets.UTF_8)), "uitest")
               );
               this.player.m_03000503(this.mc.f_28396371.f_78826675, feet.m_62825721(), this.mc.f_28396371.f_97691941 + 1.8, 180.0F, 0.0F);
               this.player.f_50412996 = this.player.f_28781883 = this.player.f_21972499 = this.player.f_14416847 = 180.0F;
               this.player.f_29439708.f_52412003[0] = new C_88708284(C_97448347.f_01813703);
               this.player.f_29439708.f_52412003[1] = new C_88708284(C_97448347.f_38604565);
               this.player.f_29439708.f_52412003[2] = new C_88708284(C_97448347.f_58688586);
               this.player.f_29439708.f_52412003[3] = new C_88708284(C_97448347.f_03425956);
               this.mc.f_26407825.m_34714727(-7400, this.player);
               this.t.waitTicks(20);
            }
         );
      String[] order = new String[]{"aetheris-uitest-solid", "aetheris-uitest-holes", "aetheris-uitest-solid", null};

      for (int k = 0; k < order.length; k++) {
         String name = "armour-" + (k + 1) + "-" + (order[k] == null ? "game" : order[k].substring(order[k].lastIndexOf(45) + 1));
         this.use(order[k]);
         this.t.steps.add(() -> {
            this.speed = ((MinecraftTimerAccessor)this.mc).aetheris$timer().f_18308006;
            ((MinecraftTimerAccessor)this.mc).aetheris$timer().f_18308006 = 0.0F;
            this.player.f_41909716 = 0;
            this.nearDepth(true);
            this.frames = drawn();
            this.t.waitMillis(300L);
         });
         this.picture(name + "-near");
         this.t.steps.add(() -> {
            this.frames = drawn() - this.frames;
            this.nearDepth(false);
            this.t.waitMillis(300L);
         });
         this.picture(name + "-off");
         this.t
            .steps
            .add(
               () -> {
                  this.nearDepth(true);
                  ((MinecraftTimerAccessor)this.mc).aetheris$timer().f_18308006 = this.speed;
                  double d = this.different(name + "-near", name + "-off");
                  this.t
                     .check(
                        "near depth changes nothing after a resource pack change (" + name + ")",
                        d >= 0.0 && d < 5.0E-4,
                        percent(d) + ", near depth drawn in " + this.frames + " frames of the first"
                     );
               }
            );
      }

      this.t.steps.add(() -> {
         double a = this.different("armour-1-solid-off", "armour-2-holes-off");
         double b = this.different("armour-1-solid-off", "armour-3-solid-off");
         this.t.check("the packs changed the armour", a > 0.01 && b >= 0.0 && a > 2.0 * b, "solid and holes: " + percent(a) + ", solid twice: " + percent(b));
         this.mc.m_37046522().m_78135006(() -> this.mc.m_37046522().f_58488472[0].m_18124683().m_96008584("doDaylightCycle", this.daylight));
         this.mc.f_26407825.m_89704395(this.player.m_27036738());
         this.before.forEach(this.mc.f_26407825::m_19433688);
         this.before.clear();
         this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = this.yaw;
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = this.pitch;
         this.mc.f_58088711.f_06955029 = false;
      });
   }

   void shaderPack() {
      if (Shaders.supported()) {
         this.t.steps.add(this::packs);
         this.t
            .steps
            .add(
               () -> {
                  Path root = Shaders.folder().resolve("aetheris-uitest-reload").resolve("shaders");
                  Files.createDirectories(root);
                  write(root.resolve("shaders.properties"), "texture.composite.gaux1=minecraft:textures/painting/paintings_kristoffer_zetterstrand.png\n");
                  write(root.resolve("final.vsh"), "#version 120\nvarying vec2 tc;\nvoid main() { gl_Position = ftransform(); tc = gl_MultiTexCoord0.xy; }\n");
                  write(
                     root.resolve("final.fsh"),
                     "#version 120\nuniform sampler2D gaux1;\nvarying vec2 tc;\nvoid main() { gl_FragColor = vec4(texture2D(gaux1, tc).rgb, 1.0); }\n"
                  );
                  this.mc.m_52715402(null);
                  this.mc.f_58088711.f_06955029 = true;
                  this.selected = Shaders.selected();
                  this.others(-16776961);
                  C_22168528 at = new C_22168528("textures/painting/paintings_kristoffer_zetterstrand.png");
                  C_65241354 old = this.mc.m_65924382().m_17123242(at);
                  this.mc.m_65924382().m_33729172(at, new C_45915694(at));
                  if (old != null) {
                     C_88095733.m_63913887(old.m_94041999());
                  }

                  this.handle = this.handle();
                  Shaders.select("aetheris-uitest-reload");
                  this.deadline = System.nanoTime() + 20000000000L;
               }
            );
         this.t.steps.add(() -> {
            if ((!Shaders.active() || !Shaders.selected().equals("aetheris-uitest-reload")) && System.nanoTime() < this.deadline) {
               this.t.again();
            } else {
               this.t.check("the small shader pack draws", Shaders.active(), Shaders.status + " " + Shaders.errors);
               this.t.waitTicks(20);
            }
         });
         this.picture("texture-1-first");
         this.t.steps.add(() -> {
            this.t.tickAction = () -> {
               this.free();
               this.mc.m_16950819();
               int now = this.handle();
               this.others(-16711936);
               this.t.check("the reload gave the game's texture another number", now > 0 && now != this.handle, this.handle + " before, " + now + " after");
            };
            this.t.waitTicks(20);
         });
         this.picture("texture-2-reloaded");
         this.use("aetheris-uitest-solid");
         this.picture("texture-3-other-pack");
         this.use(null);
         this.picture("texture-4-back");
         this.t.steps.add(() -> {
            double again = this.different("texture-1-first", "texture-2-reloaded");
            double other = this.different("texture-1-first", "texture-3-other-pack");
            double back = this.different("texture-1-first", "texture-4-back");
            this.t.check("a shader pack keeps the game's texture it names when the resources are loaded again", again >= 0.0 && again < 5.0E-4, percent(again));
            this.t.check("... and takes the resource pack's", other > 0.5, percent(other));
            this.t.check("... and the game's again", back >= 0.0 && back < 5.0E-4, percent(back));
            this.free();
            this.mc.f_58088711.f_06955029 = false;
            Shaders.select(this.selected);
            this.deadline = System.nanoTime() + 20000000000L;
         });
         this.t.steps.add(() -> {
            if (this.selected.isEmpty() && Shaders.active() && System.nanoTime() < this.deadline) {
               this.t.again();
            } else {
               delete(Shaders.folder().resolve("aetheris-uitest-reload").toFile());

               for (String name : new String[]{"aetheris-uitest-solid", "aetheris-uitest-holes"}) {
                  delete(new File(this.mc.m_21067396().m_08141491(), name));
               }
            }
         });
      }
   }

   private void others(int argb) {
      for (int i = 0; i < 24; i++) {
         C_66554568 d = new C_66554568(16, 16);
         Arrays.fill(d.m_64648215(), argb);
         d.m_43836065();
         this.others.add(d);
      }
   }

   private void free() {
      this.others.forEach(C_52359403::m_39685013);
      this.others.clear();
   }

   private int handle() {
      C_65241354 o = this.mc.m_65924382().m_17123242(new C_22168528("textures/painting/paintings_kristoffer_zetterstrand.png"));
      return o == null ? 0 : TextureMirror.handleOf(o.m_94041999());
   }

   private void packs() {
      this.chosen = new ArrayList<>(this.mc.m_21067396().m_23972443());

      for (String name : new String[]{"aetheris-uitest-solid", "aetheris-uitest-holes"}) {
         Path root = this.mc.m_21067396().m_08141491().toPath().resolve(name);
         Path textures = root.resolve("assets/minecraft/textures");

         try {
            Files.createDirectories(textures.resolve("models/armor"));
            Files.createDirectories(textures.resolve("painting"));
            write(root.resolve("pack.mcmeta"), "{\"pack\":{\"pack_format\":1,\"description\":\"uitest\"}}");

            for (int layer = 1; layer <= 2; layer++) {
               BufferedImage armour = new BufferedImage(64, 32, 2);

               for (int i = 0; i < 2048; i++) {
                  int x = i % 64;
                  int y = i / 64;
                  boolean hole = name.equals("aetheris-uitest-holes") && (x / 2 + y / 2) % 2 == 0;
                  armour.setRGB(x, y, hole ? 0 : 0xFF000000 | x * 4 << 16 | y * 8 << 8 | 64);
               }

               ImageIO.write(armour, "png", textures.resolve("models/armor/iron_layer_" + layer + ".png").toFile());
            }

            BufferedImage painting = new BufferedImage(256, 256, 2);

            for (int i = 0; i < 65536; i++) {
               painting.setRGB(i % 256, i / 256, 0xFF000000 | i % 256 << 16 | i / 256 << 8 | 0xFF);
            }

            ImageIO.write(painting, "png", textures.resolve("textures/painting/paintings_kristoffer_zetterstrand.png".substring("textures/".length())).toFile());
         } catch (IOException var13) {
            this.t.check("the test's resource packs are written", false, var13.toString());
         }
      }
   }

   private void use(String name) {
      this.t.steps.add(() -> {
         this.t.tickAction = () -> {
            C_02398648 repo = this.mc.m_21067396();
            List<C_53553981> next = new ArrayList<>(this.chosen);
            if (name != null) {
               repo.m_62580839();

               for (C_53553981 e : repo.m_08797075()) {
                  if (e.m_46157105().equals(name)) {
                     next.add(e);
                  }
               }
            }

            repo.m_59621098(next);
            this.mc.m_16950819();
         };
         this.t.waitTicks(30);
      });
   }

   private void picture(String name) {
      File file = this.file(name);
      this.t.steps.add(() -> {
         this.images.remove(name);
         Files.deleteIfExists(file.toPath());
         this.t.shotAfter(file.getName(), 6);
         this.deadline = System.nanoTime() + 5000000000L;
      });
      this.t.steps.add(() -> {
         BufferedImage image = null;

         try {
            image = file.isFile() ? ImageIO.read(file) : null;
         } catch (IOException var5) {
         }

         if (image != null) {
            this.images.put(name, image);
         } else if (System.nanoTime() < this.deadline) {
            this.t.waitMillis(50L);
            this.t.again();
         }
      });
   }

   private File file(String name) {
      return new File(new File(this.mc.f_25803373, "screenshots"), "uitest-reload-" + name + ".png");
   }

   private double different(String a, String b) {
      BufferedImage x = this.images.get(a);
      BufferedImage y = this.images.get(b);
      return x != null && y != null ? ShaderPackShots.different(x, y) : -1.0;
   }

   private static String percent(double part) {
      return part < 0.0 ? "a picture is missing" : Math.round(part * 100000.0) / 1000.0 + "% of the pixels differ";
   }

   private void nearDepth(boolean on) {
      if (!ArcFrame.abTune("entityneardepth", on)) {
         AetherisClient.LOGGER.info("[uitest] the renderer does not take near depth here");
      }
   }

   private static long drawn() {
      String d = ArcFrame.describeRenderer();
      Matcher m = d == null ? null : DRAWN.matcher(d);
      return m != null && m.find() ? Long.parseLong(m.group(1)) : 0L;
   }

   private static void delete(File file) {
      File[] inside = file.listFiles();
      if (inside != null) {
         for (File f : inside) {
            delete(f);
         }
      }

      file.delete();
   }

   private static void write(Path file, String text) throws IOException {
      Files.write(file, text.getBytes(StandardCharsets.UTF_8));
   }

   private void put(C_32594356 pos, C_15815210 state) {
      this.before.putIfAbsent(pos, this.mc.f_26407825.m_77852500(pos));
      this.mc.f_26407825.m_19433688(pos, state);
   }
}
