package dev.aetheris.mc189.features;

import dev.aetheris.mc189.mixin.SoundHandlerRegistryAccessor;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_13152511;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_28706180;
import net.minecraft.unmapped.C_29682944;
import net.minecraft.unmapped.C_53363364;
import net.minecraft.unmapped.C_86074376;
import paulscode.sound.SoundSystemConfig;
import paulscode.sound.SoundSystemException;
import paulscode.sound.codecs.CodecWav;

public final class OwnSounds {
   static final String DOMAIN = "aetheris_own";
   private static final long WHOLE = 1048576L;
   private static boolean wav;

   private OwnSounds() {
   }

   public static File folder() {
      return new File(Minecraft.m_20213497().f_25803373, "aetheris/sounds");
   }

   public static List<File> files() {
      List<File> out = new ArrayList<>();
      File[] all = folder().listFiles();
      if (all != null) {
         for (File f : all) {
            if (playable(f.getName()) && f.isFile()) {
               out.add(f);
            }
         }
      }

      return out;
   }

   static boolean playable(String name) {
      String n = name.toLowerCase(Locale.ROOT);
      return n.endsWith(".ogg") || n.endsWith(".wav");
   }

   static C_22168528 location(File file) {
      return new C_22168528("aetheris_own", Long.toHexString(file.lastModified()) + "/" + file.getName());
   }

   public static URL url(C_22168528 location) {
      return "aetheris_own".equals(location.m_28565097()) ? url(folder(), location.m_88974028()) : null;
   }

   static URL url(File folder, String path) {
      String name = path.substring(Math.max(path.lastIndexOf(47), path.lastIndexOf(92)) + 1);
      File file = new File(folder, name);
      if (playable(name) && file.isFile()) {
         readWav();

         try {
            return file.toURI().toURL();
         } catch (MalformedURLException var5) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static synchronized void readWav() {
      if (!wav) {
         wav = true;

         try {
            SoundSystemConfig.setCodec("wav", CodecWav.class);
         } catch (SoundSystemException var1) {
         }
      }
   }

   public static void play(File file, float volume, float pitch) {
      Minecraft mc = Minecraft.m_20213497();
      C_22168528 name = location(file);
      C_53363364 registry = ((SoundHandlerRegistryAccessor)mc.m_08508000()).aetheris$registry();
      if (registry.m_65457132(name) == null) {
         C_86074376 event = new C_86074376(name, 1.0, 1.0, C_28706180.f_22551770);
         event.m_34911890(new OwnSounds.Only(new C_13152511(name, 1.0, 1.0, file.length() > 1048576L)));
         registry.m_62296998(event);
      }

      mc.m_08508000().m_76360080(new HitSound.Played(name, volume, pitch));
   }

   private record Only(C_13152511 entry) implements C_29682944<C_13152511> {
      @Override
      public int m_86658146() {
         return 1;
      }

      public C_13152511 m_31395348() {
         return new C_13152511(this.entry);
      }
   }
}
