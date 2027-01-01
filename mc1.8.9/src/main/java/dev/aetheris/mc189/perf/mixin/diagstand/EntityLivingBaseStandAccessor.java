package dev.aetheris.mc189.perf.mixin.diagstand;

import java.util.Map;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_74425583.class})
public interface EntityLivingBaseStandAccessor {
   @Accessor("newPosRotationIncrements")
   int aetheris$increments();

   @Accessor("onGroundSpeedFactor")
   float aetheris$speedFactor();

   @Accessor("prevOnGroundSpeedFactor")
   float aetheris$prevSpeedFactor();

   @Accessor("potionsNeedUpdate")
   boolean aetheris$potionsChanged();

   @Accessor("activePotionsMap")
   Map<Integer, C_30281404> aetheris$potions();
}
