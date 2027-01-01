package dev.aetheris.mc189.perf.mixin.tickscene;

import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_94760802;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_06682593.class})
public interface ModelPlayerSceneAccessor {
   @Accessor("bipedCape")
   C_94760802 aetheris$sceneCape();

   @Accessor("bipedDeadmau5Head")
   C_94760802 aetheris$sceneEars();

   @Accessor("smallArms")
   boolean aetheris$sceneSlim();
}
