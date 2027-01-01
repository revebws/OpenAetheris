package net.minecraft.util;

import java.util.Iterator;
import java.util.NoSuchElementException;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_94584382;

public class BlockPos extends Vec3i {
   public static final BlockPos ORIGIN = new BlockPos(0, 0, 0);

   public BlockPos(int x, int y, int z) {
      super(x, y, z);
   }

   public BlockPos(double x, double y, double z) {
      super(x, y, z);
   }

   public BlockPos(C_42232651 at) {
      super(at.f_78826675, feet(at), at.f_97691941);
   }

   public BlockPos(C_94584382 at) {
      super(at.f_96140729, at.f_95060918, at.f_88390642);
   }

   public BlockPos(Vec3i at) {
      super(at.getX(), at.getY(), at.getZ());
   }

   private static double feet(C_42232651 e) {
      return e.f_31030949 - e.f_85480687;
   }

   public BlockPos add(double x, double y, double z) {
      return new BlockPos(this.getX() + x, this.getY() + y, this.getZ() + z);
   }

   public BlockPos add(int x, int y, int z) {
      return new BlockPos(this.getX() + x, this.getY() + y, this.getZ() + z);
   }

   public BlockPos add(Vec3i by) {
      return this.add(by.getX(), by.getY(), by.getZ());
   }

   public BlockPos subtract(Vec3i by) {
      return this.add(-by.getX(), -by.getY(), -by.getZ());
   }

   public BlockPos up() {
      return this.up(1);
   }

   public BlockPos up(int n) {
      return this.add(0, n, 0);
   }

   public BlockPos down() {
      return this.up(-1);
   }

   public BlockPos down(int n) {
      return this.up(-n);
   }

   public BlockPos north() {
      return this.north(1);
   }

   public BlockPos north(int n) {
      return this.add(0, 0, -n);
   }

   public BlockPos south() {
      return this.north(-1);
   }

   public BlockPos south(int n) {
      return this.north(-n);
   }

   public BlockPos east() {
      return this.east(1);
   }

   public BlockPos east(int n) {
      return this.add(n, 0, 0);
   }

   public BlockPos west() {
      return this.east(-1);
   }

   public BlockPos west(int n) {
      return this.east(-n);
   }

   public BlockPos offset(C_28786548 side) {
      return this.offset(side, 1);
   }

   public BlockPos offset(C_28786548 side, int n) {
      return this.add(side.m_48689500() * n, side.m_29389506() * n, side.m_22521050() * n);
   }

   public long toLong() {
      return (this.getX() & 67108863L) << 38 | (this.getY() & 4095L) << 26 | this.getZ() & 67108863L;
   }

   public static BlockPos fromLong(long v) {
      return new BlockPos((int)(v >> 38), (int)(v << 26 >> 52), (int)(v << 38 >> 38));
   }

   public static Iterable<BlockPos> getAllInBox(BlockPos a, BlockPos b) {
      Iterable<BlockPos.MutableBlockPos> all = getAllInBoxMutable(a, b);
      return () -> {
         final Iterator<BlockPos.MutableBlockPos> i = all.iterator();
         return new Iterator<BlockPos>() {
            @Override
            public boolean hasNext() {
               return i.hasNext();
            }

            public BlockPos next() {
               return new BlockPos(i.next());
            }
         };
      };
   }

   public static Iterable<BlockPos.MutableBlockPos> getAllInBoxMutable(BlockPos a, BlockPos b) {
      int x0 = Math.min(a.getX(), b.getX());
      int y0 = Math.min(a.getY(), b.getY());
      int z0 = Math.min(a.getZ(), b.getZ());
      int w = Math.abs(a.getX() - b.getX()) + 1;
      int h = Math.abs(a.getY() - b.getY()) + 1;
      int d = Math.abs(a.getZ() - b.getZ()) + 1;
      long all = (long)w * h * d;
      return () -> new Iterator<BlockPos.MutableBlockPos>() {
         private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
         private long i;

         @Override
         public boolean hasNext() {
            return this.i < all;
         }

         public BlockPos.MutableBlockPos next() {
            if (this.i >= all) {
               throw new NoSuchElementException();
            } else {
               long n = this.i++;
               return this.at.set(x0 + (int)(n % w), y0 + (int)(n / w % h), z0 + (int)(n / w / h));
            }
         }
      };
   }

   public static final class MutableBlockPos extends BlockPos {
      private int x;
      private int y;
      private int z;

      public MutableBlockPos() {
         this(0, 0, 0);
      }

      public MutableBlockPos(int x, int y, int z) {
         super(0, 0, 0);
         this.set(x, y, z);
      }

      @Override
      public int getX() {
         return this.x;
      }

      @Override
      public int getY() {
         return this.y;
      }

      @Override
      public int getZ() {
         return this.z;
      }

      public BlockPos.MutableBlockPos set(int x, int y, int z) {
         this.x = x;
         this.y = y;
         this.z = z;
         return this;
      }
   }
}
