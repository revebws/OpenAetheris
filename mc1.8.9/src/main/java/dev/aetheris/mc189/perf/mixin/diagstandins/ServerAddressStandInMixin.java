package dev.aetheris.mc189.perf.mixin.diagstandins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.uitest.StandIns;
import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import net.minecraft.unmapped.C_44659182;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_44659182.class})
public abstract class ServerAddressStandInMixin implements StandIns.InPlace {
   @WrapOperation(
      method = {"getServerAddress"},
      at = {@At(
         value = "INVOKE",
         remap = false,
         target = "Ljavax/naming/directory/DirContext;getAttributes(Ljava/lang/String;[Ljava/lang/String;)Ljavax/naming/directory/Attributes;"
      )}
   )
   private static Attributes aetheris$standIn(DirContext java, String question, String[] types, Operation<Attributes> original) throws NamingException {
      return StandIns.record(question);
   }
}
