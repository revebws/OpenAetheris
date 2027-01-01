package dev.aetheris.mc189.perf.mixin.groupmemo;

import dev.aetheris.mc189.arc.GroupMemo;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_42232651.class})
public abstract class EntityGroupMemoMixin implements GroupMemo.Holder {
   @Unique
   private GroupMemo.Groups aetheris$groupMemo;

   @Override
   public GroupMemo.Groups aetheris$groupMemo() {
      GroupMemo.Groups m = this.aetheris$groupMemo;
      if (m == null) {
         m = new GroupMemo.Groups();
         this.aetheris$groupMemo = m;
      }

      return m;
   }
}
