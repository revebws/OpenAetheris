package dev.aetheris.mc189.uitest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.ConfigMigration;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.MotionBlur;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.render.WorldBlur;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.render.blur.BlurStyle;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingStore;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_70668269;
import net.minecraft.unmapped.C_72377497;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_87105418;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_95462098;

final class MotionBlurChecks {
   private static final long MS = 1000000L;
   private static final long SECOND = 1000000000L;
   private static final double SPEED = 130.0;
   private static final int LENGTH = 33;
   private static final float YAW = 20.0F;
   private static final float PITCH = 8.0F;
   private static final String PACK = "uitest-motion-blur";
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final AetherisCore core = AetherisCore.get();
   private final MotionBlur module = Features.MOTION_BLUR;
   private final Set<File> recordings = new HashSet<>();
   private int pictures;
   private BufferedImage blurred;
   private float shown;
   private long begun;
   private long deadline;
   private long counted;
   private long reached;
   private double[] light;
   private double weights;
   private int clouds;
   private boolean bobbing;
   private Recording recording;
   private String openError;
   private boolean opened;
   private ExportJob job;
   private int width;
   private int height;
   private static final double[] LINEAR = new double[256];

   MotionBlurChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.t.steps.add(this::scene);
      this.config();
      this.still();

      for (BlurStyle style : BlurStyle.values()) {
         this.turn("", style, 24);
      }

      this.t.steps.add(() -> this.core.modules.video.renderScale.set(50.0));
      this.turn(", render scale 50%", BlurStyle.CAMERA, 12);
      this.turn(", render scale 50%", BlurStyle.FRAME_BLEND, 12);
      this.t.steps.add(() -> {
         this.core.modules.video.renderScale.reset();
         this.core.modules.video.antialiasing.set(2.0);
         this.t.waitFrames(20);
      });
      this.turn(", antialiasing 4x", BlurStyle.CAMERA, 12);
      this.turn(", antialiasing 4x", BlurStyle.TRAIL, 12);
      this.t.steps.add(() -> {
         this.core.modules.video.antialiasing.reset();
         this.t.waitFrames(20);
      });
      this.overlay();
      this.shaking();
      this.cuts();
      this.screens();
      this.pack();
      this.elsewhere();
      this.export();
   }

   private void scene() {
      this.mc.m_52715402(null);
      this.core.fpsCounter.setEnabled(false);
      this.mc.f_58088711.f_06955029 = true;
      this.clouds = this.mc.f_58088711.f_03019041;
      this.mc.f_58088711.f_03019041 = 0;
      this.bobbing = this.mc.f_58088711.f_16743685;
      C_70668269 world = this.mc.m_37046522().f_58488472[0];
      world.m_18124683().m_96008584("doDaylightCycle", "false");
      world.m_18124683().m_96008584("doMobSpawning", "false");
      world.m_44107872(6000L);
      C_32594356 feet = new C_32594356(this.mc.f_28396371.f_78826675, this.mc.f_28396371.f_31030949 + 0.5, this.mc.f_28396371.f_97691941);
      C_15815210[] kinds = new C_15815210[]{
         C_53524147.f_25346866.m_52891069(),
         C_53524147.f_63873065.m_52891069(),
         C_53524147.f_29711988.m_52891069(),
         C_53524147.f_78534141.m_52891069(),
         C_53524147.f_41203815.m_52891069()
      };

      for (int i = 0; i < 24; i++) {
         double angle = i * Math.PI / 12.0;
         double away = 3.5 + i * 7 % 5 * 2;

         for (int y = 0; y < 2 + i * 5 % 4; y++) {
            this.put(feet.m_77739471(Math.round(Math.cos(angle) * away), y, Math.round(Math.sin(angle) * away)), kinds[i % kinds.length]);
         }
      }

      this.mc.f_28396371.f_29439708.f_13682807 = 0;
      this.mc.f_28396371.f_29439708.f_35249023[0] = new C_88708284(C_53524147.f_55862445);
      this.look(20.0F, 8.0F);
      this.width = this.mc.f_31800787;
      this.height = this.mc.f_74192110;
      this.module.resetSettings();
      this.module.length.set(33.0);
      this.t.waitTicks(60);
   }

   private void put(C_32594356 pos, C_15815210 state) {
      this.mc.f_26407825.m_19433688(pos, state);
   }

   private void look(float yaw, float pitch) {
      this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = yaw;
      this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = pitch;
   }

   private void config() {
      this.t
         .steps
         .add(
            () -> {
               JsonObject mods = new JsonParser().parse("{\"motionblur\":{\"enabled\":true,\"settings\":{\"strength\":75}}}").getAsJsonObject();
               ConfigMigration.modules(mods);
               this.module.load(mods.getAsJsonObject("motionblur"));
               this.t
                  .check(
                     "Motion Blur: an old Strength of 75% becomes a Length of 29 ms, and the module stays on",
                     this.module.isEnabled() && this.module.length.getInt() == 29 && this.module.style.get() == BlurStyle.CAMERA,
                     "enabled " + this.module.isEnabled() + ", " + this.module.length.getInt() + " ms, " + this.module.style.get()
                  );
               this.module.resetSettings();
               this.module.length.set(33.0);
            }
         );
   }

   private void still() {
      BufferedImage[] first = new BufferedImage[1];
      this.t.steps.add(() -> {
         this.module.setEnabled(false);
         WorldBlur.clearForTest();
         this.t.waitFrames(30);
      });
      this.grab(() -> {}, p -> first[0] = p);
      this.t
         .steps
         .add(
            () -> {
               this.t
                  .check(
                     "Motion Blur off: none of its passes in 30 frames",
                     WorldBlur.motions + WorldBlur.means == 0L,
                     WorldBlur.motions + " and " + WorldBlur.means
                  );
               this.t.waitMillis(400L);
            }
         );
      this.grab(
         () -> {},
         p -> this.t
            .check(
               "Motion Blur: two plain pictures of the scene are the same (or the ones below say nothing)",
               worst(first[0], p) == 0,
               "worst step " + worst(first[0], p)
            )
      );

      for (BlurStyle style : BlurStyle.values()) {
         this.t.steps.add(() -> {
            this.module.style.set(style);
            this.module.setEnabled(true);
            WorldBlur.clearForTest();
            this.t.waitMillis(500L);
         });
         this.grab(
            () -> {},
            p -> this.t
               .check(
                  "Motion Blur, " + style + ", standing still: the plain picture byte for byte",
                  worst(first[0], p) == 0 && WorldBlur.motions == 0L && WorldBlur.means > 0L == (style != BlurStyle.CAMERA),
                  "worst step " + worst(first[0], p) + ", " + WorldBlur.motions + " camera passes, " + WorldBlur.means + " means"
               )
         );
      }

      this.t.steps.add(() -> {
         this.module.style.set(BlurStyle.CAMERA);
         this.module.turning.set(0.0);
         this.module.moving.set(0.0);
         WorldBlur.clearForTest();
         this.begun = System.nanoTime();
      });
      this.t.steps.add(() -> this.turning(200000000L));
      this.t
         .steps
         .add(
            () -> {
               this.t
                  .check(
                     "Motion Blur, Turning and Moving at 0%: no pass during a turn",
                     WorldBlur.motions + WorldBlur.means == 0L && WorldBlur.longestWay == 0.0F,
                     WorldBlur.motions + " passes"
                  );
               this.module.turning.reset();
               this.module.moving.reset();
               this.module.setEnabled(false);
            }
         );
   }

   private boolean turning(long nanos) {
      long gone = System.nanoTime() - this.begun;
      if (gone >= nanos) {
         return false;
      } else {
         this.shown = (float)(20.0 + 130.0 * gone / 1.0E9);
         this.look(this.shown, 8.0F);
         this.t.again();
         return true;
      }
   }

   private void turn(String where, BlurStyle style, int angles) {
      String name = "Motion Blur, " + style + where;
      boolean fading = style == BlurStyle.TRAIL;
      this.t.steps.add(() -> {
         this.module.style.set(style);
         this.module.setEnabled(true);
         this.look(20.0F, 8.0F);
         this.t.waitMillis(300L);
      });
      this.t.steps.add(() -> {
         WorldBlur.clearForTest();
         this.begun = System.nanoTime();
      });
      this.grab(
         () -> !this.turning(300000000L),
         p -> {
            this.blurred = p;
            this.t
               .check(
                  name + ": its passes run",
                  WorldBlur.motions > 5L && WorldBlur.means > 5L == (style != BlurStyle.CAMERA),
                  WorldBlur.motions
                     + " camera passes, "
                     + WorldBlur.means
                     + " means, "
                     + Math.round(WorldBlur.lastWay)
                     + " px, "
                     + WorldBlur.lastSamples
                     + " moments twice"
               );
            this.module.setEnabled(false);
            this.light = null;
            this.weights = 0.0;
         }
      );
      double span = 4.29 * (fading ? 3 : 1);
      int n = fading ? angles * 3 / 2 : angles;

      for (int i = 0; i < n; i++) {
         double part = (i + 0.5) / n;
         double age = style == BlurStyle.CAMERA ? part - 0.5 : part;
         this.t.steps.add(() -> {
            this.look((float)(this.shown - age * span), 8.0F);
            this.t.waitFrames(2);
         });
         this.grab(() -> {}, p -> this.add(p, fading ? Math.exp(-3.0 * part) : 1.0));
      }

      this.t.steps.add(() -> {
         this.look(this.shown, 8.0F);
         this.t.waitFrames(2);
      });
      this.grab(
         () -> {},
         p -> {
            double sharp = psnr(p, this.light, this.weights);
            double like = psnr(this.blurred, this.light, this.weights);
            this.t
               .check(
                  name + ": a turn is near the mean of " + n + " plain pictures, and not the plain one",
                  like > 26.0 && like > sharp + 5.0,
                  String.format(Locale.ROOT, "%.1f dB, the plain picture %.1f dB, worst step %d", like, sharp, worst(p, this.blurred))
               );
            if (where.isEmpty()) {
               this.keep(this.blurred, "uitest-blur-" + style.name().toLowerCase(Locale.ROOT) + ".png");
               this.keep(this.mean(), "uitest-blur-" + style.name().toLowerCase(Locale.ROOT) + "-mean.png");
            }
         }
      );
   }

   private void overlay() {
      BufferedImage[] calm = new BufferedImage[1];
      this.t.steps.add(() -> {
         this.module.setEnabled(false);
         this.mc.f_58088711.f_06955029 = false;
         this.look(20.0F, 8.0F);
         this.t.waitTicks(20);
      });
      this.grab(() -> {}, p -> calm[0] = p);

      for (BlurStyle style : BlurStyle.values()) {
         this.t.steps.add(() -> {
            this.module.style.set(style);
            this.module.setEnabled(true);
            WorldBlur.clearForTest();
            this.begun = System.nanoTime();
         });
         this.grab(
            () -> !this.turning(250000000L),
            p -> {
               C_43718703 size = AetherisClient.hud().resolution(this.mc);
               int k = size.m_51467571();
               int x = (size.m_39119333() / 2 - 88) * k;
               int y = (size.m_16103615() - 19) * k;
               int same = 0;

               for (int v = 0; v < 16 * k; v++) {
                  for (int u = 0; u < 16 * k; u++) {
                     same += (calm[0].getRGB(x + u, y + v) ^ p.getRGB(x + u, y + v)) << 8 == 0 ? 1 : 0;
                  }
               }

               this.t
                  .check(
                     "Motion Blur, " + style + ": the HUD stays sharp (F1 off)",
                     WorldBlur.motions > 5L && same > 256 * k * k * 0.6,
                     same * 100 / (256 * k * k) + "% of the hotbar's item unchanged during a turn"
                  );
               this.keep(p, "uitest-blur-hud-" + style.name().toLowerCase(Locale.ROOT) + ".png");
            }
         );
      }

      this.t.steps.add(() -> {
         this.mc.f_58088711.f_06955029 = true;
         WorldBlur.clearForTest();
         this.begun = System.nanoTime();
      });
      this.t.steps.add(() -> this.turning(100000000L));
      this.t.steps.add(() -> this.t.check("Motion Blur: works with the HUD hidden (F1)", WorldBlur.motions > 0L, WorldBlur.motions + " passes"));
   }

   private void shaking() {
      for (boolean hit : new boolean[]{false, true}) {
         BufferedImage[] first = new BufferedImage[1];
         this.t.steps.add(() -> {
            this.module.style.set(BlurStyle.CAMERA);
            this.module.setEnabled(true);
            this.look(20.0F, 8.0F);
            this.mc.f_58088711.f_16743685 = true;
            WorldBlur.resetForTest();
            this.t.waitMillis(100L);
         });
         this.grab(() -> {}, p -> first[0] = p);
         this.t.steps.add(() -> this.begun = System.nanoTime());
         this.grab(
            () -> {
               long gone = System.nanoTime() - this.begun;
               C_57778754 player = this.mc.f_28396371;
               if (hit) {
                  player.f_08273840 = 10;
                  player.f_51635995 = 10 - (int)(gone / 50000000L);
                  player.f_13392142 = 0.0F;
               } else {
                  player.f_37851489 = player.f_47980428 = (float)(gone / 1.0E9 * 4.0);
                  player.f_03780072 = player.f_50213638 = 0.1F;
               }

               if (gone < 160000000L) {
                  this.t.again();
                  return false;
               } else {
                  return true;
               }
            },
            p -> {
               String what = hit ? "the tilt of a hit" : "the walk's bobbing";
               this.t
                  .check(
                     "Motion Blur: " + what + " alone blurs nothing",
                     worst(first[0], p) > 20 && WorldBlur.motions == 0L,
                     "the picture moved by a worst step of "
                        + worst(first[0], p)
                        + ", "
                        + WorldBlur.motions
                        + " passes, longest way "
                        + WorldBlur.longestWay
                        + " px"
                  );
               this.mc.f_28396371.f_51635995 = 0;
               this.mc.f_28396371.f_03780072 = this.mc.f_28396371.f_50213638 = 0.0F;
               this.mc.f_58088711.f_16743685 = this.bobbing;
            }
         );
      }
   }

   private void cuts() {
      C_87105418[] pig = new C_87105418[1];
      this.t.steps.add(() -> {
         pig[0] = new C_87105418(this.mc.f_26407825);
         pig[0].m_42239683(true);
         pig[0].m_12877971(this.mc.f_28396371.f_78826675 + 1.5, this.mc.f_28396371.f_31030949, this.mc.f_28396371.f_97691941 + 1.0, 200.0F, 0.0F);
         this.mc.f_26407825.m_34714727(-7300, pig[0]);
         this.t.waitTicks(20);
      });

      for (BlurStyle style : new BlurStyle[]{BlurStyle.CAMERA, BlurStyle.TRAIL}) {
         this.cut(style, "F5, from behind", () -> this.f5(1));
         this.cut(style, "F5, from the front", () -> this.f5(2));
         this.cut(style, "F5, back to the eyes", () -> this.f5(0));
         this.cut(style, "another entity's eyes", () -> this.mc.m_07664876(pig[0]));
         this.cut(style, "the own eyes again", () -> this.mc.m_07664876(this.mc.f_28396371));
         this.cut(style, "a smaller window", () -> this.t.changeResolution(this.width * 3 / 4, this.height * 3 / 4));
         this.cut(style, "the window's old size", () -> this.t.changeResolution(this.width, this.height));
      }

      this.t.steps.add(() -> this.mc.f_26407825.m_89704395(-7300));
   }

   private void f5(int view) {
      this.mc.f_58088711.f_33865429 = view;
      this.mc.f_48619021.m_75387701();
   }

   private void cut(BlurStyle style, String what, Runnable event) {
      BufferedImage[] first = new BufferedImage[1];
      this.t.steps.add(() -> {
         this.module.style.set(style);
         this.module.length.set(100.0);
         this.module.setEnabled(true);
         this.t.waitMillis(400L);
      });
      this.t.steps.add(() -> {
         WorldBlur.clearForTest();
         event.run();
      });
      this.grab(() -> {}, p -> first[0] = p);
      this.t.steps.add(() -> {
         this.module.setEnabled(false);
         this.t.waitFrames(5);
      });
      this.grab(
         () -> {},
         p -> {
            double changed = first[0].getWidth() == p.getWidth() && first[0].getHeight() == p.getHeight() ? different(first[0], p) : 1.0;
            if (changed >= 0.02) {
               String name = "uitest-blur-cut-" + style.name().toLowerCase(Locale.ROOT) + "-" + what.replaceAll("[^A-Za-z0-9]+", "-");
               this.keep(first[0], name + "-first.png");
               this.keep(p, name + "-final.png");
            }

            this.t
               .check(
                  "Motion Blur, " + style + ": " + what + " smears nothing",
                  changed < 0.02 && WorldBlur.longestWay < 1.0F,
                  String.format(Locale.ROOT, "%.2f%% of the first picture is not the final one, longest way %.1f px", changed * 100.0, WorldBlur.longestWay)
               );
            this.module.length.set(33.0);
         }
      );
   }

   private void screens() {
      this.t.steps.add(() -> {
         this.module.style.set(BlurStyle.CAMERA);
         this.module.setEnabled(true);
         this.mc.m_52715402(new C_85589673(this.mc.f_28396371));
         this.t.waitFrames(3);
      });
      this.t.steps.add(() -> {
         WorldBlur.clearForTest();
         this.begun = System.nanoTime();
      });
      this.t.steps.add(() -> this.turning(100000000L));
      this.t.steps.add(() -> {
         this.t.check("Motion Blur: off behind an open screen", WorldBlur.motions + WorldBlur.means == 0L, WorldBlur.motions + " passes");
         this.mc.m_52715402(null);
         this.t.waitTicks(4);
      });
      this.t.steps.add(() -> {
         WorldBlur.clearForTest();
         this.begun = System.nanoTime();
      });
      this.t.steps.add(() -> this.turning(100000000L));
      this.t.steps.add(() -> this.t.check("Motion Blur: on again after it", WorldBlur.motions > 0L, WorldBlur.motions + " passes"));
   }

   private void pack() {
      if (!Shaders.supported()) {
         AetherisClient.LOGGER.info("[uitest] no shader packs on this renderer: Motion Blur with a pack is left out");
      } else {
         String selected = Shaders.selected();

         for (boolean own : new boolean[]{true, false}) {
            String name = "uitest-motion-blur" + (own ? "-own" : "-none");
            this.t
               .steps
               .add(
                  () -> {
                     Path dir = Files.createDirectories(Shaders.folder().resolve(name).resolve("shaders"));
                     Files.writeString(
                        dir.resolve("final.vsh"),
                        "#version 120\nvarying vec2 uv;\nvoid main() {\n    gl_Position = ftransform();\n    uv = gl_MultiTexCoord0.xy;\n}\n"
                     );
                     Files.writeString(
                        dir.resolve("final.fsh"),
                        "#version 120\n"
                           + (own ? "" : "//")
                           + "#define MOTION_BLUR // Smears the picture\nuniform sampler2D colortex0;\nvarying vec2 uv;\nvoid main() {\n    vec3 c = texture2D(colortex0, uv).rgb;\n#ifdef MOTION_BLUR\n    c *= 0.9;\n#endif\n    gl_FragColor = vec4(c, 1.0);\n}\n"
                     );
                     Shaders.select(name);
                     this.deadline = System.nanoTime() + 60000000000L;
                  }
               );
            this.t.steps.add(() -> {
               if (!Shaders.active() && System.nanoTime() < this.deadline) {
                  this.t.again();
               }
            });
            this.t.steps.add(() -> {
               this.t.check("Motion Blur: the test pack " + name + " is on", Shaders.active(), Shaders.status + " " + Shaders.errors);
               this.module.style.set(BlurStyle.CAMERA);
               this.module.setEnabled(true);
               this.t.waitTicks(20);
            });
            this.t.steps.add(() -> {
               WorldBlur.clearForTest();
               this.begun = System.nanoTime();
            });
            this.t.steps.add(() -> this.turning(200000000L));
            this.grab(
               () -> {},
               p -> {
                  boolean runs = WorldBlur.motions > 5L;
                  this.t
                     .check(
                        "Motion Blur with a pack "
                           + (own ? "that blurs motion itself: paused, and the setting says so" : "without a motion blur: runs on the pack's picture"),
                        own ? WorldBlur.motions == 0L && this.module.style.getDescription().startsWith("Paused") : runs,
                        WorldBlur.motions + " passes, \"" + this.module.style.getDescription() + "\""
                     );
                  this.keep(p, "uitest-blur-" + name + ".png");
               }
            );
         }

         this.t.steps.add(() -> {
            Shaders.select(selected);

            for (String end : new String[]{"-own", "-none"}) {
               delete(Shaders.folder().resolve("uitest-motion-blur" + end));
               Files.deleteIfExists(Shaders.folder().resolve("uitest-motion-blur" + end + ".txt"));
            }

            this.t.waitTicks(40);
         });
      }
   }

   private void elsewhere() {
      for (BlurStyle style : new BlurStyle[]{BlurStyle.CAMERA, BlurStyle.TRAIL}) {
         for (int blocks : new int[]{3, 300}) {
            this.moved(style, "a teleport of " + blocks + " blocks", () -> this.mc.f_28396371.m_83442988("/tp @p ~" + blocks + " ~ ~"));
         }

         this.moved(style, "a death and a respawn", () -> this.mc.f_28396371.m_83442988("/kill"));
      }
   }

   private void moved(BlurStyle style, String what, Runnable event) {
      double[] from = new double[2];
      this.t.steps.add(() -> {
         this.module.style.set(style);
         this.module.length.set(100.0);
         this.module.setEnabled(true);
         this.t.waitTicks(20);
      });
      this.t.steps.add(() -> {
         WorldBlur.clearForTest();
         from[0] = this.mc.f_28396371.f_78826675;
         from[1] = this.mc.f_28396371.f_97691941;
         event.run();
         this.deadline = System.nanoTime() + 8000000000L;
      });
      this.t
         .steps
         .add(
            () -> {
               if (this.mc.f_70816363 instanceof C_72377497 && this.mc.f_28396371.f_74213954 > 5) {
                  this.mc.f_28396371.m_74340941();
                  this.mc.m_52715402(null);
               }

               boolean there = Math.hypot(this.mc.f_28396371.f_78826675 - from[0], this.mc.f_28396371.f_97691941 - from[1]) > 1.0
                  && this.mc.f_70816363 == null
                  && this.mc.f_28396371.m_48190713();
               if (!there && System.nanoTime() < this.deadline) {
                  this.t.again();
               } else {
                  this.t.check("Motion Blur, " + style + ": " + what + " takes place", there, "");
                  this.t.waitMillis(400L);
               }
            }
         );
      this.t
         .steps
         .add(
            () -> {
               this.t
                  .check(
                     "Motion Blur, " + style + ": " + what + " leaves no long smear",
                     WorldBlur.longestWay < this.mc.f_74192110 * 0.2F && (style == BlurStyle.CAMERA || WorldBlur.starts > 0L),
                     String.format(Locale.ROOT, "longest way %.1f px, the mean of frames began anew %d times", WorldBlur.longestWay, WorldBlur.starts)
                  );
               this.module.length.set(33.0);
               this.look(20.0F, 8.0F);
            }
         );
   }

   private void export() {
      RecordingSettings rs = this.core.modules.recording;
      this.t.steps.add(() -> {
         this.mc.f_58088711.f_03019041 = this.clouds;
         this.mc.f_58088711.f_06955029 = false;
         rs.resetSettings();
         rs.mode.set(RecordingSettings.Mode.MANUAL);

         for (Recording r : RecordingStore.list()) {
            this.recordings.add(r.dir);
         }

         Recorder.requestToggle();
         this.t.waitMillis(1000L);
      });
      this.t.steps.add(() -> this.begun = System.nanoTime());
      this.t.steps.add(() -> this.turning(3000000000L));
      this.t.steps.add(() -> {
         Recorder.requestToggle();
         this.deadline = System.nanoTime() + 20000000000L;
         this.t.waitMillis(500L);
      });
      this.t.steps.add(() -> this.hold(Recorder.isRecording() || Recorder.finishing()));
      this.t.steps.add(() -> {
         for (Recording r : RecordingStore.list()) {
            if (!this.recordings.contains(r.dir)) {
               this.recording = r;
            }
         }

         this.t.check("Motion Blur: there is a recording of a turn", this.recording != null, "error " + Recorder.lastError());
         this.t.tickAction = () -> {
            this.mc.f_26407825.m_99760164();
            this.mc.m_85741928(null);
            this.mc.m_52715402(new C_95462098());
         };
         this.t.waitTicks(20);
      });
      this.t.steps.add(() -> {
         Replay.openAsync(this.recording, p -> {}, err -> {
            this.openError = err;
            this.opened = true;
            if (err == null) {
               this.mc.m_52715402(new ReplayScreen(new C_95462098()));
            }
         });
         this.deadline = System.nanoTime() + 30000000000L;
      });
      this.t.steps.add(() -> {
         ReplaySession s = Replay.session();
         this.hold(this.openError == null && (!this.opened || s == null || this.mc.f_26407825 == null || s.catchingUp()));
      });
      this.t.steps.add(() -> {
         this.module.style.set(BlurStyle.CAMERA);
         this.module.setEnabled(true);
         rs.frameRate.set(RecordingSettings.FrameRate.FPS60);
         ReplaySession s = Replay.session();
         String err = s == null ? "no replay: " + this.openError : s.startExport(1000000000L, 2000000000L);
         this.job = s == null ? null : s.export();
         this.t.check("Motion Blur: an export starts", err == null, String.valueOf(err));
         WorldBlur.clearForTest();
         this.deadline = System.nanoTime() + 120000000000L;
      });
      this.t.steps.add(() -> {
         if (this.job != null && this.job.active() && System.nanoTime() < this.deadline) {
            this.counted = WorldBlur.motions + WorldBlur.means;
            this.reached = this.job.frames();
            this.t.again();
         }
      });
      this.t.steps.add(() -> this.hold(this.job != null && this.job.state() == ExportJob.State.FINISHING));
      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  "Motion Blur: does nothing while a video is exported",
                  this.job != null && this.job.state() == ExportJob.State.DONE && this.counted == 0L,
                  this.counted + " passes in " + (this.job == null ? 0 : this.job.frames()) + " frames, last seen at " + this.reached
               )
         );
      this.t.steps.add(() -> {
         Replay.close();
         this.mc.m_52715402(new C_95462098());
         this.module.resetSettings();
         this.t.waitMillis(500L);
      });
   }

   private void hold(boolean still) {
      if (still && System.nanoTime() < this.deadline) {
         this.t.again();
         this.t.waitMillis(100L);
      }
   }

   private void grab(MotionBlurChecks.Prepare first, Consumer<BufferedImage> then) {
      this.grab(() -> {
         first.run();
         return true;
      }, then);
   }

   private void grab(MotionBlurChecks.When when, Consumer<BufferedImage> then) {
      File file = new File(new File(this.mc.f_25803373, "screenshots"), "uitest-blur-tmp-" + this.pictures++ + ".png");
      this.t.steps.add(() -> {
         if (when.now()) {
            Files.deleteIfExists(file.toPath());
            this.t.shot(file.getName());
            this.deadline = System.nanoTime() + 10000000000L;
         }
      });
      this.t.steps.add(() -> {
         BufferedImage image = null;
         if (!ArcFrame.screenshotBusy()) {
            try {
               image = file.isFile() ? ImageIO.read(file) : null;
            } catch (RuntimeException | IOException var5) {
            }
         }

         if (image == null) {
            if (System.nanoTime() < this.deadline) {
               this.t.again();
               this.t.waitMillis(3L);
            } else {
               throw new IOException("no picture " + file.getName());
            }
         } else {
            Files.deleteIfExists(file.toPath());
            then.accept(image);
         }
      });
   }

   private void keep(BufferedImage image, String name) {
      try {
         ImageIO.write(image, "png", new File(new File(this.mc.f_25803373, "screenshots"), name));
      } catch (IOException var4) {
         AetherisClient.LOGGER.warn("[uitest] {} not written: {}", name, var4.toString());
      }
   }

   private static void delete(Path folder) throws IOException {
      if (Files.isDirectory(folder)) {
         List<Path> all;
         try (Stream<Path> found = Files.walk(folder)) {
            all = found.sorted(Comparator.reverseOrder()).toList();
         }

         for (Path p : all) {
            Files.delete(p);
         }
      }
   }

   private static int[] rgb(BufferedImage image) {
      return image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
   }

   private static int worst(BufferedImage a, BufferedImage b) {
      if (a != null && b != null && a.getWidth() == b.getWidth() && a.getHeight() == b.getHeight()) {
         int[] p = rgb(a);
         int[] q = rgb(b);
         int worst = 0;

         for (int i = 0; i < p.length; i++) {
            for (int s = 0; s < 24; s += 8) {
               worst = Math.max(worst, Math.abs((p[i] >> s & 0xFF) - (q[i] >> s & 0xFF)));
            }
         }

         return worst;
      } else {
         return 256;
      }
   }

   private static double different(BufferedImage a, BufferedImage b) {
      int[] p = rgb(a);
      int[] q = rgb(b);
      int n = 0;

      for (int i = 0; i < p.length; i++) {
         for (int s = 0; s < 24; s += 8) {
            if (Math.abs((p[i] >> s & 0xFF) - (q[i] >> s & 0xFF)) > 24) {
               n++;
               break;
            }
         }
      }

      return (double)n / p.length;
   }

   private static double shown(double linear) {
      return 255.0 * (linear <= 0.0031308 ? linear * 12.92 : 1.055 * Math.pow(linear, 0.4166666666666667) - 0.055);
   }

   private void add(BufferedImage image, double weight) {
      int[] p = rgb(image);
      if (this.light == null) {
         this.light = new double[p.length * 3];
      }

      for (int i = 0; i < p.length; i++) {
         for (int c = 0; c < 3; c++) {
            this.light[i * 3 + c] = this.light[i * 3 + c] + LINEAR[p[i] >> 16 - 8 * c & 0xFF] * weight;
         }
      }

      this.weights += weight;
   }

   private BufferedImage mean() {
      BufferedImage image = new BufferedImage(this.blurred.getWidth(), this.blurred.getHeight(), 1);
      int[] p = new int[this.light.length / 3];

      for (int i = 0; i < p.length; i++) {
         for (int c = 0; c < 3; c++) {
            p[i] |= (int)Math.round(shown(this.light[i * 3 + c] / this.weights)) << 16 - 8 * c;
         }
      }

      image.setRGB(0, 0, image.getWidth(), image.getHeight(), p, 0, image.getWidth());
      return image;
   }

   private static double psnr(BufferedImage image, double[] light, double weights) {
      int[] p = rgb(image);
      int w = image.getWidth();
      int h = image.getHeight();
      int edge = w / 16;
      double sum = 0.0;
      long n = 0L;

      for (int y = edge; y < h - edge; y++) {
         for (int x = edge; x < w - edge; x++) {
            int i = y * w + x;

            for (int c = 0; c < 3; c++) {
               double d = (p[i] >> 16 - 8 * c & 0xFF) - shown(light[i * 3 + c] / weights);
               sum += d * d;
               n++;
            }
         }
      }

      return sum == 0.0 ? 99.0 : 10.0 * Math.log10(65025.0 / (sum / n));
   }

   static {
      for (int i = 0; i < 256; i++) {
         double v = i / 255.0;
         LINEAR[i] = v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
      }
   }

   private interface Prepare {
      void run() throws Exception;
   }

   private interface When {
      boolean now() throws Exception;
   }
}
