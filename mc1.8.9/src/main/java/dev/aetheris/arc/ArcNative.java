package dev.aetheris.arc;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.StructLayout;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.foreign.Linker.Option;
import java.lang.invoke.MethodHandle;
import java.nio.charset.StandardCharsets;

final class ArcNative {
   static final int ABI_VERSION = 6;
   static final int OK = 0;
   static final int E_INVALID = -1;
   static final int E_STATE = -2;
   static final int E_DEVICE_LOST = -8;
   static final int INIT_GPU_TIMERS = 1;
   static final int INIT_FORCE_GL33 = 2;
   static final int INIT_DEBUG_LABELS = 4;
   static final int INIT_NO_QUERY_BUFFER = 8;
   static final int INIT_TERRAIN = 16;
   static final int INIT_NO_INDIRECT = 32;
   static final int INIT_ENTITY = 64;
   static final int INIT_ENTITY_STREAM = 256;
   static final int INIT_ASYNC = 512;
   static final int INIT_CHILD_WINDOW = 128;
   static final int INIT_COMPAT = 65536;
   static final int CAP_COMPAT = 65536;
   static final int PASS_COMPAT = 16;
   static final int OP_COMPAT_HANDBACK = 64;
   static final int OP_COMPAT_MATRIX = 71;
   static final int OP_COMPAT_DRAW = 72;
   static final int OP_COMPAT_DRAW_MESH = 73;
   static final int OP_COMPAT_CLEAR = 74;
   static final int OP_COMPAT_COPY = 75;
   static final int OP_COMPAT_POST = 77;
   static final int OP_COMPAT_MULTISAMPLE = 78;
   static final int CAP_COMPAT_POST = 131072;
   static final int OP_COMPAT_MOTION = 84;
   static final int OP_COMPAT_FRAMES = 85;
   static final int CAP_COMPAT_MOTION = 2097152;
   static final int OP_COMPAT_PARTICLES = 86;
   static final int CAP_COMPAT_PARTICLES = 8388608;
   static final int OP_COMPAT_LABEL = 79;
   static final int CAP_COMPAT_LABEL = 262144;
   static final int OP_COMPAT_DEFER = 80;
   static final int OP_COMPAT_REPLAY = 81;
   static final int OP_COMPAT_REPLAY_DEPTH = 82;
   static final int CAP_COMPAT_DEFER = 524288;
   static final int CAP_COMPAT_KEEP = 16777216;
   static final int CAP_SHADERS = 1048576;
   static final int OP_SHADER_FRAME = 15;
   static final int OP_SHADER_STAGE = 16;
   static final int OP_SHADER_STEP = 17;
   static final int OP_SHADER_MAPS = 18;
   static final int OP_SHADER_TEXTURES = 23;
   static final int COMPAT_STAT_COUNT = 15;
   static final int OP_COMPAT_TAG = 83;
   static final int COMPAT_TAGS = 48;
   static final int CAP_TERRAIN = 32;
   static final int CAP_TERRAIN_INDIRECT = 64;
   static final int CAP_ENTITY = 128;
   static final int CAP_ENTITY_GLINT = 256;
   static final int CAP_ENTITY_PAIRED = 512;
   static final int CAP_SCENE = 1024;
   static final int BACKEND_GL = 1;
   static final int BACKEND_VULKAN = 2;
   static final int BACKEND_D3D11 = 3;
   static final int BACKEND_D3D12 = 4;
   static final int PATH_GL44_PERSISTENT = 1;
   static final int PATH_GL33_STREAM = 2;
   static final int PATH_D3D11_COPY = 16;
   static final int PATH_VK_COPY = 32;
   static final int PATH_D3D12_COPY = 64;
   static final int FRAME_PRESENTED = 1;
   static final int FRAME_SKIPPED = 2;
   static final int FRAME_DEFERRED = 4;
   static final int TARGET_DEPTH = 1;
   static final int WINDOW_HIDDEN = 1;
   static final int OP_PASS_BEGIN = 1;
   static final int OP_PASS_END = 2;
   static final int OP_UI_SPACE = 3;
   static final int OP_TEXTURE = 4;
   static final int OP_UI_QUADS = 5;
   static final int PASS_UI = 1;
   static final int OP_TERRAIN_LIST = 6;
   static final int OP_TERRAIN_VIEW = 7;
   static final int OP_TERRAIN_DRAW = 8;
   static final int OP_LIGHTMAP = 11;
   static final int OP_TERRAIN_LIGHTS = 26;
   static final int OP_GPU_MARK = 12;
   static final int PASS_TERRAIN = 2;
   static final int TERRAIN_VIEW_WORDS = 47;
   static final int VIEW_FOG_RADIAL = 1;
   static final int VIEW_SOLID_HOLES = 2;
   static final int MESH_SRC_MC_BLOCK = 1;
   static final int MESH_KEEP_ORDER = 1;
   static final int MESH_FINE = 2;
   static final int OP_ENTITY_INSTANCES = 9;
   static final int OP_ENTITY_DIRECT = 13;
   static final int OP_ENTITY_DRAW = 10;
   static final int OP_ENTITY_TEXMAT = 14;
   static final int OP_SCENE_WRITE = 19;
   static final int OP_SCENE_ROWS = 20;
   static final int OP_SCENE_VIEW = 21;
   static final int OP_SCENE_DRAW = 22;
   static final int OP_SCENE_LABELS = 24;
   static final int OP_SCENE_SHADOWS = 25;
   static final int PASS_ENTITY = 3;
   static final int ENTITY_INSTANCE_BYTES = 64;
   static final int UI_VERTEX_BYTES = 20;
   static final int UI_QUAD_BYTES = 80;
   static final int FORMAT_RGBA8 = 1;
   static final int FORMAT_BGRA8 = 2;
   static final int READ_GPU = 1;
   static final int TEX_LINEAR = 1;
   static final int TEX_CLAMP = 2;
   static final int STAT_FRAMES = 0;
   static final int STAT_CPU_NS = 1;
   static final int STAT_GPU_FRAMES = 2;
   static final int STAT_GPU_PASS_NS = 3;
   static final int STAT_GPU_FRAME_NS = 4;
   static final int STAT_GPU_MISSED = 5;
   static final int STAT_RING_WAITS = 6;
   static final int STAT_RING_WAIT_NS = 7;
   static final int STAT_DRAWS = 8;
   static final int STAT_QUADS = 9;
   static final int STAT_CPU_ACQUIRE_NS = 12;
   static final int STAT_CPU_COLLECT_NS = 13;
   static final int STAT_CPU_BEGIN_NS = 14;
   static final int STAT_CPU_SUBMIT_NS = 15;
   static final int STAT_CPU_END_NS = 16;
   static final int STAT_TERRAIN_PASSES = 17;
   static final int STAT_TERRAIN_CPU_NS = 18;
   static final int STAT_TERRAIN_GPU_NS = 19;
   static final int STAT_TERRAIN_CMDS = 20;
   static final int STAT_TERRAIN_CALLS = 21;
   static final int STAT_TERRAIN_QUADS = 22;
   static final int STAT_TERRAIN_REBUILDS = 23;
   static final int STAT_MESH_BUILDS = 24;
   static final int STAT_MESH_BUILD_NS = 25;
   static final int STAT_MESH_COMMITS = 26;
   static final int STAT_MESH_COMMIT_NS = 27;
   static final int STAT_ARENA_USED = 28;
   static final int STAT_ARENA_CAPACITY = 29;
   static final int STAT_MESHES_LIVE = 30;
   static final int STAT_MESH_UPLOAD_BYTES = 31;
   static final int STAT_ENTITY_PASSES = 32;
   static final int STAT_ENTITY_CPU_NS = 33;
   static final int STAT_ENTITY_GPU_NS = 34;
   static final int STAT_ENTITY_DRAWS = 35;
   static final int STAT_ENTITY_INSTANCES = 36;
   static final int STAT_MODEL_CREATES = 37;
   static final int STAT_MODELS_LIVE = 38;
   static final int STAT_MODEL_BYTES = 39;
   static final int STAT_PRESENTS = 40;
   static final int STAT_PRESENT_NS = 41;
   static final int STAT_PRESENT_MAX_NS = 42;
   static final int STAT_PRESENT_WAIT_NS = 43;
   static final int STAT_SKIPPED_FRAMES = 44;
   static final int STAT_READBACKS = 45;
   static final int STAT_TEX_UPLOADS = 46;
   static final int STAT_TEX_UPLOAD_BYTES = 47;
   static final int STAT_TEX_CPU_NS = 48;
   static final int STAT_TEXTURES_LIVE = 49;
   static final int STAT_TEXTURE_BYTES = 50;
   static final int STAT_WORKER_WAKES = 51;
   static final int STAT_WORKER_WAKE_NS = 52;
   static final int STAT_SCENE_VIEWS_READ = 53;
   static final int STAT_COUNT = 57;
   static final StructLayout INIT_INFO = MemoryLayout.structLayout(
      ValueLayout.JAVA_INT.withName("struct_size"),
      ValueLayout.JAVA_INT.withName("abi_version"),
      ValueLayout.JAVA_INT.withName("backend"),
      ValueLayout.JAVA_INT.withName("flags"),
      ValueLayout.JAVA_INT.withName("frames_in_flight"),
      ValueLayout.JAVA_INT.withName("cmd_bytes_per_frame"),
      ValueLayout.JAVA_INT.withName("vtx_bytes_per_frame"),
      ValueLayout.JAVA_INT.withName("terrain_page_mib"),
      ValueLayout.JAVA_LONG.withName("native_window")
   );
   static final StructLayout RING_INFO = MemoryLayout.structLayout(
      ValueLayout.JAVA_LONG.withName("cmd_base"),
      ValueLayout.JAVA_LONG.withName("vtx_base"),
      ValueLayout.JAVA_INT.withName("slots"),
      ValueLayout.JAVA_INT.withName("cmd_slot_bytes"),
      ValueLayout.JAVA_INT.withName("vtx_slot_bytes"),
      ValueLayout.JAVA_INT.withName("caps"),
      ValueLayout.JAVA_INT.withName("path"),
      ValueLayout.JAVA_INT.withName("api_version")
   );
   private static volatile SymbolLookup library;

   private ArcNative() {
   }

   static void bind(SymbolLookup lookup) {
      library = lookup;
   }

   static void workerIdle() {
      workerWait(0);
   }

   static void workerRoom() {
      workerWait(1);
   }

   private static void workerWait(int room) {
      MethodHandle h = ArcNative.D.WORKER_WAIT;
      if (h != null) {
         try {
            h.invokeExact((int)room);
         } catch (Error | RuntimeException var3) {
            throw var3;
         } catch (Throwable var4) {
            throw new IllegalStateException(var4);
         }
      }
   }

   static String string(MethodHandle fn) {
      byte[] buf = new byte[4096];

      try {
         int n = (int)fn.invokeExact((MemorySegment)MemorySegment.ofArray(buf), (int)buf.length);
         int len = Math.min(Math.max(n, 0), buf.length - 1);
         return new String(buf, 0, len, StandardCharsets.UTF_8);
      } catch (Throwable var4) {
         return "<" + var4 + ">";
      }
   }

   static final class D {
      static final MethodHandle TUNE = optional("arc_set_tuning", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG));
      static final MethodHandle MARKS_ENABLE = optional("arc_gpu_marks_enable", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT));
      static final MethodHandle MARK = optional("arc_gpu_mark", FunctionDescriptor.ofVoid(ValueLayout.JAVA_INT), ArcNative.H.CRITICAL);
      static final MethodHandle MARKS_READ = optional(
         "arc_gpu_marks_read",
         FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT),
         ArcNative.H.CRITICAL_HEAP
      );
      static final MethodHandle FRAME_FLAGS = optional(
         "arc_frame_flags", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG), ArcNative.H.CRITICAL
      );
      static final MethodHandle COMPAT_TAG_STATS = optional(
         "arc_compat_tag_stats", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT), ArcNative.H.CRITICAL_HEAP
      );
      static final MethodHandle STATS_SNAPSHOT = optional(
         "arc_stats_snapshot",
         FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.ADDRESS, ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT),
         ArcNative.H.CRITICAL_HEAP
      );
      static final MethodHandle WORKER_STATS = optional(
         "arc_worker_stats", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT), ArcNative.H.CRITICAL_HEAP
      );
      static final MethodHandle WORKER_CLOCK = optional(
         "arc_worker_clock", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS), ArcNative.H.CRITICAL_HEAP
      );
      static final MethodHandle WORKER_WAIT = optional("arc_worker_wait", FunctionDescriptor.ofVoid(ValueLayout.JAVA_INT));
      static final MethodHandle SCENE_COUNTS = optional(
         "arc_scene_counts", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT), ArcNative.H.CRITICAL_HEAP
      );
      static final int SCENE_COUNT_COUNT = 8;
      static final MethodHandle SHADERS_LOAD = optional(
         "arc_shaders_load", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_LONG)
      );
      static final MethodHandle SHADERS_UNLOAD = optional("arc_shaders_unload", FunctionDescriptor.ofVoid());
      static final MethodHandle SHADERS_CENTER_DEPTH = optional("arc_shaders_center_depth", FunctionDescriptor.of(ValueLayout.JAVA_FLOAT), ArcNative.H.CRITICAL);
      static final MethodHandle REFUSED = optional(
         "arc_refused", FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.ADDRESS, ValueLayout.JAVA_INT), ArcNative.H.CRITICAL_HEAP
      );
      static final MethodHandle READBACK_NOW = optional("arc_readback_now", FunctionDescriptor.of(ValueLayout.JAVA_INT));
      static final MethodHandle ADAPTER = optional("arc_adapter", FunctionDescriptor.of(ValueLayout.JAVA_LONG));
      static final MethodHandle IMAGES_OPEN = optional(
         "arc_images_open",
         FunctionDescriptor.of(
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.ADDRESS,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_LONG,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT
         )
      );
      static final MethodHandle IMAGES_CLOSE = optional("arc_images_close", FunctionDescriptor.of(ValueLayout.JAVA_INT));
      static final MethodHandle IMAGE_TO = optional("arc_image_to", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.ADDRESS));
      static final int WORKER_STAT_CYCLES = 46;
      static final int WORKER_STAT_COUNT = 74;

      private D() {
      }

      private static MethodHandle optional(String name, FunctionDescriptor fd, Option... options) {
         SymbolLookup lib = ArcNative.library;
         return lib == null ? null : lib.find(name).map(s -> ArcNative.H.LINKER.downcallHandle(s, fd, options)).orElse(null);
      }
   }

   static final class H {
      private static final Linker LINKER = Linker.nativeLinker();
      private static final Option CRITICAL = Option.critical(false);
      private static final Option CRITICAL_HEAP = Option.critical(true);
      static final MethodHandle INIT = handle("arc_init", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS));
      static final MethodHandle SHUTDOWN = handle("arc_shutdown", FunctionDescriptor.ofVoid());
      static final MethodHandle BEGIN_FRAME = handle("arc_begin_frame", FunctionDescriptor.of(ValueLayout.JAVA_INT));
      static final MethodHandle SUBMIT = handle(
         "arc_submit", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT), CRITICAL
      );
      static final MethodHandle END_FRAME = handle("arc_end_frame", FunctionDescriptor.of(ValueLayout.JAVA_INT), CRITICAL);
      static final MethodHandle END_FRAME_BLOCKING = handle("arc_end_frame", FunctionDescriptor.of(ValueLayout.JAVA_INT));
      static final MethodHandle FRAMES_LOST = handle("arc_frames_lost", FunctionDescriptor.of(ValueLayout.JAVA_LONG), CRITICAL);
      static final MethodHandle SCENE_TARGET = handle(
         "arc_scene_target", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT)
      );
      static final MethodHandle SET_CLEAR_COLOR = handle(
         "arc_set_clear_color",
         FunctionDescriptor.ofVoid(ValueLayout.JAVA_FLOAT, ValueLayout.JAVA_FLOAT, ValueLayout.JAVA_FLOAT, ValueLayout.JAVA_FLOAT),
         CRITICAL
      );
      static final MethodHandle SET_PRESENT_INTERVAL = handle("arc_set_present_interval", FunctionDescriptor.ofVoid(ValueLayout.JAVA_LONG), CRITICAL);
      static final MethodHandle SET_WINDOW = handle("arc_set_window", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT));
      static final MethodHandle READBACK_REQUEST = handle("arc_readback_request", FunctionDescriptor.of(ValueLayout.JAVA_INT), CRITICAL);
      static final MethodHandle READBACK_POLL = handle(
         "arc_readback_poll",
         FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_LONG, ValueLayout.ADDRESS, ValueLayout.ADDRESS),
         CRITICAL_HEAP
      );
      static final MethodHandle FRAMES_COMPLETED = handle("arc_frames_completed", FunctionDescriptor.of(ValueLayout.JAVA_LONG), CRITICAL);
      static final MethodHandle TEXTURE_CREATE = handle(
         "arc_texture_create",
         FunctionDescriptor.of(
            ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.ADDRESS
         ),
         CRITICAL_HEAP
      );
      static final MethodHandle TEXTURE_UPDATE = handle(
         "arc_texture_update",
         FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.ADDRESS),
         CRITICAL_HEAP
      );
      static final MethodHandle TEXTURE_DESTROY = handle("arc_texture_destroy", FunctionDescriptor.ofVoid(ValueLayout.JAVA_INT));
      static final MethodHandle TEXTURE_ALLOC = handle(
         "arc_texture_alloc",
         FunctionDescriptor.of(
            ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT
         )
      );
      static final MethodHandle TEXTURE_UPLOAD = handle(
         "arc_texture_upload",
         FunctionDescriptor.of(
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.ADDRESS
         ),
         CRITICAL_HEAP
      );
      static final MethodHandle TEXTURE_SAMPLER = handle(
         "arc_texture_sampler",
         FunctionDescriptor.of(
            ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_FLOAT, ValueLayout.JAVA_FLOAT, ValueLayout.JAVA_FLOAT
         ),
         CRITICAL
      );
      static final MethodHandle TEXTURE_READ = handle(
         "arc_texture_read",
         FunctionDescriptor.of(
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.ADDRESS,
            ValueLayout.JAVA_LONG,
            ValueLayout.JAVA_INT
         ),
         CRITICAL_HEAP
      );
      static final MethodHandle TEXTURE_SET_NAME = handle(
         "arc_texture_set_name", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT), CRITICAL
      );
      static final MethodHandle TEXTURE_BY_NAME = handle("arc_texture_by_name", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT), CRITICAL);
      static final MethodHandle TEXTURE_GL_NAME = handle("arc_texture_gl_name", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT), CRITICAL);
      static final MethodHandle STATS = handle(
         "arc_stats", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT), CRITICAL_HEAP
      );
      static final MethodHandle RESET_STATS = handle("arc_reset_stats", FunctionDescriptor.ofVoid(), CRITICAL);
      static final MethodHandle DESCRIBE = handle(
         "arc_describe", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT), CRITICAL_HEAP
      );
      static final MethodHandle LAST_ERROR = handle(
         "arc_last_error", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT), CRITICAL_HEAP
      );
      static final MethodHandle GL_CURRENT_WINDOW = handle("arc_gl_current_window", FunctionDescriptor.of(ValueLayout.JAVA_LONG), CRITICAL);
      static final MethodHandle MESH_BUILD = handle(
         "arc_mesh_build",
         FunctionDescriptor.of(
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_LONG,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT,
            ValueLayout.JAVA_INT
         )
      );
      static final MethodHandle MESH_COMMIT = handle("arc_mesh_commit", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT));
      static final MethodHandle MESH_RELEASE = handle("arc_mesh_release", FunctionDescriptor.ofVoid(ValueLayout.JAVA_INT));
      static final MethodHandle MODEL_CREATE = handle(
         "arc_model_create", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT)
      );
      static final MethodHandle MODEL_RELEASE = handle("arc_model_release", FunctionDescriptor.ofVoid(ValueLayout.JAVA_INT), CRITICAL);
      static final MethodHandle VK_PROBE = handle(
         "arc_vk_probe", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT)
      );

      private H() {
      }

      private static MethodHandle handle(String name, FunctionDescriptor fd, Option... options) {
         SymbolLookup lib = ArcNative.library;
         if (lib == null) {
            throw new IllegalStateException("ARC library not bound");
         } else {
            MemorySegment symbol = lib.find(name).orElseThrow(() -> new UnsatisfiedLinkError(NativeLoader.FILE_NAME + " lacks " + name));
            return LINKER.downcallHandle(symbol, fd, options);
         }
      }
   }

   static final class HC {
      static final MethodHandle MESH_CREATE = ArcNative.H.handle(
         "arc_compat_mesh_create",
         FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT),
         ArcNative.H.CRITICAL_HEAP
      );
      static final MethodHandle MESH_RELEASE = ArcNative.H.handle(
         "arc_compat_mesh_release", FunctionDescriptor.ofVoid(ValueLayout.JAVA_INT), ArcNative.H.CRITICAL
      );
      static final MethodHandle STATS = ArcNative.H.handle(
         "arc_compat_stats", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT), ArcNative.H.CRITICAL_HEAP
      );

      private HC() {
      }
   }

   static final class U {
      private static final SymbolLookup USER32 = SymbolLookup.libraryLookup("user32", Arena.global());
      static final MethodHandle SHOW_WINDOW = Linker.nativeLinker()
         .downcallHandle(USER32.find("ShowWindow").orElseThrow(), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT));
      static final MethodHandle GET_FOREGROUND = Linker.nativeLinker()
         .downcallHandle(USER32.find("GetForegroundWindow").orElseThrow(), FunctionDescriptor.of(ValueLayout.JAVA_LONG));
      static final MethodHandle SET_WINDOW_POS = Linker.nativeLinker()
         .downcallHandle(
            USER32.find("SetWindowPos").orElseThrow(),
            FunctionDescriptor.of(
               ValueLayout.JAVA_INT,
               ValueLayout.JAVA_LONG,
               ValueLayout.JAVA_LONG,
               ValueLayout.JAVA_INT,
               ValueLayout.JAVA_INT,
               ValueLayout.JAVA_INT,
               ValueLayout.JAVA_INT,
               ValueLayout.JAVA_INT
            )
         );

      private U() {
      }
   }

   static final class W {
      static final MethodHandle REFRESH_HZ = ArcNative.H.handle("arc_window_refresh_hz", FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG));
      static final MethodHandle BORDERLESS = ArcNative.H.handle(
         "arc_window_borderless",
         FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS)
      );
      static final MethodHandle FRAMES_AHEAD = ArcNative.H.handle("arc_set_frames_ahead", FunctionDescriptor.ofVoid(ValueLayout.JAVA_INT), ArcNative.H.CRITICAL);

      private W() {
      }
   }
}
