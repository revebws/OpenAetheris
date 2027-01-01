package dev.aetheris.mc189.perf.mixin.idlestands;

import dev.aetheris.mc189.perf.entity.IdleStands;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_42232651.class})
public abstract class EntityIdleMixin implements IdleStands.Base {
   @Shadow
   public C_42232651 f_31600557;
   @Shadow
   public C_42232651 f_03824457;
   @Shadow
   public double f_59999765;
   @Shadow
   public double f_90348373;
   @Shadow
   public double f_88346412;
   @Shadow
   public double f_78826675;
   @Shadow
   public double f_31030949;
   @Shadow
   public double f_97691941;
   @Shadow
   public double f_24826402;
   @Shadow
   public double f_35148123;
   @Shadow
   public double f_21201587;
   @Shadow
   public float f_80130373;
   @Shadow
   public float f_03549461;
   @Shadow
   public float f_74900774;
   @Shadow
   public float f_45219594;
   @Shadow
   public boolean f_42219270;
   @Shadow
   public float f_37851489;
   @Shadow
   public float f_47980428;
   @Shadow
   public float f_80036488;
   @Shadow
   private int f_56993461;
   @Shadow
   protected boolean f_81639144;
   @Shadow
   protected boolean f_99569181;
   @Shadow
   public int f_02385719;

   @Override
   public boolean aetheris$stillBase() {
      return this.f_78826675 == this.f_59999765
         && this.f_31030949 == this.f_90348373
         && this.f_97691941 == this.f_88346412
         && (Double.doubleToRawLongBits(this.f_24826402) | Double.doubleToRawLongBits(this.f_35148123) | Double.doubleToRawLongBits(this.f_21201587)) == 0L
         && this.f_80130373 == this.f_74900774
         && this.f_03549461 == this.f_45219594
         && this.f_03824457 == null
         && this.f_31600557 == null
         && !this.f_42219270
         && !this.f_99569181
         && !this.f_81639144
         && this.f_56993461 == 0
         && this.f_80036488 == 0.0F
         && this.f_02385719 == 0
         && this.f_31030949 >= -64.0
         && this.f_37851489 == this.f_47980428;
   }
}
