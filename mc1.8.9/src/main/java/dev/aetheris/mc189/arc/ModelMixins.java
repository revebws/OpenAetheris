package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.MixinTargets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_42875126;
import net.minecraft.unmapped.C_67186370;
import net.minecraft.unmapped.C_82280655;
import net.minecraft.unmapped.C_94760802;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

final class ModelMixins {
   static final Set<String> KNOWN = Set.of(
      "dev.aetheris.mc189.mixin.ModelBipedAnimationsMixin",
      "dev.aetheris.mc189.mixin.skins3d.ModelRendererListAccessor",
      "dev.aetheris.mc189.perf.mixin.arcentity.ModelBoxAccessor",
      "dev.aetheris.mc189.perf.mixin.arcentity.ModelRendererArcEntityMixin",
      "dev.aetheris.mc189.perf.mixin.capfast.ModelRendererCapFastMixin",
      "dev.aetheris.mc189.perf.mixin.d3d11frame.ModelListMixin",
      "dev.aetheris.mc189.perf.mixin.diagjoin.ModelRendererJoinMixin",
      "dev.aetheris.mc189.perf.mixin.modeldirect.ModelArmorStandModelDirectMixin",
      "dev.aetheris.mc189.perf.mixin.modeldirect.ModelBipedModelDirectMixin",
      "dev.aetheris.mc189.perf.mixin.modeldirect.ModelPlayerModelDirectMixin",
      "dev.aetheris.mc189.perf.mixin.modeldirectcheck.ModelArmorStandModelDirectCheckMixin",
      "dev.aetheris.mc189.perf.mixin.modeldirectcheck.ModelBipedModelDirectCheckMixin",
      "dev.aetheris.mc189.perf.mixin.modeldirectcheck.ModelPlayerModelDirectCheckMixin",
      "dev.aetheris.mc189.perf.mixin.posememo.ModelArmorStandArmorPoseMemoMixin",
      "dev.aetheris.mc189.perf.mixin.posememo.ModelArmorStandPoseMemoMixin",
      "dev.aetheris.mc189.perf.mixin.posememo.ModelBipedPoseMemoMixin",
      "dev.aetheris.mc189.perf.mixin.tickscene.ModelPlayerSceneAccessor",
      "dev.aetheris.mc189.perf.mixin.posememo.ModelPlayerPoseMemoMixin"
   );
   private static int state;
   private static int partsState;

   private ModelMixins() {
   }

   static boolean open() {
      if (state == 0) {
         decide();
      }

      return state == 1;
   }

   private static void decide() {
      List<String> foreign = new ArrayList<>();
      List<String> ours = new ArrayList<>();
      String unreadable = null;

      try {
         for (Class<?> c : new Class[]{C_36076665.class, C_82280655.class, C_06682593.class, C_42875126.class, C_94760802.class, C_67186370.class}) {
            for (IMixinInfo mixin : MixinTargets.on(c)) {
               String name = mixin.getClassName().replace('/', '.');
               if (!KNOWN.contains(name) && !MixinTargets.onlySits(mixin, c)) {
                  (name.startsWith("dev.aetheris.mc189.") ? ours : foreign).add(name + " on " + c.getSimpleName());
               }
            }
         }
      } catch (Throwable var10) {
         unreadable = "mixin class info not readable (" + var10 + ")";
      }

      state = unreadable == null && foreign.isEmpty() && ours.isEmpty() ? 1 : 2;
      if (state == 1) {
         AetherisClient.LOGGER.info("[modeldirect] on: only Aetheris mixins on the model classes");
      } else {
         if (unreadable != null) {
            AetherisClient.LOGGER.warn("[modeldirect] off, vanilla's path records the models: {}", unreadable);
         }

         if (!foreign.isEmpty()) {
            AetherisClient.LOGGER.info("[modeldirect] off, vanilla's path records the models: mixins of other mods: {}", String.join(", ", foreign));
         }

         if (!ours.isEmpty()) {
            AetherisClient.LOGGER.warn("[modeldirect] off: Aetheris mixins missing from ModelMixins.KNOWN: {}", String.join(", ", ours));
         }
      }
   }

   static boolean partsOpen() {
      if (partsState == 0) {
         decideParts();
      }

      return partsState == 1;
   }

   private static void decideParts() {
      List<String> foreign = new ArrayList<>();
      List<String> ours = new ArrayList<>();
      String unreadable = null;

      try {
         for (Class<?> c : new Class[]{C_94760802.class, C_67186370.class}) {
            for (IMixinInfo mixin : MixinTargets.on(c)) {
               String name = mixin.getClassName().replace('/', '.');
               if (!KNOWN.contains(name) && !MixinTargets.onlySits(mixin, c)) {
                  (name.startsWith("dev.aetheris.mc189.") ? ours : foreign).add(name + " on " + c.getSimpleName());
               }
            }
         }
      } catch (Throwable var10) {
         unreadable = "mixin class info not readable (" + var10 + ")";
      }

      partsState = unreadable == null && foreign.isEmpty() && ours.isEmpty() ? 1 : 2;
      if (partsState == 1) {
         AetherisClient.LOGGER.info("[arcentity] on: only Aetheris mixins on ModelRenderer and ModelBox");
      } else {
         if (unreadable != null) {
            AetherisClient.LOGGER.warn("[arcentity] off, entities are drawn the vanilla way: {}", unreadable);
         }

         if (!foreign.isEmpty()) {
            AetherisClient.LOGGER.info("[arcentity] off, entities are drawn the vanilla way: mixins of other mods: {}", String.join(", ", foreign));
         }

         if (!ours.isEmpty()) {
            AetherisClient.LOGGER.warn("[arcentity] off: Aetheris mixins missing from ModelMixins.KNOWN: {}", String.join(", ", ours));
         }
      }
   }
}
