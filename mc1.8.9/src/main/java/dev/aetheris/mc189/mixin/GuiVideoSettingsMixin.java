package dev.aetheris.mc189.mixin;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.VideoSettings;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.mc189.gui.RendererButton;
import dev.aetheris.mc189.gui.ShadersScreen;
import dev.aetheris.mc189.gui.VanillaOptions;
import dev.aetheris.mc189.gui.VideoOptionEntries;
import dev.aetheris.mc189.gui.VideoSectionScreen;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.unmapped.C_39943829;
import net.minecraft.unmapped.C_42672517;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_90932323;
import net.minecraft.unmapped.C_39943829.C_51567898;
import net.minecraft.unmapped.C_76792751.C_92207510;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_42672517.class})
public abstract class GuiVideoSettingsMixin extends C_85740840 implements VideoOptionEntries {
   @Unique
   private static final int AETHERIS_FIRST_ID = 7700;
   @Shadow
   private C_90932323 f_56679197;
   @Unique
   private final List<C_85125467> aetheris$entries = new ArrayList<>();
   @Unique
   private RendererButton aetheris$renderer;
   @Unique
   private static final List<C_92207510> AETHERIS_MOVED = Arrays.asList(
      C_92207510.f_05039285, C_92207510.f_46053424, C_92207510.f_81383223, C_92207510.f_93841624, C_92207510.f_92105073
   );

   @ModifyArg(
      method = {"initGui"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiOptionsRowList;<init>(Lnet/minecraft/client/Minecraft;IIIII[Lnet/minecraft/client/settings/GameSettings$Options;)V"
      )},
      index = 6
   )
   private C_92207510[] aetheris$mainPageOptions(C_92207510[] options) {
      List<C_92207510> kept = new ArrayList<>();

      for (C_92207510 o : options) {
         if (!AETHERIS_MOVED.contains(o)) {
            kept.add(o);
         }
      }

      return kept.toArray(new C_92207510[0]);
   }

   @Inject(
      method = {"initGui"},
      at = {@At("TAIL")}
   )
   private void aetheris$addVideoOptions(CallbackInfo ci) {
      this.aetheris$entries.clear();
      AetherisCore core = AetherisCore.get();
      if (core != null && this.f_56679197 instanceof C_39943829) {
         int left = this.f_05230747 / 2 - 155;
         int id = 7700;
         List<C_85125467> options = new ArrayList<>();

         for (Setting<?> s : core.modules.video.getSettings()) {
            if (s.getSection().isEmpty()) {
               C_85125467 b = VanillaOptions.create(id++, left, 0, s);
               if (b != null) {
                  options.add(b);
               }
            }
         }

         C_85740840 self = this;
         List<C_85125467> pages = new ArrayList<>();
         pages.add(new VanillaOptions.Link(id++, left, 0, "Shaders", () -> this.f_78495264.m_52715402(new ShadersScreen(this))));

         for (String page : VideoSettings.SECTIONS) {
            pages.add(
               new VanillaOptions.Link(id++, left, 0, page, () -> this.f_78495264.m_52715402(new VideoSectionScreen(self, page, aetheris$vanillaOn(page))))
            );
         }

         List<C_51567898> rows = ((GuiOptionsRowListAccessor)this.f_56679197).aetheris$rows();
         VanillaOptions.appendRows(rows, options, left, true);
         this.aetheris$renderer = new RendererButton(id++, left, 0);
         rows.add(new C_51567898(this.aetheris$renderer, null));
         VanillaOptions.appendRows(rows, pages, left, false);
         this.aetheris$entries.addAll(options);
         this.aetheris$entries.add(this.aetheris$renderer);
         this.aetheris$entries.addAll(pages);
      }
   }

   @Inject(
      method = {"drawScreen"},
      at = {@At("TAIL")}
   )
   private void aetheris$rendererHelp(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
      RendererButton b = this.aetheris$renderer;
      if (b != null && b.m_26949167() && mouseY >= 32 && mouseY < this.f_07021018 - 32) {
         List<String> lines = new ArrayList<>();

         for (String paragraph : b.help()) {
            lines.addAll(this.f_11884601.m_99776868(paragraph, 220));
         }

         this.m_27390762(lines, mouseX, mouseY);
      }
   }

   @Unique
   private static C_92207510[] aetheris$vanillaOn(String page) {
      switch (page) {
         case "Field of View":
            return new C_92207510[]{C_92207510.f_03048628};
         case "Particles":
            return new C_92207510[]{C_92207510.f_46053424};
         case "Details":
            return new C_92207510[]{C_92207510.f_81383223, C_92207510.f_93841624};
         case "Rendering":
            return new C_92207510[]{C_92207510.f_92105073};
         default:
            return new C_92207510[0];
      }
   }

   @Override
   public List<C_85125467> aetheris$videoEntries() {
      return this.aetheris$entries;
   }

   @Override
   public C_90932323 aetheris$optionsList() {
      return this.f_56679197;
   }
}
