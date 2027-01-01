package dev.aetheris.mc189.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_04107818;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({Minecraft.class})
public interface MinecraftModelsAccessor {
   @Accessor("modelManager")
   C_04107818 aetheris$modelManager();
}
