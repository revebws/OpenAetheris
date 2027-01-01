package dev.aetheris.mc189.uitest;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.RecordingSettings;
import dev.aetheris.mc189.gui.LookScreen;
import dev.aetheris.mc189.gui.ReplayScreen;
import dev.aetheris.mc189.gui.ScaledScreen;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplaySession;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.replay.LookChoice;
import dev.aetheris.replay.PackStore;
import dev.aetheris.replay.Recording;
import java.awt.image.BufferedImage;
import java.io.Closeable;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_02398648;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_67935091;
import net.minecraft.unmapped.C_81137139;
import net.minecraft.unmapped.C_02398648.C_53553981;

final class LookChecks {
   private static final long SECOND = 1000000000L;
   private static final String OWN = "aetheris uitest look.zip";
   private static final String LONG = "§c§lAetheris uitest§r §9a pack with a long name§a and colors that does not fit§e into its line.zip";
   private static final String BROKEN = "aetheris uitest broken.zip";
   private static final String WORN = "aetheris uitest worn.zip";
   private static final String GONE = "aetheris uitest gone.zip";
   private static final String BROKEN_SHADERS = "aetheris uitest broken";
   private static final String SERVER_TEXT = "§6§lAetheris uitest§r §bserver pack§d with a long text§a and more colors than fit§f into one line of the list";
   private static final C_22168528 MARK = new C_22168528("aetheris_uitest/mark.txt");
   private static final C_22168528 WORN_MARK = new C_22168528("aetheris_uitest/worn.txt");
   private static int reloads;
   private static boolean counting;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final RecordingSettings rs = AetherisCore.get().modules.recording;
   private File own;
   private File server;
   private String sha1 = "";
   private long bareAt;
   private long withoutAt;
   private List<C_53553981> selected = List.of();
   private long withAt;
   private byte[] shaderFile;
   private String packLines;
   private String shader;
   private long deadline;
   private int reloadsBefore;
   private long stood;
   private long asked;
   private ExportJob job;
   private File stored;
   private File away;
   private long from;
   private int windowW;
   private int windowH;
   private int guiScale;

   LookChecks(UiTestController t) {
      this.t = t;
   }

   private void step(UiTestController.Step s) {
      this.t.steps.add(s);
   }

   private static void pack(File file, String mark, String text, int argb) throws IOException {
      BufferedImage widgets = new BufferedImage(256, 256, 2);
      int[] row = new int[256];
      Arrays.fill(row, argb);

      for (int y = 0; y < 256; y++) {
         widgets.setRGB(0, y, 256, 1, row, 0, 256);
      }

      try (ZipOutputStream z = new ZipOutputStream(new FileOutputStream(file))) {
         z.putNextEntry(new ZipEntry("pack.mcmeta"));
         z.write(("{\"pack\":{\"pack_format\":1,\"description\":\"" + text + "\"}}").getBytes(StandardCharsets.UTF_8));
         z.putNextEntry(new ZipEntry("assets/minecraft/aetheris_uitest/mark.txt"));
         z.write(mark.getBytes(StandardCharsets.UTF_8));
         z.putNextEntry(new ZipEntry("assets/minecraft/textures/gui/widgets.png"));
         ImageIO.write(widgets, "png", z);
         z.closeEntry();
      }
   }

   private String shown() {
      try {
         String var2;
         try (InputStream in = this.mc.m_11332062().m_47960211(MARK).m_96038928()) {
            var2 = new String(in.readAllBytes(), StandardCharsets.UTF_8);
         }

         return var2;
      } catch (IOException var6) {
         return "";
      }
   }

   private boolean worn() {
      try {
         boolean var2;
         try (InputStream in = this.mc.m_11332062().m_47960211(WORN_MARK).m_96038928()) {
            var2 = in.read() >= 0;
         }

         return var2;
      } catch (IOException var6) {
         return false;
      }
   }

   void loadServerPack() {
      this.step(() -> {
         this.bareAt = Recorder.recordedMillis() - 100L;
         C_02398648 repo = this.mc.m_21067396();
         File file = new File(repo.m_08141491(), "aetheris uitest worn.zip");

         try (ZipOutputStream z = new ZipOutputStream(new FileOutputStream(file))) {
            z.putNextEntry(new ZipEntry("pack.mcmeta"));
            z.write("{\"pack\":{\"pack_format\":1,\"description\":\"uitest worn\"}}".getBytes(StandardCharsets.UTF_8));
            z.putNextEntry(new ZipEntry("assets/minecraft/aetheris_uitest/worn.txt"));
            z.write(1);
            z.closeEntry();
         }

         repo.m_62580839();
         this.selected = new ArrayList<>(repo.m_23972443());
         ArrayList var8 = new ArrayList<>(this.selected);

         for (C_53553981 e : repo.m_08797075()) {
            if (e.m_46157105().equals("aetheris uitest worn.zip")) {
               var8.add(e);
            }
         }

         repo.m_59621098(var8);
         this.mc.m_16950819();
         this.t.check("Replay: the player's pack is on while recording", this.worn(), var8.size() + " packs");
         this.t.waitMillis(400L);
      });
      this.step(
         () -> {
            this.own = new File(this.mc.m_21067396().m_08141491(), "aetheris uitest look.zip");
            this.server = new File(this.mc.f_25803373, "uitest-server-pack.zip");
            pack(this.own, "own", "uitest own", -14663425);
            pack(
               new File(this.own.getParentFile(), "§c§lAetheris uitest§r §9a pack with a long name§a and colors that does not fit§e into its line.zip"),
               "long",
               "§6§lAetheris uitest§r §bserver pack§d with a long text§a and more colors than fit§f into one line of the list",
               -14630848
            );
            Files.write(new File(this.own.getParentFile(), "aetheris uitest broken.zip").toPath(), new byte[5000]);
            pack(this.server, "server", "§6§lAetheris uitest§r §bserver pack§d with a long text§a and more colors than fit§f into one line of the list", -57312);
            this.sha1 = PackStore.sha1(this.server.toPath());
            this.withoutAt = Recorder.recordedMillis() - 100L;
            this.mc.m_21067396().m_38583404(this.server);
            this.t.check("Replay: the test's server pack is loaded", this.shown().equals("server"), "'" + this.shown() + "'");
            this.t.waitMillis(400L);
         }
      );
      this.step(() -> this.withAt = Recorder.recordedMillis());
   }

   void takeServerPackOff(Supplier<List<Recording>> made) {
      this.step(() -> {
         this.deadline = System.nanoTime() + 20000000000L;
         this.t.waitMillis(100L);
      });
      this.step(
         () -> {
            if (PackStore.busy() && System.nanoTime() < this.deadline) {
               this.t.stepIndex--;
               this.t.waitMillis(50L);
            } else {
               for (Recording r : made.get()) {
                  File kept = r == null ? null : PackStore.beside(r.dir.getParentFile()).verified(this.sha1);
                  this.t
                     .check(
                        "Replay: the server's pack is kept for the " + (r == made.get().get(0) ? "recording" : "clip"),
                        kept != null && r.packs().equals(List.of(this.sha1)),
                        r == null ? "none" : r.packs() + ", " + kept
                     );
               }

               C_81137139 loaded = this.mc.m_21067396().m_62006757();
               this.mc.m_21067396().m_59621098(this.selected);
               this.mc.m_21067396().m_81003102();
               if (loaded instanceof Closeable) {
                  ((Closeable)loaded).close();
               }

               this.mc.m_16950819();
               this.t.check("Replay: the test's packs are off again", this.shown().isEmpty() && !this.worn(), "'" + this.shown() + "', " + this.worn());
            }
         }
      );
   }

   void beforeWatching() {
      this.step(() -> {
         if (!counting) {
            counting = true;
            ((C_67935091)this.mc.m_11332062()).m_53526000(manager -> reloads++);
         }

         this.mc.f_58088711.m_18664673();
         this.packLines = this.packLines();
         this.shaderFile = this.shaderFile();
         this.shader = Shaders.selected();
      });
   }

   private String packLines() throws IOException {
      StringBuilder b = new StringBuilder();

      for (String line : Files.readAllLines(new File(this.mc.f_25803373, "options.txt").toPath())) {
         if (line.toLowerCase(Locale.ROOT).contains("resourcepacks")) {
            b.append(line).append('\n');
         }
      }

      return b.toString();
   }

   private byte[] shaderFile() throws IOException {
      File f = new File(this.mc.f_25803373, "optionsshaders.txt");
      return f.isFile() ? Files.readAllBytes(f.toPath()) : new byte[0];
   }

   private void ready(UiTestController.Step check) {
      this.step(() -> {
         this.deadline = System.nanoTime() + 30000000000L;
         this.t.waitMillis(50L);
      });
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null && (!s.packsReady() || s.catchingUp()) && System.nanoTime() < this.deadline) {
            this.t.stepIndex--;
            this.t.waitMillis(20L);
         } else {
            if (s != null) {
               check.run();
            }
         }
      });
   }

   private void seek(LongSupplier millis) {
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            s.post(() -> {
               s.setPlaying(false);
               s.seek(millis.getAsLong() * 1000000L);
            });
         }

         this.t.waitMillis(100L);
      });
   }

   private void openLook() {
      this.step(() -> {
         this.reloadsBefore = reloads;
         this.press(25);
         this.t.waitMillis(300L);
      });
   }

   private void press(int key) {
      if (this.mc.f_70816363 instanceof ReplayScreen) {
         ((ReplayScreen)this.mc.f_70816363).testKey(key);
      }
   }

   private LookScreen screen() {
      return this.mc.f_70816363 instanceof LookScreen ? (LookScreen)this.mc.f_70816363 : null;
   }

   void watch(String shaderPack) {
      this.seek(() -> this.withAt + 100L);
      this.ready(() -> this.t.check("Replay: the server's pack is on after it was loaded", this.shown().equals("server"), "'" + this.shown() + "'"));
      this.seek(() -> this.withoutAt);
      this.ready(
         () -> this.t
            .check(
               "Replay: the server's pack is off before it was loaded, and the player's of that time is on",
               this.shown().isEmpty() && this.worn(),
               "'" + this.shown() + "', " + this.worn()
            )
      );
      this.seek(() -> this.bareAt);
      this.ready(
         () -> this.t.check("Replay: before the player put it on it is off", this.shown().isEmpty() && !this.worn(), "'" + this.shown() + "', " + this.worn())
      );
      this.seek(() -> this.withAt + 100L);
      this.ready(() -> Replay.session().post(() -> Replay.session().setPlaying(true)));
      this.openLook();
      this.step(() -> this.t.shotAfter("uitest-look-recorded.png", 3));
      this.step(
         () -> {
            LookScreen l = this.screen();
            ReplaySession s = Replay.session();
            if (l != null && s != null) {
               this.stood = s.position();
               List<LookChoice.Item> items = l.testItems();
               this.t
                  .check(
                     "Replay: Packs and shaders lists the server's pack, on, and the player's own, and the replay stands",
                     !s.playing()
                        && items.contains(new LookChoice.Item(LookChoice.Kind.SERVER, this.sha1, true))
                        && items.contains(new LookChoice.Item(LookChoice.Kind.OWN, "aetheris uitest look.zip", false)),
                     "playing " + s.playing() + ", " + items
                  );
               this.t
                  .check(
                     "Replay: the pack the player had on then is on in the list",
                     items.contains(new LookChoice.Item(LookChoice.Kind.OWN, "aetheris uitest worn.zip", true)),
                     items.toString()
                  );
               l.testClick("aetheris uitest worn.zip", "switch");
               l.testClick("aetheris uitest look.zip", "switch");
               l.testClick(this.sha1, "switch");
               this.t
                  .check(
                     "Replay: a pack that is switched on goes on top, and nothing is loaded yet",
                     reloads == this.reloadsBefore && l.testItems().get(0).id().equals("aetheris uitest look.zip"),
                     reloads - this.reloadsBefore + " reloads, " + l.testItems()
                  );
               this.t.waitMillis(200L);
            } else {
               this.t.check("Replay: Packs and shaders opens", false, String.valueOf(this.mc.f_70816363));
            }
         }
      );
      this.step(() -> {
         this.asked = System.nanoTime();
         if (this.screen() != null) {
            this.screen().testButton("Done");
         }
      });
      this.ready(
         () -> {
            ReplaySession s = Replay.session();
            long took = System.nanoTime() - this.asked;
            this.t
               .check(
                  "Replay: other packs are loaded in one go, and the replay goes on from where it stood",
                  this.shown().equals("own") && reloads == this.reloadsBefore + 1 && s.playing() && s.position() - this.stood < Math.max(100000000L, took / 2L),
                  String.format(
                     Locale.ROOT,
                     "'%s', %d reloads in %d ms, the replay went on %d ms, playing %s",
                     this.shown(),
                     reloads - this.reloadsBefore,
                     took / 1000000L,
                     (s.position() - this.stood) / 1000000L,
                     s.playing()
                  )
               );
            this.t.check("Replay: the choice is beside the recording, in a line", s.look().line().equals("Custom: 1 pack"), s.look().line());
         }
      );
      this.seek(() -> this.withoutAt);
      this.ready(
         () -> this.t
            .check(
               "Replay: the player's own pack is on in the whole recording, without another reload",
               this.shown().equals("own") && reloads == this.reloadsBefore + 1,
               "'" + this.shown() + "', " + (reloads - this.reloadsBefore)
            )
      );
      this.openLook();
      this.step(() -> {
         LookScreen l = this.screen();
         if (l != null) {
            l.testClick("aetheris uitest look.zip", "switch");
            l.testClick(this.sha1, "switch");
            l.testClick(this.sha1, "when");
            this.t.waitMillis(100L);
         }
      });
      this.step(() -> this.t.shotAfter("uitest-look-custom.png", 3));
      this.step(() -> {
         if (this.screen() != null) {
            this.screen().testButton("Done");
         }
      });
      this.ready(() -> this.t.check("Replay: a server's pack can be on in the whole recording", this.shown().equals("server"), "'" + this.shown() + "'"));
      this.step(() -> {
         this.press(18);
         this.t.waitMillis(300L);
      });
      this.step(() -> this.t.shotAfter("uitest-look-export.png", 3));
      this.step(() -> {
         this.press(1);
         this.t.waitMillis(100L);
      });
      this.openLook();
      this.step(() -> {
         if (this.screen() != null) {
            this.screen().testButton("As recorded");
            this.screen().testButton("Done");
         }
      });
      this.ready(
         () -> this.t
            .check(
               "Replay: As recorded puts the packs of the recording back",
               this.shown().isEmpty() && this.worn() && Replay.session().look().asRecorded(),
               "'" + this.shown() + "', " + this.worn() + ", " + Replay.session().look().line()
            )
      );
      this.openLook();
      this.step(() -> {
         if (this.screen() != null) {
            this.screen().testButton("As in my game now");
            this.screen().testButton("Done");
         }
      });
      this.ready(
         () -> this.t
            .check(
               "Replay: As in my game now has the packs for playing",
               !this.worn() && !Replay.session().look().asRecorded(),
               this.worn() + ", " + Replay.session().look().line()
            )
      );
      this.openLook();
      this.step(() -> {
         if (this.screen() != null) {
            this.screen().testButton("As recorded");
            this.screen().testButton("Done");
         }
      });
      this.ready(() -> this.t.check("Replay: and back again", this.worn(), Replay.session().look().line()));
      this.brokenShaders();
      this.shaders(shaderPack);
      this.export();
   }

   private void brokenShaders() {
      this.step(() -> {
         if (Replay.session() != null && Shaders.supported()) {
            File shaders = new File(Shaders.folder().toFile(), "aetheris uitest broken/shaders");
            Files.createDirectories(shaders.toPath());

            for (String name : new String[]{"composite.vsh", "composite.fsh"}) {
               Files.write(new File(shaders, name).toPath(), "#version 120\nvoid main() { broken }\n".getBytes(StandardCharsets.UTF_8));
            }

            Shaders.select("aetheris uitest broken");
            this.deadline = System.nanoTime() + 60000000000L;
            this.t.waitMillis(200L);
         }
      });
      this.step(
         () -> {
            if (Replay.session() != null && Shaders.supported()) {
               if (Shaders.pending() && System.nanoTime() < this.deadline) {
                  this.t.stepIndex--;
                  this.t.waitMillis(100L);
               } else {
                  String failure = Shaders.failure();
                  this.t
                     .check(
                        "Replay: a shader pack that does not compile is named with the reason",
                        failure != null && failure.contains("aetheris uitest broken"),
                        failure + ", status '" + Shaders.status + "'"
                     );
                  this.t.shotAfter("uitest-look-broken-shader.png", 3);
               }
            }
         }
      );
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null && Shaders.supported()) {
            String err = s.startExport(this.withoutAt * 1000000L, (this.withoutAt + 200L) * 1000000L);
            this.job = s.export();
            this.t.check("Replay: an export with that pack is asked for", err == null && this.job != null, String.valueOf(err));
            this.deadline = System.nanoTime() + 30000000000L;
            this.t.waitMillis(200L);
         }
      });
      this.step(
         () -> {
            if (this.job != null) {
               if (this.job.active() && System.nanoTime() < this.deadline) {
                  this.t.stepIndex--;
                  this.t.waitMillis(100L);
               } else {
                  this.t
                     .check(
                        "Replay: it ends before its first frame, names the pack and leaves no video",
                        this.job.state() == ExportJob.State.FAILED
                           && this.job.frames() == 0
                           && this.job.error().contains("aetheris uitest broken")
                           && !this.job.out.exists()
                           && Arrays.equals(this.shaderFile, this.shaderFile()),
                        this.job.state() + ", " + this.job.frames() + " frames, " + this.job.error()
                     );
                  this.job = null;
                  Shaders.select("");
                  this.t.waitMillis(200L);
               }
            }
         }
      );
      this.step(() -> {
         File dir = new File(Shaders.folder().toFile(), "aetheris uitest broken");

         for (String name : new String[]{"shaders/composite.vsh", "shaders/composite.fsh", "shaders", ""}) {
            new File(dir, name).delete();
         }
      });
   }

   private void shaders(String pack) {
      if (!pack.isEmpty()) {
         this.step(() -> {
            if (Replay.session() != null && Shaders.supported()) {
               Shaders.select(pack);
            }

            this.deadline = System.nanoTime() + 120000000000L;
            this.t.waitMillis(200L);
         });
         this.step(
            () -> {
               if (Replay.session() != null && Shaders.supported()) {
                  if (Shaders.pending() && System.nanoTime() < this.deadline) {
                     this.t.stepIndex--;
                     this.t.waitMillis(100L);
                  } else {
                     this.t
                        .check(
                           "Replay: a shader pack for the recording draws, and the one for playing stays in its file",
                           Shaders.active() && pack.equals(Replay.session().look().shader()) && Arrays.equals(this.shaderFile, this.shaderFile()),
                           Shaders.status + ", " + Replay.session().look().line()
                        );
                     Shaders.select("");
                     this.t.waitMillis(200L);
                  }
               }
            }
         );
      }
   }

   private void export() {
      this.step(() -> {
         ReplaySession s = Replay.session();
         if (s != null) {
            this.rs.frameRate.set(RecordingSettings.FrameRate.FPS60);
            this.rs.videoSize.set(RecordingSettings.VideoSize.WINDOW);
            this.reloadsBefore = reloads;
            String err = s.startExport((this.withoutAt - 200L) * 1000000L, (this.withAt + 200L) * 1000000L);
            this.job = s.export();
            this.t.check("Replay: an export over a change of packs starts", err == null, String.valueOf(err));
            this.deadline = System.nanoTime() + 120000000000L;
            this.t.waitMillis(100L);
         }
      });
      this.step(
         () -> {
            if (this.job != null) {
               if ((this.job.active() || this.job.state() == ExportJob.State.FINISHING) && System.nanoTime() < this.deadline) {
                  this.t.stepIndex--;
                  this.t.waitMillis(100L);
               } else {
                  this.t
                     .check(
                        "Replay: the video goes on with the server's pack",
                        this.job.state() == ExportJob.State.DONE
                           && this.job.frames() == this.job.total()
                           && this.shown().equals("server")
                           && reloads == this.reloadsBefore + 1,
                        this.job.state()
                           + ", "
                           + this.job.frames()
                           + "/"
                           + this.job.total()
                           + " frames, '"
                           + this.shown()
                           + "', "
                           + (reloads - this.reloadsBefore)
                           + " reloads, error "
                           + this.job.error()
                     );
               }
            }
         }
      );
   }

   void clip() {
      this.ready(
         () -> this.t
            .check(
               "Replay: the server's pack and the player's are on in the clip too",
               this.shown().equals("server") && this.worn(),
               "'" + this.shown() + "', " + this.worn()
            )
      );
   }

   void takeFileAway(Supplier<Recording> of) {
      this.step(
         () -> {
            Recording r = of.get();
            this.stored = r == null ? null : PackStore.beside(r.dir.getAbsoluteFile().getParentFile()).file(this.sha1);
            this.away = this.stored == null ? null : new File(this.stored.getParentFile(), "uitest-away.tmp");
            this.t
               .check(
                  "Replay: the server's pack can be taken out of the store, nobody holds its file",
                  this.stored != null && this.stored.renameTo(this.away),
                  String.valueOf(this.stored)
               );
         }
      );
   }

   void withoutFiles() {
      this.ready(() -> this.plays("without the file of the server's pack", "", "A resource pack of the server is missing or damaged."));
      this.step(() -> this.t.waitMillis(600L));
      this.goesOn("without the file of the server's pack");
      this.step(
         () -> {
            ReplaySession s = Replay.session();
            if (s != null) {
               s.look()
                  .packs(
                     List.of(
                        new LookChoice.Item(LookChoice.Kind.SERVER, this.sha1, false),
                        new LookChoice.Item(LookChoice.Kind.OWN, "aetheris uitest gone.zip", true),
                        new LookChoice.Item(LookChoice.Kind.OWN, "aetheris uitest broken.zip", true),
                        new LookChoice.Item(
                           LookChoice.Kind.OWN, "§c§lAetheris uitest§r §9a pack with a long name§a and colors that does not fit§e into its line.zip", true
                        )
                     )
                  );
               s.packsChosen();
            }

            this.t.waitMillis(100L);
         }
      );
      this.ready(() -> this.plays("with chosen packs that are gone or broken", "long", "A resource pack chosen for this recording is missing or damaged."));
      this.step(() -> this.t.waitMillis(600L));
      this.goesOn("with chosen packs that are gone or broken");
      this.openLook();
      this.step(() -> {
         if (this.screen() != null) {
            this.screen().testClick(this.sha1, "switch");
         }

         this.windowW = this.mc.f_31800787;
         this.windowH = this.mc.f_74192110;
         this.guiScale = this.mc.f_58088711.f_16434998;
         this.t.waitMillis(200L);
      });
      this.step(() -> this.t.shotAfter("uitest-look-missing.png", 3));
      this.step(() -> this.resized(2, this.windowW, this.windowH));
      this.step(() -> this.t.shotAfter("uitest-look-scale2.png", 3));
      this.step(() -> this.resized(2, 854, 480));
      this.step(() -> this.t.shotAfter("uitest-look-854x480.png", 3));
      this.step(
         () -> {
            LookScreen l = this.screen();
            this.t
               .check(
                  "Replay: Packs and shaders can be used in a window of 854x480",
                  l != null
                     && l.testClick("§c§lAetheris uitest§r §9a pack with a long name§a and colors that does not fit§e into its line.zip", "switch")
                     && l.testButton("Done"),
                  String.valueOf(this.mc.f_70816363)
               );
            this.t.waitMillis(200L);
         }
      );
      this.ready(() -> this.t.shotAfter("uitest-look-bar-854x480.png", 3));
      this.step(() -> {
         this.press(18);
         this.t.waitMillis(300L);
      });
      this.step(() -> this.t.shotAfter("uitest-look-export-854x480.png", 3));
      this.step(() -> {
         this.press(1);
         this.resized(this.guiScale, this.windowW, this.windowH);
      });
   }

   private void plays(String how, String top, String says) {
      ReplaySession s = Replay.session();
      this.t
         .check(
            "Replay: it says so in a line when it plays " + how,
            this.shown().equals(top) && says.equals(s.packNotice()) && s.error() == null,
            "'" + this.shown() + "', " + s.packNotice() + ", error " + s.error()
         );
      s.post(() -> {
         s.seek(0L);
         s.setPlaying(true);
      });
      this.from = 0L;
   }

   private void goesOn(String how) {
      this.step(
         () -> {
            ReplaySession s = Replay.session();
            if (s != null) {
               if (this.from == 0L) {
                  this.from = Math.max(1L, s.position());
                  this.t.stepIndex--;
                  this.t.waitMillis(500L);
               } else {
                  this.t
                     .check(
                        "Replay: it plays on " + how,
                        s.position() - this.from > 200000000L && s.error() == null,
                        "from " + this.from / 1000000L + " to " + s.position() / 1000000L + " ms, error " + s.error()
                     );
                  s.post(() -> s.setPlaying(false));
                  this.t.waitMillis(100L);
               }
            }
         }
      );
   }

   private void resized(int scale, int w, int h) {
      this.mc.f_58088711.f_16434998 = scale;
      this.t.changeResolution(w, h);
      ScaledScreen.sizeChanged();
      this.t.waitMillis(400L);
   }

   void putFileBack() {
      this.step(
         () -> this.t
            .check("Replay: the test's server pack is back in the store", this.away != null && this.away.renameTo(this.stored), String.valueOf(this.away))
      );
   }

   void afterWatching() {
      this.step(
         () -> {
            this.mc.f_58088711.m_18664673();
            this.t
               .check(
                  "Replay: after watching, the player has the packs and shaders for playing",
                  this.shown().isEmpty()
                     && !this.worn()
                     && this.packLines.equals(this.packLines())
                     && Arrays.equals(this.shaderFile, this.shaderFile())
                     && this.shader.equals(Shaders.selected()),
                  "'" + this.shown() + "', shaders '" + Shaders.selected() + "'"
               );
         }
      );
   }

   void clean(boolean kept, Recording rec) {
      if (rec != null && !kept) {
         File f = PackStore.beside(rec.dir.getAbsoluteFile().getParentFile()).file(this.sha1);
         this.t.check("Replay: the server's pack goes with the last recording that needs it", f != null && !f.exists(), String.valueOf(f));
      }

      this.mc.m_21067396().m_62580839();

      for (File f : new File[]{
         this.own,
         new File(this.own.getParentFile(), "§c§lAetheris uitest§r §9a pack with a long name§a and colors that does not fit§e into its line.zip"),
         new File(this.own.getParentFile(), "aetheris uitest broken.zip"),
         new File(this.own.getParentFile(), "aetheris uitest worn.zip"),
         this.server,
         this.job != null && !kept ? this.job.out : null
      }) {
         if (f != null && f.isFile() && !f.delete()) {
            this.t.check("Replay: the test's files can be deleted", false, f.getName());
         }
      }
   }
}
