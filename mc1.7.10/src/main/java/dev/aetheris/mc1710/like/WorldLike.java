package dev.aetheris.mc1710.like;

import java.util.UUID;
import net.minecraft.block.state.IBlockState;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_57526564;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_92766678;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;

public interface WorldLike {
   default C_40996800 getPlayerEntityByUUID(UUID id) {
      return ((C_64041439)this).m_25677377(id);
   }

   default boolean isBlockLoaded(BlockPos p) {
      return ((C_64041439)this).m_09893682(p.getX(), p.getY(), p.getZ());
   }

   default boolean setBlockState(BlockPos p, IBlockState s) {
      return this.setBlockState(p, s, 3);
   }

   default boolean setBlockState(BlockPos p, IBlockState s, int flags) {
      return ((C_64041439)this).m_70456507(p.getX(), p.getY(), p.getZ(), s.getBlock(), s.getMeta(), flags);
   }

   default boolean setBlockToAir(BlockPos p) {
      return ((C_64041439)this).m_31139476(p.getX(), p.getY(), p.getZ());
   }

   default int getLightFor(C_92766678 kind, BlockPos p) {
      return ((C_64041439)this).m_15475075(kind, p.getX(), p.getY(), p.getZ());
   }

   default int getLight(BlockPos p) {
      return ((C_64041439)this).m_53002591(p.getX(), p.getY(), p.getZ());
   }

   default boolean checkLight(BlockPos p) {
      return ((C_64041439)this).m_85064200(p.getX(), p.getY(), p.getZ());
   }

   default C_14917579 getChunkFromBlockCoords(BlockPos p) {
      return ((C_64041439)this).m_41814513(p.getX(), p.getZ());
   }

   default BlockPos getHeight(BlockPos p) {
      return new BlockPos(p.getX(), ((C_64041439)this).m_97500331(p.getX(), p.getZ()), p.getZ());
   }

   default C_57526564 getDifficulty() {
      return ((C_64041439)this).f_91285239;
   }

   default int getSkylightSubtracted() {
      return ((C_64041439)this).f_34526074;
   }

   default void spawnParticle(EnumParticleTypes kind, double x, double y, double z, double dx, double dy, double dz, int... of) {
      ((C_64041439)this).m_35448615(kind.name(of), x, y, z, dx, dy, dz);
   }

   default void sendBlockBreakProgress(int breaker, BlockPos p, int progress) {
      ((C_64041439)this).m_97254881(breaker, p.getX(), p.getY(), p.getZ(), progress);
   }

   default void playAuxSFXAtEntity(C_40996800 player, int type, BlockPos p, int data) {
      ((C_64041439)this).m_92696259(player, type, p.getX(), p.getY(), p.getZ(), data);
   }
}
