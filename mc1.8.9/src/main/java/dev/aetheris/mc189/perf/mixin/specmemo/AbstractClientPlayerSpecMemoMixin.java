package dev.aetheris.mc189.perf.mixin.specmemo;

import dev.aetheris.mc189.perf.frame.SpecMemo;
import java.util.UUID;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_97147141;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_23527099.class})
public abstract class AbstractClientPlayerSpecMemoMixin {
   @Unique
   private int aetheris$infoKey;
   @Unique
   private C_97147141 aetheris$info;
   @Unique
   private C_88014908 aetheris$infoHandler;

   @Redirect(
      method = {"isSpectator"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/NetHandlerPlayClient;getPlayerInfo(Ljava/util/UUID;)Lnet/minecraft/client/network/NetworkPlayerInfo;"
      )}
   )
   private C_97147141 aetheris$keptInfo(C_88014908 handler, UUID id) {
      if (SpecMemo.frame() == 0) {
         SpecMemo.lookup();
         return handler.m_00890679(id);
      } else {
         int key = SpecMemo.keepKey();
         if (this.aetheris$infoKey == key && this.aetheris$infoHandler == handler) {
            return SpecMemo.hit(this.aetheris$info, handler, id);
         } else {
            SpecMemo.lookup();
            C_97147141 info = handler.m_00890679(id);
            this.aetheris$infoKey = key;
            this.aetheris$info = info;
            this.aetheris$infoHandler = handler;
            return info;
         }
      }
   }
}
