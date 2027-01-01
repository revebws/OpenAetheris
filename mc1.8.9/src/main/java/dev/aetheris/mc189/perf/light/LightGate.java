package dev.aetheris.mc189.perf.light;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.ForeignHooks;
import dev.aetheris.mc189.perf.Opt;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_66617355;

public final class LightGate {
   public static final boolean OPEN;
   public static final boolean ENTITIES;

   private LightGate() {
   }

   private static int classes(Class<?>... loaded) {
      return loaded.length;
   }

   private static String closed(String owner, int loaded, String... mixins) {
      String asked = System.getProperty("aetheris.diag.lightGate", "");
      if (!asked.equals("open") && Opt.enabled("lighthooks")) {
         return asked.equals("closed") ? "asked for" : ForeignHooks.in(owner, mixins);
      } else {
         return null;
      }
   }

   static {
      String why = closed(
         "WorldLightHooksMixin",
         classes(C_64041439.class, C_34399650.class, C_14917579.class, C_56057114.class, C_66617355.class),
         "WorldLightHooksMixin",
         "WorldClientLightHooksMixin",
         "ChunkLightHooksMixin",
         "ExtendedBlockStorageLightHooksMixin",
         "NibbleArrayLightHooksMixin"
      );
      String entity = closed("EntityLightHooksMixin", classes(C_42232651.class), "EntityLightHooksMixin");
      OPEN = why == null;
      ENTITIES = OPEN && entity == null;
      if (OPEN) {
         AetherisClient.LOGGER.info("[light] kept and read directly: no other mod's code in the light methods");
      } else {
         AetherisClient.LOGGER.info("[light] asked from the game every time (entities, block entities, particles, shadows; not the terrain): {}", why);
      }

      if (entity != null) {
         AetherisClient.LOGGER.info("[light] the light of entities is not kept: {}", entity);
      }
   }
}
