package dev.aetheris.mc189.perf.mixin.blockstates;

import com.google.common.collect.ImmutableList;
import dev.aetheris.mc189.perf.boot.BlockStates;
import dev.aetheris.mc189.perf.boot.StateTable;
import java.util.Map;
import net.minecraft.unmapped.C_06229646;
import net.minecraft.unmapped.C_35946071;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_06229646.class})
public abstract class BlockStateMixin {
   @Shadow
   @Final
   private ImmutableList<C_35946071> f_02084018;
   @Unique
   private StateTable aetheris$table;
   @Unique
   private int aetheris$added;
   @Unique
   private int aetheris$passed;

   @Redirect(
      method = {"<init>"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
         remap = false
      )},
      require = 0
   )
   private Object aetheris$place(Map<Object, Object> byProperties, Object map, Object state) {
      int index = this.aetheris$added++;
      if (index == 0) {
         this.aetheris$table = BlockStates.begin((C_06229646)(Object)this, this.f_02084018, state);
      }

      StateTable table = this.aetheris$table;
      if (table != null) {
         ((BlockStates.Placed)state).aetheris$place(table, index);
         if (!BlockStates.CHECK) {
            return null;
         }
      }

      return byProperties.put(map, state);
   }

   @Redirect(
      method = {"<init>"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/block/state/BlockState$StateImplementation;buildPropertyValueTable(Ljava/util/Map;)V"
      )},
      require = 0
   )
   private void aetheris$skipTable(@Coerce Object state, Map<?, ?> byProperties) {
      StateTable table = this.aetheris$table;
      if (table == null || BlockStates.CHECK) {
         ((BlockStates.Placed)state).aetheris$buildTable(byProperties);
         if (table != null) {
            BlockStates.check(table, this.aetheris$passed++, (BlockStates.Placed)state, this.f_02084018);
         }
      }
   }
}
