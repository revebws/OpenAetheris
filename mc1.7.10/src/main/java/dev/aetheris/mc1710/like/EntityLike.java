package dev.aetheris.mc1710.like;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;

public interface EntityLike {
   default C_82690114 getEntityBoundingBox() {
      return ((C_42232651)this).f_00583773;
   }

   default double feetY() {
      return ((C_42232651)this).f_31030949 - ((C_42232651)this).f_85480687;
   }

   default C_94584382 getLook(float part) {
      return this instanceof C_74425583 e ? e.m_49518844(part) : ((C_42232651)this).m_07686161();
   }

   default C_94584382 getPositionEyes(float part) {
      C_42232651 e = (C_42232651)this;
      double up = e.f_85480687 == 0.0F ? e.m_00612634() : 0.0;
      return new C_94584382(
         e.f_59999765 + (e.f_78826675 - e.f_59999765) * part,
         e.f_90348373 + (e.f_31030949 - e.f_90348373) * part + up,
         e.f_88346412 + (e.f_97691941 - e.f_88346412) * part
      );
   }
}
