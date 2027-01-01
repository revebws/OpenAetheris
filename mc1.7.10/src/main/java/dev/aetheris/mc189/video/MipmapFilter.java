package dev.aetheris.mc189.video;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.VideoSettings;
import dev.aetheris.mc189.arc.TextureMirror;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_83717615;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;

public final class MipmapFilter {
   private static final int GL_TEXTURE_2D = 3553;
   private static final int GL_NEAREST_MIPMAP_NEAREST = 9984;
   private static final int GL_LINEAR_MIPMAP_NEAREST = 9985;
   private static final int GL_LINEAR_MIPMAP_LINEAR = 9987;
   private static final int GL_TEXTURE_MAX_ANISOTROPY = 34046;
   private static final int GL_MAX_TEXTURE_MAX_ANISOTROPY = 34047;
   private static boolean touched;
   private static float glMax = -1.0F;
   public static long anisotropySets;
   public static float lastValue = 1.0F;
   public static boolean lastMipmap;
   public static long strays;

   private MipmapFilter() {
   }

   public static int minFilter(int vanilla) {
      AetherisCore core = AetherisCore.get();
      if (core == null) {
         return vanilla;
      } else {
         switch ((VideoSettings.MipmapType)core.modules.video.mipmapType.get()) {
            case NEAREST:
               return 9984;
            case BILINEAR:
               return 9985;
            case TRILINEAR:
               return 9987;
            default:
               return vanilla;
         }
      }
   }

   public static void afterFilters(boolean mipmap) {
      AetherisCore core = AetherisCore.get();
      int steps = core == null ? 0 : core.modules.video.anisotropicFiltering.getInt();
      if (steps > 0 || touched) {
         float value = mipmap && steps > 0 ? 1 << Math.min(4, steps) : 1.0F;
         if (TextureMirror.active) {
            TextureMirror.texParameterf(3553, 34046, value);
         } else {
            if (!glAnisotropic()) {
               return;
            }

            GL11.glTexParameterf(3553, 34046, Math.min(value, glMax));
         }

         touched = true;
         anisotropySets++;
         lastValue = value;
         lastMipmap = mipmap;
      }
   }

   private static boolean changed() {
      AetherisCore core = AetherisCore.get();
      return touched || core != null && core.modules.video.mipmapType.get() != VideoSettings.MipmapType.LINEAR;
   }

   public static void beforeBlockDamage() {
      if (changed()) {
         Minecraft.m_20213497().m_65924382().m_69671809(C_83717615.f_81085627);
      }
   }

   public static void count(int texture) {
      if (TextureMirror.active && changed() && TextureMirror.boundNow() != texture) {
         strays++;
      }
   }

   public static boolean glAnisotropic() {
      return glMaxAnisotropy() >= 1.0F;
   }

   public static float glMaxAnisotropy() {
      if (glMax < 0.0F) {
         ContextCapabilities caps = GLContext.getCapabilities();
         glMax = caps != null && caps.GL_EXT_texture_filter_anisotropic ? Math.max(1.0F, GL11.glGetFloat(34047)) : 0.0F;
      }

      return glMax;
   }
}
