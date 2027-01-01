package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.ForeignCalls;
import dev.aetheris.mc189.perf.Listeners;
import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.perf.Opt;
import java.io.IOException;
import java.io.InputStream;
import java.lang.management.ManagementFactory;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_25236929;
import net.minecraft.unmapped.C_29751036;
import net.minecraft.unmapped.C_32120254;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_37269997;
import net.minecraft.unmapped.C_52013671;
import net.minecraft.unmapped.C_52791181;
import net.minecraft.unmapped.C_59676445;
import net.minecraft.unmapped.C_60973827;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_73390696;
import net.minecraft.unmapped.C_95807626;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class EntityCode {
   private static final String OURS = "dev.aetheris.mc189.";
   private static final String MIXINS = "dev.aetheris.mc189.mixin.";
   private static final String OPTS = "dev.aetheris.mc189.perf.mixin.";
   private static final String GAME = "net/minecraft/";
   private static final Map<String, Boolean> COUNTS = new ConcurrentHashMap<>();
   private static volatile Set<String> events = Set.of();
   private static volatile boolean ready;
   private static List<EntityCode.On> waiting;
   private static Listeners listeners;
   private static boolean quiet = true;
   private static boolean failed;
   private static boolean said;

   private EntityCode() {
   }

   public static void prepare() {
      List<EntityCode.On> theirs = new ArrayList<>();

      try {
         if (Opt.tickSceneRequested() || Opt.enabled("holoskip")) {
            for (Class<?>[] some : new Class[][]{SceneClasses.ENTITIES, SceneClasses.DRAWING, SceneClasses.SHARED}) {
               for (Class<?> c : some) {
                  for (IMixinInfo mixin : MixinTargets.on(c)) {
                     if (!mixin.getClassName().replace('/', '.').startsWith("dev.aetheris.mc189.")) {
                        theirs.add(new EntityCode.On(mixin, c));
                     }
                  }
               }
            }
         }
      } catch (Throwable var11) {
         theirs.clear();
      }

      if (theirs.isEmpty()) {
         ready = true;
      } else {
         waiting = theirs;
      }
   }

   public static void tick() {
      List<EntityCode.On> theirs = waiting;
      if (theirs != null) {
         waiting = null;
         Thread t = new Thread(() -> judge(theirs), "Aetheris other mods' entity code");
         t.setDaemon(true);
         t.setPriority(1);
         t.start();
      }
   }

   private static void judge(List<EntityCode.On> theirs) {
      long t0 = System.nanoTime();

      try {
         EntityCode.Walk walk = new EntityCode.Walk();
         Map<String, Set<String>> methods = walk.methods();
         Set<String> asked = new TreeSet<>();
         int counting = 0;

         for (EntityCode.On on : theirs) {
            boolean counts = MixinTargets.codeIn(
               on.mixin, on.cls, methods.getOrDefault(on.cls.getName().replace('.', '/'), Set.of()), ForeignCalls.refmap(on.mixin.getClassName()), asked
            );
            COUNTS.put(key(on.mixin, on.cls), counts);
            counting += counts ? 1 : 0;
         }

         events = asked;
         AetherisClient.LOGGER
            .info(
               "[arc] entities: {} of other mods' {} mixins there are in methods that the scene and the skip of empty stands go around{}; {} ms, {} ms of CPU time, {} classes",
               counting,
               theirs.size(),
               asked.isEmpty() ? "" : ", others while somebody listens to " + String.join(", ", asked),
               (System.nanoTime() - t0) / 1000000L,
               ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime() / 1000000L,
               walk.nodes.size()
            );
      } catch (Throwable var10) {
         COUNTS.clear();
         AetherisClient.LOGGER.warn("[arc] entities: the game's methods are not read ({})", var10.toString());
      }

      ready = true;
   }

   static boolean ready() {
      return ready;
   }

   static boolean codeIn(IMixinInfo mixin, Class<?> c) {
      Boolean counts = COUNTS.get(key(mixin, c));
      return counts == null ? MixinTargets.codeIn(mixin, c) : counts;
   }

   static boolean touches(IMixinInfo mixin, Class<?> c) {
      return mixin.getClassName().replace('/', '.').startsWith("dev.aetheris.mc189.") || codeIn(mixin, c) || MixinTargets.writes(mixin);
   }

   private static String key(IMixinInfo mixin, Class<?> c) {
      return mixin.getClassName() + " " + c.getName();
   }

   static void frame() {
      if (!events.isEmpty()) {
         boolean now = !failed && !listened();
         if (!now && !said) {
            said = true;
            if (!failed) {
               AetherisClient.LOGGER.info("[arc] entities: a mod listens to {}: no scene between ticks and no skipped stands while it does", events);
            }
         }

         quiet = now;
      }
   }

   private static boolean listened() {
      try {
         if (listeners == null) {
            listeners = Listeners.of(events);
         }

         return listeners.any();
      } catch (Throwable var1) {
         failed = true;
         AetherisClient.LOGGER
            .warn("[arc] entities: not known whether a mod listens to {} ({}): no scene between ticks and no skipped stands", events, var1.toString());
         return true;
      }
   }

   static boolean quiet() {
      return quiet;
   }

   private record Call(int opcode, String owner, String name, String desc) {
   }

   private record Method(String owner, String name, String desc) {
   }

   private static final class Node extends ClassVisitor {
      String above;
      String[] interfaces = new String[0];
      final Set<String> nested = new LinkedHashSet<>();
      final Map<String, List<EntityCode.Call>> methods = new HashMap<>();
      final Set<String> synthetic = new HashSet<>();

      Node() {
         super(589824);
      }

      @Override
      public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
         this.above = superName;
         this.interfaces = interfaces == null ? this.interfaces : interfaces;
      }

      @Override
      public void visitInnerClass(String name, String outer, String inner, int access) {
         this.nested.add(name);
      }

      @Override
      public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
         final List<EntityCode.Call> calls = new ArrayList<>();
         this.methods.put(name + desc, calls);
         if ((access & 4096) != 0) {
            this.synthetic.add(name + desc);
         }

         return new MethodVisitor(589824) {
            @Override
            public void visitMethodInsn(int opcode, String owner, String called, String d, boolean itf) {
               if (owner.startsWith("net/minecraft/")) {
                  calls.add(new EntityCode.Call(opcode, owner, called, d));
               }
            }
         };
      }
   }

   private record On(IMixinInfo mixin, Class<?> cls) {
   }

   static final class Walk {
      final Map<String, EntityCode.Node> nodes = new HashMap<>();
      private final Map<String, List<EntityCode.Method>> targets = new HashMap<>();
      private final List<String> live = new ArrayList<>();
      private final Set<String> gated = new HashSet<>();
      final Map<String, Set<String>> own = new HashMap<>();
      private final Set<String> free = new HashSet<>();
      private final Set<String> freeIn = new HashSet<>();
      private final Set<String> ends = new HashSet<>();

      Walk() throws IOException {
         this.free.addAll(ForeignCalls.methodsOf("dev.aetheris.mc189.perf.mixin.livinglabel.RenderNameMixin", "aetheris$label"));
         this.free.addAll(ForeignCalls.methodsOf("dev.aetheris.mc189.mixin.HitboxesMixin", "aetheris$hitbox"));
         this.ends.addAll(ForeignCalls.methodsOf("dev.aetheris.mc189.mixin.ShadersShadowRenderMixin", "aetheris$shadowBlob"));
         ForeignCalls.methodsOf("dev.aetheris.mc189.perf.mixin.tickscene.LayerHeldItemSceneMixin", "aetheris$sceneLayer")
            .forEach(m -> this.freeIn.add(name(C_52013671.class) + " " + m));
         ForeignCalls.methodsOf("dev.aetheris.mc189.perf.mixin.arcentity.TileEntityRendererDispatcherArcEntityMixin", "aetheris$arcTile")
            .forEach(m -> this.freeIn.add(name(C_73390696.class) + " " + m));
      }

      Map<String, Set<String>> methods() throws IOException {
         for (Class<?>[] some : new Class[][]{SceneClasses.ENTITIES, SceneClasses.DRAWING, SceneClasses.SHARED}) {
            for (Class<?> c : some) {
               this.gated.add(name(c));
               if (some != SceneClasses.SHARED) {
                  this.live.add(name(c));

                  for (String n : this.node(name(c)).nested) {
                     if (n.startsWith(name(c) + "$")) {
                        this.live.add(n);
                     }
                  }
               }
            }
         }

         for (Class<?> cx : new Class[]{
            C_60973827.class, C_59676445.class, C_29751036.class, C_34399650.class, C_25236929.class, C_37269997.class, C_32120254.class
         }) {
            this.live.add(name(cx));
         }

         this.bridges();

         for (EntityCode.Method m : this.reached()) {
            if (!this.free(m)) {
               this.own.computeIfAbsent(m.owner, k -> new HashSet<>()).add(m.name);
            }
         }

         if (!EntityMods.ANY_TINT) {
            this.own
               .get(name(C_71252617.class))
               .removeAll(ForeignCalls.methodsOf("dev.aetheris.mc189.perf.mixin.arcentity.RendererLivingEntityArcEntityMixin", "aetheris$arcBrightness"));
         }

         Map<String, Set<String>> out = new HashMap<>();

         for (String cx : this.gated) {
            Set<String> names = new TreeSet<>();

            for (String s = cx; s != null && this.node(s) != null; s = this.node(s).above) {
               names.addAll(this.own.getOrDefault(s, Set.of()));
            }

            out.put(cx, names);
         }

         return out;
      }

      private void bridges() throws IOException {
         for (String c : this.gated) {
            EntityCode.Node n = this.node(c);

            for (String m : n.synthetic) {
               List<EntityCode.Call> calls = n.methods.get(m);
               if (calls.size() == 1 && calls.get(0).owner.equals(c) && this.free.contains(calls.get(0).name)) {
                  this.free.add(m.substring(0, m.indexOf(40)));
               }
            }
         }
      }

      private Set<EntityCode.Method> reached() throws IOException {
         Set<EntityCode.Method> out = new LinkedHashSet<>();
         ArrayDeque<EntityCode.Method> todo = new ArrayDeque<>();
         Set<String> loop = ForeignCalls.methodsOf("dev.aetheris.mc189.perf.mixin.tickscene.RenderGlobalSceneMixin", "aetheris$sceneEnter");
         String manager = name(C_32232284.class);

         for (Entry<String, List<EntityCode.Call>> m : this.node(name(C_24384787.class)).methods.entrySet()) {
            if (loop.contains(m.getKey().substring(0, m.getKey().indexOf(40)))) {
               for (EntityCode.Call c : m.getValue()) {
                  if (c.owner.equals(manager) && c.desc.endsWith(")Z")) {
                     this.add(c, out, todo);
                  }
               }
            }
         }

         if (todo.size() != 2) {
            throw new IOException("the entity loop asks " + out);
         } else {
            for (Class<?> ours : new Class[]{TickScene.class, HoloSkip.class}) {
               for (List<EntityCode.Call> calls : read(name(ours)).methods.values()) {
                  for (EntityCode.Call cx : calls) {
                     if (this.gated.contains(cx.owner)) {
                        this.add(cx, out, todo);
                     }
                  }
               }
            }

            while (!todo.isEmpty()) {
               EntityCode.Method mx = todo.poll();
               if (!this.free(mx) && !this.ends.contains(mx.name)) {
                  for (EntityCode.Call cxx : this.node(mx.owner).methods.get(mx.name + mx.desc)) {
                     this.add(cxx, out, todo);
                  }
               }
            }

            return out;
         }
      }

      private boolean free(EntityCode.Method m) {
         return this.free.contains(m.name)
            || this.freeIn.contains(m.owner + " " + m.name)
            || m.owner.equals(name(C_95807626.class))
            || m.owner.equals(name(C_52791181.class));
      }

      private void add(EntityCode.Call c, Set<EntityCode.Method> out, ArrayDeque<EntityCode.Method> todo) throws IOException {
         String key = (c.opcode != 182 && c.opcode != 185 ? "s " : "v ") + c.owner + " " + c.name + c.desc;
         List<EntityCode.Method> to = this.targets.get(key);
         if (to == null) {
            to = new ArrayList<>();
            this.resolve(c.owner, c, to);
            if (key.startsWith("v")) {
               for (String l : this.live) {
                  if (this.isA(l, c.owner)) {
                     this.resolve(l, c, to);
                  }
               }
            }

            this.targets.put(key, to);
         }

         for (EntityCode.Method m : to) {
            if (out.add(m)) {
               todo.add(m);
            }
         }
      }

      private void resolve(String owner, EntityCode.Call c, List<EntityCode.Method> to) throws IOException {
         for (EntityCode.Node n = this.node(owner); n != null; n = this.node(owner)) {
            if (n.methods.containsKey(c.name + c.desc)) {
               to.add(new EntityCode.Method(owner, c.name, c.desc));
               return;
            }

            owner = n.above;
         }
      }

      private boolean isA(String c, String of) throws IOException {
         for (EntityCode.Node n = this.node(c); n != null; n = this.node(c)) {
            if (c.equals(of)) {
               return true;
            }

            for (String i : n.interfaces) {
               if (this.isA(i, of)) {
                  return true;
               }
            }

            c = n.above;
         }

         return false;
      }

      private EntityCode.Node node(String name) throws IOException {
         if (name != null && name.startsWith("net/minecraft/")) {
            EntityCode.Node n = this.nodes.get(name);
            if (n == null) {
               n = read(name);
               this.nodes.put(name, n);
            }

            return n;
         } else {
            return null;
         }
      }

      private static EntityCode.Node read(String name) throws IOException {
         EntityCode.Node var3;
         try (InputStream in = EntityCode.class.getClassLoader().getResourceAsStream(name + ".class")) {
            if (in == null) {
               throw new IOException("no class file of " + name);
            }

            EntityCode.Node n = new EntityCode.Node();
            new ClassReader(in).accept(n, 6);
            var3 = n;
         }

         return var3;
      }

      private static String name(Class<?> c) {
         return c.getName().replace('.', '/');
      }
   }
}
