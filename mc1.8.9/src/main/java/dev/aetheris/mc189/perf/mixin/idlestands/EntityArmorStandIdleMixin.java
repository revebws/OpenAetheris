package dev.aetheris.mc189.perf.mixin.idlestands;

import dev.aetheris.mc189.perf.entity.IdleStands;
import net.minecraft.unmapped.C_15548308;
import net.minecraft.unmapped.C_32974152;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_32974152.class})
public abstract class EntityArmorStandIdleMixin implements IdleStands.Stand {
   @Unique
   private boolean aetheris$settled;
   @Unique
   private boolean aetheris$settledBefore;
   @Unique
   private long aetheris$cells;
   @Unique
   private int aetheris$written;
   @Unique
   private long aetheris$place;
   @Shadow
   private C_15548308 f_82567871;
   @Shadow
   private C_15548308 f_98285599;
   @Shadow
   private C_15548308 f_64443037;
   @Shadow
   private C_15548308 f_99134352;
   @Shadow
   private C_15548308 f_69048056;
   @Shadow
   private C_15548308 f_95184827;
   @Shadow
   private boolean f_22876717;
   @Unique
   private C_15548308 aetheris$head;
   @Unique
   private C_15548308 aetheris$body;
   @Unique
   private C_15548308 aetheris$leftArm;
   @Unique
   private C_15548308 aetheris$rightArm;
   @Unique
   private C_15548308 aetheris$leftLeg;
   @Unique
   private C_15548308 aetheris$rightLeg;
   @Unique
   private boolean aetheris$marker;

   @Shadow
   public abstract boolean m_03764332();

   @Inject(
      method = {"onUpdate"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$idle(CallbackInfo ci) {
      if (IdleStands.skip((C_32974152)(Object)this)) {
         ci.cancel();
      } else {
         this.aetheris$written = 0;
         this.aetheris$settledBefore = this.aetheris$settled;
         this.aetheris$settled = true;
         if (!this.aetheris$settledBefore) {
            this.aetheris$place = IdleStands.place((C_32974152)(Object)this);
         }
      }
   }

   @Inject(
      method = {"onUpdate"},
      at = {@At("RETURN")}
   )
   private void aetheris$ticked(CallbackInfo ci) {
      C_32974152 self = (C_32974152)(Object)this;
      if (self.f_94306729.f_50876584) {
         this.aetheris$head = this.f_82567871;
         this.aetheris$body = this.f_98285599;
         this.aetheris$leftArm = this.f_64443037;
         this.aetheris$rightArm = this.f_99134352;
         this.aetheris$leftLeg = this.f_69048056;
         this.aetheris$rightLeg = this.f_95184827;
         this.aetheris$marker = this.f_22876717;
         IdleStands.ticked(self, this.aetheris$settledBefore, this.aetheris$place);
      }
   }

   @Override
   public boolean aetheris$still() {
      return this.f_82567871 == this.aetheris$head
         && this.f_98285599 == this.aetheris$body
         && this.f_64443037 == this.aetheris$leftArm
         && this.f_99134352 == this.aetheris$rightArm
         && this.f_69048056 == this.aetheris$leftLeg
         && this.f_95184827 == this.aetheris$rightLeg
         && this.f_22876717 == this.aetheris$marker
         && ((IdleStands.Living)this).aetheris$stillLiving(this.m_03764332());
   }

   @Override
   public boolean aetheris$settled() {
      return this.aetheris$settled;
   }

   @Override
   public void aetheris$settled(boolean settled) {
      this.aetheris$settled = settled;
   }

   @Override
   public void aetheris$wake(int id) {
      this.aetheris$settled = false;
      this.aetheris$written |= 1 << id;
   }

   @Override
   public int aetheris$written() {
      return this.aetheris$written;
   }

   @Override
   public long aetheris$cells() {
      return this.aetheris$cells;
   }

   @Override
   public void aetheris$cells(long cells) {
      this.aetheris$cells = cells;
   }
}
