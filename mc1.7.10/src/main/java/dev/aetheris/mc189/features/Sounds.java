package dev.aetheris.mc189.features;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.mc189.mixin.SoundHandlerRegistryAccessor;
import dev.aetheris.mc189.replay.Replay;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_28706180;
import net.minecraft.unmapped.C_53396390;
import net.minecraft.unmapped.C_70106630;
import net.minecraft.unmapped.C_86074376;
import net.minecraft.unmapped.C_95503740;

public final class Sounds extends Module {
   private final Map<String, Integer> volumes = new TreeMap<>();
   private final Map<C_22168528, Float> factors = new HashMap<>();
   private C_53396390 preview;

   public Sounds() {
      super("sounds", "Sounds", "Set the volume of each sound, or mute it.", Category.GAMEPLAY, false);
   }

   public float factor(C_53396390 sound) {
      if (this.isEnabled() && !this.factors.isEmpty() && !Replay.active()) {
         Float f = this.factors.get(sound.m_45862396());
         return f == null ? 1.0F : f;
      } else {
         return 1.0F;
      }
   }

   public int volume(String event) {
      return this.volumes.getOrDefault(event, 100);
   }

   public void setVolume(String event, int percent) {
      int v = Math.max(0, Math.min(100, percent));
      if (v != this.volume(event)) {
         this.put(event, v);
         applyToPlaying(event);
         this.changed();
      }
   }

   private void put(String event, int percent) {
      if (percent >= 100) {
         this.volumes.remove(event);
         this.factors.remove(new C_22168528(event));
      } else {
         this.volumes.put(event, percent);
         this.factors.put(new C_22168528(event), percent / 100.0F);
      }
   }

   private static void applyToPlaying(String event) {
      Minecraft mc = Minecraft.m_20213497();
      C_95503740 handler = mc.m_08508000();
      C_86074376 sound = handler == null ? null : handler.m_94760620(new C_22168528(event));
      C_28706180 category = sound == null ? null : sound.m_23232241();
      if (category != null && category != C_28706180.f_07609830) {
         handler.m_88002341(category, mc.f_58088711.m_19614245(category));
      }
   }

   private void applyToAllPlaying() {
      Minecraft mc = Minecraft.m_20213497();
      if (mc.m_08508000() != null && mc.f_58088711 != null) {
         for (C_28706180 c : C_28706180.values()) {
            if (c != C_28706180.f_07609830) {
               mc.m_08508000().m_88002341(c, mc.f_58088711.m_19614245(c));
            }
         }
      }
   }

   @Override
   protected void onEnable() {
      this.applyToAllPlaying();
   }

   @Override
   protected void onDisable() {
      this.applyToAllPlaying();
   }

   public static List<String> events() {
      List<String> out = new ArrayList<>();

      for (Object key : ((SoundHandlerRegistryAccessor)Minecraft.m_20213497().m_08508000()).aetheris$registry().m_71903807()) {
         C_22168528 id = (C_22168528)key;
         out.add(id.m_28565097().equals("minecraft") ? id.m_88974028() : id.toString());
      }

      return out;
   }

   public void preview(String event) {
      C_95503740 handler = Minecraft.m_20213497().m_08508000();
      boolean same = this.preview != null && this.preview.m_45862396().equals(new C_22168528(event)) && handler.m_92956382(this.preview);
      this.stopPreview();
      if (!same) {
         this.preview = C_70106630.m_77889195(new C_22168528(event));
         handler.m_76360080(this.preview);
      }
   }

   public void stopPreview() {
      if (this.preview != null) {
         Minecraft.m_20213497().m_08508000().m_46369840(this.preview);
         this.preview = null;
      }
   }

   @Override
   public void save(JsonObject out) {
      super.save(out);
      JsonObject list = new JsonObject();
      this.volumes.forEach((event, percent) -> list.addProperty(event, percent));
      out.add("volumes", list);
   }

   @Override
   public void load(JsonObject in) {
      super.load(in);
      this.read(in);
   }

   @Override
   public void apply(JsonObject in) {
      super.apply(in);
      if (this.read(in)) {
         this.applyToAllPlaying();
         this.changed();
      }
   }

   private boolean read(JsonObject in) {
      JsonElement list = in.get("volumes");
      if (list != null && list.isJsonObject()) {
         this.volumes.clear();
         this.factors.clear();

         for (Entry<String, JsonElement> e : list.getAsJsonObject().entrySet()) {
            JsonElement v = e.getValue();
            if (v.isJsonPrimitive() && v.getAsJsonPrimitive().isNumber()) {
               this.put(e.getKey(), (int)Math.max(0.0, v.getAsDouble()));
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void resetSettings() {
      super.resetSettings();
      if (!this.volumes.isEmpty()) {
         this.volumes.clear();
         this.factors.clear();
         this.applyToAllPlaying();
         this.changed();
      }
   }
}
