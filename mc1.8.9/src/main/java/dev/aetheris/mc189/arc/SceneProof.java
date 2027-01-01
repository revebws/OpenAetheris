package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.compat.CompatGl;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.unmapped.C_37925375;

final class SceneProof {
   static boolean done;
   private static final List<String> SEEN = new ArrayList<>();
   private static final List<String> UNSEEN = new ArrayList<>();

   private SceneProof() {
   }

   static boolean state() {
      done = true;
      C_37925375.m_46595713();
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      long[] before = HoloSkip.Snap.take();
      cap("blend", 3042);
      kind("blend function", "blendSrcRgb", () -> CompatGl.blendFunc(776, 776));
      kind("blend function of alpha", "blendSrcAlpha", () -> CompatGl.blendAlpha(50856712));
      kind("blend equation", "blendEquation", () -> CompatGl.blendEquation(32779));
      kind("colour", "color", () -> CompatGl.color(0.1F, 0.2F, 0.3F, 0.4F));
      CompatGl.color(1.0F, 1.0F, 1.0F, 1.0F);
      kind("colour mask", "caps", () -> CompatGl.colorMask(false, true, false, true), () -> CompatGl.colorMask(true, false, true, false));
      cap("alpha test", 3008);
      kind("alpha function", "alphaFunc", () -> CompatGl.alphaFunc(512, 0.77F), () -> CompatGl.alphaFunc(513, 0.77F));
      kind("alpha reference", "alphaRef", () -> CompatGl.alphaFunc(512, 0.77F));
      cap("depth test", 2929);
      kind("depth function", "depthFunc", () -> CompatGl.depthFunc(512));
      kind("depth mask", "caps", () -> CompatGl.depthMask(false), () -> CompatGl.depthMask(true));
      cap("cull", 2884);
      kind("cull face", "cullFace", () -> CompatGl.cullFace(1028), () -> CompatGl.cullFace(1029));
      cap("polygon offset on", 32823);
      kind("polygon offset", "polygonFactor", () -> CompatGl.polygonOffset(5.5F, 6.5F));
      cap("lighting", 2896);
      cap("light 0", 16384);
      cap("light 1", 16385);
      kind("light", "light", () -> CompatGl.lightv(16384, 4609, new float[]{0.11F, 0.22F, 0.33F, 0.44F}));
      kind("ambient light", "sceneAmbient", () -> CompatGl.lightModelv(2899, new float[]{0.11F, 0.22F, 0.33F, 0.44F}));
      cap("colour material", 2903);
      cap("normalize", 2977);
      cap("rescale normal", 32826);
      kind("normal", "normal", () -> CompatGl.normal(0.1F, 0.2F, 0.3F));
      kind("shade model", "caps", () -> CompatGl.shadeModel(7424), () -> CompatGl.shadeModel(7425));
      kind("texture unit", "activeUnit", () -> CompatGl.activeTexture(33984), () -> CompatGl.activeTexture(33985));
      cap("texture on", 3553);
      kind("texture", "bound", () -> CompatGl.bindTexture(3553, 987654));
      kind("texture environment", "texEnvMode", () -> CompatGl.texEnvi(8960, 8704, 260));
      kind("combiner", "combiner", () -> CompatGl.texEnvi(8960, 34161, 260), () -> CompatGl.texEnvi(8960, 34161, 8448));
      kind("combiner constant", "envColor", () -> CompatGl.texEnvColor(8960, 0.11F, 0.22F, 0.33F, 0.44F));
      kind("texture coordinates", "texCoord0", () -> CompatGl.texCoord(0, 3.5F, 5.5F));
      kind("lightmap coordinates", "texCoord1", () -> CompatGl.texCoord(1, 3.5F, 5.5F));
      cap("fog", 2912);
      kind("fog mode", "fogMode", () -> CompatGl.fogi(2917, 2048), () -> CompatGl.fogi(2917, 9729));
      kind("fog range", "fogStart", () -> CompatGl.fogf(2915, 123.5F));
      kind("fog density", "fogDensity", () -> CompatGl.fogf(2914, 0.77F));
      kind("fog colour", "fogColor", () -> CompatGl.fogv(2918, new float[]{0.11F, 0.22F, 0.33F, 0.44F}));
      cap("scissor on", 3089);
      kind("viewport", "viewport", () -> CompatGl.viewport(1, 2, 3, 4));
      cap("logic operation", 3058);
      kind("line width", "lineWidth", () -> CompatGl.lineWidth(7.5F));
      kind("matrix mode", "matrixMode", () -> CompatGl.matrixMode(5888), () -> CompatGl.matrixMode(5889));
      matrix("model view", "modelview", 5888);
      matrix("projection", "projection", 5889);
      matrix("texture matrix", "texture", 5890);
      Set<String> left = HoloSkip.Snap.differing(before, HoloSkip.Snap.take());
      left.removeIf(n -> n.contains("attribMask"));
      AetherisClient.LOGGER
         .info(
            "[tickscene] check: {} values of GL state compared after each entity; a change is seen in {} kinds: {}",
            before.length,
            SEEN.size(),
            String.join(", ", SEEN)
         );
      if (UNSEEN.isEmpty() && left.isEmpty()) {
         return true;
      } else {
         AetherisClient.LOGGER.warn("[tickscene] check: a change is NOT seen in {}; not put back: {}", UNSEEN, left);
         return false;
      }
   }

   private static void cap(String name, int cap) {
      kind(name, "caps", () -> CompatGl.enable(cap, true), () -> CompatGl.enable(cap, false));
   }

   private static void kind(String name, String field, Runnable... changes) {
      CompatGl.pushAttrib(-1);
      boolean seen = seen(field, changes);
      CompatGl.popAttrib();
      (seen ? SEEN : UNSEEN).add(name);
   }

   private static void matrix(String name, String field, int mode) {
      CompatGl.pushAttrib(-1);
      CompatGl.matrixMode(mode);
      CompatGl.pushMatrix();
      boolean seen = seen(field, () -> CompatGl.translate(1.5, 2.5, 3.5));
      CompatGl.popMatrix();
      CompatGl.popAttrib();
      (seen ? SEEN : UNSEEN).add(name);
   }

   private static boolean seen(String field, Runnable... changes) {
      long[] base = HoloSkip.Snap.take();
      boolean seen = false;

      for (Runnable change : changes) {
         change.run();

         for (String n : HoloSkip.Snap.differing(base, HoloSkip.Snap.take())) {
            seen |= n.startsWith("CompatGl." + field);
         }
      }

      return seen;
   }
}
