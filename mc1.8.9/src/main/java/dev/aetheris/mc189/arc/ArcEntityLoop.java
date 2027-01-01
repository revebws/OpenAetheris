package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcEntity;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.compat.GlLimits;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.matrix.MatrixMirror;
import dev.aetheris.mc189.perf.mixin.arcentity.ActiveRenderInfoArcEntityAccessor;
import dev.aetheris.mc189.perf.mixin.arcentity.EntityRendererArcEntityInvoker;
import java.nio.FloatBuffer;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_03289195;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_60973827;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_78125257;
import net.minecraft.unmapped.C_93577926;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.GLContext;

public final class ArcEntityLoop {
   private static final boolean TIMING = System.getProperty("aetheris.bench") != null;
   private static final boolean GL_ONLY = Opt.arcEntityOnlyRequested();
   private static ContextCapabilities caps;
   private static final float[] projection = new float[16];
   private static final float[] modelview = new float[16];
   private static final Set<String> LOGGED = new HashSet<>();
   static long frames;
   static long inView;
   static long skipped;
   static long skippedOther;
   static long skippedBlockEntities;
   static long nanos;
   static String lastSkipped = "";

   private ArcEntityLoop() {
   }

   static void initArcFrame() {
      caps = GLContext.getCapabilities();
   }

   public static boolean glOnly() {
      return GL_ONLY;
   }

   public static void d3d11(C_03140863 er, float partialTicks) {
      if (!ArcWorld.terrain()) {
         owned(er, partialTicks, null);
      }
   }

   static void inWorld(C_03140863 er, float partialTicks, C_60973827 frustum) {
      owned(er, partialTicks, frustum);
   }

   private static void owned(C_03140863 er, float partialTicks, C_60973827 worldFrustum) {
      if (ArcEntityBridge.active() && caps != null) {
         boolean blend = EntityCapture.MAIN.blend;
         boolean depthMask = EntityCapture.MAIN.depthMask;
         boolean lighting = EntityCapture.MAIN.lighting;
         boolean alphaTest = EntityCapture.MAIN.alphaTest;
         boolean cull = EntityCapture.MAIN.cull;
         int activeTexture = EntityCapture.MAIN.activeTexture;
         int blendSrc = EntityCapture.MAIN.blendSrc;
         int blendDst = EntityCapture.MAIN.blendDst;
         int blendAlpha = EntityCapture.MAIN.blendAlpha;
         float lightS = EntityCapture.MAIN.lightS;
         float lightT = EntityCapture.MAIN.lightT;
         int unit = TextureMirror.unitIndex();
         EntityCapture.glOff = true;
         EntityCapture.noVanilla = true;

         try {
            run(er, partialTicks, true, worldFrustum);
         } finally {
            EntityCapture.glOff = false;
            EntityCapture.noVanilla = false;
            EntityCapture.MAIN.blend = blend;
            EntityCapture.MAIN.depthMask = depthMask;
            EntityCapture.MAIN.lighting = lighting;
            EntityCapture.MAIN.alphaTest = alphaTest;
            EntityCapture.MAIN.cull = cull;
            EntityCapture.MAIN.activeTexture = activeTexture;
            EntityCapture.MAIN.blendSrc = blendSrc;
            EntityCapture.MAIN.blendDst = blendDst;
            EntityCapture.MAIN.blendAlpha = blendAlpha;
            EntityCapture.MAIN.lightS = lightS;
            EntityCapture.MAIN.lightT = lightT;
            TextureMirror.restoreUnit(unit);
            MatrixMirror.stale();
         }
      }
   }

   public static boolean gl(C_03140863 er, float partialTicks) {
      Minecraft mc = Minecraft.m_20213497();
      if (GL_ONLY && ArcEntityBridge.active() && mc.f_26407825 != null) {
         EntityRendererArcEntityInvoker inv = (EntityRendererArcEntityInvoker)er;
         inv.aetheris$arcUpdateLightmap(partialTicks);
         if (mc.m_67314413() == null) {
            mc.m_07664876(mc.f_28396371);
         }

         er.m_09175101(partialTicks);
         C_37925375.m_22122865(0, 0, mc.f_31800787, mc.f_74192110);
         inv.aetheris$arcUpdateFogColor(partialTicks);
         C_37925375.m_10221654(16640);
         EntityCapture.noVanilla = true;

         try {
            run(er, partialTicks, false, null);
         } finally {
            EntityCapture.noVanilla = false;
         }

         return true;
      } else {
         return false;
      }
   }

   private static void run(C_03140863 er, float partialTicks, boolean d3d11, C_60973827 worldFrustum) {
      long t0 = TIMING ? System.nanoTime() : 0L;
      Minecraft mc = Minecraft.m_20213497();
      EntityRendererArcEntityInvoker inv = (EntityRendererArcEntityInvoker)er;
      C_42232651 view = mc.m_67314413();
      if (view != null && mc.f_26407825 != null) {
         C_60973827 camera = worldFrustum;
         if (worldFrustum == null) {
            inv.aetheris$arcSetupCamera(partialTicks, 2);
            C_93577926.m_15661785(mc.f_28396371, mc.f_58088711.f_33865429 == 2);
            camera = new C_60973827();
            camera.m_17202372(
               view.f_09368719 + (view.f_78826675 - view.f_09368719) * partialTicks,
               view.f_93723721 + (view.f_31030949 - view.f_93723721) * partialTicks,
               view.f_84066837 + (view.f_97691941 - view.f_84066837) * partialTicks
            );
            inv.aetheris$arcSetupFog(0, partialTicks);
         }

         C_37925375.m_62426402();
         C_37925375.m_85656715(515);
         C_37925375.m_94091499(true);
         C_37925375.m_15324905();
         C_37925375.m_65692258();
         C_37925375.m_65380947(516, 0.1F);
         C_37925375.m_72824863();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_37925375.m_79158255(C_16155876.f_46745136);
         C_37925375.m_33736929();
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         if (d3d11) {
            C_37925375.m_58735801();
            C_37925375.m_79158255(C_16155876.f_46745136);
         } else {
            C_14999373.m_00064778();
            er.m_72834990();
         }

         C_32232284 rm = mc.m_64046137();
         rm.m_62512441(mc.f_26407825, mc.f_21497584, view, mc.f_30642501, mc.f_58088711, partialTicks);
         rm.m_13250309(
            view.f_09368719 + (view.f_78826675 - view.f_09368719) * partialTicks,
            view.f_93723721 + (view.f_31030949 - view.f_93723721) * partialTicks,
            view.f_84066837 + (view.f_97691941 - view.f_84066837) * partialTicks
         );
         boolean debugBoxes = rm.m_06540705();
         rm.m_72442377(false);

         try {
            ArcEntityBridge.beginLoop();
            if (ArcEntityBridge.inLoop()) {
               entities(mc, rm, camera, view, partialTicks);
               ArcEntityBridge.flush();
            }

            if (worldFrustum != null) {
               blockEntities(rm);
            }
         } finally {
            ArcEntityBridge.endLoop();
            rm.m_72442377(debugBoxes);
            if (!d3d11) {
               C_14999373.m_94129982();
               er.m_43380338();
            }
         }

         frames++;
         if (TIMING) {
            nanos = nanos + (System.nanoTime() - t0);
         }
      }
   }

   private static void entities(Minecraft mc, C_32232284 rm, C_60973827 camera, C_42232651 view, float partialTicks) {
      double cx = view.f_59999765 + (view.f_78826675 - view.f_59999765) * partialTicks;
      double cy = view.f_90348373 + (view.f_31030949 - view.f_90348373) * partialTicks;
      double cz = view.f_88346412 + (view.f_97691941 - view.f_88346412) * partialTicks;
      List<C_42232651> weather = mc.f_26407825.f_15349422;

      for (int i = 0; i < weather.size(); i++) {
         if (weather.get(i).m_06081097(cx, cy, cz)) {
            skippedOther++;
         }
      }

      boolean sleeping = view instanceof C_74425583 && ((C_74425583)view).m_18110524();
      boolean firstPerson = mc.f_58088711.f_33865429 == 0 && !sleeping;
      List<C_42232651> list = mc.f_26407825.f_97717459;

      for (int ix = 0; ix < list.size(); ix++) {
         C_42232651 e = list.get(ix);
         if (!rm.m_97237551(e, camera, cx, cy, cz) && e.f_31600557 != mc.f_28396371) {
            if (e instanceof C_03289195) {
               skippedOther++;
            }
         } else if ((e != view || !firstPerson) && (e.f_31030949 < 0.0 || e.f_31030949 >= 256.0 || mc.f_26407825.m_09893682(new C_32594356(e)))) {
            inView++;
            C_53593123<C_42232651> r = rm.m_12262986(e);
            if (r != null && ArcEntityBridge.covers(r, e)) {
               rm.m_04725208(e, partialTicks);
            } else {
               skip(e, r == null ? "no renderer" : "not covered by arcentity");
            }
         }
      }
   }

   private static void blockEntities(C_32232284 rm) {
      C_78125257[] sections = ArcTerrainBridge.blockEntitySections();
      boolean baked = TileBake.active();
      int s = 0;

      for (int n = ArcTerrainBridge.blockEntitySectionCount(); s < n; s++) {
         C_78125257 cc = sections[s];
         List<C_40735137> all = cc.m_84877672();
         List<C_40735137> list = baked ? TileBake.tileEntities(cc, all) : all;
         int i = 0;

         for (int m = list.size(); i < m; i++) {
            C_40735137 te = list.get(i);
            if (!(te.m_88525252(rm.f_38088493, rm.f_85335818, rm.f_51446732) >= te.m_63676680())) {
               skippedBlockEntities++;
               String name = te.getClass().getSimpleName();
               if (LOGGED.size() < 64 && LOGGED.add(name + ": block entity")) {
                  AetherisClient.LOGGER
                     .info(
                        "[arc] entity pass: block entity {} skipped ({}); block entities the terrain pass does not bake are not drawn in this mode",
                        name,
                        baked ? "not baked by tebake" : "tebake off"
                     );
               }
            }
         }
      }
   }

   static void skip(C_42232651 e, String why) {
      skipped++;
      String name = e.getClass().getSimpleName();
      lastSkipped = name;
      if (LOGGED.size() < 64 && LOGGED.add(name + ": " + why)) {
         AetherisClient.LOGGER.info("[arc] entity pass: {} skipped ({}); entities ARC does not draw are not drawn in this mode", name, why);
      }
   }

   static void sendView(ArcEntity e) {
      sendView(e, 0.0, 0.0, 0.0);
   }

   static void sendView(ArcEntity e, double x, double y, double z) {
      FloatBuffer p = ActiveRenderInfoArcEntityAccessor.aetheris$arcProjection();
      FloatBuffer m = ActiveRenderInfoArcEntityAccessor.aetheris$arcModelview();

      for (int i = 0; i < 16; i++) {
         projection[i] = p.get(i);
         modelview[i] = m.get(i);
      }

      if (x != 0.0 || y != 0.0 || z != 0.0) {
         for (int i = 0; i < 4; i++) {
            modelview[12 + i] = (float)(modelview[i] * x + modelview[4 + i] * y + modelview[8 + i] * z + modelview[12 + i]);
         }
      }

      int mode = 0;
      if (!AetherisClient.suppressFog) {
         int f = ArcTerrainBridge.fogMode;
         mode = f == 9729 ? 1 : (f == 2049 ? 3 : 2);
      }

      EntityRendererArcEntityInvoker fog = (EntityRendererArcEntityInvoker)Minecraft.m_20213497().f_19113424;
      e.entityView(
         projection,
         modelview,
         mode,
         ArcTerrainBridge.fogStart,
         ArcTerrainBridge.fogEnd,
         ArcTerrainBridge.fogDensity,
         GlLimits.unit(fog.aetheris$arcFogRed()),
         GlLimits.unit(fog.aetheris$arcFogGreen()),
         GlLimits.unit(fog.aetheris$arcFogBlue()),
         caps != null && caps.GL_NV_fog_distance
      );
      e.entityLightmap(fog.aetheris$arcLightmap().m_94041999());
   }

   static void resetStats() {
      frames = 0L;
      inView = 0L;
      skipped = 0L;
      skippedOther = 0L;
      skippedBlockEntities = 0L;
      nanos = 0L;
   }
}
