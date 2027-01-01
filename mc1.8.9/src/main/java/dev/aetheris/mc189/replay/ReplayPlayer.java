package dev.aetheris.mc189.replay;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_00535600;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_88014908;

public final class ReplayPlayer extends C_57778754 {
   private PlayerState pending;
   private boolean sneaking;

   public ReplayPlayer(Minecraft mc, C_64041439 world, C_88014908 handler, C_00535600 stats) {
      super(mc, world, handler, stats);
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
      this.m_40837133();
      this.m_09162316();
      this.f_99569181 = false;
      if (this.f_02385719 > 0) {
         this.f_02385719--;
      }

      this.m_93633888();
      this.f_29439708.m_69291851();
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
   public boolean m_53361337() {
      return Replay.watched() == null;
   }

   @Override
   public boolean m_40164672() {
      return this.sneaking;
   }

   @Override
   public void m_83442988(String message) {
   }

   @Override
   public void m_13107648() {
      this.f_86424128.m_52715402(null);
   }
}
