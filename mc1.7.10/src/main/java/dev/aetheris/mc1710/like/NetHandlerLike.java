package dev.aetheris.mc1710.like;

import java.util.Collection;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_97147141;

public interface NetHandlerLike {
   default Collection<C_97147141> getPlayerInfoMap() {
      return ((C_88014908)this).f_62094986.values();
   }

   default C_97147141 getPlayerInfo(String name) {
      return (C_97147141)((C_88014908)this).f_62094986.get(name);
   }

   default C_97147141 getPlayerInfo(UUID id) {
      Minecraft mc = Minecraft.m_20213497();
      C_40996800 p = mc.f_26407825 == null ? null : mc.f_26407825.getPlayerEntityByUUID(id);
      return p == null ? null : this.getPlayerInfo(p.m_98997855());
   }
}
