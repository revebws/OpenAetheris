package dev.aetheris.mc189.replay;

import dev.aetheris.mc189.game.Game;
import dev.aetheris.replay.RecBuf;
import dev.aetheris.replay.RecIn;
import java.io.IOException;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_88708284;

final class PlayerState {
   static final int SNEAKING = 1;
   static final int SPRINTING = 2;
   static final int ON_GROUND = 4;
   static final int SWINGING = 8;
   static final int AIRBORNE = 16;
   double x;
   double y;
   double z;
   double prevX;
   double prevY;
   double prevZ;
   float yaw;
   float pitch;
   float yawHead;
   float prevYawHead;
   float body;
   float prevBody;
   float limbSwing;
   float limbAmount;
   float prevLimbAmount;
   float swing;
   float prevSwing;
   int swingInt;
   float camYaw;
   float prevCamYaw;
   float camPitch;
   float prevCamPitch;
   float walked;
   float prevWalked;
   float armYaw;
   float prevArmYaw;
   float armPitch;
   float prevArmPitch;
   double chaseX;
   double chaseY;
   double chaseZ;
   double prevChaseX;
   double prevChaseY;
   double prevChaseZ;
   int hurtTime;
   int maxHurtTime;
   float hurtYaw;
   int deathTime;
   int useCount;
   int heldSlot;
   int flags;
   float portal;
   float prevPortal;
   int age;

   void capture(C_57778754 p) {
      this.x = p.f_78826675;
      this.y = p.f_31030949;
      this.z = p.f_97691941;
      this.prevX = p.f_09368719;
      this.prevY = p.f_93723721;
      this.prevZ = p.f_84066837;
      this.yaw = p.f_80130373;
      this.pitch = p.f_03549461;
      this.yawHead = p.f_50412996;
      this.prevYawHead = p.f_28781883;
      this.body = p.f_21972499;
      this.prevBody = p.f_14416847;
      this.limbSwing = p.f_00715684;
      this.limbAmount = p.f_18020014;
      this.prevLimbAmount = p.f_47083104;
      this.swing = p.f_19026405;
      this.prevSwing = p.f_67244135;
      this.swingInt = p.f_06061990;
      this.camYaw = p.f_03780072;
      this.prevCamYaw = p.f_50213638;
      this.camPitch = p.f_66910494;
      this.prevCamPitch = p.f_13958226;
      this.walked = p.f_37851489;
      this.prevWalked = p.f_47980428;
      this.armYaw = p.f_67908378;
      this.prevArmYaw = p.f_11999391;
      this.armPitch = p.f_96860657;
      this.prevArmPitch = p.f_67640190;
      this.chaseX = p.f_22466577;
      this.chaseY = p.f_60272612;
      this.chaseZ = p.f_22361063;
      this.prevChaseX = p.f_99890177;
      this.prevChaseY = p.f_62909408;
      this.prevChaseZ = p.f_49011524;
      this.hurtTime = p.f_51635995;
      this.maxHurtTime = p.f_08273840;
      this.hurtYaw = p.f_13392142;
      this.deathTime = p.f_74213954;
      this.useCount = p.m_14571956() ? p.m_91163182() : 0;
      this.heldSlot = p.f_29439708.f_13682807;
      this.flags = (p.m_40164672() ? 1 : 0) | (p.m_27780286() ? 2 : 0) | (p.f_47825615 ? 4 : 0) | (p.f_02492148 ? 8 : 0) | (p.f_91403686 ? 16 : 0);
      this.portal = p.f_12371388;
      this.prevPortal = p.f_52763846;
      this.age = p.f_41909716;
   }

   void apply(C_57778754 p) {
      p.f_09368719 = p.f_59999765 = this.prevX;
      p.f_93723721 = p.f_90348373 = this.prevY;
      p.f_84066837 = p.f_88346412 = this.prevZ;
      Game.sink(p, this.sneaking());
      p.m_70517412(this.x, this.y, this.z);
      p.f_74900774 = p.f_80130373 = this.yaw;
      p.f_45219594 = p.f_03549461 = this.pitch;
      p.f_50412996 = this.yawHead;
      p.f_28781883 = this.prevYawHead;
      p.f_21972499 = this.body;
      p.f_14416847 = this.prevBody;
      p.f_00715684 = this.limbSwing;
      p.f_18020014 = this.limbAmount;
      p.f_47083104 = this.prevLimbAmount;
      p.f_19026405 = this.swing;
      p.f_67244135 = this.prevSwing;
      p.f_06061990 = this.swingInt;
      p.f_02492148 = (this.flags & 8) != 0;
      p.f_03780072 = this.camYaw;
      p.f_50213638 = this.prevCamYaw;
      p.f_66910494 = this.camPitch;
      p.f_13958226 = this.prevCamPitch;
      p.f_37851489 = this.walked;
      p.f_47980428 = this.prevWalked;
      p.f_67908378 = this.armYaw;
      p.f_11999391 = this.prevArmYaw;
      p.f_96860657 = this.armPitch;
      p.f_67640190 = this.prevArmPitch;
      p.f_22466577 = this.chaseX;
      p.f_60272612 = this.chaseY;
      p.f_22361063 = this.chaseZ;
      p.f_99890177 = this.prevChaseX;
      p.f_62909408 = this.prevChaseY;
      p.f_49011524 = this.prevChaseZ;
      p.f_51635995 = this.hurtTime;
      p.f_08273840 = this.maxHurtTime;
      p.f_13392142 = this.hurtYaw;
      p.f_74213954 = this.deathTime;
      if (this.heldSlot >= 0 && this.heldSlot < 9) {
         p.f_29439708.f_13682807 = this.heldSlot;
      }

      use(p, this.useCount);
      p.m_48388745((this.flags & 2) != 0);
      p.f_47825615 = (this.flags & 4) != 0;
      p.f_91403686 = (this.flags & 16) != 0;
      p.f_12371388 = this.portal;
      p.f_52763846 = this.prevPortal;
      p.f_41909716 = this.age;
   }

   static void use(C_40996800 p, int count) {
      C_88708284 held = p.f_29439708.m_27760697();
      boolean using = held != null && (count != 0 || p.m_60923905() == held && p.m_91163182() == 1);
      if (p.m_14571956()) {
         p.m_76118449();
      }

      if (using) {
         p.m_66233697(held, count);
      }
   }

   boolean sneaking() {
      return (this.flags & 1) != 0;
   }

   void write(RecBuf b) {
      b.f64(this.x).f64(this.y).f64(this.z).f64(this.prevX).f64(this.prevY).f64(this.prevZ);
      b.f32(this.yaw).f32(this.pitch).f32(this.yawHead).f32(this.prevYawHead).f32(this.body).f32(this.prevBody);
      b.f32(this.limbSwing).f32(this.limbAmount).f32(this.prevLimbAmount);
      b.f32(this.swing).f32(this.prevSwing).svar(this.swingInt);
      b.f32(this.camYaw).f32(this.prevCamYaw).f32(this.camPitch).f32(this.prevCamPitch);
      b.f32(this.walked).f32(this.prevWalked);
      b.f32(this.armYaw).f32(this.prevArmYaw).f32(this.armPitch).f32(this.prevArmPitch);
      b.f64(this.chaseX).f64(this.chaseY).f64(this.chaseZ).f64(this.prevChaseX).f64(this.prevChaseY).f64(this.prevChaseZ);
      b.var(this.hurtTime).var(this.maxHurtTime).f32(this.hurtYaw).var(this.deathTime);
      b.var(this.useCount).var(this.heldSlot).var(this.flags);
      b.f32(this.portal).f32(this.prevPortal).var(this.age);
   }

   void read(RecIn in) throws IOException {
      this.x = place(in.f64());
      this.y = place(in.f64());
      this.z = place(in.f64());
      this.prevX = place(in.f64());
      this.prevY = place(in.f64());
      this.prevZ = place(in.f64());
      this.yaw = finite(in.f32());
      this.pitch = finite(in.f32());
      this.yawHead = finite(in.f32());
      this.prevYawHead = finite(in.f32());
      this.body = finite(in.f32());
      this.prevBody = finite(in.f32());
      this.limbSwing = finite(in.f32());
      this.limbAmount = finite(in.f32());
      this.prevLimbAmount = finite(in.f32());
      this.swing = finite(in.f32());
      this.prevSwing = finite(in.f32());
      this.swingInt = in.svar();
      this.camYaw = finite(in.f32());
      this.prevCamYaw = finite(in.f32());
      this.camPitch = finite(in.f32());
      this.prevCamPitch = finite(in.f32());
      this.walked = finite(in.f32());
      this.prevWalked = finite(in.f32());
      this.armYaw = finite(in.f32());
      this.prevArmYaw = finite(in.f32());
      this.armPitch = finite(in.f32());
      this.prevArmPitch = finite(in.f32());
      this.chaseX = place(in.f64());
      this.chaseY = place(in.f64());
      this.chaseZ = place(in.f64());
      this.prevChaseX = place(in.f64());
      this.prevChaseY = place(in.f64());
      this.prevChaseZ = place(in.f64());
      this.hurtTime = in.var();
      this.maxHurtTime = in.var();
      this.hurtYaw = finite(in.f32());
      this.deathTime = in.var();
      this.useCount = in.var();
      this.heldSlot = in.var();
      this.flags = in.var();
      this.portal = finite(in.f32());
      this.prevPortal = finite(in.f32());
      this.age = in.var();
   }

   private static double place(double v) {
      return v >= -3.2E7 && v <= 3.2E7 ? v : 0.0;
   }

   private static float finite(float v) {
      return v >= -1.0E7F && v <= 1.0E7F ? v : 0.0F;
   }
}
