package dev.aetheris.mc1710.like;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97595263;

public interface PlayerInfoLike {
   default GameProfile getGameProfile() {
      C_40996800 p = this.player();
      return p != null ? p.m_37763343() : new GameProfile(null, ((C_97147141)this).f_06327086);
   }

   default int getResponseTime() {
      return ((C_97147141)this).f_27079839;
   }

   default C_95231345 getDisplayName() {
      return null;
   }

   default C_97595263 getPlayerTeam() {
      Minecraft mc = Minecraft.m_20213497();
      return mc.f_26407825 == null ? null : mc.f_26407825.m_63054104().m_42132668(((C_97147141)this).f_06327086);
   }

   default C_22168528 getLocationSkin() {
      return this.player() instanceof C_23527099 p ? p.m_68930603() : C_23527099.f_26891498;
   }

   private C_40996800 player() {
      Minecraft mc = Minecraft.m_20213497();
      return mc.f_26407825 == null ? null : mc.f_26407825.m_78930415(((C_97147141)this).f_06327086);
   }
}
