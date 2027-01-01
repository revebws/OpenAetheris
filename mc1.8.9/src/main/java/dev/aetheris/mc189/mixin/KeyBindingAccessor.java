package dev.aetheris.mc189.mixin;

import java.util.List;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_31402669;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_23708450.class})
public interface KeyBindingAccessor {
   @Accessor("pressed")
   void aetheris$setPressed(boolean var1);

   @Accessor("keybindArray")
   static List<C_23708450> aetheris$all() {
      throw new AssertionError();
   }

   @Accessor("hash")
   static C_31402669<C_23708450> aetheris$byCode() {
      throw new AssertionError();
   }
}
