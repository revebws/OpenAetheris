package dev.aetheris.mc189.perf.mixin.diagstandins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.uitest.StandIns;
import java.io.IOException;
import java.net.MulticastSocket;
import net.minecraft.unmapped.C_70802293.C_70214551;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_70214551.class})
public abstract class LanSearchStandInMixin implements StandIns.InPlace {
   @WrapOperation(
      method = {"<init>"},
      at = {@At(
         value = "NEW",
         target = "(I)Ljava/net/MulticastSocket;",
         remap = false
      )}
   )
   private MulticastSocket aetheris$standIn(int port, Operation<MulticastSocket> original) throws IOException {
      return StandIns.lanSearch(port);
   }
}
