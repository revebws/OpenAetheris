package dev.aetheris.mc189.perf.mixin.headprofile;

import dev.aetheris.mc189.perf.armor.LeatherMemo;
import dev.aetheris.mc189.perf.skin.HeadProfiles;
import net.minecraft.unmapped.C_74087615;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_74087615.class})
public abstract class NBTTagCompoundHeadProfileMixin implements HeadProfiles.Owner {
   @Unique
   private HeadProfiles.Kept aetheris$headProfile;

   @Override
   public int aetheris$writes() {
      return ((LeatherMemo.Versioned)this).aetheris$version();
   }

   @Override
   public HeadProfiles.Kept aetheris$headProfile() {
      return this.aetheris$headProfile;
   }

   @Override
   public void aetheris$keepHeadProfile(HeadProfiles.Kept kept) {
      this.aetheris$headProfile = kept;
   }
}
