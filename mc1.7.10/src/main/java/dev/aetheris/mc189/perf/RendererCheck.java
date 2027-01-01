package dev.aetheris.mc189.perf;

import dev.aetheris.arc.api.ArcOptions;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class RendererCheck {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final String HANDED = "aetheris.renderer.asked";
   private static boolean done;
   private static String unavailable;
   private static boolean d3d12;
   private static String withoutD3d12;
   private static FutureTask<String[]> early;
   private static String earlyAsked;
   private static RendererCheck.OpenGl openGl;

   private RendererCheck() {
   }

   static synchronized void begin() {
      if (early == null
         && !done
         && PerfMixinPlugin.perfEnabled()
         && !"false".equalsIgnoreCase(System.getProperty("aetheris.opt.earlyprobe"))
         && System.getProperty("aetheris.renderer.failtest") == null
         && Runtime.version().feature() >= 22
         && Opt.arcFullAsked()
         && !Opt.vulkanFullAsked()) {
         try {
            boolean pack = RendererStart.shaderPack() != null;
            if (Opt.d3d12Asked() && pack) {
               return;
            }

            String what = Opt.d3d12Asked() ? "d3d12" : (Opt.autoAsked() && !pack ? "auto" : "d3d11");
            if (System.getProperties().remove("aetheris.renderer.asked") instanceof Object[] handed && what.equals(handed[0])) {
               earlyAsked = what;
               early = (FutureTask<String[]>)handed[1];
               return;
            }

            List<Callable<String[]>> asked = early(what);
            FutureTask<String[]> question = new FutureTask<>(asked.get(0));
            openGl = new RendererCheck.OpenGl(question, "false".equalsIgnoreCase(System.getProperty("aetheris.opt.earlygl")) ? null : asked.get(1));
            Thread t = new Thread(openGl, "Aetheris renderer check");
            t.setDaemon(true);
            t.start();
            early = question;
            earlyAsked = what;
         } catch (LinkageError | Exception var5) {
         }
      }
   }

   static synchronized void handOver() {
      if (early != null) {
         System.getProperties().put("aetheris.renderer.asked", new Object[]{earlyAsked, early});
      }
   }

   private static List<Callable<String[]>> early(String asked) throws ReflectiveOperationException {
      return (List<Callable<String[]>>)factory()
         .getMethod("early", ArcOptions.class, String.class, boolean.class)
         .invoke(null, options(), asked, !"false".equalsIgnoreCase(System.getProperty("aetheris.opt.earlydevice")));
   }

   public static String openGlWarm() {
      RendererCheck.OpenGl g = openGl;
      if (g != null && g.warm != null) {
         return g.nanos == 0L
            ? " (loading it early still goes on)"
            : (g.failure != null ? " (not loaded early: " + g.failure + ")" : " (loaded early in " + g.nanos / 1000000L + " ms)");
      } else {
         return "";
      }
   }

   private static Class<?> factory() throws ClassNotFoundException {
      return Class.forName("dev.aetheris.arc.ArcFactory", true, RendererCheck.class.getClassLoader());
   }

   private static ArcOptions options() {
      ArcOptions o = new ArcOptions();
      String dll = System.getProperty("aetheris.arc.dll");
      if (dll != null && !dll.isEmpty()) {
         o.dllOverride = Path.of(dll);
      }

      o.info = LOGGER::info;
      return o;
   }

   private static String[] early(String asked, String name) {
      if (early != null && asked.equals(earlyAsked) && !Opt.vulkanFullAsked()) {
         try {
            long t0 = System.nanoTime();
            String[] answer = early.get();
            LOGGER.info("[arc] {} probe: {} (waited {} ms)", name, answer[1], (System.nanoTime() - t0) / 1000000L);
            return answer;
         } catch (InterruptedException var5) {
            Thread.currentThread().interrupt();
         } catch (ExecutionException var6) {
            LOGGER.warn("[renderer] asked again: {}", var6.getCause().toString());
         }
      }

      return null;
   }

   private static String ask(String probe, String asked, String name) throws ReflectiveOperationException {
      String[] answer = early(asked, name);
      return answer != null ? answer[0] : (String)factory().getMethod(probe, ArcOptions.class).invoke(null, options());
   }

   private static String automatic() throws ReflectiveOperationException {
      String[] answer = early("auto", "automatic");
      if (answer == null) {
         answer = (String[])factory().getMethod("automatic", ArcOptions.class).invoke(null, options());
         LOGGER.info("[arc] automatic probe: {}", answer[1]);
      }

      d3d12 = "1".equals(answer[2]);
      return answer[0];
   }

   public static synchronized String arcUnavailable() {
      if (!done) {
         done = true;
         if (Opt.arcFullAsked()) {
            unavailable = check();
            if (unavailable != null) {
               LOGGER.warn("[renderer] {} renderer unavailable ({}): this session renders with OpenGL", RendererStart.choice().flag(), unavailable);
            }
         }
      }

      return unavailable;
   }

   public static synchronized boolean d3d12() {
      return arcUnavailable() == null && d3d12;
   }

   public static synchronized String withoutD3d12() {
      return withoutD3d12;
   }

   public static synchronized void noD3d12(String why) {
      d3d12 = false;
      if (withoutD3d12 == null) {
         withoutD3d12 = why;
         LOGGER.warn("[renderer] DirectX 12 could not be used ({}): this session renders with DirectX 11", why);
      }
   }

   private static String check() {
      String failTest = System.getProperty("aetheris.renderer.failtest");
      if (failTest != null && !"late".equals(failTest) && !failTest.startsWith("d3d12")) {
         return "test: " + (failTest.isEmpty() ? "forced" : failTest);
      } else {
         String lwjgl = LwjglCheck.foreign();
         if (lwjgl != null) {
            return lwjgl;
         } else {
            int feature = Runtime.version().feature();
            if (feature < 22) {
               return "Java " + feature + " (needs 22+)";
            } else {
               String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
               if (!os.startsWith("windows") && !os.startsWith("linux")) {
                  return "neither Windows nor Linux";
               } else {
                  for (String opt : new String[]{"d3d11frame", "texmirror", "arc", "compat", "matrices", "arcterrain"}) {
                     if (!Opt.enabled(opt)) {
                        return "opt " + opt + " disabled";
                     }
                  }

                  for (String prop : new String[]{"aetheris.arcframe.texmirror", "aetheris.arcframe.own", "aetheris.arcframe.terrain"}) {
                     if (!PerfConfig.bool(prop, true)) {
                        return prop + "=false";
                     }
                  }

                  try {
                     if (Opt.d3d12Asked()) {
                        String why = "d3d12".equals(failTest)
                           ? "test: d3d12"
                           : (
                              RendererStart.shaderPack() != null
                                 ? "the game started with a shader pack, and those need DirectX 11. Your choice stays and counts again when no pack is on"
                                 : ask("d3d12Unavailable", "d3d12", "D3D12")
                           );
                        if (why == null) {
                           d3d12 = true;
                           return null;
                        }

                        noD3d12(why);
                     }

                     return Opt.autoAsked() && failTest == null && RendererStart.shaderPack() == null
                        ? automatic()
                        : ask(Opt.vulkanFullAsked() ? "vkUnavailable" : "d3d11Unavailable", "d3d11", "D3D11");
                  } catch (InvocationTargetException var8) {
                     return "ARC unavailable: " + var8.getCause();
                  } catch (LinkageError | ReflectiveOperationException var9) {
                     return "ARC unavailable: " + var9;
                  }
               }
            }
         }
      }
   }

   private static final class OpenGl implements Runnable {
      private final Runnable first;
      private final Callable<String[]> warm;
      private volatile long nanos;
      private volatile String failure;

      OpenGl(Runnable first, Callable<String[]> warm) {
         this.first = first;
         this.warm = warm;
      }

      @Override
      public void run() {
         this.first.run();
         if (this.warm != null) {
            long t0 = System.nanoTime();

            try {
               this.failure = this.warm.call()[0];
            } catch (Throwable var4) {
               this.failure = "failed";
            }

            this.nanos = System.nanoTime() - t0;
         }
      }
   }
}
