package dev.aetheris.shaders;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public final class CustomUniforms {
   private final List<CustomUniforms.Uniform> all = new ArrayList<>();
   private final Map<String, CustomUniforms.Uniform> byName = new HashMap<>();
   private final Map<String, Double> constants;
   public final List<String> errors = new ArrayList<>();
   private final Set<String> reads = new TreeSet<>();
   private double frameSeconds;
   private double dt;
   private boolean first = true;
   private int starts;
   private static final List<String> TYPES = Arrays.asList("float", "int", "bool", "vec2", "vec3", "vec4");
   private static final Map<String, Integer> FUNCTIONS = new HashMap<>();
   private static final int MOST_LEVELS = 200;
   private static final int MOST_OPERATORS = 2000;

   public CustomUniforms(Map<String, Double> constants) {
      this.constants = constants;
   }

   public Set<String> parameters() {
      Set<String> out = new TreeSet<>();

      for (String n : this.reads) {
         String base = n.indexOf(46) > 0 ? n.substring(0, n.indexOf(46)) : n;
         if (!this.constants.containsKey(n) && !this.byName.containsKey(base) && !n.startsWith("BIOME_")) {
            out.add(base);
         }
      }

      return out;
   }

   public void read(List<String> lines) {
      for (String l : lines) {
         boolean u = l.startsWith("uniform.");
         if (u || l.startsWith("variable.")) {
            int eq = l.indexOf(61);
            if (eq >= 0) {
               String key = l.substring(0, eq).trim();
               String[] k = key.split("\\.");
               if (k.length == 3 && TYPES.contains(k[1])) {
                  String type = k[1];
                  String name = k[2];

                  try {
                     CustomUniforms.Node n = new CustomUniforms.Parser(l.substring(eq + 1).trim(), this).parse();
                     CustomUniforms.Uniform x = new CustomUniforms.Uniform(name, type, u, n);
                     CustomUniforms.Uniform old = this.byName.put(name, x);
                     if (old != null) {
                        this.all.remove(old);
                     }

                     this.all.add(x);
                  } catch (RuntimeException var13) {
                     this.errors.add(key + ": " + var13.getMessage());
                  }
               } else {
                  this.errors.add(key + ": not <type>.<name> with one of the types " + String.join(", ", TYPES));
               }
            }
         }
      }
   }

   public List<CustomUniforms.Uniform> all() {
      return this.all;
   }

   public CustomUniforms.Uniform get(String name) {
      return this.byName.get(name);
   }

   public void reset() {
      this.first = true;
      this.starts++;
   }

   public void update(CustomUniforms.Params params, double seconds) {
      this.dt = this.first ? 0.0 : Math.max(0.0, seconds - this.frameSeconds);
      this.frameSeconds = seconds;
      CustomUniforms.Ctx c = new CustomUniforms.Ctx(params);

      for (CustomUniforms.Uniform x : this.all) {
         double[] v = x.value;
         if (x.expr instanceof CustomUniforms.Vec vec) {
            for (int i = 0; i < 4; i++) {
               v[i] = i < vec.parts.length ? vec.parts[i].eval(c) : 0.0;
            }
         } else {
            double r = x.expr.eval(c);
            if (x.type.equals("int")) {
               r = (long)r;
            } else if (x.type.equals("bool")) {
               r = r != 0.0 ? 1.0 : 0.0;
            }

            v[0] = r;
         }
      }

      this.first = false;
   }

   static {
      for (String f : new String[]{
         "sin", "cos", "asin", "acos", "tan", "atan", "torad", "todeg", "min", "max", "abs", "floor", "ceil", "exp", "frac", "log", "round", "signum", "sqrt"
      }) {
         FUNCTIONS.put(f, 1);
      }

      for (String f : new String[]{"atan2", "pow", "fmod", "in"}) {
         FUNCTIONS.put(f, 2);
      }

      for (String f : new String[]{"clamp", "lerp", "if", "ifb", "between", "equals", "print"}) {
         FUNCTIONS.put(f, 3);
      }

      FUNCTIONS.put("random", 0);
   }

   private static final class Bin implements CustomUniforms.Node {
      final CustomUniforms.Node l;
      final CustomUniforms.Node r;
      final CustomUniforms.Op op;

      Bin(CustomUniforms.Node l, CustomUniforms.Node r, CustomUniforms.Op op) {
         this.l = l;
         this.r = r;
         this.op = op;
      }

      @Override
      public double eval(CustomUniforms.Ctx c) {
         return this.op.apply(this.l.eval(c), this.r.eval(c));
      }
   }

   private static final class Call implements CustomUniforms.Node {
      final String fn;
      final CustomUniforms.Node[] a;

      Call(String fn, CustomUniforms.Node[] a) {
         this.fn = fn;
         this.a = a;
      }

      private double v(CustomUniforms.Ctx c, int i) {
         return i < this.a.length ? this.a[i].eval(c) : 0.0;
      }

      @Override
      public double eval(CustomUniforms.Ctx c) {
         String var2 = this.fn;
         switch (var2) {
            case "sin":
               return Math.sin(this.v(c, 0));
            case "cos":
               return Math.cos(this.v(c, 0));
            case "asin":
               return Math.asin(this.v(c, 0));
            case "acos":
               return Math.acos(this.v(c, 0));
            case "tan":
               return Math.tan(this.v(c, 0));
            case "atan":
               return Math.atan(this.v(c, 0));
            case "atan2":
               return Math.atan2(this.v(c, 0), this.v(c, 1));
            case "torad":
               return Math.toRadians(this.v(c, 0));
            case "todeg":
               return Math.toDegrees(this.v(c, 0));
            case "min":
               double m = this.v(c, 0);

               for (int i = 1; i < this.a.length; i++) {
                  m = Math.min(m, this.v(c, i));
               }

               return m;
            case "max":
               double m_194 = this.v(c, 0);

               for (int ix = 1; ix < this.a.length; ix++) {
                  m_194 = Math.max(m_194, this.v(c, ix));
               }

               return m_194;
            case "clamp":
               return Math.max(this.v(c, 1), Math.min(this.v(c, 2), this.v(c, 0)));
            case "abs":
               return Math.abs(this.v(c, 0));
            case "floor":
               return Math.floor(this.v(c, 0));
            case "ceil":
               return Math.ceil(this.v(c, 0));
            case "exp":
               return Math.exp(this.v(c, 0));
            case "frac": {
               double x = this.v(c, 0);
               return x - Math.floor(x);
            }
            case "log":
               return Math.log(this.v(c, 0));
            case "pow":
               return Math.pow(this.v(c, 0), this.v(c, 1));
            case "random":
               return Math.random();
            case "round":
               return Math.round(this.v(c, 0));
            case "signum":
               return Math.signum(this.v(c, 0));
            case "sqrt":
               return Math.sqrt(this.v(c, 0));
            case "fmod": {
               double x = this.v(c, 0);
               double y = this.v(c, 1);
               return y == 0.0 ? 0.0 : x - y * Math.floor(x / y);
            }
            case "lerp":
               double k = this.v(c, 0);
               return this.v(c, 1) * (1.0 - k) + this.v(c, 2) * k;
            case "if":
            case "ifb":
               int ix;
               for (ix = 0; ix + 1 < this.a.length; ix += 2) {
                  if (this.v(c, ix) != 0.0) {
                     return this.v(c, ix + 1);
                  }
               }

               return ix < this.a.length ? this.v(c, ix) : 0.0;
            case "between": {
               double x = this.v(c, 0);
               return x >= this.v(c, 1) && x <= this.v(c, 2) ? 1.0 : 0.0;
            }
            case "equals":
               return Math.abs(this.v(c, 0) - this.v(c, 1)) <= this.v(c, 2) ? 1.0 : 0.0;
            case "in": {
               double x = this.v(c, 0);

               for (int i = 1; i < this.a.length; i++) {
                  if (x == this.v(c, i)) {
                     return 1.0;
                  }
               }

               return 0.0;
            }
            case "print":
               return this.v(c, 2);
            default:
               return 0.0;
         }
      }
   }

   private static final class Ctx {
      final CustomUniforms.Params params;

      Ctx(CustomUniforms.Params params) {
         this.params = params;
      }
   }

   private static final class Lit implements CustomUniforms.Node {
      final double v;

      Lit(double v) {
         this.v = v;
      }

      @Override
      public double eval(CustomUniforms.Ctx c) {
         return this.v;
      }
   }

   interface Node {
      double eval(CustomUniforms.Ctx var1);
   }

   private interface Op {
      double apply(double var1, double var3);
   }

   public interface Params {
      double get(String var1);
   }

   private static final class Parser {
      private int level;
      private int operators;
      private final String s;
      private final CustomUniforms owner;
      private int i;

      Parser(String s, CustomUniforms owner) {
         this.s = s;
         this.owner = owner;
      }

      CustomUniforms.Node parse() {
         CustomUniforms.Node n = this.or();
         this.ws();
         if (this.i != this.s.length()) {
            throw new IllegalArgumentException("unexpected '" + this.rest(this.i) + "'");
         } else {
            return n;
         }
      }

      private String rest(int from) {
         return this.s.length() - from > 60 ? this.s.substring(from, from + 60) + "..." : this.s.substring(from);
      }

      private void ws() {
         while (this.i < this.s.length() && Character.isWhitespace(this.s.charAt(this.i))) {
            this.i++;
         }
      }

      private boolean eat(String op) {
         this.ws();
         if (this.s.startsWith(op, this.i)) {
            this.i = this.i + op.length();
            if (++this.operators > 2000) {
               throw new IllegalArgumentException("too long");
            } else {
               return true;
            }
         } else {
            return false;
         }
      }

      CustomUniforms.Node or() {
         CustomUniforms.Node n = this.and();

         while (this.eat("||")) {
            n = new CustomUniforms.Bin(n, this.and(), (x, y) -> x == 0.0 && y == 0.0 ? 0.0 : 1.0);
         }

         return n;
      }

      CustomUniforms.Node and() {
         CustomUniforms.Node n = this.cmp();

         while (this.eat("&&")) {
            n = new CustomUniforms.Bin(n, this.cmp(), (x, y) -> x != 0.0 && y != 0.0 ? 1.0 : 0.0);
         }

         return n;
      }

      CustomUniforms.Node cmp() {
         CustomUniforms.Node n = this.add();

         while (true) {
            while (!this.eat("==")) {
               if (this.eat("!=")) {
                  n = new CustomUniforms.Bin(n, this.add(), (x, y) -> x != y ? 1.0 : 0.0);
               } else if (this.eat(">=")) {
                  n = new CustomUniforms.Bin(n, this.add(), (x, y) -> x >= y ? 1.0 : 0.0);
               } else if (this.eat("<=")) {
                  n = new CustomUniforms.Bin(n, this.add(), (x, y) -> x <= y ? 1.0 : 0.0);
               } else if (this.eat(">")) {
                  n = new CustomUniforms.Bin(n, this.add(), (x, y) -> x > y ? 1.0 : 0.0);
               } else {
                  if (!this.eat("<")) {
                     return n;
                  }

                  n = new CustomUniforms.Bin(n, this.add(), (x, y) -> x < y ? 1.0 : 0.0);
               }
            }

            n = new CustomUniforms.Bin(n, this.add(), (x, y) -> x == y ? 1.0 : 0.0);
         }
      }

      CustomUniforms.Node add() {
         CustomUniforms.Node n = this.mul();

         while (true) {
            while (!this.eat("+")) {
               if (!this.eat("-")) {
                  return n;
               }

               n = new CustomUniforms.Bin(n, this.mul(), (x, y) -> x - y);
            }

            n = new CustomUniforms.Bin(n, this.mul(), (x, y) -> x + y);
         }
      }

      CustomUniforms.Node mul() {
         CustomUniforms.Node n = this.unary();

         while (true) {
            while (!this.eat("*")) {
               if (this.eat("/")) {
                  n = new CustomUniforms.Bin(n, this.unary(), (x, y) -> y == 0.0 ? 0.0 : x / y);
               } else {
                  if (!this.eat("%")) {
                     return n;
                  }

                  n = new CustomUniforms.Bin(n, this.unary(), (x, y) -> y == 0.0 ? 0.0 : x % y);
               }
            }

            n = new CustomUniforms.Bin(n, this.unary(), (x, y) -> x * y);
         }
      }

      CustomUniforms.Node unary() {
         if (++this.level > 200) {
            throw new IllegalArgumentException("nested too deep");
         } else {
            CustomUniforms.Node var1;
            try {
               var1 = this.signed();
            } finally {
               this.level--;
            }

            return var1;
         }
      }

      private CustomUniforms.Node signed() {
         if (this.eat("!")) {
            CustomUniforms.Node n = this.unary();
            return c -> n.eval(c) == 0.0 ? 1.0 : 0.0;
         } else if (this.eat("-")) {
            CustomUniforms.Node n = this.unary();
            return c -> -n.eval(c);
         } else {
            return this.eat("+") ? this.unary() : this.primary();
         }
      }

      CustomUniforms.Node primary() {
         this.ws();
         if (this.eat("(")) {
            CustomUniforms.Node n = this.or();
            if (!this.eat(")")) {
               throw new IllegalArgumentException("missing )");
            } else {
               return n;
            }
         } else {
            int st = this.i;
            if (this.i >= this.s.length() || !Character.isDigit(this.s.charAt(this.i)) && this.s.charAt(this.i) != '.') {
               while (
                  this.i < this.s.length()
                     && (Character.isLetterOrDigit(this.s.charAt(this.i)) || this.s.charAt(this.i) == '_' || this.s.charAt(this.i) == '.')
               ) {
                  this.i++;
               }

               String w = this.s.substring(st, this.i);
               if (w.isEmpty()) {
                  throw new IllegalArgumentException("expected a value at '" + this.rest(st) + "'");
               } else if (!this.eat("(")) {
                  switch (w) {
                     case "pi":
                        return c -> Math.PI;
                     case "true":
                        return c -> 1.0;
                     case "false":
                        return c -> 0.0;
                     default:
                        this.owner.reads.add(w);
                        return this.owner.new Ref(w);
                  }
               } else {
                  List<CustomUniforms.Node> args = new ArrayList<>();
                  if (!this.eat(")")) {
                     do {
                        args.add(this.or());
                     } while (this.eat(","));

                     if (!this.eat(")")) {
                        throw new IllegalArgumentException("missing ) after " + w);
                     }
                  }

                  String fn = w.toLowerCase(Locale.ROOT);
                  CustomUniforms.Node[] a = args.toArray(new CustomUniforms.Node[0]);
                  switch (fn) {
                     case "vec2":
                     case "vec3":
                     case "vec4":
                        return new CustomUniforms.Vec(a);
                     case "smooth":
                        int o = a.length >= 2 && this.isIdArg(args.get(0), a.length) ? 1 : 0;
                        CustomUniforms.Node val = a.length > o ? a[o] : c -> 0.0;
                        CustomUniforms.Node in = a.length > o + 1 ? a[o + 1] : null;
                        CustomUniforms.Node out = a.length > o + 2 ? a[o + 2] : null;
                        return this.owner.new Smooth(val, in, out);
                     default:
                        Integer least = CustomUniforms.FUNCTIONS.get(fn);
                        if (least == null) {
                           throw new IllegalArgumentException("there is no function " + w);
                        } else if (a.length < least) {
                           throw new IllegalArgumentException(w + " needs " + least + " values");
                        } else {
                           return new CustomUniforms.Call(fn, a);
                        }
                  }
               }
            } else {
               while (
                  this.i < this.s.length()
                     && (
                        Character.isDigit(this.s.charAt(this.i))
                           || this.s.charAt(this.i) == '.'
                           || this.s.charAt(this.i) == 'e'
                           || this.s.charAt(this.i) == 'E'
                           || (this.s.charAt(this.i) == '-' || this.s.charAt(this.i) == '+')
                              && (this.s.charAt(this.i - 1) == 'e' || this.s.charAt(this.i - 1) == 'E')
                     )
               ) {
                  this.i++;
               }

               String num = this.s.substring(st, this.i);
               if (this.i < this.s.length() && (this.s.charAt(this.i) == 'f' || this.s.charAt(this.i) == 'F')) {
                  this.i++;
               }

               return new CustomUniforms.Lit(Double.parseDouble(num));
            }
         }
      }

      private boolean isIdArg(CustomUniforms.Node first, int count) {
         return count == 4 || first instanceof CustomUniforms.Lit && ((CustomUniforms.Lit)first).v == Math.rint(((CustomUniforms.Lit)first).v);
      }
   }

   private final class Ref implements CustomUniforms.Node {
      final String name;
      CustomUniforms.Uniform custom;
      int component;
      boolean resolved;
      Double constant;

      Ref(String name) {
         this.name = name;
      }

      @Override
      public double eval(CustomUniforms.Ctx c) {
         if (!this.resolved) {
            this.resolve();
         }

         if (this.constant != null) {
            return this.constant;
         } else if (this.custom != null) {
            return this.custom.value[this.component];
         } else {
            double v = c.params.get(this.name);
            return Double.isNaN(v) ? 0.0 : v;
         }
      }

      private void resolve() {
         this.resolved = true;
         Double k = CustomUniforms.this.constants.get(this.name);
         if (k == null && this.name.startsWith("BIOME_")) {
            k = -1.0;
         }

         if (k != null) {
            this.constant = k;
         } else {
            String base = this.name;
            int comp = 0;
            int dot = this.name.lastIndexOf(46);
            if (dot > 0) {
               String sfx = this.name.substring(dot + 1);
               int ci = "xyzw".indexOf(sfx);
               if (ci < 0) {
                  ci = "rgba".indexOf(sfx);
               }

               if (sfx.length() == 1 && ci >= 0) {
                  base = this.name.substring(0, dot);
                  comp = ci;
               }
            }

            CustomUniforms.Uniform u = CustomUniforms.this.byName.get(base);
            if (u != null) {
               this.custom = u;
               this.component = comp;
            }
         }
      }
   }

   private final class Smooth implements CustomUniforms.Node {
      final CustomUniforms.Node value;
      final CustomUniforms.Node fadeIn;
      final CustomUniforms.Node fadeOut;
      double state;
      int startedIn = -1;

      Smooth(CustomUniforms.Node value, CustomUniforms.Node fadeIn, CustomUniforms.Node fadeOut) {
         this.value = value;
         this.fadeIn = fadeIn;
         this.fadeOut = fadeOut;
      }

      @Override
      public double eval(CustomUniforms.Ctx c) {
         double target = this.value.eval(c);
         if (!Double.isFinite(target)) {
            return this.startedIn == CustomUniforms.this.starts ? this.state : 0.0;
         } else if (this.startedIn == CustomUniforms.this.starts && Double.isFinite(this.state)) {
            double fade = target > this.state
               ? (this.fadeIn == null ? 1.0 : this.fadeIn.eval(c))
               : (this.fadeOut == null ? (this.fadeIn == null ? 1.0 : this.fadeIn.eval(c)) : this.fadeOut.eval(c));
            if (!(fade > 0.0)) {
               this.state = target;
            } else {
               double k = 1.0 - Math.pow(0.01, CustomUniforms.this.dt / fade);
               this.state = this.state + (target - this.state) * k;
            }

            return this.state;
         } else {
            this.startedIn = CustomUniforms.this.starts;
            this.state = target;
            return this.state;
         }
      }
   }

   public static final class Uniform {
      public final String name;
      public final String type;
      public final boolean uniform;
      final CustomUniforms.Node expr;
      public final double[] value = new double[4];

      Uniform(String name, String type, boolean uniform, CustomUniforms.Node expr) {
         this.name = name;
         this.type = type;
         this.uniform = uniform;
         this.expr = expr;
      }

      public int components() {
         String var1 = this.type;
         switch (var1) {
            case "vec2":
               return 2;
            case "vec3":
               return 3;
            case "vec4":
               return 4;
            default:
               return 1;
         }
      }
   }

   private static final class Vec implements CustomUniforms.Node {
      final CustomUniforms.Node[] parts;

      Vec(CustomUniforms.Node[] parts) {
         this.parts = parts;
      }

      @Override
      public double eval(CustomUniforms.Ctx c) {
         return this.parts.length > 0 ? this.parts[0].eval(c) : 0.0;
      }
   }
}
