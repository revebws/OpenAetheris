package dev.aetheris.mc189.replay;

import dev.aetheris.mc1710.NamedHandler;
import dev.aetheris.mc1710.mixin.EntityFirstAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_00535600;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_97929192;

public final class ReplayPlayer extends C_97929192 {
   private PlayerState pending;
   private boolean sneaking;

   public ReplayPlayer(Minecraft mc, C_64041439 world, C_88014908 handler, C_00535600 stats) {
      super(mc, world, handler instanceof NamedHandler named ? NamedHandler.session(named.who) : mc.m_69521290(), handler, stats);
   }

   void setPending(PlayerState state) {
      this.pending = state;
   }

   private void applyPending() {
      PlayerState s = this.pending;
      if (s != null) {
         this.pending = null;
         s.apply(this);
         this.sneaking = s.sneaking();
         this.besides();
      }
   }

   private void besides() {
      if (this.m_14571956()) {
         int before = this.m_91163182() + 1;
         if (before <= 25 && before % 4 == 0) {
            this.m_07149875(this.m_60923905(), 5);
         }
      }

      this.f_24826402 = this.f_78826675 - this.f_09368719;
      this.f_35148123 = this.f_31030949 - this.f_93723721;
      this.f_21201587 = this.f_97691941 - this.f_84066837;
      if (this.m_27780286() && !this.m_26067036()) {
         this.sprintDust();
      }

      this.m_09162316();
      ((EntityFirstAccessor)(Object)this).aetheris$firstUpdate(false);
      if (this.f_02385719 > 0) {
         this.f_02385719--;
      }

      this.m_93633888();
      this.f_29439708.m_69291851();
   }

   private void sprintDust() {
      int x = C_45510667.m_80489169(this.f_78826675);
      int y = C_45510667.m_80489169(this.f_31030949 - 0.2 - this.f_85480687);
      int z = C_45510667.m_80489169(this.f_97691941);
      C_81592558 under = this.f_94306729.m_33234383(x, y, z);
      if (under.m_80029306() != C_89604096.f_74758574) {
         this.f_94306729
            .m_35448615(
               "blockcrack_" + C_81592558.m_63461719(under) + "_" + this.f_94306729.m_06541281(x, y, z),
               this.f_78826675 + (this.f_08409563.nextFloat() - 0.5) * this.f_89295741,
               this.f_00583773.f_80314167 + 0.1,
               this.f_97691941 + (this.f_08409563.nextFloat() - 0.5) * this.f_89295741,
               -this.f_24826402 * 4.0,
               1.5,
               -this.f_21201587 * 4.0
            );
      }
   }

   @Override
   public void m_24884718() {
      this.applyPending();
   }

   @Override
   public void m_96965405() {
      this.applyPending();
   }

   @Override
   public boolean m_40164672() {
      return this.sneaking;
   }

   @Override
   public void m_52386447(String message) {
   }

   @Override
   public void m_13107648() {
      this.f_86424128.m_52715402(null);
   }
}
