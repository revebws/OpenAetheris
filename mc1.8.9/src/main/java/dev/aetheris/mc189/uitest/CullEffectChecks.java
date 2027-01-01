package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.perf.cull.CullFlag;
import dev.aetheris.mc189.perf.cull.EntityCuller;
import dev.aetheris.mc189.shaders.Shaders;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_21461336;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_70668269;
import net.minecraft.unmapped.C_78879162;
import net.minecraft.unmapped.C_87105418;

final class CullEffectChecks {
   private static final String[] SHOTS = new String[]{"culled", "all", "gone"};
   private static final int GUARDIAN_TARGET = 17;
   private static final long MORNING = 1000L;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final Map<C_32594356, C_15815210> before = new LinkedHashMap<>();
   private final C_21461336[] mobs = new C_21461336[3];
   private final BufferedImage[] images = new BufferedImage[3];
   private C_32594356 feet;
   private C_32594356 chest;
   private float yaw;
   private float pitch;
   private int clouds;
   private long time;
   private String daylight;
   private String spawning;
   private long deadline;
   private boolean hidden;
   private String[] packs;
   private int pack;
   private boolean noShadow;

   CullEffectChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.t.steps.add(() -> {
         this.mc.m_52715402(null);
         this.mc.f_58088711.f_06955029 = true;
         this.clouds = this.mc.f_58088711.f_03019041;
         this.mc.f_58088711.f_03019041 = 0;
         this.yaw = this.mc.f_28396371.f_80130373;
         this.pitch = this.mc.f_28396371.f_03549461;
         this.look(0.0F, 0.0F);
         C_70668269 world = this.mc.m_37046522().f_58488472[0];
         this.time = world.m_08839739();
         this.daylight = world.m_18124683().m_05177213("doDaylightCycle");
         world.m_18124683().m_96008584("doDaylightCycle", "false");
         world.m_44107872(1000L);
         this.spawning = world.m_18124683().m_05177213("doMobSpawning");
         world.m_18124683().m_96008584("doMobSpawning", "false");
         this.mc.m_37046522().m_78135006(() -> {
            for (C_42232651 e : new ArrayList<>(world.f_97717459)) {
               if (!(e instanceof C_40996800)) {
                  e.m_96197347();
               }
            }
         });
         this.feet = new C_32594356(this.mc.f_28396371.f_78826675, this.mc.f_28396371.f_31030949 + 0.5, this.mc.f_28396371.f_97691941);

         for (int y = 0; y < 5; y++) {
            for (int x = -1; x <= 3; x++) {
               this.put(this.feet.m_78204897(x, y, 5), C_53524147.f_55862445.m_52891069());
            }

            for (int z = 5; z <= 14; z++) {
               this.put(this.feet.m_78204897(-7, y, z), C_53524147.f_62043790.m_52891069());
            }
         }

         this.mobs[0] = this.add(new C_78879162(this.mc.f_26407825), -1.0, 7.5);
         this.mobs[1] = this.add(new C_87105418(this.mc.f_26407825), -5.0, 8.0);
         this.mobs[2] = this.add(new C_87105418(this.mc.f_26407825), 1.0, 9.0);
         this.mobs[0].m_82885919().m_52395024(17, this.mobs[1].m_27036738());
         this.t.waitTicks(100);
      });
      this.pictures("beam", () -> this.hidden = ((CullFlag)this.mobs[2]).aetheris$isOccluded(), () -> this.mobs[0].m_82885919().m_52395024(17, 0));
      this.t.steps.add(() -> {
         this.compare("a guardian behind a wall keeps its beam", 200, "");

         for (C_21461336 mob : this.mobs) {
            this.mc.f_26407825.m_89704395(mob.m_27036738());
         }
      });
      this.packs = packs();
      if (this.packs.length == 0) {
         this.t
            .skipped(
               "a chest behind a wall keeps its shadow",
               Shaders.supported() ? "no shader pack in the shaderpacks folder" : "shader packs need the DirectX 11 renderer"
            );
      } else {
         this.shadow();
      }

      this.t.steps.add(() -> {
         this.noShadow = false;
         this.before.forEach(this.mc.f_26407825::m_19433688);
         this.before.clear();
         this.mc.f_58088711.f_06955029 = false;
         this.mc.f_58088711.f_03019041 = this.clouds;
         C_70668269 world = this.mc.m_37046522().f_58488472[0];
         world.m_18124683().m_96008584("doDaylightCycle", this.daylight);
         world.m_18124683().m_96008584("doMobSpawning", this.spawning);
         world.m_44107872(this.time);
         this.look(this.yaw, this.pitch);
         this.t.waitTicks(10);
      });
   }

   private void shadow() {
      String selected = Shaders.selected();
      this.t.steps.add(() -> {
         for (int y = 0; y < 4; y++) {
            this.put(this.feet.m_78204897(0, y, 9), C_53524147.f_55862445.m_52891069());
         }

         this.chest = this.feet.m_78204897(0, 4, 9);
         this.put(this.chest, C_53524147.f_00206270.m_52891069());
         this.pack = 0;
         Shaders.select("");
      });
      this.t
         .steps
         .add(
            () -> {
               if (Shaders.selected().isEmpty()) {
                  if (!Shaders.active()) {
                     Shaders.select(this.packs[this.pack]);
                     this.deadline = System.nanoTime() + 60000000000L;
                  }

                  this.t.again();
               } else if (!Shaders.active()) {
                  if (System.nanoTime() < this.deadline) {
                     this.t.again();
                  }
               } else if (!Shaders.blockEntityShadows()) {
                  Shaders.select("");
                  if (++this.pack < this.packs.length) {
                     this.t.again();
                  } else {
                     this.noShadow = true;
                     this.t
                        .skipped(
                           "a chest behind a wall keeps its shadow", "none of the " + this.packs.length + " shader packs here draws a chest into a shadow map"
                        );
                  }
               }
            }
         );
      this.t
         .steps
         .add(
            () -> {
               if (!this.noShadow) {
                  this.t
                     .check(
                        "the shader pack for the shadow picture is on",
                        Shaders.active(),
                        this.packs[this.pack]
                           + ", "
                           + (this.pack + 1)
                           + " of "
                           + this.packs.length
                           + ", "
                           + Shaders.errors.size()
                           + " errors "
                           + Shaders.status
                     );
                  Shaders.benchFreezeTime(true);
                  this.t.waitTicks(100);
               }
            }
         );
      this.pictures(
         "shadow",
         () -> this.hidden = ((CullFlag)this.mc.f_26407825.m_40611090(this.chest)).aetheris$isOccluded(),
         () -> this.mc.f_26407825.m_31139476(this.chest)
      );
      this.t.steps.add(() -> {
         if (!this.noShadow) {
            this.compare("a chest behind a wall keeps its shadow", 200, "; the first pack that draws chests into a shadow map: " + this.packs[this.pack]);
         }

         Shaders.benchFreezeTime(false);
         Shaders.select(selected);
         this.t.waitTicks(40);
      });
   }

   private void pictures(String name, Runnable look, Runnable remove) {
      for (int k = 0; k < 3; k++) {
         int shot = k;
         File file = new File(new File(this.mc.f_25803373, "screenshots"), "uitest-hidden-" + name + "-" + SHOTS[shot] + ".png");
         this.t.steps.add(() -> {
            if (!this.noShadow) {
               EntityCuller.abOff = shot == 1;
               if (shot == 2) {
                  remove.run();
               }

               this.t.waitTicks(40);
            }
         });
         this.t.steps.add(() -> {
            if (!this.noShadow) {
               if (shot == 0) {
                  look.run();
               }

               this.images[shot] = null;

               try {
                  Files.deleteIfExists(file.toPath());
               } catch (IOException var5x) {
               }

               this.t.shotAfter(file.getName(), 3);
               this.deadline = System.nanoTime() + 5000000000L;
            }
         });
         this.t.steps.add(() -> {
            if (!this.noShadow) {
               try {
                  this.images[shot] = file.isFile() ? ImageIO.read(file) : null;
               } catch (IOException var4x) {
               }

               if (this.images[shot] == null && System.nanoTime() < this.deadline) {
                  this.t.again();
               }
            }
         });
      }
   }

   private void compare(String name, int least, String note) {
      int all = different(this.images[1], this.images[2]);
      int culled = different(this.images[0], this.images[2]);
      this.t
         .check(
            name,
            this.hidden && all >= least && culled >= all * 0.7 && culled <= all * 1.4,
            culled + " pixels of it with the culling, " + all + " without; behind the wall: " + this.hidden + note
         );
   }

   private static int different(BufferedImage a, BufferedImage b) {
      if (a != null && b != null && a.getWidth() == b.getWidth() && a.getHeight() == b.getHeight()) {
         int n = 0;

         for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
               int p = a.getRGB(x, y);
               int q = b.getRGB(x, y);
               if (Math.abs((p >> 16 & 0xFF) - (q >> 16 & 0xFF)) > 24
                  || Math.abs((p >> 8 & 0xFF) - (q >> 8 & 0xFF)) > 24
                  || Math.abs((p & 0xFF) - (q & 0xFF)) > 24) {
                  n++;
               }
            }
         }

         return n;
      } else {
         return -1;
      }
   }

   private static String[] packs() {
      String[] names = Shaders.supported() ? Shaders.folder().toFile().list((folder, name) -> !name.endsWith(".txt")) : null;
      if (names == null) {
         return new String[0];
      } else {
         Arrays.sort((Object[])names);
         return names;
      }
   }

   private C_21461336 add(C_21461336 mob, double x, double z) {
      mob.m_42239683(true);
      mob.m_12877971(this.feet.m_32364273() + 0.5 + x, this.feet.m_62825721(), this.feet.m_23514936() + 0.5 + z, 180.0F, 0.0F);
      this.mc.f_26407825.m_34714727(-7200 - (int)(z * 2.0), mob);
      return mob;
   }

   private void put(C_32594356 pos, C_15815210 state) {
      this.before.putIfAbsent(pos, this.mc.f_26407825.m_77852500(pos));
      this.mc.f_26407825.m_19433688(pos, state);
   }

   private void look(float toYaw, float toPitch) {
      this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = toYaw;
      this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = toPitch;
   }
}
