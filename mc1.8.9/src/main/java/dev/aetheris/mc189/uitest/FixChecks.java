package dev.aetheris.mc189.uitest;

import com.google.common.util.concurrent.ListenableFuture;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import com.sun.management.HotSpotDiagnosticMXBean;
import dev.aetheris.arc.api.ArcRawInput;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.D3d11Probe;
import dev.aetheris.mc189.arc.TextureMirror;
import dev.aetheris.mc189.fixes.ChatStays;
import dev.aetheris.mc189.fixes.OldSkins;
import dev.aetheris.mc189.fixes.SkinsInUse;
import dev.aetheris.mc189.gui.MenuKit;
import dev.aetheris.mc189.gui.MenuScreen;
import dev.aetheris.mc189.gui.Widgets;
import dev.aetheris.mc189.input.InputMethod;
import dev.aetheris.mc189.input.RawMouse;
import dev.aetheris.mc189.mixin.GuiChatAccessor;
import dev.aetheris.mc189.mixin.GuiNewChatAccessor;
import dev.aetheris.mc189.mixin.GuiScreenAccessor;
import dev.aetheris.mc189.mixin.NetworkPlayerInfoAccessor;
import dev.aetheris.mc189.mixin.fixes.PlayerSkinsAccessor;
import dev.aetheris.mc189.shaders.ShadersMaps;
import dev.aetheris.mc189.sound.GameSound;
import dev.aetheris.system.InputWatch;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.OutputStream;
import java.lang.management.ManagementFactory;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04419417;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_06007608;
import net.minecraft.unmapped.C_07273679;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_16198061;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_22967193;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_39385348;
import net.minecraft.unmapped.C_40940240;
import net.minecraft.unmapped.C_43232316;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_64383605;
import net.minecraft.unmapped.C_67935091;
import net.minecraft.unmapped.C_70106630;
import net.minecraft.unmapped.C_72377497;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88033048;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_93010634;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_06007608.C_36868821;
import org.lwjgl.input.Mouse;
import org.lwjgl.openal.AL;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

final class FixChecks {
   private static final String TYPED = "some words";
   private static final String NEXT = "aetheris-uitest-next";
   private static final long MENU_NEXT = 500000000L;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final List<String> sent = new CopyOnWriteArrayList<>();
   private WeakReference<Object> first;
   private int reloads;
   private int resizes;
   private static final int K = 0;
   private static final int A = 1;
   private static final int ENTER = 2;
   private static final int[][] KEYS = new int[][]{{75, 37}, {65, 30}, {13, 28}};
   private static final int[] HIRAGANA = new int[]{1, 25, 0};
   private static final int ROMAN = 16;
   private InputWatch windows;
   private RealInput real;
   private int[] imeBefore;
   private String noIme = "";
   private int[] imeLeft;
   private long lastWindow;

   FixChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.t.steps.add(() -> {
         this.listen();
         this.first = new WeakReference<>(this.mc.f_26407825);
         ((C_67935091)this.mc.m_11332062()).m_53526000(m -> this.reloads++);
         this.reloads = 0;
         this.server(p -> {
            p.f_29439708.f_35249023[0] = new C_88708284(C_97448347.f_39154986);
            p.f_29439708.f_35249023[1] = new C_88708284(C_97448347.f_09748618);
            p.f_29439708.f_35249023[9] = new C_88708284(C_97448347.f_14704983);
         });
         this.t.waitTicks(10);
      });
      String ime = System.getProperty("aetheris.uitest.ime", "");
      if (ime.equals("true") || ime.equals("only")) {
         this.inputMethod();
      }

      if (!ime.equals("only")) {
         this.keys();
         this.debugScreen();
         this.chat();
         this.cursor();
         this.arm();
         this.bossBar();
         this.serverPack();
         this.window();
         this.sounds();
         this.oldSkins();
         this.death();
         this.leave();
         this.nextWorld();
         this.t.steps.add(() -> {
            GameSound.testHang = true;
            GameSound.testTries = 0;
            GameSound.testGone = true;
            this.t.waitMillis(3000L);
         });
         this.t.steps.add(() -> {
            AetherisClient.LOGGER.info("[uitest] fixes: the game ends with {} try at work", GameSound.testTries);
            this.t.check("fixes: a try is at work while the game ends", GameSound.testTries == 1, "");
         });
      }
   }

   private void step(int ticksAfter, UiTestController.Step s) {
      this.t.steps.add(() -> {
         s.run();
         this.t.waitTicks(ticksAfter);
      });
   }

   private void server(Consumer<C_49202226> work) {
      C_29144146 server = this.mc.m_37046522();
      server.m_78135006(() -> work.accept(server.m_49852985().m_26937057(this.mc.f_28396371.m_90846921())));
   }

   private void listen() throws ReflectiveOperationException {
      for (Field f : C_05587068.class.getDeclaredFields()) {
         if (Channel.class.isAssignableFrom(f.getType())) {
            f.setAccessible(true);
            ((Channel)f.get(this.mc.m_55181026().m_35397109())).pipeline().addLast(new ChannelOutboundHandlerAdapter() {
               @Override
               public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
                  if (msg instanceof C_03562565 && !(msg instanceof C_20099658) && !(msg instanceof C_40940240)) {
                     FixChecks.this.sent.add(FixChecks.name(msg));
                  }

                  super.write(ctx, msg, promise);
               }
            });
            return;
         }
      }

      throw new IllegalStateException("no channel");
   }

   private static String name(Object packet) {
      return packet instanceof C_07273679
         ? "close window"
         : (
            packet instanceof C_88033048
               ? "click"
               : (
                  packet instanceof C_16198061
                     ? "chat"
                     : (
                        packet instanceof C_39385348
                           ? "action"
                           : (packet instanceof C_43232316 c ? "status " + c.m_16524218() : packet.getClass().getSimpleName())
                     )
               )
         );
   }

   private String field() {
      return this.mc.f_70816363 instanceof FixChecks.ClientField f
         ? f.typed()
         : (this.mc.f_70816363 instanceof C_63704535 ? ((GuiChatAccessor)this.mc.f_70816363).aetheris$input().m_79292215() : null);
   }

   private static String shown(C_85740840 s) {
      return s == null ? "no screen" : s.getClass().getSimpleName();
   }

   private void slotUnderCursor(int slot) {
      C_12356698 s = this.mc.f_28396371.f_67740326.m_89372629(slot);
      C_43718703 gui = new C_43718703(this.mc);
      int f = gui.m_51467571();
      this.t.point(((gui.m_39119333() - 176) / 2 + s.f_95205544 + 8) * f, ((gui.m_16103615() - 166) / 2 + s.f_40293340 + 8) * f);
   }

   private void keys() {
      this.step(10, () -> this.server(p -> p.m_51816941(C_36868821.f_41548459)));
      this.step(4, () -> {
         this.mc.f_28396371.f_29439708.f_13682807 = 4;
         KeyInjector.tap(18);
      });
      this.step(4, () -> this.slotUnderCursor(9));
      this.step(6, () -> {
         this.t.check("fixes: E opens the inventory", this.mc.f_70816363 instanceof C_85589673, shown(this.mc.f_70816363));
         this.sent.clear();
         KeyInjector.tap(18);
         KeyInjector.tap(2);
      });
      this.step(
         2,
         () -> {
            C_88708284 kept = this.mc.f_28396371.f_29439708.f_35249023[9];
            this.t
               .check(
                  "fixes: E and 1 in one tick close the inventory and take the slot, and move no item",
                  this.mc.f_70816363 == null
                     && this.mc.f_28396371.f_29439708.f_13682807 == 0
                     && kept != null
                     && kept.m_23235460() == C_97448347.f_14704983
                     && !this.sent.contains("click"),
                  shown(this.mc.f_70816363) + ", slot " + this.mc.f_28396371.f_29439708.f_13682807 + ", sent " + this.sent
               );
            this.mc.m_52715402(new C_63704535("twice"));
         }
      );
      this.step(4, () -> {
         this.sent.clear();
         KeyInjector.key(13, 28, false);
         KeyInjector.key(13, 28, true);
         KeyInjector.key(13, 28, false);
         KeyInjector.key(13, 28, true);
      });
      this.step(
         2,
         () -> {
            this.t
               .check(
                  "fixes: Enter twice in one tick sends the message once",
                  this.sent.stream().filter("chat"::equals).count() == 1L && this.mc.f_70816363 == null,
                  "sent " + this.sent
               );
            this.mc.m_52715402(new C_63704535());
         }
      );
      int[] files = new int[1];
      this.step(20, () -> {
         files[0] = this.screenshots();

         for (char c : "こん<".toCharArray()) {
            KeyInjector.character(c);
         }

         KeyInjector.key(226, 86, false);
         KeyInjector.character('<');
         KeyInjector.key(226, 86, true);
      });
      this.step(
         2,
         () -> {
            this.t
               .check(
                  "fixes: characters without a key reach the chat",
                  this.field() != null && this.field().startsWith("こん<"),
                  "length " + (this.field() == null ? -1 : this.field().length())
               );
            this.t.check("fixes: the key with < takes no screenshot", this.screenshots() == files[0], this.screenshots() - files[0] + " more");
            this.mc.m_52715402(null);
            this.server(p -> p.m_51816941(C_36868821.f_11202516));
         }
      );
   }

   private int screenshots() {
      String[] names = new File(this.mc.f_25803373, "screenshots").list();
      return names == null ? 0 : names.length;
   }

   private void debugScreen() {
      boolean[] before = new boolean[1];
      this.step(3, () -> {
         before[0] = this.mc.f_58088711.f_63869242;
         KeyInjector.down(61);
      });
      this.step(3, () -> KeyInjector.tap(35));
      this.step(3, () -> KeyInjector.up(61));
      this.step(
         3,
         () -> {
            this.t
               .check(
                  "fixes: F3 with H leaves the debug screen as it was",
                  this.mc.f_58088711.f_63869242 == before[0],
                  before[0] + " then " + this.mc.f_58088711.f_63869242
               );
            KeyInjector.down(61);
         }
      );
      this.step(3, () -> KeyInjector.tap(35));
      this.step(3, () -> KeyInjector.up(61));
      this.step(3, () -> KeyInjector.tap(61));
      this.step(
         3,
         () -> {
            this.t
               .check(
                  "fixes: F3 alone switches the debug screen", this.mc.f_58088711.f_63869242 != before[0], before[0] + " then " + this.mc.f_58088711.f_63869242
               );
            this.mc.f_58088711.f_63869242 = before[0];
         }
      );
   }

   private void chat() {
      List<String> own = new ArrayList<>();

      for (boolean fixed : new boolean[]{false, true}) {
         String how = fixed ? "fixed" : "vanilla";
         this.step(4, () -> {
            ChatStays.off = !fixed;
            this.mc.m_52715402(new C_63704535());
            ((GuiChatAccessor)this.mc.f_70816363).aetheris$input().m_31911570("some words");
            KeyInjector.down(17);
         });
         this.step(10, () -> {
            this.sent.clear();
            this.server(C_49202226::m_13107648);
         });
         this.step(
            1,
            () -> {
               boolean own0 = this.mc.f_28396371.f_25936683 == this.mc.f_28396371.f_67740326;
               AetherisClient.LOGGER
                  .info(
                     "[uitest] fixes: the server closes a window, {}: {}, text {}, sent {}, own container {}",
                     how,
                     shown(this.mc.f_70816363),
                     this.field(),
                     this.sent,
                     own0
                  );
               if (fixed) {
                  this.t
                     .check(
                        "fixes: the chat stays when the server closes a window, with its text and the same packets",
                        "some words".equals(this.field()) && own0 && this.sent.equals(own),
                        "text " + this.field() + ", sent " + this.sent + ", vanilla " + own
                     );
                  this.t.check("fixes: no key moves the player while the chat is open", !this.mc.f_58088711.f_15607202.m_70603120(), "");
               } else {
                  own.clear();
                  own.addAll(this.sent);
               }

               this.sent.clear();
               if (this.mc.f_70816363 == null) {
                  this.mc.m_52715402(new C_63704535());
                  ((GuiChatAccessor)this.mc.f_70816363).aetheris$input().m_31911570("some words");
               }

               KeyInjector.up(17);
               this.server(p -> {
                  if (fixed) {
                     p.f_70275341.f_49078788 = p.f_69312484.m_49852985().m_21386662(p, 0, true);
                  } else {
                     p.f_69312484.m_49852985().m_97100336(p, 1);
                  }
               });
            }
         );
         this.t.steps.add(() -> this.t.waitMillis(12000L));
         this.step(
            5,
            () -> {
               AetherisClient.LOGGER.info("[uitest] fixes: another world, {}: {}, text {}, sent {}", how, shown(this.mc.f_70816363), this.field(), this.sent);
               if (fixed) {
                  this.t
                     .check(
                        "fixes: the chat is open again in the other world, with its text",
                        "some words".equals(this.field()),
                        shown(this.mc.f_70816363) + ", text " + this.field()
                     );
               }

               ChatStays.off = false;
               this.mc.m_52715402(null);
            }
         );
      }

      this.step(4, () -> this.mc.m_52715402(new C_63704535("some words")));
      this.step(2, () -> {
         C_43718703 r = new C_43718703(this.mc);
         this.mc.f_70816363.m_55923303(this.mc, r.m_39119333(), r.m_16103615());
         this.t.check("fixes: the text stays when the window changes its size", "some words".equals(this.field()), "text " + this.field());
         this.mc.m_52715402(null);
      });
   }

   private String notTaken() {
      return Mouse.isGrabbed()
         ? null
         : (this.mc.f_70816363 != null ? "the server had not closed the page yet" : (Display.isActive() ? null : "the game's window was not in front"));
   }

   private boolean page(int n) {
      return this.mc.f_70816363 instanceof C_80147496 g && g.f_76651046 instanceof C_04419417 c && ("page " + n).equals(c.m_95200425().m_98997855());
   }

   private boolean waiting(boolean there, long since) {
      if (!there && System.nanoTime() - since <= 5000000000L) {
         this.t.again();
         return true;
      } else {
         return false;
      }
   }

   private void cursor() {
      String next = "the cursor stays on the next page of a server menu";
      String later = "the cursor stays on a page that opens some ticks later, after raw mouse input held it";
      String middle = "the inventory still opens with the cursor in the middle";
      int[] at = new int[2];
      boolean[] moved = new boolean[1];
      long[] closed = new long[1];
      String[] not = new String[1];
      boolean[] held = new boolean[1];
      this.step(8, () -> this.server(p -> p.m_28772528(new C_22967193("page 1", false, 27))));
      this.step(8, () -> {
         this.t.check("fixes: a server menu is open", this.mc.f_70816363 instanceof C_80147496, shown(this.mc.f_70816363));
         moved[0] = !this.inUse();
         if (moved[0]) {
            Mouse.setCursorPosition(Display.getWidth() / 4, Display.getHeight() / 4);
         }

         at[0] = Mouse.getX();
         at[1] = Mouse.getY();
         not[0] = Display.isActive() ? null : "the game's window was not in front";
         closed[0] = System.nanoTime();
         this.server(p -> {
            p.m_13107648();
            p.m_28772528(new C_22967193("page 2", false, 27));
         });
      });
      this.step(
         3,
         () -> {
            if (!this.waiting(this.page(2), closed[0])) {
               if (!moved[0] || this.inUse()) {
                  this.skipped(next, "the PC was in use");
               } else if (not[0] == null && Display.isActive()) {
                  this.t
                     .check(
                        "fixes: " + next,
                        this.page(2) && Math.abs(Mouse.getX() - at[0]) <= 1 && Math.abs(Mouse.getY() - at[1]) <= 1,
                        at[0] + ", " + at[1] + " then " + Mouse.getX() + ", " + Mouse.getY()
                     );
               } else {
                  this.skipped(next, "the game's window was not in front");
               }

               moved[0] = !this.inUse();
               if (moved[0]) {
                  Mouse.setCursorPosition(Display.getWidth() * 3 / 4, Display.getHeight() / 4);
               }

               at[0] = Mouse.getX();
               at[1] = Mouse.getY();
               closed[0] = System.nanoTime();
               this.server(C_49202226::m_13107648);
            }
         }
      );
      this.step(
         6,
         () -> {
            ArcRawInput raw = RawMouse.raw();
            not[0] = !moved[0]
               ? "the PC was in use"
               : (this.notTaken() != null ? this.notTaken() : (raw == null ? "raw mouse input is " + RawMouse.state() : null));
            if (not[0] == null) {
               raw.inject(0, 1, 0);
               held[0] = raw.settle(1000) && raw.cursor() == 1;
            }

            this.server(p -> p.m_28772528(new C_22967193("page 3", false, 27)));
         }
      );
      this.step(
         8,
         () -> {
            boolean slow = System.nanoTime() - closed[0] > 500000000L;
            if (!this.waiting(this.page(3), closed[0])) {
               boolean stays = this.page(3)
                  && held[0]
                  && RawMouse.raw() != null
                  && RawMouse.raw().cursor() == 0
                  && Math.abs(Mouse.getX() - at[0]) <= 1
                  && Math.abs(Mouse.getY() - at[1]) <= 1;
               if (not[0] == null && !this.inUse()) {
                  if (!stays && slow) {
                     this.skipped(later, "the page came too late");
                  } else {
                     this.t
                        .check(
                           "fixes: " + later,
                           stays,
                           at[0]
                              + ", "
                              + at[1]
                              + " then "
                              + Mouse.getX()
                              + ", "
                              + Mouse.getY()
                              + ", held before "
                              + held[0]
                              + ", raw mouse input "
                              + RawMouse.state()
                        );
                  }
               } else {
                  this.skipped(later, not[0] == null ? "the PC was in use" : not[0]);
               }

               closed[0] = System.nanoTime();
               this.server(C_49202226::m_13107648);
            }
         }
      );
      this.step(4, () -> {
         if (!this.waiting(this.mc.f_70816363 == null, closed[0])) {
            not[0] = this.notTaken();
            this.mc.m_52715402(new C_85589673(this.mc.f_28396371));
         }
      });
      this.step(
         4,
         () -> {
            if (this.inUse()) {
               this.skipped(middle, "the PC was in use");
            } else if (not[0] != null) {
               this.skipped(middle, not[0]);
            } else {
               this.t
                  .check(
                     "fixes: " + middle,
                     Math.abs(Mouse.getX() - Display.getWidth() / 2) <= 1 && Math.abs(Mouse.getY() - Display.getHeight() / 2) <= 1,
                     Mouse.getX() + ", " + Mouse.getY() + " of " + Display.getWidth() + " x " + Display.getHeight()
                  );
            }

            this.mc.m_52715402(null);
         }
      );
   }

   private void arm() {
      this.step(6, () -> this.server(p -> p.f_70275341.m_40197477(p.f_78826675, p.f_31030949, p.f_97691941, p.f_80130373 + 170.0F, 10.0F)));
      this.step(
         2,
         () -> this.t
            .check(
               "fixes: the arm turns along when the server turns the player",
               Math.abs(this.mc.f_28396371.f_80130373 - this.mc.f_28396371.f_67908378) < 2.0F,
               "behind by " + (this.mc.f_28396371.f_80130373 - this.mc.f_28396371.f_67908378)
            )
      );
   }

   private void bossBar() {
      long[] at = new long[2];
      this.t.steps.add(() -> {
         C_93010634.f_04281774 = "fixes";
         C_93010634.f_54671275 = 0.5F;
         C_93010634.f_91711528 = 100;
         at[0] = System.nanoTime();
         at[1] = this.t.frameCounter;
      });
      this.t
         .steps
         .add(
            () -> {
               double s = (System.nanoTime() - at[0]) / 1.0E9;
               if (C_93010634.f_91711528 > 0 && s < 10.0) {
                  this.t.again();
               } else {
                  this.t
                     .check(
                        "fixes: the boss bar stays for 1.7 seconds at any frame rate",
                        s > 1.5 && s < 2.0,
                        String.format("%.2f s, %.0f FPS", s, (this.t.frameCounter - at[1]) / s)
                     );
                  C_93010634.f_04281774 = null;
               }
            }
         );
   }

   private String pack(String text) throws Exception {
      File dir = new File(this.mc.f_25803373, "server-resource-packs");
      Files.createDirectories(dir.toPath());
      File made = File.createTempFile("aetheris-fixes", ".zip");

      try (
         OutputStream out = Files.newOutputStream(made.toPath());
         ZipOutputStream zip = new ZipOutputStream(out);
      ) {
         zip.putNextEntry(new ZipEntry("pack.mcmeta"));
         zip.write(("{\"pack\":{\"pack_format\":1,\"description\":\"" + text + "\"}}").getBytes(StandardCharsets.UTF_8));
         zip.closeEntry();
      }

      byte[] all = Files.readAllBytes(made.toPath());
      String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(all));
      Files.write(new File(dir, hash).toPath(), all);
      Files.delete(made.toPath());
      return hash;
   }

   private void serverPack() {
      String[] packs = new String[2];
      int[] done = new int[1];
      this.t.steps.add(() -> {
         packs[0] = this.pack("one");
         packs[1] = this.pack("two");
         this.reloads = 0;
      });
      String[] names = new String[]{"a server pack from the folder is loaded once", "the same pack again loads nothing", "another pack is loaded once"};
      int[] which = new int[]{0, 0, 1};
      int[] expected = new int[]{1, 0, 1};

      for (int i = 0; i < 3; i++) {
         int n = i;
         this.t.steps.add(() -> {
            int before = this.reloads;
            done[0] = 0;
            this.mc.m_21067396().m_91194342("http://127.0.0.1:9/fixes.zip", packs[which[n]]).addListener(() -> done[0]++, Runnable::run);
            this.t.check("fixes: " + names[n], this.reloads - before == expected[n] && done[0] == 1, this.reloads - before + " reloads, answered " + done[0]);
            this.t.waitTicks(5);
         });
      }

      boolean[] failed = new boolean[1];
      long[] lines = new long[1];
      this.t.steps.add(() -> {
         lines[0] = this.notThere();
         ListenableFuture<Object> download = this.mc.m_21067396().m_91194342("http://127.0.0.1:9/fixes.zip", "");
         download.addListener(() -> {
            try {
               download.get();
            } catch (Exception var3x) {
               failed[0] = true;
            }
         }, Runnable::run);
         this.t.check("fixes: a download shows its progress", this.mc.f_70816363 instanceof C_64383605, shown(this.mc.f_70816363));
         this.t.waitMillis(6000L);
      });
      this.t
         .steps
         .add(
            () -> {
               this.t
                  .check(
                     "fixes: the progress screen closes when the download of a server pack fails",
                     failed[0] && this.mc.f_70816363 == null,
                     "failed " + failed[0] + ", " + shown(this.mc.f_70816363)
                  );
               this.t.check("fixes: the player hears once that the pack did not come", this.notThere() == lines[0] + 1L, this.notThere() - lines[0] + " lines");
               this.mc.m_52715402(null);
            }
         );
      this.t.steps.add(() -> {
         this.mc.m_21067396().m_81003102();

         for (String p : packs) {
            new File(this.mc.f_25803373, "server-resource-packs/" + p).delete();
         }

         this.t.waitTicks(5);
      });
   }

   private long notThere() {
      return ((GuiNewChatAccessor)this.mc.f_28235293.m_20387035())
         .aetheris$lines()
         .stream()
         .filter(l -> l.m_15183391().m_30058393().contains("The server's resource pack could not be downloaded."))
         .count();
   }

   private void window() {
      int[] size = new int[4];
      this.step(40, () -> {
         size[0] = Display.getWidth();
         size[1] = Display.getHeight();
         size[2] = Display.getX();
         size[3] = Display.getY();
         this.mc.m_87006267();
      });
      this.step(0, () -> {
         this.t.check("fixes: fullscreen is on", this.mc.m_57789599(), "");
         this.mc.m_87006267();
         this.resizes = 0;
      });
      this.t.steps.add(() -> {
         if (Display.wasResized()) {
            this.resizes++;
         }

         if (this.t.frameCounter % 200L != 0L) {
            this.t.again();
         }
      });
      this.step(
         2,
         () -> this.t
            .check(
               "fixes: the window after fullscreen has its size and its frame, without a second change",
               Display.isResizable() && Display.getWidth() == size[0] && Display.getHeight() == size[1] && this.resizes <= 1,
               "resizable "
                  + Display.isResizable()
                  + ", "
                  + size[0]
                  + " x "
                  + size[1]
                  + " at "
                  + size[2]
                  + ", "
                  + size[3]
                  + " then "
                  + Display.getWidth()
                  + " x "
                  + Display.getHeight()
                  + " at "
                  + Display.getX()
                  + ", "
                  + Display.getY()
                  + ", changes seen "
                  + this.resizes
            )
      );
   }

   private void sounds() {
      C_70106630 click = C_70106630.m_77889195(new C_22168528("gui.button.press"));
      this.t.steps.add(() -> {
         this.mc.m_08508000().m_76360080(click);
         this.t.waitTicks(12);
      });
      this.step(2, () -> {
         this.mc.m_52715402(new C_63704535());
         this.mc.m_52715402(null);
      });
      this.step(2, () -> this.t.check("fixes: a sound that has ended is not heard again when a screen closes", !this.mc.m_08508000().m_92956382(click), ""));
      this.loss("the device is gone and the next one is there", () -> GameSound.testGone = true, 3000L);
      this.loss("Windows plays on another device", () -> GameSound.testOutput = "another", 14000L);
      this.t.steps.add(() -> {
         GameSound.testOutput = null;
         this.t.waitMillis(14000L);
      });
      this.t.steps.add(() -> {
         GameSound.testClosed = true;
         GameSound.testGone = true;
         GameSound.testTries = 0;
         GameSound.testUnloads = 0;
         this.t.longestFrame = 0L;
         this.t.waitMillis(65000L);
      });
      this.t
         .steps
         .add(
            () -> {
               AetherisClient.LOGGER.info("[uitest] fixes: longest frame with no sound and failing tries: {} ms", this.ms());
               this.t
                  .check(
                     "fixes: without a device the game tries again every 30 seconds",
                     GameSound.testTries >= 2 && GameSound.testTries <= 4,
                     GameSound.testTries + " tries, longest frame " + this.ms() + " ms"
                  );
               this.t
                  .check(
                     "fixes: without a device there is no sound system",
                     GameSound.testUnloads == 1 && !AL.isCreated(),
                     GameSound.testUnloads + " let go, OpenAL " + AL.isCreated()
                  );
               GameSound.testClosed = false;
               this.t.waitMillis(42000L);
            }
         );
      this.t.steps.add(() -> this.t.check("fixes: the sound comes back by itself", this.plays(), ""));
   }

   private String ms() {
      return String.format("%.1f", this.t.longestFrame / 1000000.0);
   }

   private boolean plays() {
      C_70106630 s = C_70106630.m_77889195(new C_22168528("gui.button.press"));
      this.mc.m_08508000().m_76360080(s);
      return AL.isCreated();
   }

   private void loss(String what, Runnable cause, long wait) {
      this.t.steps.add(() -> {
         this.t.longestFrame = 0L;
         GameSound.testUnloads = 0;
         cause.run();
         this.t.waitMillis(wait);
      });
      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  "fixes: " + what + ": the sound goes on",
                  this.plays() && GameSound.testUnloads == 1,
                  GameSound.testUnloads + " sound systems let go, longest frame " + this.ms() + " ms"
               )
         );
   }

   private void skipped(String name, String why) {
      this.t.skipped("fixes: " + name, why);
   }

   private boolean inUse() {
      if (this.real == null) {
         this.windows = InputWatch.open();
         this.real = this.windows == null ? null : new RealInput(this.windows, D3d11Probe::gameHwnd);
      }

      return this.real == null || !this.real.quiet();
   }

   private int[] ime() {
      return this.windows == null ? null : this.windows.inputMethod(D3d11Probe.gameHwnd());
   }

   private static String shown(int[] ime) {
      return ime == null ? "the window has none" : "on " + ime[0] + ", mode " + ime[1];
   }

   private void inputMethod() {
      double[] from = new double[5];
      this.step(30, () -> this.server(p -> {
         from[0] = p.f_78826675;
         from[1] = p.f_31030949;
         from[2] = p.f_97691941;
         from[3] = p.f_80130373;
         from[4] = p.f_03549461;
         C_32594356 at = p.f_94306729.m_45270422(new C_32594356(p.f_78826675 + 60.0, 0.0, p.f_97691941 + 60.0));
         p.f_70275341.m_40197477(at.m_32364273() + 0.5, at.m_62825721(), at.m_23514936() + 0.5, 0.0F, 0.0F);
      }));
      this.typeAndWalk("in the first window", FixChecks.SilentChat::new);
      this.typeAndWalk("in the first window again", FixChecks.SilentChat::new);
      this.typeAndWalk("in a menu of the client", FixChecks.ClientField::new);
      this.step(40, this.mc::m_87006267);
      this.typeAndWalk("in fullscreen", FixChecks.SilentChat::new);
      this.step(40, this.mc::m_87006267);
      this.typeAndWalk("back from fullscreen", FixChecks.SilentChat::new);
      this.step(5, () -> AetherisClient.core().modules.client.inputMethodForTyping.set(false));
      this.walk("a real W without the fix, for comparison", false);
      this.step(5, () -> AetherisClient.core().modules.client.inputMethodForTyping.reset());
      this.step(5, this::imeBack);
      this.step(30, () -> this.server(p -> p.f_70275341.m_40197477(from[0], from[1], from[2], (float)from[3], (float)from[4])));
   }

   private void typeAndWalk(String where, Supplier<C_85740840> screen) {
      this.step(
         10,
         () -> {
            long window = D3d11Probe.gameHwnd();
            this.inUse();
            int[] now = this.ime();
            this.t
               .check(
                  "fixes: " + where + ": the input method is off in the game",
                  this.real != null && window != 0L && !InputMethod.isOn() && now == null,
                  (window == this.lastWindow ? "the same window" : "a new window")
                     + ", fullscreen "
                     + this.mc.m_57789599()
                     + ", taken away "
                     + !InputMethod.isOn()
                     + ", "
                     + shown(now)
               );
            this.lastWindow = window;
            this.mc.m_52715402(screen.get());
         }
      );
      StringBuilder modes = new StringBuilder();

      for (int i = 0; i < 6; i++) {
         this.step(2, () -> modes.append(modes.isEmpty() ? "" : "; ").append(shown(this.ime())));
      }

      this.step(
         10,
         () -> {
            int[] now = this.ime();
            AetherisClient.LOGGER.info("[uitest] fixes: {}: every second tick after the screen opened: {}", where, modes);
            this.t
               .check(
                  "fixes: " + where + ": the input method is on in the text field",
                  InputMethod.isOn() && now != null,
                  "given back " + InputMethod.isOn() + ", " + shown(now)
               );
            if (this.inUse()) {
               this.noIme = this.imeBefore == null ? "the PC was in use before" : this.noIme;
            } else if (now == null) {
               this.noIme = "the text field had no input method";
            } else {
               if (this.imeBefore == null) {
                  this.imeBefore = now;
                  this.t.atFinish = this::imeBack;
                  this.windows.inputMethod(D3d11Probe.gameHwnd(), HIRAGANA);
               } else if (this.imeLeft != null) {
                  this.t
                     .check(
                        "fixes: " + where + ": the text field finds the input method as it was left",
                        now[0] == this.imeLeft[0] && (now[1] | 16) == (this.imeLeft[1] | 16),
                        shown(this.imeLeft) + " then " + shown(now)
                     );
               }
            }
         }
      );
      this.word(where + ": Japanese text arrives in the text field");
      this.step(10, () -> {
         int[] now = this.ime();
         AetherisClient.LOGGER.info("[uitest] fixes: {}: before the screen closes: {}", where, shown(now));
         this.imeLeft = now;
         this.mc.m_52715402(null);
      });
      this.step(
         1,
         () -> {
            int[] now = this.ime();
            this.t
               .check(
                  "fixes: " + where + ": the input method that was left on is off in the game",
                  this.real != null && !InputMethod.isOn() && now == null,
                  shown(now)
               );
         }
      );
      this.walk(where + ": a real W walks although the input method was left on", true);
   }

   private void walk(String name, boolean fixed) {
      RealInput.Hold[] hold = new RealInput.Hold[1];
      double[] from = new double[2];
      boolean[] down = new boolean[1];
      String[] why = new String[1];
      this.step(10, () -> {
         hold[0] = null;
         why[0] = this.inUse() ? "the PC was in use" : (this.imeBefore == null ? this.noIme : (this.mc.f_70816363 != null ? "a screen was open" : null));
         if (why[0] == null) {
            from[0] = this.mc.f_28396371.f_78826675;
            from[1] = this.mc.f_28396371.f_97691941;
            hold[0] = this.real.hold(87, 17, 900L);
         }
      });
      this.step(20, () -> down[0] = this.mc.f_58088711.f_15607202.m_70603120());
      this.step(
         1,
         () -> {
            if (why[0] == null && (!hold[0].pressed || !hold[0].alone)) {
               why[0] = "the PC was in use, or another window was in front";
            }

            if (why[0] != null) {
               this.skipped(name, why[0]);
            } else {
               double way = Math.hypot(this.mc.f_28396371.f_78826675 - from[0], this.mc.f_28396371.f_97691941 - from[1]);
               String detail = String.format(
                  "key down %s, %.2f blocks, key down after it was let go %s", down[0], way, this.mc.f_58088711.f_15607202.m_70603120()
               );
               if (fixed) {
                  this.t.check("fixes: " + name, down[0] && way > 0.5 && !this.mc.f_58088711.f_15607202.m_70603120(), detail);
               } else {
                  AetherisClient.LOGGER.info("[uitest] fixes: {}: {}", name, detail);
               }
            }
         }
      );
   }

   private void word(String name) {
      boolean[] typed = new boolean[1];
      String[] why = new String[1];
      this.step(10, () -> {
         why[0] = null;
         typed[0] = false;
         if (this.inUse()) {
            why[0] = "the PC was in use";
         } else if (this.imeBefore == null) {
            why[0] = this.noIme;
         } else if (!this.key(0) || !this.key(1)) {
            why[0] = "the PC was in use, or another window was in front";
         }
      });
      this.step(10, () -> {
         if (why[0] == null) {
            if (!this.windows.composing(D3d11Probe.gameHwnd())) {
               AetherisClient.LOGGER.info("[uitest] fixes: the input method holds nothing, Enter is not pressed");
            } else if (!this.key(2)) {
               why[0] = "the PC was in use, or another window was in front";
            }

            typed[0] = true;
         }
      });
      this.step(
         1,
         () -> {
            if (why[0] != null) {
               this.skipped(name, why[0]);
            } else {
               String text = this.field();
               String detail = (text == null ? "no field" : text.chars().mapToObj(c -> String.format("U+%04X", c)).toList().toString())
                  + ", "
                  + shown(this.mc.f_70816363);
               this.t.check("fixes: " + name, typed[0] && "か".equals(text), detail);
            }
         }
      );
   }

   private boolean key(int which) {
      return this.real.tap(KEYS[which][0], KEYS[which][1]);
   }

   private void imeBack() {
      if (this.imeBefore != null) {
         int[] before = this.imeBefore;
         this.imeBefore = null;
         boolean done = this.windows.inputMethod(D3d11Probe.gameHwnd(), before);
         int[] now = this.ime();
         this.t
            .check(
               "fixes: the input method is as it was before the test",
               done && (now == null || now[0] == before[0] && now[1] == before[1]),
               "on " + before[0] + ", mode " + before[1] + ", now " + (now == null ? "not given to the window" : now[0] + ", " + now[1])
            );
      }
   }

   private void oldSkins() {
      this.step(
         5,
         () -> {
            File folder = ((OldSkins.Loader)this.mc.m_00917909()).aetheris$folder();
            List<MinecraftProfileTexture> skins = new ArrayList<>();
            List<File> files = new ArrayList<>();

            for (int i = 0; i < 40; i++) {
               String hash = String.format("ae7e%060x", i + 1);
               BufferedImage image = new BufferedImage(64, 64, 2);

               for (int p = 0; p < 4096; p++) {
                  image.setRGB(p % 64, p / 64, 0xFF000000 | i * 328449 + p);
               }

               File file = new File(new File(folder, hash.substring(0, 2)), hash);
               Files.createDirectories(file.getParentFile().toPath());
               ImageIO.write(image, "png", file);
               files.add(file);
               skins.add(new MinecraftProfileTexture("http://textures.minecraft.net/texture/" + hash, null));
            }

            C_97147141 me = this.mc.m_55181026().m_00890679(this.mc.f_28396371.m_90846921());
            C_22168528 mine = ((PlayerSkinsAccessor)me).aetheris$skin();

            try {
               int before = this.textures();
               int[] names = this.load(skins);
               int loaded = this.textures();
               ((NetworkPlayerInfoAccessor)me).aetheris$setSkin(new C_22168528("skins/" + skins.get(0).getHash()));
               this.t
                  .check(
                     "fixes: 40 skins have a texture each",
                     onCard(names) == 40 && loaded == before + 40,
                     onCard(names) + " on the card, " + before + " textures before, " + loaded + " with them"
                  );
               OldSkins.ahead += 660000000000L;

               for (int i = 0; i < 5; i++) {
                  SkinsInUse.onTickEnd(this.mc);
               }

               int left = onCard(names);
               this.t
                  .check(
                     "fixes: a skin nobody uses is freed after 10 minutes, one in the tab list stays",
                     left == 1 && onCard(names[0]) && this.textures() <= before + 1,
                     left + " on the card, " + this.textures() + " textures"
                  );
               int[] again = this.load(skins);
               this.t
                  .check(
                     "fixes: a freed skin is loaded again when its player comes back",
                     onCard(again) == 40 && again[0] == names[0],
                     onCard(again) + " on the card, " + this.textures() + " textures"
                  );
            } finally {
               ((NetworkPlayerInfoAccessor)me).aetheris$setSkin(mine);
               files.forEach(File::delete);
            }
         }
      );
   }

   private int[] load(List<MinecraftProfileTexture> skins) {
      return skins.stream().mapToInt(s -> this.mc.m_65924382().m_17123242(this.mc.m_00917909().m_65195975(s, Type.SKIN)).m_94041999()).toArray();
   }

   private int textures() {
      return ((ShadersMaps.Textures)this.mc.m_65924382()).aetheris$mapsTextures().size();
   }

   private static boolean onCard(int name) {
      return ArcFrame.claimed ? TextureMirror.handleOf(name) != 0 : GL11.glIsTexture(name);
   }

   private static int onCard(int[] names) {
      return (int)Arrays.stream(names).filter(FixChecks::onCard).count();
   }

   private void death() {
      this.step(35, () -> this.server(C_74425583::m_79367461));
      this.step(2, () -> {
         boolean dead = this.mc.f_70816363 instanceof C_72377497;
         boolean works = dead;
         if (dead) {
            C_43718703 r = new C_43718703(this.mc);
            this.mc.f_70816363.m_55923303(this.mc, r.m_39119333(), r.m_16103615());

            for (C_85125467 b : ((GuiScreenAccessor)this.mc.f_70816363).aetheris$getButtonList()) {
               works &= b.f_89460239;
            }
         }

         this.t.check("fixes: the buttons of the death screen still work after the window changed", works, shown(this.mc.f_70816363));
         this.mc.f_28396371.m_74340941();
         this.mc.m_52715402(null);
      });
      this.step(20, () -> {});
   }

   private void leave() {
      this.t.steps.add(() -> {
         System.gc();
         System.gc();
         this.t.waitMillis(1000L);
      });
      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  "fixes: a world that was left is not kept beside the next one",
                  this.first.get() != this.mc.f_26407825 && this.first.get() == null,
                  this.first.get() == this.mc.f_26407825 ? "still the first world" : (this.first.get() == null ? "gone" : "kept")
               )
         );
      List<WeakReference<Object>> left = new ArrayList<>();
      this.t.steps.add(() -> {
         left.add(new WeakReference<>(this.mc.f_26407825));
         left.add(new WeakReference<>(this.mc.f_28396371));
         this.t.tickAction = () -> {
            this.mc.f_26407825.m_99760164();
            this.mc.m_85741928(null);
            this.mc.m_52715402(new C_95462098());
         };
         this.t.waitMillis(8000L);
      });
      this.t.steps.add(() -> {
         System.gc();
         System.gc();
         this.t.waitMillis(1000L);
      });
      this.t
         .steps
         .add(
            () -> {
               this.t
                  .check(
                     "fixes: no world is kept at the title screen",
                     left.stream().allMatch(w -> w.get() == null),
                     "world " + (left.get(0).get() == null ? "gone" : "kept") + ", player " + (left.get(1).get() == null ? "gone" : "kept")
                  );
               String file = System.getProperty("aetheris.uitest.heap", "");
               if (!file.isEmpty()) {
                  ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class).dumpHeap(file, true);
               }
            }
         );
   }

   private void nextWorld() {
      FixChecks.Arrival a = new FixChecks.Arrival();
      this.t
         .steps
         .add(
            () -> {
               this.t.tickAction = () -> {
                  this.mc.m_98129977().m_45678673("aetheris-uitest-next");
                  this.mc
                     .m_16362034(
                        "aetheris-uitest-next", "aetheris-uitest-next", new C_06007608(4343L, C_36868821.f_11202516, false, false, C_61837504.f_74160535)
                     );
               };
               a.hud = this.mc.f_58088711.f_06955029;
               a.deadline = System.nanoTime() + 60000000000L;
               this.t.waitTicks(2);
            }
         );
      this.t
         .steps
         .add(
            () -> {
               if (this.mc.f_26407825 != null && this.mc.f_28396371 != null && this.mc.f_70816363 == null && this.ground(0) && this.ground(6)) {
                  this.t.noCreatures();
                  this.mc.f_58088711.f_06955029 = true;
                  this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = 0.0F;
                  this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = 15.0F;

                  for (int i = 0; i < 4; i++) {
                     C_54810664 p = new C_54810664(
                        this.mc.f_26407825, new GameProfile(UUID.nameUUIDFromBytes(("aetheris-next-" + i).getBytes(StandardCharsets.UTF_8)), "next" + i)
                     );
                     p.m_03000503(
                        this.mc.f_28396371.f_78826675 + 1.4 * i - 2.1, this.mc.f_28396371.f_31030949, this.mc.f_28396371.f_97691941 + 4.0 + i % 2, 180.0F, 0.0F
                     );
                     p.f_50412996 = p.f_28781883 = p.f_21972499 = p.f_14416847 = 180.0F;
                     this.mc.f_26407825.m_34714727(-900201 - i, p);
                  }

                  a.since = System.nanoTime();
               } else {
                  if (System.nanoTime() < a.deadline) {
                     this.t.again();
                  } else {
                     this.t.check("fixes: from the title screen into the next world", false, shown(this.mc.f_70816363));
                  }
               }
            }
         );
      this.t
         .steps
         .add(
            () -> {
               if (a.since != 0L) {
                  a.frames++;
                  long ms = (System.nanoTime() - a.since) / 1000000L;
                  boolean busy = ArcFrame.screenshotBusy();
                  TerrainCheck.Result r = null;
                  if (!a.ground) {
                     r = TerrainCheck.available(this.mc)
                        ? TerrainCheck.run(this.mc, (int)Math.floor(this.mc.f_28396371.f_78826675) >> 4, (int)Math.floor(this.mc.f_28396371.f_97691941) >> 4, 1)
                        : null;
                     a.ground = r == null ? ms > 1000L : !r.visible.isEmpty() && r.unsettled == 0 && r.differ == 0;
                     if (a.ground || ms > 10000L) {
                        AetherisClient.LOGGER
                           .info("[uitest] fixes: the next world's ground is {} in frame {} after it arrived", a.ground ? "complete" : "NOT complete", a.frames);
                        this.t
                           .check(
                              "fixes: the next world after the title screen has its ground",
                              a.ground,
                              r == null
                                 ? "not looked at"
                                 : r.visible.size() + " sections in sight, " + r.unsettled + " waiting, " + r.differ + " wrong" + r.detail
                           );
                        a.ground = true;
                     }
                  }

                  if (a.ground && !busy) {
                     this.picture(a, "ground");
                     this.t.waitMillis(3000L);
                  } else {
                     if (!busy && a.pictures.size() < 4) {
                        this.picture(a, "first" + (a.pictures.size() + 1));
                     }

                     this.t.again();
                  }
               }
            }
         );
      this.t.steps.add(() -> {
         if (a.since != 0L) {
            this.picture(a, "later");
            this.t.waitMillis(1000L);
         }
      });
      this.t.steps.add(() -> {
         if (a.since != 0L) {
            for (int i = 0; i < 4; i++) {
               this.mc.f_26407825.m_89704395(-900201 - i);
            }

            this.t.waitTicks(5);
         }
      });
      this.t.steps.add(() -> {
         if (a.since != 0L) {
            this.picture(a, "empty");
            this.t.waitMillis(1500L);
         }
      });
      this.t
         .steps
         .add(
            () -> {
               this.mc.f_58088711.f_06955029 = a.hud;
               if (a.since != 0L) {
                  int n = a.pictures.size();
                  BufferedImage later = ImageIO.read(a.pictures.get(n - 2));
                  BufferedImage empty = ImageIO.read(a.pictures.get(n - 1));

                  for (int i = 0; i < n - 2; i++) {
                     double[] s = shares(ImageIO.read(a.pictures.get(i)), later, empty);
                     String detail = String.format(
                        Locale.ROOT,
                        "the players cover %.1f%% of the picture, %.0f%% of that is there, and %.0f%% of the ground",
                        100.0 * s[0],
                        100.0 * s[1],
                        100.0 * s[2]
                     );
                     AetherisClient.LOGGER.info("[uitest] fixes: {}: {}", a.pictures.get(i).getName(), detail);
                     if (i == n - 3) {
                        this.t
                           .check(
                              "fixes: the first picture with the next world's ground shows it, and the players nearby",
                              s[0] > 0.01 && s[1] > 0.7 && s[2] > 0.95,
                              detail
                           );
                     }
                  }
               }
            }
         );
   }

   private boolean ground(int blocksAhead) {
      return !this.mc.f_26407825.m_64558657(new C_32594356(this.mc.f_28396371.f_78826675, 3.0, this.mc.f_28396371.f_97691941 + blocksAhead));
   }

   private void picture(FixChecks.Arrival a, String name) {
      File file = new File(new File(this.mc.f_25803373, "screenshots"), "uitest-next-" + a.pictures.size() + "-" + name + ".png");
      file.delete();
      a.pictures.add(file);
      AetherisClient.LOGGER.info("[uitest] fixes: picture {} of frame {}", file.getName(), a.frames);
      this.t.shot(file.getName());
   }

   private static double[] shares(BufferedImage picture, BufferedImage later, BufferedImage empty) {
      int w = later.getWidth();
      int h = later.getHeight();
      int all = 0;
      int covered = 0;
      int shown = 0;
      int cells = 0;
      int same = 0;

      for (int y = 0; y < h; y += 2) {
         for (int x = 0; x < w; x += 2) {
            all++;
            if (apart(later.getRGB(x, y), empty.getRGB(x, y)) > 24) {
               covered++;
               shown += apart(picture.getRGB(x, y), later.getRGB(x, y)) < apart(picture.getRGB(x, y), empty.getRGB(x, y)) ? 1 : 0;
            }
         }
      }

      for (int y = h * 3 / 4; y + 16 <= h; y += 16) {
         for (int xx = 0; xx + 16 <= w; xx += 16) {
            cells++;
            same += apart(mean(picture, xx, y), mean(later, xx, y)) <= 16 ? 1 : 0;
         }
      }

      return new double[]{(double)covered / all, covered == 0 ? 0.0 : (double)shown / covered, (double)same / cells};
   }

   private static int mean(BufferedImage image, int x0, int y0) {
      int r = 0;
      int g = 0;
      int b = 0;

      for (int p : image.getRGB(x0, y0, 16, 16, null, 0, 16)) {
         r += p >> 16 & 0xFF;
         g += p >> 8 & 0xFF;
         b += p & 0xFF;
      }

      return r / 256 << 16 | g / 256 << 8 | b / 256;
   }

   private static int apart(int a, int b) {
      return Math.max(Math.abs((a >> 16 & 0xFF) - (b >> 16 & 0xFF)), Math.max(Math.abs((a >> 8 & 0xFF) - (b >> 8 & 0xFF)), Math.abs((a & 0xFF) - (b & 0xFF))));
   }

   private static final class Arrival {
      long deadline;
      long since;
      int frames;
      boolean ground;
      boolean hud;
      final List<File> pictures = new ArrayList<>();
   }

   private static final class ClientField extends MenuScreen {
      ClientField() {
         super(null);
      }

      @Override
      protected String title() {
         return "Input method";
      }

      @Override
      protected void build() {
         this.headerField = new MenuKit.Field("Search", "search");
         this.headerField.focused = true;
      }

      @Override
      protected void drawContent(Widgets.Ctx c) {
      }

      String typed() {
         return this.headerField == null ? null : this.headerField.text;
      }
   }

   private static final class SilentChat extends C_63704535 {
      @Override
      public void m_06756082(String msg) {
         AetherisClient.LOGGER.info("[uitest] fixes: Enter closed the chat, nothing is sent");
      }

      @Override
      public void m_74071746(String msg, boolean addToChat) {
         this.m_06756082(msg);
      }
   }
}
