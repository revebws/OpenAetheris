package dev.aetheris.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class RendererChoice {
   public static final String FILE = "aetheris/renderer-choice.json";
   static final boolean WINDOWS = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows");
   private final Path file;
   private final boolean fixed;
   private final String flag;
   private RendererChoice.Renderer chosen;
   private long at;

   private RendererChoice(Path file, boolean fixed, String flag, RendererChoice.Renderer chosen, long at) {
      this.file = file;
      this.fixed = fixed;
      this.flag = flag;
      this.chosen = chosen;
      this.at = at;
   }

   public static RendererChoice atStart(String flag, String flagAt, Path gameDir) {
      return atStart(flag, flagAt, gameDir, WINDOWS);
   }

   static RendererChoice atStart(String flag, String flagAt, Path gameDir, boolean windows) {
      String given = flag == null ? "" : flag.trim();
      Path file = gameDir == null ? null : gameDir.resolve("aetheris/renderer-choice.json");
      if (flagAt != null) {
         RendererChoice.Renderer r = RendererChoice.Renderer.byFlag(given);
         return new RendererChoice(file, r == null, given, r == null ? RendererChoice.Renderer.OPENGL : r, number(flagAt));
      } else if (!given.isEmpty()) {
         RendererChoice.Renderer r = RendererChoice.Renderer.byFlag(given);
         return new RendererChoice(file, true, given, r == null ? RendererChoice.Renderer.OPENGL : r, 0L);
      } else {
         JsonObject o = file == null ? null : new StoredFile(file).readJson(5);
         RendererChoice.Renderer r = o == null ? null : RendererChoice.Renderer.byId(text(o.get("renderer")), windows);
         return new RendererChoice(
            file, false, r == null ? "" : r.flag, r == null ? RendererChoice.Renderer.OPENGL : r, o == null ? 0L : number(text(o.get("at")))
         );
      }
   }

   public String flag() {
      return this.flag;
   }

   public boolean fixed() {
      return this.fixed;
   }

   public RendererChoice.Renderer chosen() {
      return this.chosen;
   }

   public String label(RendererChoice.Renderer running) {
      if (this.fixed) {
         RendererChoice.Renderer r = RendererChoice.Renderer.byFlag(this.flag);
         return (r == null ? this.flag : r.label) + ", set by a launch option";
      } else {
         return this.chosen.label
            + (this.chosen.flag.equalsIgnoreCase(this.flag) ? (this.chosen == running ? "" : ", now " + running.label) : ", after a restart");
      }
   }

   public void choose(RendererChoice.Renderer r, long nowMillis) {
      if (!this.fixed && this.file != null && r != this.chosen) {
         this.chosen = r;
         this.at = Math.max(nowMillis, this.at + 1L);
         JsonObject o = new JsonObject();
         o.addProperty("renderer", r.id);
         o.addProperty("at", this.at);
         StoredFile.of(this.file).writeLater(o + "\n");
      }
   }

   private static String text(JsonElement e) {
      return e != null && e.isJsonPrimitive() ? e.getAsString() : "";
   }

   private static long number(String s) {
      try {
         return Math.max(0L, Long.parseLong(s.trim()));
      } catch (NumberFormatException var2) {
         return 0L;
      }
   }

   public static enum Renderer {
      AUTO("auto", "auto", "Automatic"),
      OPENGL("opengl", "", "OpenGL"),
      DX11("dx11", "d3d11", RendererChoice.WINDOWS ? "DirectX 11" : "DirectX 11 (experimental)"),
      DX12("dx12", "d3d12", "DirectX 12"),
      VULKAN("vulkan", "vulkan", "Vulkan (experimental)");

      public final String id;
      public final String flag;
      public final String label;

      private Renderer(String id, String flag, String label) {
         this.id = id;
         this.flag = flag;
         this.label = label;
      }

      public static List<RendererChoice.Renderer> offered() {
         return offered(RendererChoice.WINDOWS);
      }

      static List<RendererChoice.Renderer> offered(boolean windows) {
         return Collections.unmodifiableList(windows ? Arrays.asList(AUTO, DX11, DX12, OPENGL) : Arrays.asList(OPENGL, DX11, VULKAN));
      }

      static RendererChoice.Renderer byId(String id, boolean windows) {
         if (windows && VULKAN.id.equals(id)) {
            return DX12;
         } else {
            for (RendererChoice.Renderer r : offered(windows)) {
               if (r.id.equals(id)) {
                  return r;
               }
            }

            return null;
         }
      }

      public static RendererChoice.Renderer byFlag(String flag) {
         if (OPENGL.id.equalsIgnoreCase(flag)) {
            return OPENGL;
         } else {
            for (RendererChoice.Renderer r : values()) {
               if (r.flag.equalsIgnoreCase(flag)) {
                  return r;
               }
            }

            return null;
         }
      }

      public RendererChoice.Renderer next() {
         List<RendererChoice.Renderer> all = offered();
         return all.get((all.indexOf(this) + 1) % all.size());
      }
   }
}
