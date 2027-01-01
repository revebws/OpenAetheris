package dev.aetheris.mc189.perf.mixin.tickscene;

import net.minecraft.unmapped.C_02954055;
import net.minecraft.unmapped.C_36076665;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_02954055.class})
public interface LayerArmorBaseSceneAccessor {
   @Accessor("modelLeggings")
   C_36076665 aetheris$sceneLeggings();

   @Accessor("modelArmor")
   C_36076665 aetheris$sceneArmour();
}
