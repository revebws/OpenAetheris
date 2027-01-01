package net.minecraft.client.resources;

import java.util.UUID;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23527099;

public final class DefaultPlayerSkin {
   private DefaultPlayerSkin() {
   }

   public static C_22168528 getDefaultSkinLegacy() {
      return C_23527099.f_26891498;
   }

   public static C_22168528 getDefaultSkin(UUID id) {
      return C_23527099.f_26891498;
   }

   public static String getSkinType(UUID id) {
      return "default";
   }
}
