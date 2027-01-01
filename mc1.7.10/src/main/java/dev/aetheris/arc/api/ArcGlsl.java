package dev.aetheris.arc.api;

public interface ArcGlsl {
   String FACTORY_CLASS = "dev.aetheris.arc.ArcGlslFactory";
   int KIND_GBUFFERS = 0;
   int KIND_SHADOW = 1;
   int KIND_COMPOSITE = 2;
   int FLAG_NO_D3D = 2;
   int FLAG_DEBUG = 4;
   int FLAG_TERRAIN = 8;
   int FLAG_VERTEX_ONLY = 16;
   int FLAG_SEPARATE_AO = 32;
   int FLAG_FLAT = 64;
   int OK = 0;
   int EMPTY = 1;
   long STACK_BYTES = 67108864L;

   ArcGlsl.Result compile(ArcGlsl.Program var1);

   String describe();

   default String identity() {
      return this.describe();
   }

   public static final class Program {
      public final String name;
      public final String vertex;
      public final String geometry;
      public final String fragment;
      public final int kind;
      public final int flags;

      public Program(String name, String vertex, String geometry, String fragment, int kind, int flags) {
         this.name = name;
         this.vertex = vertex;
         this.geometry = geometry;
         this.fragment = fragment;
         this.kind = kind;
         this.flags = flags;
      }
   }

   public static final class Result {
      public final int status;
      public final String log;
      public final String info;
      public final byte[] vertex;
      public final byte[] geometry;
      public final byte[] fragment;
      public final byte[] lineGeometry;

      public Result(int status, String log, String info, byte[] vertex, byte[] geometry, byte[] fragment) {
         this(status, log, info, vertex, geometry, fragment, null);
      }

      public Result(int status, String log, String info, byte[] vertex, byte[] geometry, byte[] fragment, byte[] lineGeometry) {
         this.status = status;
         this.log = log;
         this.info = info;
         this.vertex = vertex;
         this.geometry = geometry;
         this.fragment = fragment;
         this.lineGeometry = lineGeometry;
      }

      public boolean ok() {
         return this.status == 0;
      }
   }
}
