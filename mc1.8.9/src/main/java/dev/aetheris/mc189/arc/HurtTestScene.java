package dev.aetheris.mc189.arc;

import com.mojang.authlib.GameProfile;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_25466168;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43112843;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_95265987;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;

public final class HurtTestScene {
   private static final int FIRST_ID = -434300;
   private final Minecraft mc;
   private final List<C_42232651> entities = new ArrayList<>();
   private int nextId = -434300;

   public HurtTestScene(Minecraft mc) {
      this.mc = mc;
   }

   public List<C_42232651> entities() {
      return this.entities;
   }

   public void spawnRow(double distance, double spacing, double drop, String... kinds) {
      C_34399650 w = this.mc.f_26407825;
      double yaw = Math.toRadians(this.mc.f_28396371.f_80130373);
      double fx = -Math.sin(yaw);
      double fz = Math.cos(yaw);
      C_94584382 look = this.mc.f_28396371.m_95361306(1.0F);
      double bx = this.mc.f_28396371.f_78826675 + look.f_96140729 * distance;
      double by = this.mc.f_28396371.f_31030949 + this.mc.f_28396371.m_75246573() + look.f_95060918 * distance;
      double bz = this.mc.f_28396371.f_97691941 + look.f_88390642 * distance;

      for (int i = 0; i < kinds.length; i++) {
         double side = (i - (kinds.length - 1) / 2.0) * spacing;
         double x = bx - fz * side;
         double z = bz + fx * side;
         C_42232651 e = this.create(w, kinds[i]);
         float face = this.mc.f_28396371.f_80130373 + 180.0F;
         e.m_12877971(x, by - drop, z, face, 0.0F);
         e.f_74900774 = face;
         if (e instanceof C_74425583 l) {
            l.f_50412996 = face;
            l.f_28781883 = face;
            l.f_21972499 = face;
            l.f_14416847 = face;
         }

         w.m_34714727(this.nextId--, e);
         this.entities.add(e);
      }
   }

   private C_42232651 create(C_34399650 w, String kind) {
      switch (kind) {
         case "cow":
            return new C_25466168(w);
         case "zombie":
            return new C_95265987(w);
         case "creeper":
            return new C_43112843(w);
         case "flashing-creeper":
            return new HurtTestScene.FlashingCreeper(w);
         case "armour-stand":
            C_32974152 stand = new C_32974152(w);
            stand.m_37260269(3, new C_88708284(C_97448347.f_58688586));
            return stand;
         case "player":
         case "player-enchanted":
            C_54810664 p = new C_54810664(
               w, new GameProfile(UUID.nameUUIDFromBytes(("aetheris-hurt-" + this.nextId).getBytes(StandardCharsets.UTF_8)), "Other")
            );
            if (kind.equals("player-enchanted")) {
               p.m_37260269(3, enchanted(C_97448347.f_28179182));
               p.m_37260269(4, enchanted(C_97448347.f_79843933));
               p.m_37260269(0, enchanted(C_97448347.f_77207181));
            }

            return p;
         default:
            throw new IllegalArgumentException(kind);
      }
   }

   public static C_88708284 enchanted(C_98888256 item) {
      C_88708284 s = new C_88708284(item);
      s.m_46809080(C_24720596.f_88357557, 2);
      return s;
   }

   public void hurtAll() {
      for (C_42232651 e : this.entities) {
         if (e instanceof C_74425583 && !(e instanceof C_32974152)) {
            e.m_48967522((byte)2);
         }
      }
   }

   public void burning(boolean on) {
      for (C_42232651 e : this.entities) {
         if (!(e instanceof C_32974152)) {
            setBurningFlag(e, on);
         }
      }
   }

   public static void setBurningFlag(C_42232651 e, boolean on) {
      byte b = e.m_82885919().m_26990188(0);
      e.m_82885919().m_52395024(0, (byte)(on ? b | 1 : b & -2));
   }

   public void removeAll() {
      C_34399650 w = this.mc.f_26407825;
      if (w != null) {
         for (C_42232651 e : this.entities) {
            w.m_89704395(e.m_27036738());
         }
      }

      this.entities.clear();
      this.nextId = -434300;
   }

   private static final class FlashingCreeper extends C_43112843 {
      FlashingCreeper(C_34399650 w) {
         super(w);
      }

      @Override
      public float m_61626280(float partialTicks) {
         return 0.95F;
      }
   }
}
