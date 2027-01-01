package dev.aetheris.mc189.perf.mixin.blockstates;

import com.google.common.collect.ImmutableTable;
import dev.aetheris.mc189.perf.boot.BlockStates;
import dev.aetheris.mc189.perf.boot.StateTable;
import java.util.Map;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_35946071;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   targets = {"net.minecraft.block.state.BlockState$StateImplementation"}
)
public abstract class StateImplementationMixin implements BlockStates.Placed {
   @Shadow
   private ImmutableTable<C_35946071, Comparable, C_15815210> f_47177003;
   @Unique
   private StateTable aetheris$table;
   @Unique
   private int aetheris$index;

   @Shadow
   public abstract void m_82245507(Map var1);

   @Override
   public void aetheris$place(StateTable table, int index) {
      table.put(index, (C_15815210)this);
      this.aetheris$index = index;
      this.aetheris$table = table;
   }

   @Override
   public void aetheris$buildTable(Map<?, ?> states) {
      this.m_82245507(states);
   }

   @Override
   public Object aetheris$ask(Object property, Object value) {
      return this.f_47177003.get(property, value);
   }

   @Redirect(
      method = {"withProperty"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/google/common/collect/ImmutableTable;get(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
         remap = false
      )},
      require = 0
   )
   private Object aetheris$neighbour(ImmutableTable<?, ?, ?> own, Object property, Object value) {
      StateTable table = this.aetheris$table;
      return table == null ? own.get(property, value) : table.neighbour(this.aetheris$index, property, value);
   }
}
