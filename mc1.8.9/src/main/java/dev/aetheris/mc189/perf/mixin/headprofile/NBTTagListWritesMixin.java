package dev.aetheris.mc189.perf.mixin.headprofile;

import dev.aetheris.mc189.perf.skin.HeadProfiles;
import java.util.List;
import net.minecraft.unmapped.C_79370641;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_79370641.class})
public abstract class NBTTagListWritesMixin implements HeadProfiles.Counted {
   @Unique
   private int aetheris$writes;

   @Override
   public int aetheris$writes() {
      return this.aetheris$writes;
   }

   @Redirect(
      method = {"read", "appendTag"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/List;add(Ljava/lang/Object;)Z"
      )}
   )
   private boolean aetheris$add(List list, Object tag) {
      this.aetheris$writes++;
      return list.add(tag);
   }

   @Redirect(
      method = {"set"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/List;set(ILjava/lang/Object;)Ljava/lang/Object;"
      )}
   )
   private Object aetheris$set(List list, int index, Object tag) {
      this.aetheris$writes++;
      return list.set(index, tag);
   }

   @Redirect(
      method = {"removeTag"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/List;remove(I)Ljava/lang/Object;"
      )}
   )
   private Object aetheris$remove(List list, int index) {
      this.aetheris$writes++;
      return list.remove(index);
   }
}
