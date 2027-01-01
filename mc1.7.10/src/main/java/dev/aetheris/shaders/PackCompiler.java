package dev.aetheris.shaders;

import dev.aetheris.arc.api.ArcGlsl;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;

public final class PackCompiler {
   public static final String[] TERRAIN_PROGRAMS = new String[]{"gbuffers_terrain", "gbuffers_water", "shadow"};
   public static final int STALL_SECONDS = 600;
   static volatile int priority = 1;

   private PackCompiler() {
   }

   public static PackCompiler.Result compile(
      ShaderPack pack, int dimension, String macros, ArcGlsl glsl, int threads, Predicate<String> enabled, int terrainFlags, PackCompiler.Progress progress
   ) throws IOException, InterruptedException {
      return compile(pack, dimension, macros, glsl, threads, enabled, terrainFlags, progress, 600000L);
   }

   static PackCompiler.Result compile(
      ShaderPack pack,
      int dimension,
      String macros,
      ArcGlsl glsl,
      int threads,
      Predicate<String> enabled,
      int terrainFlags,
      PackCompiler.Progress progress,
      long stallMillis
   ) throws IOException, InterruptedException {
      long t0 = System.nanoTime();
      List<String> names = new ArrayList<>();

      for (String n : pack.programs(dimension)) {
         if (!n.startsWith("shadowcomp") && ShaderPrograms.drawn(n) && (enabled == null || enabled.test(n))) {
            names.add(n);
         }
      }

      PackCompiler.Result r = new PackCompiler.Result();

      try (PackCompiler.Jobs pool = new PackCompiler.Jobs(glsl, threads, stallMillis)) {
         AtomicInteger done = new AtomicInteger();
         int total = names.size() + TERRAIN_PROGRAMS.length;
         Map<String, Future<ArcGlsl.Result>> jobs = new LinkedHashMap<>();
         Map<String, ShaderPack.Sources> sources = new LinkedHashMap<>();

         for (String nx : names) {
            ShaderPack.Sources s = pack.sources(nx, dimension, macros);
            sources.put(nx, s);
            int kind = ShaderPrograms.kind(nx);
            jobs.put(nx, pool.submit(nx, new ArcGlsl.Program(nx, s.vertex, s.geometry, s.fragment, kind, 0), () -> {
               if (progress != null) {
                  progress.done(nx, done.incrementAndGet(), total);
               }
            }));
         }

         Map<String, PackCompiler.Compiled> present = new LinkedHashMap<>();

         for (Entry<String, Future<ArcGlsl.Result>> e : jobs.entrySet()) {
            ArcGlsl.Result res = pool.get(e.getValue());
            if (res.ok()) {
               present.put(e.getKey(), new PackCompiler.Compiled(e.getKey(), ShaderPrograms.kind(e.getKey()), res));
            } else if (res.status != 1) {
               r.errors.add(e.getKey() + ": " + firstLines(res.log, 6));
            }
         }

         r.failed = present.isEmpty() && !r.errors.isEmpty();

         for (String nx : ShaderPrograms.all()) {
            String f = ShaderPrograms.fallback(nx);
            if (f != null) {
               String at = nx;

               while (at != null && !at.isEmpty() && !present.containsKey(at)) {
                  at = ShaderPrograms.fallback(at);
               }

               if (at != null && !at.isEmpty()) {
                  r.slots.put(nx, present.get(at));
               }
            }
         }

         Map<String, PackCompiler.Compiled> builtIn = new LinkedHashMap<>();

         for (String nxx : ShaderPrograms.all()) {
            if (nxx.startsWith("gbuffers_") && !r.slots.containsKey(nxx)) {
               String variant = FixedPrograms.variant(nxx);
               PackCompiler.Compiled c = builtIn.get(variant);
               if (c == null) {
                  ShaderPack.Sources s = FixedPrograms.sources(variant);
                  String name = "aetheris_fixed_" + variant;
                  ArcGlsl.Result res = pool.get(pool.submit(name, new ArcGlsl.Program(name, s.vertex, null, s.fragment, 0, 0), null));
                  if (!res.ok()) {
                     r.errors.add(name + ": " + firstLines(res.log, 6));
                     continue;
                  }

                  c = new PackCompiler.Compiled(name, 0, res);
                  builtIn.put(variant, c);
                  sources.put(name, s);
               }

               r.slots.put(nxx, c);
            }
         }

         Map<PackCompiler.Compiled, Future<ArcGlsl.Result>> variants = new LinkedHashMap<>();

         for (String nxxx : TERRAIN_PROGRAMS) {
            PackCompiler.Compiled c = r.slots.get(nxxx);
            if (c != null && !variants.containsKey(c)) {
               ShaderPack.Sources s = sources.get(c.name);
               String label = c.name + " (terrain)";
               variants.put(c, pool.submit(label, new ArcGlsl.Program(c.name, s.vertex, s.geometry, s.fragment, c.kind, 24 | terrainFlags), () -> {
                  if (progress != null) {
                     progress.done(label, done.incrementAndGet(), total);
                  }
               }));
            } else if (progress != null) {
               progress.done(nxxx + " (terrain)", done.incrementAndGet(), total);
            }
         }

         for (Entry<PackCompiler.Compiled, Future<ArcGlsl.Result>> ex : variants.entrySet()) {
            ArcGlsl.Result res = pool.get(ex.getValue());
            if (res.ok()) {
               ex.getKey().terrain = res;
               ex.getKey().terrainInfo = ProgramInfo.parse(res.info);
            } else {
               r.errors.add(ex.getKey().name + " (terrain): " + firstLines(res.log, 6));
            }
         }

         Map<PackCompiler.Compiled, Future<ArcGlsl.Result>> flats = new LinkedHashMap<>();
         List<PackCompiler.Compiled> all = new ArrayList<>(present.values());
         all.addAll(builtIn.values());

         for (PackCompiler.Compiled c : all) {
            ShaderPack.Sources s = sources.get(c.name);
            if (c.info.flatColor && c.kind != 2 && s != null) {
               flats.put(c, pool.submit(c.name + " (flat)", new ArcGlsl.Program(c.name, s.vertex, s.geometry, s.fragment, c.kind, 64), null));
            }
         }

         for (Entry<PackCompiler.Compiled, Future<ArcGlsl.Result>> exx : flats.entrySet()) {
            ArcGlsl.Result res = pool.get(exx.getValue());
            if (res.ok() && res.info.equals(exx.getKey().result.info)) {
               exx.getKey().flat = res;
            } else {
               r.errors.add(exx.getKey().name + " (flat): " + (res.ok() ? "its reflection differs" : firstLines(res.log, 6)));
            }
         }

         for (String prefix : ShaderPrograms.PASS_PREFIXES) {
            List<PackCompiler.Compiled> out = prefix.equals("prepare")
               ? r.prepare
               : (prefix.equals("deferred") ? r.deferred : (prefix.equals("composite") ? r.composite : null));
            if (out != null) {
               for (int i = 0; i <= 99; i++) {
                  PackCompiler.Compiled cx = present.get(i == 0 ? prefix : prefix + i);
                  if (cx != null) {
                     out.add(cx);
                  }
               }
            }
         }

         r.finalProgram = present.get("final");

         for (PackCompiler.Compiled cx : present.values()) {
            cx.id = r.programs.size();
            r.programs.add(cx);
         }

         for (PackCompiler.Compiled cx : builtIn.values()) {
            cx.id = r.programs.size();
            r.programs.add(cx);
         }

         List<ProgramInfo> infos = new ArrayList<>();

         for (PackCompiler.Compiled cx : r.programs) {
            infos.add(cx.info);
         }

         r.config = PackConfig.read(infos);
      }

      r.nanos = System.nanoTime() - t0;
      return r;
   }

   static String firstLines(String log, int n) {
      if (log == null) {
         return "";
      } else {
         String[] lines = log.split("\n");
         List<String> out = new ArrayList<>();

         for (String l : lines) {
            if (!l.trim().isEmpty() && !l.contains("warning X")) {
               out.add(l.trim());
               if (out.size() >= n) {
                  break;
               }
            }
         }

         return String.join(" | ", out);
      }
   }

   public static final class Compiled {
      public final String name;
      public final int kind;
      public final ArcGlsl.Result result;
      public final ProgramInfo info;
      public ArcGlsl.Result terrain;
      public ProgramInfo terrainInfo;
      public ArcGlsl.Result flat;
      public int id;

      Compiled(String name, int kind, ArcGlsl.Result result) {
         this.name = name;
         this.kind = kind;
         this.result = result;
         this.info = ProgramInfo.parse(result.info);
      }
   }

   private static final class Jobs implements AutoCloseable {
      private static final int POLL_MILLIS = 250;
      private final ArcGlsl glsl;
      private final long stallMillis;
      private final ExecutorService pool;
      private final Set<String> running = ConcurrentHashMap.newKeySet();
      private final AtomicInteger finished = new AtomicInteger();
      private int seen;
      private long waited;

      Jobs(ArcGlsl glsl, int threads, long stallMillis) {
         this.glsl = glsl;
         this.stallMillis = stallMillis;
         this.pool = Executors.newFixedThreadPool(Math.max(1, threads), task -> {
            Thread t = new Thread(null, task, "Aetheris shader compiler", 67108864L);
            t.setDaemon(true);
            t.setPriority(PackCompiler.priority);
            return t;
         });
      }

      Future<ArcGlsl.Result> submit(String label, ArcGlsl.Program p, Runnable then) {
         return this.pool.submit(() -> {
            this.running.add(label);

            ArcGlsl.Result var4;
            try {
               var4 = this.glsl.compile(p);
            } finally {
               this.running.remove(label);
               this.finished.incrementAndGet();
               if (then != null) {
                  then.run();
               }
            }

            return var4;
         });
      }

      ArcGlsl.Result get(Future<ArcGlsl.Result> f) throws IOException, InterruptedException {
         while (true) {
            try {
               return f.get(250L, TimeUnit.MILLISECONDS);
            } catch (ExecutionException var5) {
               return new ArcGlsl.Result(-1, String.valueOf(var5.getCause()), "", null, null, null);
            } catch (TimeoutException var6) {
               int n = this.finished.get();
               if (n != this.seen) {
                  this.seen = n;
                  this.waited = 0L;
               }

               this.waited += 250L;
               if (this.waited >= this.stallMillis) {
                  List<String> names = new ArrayList<>(this.running);
                  names.sort(null);
                  throw new PackCompiler.StalledException(
                     String.join(", ", names.subList(0, Math.min(3, names.size()))) + " did not finish compiling in " + this.stallMillis / 60000L + " minutes"
                  );
               }
            }
         }
      }

      @Override
      public void close() {
         this.pool.shutdownNow();
      }
   }

   public interface Progress {
      void done(String var1, int var2, int var3);
   }

   public static final class Result {
      public final List<PackCompiler.Compiled> programs = new ArrayList<>();
      public final Map<String, PackCompiler.Compiled> slots = new LinkedHashMap<>();
      public final List<PackCompiler.Compiled> prepare = new ArrayList<>();
      public final List<PackCompiler.Compiled> deferred = new ArrayList<>();
      public final List<PackCompiler.Compiled> composite = new ArrayList<>();
      public PackCompiler.Compiled finalProgram;
      public PackConfig config;
      public final List<String> errors = new ArrayList<>();
      public boolean failed;
      public long nanos;

      public PackCompiler.Compiled slot(String name) {
         return this.slots.get(name);
      }

      public void saveSources(ShaderPack pack, int dimension, String macros, Path to) throws IOException {
         Files.createDirectories(to);

         for (PackCompiler.Compiled c : this.programs) {
            if (!c.name.startsWith("aetheris_fixed_")) {
               ShaderPack.Sources s = pack.sources(c.name, dimension, macros);
               String[] stages = new String[]{".vsh", s.vertex, ".gsh", s.geometry, ".fsh", s.fragment};

               for (int i = 0; i < stages.length; i += 2) {
                  if (stages[i + 1] != null) {
                     Files.write(to.resolve(c.name + stages[i]), stages[i + 1].getBytes(StandardCharsets.UTF_8));
                  }
               }
            }
         }
      }
   }

   public static final class StalledException extends IOException {
      StalledException(String message) {
         super(message);
      }
   }
}
