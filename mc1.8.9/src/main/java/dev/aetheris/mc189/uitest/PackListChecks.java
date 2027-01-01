package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.mixin.ResourcePackEntryAccessor;
import dev.aetheris.mc189.perf.packs.PackList;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_02398648;
import net.minecraft.unmapped.C_02398648.C_53553981;

final class PackListChecks {
   private static final int PACKS = 160;
   private static final int[] SIZES = new int[]{64, 128, 256, 512, 1024};
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private Path folder;
   private final String[][] seen = new String[2][];
   private final double[][] ms = new double[2][3];

   PackListChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      if (!PackList.ON) {
         this.t.steps.add(() -> this.t.check("Resource pack list: switched off", !PackList.on(), ""));
      } else {
         this.t.steps.add(() -> {
            this.folder = Files.createTempDirectory("aetheris-uitest-packs");

            for (int i = 0; i < 160; i++) {
               pack(this.folder.resolve(String.format("pack %03d.zip", i)), i);
            }

            Files.write(this.folder.resolve("not a pack.zip"), new byte[]{1, 2, 3});
            Path unpacked = Files.createDirectories(this.folder.resolve("unpacked"));
            Files.writeString(unpacked.resolve("pack.mcmeta"), about(7));
         });
         this.t.steps.add(() -> this.list(0));

         for (int way : new int[]{0, 1}) {
            this.t.steps.add(() -> this.list(way));
         }

         this.t
            .steps
            .add(
               () -> {
                  PackList.pair(true);
                  boolean same = String.join("\n", this.seen[0]).equals(String.join("\n", this.seen[1]));
                  AetherisClient.LOGGER
                     .info(
                        "[uitest] {} resource packs, the game's way and packlist: first list {} and {} ms, the same folder again {} and {} ms, one more and one less {} and {} ms",
                        161,
                        this.ms[0][0],
                        this.ms[1][0],
                        this.ms[0][1],
                        this.ms[1][1],
                        this.ms[0][2],
                        this.ms[1][2]
                     );
                  this.t
                     .check(
                        "Resource pack list: the same packs, descriptions and formats in the same order",
                        same && this.seen[0].length == 483,
                        this.seen[0].length + " and " + this.seen[1].length + " lines, first difference " + this.difference()
                     );

                  for (File f : this.folder.resolve("unpacked").toFile().listFiles()) {
                     Files.delete(f.toPath());
                  }

                  for (File f : this.folder.toFile().listFiles()) {
                     Files.delete(f.toPath());
                  }

                  Files.delete(this.folder);
               }
            );
      }
   }

   private String difference() {
      for (int i = 0; i < Math.min(this.seen[0].length, this.seen[1].length); i++) {
         if (!this.seen[0][i].equals(this.seen[1][i])) {
            return this.seen[0][i] + " and " + this.seen[1][i];
         }
      }

      return "none";
   }

   private void list(int way) throws IOException {
      PackList.pair(way == 1);
      C_02398648 game = this.mc.m_21067396();
      List<String> chosen = this.mc.f_58088711.f_07752680;
      this.mc.f_58088711.f_07752680 = new ArrayList<>(Collections.singletonList("pack 003.zip"));
      List<String> all = new ArrayList<>();

      try {
         long at = System.nanoTime();
         C_02398648 packs = new C_02398648(this.folder.toFile(), this.folder.resolve("server").toFile(), game.f_03305748, game.f_97268967, this.mc.f_58088711);
         this.ms[way][0] = since(at);
         all.addAll(names(packs));
         at = System.nanoTime();
         packs.m_62580839();
         this.ms[way][1] = since(at);
         all.addAll(names(packs));
         Path moved = this.folder.resolve("pack 005.zip");
         Path to = this.folder.resolve("zzz.zip");
         Files.move(moved, to);
         at = System.nanoTime();
         packs.m_62580839();
         this.ms[way][2] = since(at);
         all.addAll(names(packs));
         Files.move(to, moved);
         if (way == 1) {
            this.icons(packs);
         }
      } finally {
         this.mc.f_58088711.f_07752680 = chosen;
      }

      this.seen[way] = all.toArray(new String[0]);
   }

   private void icons(C_02398648 packs) {
      StringBuilder sizes = new StringBuilder();
      boolean good = true;

      for (int i = 0; i < SIZES.length; i++) {
         C_53553981 e = packs.m_08797075().get(i + 10);
         int wide = ((ResourcePackEntryAccessor)e).aetheris$getIconImage().getWidth();
         int number = Integer.parseInt(e.m_46157105().substring(5, 8));
         sizes.append(' ').append(SIZES[number % SIZES.length]).append(" as ").append(wide);
         good &= wide == Math.min(256, SIZES[number % SIZES.length]);
      }

      this.t.check("Resource pack list: large icons are kept smaller, the others as they are", good, "icons" + sizes);
   }

   private static double since(long at) {
      return (System.nanoTime() - at) / 10000L / 100.0;
   }

   private static List<String> names(C_02398648 packs) {
      List<String> out = new ArrayList<>();

      for (C_53553981 e : packs.m_08797075()) {
         out.add(e.m_46157105() + " | " + e.m_29195402() + " | " + e.m_91401341() + (packs.m_23972443().contains(e) ? " | chosen" : ""));
      }

      return out;
   }

   private static String about(int i) {
      return "{\"pack\":{\"pack_format\":" + (1 + i % 3) + ",\"description\":\"§aNumber " + i + "\"}}";
   }

   private static void pack(Path file, int i) throws IOException {
      int size = SIZES[i % SIZES.length];
      BufferedImage icon = new BufferedImage(size, size, 2);
      int[] row = new int[size];

      for (int y = 0; y < size; y++) {
         for (int x = 0; x < size; x++) {
            row[x] = 0xFF000000 | (x * 31 ^ y * 17 ^ i * 7919) * 40503 & 16316664;
         }

         icon.setRGB(0, y, size, 1, row, 0, size);
      }

      try (
         OutputStream out = Files.newOutputStream(file);
         ZipOutputStream zip = new ZipOutputStream(out);
      ) {
         zip.putNextEntry(new ZipEntry("pack.mcmeta"));
         zip.write(about(i).getBytes(StandardCharsets.UTF_8));
         zip.putNextEntry(new ZipEntry("pack.png"));
         ImageIO.write(icon, "png", zip);

         for (int k = 0; k < 1500; k++) {
            zip.putNextEntry(new ZipEntry("assets/minecraft/textures/blocks/made_up_" + k + ".png"));
         }
      }
   }
}
