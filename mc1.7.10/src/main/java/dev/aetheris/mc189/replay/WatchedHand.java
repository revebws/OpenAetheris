package dev.aetheris.mc189.replay;

import dev.aetheris.mc1710.NamedHandler;
import dev.aetheris.mc189.game.Game;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_00535600;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_97929192;

final class WatchedHand extends C_97929192 {
   private final C_23527099 who;

   WatchedHand(Minecraft mc, C_23527099 who) {
      super(mc, who.f_94306729, NamedHandler.session(who.m_37763343()), mc.m_55181026(), new C_00535600());
      this.who = who;
      this.follow();
      this.f_11999391 = this.f_67908378 = who.f_80130373;
      this.f_67640190 = this.f_96860657 = who.f_03549461;
   }

   void follow() {
      double up = this.f_85480687 - Game.overFeet(this.who);
      this.f_78826675 = this.who.f_78826675;
      this.f_31030949 = this.who.f_31030949 + up;
      this.f_97691941 = this.who.f_97691941;
      this.f_59999765 = this.who.f_59999765;
      this.f_90348373 = this.who.f_90348373 + up;
      this.f_88346412 = this.who.f_88346412;
      this.f_09368719 = this.who.f_09368719;
      this.f_93723721 = this.who.f_93723721 + up;
      this.f_84066837 = this.who.f_84066837;
      this.f_00583773.m_23982348(this.who.f_00583773);
      this.f_80130373 = this.who.f_80130373;
      this.f_03549461 = this.who.f_03549461;
      this.f_74900774 = this.who.f_74900774;
      this.f_45219594 = this.who.f_45219594;
      this.f_50412996 = this.who.f_50412996;
      this.f_28781883 = this.who.f_28781883;
      this.f_41909716 = this.who.f_41909716;
      this.f_02492148 = this.who.f_02492148;
      this.f_06061990 = this.who.f_06061990;
      this.f_19026405 = this.who.f_19026405;
      this.f_67244135 = this.who.f_67244135;
      this.f_51635995 = this.who.f_51635995;
      this.f_08273840 = this.who.f_08273840;
      this.f_29439708.f_13682807 = this.who.f_29439708.f_13682807;
      System.arraycopy(this.who.f_29439708.f_35249023, 0, this.f_29439708.f_35249023, 0, this.f_29439708.f_35249023.length);
      System.arraycopy(this.who.f_29439708.f_52412003, 0, this.f_29439708.f_52412003, 0, this.f_29439708.f_52412003.length);
      if (this.m_60923905() != this.who.m_60923905() || this.m_91163182() != this.who.m_91163182()) {
         this.m_76118449();
         if (this.who.m_60923905() != null) {
            this.m_66233697(this.who.m_60923905(), this.who.m_91163182());
         }
      }
   }

   void sway() {
      this.f_11999391 = this.f_67908378;
      this.f_67640190 = this.f_96860657;
      this.f_96860657 = this.f_96860657 + (this.f_03549461 - this.f_96860657) * 0.5F;
      this.f_67908378 = this.f_67908378 + (this.f_80130373 - this.f_67908378) * 0.5F;
   }

   @Override
   public UUID m_90846921() {
      return this.who == null ? super.m_90846921() : this.who.m_90846921();
   }

   @Override
   public String m_98997855() {
      return this.who == null ? super.m_98997855() : this.who.m_98997855();
   }

   @Override
   public boolean m_40164672() {
      return this.who != null && this.who.m_40164672();
   }

   @Override
   public boolean m_86683302() {
      return this.who.m_86683302();
   }

   @Override
   public C_22168528 m_68930603() {
      return this.who.m_68930603();
   }

   @Override
   public boolean m_52552341() {
      return this.who.m_52552341();
   }

   @Override
   public boolean m_69151229() {
      return this.who.m_69151229();
   }

   @Override
   public boolean m_64566061() {
      return this.who.m_64566061();
   }

   @Override
   public boolean m_52586232(C_89604096 material) {
      return this.who.m_52586232(material);
   }

   @Override
   public int m_81920515(float partialTicks) {
      return this.who.m_81920515(partialTicks);
   }

   @Override
   public float m_95186532(float partialTicks) {
      return this.who.m_95186532(partialTicks);
   }
}
