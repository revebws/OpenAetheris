package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.gui.ControlsSearch;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_03142757;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_22481487;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_36550219;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_67645866;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_67645866.class})
public abstract class ControlsSearchMixin extends C_85740840 implements ControlsSearch.Searched {
   @Unique
   private static final int AETHERIS$RESET_ALL = 201;
   @Shadow
   private C_36550219 f_16993731;
   @Shadow
   private C_85125467 f_53207810;
   @Shadow
   private C_76792751 f_70716301;
   @Shadow
   public C_23708450 f_46607866;
   @Unique
   private final ControlsSearch aetheris$search = new ControlsSearch();
   @Unique
   private boolean aetheris$sure;

   @Shadow
   @Override
   protected abstract void m_30778170(C_85125467 var1);

   @Override
   public ControlsSearch aetheris$search() {
      return this.aetheris$search;
   }

   @Inject(
      method = {"initGui"},
      at = {@At("TAIL")}
   )
   private void aetheris$create(CallbackInfo ci) {
      this.aetheris$search.create(this.f_11884601, this.f_05230747, this.f_16993731, this.f_78519977);
   }

   @Inject(
      method = {"actionPerformed"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$press(C_85125467 button, CallbackInfo ci) {
      if (button.f_92999450 == 7301) {
         this.aetheris$search.toggle(this.f_16993731);
         ci.cancel();
      } else if (button.f_92999450 == 201 && !this.aetheris$sure) {
         this.f_78495264
            .m_52715402(
               new C_22481487(
                  (C_03142757)this,
                  "Reset all key binds?",
                  "Every key bind goes back to its default key.",
                  C_38554624.m_54126296("controls.resetAll"),
                  C_38554624.m_54126296("gui.cancel"),
                  201
               )
            );
         ci.cancel();
      }
   }

   @Override
   public void m_05721067(boolean yes, int id) {
      if (id == 201) {
         if (yes) {
            this.aetheris$sure = true;
            this.m_30778170(this.f_53207810);
            this.aetheris$sure = false;
            this.f_70716301.m_18664673();
         }

         this.f_78495264.m_52715402(this);
      }
   }

   @Inject(
      method = {"mouseClicked"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$click(int mouseX, int mouseY, int button, CallbackInfo ci) {
      if (this.f_46607866 == null && this.aetheris$search.click(mouseX, mouseY, button)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"keyTyped"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$key(char typed, int key, CallbackInfo ci) {
      if (this.f_46607866 == null && this.aetheris$search.key(this.f_16993731, typed, key)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"drawScreen"},
      at = {@At("TAIL")}
   )
   private void aetheris$draw(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
      String about = this.aetheris$search.draw(this.f_16993731, mouseX, mouseY);
      if (about != null) {
         this.m_27390762(this.f_11884601.m_99776868(about, 200), mouseX, mouseY);
         C_14999373.m_94129982();
         GlStateManager.disableLighting();
      }
   }

   @Override
   public void m_47002234() {
      super.m_47002234();
      this.aetheris$search.closed();
   }
}
