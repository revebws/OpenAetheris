package dev.aetheris.mc189.perf;

import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.perf.matrix.MatrixMirror;

public final class GlMatrixSteps {
   private GlMatrixSteps() {
   }

   public static boolean pushMatrix() {
      if (GlDirect.AB && GlDirect.abOld) {
         return false;
      } else {
         EntityCapture c;
         if (GlDirect.ARC && (c = EntityCapture.recording()) != null) {
            c.push();
            return true;
         } else {
            if (GlDirect.MATRICES) {
               unmodelled();
            }

            if (GlDirect.FRAME && ArcFrame.replaced) {
               if (EntityCapture.MAIN.capturing) {
                  EntityCapture.MAIN.push();
               }

               return true;
            } else {
               return false;
            }
         }
      }
   }

   public static boolean popMatrix() {
      if (GlDirect.AB && GlDirect.abOld) {
         return false;
      } else {
         EntityCapture c;
         if (GlDirect.ARC && (c = EntityCapture.recording()) != null) {
            c.pop();
            return true;
         } else {
            if (GlDirect.MATRICES) {
               unmodelled();
            }

            if (GlDirect.FRAME && ArcFrame.replaced) {
               if (EntityCapture.MAIN.capturing) {
                  EntityCapture.MAIN.pop();
               }

               return true;
            } else {
               return false;
            }
         }
      }
   }

   public static boolean translate(float x, float y, float z) {
      if (GlDirect.AB && GlDirect.abOld) {
         return false;
      } else {
         EntityCapture c;
         if (GlDirect.ARC && (c = EntityCapture.recording()) != null) {
            c.translate(x, y, z);
            return true;
         } else {
            if (GlDirect.MATRICES) {
               if (MatrixMirror.recording) {
                  MatrixMirror.translate(x, y, z);
               } else {
                  MatrixMirror.valid = false;
               }
            }

            return false;
         }
      }
   }

   public static boolean translate(double x, double y, double z) {
      if (GlDirect.AB && GlDirect.abOld) {
         return false;
      } else {
         EntityCapture c;
         if (GlDirect.ARC && (c = EntityCapture.recording()) != null) {
            c.translate(x, y, z);
            return true;
         } else {
            if (GlDirect.MATRICES) {
               if (MatrixMirror.recording) {
                  MatrixMirror.translate(x, y, z);
               } else {
                  MatrixMirror.valid = false;
               }
            }

            return false;
         }
      }
   }

   public static boolean scale(float x, float y, float z) {
      if (GlDirect.AB && GlDirect.abOld) {
         return false;
      } else {
         EntityCapture c;
         if (GlDirect.ARC && (c = EntityCapture.recording()) != null) {
            c.scale(x, y, z);
            return true;
         } else {
            if (GlDirect.MATRICES) {
               if (MatrixMirror.recording) {
                  MatrixMirror.scale(x, y, z);
               } else {
                  MatrixMirror.valid = false;
               }
            }

            return false;
         }
      }
   }

   public static boolean scale(double x, double y, double z) {
      if (GlDirect.AB && GlDirect.abOld) {
         return false;
      } else {
         EntityCapture c;
         if (GlDirect.ARC && (c = EntityCapture.recording()) != null) {
            c.scale(x, y, z);
            return true;
         } else {
            if (GlDirect.MATRICES) {
               if (MatrixMirror.recording) {
                  MatrixMirror.scale(x, y, z);
               } else {
                  MatrixMirror.valid = false;
               }
            }

            return false;
         }
      }
   }

   public static boolean rotate(float angle, float x, float y, float z) {
      if (GlDirect.AB && GlDirect.abOld) {
         return false;
      } else {
         EntityCapture c;
         if (GlDirect.ARC && (c = EntityCapture.recording()) != null) {
            c.rotate(angle, x, y, z);
            return true;
         } else {
            if (GlDirect.MATRICES) {
               if (MatrixMirror.recording) {
                  MatrixMirror.rotate(angle, x, y, z);
               } else {
                  MatrixMirror.valid = false;
               }
            }

            return false;
         }
      }
   }

   public static boolean matrixMode(int mode) {
      if (GlDirect.AB && GlDirect.abOld) {
         return false;
      } else {
         EntityCapture c;
         if (GlDirect.ARC && (c = EntityCapture.recording()) != null) {
            c.matrixMode(mode);
            return true;
         } else {
            if (GlDirect.MATRICES) {
               if (MatrixMirror.recording) {
                  MatrixMirror.matrixMode(mode);
               } else {
                  MatrixMirror.valid = false;
               }
            }

            return false;
         }
      }
   }

   public static boolean loadIdentity() {
      if (GlDirect.AB && GlDirect.abOld) {
         return false;
      } else {
         EntityCapture c;
         if (GlDirect.ARC && (c = EntityCapture.recording()) != null) {
            c.loadIdentity();
            return true;
         } else {
            if (GlDirect.MATRICES) {
               if (MatrixMirror.recording) {
                  MatrixMirror.loadIdentity();
               } else {
                  MatrixMirror.valid = false;
               }
            }

            return false;
         }
      }
   }

   public static void unmodelled() {
      if (MatrixMirror.recording) {
         MatrixMirror.abort();
      } else {
         MatrixMirror.valid = false;
      }
   }
}
