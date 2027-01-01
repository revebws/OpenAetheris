package dev.aetheris.mc189.replay;

import io.netty.util.concurrent.GenericFutureListener;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_95231345;

final class ReplayNetworkManager extends C_05587068 {
   private static final SocketAddress ADDRESS = InetSocketAddress.createUnresolved("replay", 0);

   ReplayNetworkManager() {
      super(true);
   }

   @Override
   public void m_00234283(C_03562565 packet, GenericFutureListener... listeners) {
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
   public boolean m_66517083() {
      return true;
   }

   @Override
   public boolean m_89401393() {
      return true;
   }

   @Override
   public void m_18674441() {
   }
}
