package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.compat.LateCloudDepth;
import dev.aetheris.mc189.compat.ModelBatch;
import dev.aetheris.mc189.compat.ShadowBatch;
import dev.aetheris.mc189.mixin.ChunkProbeDispatcherAccessor;
import dev.aetheris.mc189.mixin.ChunkProbeRenderChunkAccessor;
import dev.aetheris.mc189.mixin.ChunkProbeRenderGlobalAccessor;
import dev.aetheris.mc189.mixin.ChunkProbeRenderInfoAccessor;
import dev.aetheris.mc189.perf.CallbackFree;
import dev.aetheris.mc189.perf.GlDirect;
import dev.aetheris.mc189.perf.alloc.CutAlloc;
import dev.aetheris.mc189.perf.armor.LeatherMemo;
import dev.aetheris.mc189.perf.clouds.CloudCull;
import dev.aetheris.mc189.perf.clouds.CloudFastCull;
import dev.aetheris.mc189.perf.clouds.CloudMeshes;
import dev.aetheris.mc189.perf.clouds.CloudPasses;
import dev.aetheris.mc189.perf.cull.TileCull;
import dev.aetheris.mc189.perf.font.LabelKeep;
import dev.aetheris.mc189.perf.font.LabelStream;
import dev.aetheris.mc189.perf.gui.HudKeep;
import dev.aetheris.mc189.perf.gui.VignetteSkip;
import dev.aetheris.mc189.perf.items.ItemLists;
import dev.aetheris.mc189.perf.limits.FastLabels;
import dev.aetheris.mc189.perf.mixin.arcentity.MinecraftTimerAccessor;
import dev.aetheris.mc189.perf.particle.ParticleList;
import dev.aetheris.mc189.perf.particle.ParticlePack;
import dev.aetheris.mc189.perf.present.PresentDefer;
import dev.aetheris.mc189.perf.render.BoxMemo;
import dev.aetheris.mc189.perf.shadow.ShadowFast;
import dev.aetheris.mc189.perf.shadow.ShadowPos;
import dev.aetheris.mc189.perf.text.TextJoin;
import dev.aetheris.mc189.perf.vertex.QuadWords;
import dev.aetheris.mc189.perf.walk.TerrainWalk;
import dev.aetheris.mc189.perf.walk.WideWalk;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_51413985;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_78125257;
import net.minecraft.unmapped.C_82837181;
import net.minecraft.unmapped.C_10443251.C_56152438;

public final class EntityAbShot {
   private static final String[] OPTS = System.getProperty("aetheris.abshot.opt", "arcentity").trim().split("\\s*,\\s*");
   private static final String[] VIEWS = System.getProperty("aetheris.abshot.after") != null
      ? new String[]{""}
      : System.getProperty("aetheris.abshot.views", "").trim().split("\\s*/\\s*");
   private static final int VIEW_SETTLE = 40;
   private static final int SETTLED_FROM = Integer.getInteger("aetheris.abshot.settledFrom", Integer.MAX_VALUE);
   private static final int QUIET = 3;
   private static final int MAX_WAIT = 4000;
   private static int quiet;
   private static int waited;
   private static int view = -1;
   private static int viewWait;
   private static double[] home;
   private static int which;
   private static String OPT = OPTS[0];
   private static final boolean LEAVE_OFF = "off".equals(System.getProperty("aetheris.abshot.leave"));
   public static final boolean ON = Boolean.getBoolean("aetheris.arcentity.abshot") || System.getProperty("aetheris.abshot.opt") != null;
   private static final int SETTLE = 6;
   private static final List<String> D3D11_OPTS = Arrays.asList(
      "d3d11clear",
      "aheadflush",
      "facecull",
      "alphadepth",
      "keptdepth",
      "keptequal",
      "cutoutprepass",
      "clouddepthfill",
      "terraincull",
      "terraingpu",
      "labeldirect",
      "labelgpu",
      "labelgroup",
      "labelmerge",
      "labellist",
      "compatkeys",
      "fewinputs",
      "terrainseen",
      "terrainplain",
      "entityshort",
      "entityneardepth"
   );
   public static boolean holdTasks;
   public static long glintMillis = -1L;
   private static int step = -1;
   private static float savedSpeed = 1.0F;
   private static String base;

   private EntityAbShot() {
   }

   public static int step(Minecraft mc, String name) {
      if (step >= 0 || ("arcentity".equals(OPT) ? ArcEntityBridge.active() : known(OPT))) {
         C_82837181 t = ((MinecraftTimerAccessor)mc).aetheris$timer();
         if (viewWait > 0) {
            viewWait--;
            return 1;
         } else {
            if (step < 0 && view >= SETTLED_FROM && waited < 4000) {
               waited++;
               quiet = unbuilt(mc, null) == 0 ? quiet + 1 : 0;
               if (quiet < 3) {
                  return 1;
               }
            }

            step++;
            if (step == 0) {
               base = name;
               savedSpeed = t.f_18308006;
               t.f_18308006 = 0.0F;
               holdTasks = true;
               glintMillis = Long.getLong("aetheris.abshot.glintMillis", Minecraft.m_55160953());
               setOff(false);
               nearDepth("begins");
               return 1;
            } else {
               if ("tickscene".equals(OPT) && (step == 5 || step == 6)) {
                  TickScene.pairFrame(step == 6);
               }

               if (step != 6) {
                  if (step == 7) {
                     nearDepth("taken");
                     setOff(true);
                     return 1;
                  } else if (step >= 13 && ArcFrame.screenshotBusy()) {
                     step--;
                     return 1;
                  } else if (step == 13) {
                     shot(mc, base + ("arcentity".equals(OPT) ? "-vanilla.png" : "-" + OPT + viewName() + "-off.png"));
                     logSections(mc, "off");
                     return 1;
                  } else if (step == 14) {
                     setOff(LEAVE_OFF);
                     if ("cloudsame".equals(OPT)) {
                        CloudMeshes.abVanilla = false;
                     }

                     t.f_18308006 = savedSpeed;
                     holdTasks = false;
                     glintMillis = -1L;
                     step = -1;
                     waited = 0;
                     quiet = 0;
                     if (which + 1 < OPTS.length) {
                        OPT = OPTS[++which];
                        return 1;
                     } else {
                        String[] var10000 = OPTS;
                        which = 0;
                        OPT = var10000[0];
                        if (view + 1 < VIEWS.length && !VIEWS[view + 1].isEmpty()) {
                           camera(mc, VIEWS[++view]);
                           return 1;
                        } else {
                           if (home != null) {
                              camera(mc, null);
                           }

                           return 0;
                        }
                     }
                  } else {
                     return 1;
                  }
               } else {
                  if ("cloudscissor".equals(OPT)) {
                     AetherisClient.LOGGER.info("[abshot] cloudscissor on: {}", CloudCull.scissorState());
                  } else if ("cloudfastcull".equals(OPT)) {
                     AetherisClient.LOGGER.info("[abshot] cloudfastcull on: {}", CloudFastCull.state());
                  } else if ("cloudtileorder".equals(OPT) || "clouds".equals(OPT)) {
                     AetherisClient.LOGGER
                        .info(
                           "[abshot] {} on: tile order {}, {} tile draws so far, {} vanilla-position uploads",
                           OPT,
                           CloudCull.tileOrderUsable() ? "used" : "not used",
                           CloudCull.tileDraws(),
                           CloudCull.vanillaUploads()
                        );
                  } else if ("cloudequal".equals(OPT)) {
                     AetherisClient.LOGGER.info("[abshot] cloudequal on: {}", CloudPasses.state());
                  } else if ("cloudflatorder".equals(OPT)) {
                     AetherisClient.LOGGER.info("[abshot] cloudflatorder on: {}", CloudMeshes.flatState());
                  }

                  shot(mc, base + ("arcentity".equals(OPT) ? "-arc.png" : "-" + OPT + viewName() + "-on.png"));
                  logSections(mc, "on");
                  return 1;
               }
            }
         }
      } else {
         return -1;
      }
   }

   private static void nearDepth(String what) {
      if ("entityneardepth".equals(OPT)) {
         AetherisClient.LOGGER.info("[arc] pair{} {}: {}", viewName(), what, TuneAb.description("near depth: "));
      }
   }

   private static void logSections(Minecraft mc, String image) {
      StringBuilder detail = new StringBuilder();
      int n = unbuilt(mc, detail);
      AetherisClient.LOGGER.info("[abshot] {}{} {}: {} not built or waiting ({}), waited {} frames for them", OPT, viewName(), image, n, detail, waited);
   }

   private static int unbuilt(Minecraft mc, StringBuilder detail) {
      ChunkProbeRenderGlobalAccessor rg = (ChunkProbeRenderGlobalAccessor)mc.f_48619021;
      List<?> infos = rg.aetheris$probeRenderInfos();
      int bare = 0;
      int stale = 0;

      for (Object info : infos) {
         C_68333747 rc = ((ChunkProbeRenderInfoAccessor)info).aetheris$probeRenderChunk();
         C_10443251 task = ((ChunkProbeRenderChunkAccessor)rc).aetheris$probeCompileTask();
         if (rc.m_06437328() == C_78125257.f_72200739) {
            bare++;
         } else if (rc.m_34795040() || task != null && task.m_42040679() != C_56152438.f_56781779) {
            stale++;
         }
      }

      int toUpdate = rg.aetheris$probeChunksToUpdate().size();
      int builds = 0;
      int uploads = 0;
      ChunkProbeDispatcherAccessor d = (ChunkProbeDispatcherAccessor)rg.aetheris$probeDispatcher();
      if (d != null) {
         builds = d.aetheris$probeCompileQueue().size();
         Queue<?> q = d.aetheris$probeUploadQueue();
         synchronized (q) {
            uploads = q.size();
         }
      }

      int owed = TerrainWalk.walkOwed() ? 1 : 0;
      if (detail != null) {
         detail.append("of ")
            .append(infos.size())
            .append(" listed ")
            .append(bare)
            .append(" never built, ")
            .append(stale)
            .append(" to rebuild; queues: update ")
            .append(toUpdate)
            .append(", build ")
            .append(builds)
            .append(", upload ")
            .append(uploads)
            .append("; walk owed ")
            .append(owed);
      }

      return bare + stale + toUpdate + builds + uploads + owed;
   }

   private static String viewName() {
      return view < 0 ? "" : "-v" + view;
   }

   private static void camera(Minecraft mc, String spec) {
      C_57778754 p = mc.f_28396371;
      if (home == null) {
         home = new double[]{p.f_78826675, p.f_31030949, p.f_97691941, p.f_80130373, p.f_03549461, mc.f_58088711.f_33865429};
      }

      double[] v = (double[])home.clone();
      if (spec != null) {
         String[] f = spec.split("\\s*,\\s*");

         for (int i = 0; i < 3; i++) {
            v[i] += Double.parseDouble(f[i]);
         }

         v[3] = Double.parseDouble(f[3]);
         v[4] = Double.parseDouble(f[4]);
         v[5] = Integer.parseInt(f[5]);
      }

      p.m_03000503(v[0], v[1], v[2], (float)v[3], (float)v[4]);
      p.f_59999765 = p.f_09368719 = v[0];
      p.f_90348373 = p.f_93723721 = v[1];
      p.f_88346412 = p.f_84066837 = v[2];
      p.f_74900774 = p.f_80130373;
      p.f_45219594 = p.f_03549461;
      p.f_50412996 = p.f_28781883 = p.f_80130373;
      mc.f_58088711.f_33865429 = (int)v[5];
      mc.f_48619021.m_75387701();
      viewWait = 40;
   }

   private static boolean known(String opt) {
      return "same".equals(opt)
         || "entitypacket".equals(opt)
         || "entitysort".equals(opt)
         || "labelstream".equals(opt)
         || "labelfast".equals(opt)
         || "labelkeep".equals(opt)
         || "cloudcull".equals(opt)
         || "clouds".equals(opt)
         || "cloudequal".equals(opt)
         || "cloudscissor".equals(opt)
         || "cloudfastcull".equals(opt)
         || "clouddepthcolour".equals(opt)
         || "cloudbytecolour".equals(opt)
         || "cloudtileorder".equals(opt)
         || "cloudflatorder".equals(opt)
         || "cloudsame".equals(opt)
         || "blitskip".equals(opt)
         || "vignetteskip".equals(opt)
         || "itemlists".equals(opt)
         || "tecull".equals(opt)
         || "gldirect".equals(opt)
         || "cbfree".equals(opt)
         || D3D11_OPTS.contains(opt)
         || "latesky".equals(opt)
         || "clouddepth".equals(opt)
         || "modelbatch".equals(opt)
         || "shadowbatch".equals(opt)
         || "shadowfast".equals(opt)
         || "quadwords".equals(opt)
         || "modeldirect".equals(opt)
         || "groupmemo".equals(opt)
         || "texname".equals(opt)
         || "shadowpos".equals(opt)
         || "boxmemo".equals(opt)
         || "posememo".equals(opt)
         || "nativebiped".equals(opt)
         || "leathermemo".equals(opt)
         || "hudkeep".equals(opt)
         || "textjoin".equals(opt)
         || "holoskip".equals(opt)
         || "overlaydraw".equals(opt)
         || "cutalloc".equals(opt)
         || "particlepack".equals(opt)
         || "particlelist".equals(opt)
         || "itemdirect".equals(opt)
         || "rotaxis".equals(opt)
         || "ringdirect".equals(opt)
         || "tilekeep".equals(opt)
         || "widewalk".equals(opt)
         || "tickscene".equals(opt) && TickScene.ON
         || "scenetags".equals(opt) && TickScene.ON && SceneTags.ON
         || "parallel".equals(opt) && ParallelEntities.ON;
   }

   private static void setOff(boolean off) {
      if ("entitypacket".equals(OPT)) {
         PacketMode.bypass = off;
      } else if ("entitysort".equals(OPT)) {
         EntitySort.bypass = off;
      } else if ("labelstream".equals(OPT)) {
         LabelStream.bypass = off;
      } else if ("labelkeep".equals(OPT)) {
         LabelKeep.abOff = off;
      } else if ("labelfast".equals(OPT)) {
         FastLabels.abOff = off;
      } else if ("arcentity".equals(OPT)) {
         ArcEntityBridge.forceVanilla = off;
      } else if ("cloudcull".equals(OPT)) {
         CloudCull.abOff = off;
      } else if ("clouds".equals(OPT)) {
         CloudMeshes.abVanilla = off;
      } else if ("cloudequal".equals(OPT)) {
         CloudPasses.equalOn = !off;
      } else if ("cloudscissor".equals(OPT)) {
         CloudCull.scissorOn = !off;
      } else if ("cloudfastcull".equals(OPT)) {
         CloudFastCull.on = !off;
      } else if ("clouddepthcolour".equals(OPT)) {
         CloudPasses.depthOldColour = off;
      } else if ("cloudbytecolour".equals(OPT)) {
         CloudPasses.floatColour = off;
      } else if ("cloudtileorder".equals(OPT)) {
         CloudCull.tileOrder = !off;
      } else if ("cloudflatorder".equals(OPT)) {
         CloudMeshes.flatOrder = !off;
      } else if ("cloudsame".equals(OPT)) {
         CloudMeshes.abVanilla = true;
      } else if ("blitskip".equals(OPT)) {
         PresentDefer.blitSkipAbOff = off;
      } else if ("vignetteskip".equals(OPT)) {
         VignetteSkip.abOff = off;
      } else if ("itemlists".equals(OPT)) {
         ItemLists.abOff = off;
      } else if ("tecull".equals(OPT)) {
         TileCull.abOff = off;
      } else if ("tilekeep".equals(OPT)) {
         TileKeep.pair(!off);
      } else if ("widewalk".equals(OPT)) {
         WideWalk.pair(!off);
      } else if ("gldirect".equals(OPT)) {
         GlDirect.abOld = off;
      } else if ("cutalloc".equals(OPT)) {
         CutAlloc.abOff = off;
      } else if ("cbfree".equals(OPT)) {
         CallbackFree.abOld = off;
      } else if ("latesky".equals(OPT)) {
         CompatRecorder.lateSkyAbOff = off;
      } else if ("clouddepth".equals(OPT)) {
         LateCloudDepth.abOff = off;
      } else if ("modelbatch".equals(OPT)) {
         ModelBatch.on = !off;
      } else if ("shadowbatch".equals(OPT)) {
         ShadowBatch.on = !off;
      } else if ("shadowfast".equals(OPT)) {
         ShadowFast.pair(!off);
      } else if ("quadwords".equals(OPT)) {
         QuadWords.pair(!off);
      } else if ("modeldirect".equals(OPT)) {
         ModelDirect.pair(!off);
      } else if ("groupmemo".equals(OPT)) {
         GroupMemo.pair(!off);
      } else if ("texname".equals(OPT)) {
         CaptureFast.namePair(!off);
      } else if ("shadowpos".equals(OPT)) {
         ShadowPos.pair(!off);
      } else if ("posememo".equals(OPT)) {
         PoseMemo.pair(!off);
      } else if ("nativebiped".equals(OPT)) {
         NativeBiped.pair(!off);
      } else if ("ringdirect".equals(OPT)) {
         RingDirect.pair(!off);
      } else if ("leathermemo".equals(OPT)) {
         LeatherMemo.pair(!off);
      } else if ("hudkeep".equals(OPT)) {
         HudKeep.pair(!off);
      } else if ("textjoin".equals(OPT)) {
         TextJoin.pair(!off);
      } else if ("holoskip".equals(OPT)) {
         HoloSkip.pair(!off);
      } else if ("overlaydraw".equals(OPT)) {
         OverlayDraw.pair(!off);
      } else if ("particlepack".equals(OPT)) {
         ParticlePack.pair(!off);
      } else if ("particlelist".equals(OPT)) {
         ParticleList.pair(!off);
      } else if ("itemdirect".equals(OPT)) {
         ItemDirect.pair(!off);
      } else if ("rotaxis".equals(OPT)) {
         RotAxis.pair(!off);
      } else if ("tickscene".equals(OPT)) {
         TickScene.pair(!off);
      } else if ("scenetags".equals(OPT)) {
         SceneTags.pair(!off);
      } else if ("parallel".equals(OPT)) {
         ParallelEntities.pair(!off);
      } else if ("boxmemo".equals(OPT)) {
         BoxMemo.pair(!off);
      } else if (D3D11_OPTS.contains(OPT) && !ArcFrame.abTune(OPT, !off)) {
         AetherisClient.LOGGER.warn("[arc] A/B screenshot: the renderer did not switch opt {}", OPT);
      }
   }

   private static void shot(Minecraft mc, String file) {
      C_51413985.m_82944719(mc.f_25803373, file, mc.f_31800787, mc.f_74192110, mc.m_17688331());
      AetherisClient.LOGGER
         .info("[arc] entity A/B screenshot: screenshots/{} (partial ticks {})", file, ((MinecraftTimerAccessor)mc).aetheris$timer().f_09102819);
      if ("tickscene".equals(OPT)) {
         AetherisClient.LOGGER.info("[tickscene] pair: {}", TickScene.describeView());
      }

      if ("clouddepth".equals(OPT)) {
         AetherisClient.LOGGER.info("[arc] late cloud depth so far: {}", LateCloudDepth.counts());
      }

      if ("terraincull".equals(OPT) || "terraingpu".equals(OPT)) {
         AetherisClient.LOGGER.info("[arc] {}", TuneAb.terrainDescription());
      }

      if (OPT.startsWith("label")) {
         AetherisClient.LOGGER.info("[arc] {}", TuneAb.description("name tags: "));
      }

      if ("compatkeys".equals(OPT)) {
         AetherisClient.LOGGER
            .info("[arc] {}; {} draws dropped before the renderer so far", TuneAb.description("fixed-key compat draws "), CompatRecorder.droppedTotal());
      }
   }
}
