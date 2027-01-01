package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import net.minecraft.unmapped.C_52592795;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_73968127;
import net.minecraft.unmapped.C_95231345;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_52592795.class})
public abstract class UnreadableTextMixin {
   @Shadow
   @Final
   private String f_84212334;
   @Shadow
   List<C_95231345> f_37272512;

   @WrapOperation(
      method = {"ensureInitialized"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/util/ChatComponentTranslation;initializeFromFormat(Ljava/lang/String;)V"
      )}
   )
   private void aetheris$read(C_52592795 self, String format, Operation<Void> original) {
      try {
         original.call(self, format);
      } catch (C_73968127 var5) {
         throw var5;
      } catch (RuntimeException var6) {
         throw new C_73968127(self, var6);
      }
   }

   @WrapOperation(
      method = {"ensureInitialized"},
      at = {@At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lnet/minecraft/util/ChatComponentTranslation;initializeFromFormat(Ljava/lang/String;)V"
      )}
   )
   private void aetheris$readEnglish(C_52592795 self, String format, Operation<Void> original) {
      try {
         original.call(self, format);
      } catch (RuntimeException var6) {
         this.f_37272512.clear();
         C_95231345 name = new C_69136080(this.f_84212334);
         name.m_07293437().m_86726134(self.m_07293437());
         this.f_37272512.add(name);
      }
   }
}
