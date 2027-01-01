package dev.aetheris.mc1710;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_87604186;
import net.minecraft.unmapped.C_88014908;

public final class NamedHandler extends C_88014908 {
   public final GameProfile who;

   public NamedHandler(Minecraft mc, C_05587068 net, GameProfile who) {
      super(mc, null, net);
      this.who = who;
   }

   public static C_87604186 session(GameProfile who) {
      return new C_87604186(who.getName(), String.valueOf(who.getId()), "0", "legacy") {
         @Override
         public GameProfile m_57854410() {
            return who;
         }
      };
   }
}
