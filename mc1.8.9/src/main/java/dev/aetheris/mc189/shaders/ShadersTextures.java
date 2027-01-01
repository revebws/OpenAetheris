package dev.aetheris.mc189.shaders;

import dev.aetheris.mc189.arc.TextureMirror;
import dev.aetheris.shaders.PackTextures;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_45915694;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_88095733;

final class ShadersTextures {
   final List<PackTextures.Texture> textures;
   private final Map<PackTextures.Texture, BufferedImage> images = new IdentityHashMap<>();
   private final List<Integer> owned = new ArrayList<>();

   ShadersTextures(List<PackTextures.Texture> textures, List<String> errors) {
      this.textures = textures;

      for (PackTextures.Texture t : textures) {
         if (t.data != null) {
            try {
               BufferedImage img = ImageIO.read(new ByteArrayInputStream(t.data));
               if (img == null) {
                  errors.add(t.path + ": not an image this game can read");
               } else {
                  this.images.put(t, img);
               }
            } catch (IOException var6) {
               errors.add(t.path + ": " + var6);
            }

            t.data = null;
         }
      }
   }

   void upload(Minecraft mc) {
      C_82920792 tm = mc.m_65924382();

      for (PackTextures.Texture t : this.textures) {
         BufferedImage img = this.images.get(t);
         if (img != null) {
            int gl = C_88095733.m_92095050();
            C_88095733.m_49028535(gl, img, t.blur, t.clamp);
            this.owned.add(gl);
            t.handle = TextureMirror.handleOf(gl);
         } else if (t.resource()) {
            if (!atlasMap(t)) {
               C_22168528 loc = location(t);
               if (tm.m_17123242(loc) == null) {
                  tm.m_33729172(loc, new C_45915694(loc));
               }
            }

            t.blur = !atlasMap(t);
            t.handle = handleNow(mc, t);
         }
      }

      this.images.clear();
   }

   int[] moved(Minecraft mc) {
      return PackTextures.moved(this.textures, t -> handleNow(mc, t));
   }

   private static boolean atlasMap(PackTextures.Texture t) {
      return t.path.equals("minecraft:textures/atlas/blocks_n.png") || t.path.equals("minecraft:textures/atlas/blocks_s.png");
   }

   private static C_22168528 location(PackTextures.Texture t) {
      String[] at = t.location();
      return new C_22168528(at[0], at[1]);
   }

   private static int handleNow(Minecraft mc, PackTextures.Texture t) {
      int gl;
      if (atlasMap(t)) {
         gl = ShadersMaps.atlasMap(t.path.endsWith("_s.png"));
      } else {
         C_65241354 o = mc.m_65924382().m_17123242(location(t));
         gl = o != null && o != C_88095733.f_92114959 ? o.m_94041999() : 0;
      }

      return gl > 0 ? TextureMirror.handleOf(gl) : 0;
   }

   void delete() {
      for (int gl : this.owned) {
         C_88095733.m_63913887(gl);
      }

      this.owned.clear();
   }
}
