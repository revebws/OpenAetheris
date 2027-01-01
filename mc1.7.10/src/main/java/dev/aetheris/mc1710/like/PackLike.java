package dev.aetheris.mc1710.like;

import net.minecraft.unmapped.C_53553981;
import net.minecraft.unmapped.C_75889634;

public interface PackLike {
   default int m_91401341() {
      C_75889634 meta = ((C_53553981)this).f_11567711;
      return meta == null ? 0 : meta.m_10498517();
   }
}
