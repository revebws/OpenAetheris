package dev.aetheris.mc1710.like;

import net.minecraft.unmapped.C_43616774;
import net.minecraft.unmapped.C_52592795;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_95231345;

public interface InventoryLike {
   default C_95231345 getDisplayName() {
      C_43616774 i = (C_43616774)this;
      return (C_95231345)(i.m_31685808() ? new C_69136080(i.m_03432210()) : new C_52592795(i.m_03432210()));
   }
}
