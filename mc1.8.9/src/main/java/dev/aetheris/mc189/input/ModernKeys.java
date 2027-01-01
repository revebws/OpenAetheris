package dev.aetheris.mc189.input;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.mixin.KeyBindingAccessor;
import java.util.List;
import net.minecraft.unmapped.C_23708450;
import org.lwjgl.input.Keyboard;

public final class ModernKeys {
   private ModernKeys() {
   }

   public static void onFocus() {
      if (AetherisClient.core() != null && AetherisClient.core().modules.client.modernKeybinds.get()) {
         List<C_23708450> all = KeyBindingAccessor.aetheris$all();

         for (int i = 0; i < all.size(); i++) {
            C_23708450 key = all.get(i);
            int code = key.m_31350030();
            if (code > 0 && code < 256) {
               ((KeyBindingAccessor)key).aetheris$setPressed(Keyboard.isKeyDown(code));
            }
         }
      }
   }
}
