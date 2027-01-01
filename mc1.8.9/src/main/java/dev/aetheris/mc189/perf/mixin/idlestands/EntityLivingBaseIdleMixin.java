package dev.aetheris.mc189.perf.mixin.idlestands;

import dev.aetheris.mc189.perf.entity.IdleStands;
import java.util.Map;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_74425583.class})
public abstract class EntityLivingBaseIdleMixin implements IdleStands.Living {
   @Shadow
   @Final
   private Map<Integer, C_30281404> f_48626175;
   @Shadow
   public int f_51635995;
   @Shadow
   public int f_74213954;
   @Shadow
   public float f_67244135;
   @Shadow
   public float f_19026405;
   @Shadow
   public float f_47083104;
   @Shadow
   public float f_18020014;
   @Shadow
   public float f_00715684;
   @Shadow
   public float f_13958226;
   @Shadow
   public float f_66910494;
   @Shadow
   public float f_21972499;
   @Shadow
   public float f_14416847;
   @Shadow
   public float f_50412996;
   @Shadow
   public float f_28781883;
   @Shadow
   public float f_33223369;
   @Shadow
   public float f_21699669;
   @Shadow
   protected C_40996800 f_84243672;
   @Shadow
   protected int f_07705361;
   @Shadow
   protected int f_30673679;
   @Shadow
   protected float f_00878427;
   @Shadow
   protected float f_63867904;
   @Shadow
   protected float f_48153616;
   @Shadow
   protected float f_86368643;
   @Shadow
   protected float f_09571014;
   @Shadow
   protected boolean f_69621501;
   @Shadow
   private boolean f_02181795;
   @Shadow
   private C_74425583 f_26026742;
   @Shadow
   private C_74425583 f_80026294;
   @Shadow
   private int f_72766308;

   @Unique
   private static boolean aetheris$rests(float now, float before, float part) {
      return now == before && now + (0.0F - now) * part == now;
   }

   @Override
   public boolean aetheris$stillLiving(boolean floats) {
      C_74425583 self = (C_74425583)(Object)this;
      return this.f_30673679 == 0
         && ((IdleStands.Base)this).aetheris$stillBase()
         && this.f_21972499 == self.f_80130373
         && this.f_14416847 == self.f_80130373
         && this.f_50412996 == this.f_28781883
         && this.f_19026405 == this.f_67244135
         && (floats || aetheris$rests(this.f_18020014, this.f_47083104, 0.4F) && this.f_00715684 + this.f_18020014 == this.f_00715684)
         && aetheris$rests(this.f_63867904, this.f_00878427, 0.3F)
         && this.f_48153616 == this.f_86368643
         && this.f_66910494 == this.f_13958226
         && this.f_51635995 == 0
         && this.f_74213954 == 0
         && this.f_07705361 == 0
         && this.f_72766308 == 0
         && !this.f_69621501
         && this.f_33223369 == 0.0F
         && this.f_21699669 == 0.0F
         && this.f_09571014 == 0.0F
         && this.f_84243672 == null
         && this.f_80026294 == null
         && this.f_26026742 == null
         && !this.f_02181795
         && this.f_48626175.isEmpty();
   }
}
