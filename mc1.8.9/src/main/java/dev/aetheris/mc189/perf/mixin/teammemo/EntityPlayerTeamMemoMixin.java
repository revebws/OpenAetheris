package dev.aetheris.mc189.perf.mixin.teammemo;

import dev.aetheris.mc189.perf.team.TeamMemo;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_72624737;
import net.minecraft.unmapped.C_73166169;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_40996800.class})
public abstract class EntityPlayerTeamMemoMixin {
   @Shadow
   public abstract C_73166169 m_73078432();

   @Shadow
   public abstract String m_98997855();

   @Inject(
      method = {"getTeam"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$keptTeam(CallbackInfoReturnable<C_72624737> cir) {
      ((TeamMemo.Holder)this).aetheris$teamKept(this.m_73078432(), this.m_98997855(), cir);
   }

   @Inject(
      method = {"getTeam"},
      at = {@At("RETURN")}
   )
   private void aetheris$keepTeam(CallbackInfoReturnable<C_72624737> cir) {
      ((TeamMemo.Holder)this).aetheris$teamAnswered(cir.getReturnValue());
   }
}
