package dev.aetheris.system;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;

public final class LwjglShape {
   public static final String GL11 = "org/lwjgl/opengl/GL11.class";
   private static final int LONGEST_NAME = 40;

   private LwjglShape() {
   }

   public static String reason(String mod, byte[] gl11) {
      if (mod != null) {
         return "the mod " + mod + " brings its own LWJGL";
      } else if (gl11 == null) {
         return "LWJGL could not be read";
      } else {
         return isLwjgl2(gl11) ? null : "this LWJGL is not version 2";
      }
   }

   static boolean isLwjgl2(byte[] gl11) {
      boolean entry = false;
      boolean address = false;

      try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(gl11))) {
         in.skipNBytes(8L);
         String[] texts = texts(in);
         in.skipNBytes(6L);
         in.skipNBytes(2L * in.readUnsignedShort());

         for (int n = in.readUnsignedShort(); n > 0; n--) {
            in.skipNBytes(6L);
            skipAttributes(in);
         }

         for (int n = in.readUnsignedShort(); n > 0; n--) {
            boolean isNative = (in.readUnsignedShort() & 256) != 0;
            String method = texts[in.readUnsignedShort()] + texts[in.readUnsignedShort()];
            skipAttributes(in);
            entry |= !isNative && method.equals("glAlphaFunc(IF)V");
            address |= isNative && method.equals("nglAlphaFunc(IFJ)V");
         }
      } catch (RuntimeException | IOException var10) {
         return false;
      }

      return entry && address;
   }

   private static String[] texts(DataInputStream in) throws IOException {
      String[] texts = new String[in.readUnsignedShort()];

      for (int i = 1; i < texts.length; i++) {
         int tag = in.readUnsignedByte();
         switch (tag) {
            case 1:
               texts[i] = in.readUTF();
               break;
            case 2:
            case 13:
            case 14:
            default:
               throw new IOException("constant " + tag);
            case 3:
            case 4:
            case 9:
            case 10:
            case 11:
            case 12:
            case 17:
            case 18:
               in.skipNBytes(4L);
               break;
            case 5:
            case 6:
               in.skipNBytes(8L);
               i++;
               break;
            case 7:
            case 8:
            case 16:
            case 19:
            case 20:
               in.skipNBytes(2L);
               break;
            case 15:
               in.skipNBytes(3L);
         }
      }

      return texts;
   }

   private static void skipAttributes(DataInputStream in) throws IOException {
      for (int n = in.readUnsignedShort(); n > 0; n--) {
         in.skipNBytes(2L);
         in.skipNBytes(in.readInt() & 4294967295L);
      }
   }

   public static String shown(String name, String id) {
      String s = name == null ? "" : name.replaceAll("\\p{C}+", " ").trim();
      if (s.isEmpty()) {
         s = id;
      }

      return s.length() <= 40 ? s : s.substring(0, 40);
   }
}
