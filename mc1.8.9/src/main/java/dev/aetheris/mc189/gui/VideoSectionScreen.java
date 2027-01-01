package dev.aetheris.mc189.gui;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.mc189.mixin.GuiOptionsRowListAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_39943829;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_90932323;
import net.minecraft.unmapped.C_39943829.C_51567898;
import net.minecraft.unmapped.C_76792751.C_92207510;

public final class VideoSectionScreen extends C_85740840 implements VideoOptionEntries {
   private static final int FIRST_ID = 7800;
   private final C_85740840 parent;
   private final String section;
   private final C_92207510[] vanilla;
   private final List<C_85125467> entries = new ArrayList<>();
   private C_39943829 list;

   public VideoSectionScreen(C_85740840 parent, String section, C_92207510... vanilla) {
      this.parent = parent;
      this.section = section;
      this.vanilla = vanilla;
   }

   public String getSection() {
      return this.section;
   }

   @Override
   public void m_41805697() {
      this.f_78519977.clear();
      this.f_78519977.add(new C_85125467(200, this.f_05230747 / 2 - 100, this.f_07021018 - 27, C_38554624.m_54126296("gui.done")));
      this.list = new C_39943829(this.f_78495264, this.f_05230747, this.f_07021018, 32, this.f_07021018 - 32, 25, this.vanilla);
      this.entries.clear();
      AetherisCore core = AetherisCore.get();
      if (core != null) {
         int left = this.f_05230747 / 2 - 155;
         int id = 7800;

         for (Setting<?> s : core.modules.video.getSettings()) {
            if (s.getSection().equals(this.section)) {
               C_85125467 b = VanillaOptions.create(id++, left, 0, s);
               if (b != null) {
                  this.entries.add(b);
               }
            }
         }

         List<C_51567898> rows = ((GuiOptionsRowListAccessor)this.list).aetheris$rows();
         VanillaOptions.appendRows(rows, this.entries, left, true);
      }
   }

   @Override
   public void m_29921564() {
      super.m_29921564();
      this.list.m_97643239();
   }

   @Override
   protected void m_29116903(char typedChar, int keyCode) {
      if (keyCode == 1) {
         this.back();
      } else {
         super.m_29116903(typedChar, keyCode);
      }
   }

   @Override
   protected void m_30778170(C_85125467 button) {
      if (button.f_89460239 && button.f_92999450 == 200) {
         this.back();
      }
   }

   private void back() {
      this.f_78495264.f_58088711.m_18664673();
      this.f_78495264.m_52715402(this.parent);
   }

   @Override
   protected void m_23755539(int mouseX, int mouseY, int mouseButton) {
      super.m_23755539(mouseX, mouseY, mouseButton);
      this.list.m_29843171(mouseX, mouseY, mouseButton);
   }

   @Override
   protected void m_47537840(int mouseX, int mouseY, int state) {
      super.m_47537840(mouseX, mouseY, state);
      this.list.m_33824159(mouseX, mouseY, state);
   }

   @Override
   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      this.m_34695786();
      this.list.m_60498464(mouseX, mouseY, partialTicks);
      this.m_50067982(this.f_11884601, C_38554624.m_54126296("options.videoTitle") + " › " + this.section, this.f_05230747 / 2, 5, 16777215);
      super.m_93956703(mouseX, mouseY, partialTicks);
   }

   @Override
   public List<C_85125467> aetheris$videoEntries() {
      return this.entries;
   }

   @Override
   public C_90932323 aetheris$optionsList() {
      return this.list;
   }
}
