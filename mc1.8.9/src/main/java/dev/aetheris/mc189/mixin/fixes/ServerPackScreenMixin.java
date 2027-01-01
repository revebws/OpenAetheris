package dev.aetheris.mc189.mixin.fixes;

import com.google.common.util.concurrent.ListenableFuture;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.fixes.ServerPack;
import java.io.File;
import java.net.Proxy;
import java.util.Map;
import net.minecraft.unmapped.C_02398648;
import net.minecraft.unmapped.C_71803183;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_02398648.class})
public abstract class ServerPackScreenMixin {
   @WrapOperation(
      method = {"downloadResourcePack"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/HttpUtil;downloadResourcePack(Ljava/io/File;Ljava/lang/String;Ljava/util/Map;ILnet/minecraft/util/IProgressUpdate;Ljava/net/Proxy;)Lcom/google/common/util/concurrent/ListenableFuture;"
      )}
   )
   private ListenableFuture<Object> aetheris$download(
      File file, String url, Map<String, String> headers, int most, C_71803183 screen, Proxy proxy, Operation<ListenableFuture<Object>> original
   ) {
      return ServerPack.whenOver(original.call(file, url, headers, most, screen, proxy), file, screen, ServerPack::tell);
   }
}
