package dev.aetheris.mc189.bench;

import dev.aetheris.arc.api.CompatUpload;
import dev.aetheris.arc.api.EntityStream;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.ArcRow;
import dev.aetheris.mc189.arc.AsyncMode;
import dev.aetheris.mc189.arc.BatchAb;
import dev.aetheris.mc189.arc.CaptureFast;
import dev.aetheris.mc189.arc.CpuAb;
import dev.aetheris.mc189.arc.DownSkipAb;
import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.arc.EntitySort;
import dev.aetheris.mc189.arc.GroupMemo;
import dev.aetheris.mc189.arc.HoloSkip;
import dev.aetheris.mc189.arc.ItemDirect;
import dev.aetheris.mc189.arc.JitGate;
import dev.aetheris.mc189.arc.KeptDepthAb;
import dev.aetheris.mc189.arc.MeshAsyncAb;
import dev.aetheris.mc189.arc.ModelDirect;
import dev.aetheris.mc189.arc.NativeBiped;
import dev.aetheris.mc189.arc.OverlayDraw;
import dev.aetheris.mc189.arc.PacketMode;
import dev.aetheris.mc189.arc.ParallelEntities;
import dev.aetheris.mc189.arc.PoseMemo;
import dev.aetheris.mc189.arc.RingDirect;
import dev.aetheris.mc189.arc.RotAxis;
import dev.aetheris.mc189.arc.SceneDirectAb;
import dev.aetheris.mc189.arc.SceneTags;
import dev.aetheris.mc189.arc.TickScene;
import dev.aetheris.mc189.arc.TuneAb;
import dev.aetheris.mc189.arc.WatchFallbacks;
import dev.aetheris.mc189.arc.WorkerSpin;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.compat.LateCloudDepth;
import dev.aetheris.mc189.compat.RefFast;
import dev.aetheris.mc189.diag.CompatCat;
import dev.aetheris.mc189.diag.ParticleTime;
import dev.aetheris.mc189.diag.ServerTicks;
import dev.aetheris.mc189.diag.SlowFrames;
import dev.aetheris.mc189.perf.YieldAb;
import dev.aetheris.mc189.perf.armor.LeatherMemo;
import dev.aetheris.mc189.perf.chunk.ClientActiveChunks;
import dev.aetheris.mc189.perf.cull.EntityCuller;
import dev.aetheris.mc189.perf.font.GlyphBatch;
import dev.aetheris.mc189.perf.font.HudGlyphs;
import dev.aetheris.mc189.perf.font.LabelGlyphs;
import dev.aetheris.mc189.perf.font.LabelStream;
import dev.aetheris.mc189.perf.frame.SpecMemo;
import dev.aetheris.mc189.perf.gui.HudKeep;
import dev.aetheris.mc189.perf.items.ItemLists;
import dev.aetheris.mc189.perf.light.FastLight;
import dev.aetheris.mc189.perf.light.LightMemo;
import dev.aetheris.mc189.perf.limits.FastLabels;
import dev.aetheris.mc189.perf.particle.ParticleAir;
import dev.aetheris.mc189.perf.particle.ParticleJob;
import dev.aetheris.mc189.perf.particle.ParticlePack;
import dev.aetheris.mc189.perf.present.PresentDefer;
import dev.aetheris.mc189.perf.render.BoxMemo;
import dev.aetheris.mc189.perf.render.RenderMemo;
import dev.aetheris.mc189.perf.shadow.ShadowFast;
import dev.aetheris.mc189.perf.shadow.ShadowPos;
import dev.aetheris.mc189.perf.skin.PreparedSkin;
import dev.aetheris.mc189.perf.skin.SkullSkins;
import dev.aetheris.mc189.perf.team.TeamMemo;
import dev.aetheris.mc189.perf.text.ChatMemo;
import dev.aetheris.mc189.perf.text.LivingLabel;
import dev.aetheris.mc189.perf.text.SidebarMemo;
import dev.aetheris.mc189.perf.vertex.QuadWriter;
import dev.aetheris.mc189.perf.walk.TerrainWalk;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64041439;

public final class FpsLog {
   private static final long ROW_NANOS = 1000000000L;
   private static final boolean CHECK_VIEW = Boolean.getBoolean("aetheris.bench.checkView");
   private static final boolean ACTIVE_DIAG = ClientActiveChunks.AB || ClientActiveChunks.CHECK;
   private static final boolean INDEX_DIAG = ChunkIndexProbe.AB || ChunkIndexProbe.CHECK;
   private static final boolean QUAD_DIAG = QuadWriter.AB || QuadWriter.CHECK;
   private static final boolean LABEL_DIAG = Boolean.getBoolean("aetheris.diag.labelPagesAB") || Boolean.getBoolean("aetheris.diag.labelPagesCheck");
   private double x;
   private double y;
   private double z;
   private float yaw;
   private float pitch;
   private int invalidView;
   private final TurnProbe turn = TurnProbe.ON ? new TurnProbe() : null;
   private final PairProbe pairs = PairProbe.ON ? new PairProbe() : null;
   private final Situations situations = Situations.ON ? new Situations() : null;
   private final BufferedWriter csv;
   private final FileChannel frames;
   private final ByteBuffer buf = ByteBuffer.allocateDirect(262144).order(ByteOrder.LITTLE_ENDIAN);
   private long rowStart;
   private long lastRendered;
   private int rendered;
   private int loops;
   private long framesTotal;
   private long presentsAtRow;
   private long arcPresentsAtRow;
   private long swapNanosAtRow;
   private long waitNanosAtRow;
   private long fencesAtRow;
   private boolean failed;
   private String heldHead;
   private String heldTail;

   private FpsLog(Path file) throws IOException {
      Path parent = file.toAbsolutePath().getParent();
      if (parent != null) {
         Files.createDirectories(parent);
      }

      this.csv = Files.newBufferedWriter(file, StandardCharsets.UTF_8);
      this.csv
         .write(
            "unix_ms,dt_ms,rendered,presents,loop,f3,f3_loop,frames_total,swap_us,wait_us,interval_us,counted_by,fences,fence_us,step,players,entities,skin_used_total,skin_unused_total,skin_repeat_total,entity_stream,living_label,label_hits,label_misses,label_mismatches,batch_vertices,batched_followers"
               + (LABEL_DIAG ? ",label_pages,page_hits,page_misses,page_checks,page_mismatches" : "")
               + (ACTIVE_DIAG ? ",chunk_union,union_builds,union_checks,union_errors,union_attempts,union_adds" : "")
               + (INDEX_DIAG ? ",chunk_index,index_used,index_checks,index_misses,index_errors,index_loaded_misses" : "")
               + (SkullSkins.AB ? ",skull_skin,skull_hits,skull_misses" : "")
               + (FastLight.COUNT ? ",fast_light,light_fast,light_neighbour,light_mismatches" : "")
               + (LightMemo.COUNT ? ",light_memo,memo_hits,memo_misses,memo_mismatches" + (LightMemo.EPOCH_AB ? ",light_epoch_client" : "") : "")
               + (CaptureFast.TEX_AB ? ",tex_table,tex_calls,tex_lookups" : "")
               + (ModelDirect.COUNT ? ",model_direct,md_models,md_generic,md_checked,md_records,md_mismatches" : "")
               + (GroupMemo.COUNT ? ",group_memo,gm_hits,gm_lookups,gm_mismatches" : "")
               + (NativeBiped.COUNT ? ",native_biped,nb_models,nb_fallbacks,nb_records,nb_checked,nb_count_mismatches,nb_word_mismatches" : "")
               + (CaptureFast.NAME_COUNT ? ",tex_name,tn_kept,tn_asked,tn_mismatches" : "")
               + (WatchFallbacks.ON ? ",wf_no_array,wf_other_thread,wf_out_of_range,wf_no_entry" : "")
               + (BoxMemo.COUNT ? ",box_memo,box_kept,box_built,box_mismatches" : "")
               + (ShadowPos.COUNT ? ",shadow_pos,shadow_walks,shadow_pos_mismatches" : "")
               + (PoseMemo.COUNT ? ",pose_memo,pose_skipped,pose_posed,pose_mismatches" : "")
               + (LeatherMemo.COUNT ? ",leather_memo,leather_kept,leather_asked,leather_mismatches" : "")
               + (ItemDirect.CHECK ? ",item_checked,item_num_diff,item_bit_diff,item_unreached" : "")
               + (RotAxis.CHECK ? ",rot_axis,rot_checked,rot_num_diff,rot_bit_diff" : "")
               + (RingDirect.COUNT ? ",ring_direct,rd_loops,rd_ranged,rd_in_place,rd_copied,rd_fallbacks,rd_checked,rd_mismatches" : "")
               + (JitGate.COUNT ? ",jit_gate,jg_fast,jg_full,jg_mismatches,cg_calls,cg_mismatches" : "")
               + (ParallelEntities.ON ? ",par_jobs,par_stands,par_merged,par_fallbacks,par_wait_us,par_helper_us,par_stand_us,par_other_us" : "")
               + (HoloSkip.COUNT ? ",holo_skip,hs_skipped,hs_checked,hs_mismatches" : "")
               + (OverlayDraw.COUNT ? OverlayDraw.header() : "")
               + (TickScene.COUNT ? TickScene.header() + SceneTags.header() : "")
               + (AllocRow.ON ? ",client_alloc_bytes,young_gcs,gc_ms" : "")
               + ParticleTime.HEADER
               + ParticlePack.HEADER
               + ParticleAir.HEADER
               + (ShadowFast.COUNT ? ",shadow_fast,shadow_kept,shadow_reads,shadow_quads,shadow_vanilla_quads,shadow_mismatches" : "")
               + (TeamMemo.COUNT ? ",team_memo,team_kept,team_lookups,team_mismatches" : "")
               + (RenderMemo.COUNT ? ",render_memo,render_kept,render_lookups,render_mismatches" : "")
               + (SpecMemo.COUNT ? ",spec_memo,spec_kept,spec_lookups,spec_mismatches" : "")
               + (RefFast.COUNT ? ",ref_fast,ref_calls,ref_scans" : "")
               + (HudGlyphs.COUNT ? ",hud_glyphs,hud_hits,hud_firsts,hud_records,hud_dynamic,hud_conflicts,hud_checks,hud_mismatches" : "")
               + (ChatMemo.COUNT ? ",chat_memo,chat_kept,chat_built,chat_checks,chat_mismatches" : "")
               + (SidebarMemo.COUNT ? ",sidebar_memo,sidebar_kept,sidebar_built,sidebar_checks,sidebar_mismatches" : "")
               + (
                  HudKeep.COUNT
                     ? ",hud_keep,hud_used,hud_made,hud_ran,hud_checked,hud_differs,hud_us,hud_tick_frames,hud_tick_us,hud_tick_overlay_us,hud_tick_frame_us,hud_after_us,hud_tick_hotbar,hud_tick_boss,hud_tick_stats,hud_tick_jump,hud_tick_xp,hud_tick_name,hud_tick_sidebar,hud_tick_chat"
                     : ""
               )
               + (ItemLists.COUNT ? ",item_lists,item_list_calls,item_list_builds,item_list_vanilla" : "")
               + (FastLabels.COUNT ? ",label_fast,fast_labels,slow_labels,op_labels" : "")
               + (LabelGlyphs.REASONS ? ",label_cached,label_busy,label_dynamic,label_pages_off,label_fresh,label_moved,label_puts,label_cache_size" : "")
               + (
                  PacketMode.TRACE
                     ? ",packet,packets,packet_groups,packet_instances,singles,packet_hits,packet_misses,packet_checks,packet_errors,packet_check"
                     : ""
               )
               + (
                  LabelStream.TRACE
                     ? ",stream,meshes,reused,uploads,saved,dynamic,transforms,checked,stream_errors,stream_check,stream_retired,stream_delayed"
                     : ""
               )
               + (QUAD_DIAG ? ",packed_quads,particle_quads,label_quads,quad_errors,quad_check,quad_submitted" : "")
               + (AsyncMode.AB ? ",async" : "")
               + (WorkerSpin.AB ? ",worker_spin,worker_wakes,worker_wake_ns" : "")
               + (KeptDepthAb.AB ? ",kept_depth_skip" : "")
               + (MeshAsyncAb.AB ? ",mesh_async" : "")
               + (BatchAb.AB ? ",batch_ab" : "")
               + (CpuAb.AB ? ",cpu_ab,pack_us,loop_us,strip_us,stat_ms" : "")
               + (DownSkipAb.AB ? ",down_skip" : "")
               + (SceneDirectAb.AB ? ",scene_direct" : "")
               + (LateCloudDepth.AB ? ",cloud_depth,cloud_depth_late,cloud_depth_early" : "")
               + (TuneAb.AB ? ",tune_ab" : "")
               + (SlowFrames.AB ? ",slow_ab" : "")
               + (ServerTicks.ON ? ",server_ticks,server_tick_us,server_tick_max_us,server_ticks_over50,server_saves_over50" : "")
               + (EntitySort.AB ? ",entity_sort,entity_sort_groups,entity_sort_sets,entity_sort_largest,entity_sort_us,entity_join_us" : "")
               + (YieldAb.AB ? ",yield" : "")
               + (
                  TerrainWalk.COUNT
                     ? ",walk_unasked,walks,unasked_walks,unasked_faces,unasked_force,unasked_settled,unasked_drift,walk_us,walk_check_us,walk_check_slow,walk_check_slow_us,list_builds,list_build_us,list_scans,list_scan_us"
                     : ""
               )
               + (
                  TerrainWalk.PARTS
                     ? ",check_entity_us,check_chunk_us,check_key_us,check_why_us,check_planes_us,check_rule_us,check_warm_us,check_timer_us,check_sink"
                     : ""
               )
               + (ArcRow.ON ? ArcRow.HEADER : "")
               + (EntityCuller.FAST_AB ? ",entcull_fast,entcull_busy_ms,entcull_marched,entcull_snapshots" : "")
               + (GlyphBatch.AB ? ",decor" : "")
               + (CHECK_VIEW ? ",view_x,view_y,view_z,view_yaw,view_pitch,invalid_view" : "")
               + (
                  this.turn == null
                     ? ""
                     : (
                        TurnProbe.GRID
                           ? ",turn_row,grid,yaw_travel,grid_checks,grid_mismatches"
                           : ",turn_row,face_cache,yaw_travel,face_checks,face_mismatches"
                     )
               )
               + (this.turn != null && PacketMode.TRACE ? ",armored" : "")
               + "\n"
         );
      this.csv.flush();
      this.frames = FileChannel.open(Paths.get(file + ".frames"), StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
   }

   public static FpsLog createIfRequested() {
      String path = System.getProperty("aetheris.fpslog");
      if (path != null && !path.trim().isEmpty()) {
         try {
            FpsLog log = new FpsLog(Paths.get(path.trim()));
            AetherisClient.LOGGER.info("[fpslog] writing per-second frame counts to {}", path.trim());
            SlowFrames.open(path.trim());
            return log;
         } catch (IOException var2) {
            AetherisClient.LOGGER.error("[fpslog] cannot write {}", path, var2);
            return null;
         }
      } else {
         return null;
      }
   }

   public void onRenderedFrame(long endNanos) {
      if (this.lastRendered != 0L) {
         long d = endNanos - this.lastRendered;
         if (this.buf.remaining() < 4) {
            this.flushFrames();
         }

         this.buf.putInt((int)Math.min(2147483647L, Math.max(0L, d)));
         this.framesTotal++;
      }

      this.lastRendered = endNanos;
      this.rendered++;
   }

   public void onLoopFrame(long now) {
      this.loops++;
      if (this.turn != null) {
         this.turn.update(now);
      }

      if (TurnPairs.LOOK) {
         TurnPairs.look(Minecraft.m_20213497(), now);
      }

      if (this.pairs != null) {
         this.pairs.update(now);
      }

      if (this.situations != null) {
         this.situations.frame(now, this.framesTotal);
      }

      if (CHECK_VIEW) {
         this.checkView();
      }

      if (this.rowStart == 0L) {
         this.rowStart = now;
         this.snapshot();
      } else {
         if (now - this.rowStart >= 1000000000L) {
            this.writeRow(now);
         }
      }
   }

   private void checkView() {
      Minecraft mc = Minecraft.m_20213497();
      C_57778754 p = mc.f_28396371;
      if (p != null
         && mc.m_67314413() == p
         && mc.f_70816363 == null
         && !mc.f_58088711.f_63869242
         && !mc.f_58088711.f_06955029
         && mc.f_58088711.f_33865429 == 0
         && mc.f_58088711.f_24379561 == 70.0F) {
         if (this.loops == 1) {
            this.x = p.f_78826675;
            this.y = p.f_31030949;
            this.z = p.f_97691941;
            this.yaw = p.f_80130373;
            this.pitch = p.f_03549461;
         } else if (p.f_78826675 != this.x || p.f_31030949 != this.y || p.f_97691941 != this.z || p.f_80130373 != this.yaw || p.f_03549461 != this.pitch) {
            this.invalidView++;
         }
      } else {
         this.invalidView++;
      }
   }

   private void snapshot() {
      this.presentsAtRow = PresentDefer.presents();
      this.arcPresentsAtRow = ArcFrame.presentsTotal();
      this.swapNanosAtRow = PresentDefer.swapNanos();
      this.waitNanosAtRow = PresentDefer.fenceWaitNanos();
      this.fencesAtRow = PresentDefer.fences();
   }

   private void writeRow(long now) {
      if (!this.failed) {
         boolean arcFrames = ArcFrame.countsFrames();
         boolean gpu = PresentDefer.countsGpuFrames();
         String countedBy = arcFrames ? ArcFrame.countedBy() : (gpu ? "gpu" : "loop");
         long interval = arcFrames ? ArcFrame.presentIntervalNanos() : PresentDefer.intervalNanos();
         double swapUs = -1.0;
         double waitUs = -1.0;
         long presents;
         if (arcFrames) {
            presents = ArcFrame.presentsTotal() - this.arcPresentsAtRow;
         } else if (interval >= 0L) {
            presents = PresentDefer.presents() - this.presentsAtRow;
            swapUs = presents > 0L ? (PresentDefer.swapNanos() - this.swapNanosAtRow) / 1000.0 / presents : 0.0;
            waitUs = this.rendered > 0 ? (PresentDefer.fenceWaitNanos() - this.waitNanosAtRow) / 1000.0 / this.rendered : 0.0;
         } else {
            presents = this.loops;
         }

         int f3 = Minecraft.m_10005242();
         int f3Loop = PresentDefer.lastLoopFrames() >= 0 ? PresentDefer.lastLoopFrames() : f3;
         C_64041439 world = Minecraft.m_20213497().f_26407825;
         String row = String.format(
            Locale.ROOT,
            "%d,%.3f,%d,%d,%d,%d,%d,%d,%.2f,%.3f,%d,%s,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d%n",
            System.currentTimeMillis(),
            (now - this.rowStart) / 1000000.0,
            this.rendered,
            presents,
            this.loops,
            f3,
            f3Loop,
            this.framesTotal,
            swapUs,
            waitUs,
            interval < 0L ? -1L : interval / 1000L,
            countedBy,
            PresentDefer.fences() - this.fencesAtRow,
            interval < 0L ? -1L : PresentDefer.fenceIntervalNanos() / 1000L,
            PresentDefer.sweepStep(),
            world == null ? -1 : world.f_51003174.size(),
            world == null ? -1 : world.f_97717459.size(),
            PreparedSkin.used(),
            PreparedSkin.unused(),
            PreparedSkin.repeats(),
            countedBy.startsWith("d3d1") && EntityStream.REQUESTED && !EntityStream.direct() ? 1 : 0,
            LivingLabel.enabled() ? 1 : 0,
            LivingLabel.hits(),
            LivingLabel.misses(),
            LivingLabel.mismatches(),
            countedBy.startsWith("d3d1") && CompatUpload.enabled() ? 1 : 0,
            CompatUpload.saved
         );
         CompatUpload.nextRow();
         LivingLabel.nextRow();
         EntityStream.nextRow();
         if (LABEL_DIAG) {
            row = row.stripTrailing()
               + ","
               + (LabelGlyphs.pages() ? 1 : 0)
               + ","
               + LabelGlyphs.hits
               + ","
               + LabelGlyphs.misses
               + ","
               + LabelGlyphs.checks
               + ","
               + LabelGlyphs.mismatches
               + "\n";
            LabelGlyphs.nextRow();
         }

         if (ACTIVE_DIAG) {
            row = row.stripTrailing()
               + ","
               + (ClientActiveChunks.enabled() ? 1 : 0)
               + ","
               + ClientActiveChunks.builds
               + ","
               + ClientActiveChunks.checked
               + ","
               + ClientActiveChunks.mismatches
               + ","
               + ClientActiveChunks.attempted
               + ","
               + ClientActiveChunks.submitted
               + "\n";
            ClientActiveChunks.nextRow();
         }

         if (INDEX_DIAG) {
            row = row.stripTrailing() + ChunkIndexProbe.finish() + "\n";
         }

         if (SkullSkins.AB) {
            row = row.stripTrailing() + SkullSkins.finishRow() + "\n";
         }

         if (FastLight.COUNT) {
            row = row.stripTrailing() + FastLight.finishRow() + "\n";
         }

         if (LightMemo.COUNT) {
            row = row.stripTrailing() + LightMemo.finishRow() + "\n";
         }

         if (CaptureFast.TEX_AB) {
            row = row.stripTrailing() + CaptureFast.finishTexRow() + "\n";
         }

         if (ModelDirect.COUNT) {
            row = row.stripTrailing() + ModelDirect.finishRow() + "\n";
         }

         if (GroupMemo.COUNT) {
            row = row.stripTrailing() + GroupMemo.finishRow() + "\n";
         }

         if (NativeBiped.COUNT) {
            row = row.stripTrailing() + NativeBiped.finishRow() + "\n";
         }

         if (CaptureFast.NAME_COUNT) {
            row = row.stripTrailing() + CaptureFast.finishNameRow() + "\n";
         }

         if (WatchFallbacks.ON) {
            row = row.stripTrailing() + WatchFallbacks.finishRow() + "\n";
         }

         if (BoxMemo.COUNT) {
            row = row.stripTrailing() + BoxMemo.finishRow() + "\n";
         }

         if (ShadowPos.COUNT) {
            row = row.stripTrailing() + ShadowPos.finishRow() + "\n";
         }

         if (PoseMemo.COUNT) {
            row = row.stripTrailing() + PoseMemo.finishRow() + "\n";
         }

         if (LeatherMemo.COUNT) {
            row = row.stripTrailing() + LeatherMemo.finishRow() + "\n";
         }

         if (ItemDirect.CHECK) {
            row = row.stripTrailing() + ItemDirect.finishRow() + "\n";
         }

         if (RotAxis.CHECK) {
            row = row.stripTrailing() + RotAxis.finishRow() + "\n";
         }

         if (RingDirect.COUNT) {
            row = row.stripTrailing() + RingDirect.finishRow() + "\n";
         }

         if (JitGate.COUNT) {
            row = row.stripTrailing() + JitGate.finishRow() + "\n";
         }

         if (ParallelEntities.ON) {
            row = row.stripTrailing() + ParallelEntities.finishRow() + "\n";
         }

         if (HoloSkip.COUNT) {
            row = row.stripTrailing() + HoloSkip.finishRow() + "\n";
         }

         if (OverlayDraw.COUNT) {
            row = row.stripTrailing() + OverlayDraw.finishRow() + "\n";
         }

         if (TickScene.COUNT) {
            row = row.stripTrailing() + TickScene.finishRow() + SceneTags.finishRow() + "\n";
         }

         if (AllocRow.ON) {
            row = row.stripTrailing() + AllocRow.finishRow() + "\n";
         }

         if (ParticleTime.ON) {
            row = row.stripTrailing() + ParticleTime.finishRow(this.rendered) + "\n";
         }

         if (ParticlePack.COUNT) {
            row = row.stripTrailing() + ParticlePack.finishRow(this.rendered) + "\n";
         }

         if (ParticleAir.COUNT) {
            row = row.stripTrailing() + ParticleAir.finishRow() + "\n";
         }

         if (ShadowFast.COUNT) {
            row = row.stripTrailing() + ShadowFast.finishRow() + "\n";
         }

         if (TeamMemo.COUNT) {
            row = row.stripTrailing() + TeamMemo.finishRow() + "\n";
         }

         if (RenderMemo.COUNT) {
            row = row.stripTrailing() + RenderMemo.finishRow() + "\n";
         }

         if (ParticleJob.AB) {
            row = row.stripTrailing() + ParticleJob.finishRow() + "\n";
         }

         if (CompatRecorder.LATE_SKY_AB) {
            row = row.stripTrailing() + CompatRecorder.finishLateSkyRow() + "\n";
         }

         if (EntityCapture.AB) {
            row = row.stripTrailing() + EntityCapture.finishBuiltinRow() + "\n";
         }

         if (SpecMemo.COUNT) {
            row = row.stripTrailing() + SpecMemo.finishRow() + "\n";
         }

         if (RefFast.COUNT) {
            row = row.stripTrailing() + RefFast.finishRow() + "\n";
         }

         if (HudGlyphs.COUNT) {
            row = row.stripTrailing() + HudGlyphs.finishRow() + "\n";
         }

         if (ChatMemo.COUNT) {
            row = row.stripTrailing() + ChatMemo.finishRow() + "\n";
         }

         if (SidebarMemo.COUNT) {
            row = row.stripTrailing() + SidebarMemo.finishRow() + "\n";
         }

         if (HudKeep.COUNT) {
            row = row.stripTrailing() + HudKeep.finishRow() + "\n";
         }

         if (ItemLists.COUNT) {
            row = row.stripTrailing() + ItemLists.finishRow() + "\n";
         }

         if (FastLabels.COUNT) {
            row = row.stripTrailing() + FastLabels.finishRow() + "\n";
         }

         if (LabelGlyphs.REASONS) {
            row = row.stripTrailing() + LabelGlyphs.reasons() + "\n";
         }

         if (PacketMode.TRACE) {
            row = row.stripTrailing() + PacketMode.finish() + "\n";
         }

         if (LabelStream.TRACE) {
            row = row.stripTrailing() + LabelStream.finish() + "\n";
         }

         if (QUAD_DIAG) {
            row = row.stripTrailing() + QuadWriter.finish() + "\n";
         }

         if (AsyncMode.AB) {
            row = row.stripTrailing() + AsyncMode.finish() + "\n";
         }

         if (WorkerSpin.AB) {
            row = row.stripTrailing() + WorkerSpin.finish() + "\n";
         }

         if (KeptDepthAb.AB) {
            row = row.stripTrailing() + KeptDepthAb.finish() + "\n";
         }

         if (MeshAsyncAb.AB) {
            row = row.stripTrailing() + MeshAsyncAb.finish() + "\n";
         }

         if (BatchAb.AB) {
            row = row.stripTrailing() + BatchAb.finish() + "\n";
         }

         if (CpuAb.AB) {
            row = row.stripTrailing() + CpuAb.finish() + "\n";
         }

         if (DownSkipAb.AB) {
            row = row.stripTrailing() + DownSkipAb.finish() + "\n";
         }

         if (SceneDirectAb.AB) {
            row = row.stripTrailing() + SceneDirectAb.finish() + "\n";
         }

         if (LateCloudDepth.AB) {
            row = row.stripTrailing() + LateCloudDepth.finishRow() + "\n";
         }

         if (TuneAb.AB) {
            row = row.stripTrailing() + TuneAb.finish() + "\n";
         }

         if (SlowFrames.AB) {
            row = row.stripTrailing() + SlowFrames.finishRow() + "\n";
         }

         if (ServerTicks.ON) {
            row = row.stripTrailing() + ServerTicks.finishRow() + "\n";
         }

         if (EntitySort.AB) {
            row = row.stripTrailing() + EntitySort.finish() + "\n";
         }

         if (YieldAb.AB) {
            row = row.stripTrailing() + YieldAb.finish() + "\n";
         }

         if (TerrainWalk.COUNT) {
            row = row.stripTrailing() + TerrainWalk.finishRow() + "\n";
         }

         String head = null;
         if (ArcRow.ON) {
            ArcRow.rowEnds();
            head = row.stripTrailing();
            row = ArcRow.stream() + "\n";
         }

         if (CompatCat.ON) {
            CompatCat.row(ArcFrame.renderer());
         }

         if (EntityCuller.FAST_AB) {
            row = row.stripTrailing() + EntityCuller.finishRow() + "\n";
         }

         if (GlyphBatch.AB) {
            row = row.stripTrailing() + GlyphBatch.finishRow() + "\n";
         }

         try {
            this.flushFrames();
            if (CHECK_VIEW) {
               row = row.stripTrailing() + "," + this.x + "," + this.y + "," + this.z + "," + this.yaw + "," + this.pitch + "," + this.invalidView + "\n";
               this.invalidView = 0;
            }

            if (this.turn != null) {
               row = row.stripTrailing() + this.turn.finish() + "\n";
            }

            if (head == null) {
               this.csv.write(row);
            } else {
               this.writeWithArc(head, row);
            }

            this.csv.flush();
            if (SlowFrames.ON) {
               SlowFrames.flush();
            }
         } catch (IOException var20) {
            this.failed = true;
            AetherisClient.LOGGER.error("[fpslog] write failed, log stopped", var20);
         }

         this.rowStart = now;
         this.rendered = 0;
         this.loops = 0;
         this.snapshot();
      }
   }

   private void writeWithArc(String head, String tail) throws IOException {
      String before = ArcRow.before();
      if (this.heldHead != null && before != null) {
         this.csv.write(this.heldHead + before + this.heldTail);
      }

      this.heldHead = this.heldTail = null;
      String own = ArcRow.own();
      if (own != null) {
         this.csv.write(head + own + tail);
      } else {
         this.heldHead = head;
         this.heldTail = tail;
      }
   }

   private void flushFrames() {
      this.buf.flip();

      try {
         while (this.buf.hasRemaining()) {
            this.frames.write(this.buf);
         }
      } catch (IOException var2) {
         this.failed = true;
         AetherisClient.LOGGER.error("[fpslog] frame write failed", var2);
      }

      this.buf.clear();
   }
}
