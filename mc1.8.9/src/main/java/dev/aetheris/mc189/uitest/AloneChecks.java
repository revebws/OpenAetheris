package dev.aetheris.mc189.uitest;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.perf.Opt;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_76792751.C_92207510;

public final class AloneChecks {
   static final Set<String> NAMES = Set.of(
      "VSync on D3D11: sync interval 1, every frame presented",
      "Zoom: at 25% speed the zoom is still easing in after 0.25 s",
      "Zoom: at 400% speed the zoom has settled within 0.25 s",
      "screens without a world follow the display refresh rate instead of vanilla's 30 FPS"
   );
   static final String NUMBERS = "cost: ";
   private static final boolean BESIDE = "check".equals(System.getenv("AETHERIS_LOCK_KIND"));
   private static final boolean ONLY = "alone".equals(System.getProperty("aetheris.uitest.only"));
   private static final JsonArray LEFT = new JsonArray();
   private static final List<UiTestController.Step> KEPT = new ArrayList<>();
   private static int from;

   private AloneChecks() {
   }

   static boolean leaves(String name, String detail) {
      if (BESIDE && (NAMES.contains(name) || name.startsWith("cost: "))) {
         AetherisClient.LOGGER.info("[uitest] ALONE {} - {}", name, detail);
         JsonObject o = new JsonObject();
         o.addProperty("name", name);
         o.addProperty("detail", detail);
         o.addProperty("group", System.getProperty("aetheris.uitest.only", ""));
         LEFT.add(o);
         return true;
      } else {
         return false;
      }
   }

   static String report(JsonObject root) {
      root.addProperty("run", System.getProperty("aetheris.uitest.run", ""));
      root.addProperty("beside", BESIDE);
      root.addProperty("renderer", ArcFrame.active() ? ArcFrame.describeRenderer() : "OpenGL");
      root.add("alone", LEFT);
      return BESIDE ? ", " + LEFT.size() + " alone (not judged)" : "";
   }

   public static void refuse() {
      if (BESIDE) {
         String only = System.getProperty("aetheris.uitest.only", "");
         String why = null;

         for (String p : new String[]{
            "aetheris.bench",
            "aetheris.fpslog",
            "aetheris.chunkbench",
            "aetheris.chunkprobe",
            "aetheris.rawinput.test",
            "aetheris.renderer.test",
            "aetheris.d3d11probe.test"
         }) {
            if (System.getProperty(p) != null) {
               why = p;
            }
         }

         if (System.getProperty("aetheris.renderer", "").endsWith("probe")) {
            why = "the window probe";
         } else if (ONLY
            || List.of(only.split(",")).contains("cost")
            || List.of(only.split(",")).contains("features-cost")
            || List.of(only.split(",")).contains("switchlag")) {
            why = "aetheris.uitest.only=" + only;
         } else if (Opt.vulkanFullAsked()) {
            why = "the Vulkan renderer";
         } else if ("igpu".equals(System.getenv("AETHERIS_LOCK_GPU")) && !Opt.arcFullAsked()) {
            why = "OpenGL on the integrated GPU (it draws on the desktop's)";
         }

         if (why != null) {
            AetherisClient.LOGGER.error("[uitest] {} does not run in a --check ticket: queue it without --check", why);
            Runtime.getRuntime().halt(4);
         }
      }
   }

   static void fromVsync(UiTestController t) {
      from(t, () -> {
         limit(0.0F);
         Minecraft.m_20213497().m_52715402(null);
         t.waitMillis(1000L);
      });
   }

   static void fromZoom(UiTestController t) {
      from(t, () -> {
         limit(C_92207510.f_94800606.m_82024153());
         Minecraft.m_20213497().m_52715402(null);
         Features.ZOOM.resetSettings();
         t.waitTicks(3);
      });
   }

   static void fromTitle(UiTestController t) {
      from(t, () -> {
         t.tickAction = () -> {
            Minecraft mc = Minecraft.m_20213497();
            mc.f_26407825.m_99760164();
            mc.m_85741928(null);
            mc.m_52715402(new C_95462098());
         };
         t.waitTicks(20);
      });
   }

   private static void limit(float value) {
      Minecraft.m_20213497().f_58088711.m_87206674(C_92207510.f_94800606, value);
   }

   private static void from(UiTestController t, UiTestController.Step needs) {
      if (ONLY) {
         KEPT.add(needs);
         from = t.steps.size();
      }
   }

   static void to(UiTestController t) {
      if (ONLY) {
         KEPT.addAll(t.steps.subList(from, t.steps.size()));
      }
   }

   static void keep(UiTestController t) {
      if (ONLY) {
         UiTestController.Step first = t.steps.get(0);
         t.steps.clear();
         t.steps.add(first);
         t.steps.addAll(KEPT);
      }
   }
}
