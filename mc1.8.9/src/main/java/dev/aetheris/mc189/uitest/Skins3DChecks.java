package dev.aetheris.mc189.uitest;

import com.mojang.authlib.GameProfile;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.PartModels;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.mixin.NetworkPlayerInfoAccessor;
import dev.aetheris.mc189.mixin.fixes.PlayerEntryAccessor;
import dev.aetheris.mc189.skin3d.SolidSkins;
import dev.aetheris.render.SkinPlates;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.IntBinaryOperator;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_24605386;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_63022874;
import net.minecraft.unmapped.C_68075090;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88812351;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_06007608.C_36868821;

final class Skins3DChecks extends PartChecks {
   private static final int CROWD = 24;
   private static final int COLUMNS = 6;
   private static final int BARE = 3;
   private final List<File> files = new ArrayList<>();
   private final List<C_54810664> crowd = new ArrayList<>();
   private C_22168528 whole;
   private C_22168528 patches;
   private C_22168528 most;
   private C_22168528 skinBefore;
   private BufferedImage flat;
   private int models;

   Skins3DChecks(UiTestController t) {
      super(t);
   }

   void build() {
      this.prepare(C_36868821.f_11202516);
      this.step(() -> {
         new Random(3L);
         this.whole = this.load("whole", (u, v) -> unused(u, v) ? 0 : 255);
         this.patches = this.load("patches", (u, v) -> (u / 3 * 7 + v / 3 * 5) % 4 == 0 ? 0 : 255);
         this.most = this.load("most", (u, v) -> (u + v) % 2 * 255);
         this.skinBefore = this.mc.f_28396371.m_68930603();
         this.wear(this.whole);
         Features.SKINS_3D.setEnabled(false);
         this.mc.f_58088711.f_33865429 = 2;
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = 25.0F;
         this.t.changeResolution(1280, 960);
         this.t.waitTicks(10);
      });
      this.step(() -> {
         this.models = PartModels.alive();
         this.mc.m_52715402(new C_85740840() {});
         this.t.waitTicks(4);
      });
      this.step(() -> this.t.postShotNamed("uitest-118-skin-whole-flat.png"));
      this.step(() -> {
         this.flat = this.t.postShotOrRetry();
         Features.SKINS_3D.setEnabled(true);
      });
      this.until("3D Skins: the own player has depth", () -> Features.SKINS_3D.count() == 1, () -> Features.SKINS_3D.count() + " players");
      this.step(() -> this.t.postShotNamed("uitest-118b-skin-whole-3d.png"));
      this.step(() -> {
         BufferedImage solid = this.t.postShotOrRetry();
         if (solid != null && this.flat != null) {
            int n = differ(this.flat, solid);
            this.t.check("3D Skins: a layer without holes looks as before", n <= 40, n + " pixels differ");
         }

         this.wear(this.patches);
      });
      this.until(
         "3D Skins: another skin", () -> Features.SKINS_3D.count() == 1 && SolidSkins.GAME.sizes().length == 2, () -> SolidSkins.GAME.sizes().length + " skins"
      );
      this.step(() -> this.t.postShotNamed("uitest-118c-skin-patches-3d.png"));
      this.step(() -> {
         BufferedImage solid = this.t.postShotOrRetry();
         if (solid != null && this.flat != null) {
            int out = outside(this.flat, solid);
            this.t.check("3D Skins: nothing is past the outline of the flat layer", out <= 10, out + " pixels");
         }

         Features.SKINS_3D.setEnabled(false);
      });
      this.until(
         "3D Skins: off, everything is freed",
         () -> SolidSkins.GAME.sizes().length == 0 && PartModels.alive() <= this.models,
         () -> PartModels.alive() + " models, before " + this.models
      );
      this.step(() -> this.t.shotAfter("uitest-118d-skin-patches-flat.png", 3));
      this.views();
      this.crowd();
      this.step(() -> {
         this.own().forEach(entry -> entry.aetheris$setSkin(this.skinBefore));
         this.mc.f_28396371.m_73397844(false);

         for (C_22168528 skin : new C_22168528[]{this.whole, this.patches, this.most}) {
            this.mc.m_65924382().m_85604610(skin);
         }

         this.files.forEach(File::delete);
      });
      this.restore();
   }

   private void views() {
      this.step(() -> {
         Features.SKINS_3D.setEnabled(true);
         this.mc.f_58088711.f_33865429 = 0;
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = 0.0F;
         this.mc.m_52715402(null);
         this.t.waitTicks(10);
      });
      this.step(() -> this.t.shotAfter("uitest-119-skin-arm.png", 3));
      this.step(() -> {
         Features.SKINS_3D.hand.set(false);
         this.t.waitTicks(2);
      });
      this.step(() -> this.t.shotAfter("uitest-119b-skin-arm-flat.png", 3));
      this.step(() -> {
         Features.SKINS_3D.hand.set(true);
         this.mc.m_52715402(new C_85589673(this.mc.f_28396371));
         this.t.waitTicks(6);
      });
      this.step(() -> this.t.shotAfter("uitest-119c-skin-inventory.png", 3));
      this.step(() -> {
         this.mc.m_52715402(null);
         this.server(p -> p.m_63240372(new C_30281404(C_26934808.f_78859641.f_00979005, 2000, 0)));
      });
      this.until(
         "3D Skins: a player that nobody sees keeps the game's drawing",
         () -> this.mc.f_28396371.m_69151229() && Features.SKINS_3D.count() == 0,
         () -> Features.SKINS_3D.count() + " players"
      );
      this.step(() -> this.server(p -> p.m_01917582()));
      this.until(
         "3D Skins: seen again, it has depth again",
         () -> !this.mc.f_28396371.m_69151229() && Features.SKINS_3D.count() == 1,
         () -> Features.SKINS_3D.count() + " players"
      );
   }

   private void crowd() {
      this.step(() -> {
         this.wear(this.most);

         for (int i = 0; i < 24; i++) {
            C_54810664 p = new C_54810664(this.mc.f_26407825, new GameProfile(this.mc.f_28396371.m_90846921(), "Player" + i));
            double x = this.mc.f_28396371.f_78826675 + (i % 6 - 2.5) * 1.2;
            p.m_03000503(x, this.mc.f_28396371.f_31030949, this.mc.f_28396371.f_97691941 + 4.0 + i / 6 * 1.5, 180.0F, 0.0F);
            p.m_79688606(180.0F);
            p.f_21972499 = 180.0F;
            p.m_68930603();
            p.m_82885919().m_52395024(10, (byte)(i == 3 ? C_88812351.f_22798232.m_23895741() : 127));
            this.mc.f_26407825.m_34714727(-7000 - i, p);
            this.crowd.add(p);
         }

         this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = 0.0F;
         this.t.waitTicks(10);
      });
      this.step(() -> this.t.shotAfter("uitest-120-skin-crowd.png", 3));
      this.step(
         () -> {
            int faces = SolidSkins.GAME.sizes().length == 0 ? 0 : Arrays.stream(SolidSkins.GAME.sizes()).max().orElse(0);
            int n = Features.SKINS_3D.count();
            this.t.check("3D Skins: the costly skin is within its limit", faces > 4000 && faces <= SkinPlates.most(false), faces + " faces");
            this.t
               .check(
                  "3D Skins: a crowd stays within the budget",
                  n > 0 && n * faces <= 65536 && (n == 24 || (n + 1) * faces > 16384),
                  n + " players with " + faces + " faces"
               );
            this.t
               .check(
                  "3D Skins: nothing is made for a player without outer parts",
                  !Features.SKINS_3D.has(this.crowd.get(3)) && this.crowd.stream().anyMatch(Features.SKINS_3D::has),
                  ""
               );
            AetherisClient.LOGGER.info("[uitest] 3D Skins: {} of {} players with {} faces each", n, 25, faces);

            for (C_54810664 p : this.crowd) {
               p.f_97691941 = p.f_88346412 = p.f_84066837 = this.mc.f_28396371.f_97691941 + 40.0;
               p.m_70517412(p.f_78826675, p.f_31030949, p.f_97691941);
            }

            this.t.waitTicks(3);
         }
      );
      this.step(() -> {
         this.t.check("3D Skins: far players stay flat", Features.SKINS_3D.count() == 1, Features.SKINS_3D.count() + " players");
         this.crowd.forEach(this.mc.f_26407825::m_28736857);
         this.crowd.clear();
      });
   }

   private List<NetworkPlayerInfoAccessor> own() {
      C_97147141 kept = ((PlayerEntryAccessor)this.mc.f_28396371).aetheris$entry();
      C_97147141 listed = this.mc.m_55181026().m_00890679(this.mc.f_28396371.m_90846921());
      return Stream.of(kept, listed).filter(Objects::nonNull).distinct().map(NetworkPlayerInfoAccessor.class::cast).toList();
   }

   private void wear(C_22168528 skin) {
      for (NetworkPlayerInfoAccessor entry : this.own()) {
         entry.aetheris$setSkin(skin);
         entry.aetheris$setSkinType("default");
         entry.aetheris$setTexturesLoaded(true);
      }
   }

   private C_22168528 load(String name, IntBinaryOperator alpha) {
      BufferedImage image = new BufferedImage(64, 64, 2);

      for (int v = 0; v < 64; v++) {
         for (int u = 0; u < 64; u++) {
            boolean outer = v < 16 && u >= 32 || v >= 32 && v < 48 || v >= 48 && (u < 16 || u >= 48);
            int shade = 40 * ((u ^ v) & 1);
            image.setRGB(u, v, outer ? alpha.applyAsInt(u, v) << 24 | 12599328 + shade : -13606752 + (shade << 8));
         }
      }

      File file = new File(this.mc.f_25803373, "aetheris-uitest-" + name + ".png");

      try {
         ImageIO.write(image, "png", file);
      } catch (IOException var8) {
         throw new IllegalStateException(var8);
      }

      this.files.add(file);
      C_22168528 location = new C_22168528("skins/aetheris-uitest-" + name);
      this.mc.m_65924382().m_33729172(location, new C_63022874(file, "", C_24605386.m_30771077(), new C_68075090()));
      return location;
   }

   private static boolean unused(int u, int v) {
      if (v < 16) {
         return u < 40 && v < 8;
      } else {
         int from = v < 48 ? (u < 16 ? 0 : (u < 40 ? 16 : 40)) : (u < 16 ? 0 : 48);
         return v % 16 < 4 && u - from < 4;
      }
   }

   private static boolean far(int a, int b) {
      return Math.abs((a >> 16 & 0xFF) - (b >> 16 & 0xFF)) + Math.abs((a >> 8 & 0xFF) - (b >> 8 & 0xFF)) + Math.abs((a & 0xFF) - (b & 0xFF)) > 24;
   }

   private static int differ(BufferedImage a, BufferedImage b) {
      int n = 0;

      for (int y = 0; y < a.getHeight(); y++) {
         for (int x = 0; x < a.getWidth(); x++) {
            n += far(a.getRGB(x, y), b.getRGB(x, y)) ? 1 : 0;
         }
      }

      return n;
   }

   private static int outside(BufferedImage a, BufferedImage b) {
      int n = 0;

      for (int y = 0; y < a.getHeight(); y++) {
         for (int x = 0; x < a.getWidth(); x++) {
            n += reddish(b.getRGB(x, y)) && !reddish(a.getRGB(x, y)) ? 1 : 0;
         }
      }

      return n;
   }

   private static boolean reddish(int rgb) {
      return (rgb >> 16 & 0xFF) > 2 * (rgb & 0xFF) && (rgb >> 16 & 0xFF) > 30;
   }
}
