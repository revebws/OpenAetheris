package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.core.NameServerAccess;
import java.util.Hashtable;
import javax.naming.NamingException;
import javax.naming.directory.InitialDirContext;
import net.minecraft.unmapped.C_44659182;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
   value = {C_44659182.class},
   priority = 10000
)
public abstract class NameServerAccessMixin {
   @WrapOperation(
      method = {"getServerAddress"},
      at = {@At(
         value = "NEW",
         remap = false,
         target = "(Ljava/util/Hashtable;)Ljavax/naming/directory/InitialDirContext;"
      )},
      require = 0
   )
   private static InitialDirContext aetheris$fromJava(Hashtable<?, ?> how, Operation<InitialDirContext> original) throws NamingException {
      return NameServerAccess.context(how, () -> original.call(how));
   }
}
