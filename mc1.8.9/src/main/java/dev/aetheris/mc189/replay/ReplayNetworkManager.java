package dev.aetheris.mc189.replay;

import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.UUID;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_35369014;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_97147141;

final class ReplayNetworkManager extends C_05587068 {
   private static final SocketAddress ADDRESS = InetSocketAddress.createUnresolved("replay", 0);

   ReplayNetworkManager() {
      super(C_35369014.f_38007858);
   }

   @Override
   public void m_48086380(C_03562565 packet) {
   }

   @SafeVarargs
   @Override
   public final void m_00234283(
      C_03562565 packet, GenericFutureListener<? extends Future<? super Void>> listener, GenericFutureListener<? extends Future<? super Void>>... listeners
   ) {
   }

   @Override
   public void m_81049378() {
   }

   @Override
   public SocketAddress m_13069039() {
      return ADDRESS;
   }

   @Override
   public void m_13595665(C_95231345 message) {
   }

   @Override
   public boolean m_82295725() {
      if (this.m_00769931() instanceof C_88014908 net) {
         for (C_97147141 p : net.m_14477822()) {
            UUID id = p.m_15269411().getId();
            if (id != null && id.version() == 4) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public boolean m_66517083() {
      return true;
   }

   @Override
   public boolean m_89401393() {
      return true;
   }

   @Override
   public boolean m_70300325() {
      return false;
   }

   @Override
   public void m_18674441() {
   }

   @Override
   public void m_63287756(int threshold) {
   }

   @Override
   public void m_64465424() {
   }
}
