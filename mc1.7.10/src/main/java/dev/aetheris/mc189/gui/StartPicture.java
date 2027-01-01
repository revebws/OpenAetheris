package dev.aetheris.mc189.gui;

import dev.aetheris.core.ClientSettings;
import dev.aetheris.core.Daylight;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.TextureMirror;
import dev.aetheris.mc189.startup.StartupTimeline;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.unmapped.C_88095733;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

public final class StartPicture {
   private static final int HEAD = 32;
   private static final int MOST = 4096;
   static final float HALF = 0.6F;
   static final float HORIZON = 0.63F;
   private static final long STEP_NS = 50000000L;
   private static final int STEP_TIMES = 40;
   private static final long END_NS = 1500000000L;
   private static final int[] TEXTURES = new int[2];
   private static float aspect = 1.6F;
   private static Daylight.Moment end;
   private static int usualMs;
   private static long drawnAt;
   private static long took;
   private static int frames;
   private static long all;
   private static Thread thread;
   private static StartPicture.Pictures pictures;
   private static boolean loading;
   private static long screenAt;
   private static float shareThen;
   private static boolean ended;

   private StartPicture() {
   }

   private static Path file() {
      String data = System.getenv("AETHERIS_LAUNCHER_DATA");

      try {
         return System.getProperty("aetheris.launch.picture") != null && data != null && !data.isEmpty() ? Paths.get(data, "cache", "start-picture.bin") : null;
      } catch (InvalidPathException var2) {
         return null;
      }
   }

   static StartPicture.Pictures read(Path file) throws IOException {
      Object width;
      try (FileChannel in = FileChannel.open(file, StandardOpenOption.READ)) {
         ByteBuffer head = ByteBuffer.allocate(32).order(ByteOrder.LITTLE_ENDIAN);

         while (head.hasRemaining() && in.read(head) >= 0) {
         }

         if (!head.hasRemaining() && new String(head.array(), 0, 8, StandardCharsets.US_ASCII).equals("AESTART1")) {
            int widthx = head.getInt(8);
            int height = head.getInt(12);
            int from = head.getInt(16);
            int to = head.getInt(20);
            int share = head.getInt(24);
            ClientSettings.MenuView[] views = new ClientSettings.MenuView[]{
               ClientSettings.MenuView.NIGHT, ClientSettings.MenuView.MORNING, ClientSettings.MenuView.DAY, ClientSettings.MenuView.EVENING
            };
            if (widthx >= 1
               && height >= 1
               && widthx <= 4096
               && height <= 4096
               && in.size() == 32L + 8L * widthx * height
               && from >= 0
               && from < views.length
               && to >= 0
               && to < views.length
               && share >= 0
               && share < 12) {
               int[][] pictures = new int[2][widthx * height];
               ByteBuffer b = ByteBuffer.allocateDirect(4 * widthx * height).order(ByteOrder.LITTLE_ENDIAN);

               for (int i = 0; i < 2; i++) {
                  b.clear();

                  while (b.hasRemaining() && in.read(b) >= 0) {
                  }

                  if (b.hasRemaining()) {
                     return null;
                  }

                  b.flip();
                  b.asIntBuffer().get(pictures[i]);
               }

               return new StartPicture.Pictures(widthx, height, new Daylight.Moment(views[from], views[to], share), head.getInt(28), pictures[0], pictures[1]);
            }

            return null;
         }

         width = null;
      }

      return (StartPicture.Pictures)width;
   }

   public static void early() {
      Path file = file();
      if (file != null && pictures == null && Boolean.getBoolean("aetheris.launch.picture")) {
         long from = System.nanoTime();

         try {
            pictures = read(file);
         } catch (RuntimeException | IOException var11) {
            AetherisClient.LOGGER.info("No picture for the loading screen: {}", var11.toString());
         }

         if (pictures != null) {
            from = part("read", from);
            StartPicture.Pictures p = pictures;
            aspect = (float)p.width / p.height;
            usualMs = p.usualMs;
            GL11.glPushAttrib(1048575);
            GL11.glViewport(0, 0, Display.getWidth(), Display.getHeight());
            GL11.glMatrixMode(5889);
            GL11.glPushMatrix();
            GL11.glLoadIdentity();
            GL11.glOrtho(0.0, 1.0, 1.0, 0.0, -1.0, 1.0);
            GL11.glMatrixMode(5888);
            GL11.glPushMatrix();
            GL11.glLoadIdentity();
            GL11.glEnable(3553);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            IntBuffer pixels = ByteBuffer.allocateDirect(4 * p.night.length).order(ByteOrder.nativeOrder()).asIntBuffer();
            float[] at = place(Display.getWidth(), Display.getHeight());

            for (int i = 0; i < 2; i++) {
               pixels.clear();
               pixels.put(i == 0 ? p.night : p.after).flip();
               int texture = GL11.glGenTextures();
               GL11.glBindTexture(3553, texture);
               GL11.glTexParameteri(3553, 10241, 9729);
               GL11.glTexParameteri(3553, 10240, 9729);
               GL11.glTexImage2D(3553, 0, 32856, p.width, p.height, 0, 32993, 33639, pixels);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, i == 0 ? 1.0F : Daylight.dawn(StartupTimeline.sinceProcess(), usualMs));
               GL11.glBegin(7);

               for (int corner = 0; corner < 4; corner++) {
                  boolean right = corner == 1 || corner == 2;
                  boolean lower = corner < 2;
                  GL11.glTexCoord2f(right ? 1.0F - at[0] : at[0], lower ? at[2] : at[1]);
                  GL11.glVertex2f(right ? 1.0F : 0.0F, lower ? 1.0F : 0.0F);
               }

               GL11.glEnd();
               GL11.glBindTexture(3553, 0);
               GL11.glDeleteTextures(texture);
            }

            GL11.glPopMatrix();
            GL11.glMatrixMode(5889);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            from = part("draw", from);
            Display.update(false);
            part("window", from);
         }
      }
   }

   private static long part(String name, long from) {
      long now = System.nanoTime();
      StartupTimeline.phase("startPicture." + name, (now - from) / 1000L);
      return now;
   }

   public static boolean show(Minecraft mc) {
      StartPicture.Pictures p = pictures;
      if (p != null && end == null) {
         long from = System.nanoTime();
         pictures = null;
         thread = Thread.currentThread();

         for (int i = 0; i < 2; i++) {
            TEXTURES[i] = C_88095733.m_92095050();
            C_88095733.m_31360690(TEXTURES[i], p.width, p.height);
            C_88095733.m_59643096(new int[][]{i == 0 ? p.night : p.after}, p.width, p.height, 0, 0, true, true);
         }

         end = p.end;
         loading = true;
         from = part("textures", from);
         frame(mc);
         part("first", from);
         return true;
      } else {
         return false;
      }
   }

   public static void step() {
      if (loading && System.nanoTime() - drawnAt > Math.max(50000000L, 40L * took) && Thread.currentThread() == thread) {
         int bound = TextureMirror.active ? TextureMirror.boundNow() : GL11.glGetInteger(32873);
         frame(Minecraft.m_20213497());
         GlStateManager.bindTexture(bound);
      }
   }

   private static void frame(Minecraft mc) {
      long from = System.nanoTime();
      GlStateManager.viewport(0, 0, mc.f_31800787, mc.f_74192110);
      GlStateManager.clearColor(0.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.clear(16640);
      GlStateManager.matrixMode(5889);
      GlStateManager.loadIdentity();
      GlStateManager.ortho(0.0, 1.0, 1.0, 0.0, -1.0, 1.0);
      GlStateManager.matrixMode(5888);
      GlStateManager.loadIdentity();
      GlStateManager.disableLighting();
      GlStateManager.disableFog();
      GlStateManager.enableTexture2D();
      draw(mc, 1, 1, Daylight.dawn(StartupTimeline.sinceProcess(), usualMs));
      mc.updateDisplay();
      drawnAt = System.nanoTime();
      all = all + (drawnAt - from);
      if (frames++ > 0) {
         took = drawnAt - from;
      }
   }

   static boolean active() {
      return end != null && !ended;
   }

   static Daylight.Moment end() {
      return end;
   }

   static void draw(Minecraft mc, int width, int height) {
      long now = System.nanoTime();
      loading = false;
      if (screenAt == 0L) {
         screenAt = now;
         shareThen = Daylight.dawn(StartupTimeline.sinceProcess(), usualMs);
      }

      draw(mc, width, height, shareThen + (1.0F - shareThen) * Widgets.ease(Math.min(1.0F, (float)(now - screenAt) / 1.5E9F)));
   }

   static float seen(float window) {
      return 1.2F / Math.max(aspect, window);
   }

   private static float[] place(int width, int height) {
      float window = (float)width / Math.max(1, height);
      float whole = 1.2F / aspect;
      float seen = seen(window);
      float top = 0.63F * (1.0F - seen / whole);
      return new float[]{(1.0F - seen * window / 1.2F) / 2.0F, top, top + seen / whole};
   }

   private static void draw(Minecraft mc, int width, int height, float share) {
      float[] at = place(mc.f_31800787, mc.f_74192110);
      float side = at[0];
      float top = at[1];
      float bottom = at[2];
      GlStateManager.disableDepth();
      GlStateManager.depthMask(false);
      GlStateManager.disableAlpha();
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);

      for (int i = 0; i < 2; i++) {
         GlStateManager.color(1.0F, 1.0F, 1.0F, i == 0 ? 1.0F : share);
         GlStateManager.bindTexture(TEXTURES[i]);
         WorldRenderer buffer = Tessellator.getInstance().getWorldRenderer();
         buffer.begin(7, DefaultVertexFormats.POSITION_TEX);
         buffer.pos(0.0, height, 0.0).tex(side, bottom).endVertex();
         buffer.pos(width, height, 0.0).tex(1.0F - side, bottom).endVertex();
         buffer.pos(width, 0.0, 0.0).tex(1.0F - side, top).endVertex();
         buffer.pos(0.0, 0.0, 0.0).tex(side, top).endVertex();
         Tessellator.getInstance().draw();
      }

      GlStateManager.disableBlend();
      GlStateManager.enableAlpha();
      GlStateManager.depthMask(true);
      GlStateManager.enableDepth();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   static void free() {
      if (active()) {
         ended = true;

         for (int texture : TEXTURES) {
            C_88095733.m_63913887(texture);
         }
      }
   }

   public static void started(long ms) {
      loading = false;
      if (frames > 0) {
         StartupTimeline.phase("startPicture." + frames + "frames", all / 1000L);
      }

      Path file = file();
      if (file != null) {
         boolean landscape = MenuSwap.title() && Panorama.enabled() && !Panorama.ofTheGame(Minecraft.m_20213497());
         Thread writer = new Thread(
            () -> {
               try {
                  Files.write(
                     file.resolveSibling("start-picture.ms"),
                     String.format(Locale.ROOT, "%d %s%n", ms, landscape ? "landscape" : "other").getBytes(StandardCharsets.US_ASCII)
                  );
               } catch (RuntimeException | IOException var5) {
                  AetherisClient.LOGGER.info("The length of the start is not noted: {}", var5.toString());
               }
            },
            "Aetheris start time"
         );
         writer.setDaemon(true);
         writer.start();
      }
   }

   record Pictures(int width, int height, Daylight.Moment end, int usualMs, int[] night, int[] after) {
   }
}
