package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.NickHider;
import java.util.List;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_76333330;
import net.minecraft.unmapped.C_95231345;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({C_76333330.class})
public abstract class SplitTextNickMixin {
   @WrapMethod(
      method = {"splitText"}
   )
   private static List<C_95231345> aetheris$replaceFirst(
      C_95231345 message, int width, C_23014920 font, boolean dropSpace, boolean colors, Operation<List<C_95231345>> original
   ) {
      NickHider nick = Features.NICK_HIDER;
      if (nick.isEnabled() && !nick.isReal()) {
         C_95231345 shown = nick.apply(message);
         return nick.real(() -> original.call(shown, width, font, dropSpace, colors));
      } else {
         return original.call(message, width, font, dropSpace, colors);
      }
   }
}
