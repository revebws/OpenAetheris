package dev.aetheris.shaders;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

public final class StandardUniforms {
   public static final Set<String> NAMES = Collections.unmodifiableSet(
      new TreeSet<>(
         Arrays.asList(
            "aet_DepthRange.diff",
            "aet_DepthRange.far",
            "aet_DepthRange.near",
            "aspectRatio",
            "atlasSize",
            "biome",
            "biome_category",
            "biome_precipitation",
            "blindness",
            "bossBattle",
            "cameraPosition",
            "centerDepthSmooth",
            "darknessFactor",
            "darknessLightFactor",
            "eyeAltitude",
            "eyeBrightness",
            "eyeBrightnessSmooth",
            "far",
            "fogColor",
            "fogShape",
            "frameCounter",
            "frameTime",
            "frameTimeCounter",
            "gbufferModelView",
            "gbufferModelViewInverse",
            "gbufferPreviousModelView",
            "gbufferPreviousProjection",
            "gbufferProjection",
            "gbufferProjectionInverse",
            "heldBlockLightValue",
            "heldBlockLightValue2",
            "heldItemId",
            "heldItemId2",
            "hideGUI",
            "isEyeInWater",
            "is_alive",
            "is_burning",
            "is_child",
            "is_glowing",
            "is_hurt",
            "is_in_lava",
            "is_in_water",
            "is_invisible",
            "is_on_ground",
            "is_ridden",
            "is_riding",
            "is_sneaking",
            "is_sprinting",
            "is_wet",
            "moonPhase",
            "moonPosition",
            "near",
            "nightVision",
            "playerMood",
            "previousCameraPosition",
            "rainStrength",
            "rainfall",
            "screenBrightness",
            "shadowAngle",
            "shadowLightPosition",
            "shadowModelView",
            "shadowModelViewInverse",
            "shadowProjection",
            "shadowProjectionInverse",
            "skyColor",
            "sunAngle",
            "sunPosition",
            "temperature",
            "terrainIconSize",
            "terrainTextureSize",
            "thunderStrength",
            "upPosition",
            "viewHeight",
            "viewWidth",
            "wetness",
            "worldDay",
            "worldTime"
         )
      )
   );

   private StandardUniforms() {
   }

   public static double unit(double v) {
      return v >= 1.0 ? 1.0 : (v > 0.0 ? v : 0.0);
   }
}
