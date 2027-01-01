package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.ForeignCalls;

public final class EntityMods {
   private static final String ARC = "dev.aetheris.mc189.perf.mixin.arcentity.";
   private static final String ITEM = "dev.aetheris.mc189.perf.mixin.arcentity.RenderItemArcEntityMixin";
   static final boolean ITEMS = changed(
      "how items are drawn: entities that hold one are drawn the vanilla way",
      ForeignCalls.inBut(
         "dev.aetheris.mc189.perf.mixin.arcentity.RenderItemArcEntityMixin",
         "aetheris$arcItem",
         "dev.aetheris.mc189.perf.mixin.entlimits.RenderItemGlintMixin",
         "aetheris$limitGlint"
      ),
      ForeignCalls.in("dev.aetheris.mc189.perf.mixin.arcentity.RenderItemArcEntityMixin", "aetheris$arcGlintLayer")
   );
   private static final ForeignCalls.Change TINTS = ForeignCalls.from(
      "dev.aetheris.mc189.perf.mixin.arcentity.RendererLivingEntityArcEntityMixin",
      "aetheris$arcBrightness",
      "dev.aetheris.mc189.mixin.HitColorMixin",
      "aetheris$red"
   );
   public static final boolean TINT = TINTS != null;
   static final boolean ANY_TINT = TINT && TINTS.anywhere();

   private EntityMods() {
   }

   private static boolean changed(String what, String... by) {
      for (String mod : by) {
         if (mod != null) {
            AetherisClient.LOGGER.info("[arc] entities: {} changes {}", mod, what);
            return true;
         }
      }

      return false;
   }

   static {
      if (TINT) {
         AetherisClient.LOGGER
            .info(
               "[arc] entities: {} changes their colour: {} drawn the vanilla way",
               TINTS.by(),
               ANY_TINT ? "players, armour stands and mobs are" : "hurt ones are"
            );
      }
   }
}
