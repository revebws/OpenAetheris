package dev.aetheris.mc189.perf.mixin.skinprefetch;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
   targets = {"net.minecraft.client.resources.SkinManager$3$1"}
)
public interface SkinTaskAccessor {
   @Accessor("f_53125569")
   Map<Type, MinecraftProfileTexture> aetheris$textures();
}
