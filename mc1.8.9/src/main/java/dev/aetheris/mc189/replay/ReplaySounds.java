package dev.aetheris.mc189.replay;

import dev.aetheris.mc189.mixin.SoundHandlerRegistryAccessor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_13152511;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_28706180;
import net.minecraft.unmapped.C_29682944;
import net.minecraft.unmapped.C_53363364;
import net.minecraft.unmapped.C_75661129;
import net.minecraft.unmapped.C_86074376;
import net.minecraft.unmapped.C_53396390.C_94767121;

final class ReplaySounds {
   private final Map<String, C_22168528> events = new HashMap<>();
   private final List<ReplaySounds.Sound> started = new ArrayList<>();
   float fileVolume = 1.0F;

   static float[] loudness(float distance, float volume) {
      return distance > 16.0F ? new float[]{distance / 16.0F, volume * 16.0F / distance} : new float[]{volume, 1.0F};
   }

   void play(String file, boolean stream, float x, float y, float z, int attenuation, float distance, float volume, float pitch) {
      Minecraft mc = Minecraft.m_20213497();
      C_53363364 registry = ((SoundHandlerRegistryAccessor)mc.m_08508000()).aetheris$registry();
      String key = stream ? file + "#stream" : file;
      C_22168528 event = this.events.get(key);
      if (event == null || registry.m_65457132(event) == null) {
         event = new C_22168528("aetheris_replay", "s" + this.events.size() + "_" + Integer.toHexString(key.hashCode()));
         C_86074376 c = new C_86074376(event, 1.0, 1.0, C_28706180.f_07609830);
         c.m_34911890(new ReplaySounds.Entry(new C_13152511(new C_22168528(file), 1.0, 1.0, stream)));
         registry.m_62296998(c);
         this.events.put(key, event);
      }

      float[] v = loudness(distance, volume);
      this.fileVolume = v[1];
      ReplaySounds.Sound sound = new ReplaySounds.Sound(event, v[0], pitch, x, y, z, attenuation);
      mc.m_08508000().m_76360080(sound);
      if (this.started.size() >= 64) {
         this.started.removeIf(s -> !mc.m_08508000().m_92956382(s));
      }

      this.started.add(sound);
   }

   void stop() {
      for (ReplaySounds.Sound s : this.started) {
         Minecraft.m_20213497().m_08508000().m_46369840(s);
      }

      this.started.clear();
   }

   final class Entry implements C_29682944<C_13152511> {
      private final C_13152511 entry;

      Entry(C_13152511 entry) {
         this.entry = entry;
      }

      @Override
      public int m_86658146() {
         return 1;
      }

      public C_13152511 m_31395348() {
         C_13152511 e = new C_13152511(this.entry);
         e.m_52555089(ReplaySounds.this.fileVolume);
         return e;
      }
   }

   static final class Sound extends C_75661129 {
      Sound(C_22168528 event, float volume, float pitch, float x, float y, float z, int attenuation) {
         super(event);
         this.f_63212442 = volume;
         this.f_79802412 = pitch;
         this.f_61674111 = x;
         this.f_74261098 = y;
         this.f_57751928 = z;
         this.f_44183582 = false;
         this.f_77504959 = attenuation == 0 ? C_94767121.f_76649173 : C_94767121.f_83401684;
      }
   }
}
