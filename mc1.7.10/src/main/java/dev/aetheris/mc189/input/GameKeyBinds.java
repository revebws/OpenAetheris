package dev.aetheris.mc189.input;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.core.ProfileStore;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_76792751;

public final class GameKeyBinds implements ProfileStore.KeyBinds {
   private static final int LOWEST = -100;
   private static final int HIGHEST = 65791;
   private final C_76792751 settings;

   public GameKeyBinds(C_76792751 settings) {
      this.settings = settings;
   }

   @Override
   public JsonObject read() {
      return read(this.settings.f_41636781);
   }

   static JsonObject read(C_23708450[] all) {
      JsonObject binds = new JsonObject();

      for (C_23708450 k : all) {
         if (!(k instanceof MenuKey)) {
            binds.addProperty(k.m_82538581(), k.m_31350030());
         }
      }

      return binds;
   }

   @Override
   public void take(JsonObject binds) {
      if (set(this.settings.f_41636781, binds)) {
         C_23708450.m_72397208();
         C_23708450.m_95396469();
         this.settings.m_18664673();
      }
   }

   static boolean set(C_23708450[] all, JsonObject binds) {
      boolean changed = false;

      for (C_23708450 k : all) {
         JsonElement key = binds.get(k.m_82538581());
         if (!(k instanceof MenuKey) && key != null && key.isJsonPrimitive() && key.getAsJsonPrimitive().isNumber()) {
            double code = key.getAsDouble();
            if (code >= -100.0 && code <= 65791.0 && code == (int)code && (int)code != k.m_31350030()) {
               k.m_05281935((int)code);
               changed = true;
            }
         }
      }

      return changed;
   }
}
