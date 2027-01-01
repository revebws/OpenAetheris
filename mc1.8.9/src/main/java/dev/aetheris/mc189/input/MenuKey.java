package dev.aetheris.mc189.input;

import dev.aetheris.core.setting.KeySetting;
import dev.aetheris.mc189.AetherisClient;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_76792751;

public final class MenuKey extends C_23708450 {
   public static final String DESCRIPTION = "Open Aetheris menu";
   public static final String CATEGORY = "Aetheris";
   private static MenuKey instance;
   public static int keyFromOptionsAtStart;
   private KeySetting setting;
   private Minecraft mc;

   private MenuKey() {
      super("Open Aetheris menu", 54, "Aetheris");
   }

   public static MenuKey create() {
      if (instance == null) {
         instance = new MenuKey();
      }

      return instance;
   }

   public static MenuKey get() {
      return instance;
   }

   public static int bind(Minecraft minecraft, KeySetting openGuiKey) {
      MenuKey k = create();
      int fromOptions = k.m_31350030();
      keyFromOptionsAtStart = fromOptions;
      k.mc = minecraft;
      k.setting = openGuiKey;
      openGuiKey.observe(k::copyFromSetting);
      if (fromOptions != openGuiKey.get()) {
         AetherisClient.LOGGER
            .info("[menukey] config.json key {} replaces options.txt key {}", C_76792751.m_24794391(openGuiKey.get()), C_76792751.m_24794391(fromOptions));
         k.copyFromSetting();
      }

      return fromOptions;
   }

   @Override
   public void m_05281935(int keyCode) {
      super.m_05281935(keyCode);
      if (this.setting != null) {
         this.setting.set(keyCode);
      }
   }

   private void copyFromSetting() {
      int code = this.setting.get();
      if (this.m_31350030() != code) {
         super.m_05281935(code);
         C_23708450.m_95396469();
         if (this.mc != null && this.mc.f_58088711 != null) {
            this.mc.f_58088711.m_18664673();
         }
      }
   }

   public static boolean matchesKey(int keyCode) {
      MenuKey k = instance;
      return k != null && keyCode != 0 && keyCode == k.m_31350030();
   }

   public static boolean matchesMouse(int button) {
      MenuKey k = instance;
      return k != null && button > 1 && k.m_31350030() == button - 100;
   }
}
