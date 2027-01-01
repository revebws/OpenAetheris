package dev.aetheris.hud;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

public final class OverlayLayout {
   private final List<OverlayLayout.Part> parts = new ArrayList<>();
   private Runnable changeListener = () -> {};
   private int revision;

   public OverlayLayout.Part add(String id) {
      return this.add(id, true);
   }

   public OverlayLayout.Part add(String id, boolean sized) {
      OverlayLayout.Part p = new OverlayLayout.Part(id, sized);
      this.parts.add(p);
      return p;
   }

   public void setChangeListener(Runnable listener) {
      this.changeListener = listener == null ? () -> {} : listener;
   }

   public int revision() {
      return this.revision;
   }

   public void changed() {
      this.changeListener.run();
   }

   public void reset() {
      this.revision++;

      for (OverlayLayout.Part p : this.parts) {
         p.moved = false;
      }

      this.changed();
   }

   public JsonObject save() {
      JsonObject out = new JsonObject();

      for (OverlayLayout.Part p : this.parts) {
         if (p.moved) {
            JsonObject o = new JsonObject();
            p.element.save(o);
            if (!p.sized) {
               o.remove("scale");
            }

            out.add(p.id, o);
         }
      }

      return out;
   }

   public void load(JsonElement stored) {
      if (stored != null && stored.isJsonObject()) {
         this.revision++;

         for (OverlayLayout.Part p : this.parts) {
            JsonElement o = stored.getAsJsonObject().get(p.id);
            p.moved = o != null && o.isJsonObject();
            if (p.moved) {
               p.element.reset();
               p.element.load(o.getAsJsonObject());
            }
         }
      }
   }

   public static final class Part {
      private final String id;
      private final HudElement element = new HudElement(Anchor.TOP_LEFT, 0.0F, 0.0F);
      private final boolean sized;
      private boolean moved;

      private Part(String id, boolean sized) {
         this.id = id;
         this.sized = sized;
      }

      public HudElement getElement() {
         return this.element;
      }

      public boolean isMoved() {
         return this.moved;
      }

      public void setMoved(boolean value) {
         this.moved = value;
      }
   }
}
