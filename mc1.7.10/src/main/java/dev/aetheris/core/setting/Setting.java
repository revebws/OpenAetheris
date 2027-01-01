package dev.aetheris.core.setting;

import com.google.gson.JsonElement;
import java.util.Arrays;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public abstract class Setting<S extends Setting<S>> {
   private static final Runnable[] NO_OBSERVERS = new Runnable[0];
   private final String id;
   private final String name;
   private String description = "";
   private Supplier<String> live;
   private Runnable changeListener;
   private Runnable[] observers = NO_OBSERVERS;
   private BooleanSupplier visibility;
   private BooleanSupplier usability;
   private String section = "";

   protected Setting(String id, String name) {
      this.id = id;
      this.name = name;
   }

   public final String getId() {
      return this.id;
   }

   public final String getName() {
      return this.name;
   }

   public final String getDescription() {
      return this.live == null ? this.description : this.live.get();
   }

   public final S describe(String text) {
      this.description = text;
      return (S)this;
   }

   public final S describe(Supplier<String> text) {
      this.live = text;
      return (S)this;
   }

   public final S visibleWhen(BooleanSupplier supplier) {
      this.visibility = supplier;
      return (S)this;
   }

   public final S usableWhen(BooleanSupplier supplier) {
      this.usability = supplier;
      return (S)this;
   }

   public final boolean isUsable() {
      return this.usability == null || this.usability.getAsBoolean();
   }

   public final S section(String name) {
      this.section = name == null ? "" : name;
      return (S)this;
   }

   public final String getSection() {
      return this.section;
   }

   public final boolean isVisible() {
      return this.visibility == null || this.visibility.getAsBoolean();
   }

   public final void setChangeListener(Runnable listener) {
      this.changeListener = listener;
   }

   public final S observe(Runnable observer) {
      Runnable[] next = Arrays.copyOf(this.observers, this.observers.length + 1);
      next[this.observers.length] = observer;
      this.observers = next;
      return (S)this;
   }

   protected final void fireChanged() {
      if (this.changeListener != null) {
         this.changeListener.run();
      }

      Runnable[] obs = this.observers;

      for (int i = 0; i < obs.length; i++) {
         obs[i].run();
      }
   }

   public abstract JsonElement toJson();

   public final void apply(JsonElement element) {
      JsonElement before = this.toJson();
      this.load(element);
      if (!before.equals(this.toJson())) {
         this.fireChanged();
      }
   }

   public abstract void load(JsonElement var1);

   public abstract void reset();

   public abstract boolean isDefault();
}
