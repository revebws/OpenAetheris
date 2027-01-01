package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.features.Servers;
import dev.aetheris.mc189.fixes.ServerLookup;
import dev.aetheris.mc189.mixin.MinecraftAccessor;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_44659182;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_91543234;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_43496149.class})
public abstract class ConnectLookupMixin {
   @Shadow
   private boolean f_94639439;
   @Unique
   private C_44659182 aetheris$written;
   @Unique
   private Supplier<C_44659182> aetheris$question;

   @WrapOperation(
      method = {"<init>(Lnet/minecraft/client/gui/GuiScreen;Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/multiplayer/ServerData;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ServerAddress;fromString(Ljava/lang/String;)Lnet/minecraft/client/multiplayer/ServerAddress;"
      )}
   )
   private C_44659182 aetheris$readOnly(String text, Operation<C_44659182> original) {
      return this.aetheris$read(() -> original.call(text));
   }

   @WrapOperation(
      method = {"<init>(Lnet/minecraft/client/gui/GuiScreen;Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/multiplayer/ServerData;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/GuiConnecting;connect(Ljava/lang/String;I)V"
      )}
   )
   private void aetheris$whenAnswered(C_43496149 screen, String host, int port, Operation<Void> original, C_85740840 parent, Minecraft mc, C_91543234 server) {
      this.aetheris$connect(screen, host, port, original, mc);
   }

   @WrapOperation(
      method = {"<init>(Lnet/minecraft/client/gui/GuiScreen;Lnet/minecraft/client/Minecraft;Ljava/lang/String;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/GuiConnecting;connect(Ljava/lang/String;I)V"
      )}
   )
   private void aetheris$startedWithServer(
      C_43496149 screen, String host, int port, Operation<Void> original, C_85740840 parent, Minecraft mc, String sameHost, int samePort
   ) {
      String start = ((MinecraftAccessor)mc).aetheris$startServer();
      if (start != null && start.equals(host)) {
         C_44659182 written = this.aetheris$read(() -> C_44659182.m_16211887(Servers.address(host, port)));
         this.aetheris$connect(screen, written.m_89278125(), written.m_64090479(), original, mc);
      } else {
         original.call(screen, host, port);
      }
   }

   @Unique
   private C_44659182 aetheris$read(Supplier<C_44659182> question) {
      ServerLookup lookup = new ServerLookup();
      C_44659182 written = lookup.read(question);
      if (lookup.leftOut()) {
         this.aetheris$written = written;
         this.aetheris$question = question;
      }

      return written;
   }

   @Unique
   private void aetheris$connect(C_43496149 screen, String host, int port, Operation<Void> original, Minecraft mc) {
      Supplier<C_44659182> question = this.aetheris$question;
      if (question == null) {
         original.call(screen, host, port);
      } else {
         C_44659182 written = this.aetheris$written;
         this.aetheris$question = null;
         this.aetheris$written = null;
         ServerLookup.ask(question, written, mc::m_78135006, address -> {
            if (!this.f_94639439) {
               original.call(screen, address.m_89278125(), address.m_64090479());
            }
         });
      }
   }
}
