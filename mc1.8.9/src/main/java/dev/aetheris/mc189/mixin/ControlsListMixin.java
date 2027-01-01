package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.gui.ControlsSearch;
import dev.aetheris.ui.KeyBindsSearch;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_36550219;
import net.minecraft.unmapped.C_36550219.C_66337664;
import net.minecraft.unmapped.C_90932323.C_14718929;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_36550219.class})
public abstract class ControlsListMixin implements ControlsSearch.Rows {
   @Shadow
   @Final
   @Mutable
   private C_14718929[] f_55584428;
   @Unique
   private List<C_14718929> aetheris$all;

   @Override
   public boolean aetheris$show(Predicate<C_23708450> fits) {
      if (this.aetheris$all == null) {
         this.aetheris$all = List.of(this.f_55584428);
      }

      this.f_55584428 = KeyBindsSearch.rows(
            this.aetheris$all, row -> !(row instanceof C_66337664), row -> fits.test(((KeyEntryAccessor)row).aetheris$keyBinding())
         )
         .toArray(new C_14718929[0]);
      return this.f_55584428.length > 0;
   }
}
