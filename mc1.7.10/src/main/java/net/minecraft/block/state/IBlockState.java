package net.minecraft.block.state;

import net.minecraft.unmapped.C_81592558;

public final class IBlockState {
   private static final IBlockState[] ALL = new IBlockState[65536];
   private final C_81592558 block;
   private final int meta;

   private IBlockState(C_81592558 block, int meta) {
      this.block = block;
      this.meta = meta;
   }

   public static IBlockState of(C_81592558 block, int meta) {
      int i = C_81592558.m_63461719(block) << 4 | meta & 15;
      IBlockState s = ALL[i];
      return s != null && s.block == block ? s : make(block, meta & 15, i);
   }

   private static synchronized IBlockState make(C_81592558 block, int meta, int i) {
      IBlockState s = ALL[i];
      return s != null && s.block == block ? s : (ALL[i] = new IBlockState(block, meta));
   }

   public C_81592558 getBlock() {
      return this.block;
   }

   public int getMeta() {
      return this.meta;
   }

   @Override
   public String toString() {
      return C_81592558.f_83036452.m_55287479(this.block) + ":" + this.meta;
   }
}
