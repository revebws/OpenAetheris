package net.minecraft.item;

public enum EnumDyeColor {
   WHITE("white"),
   ORANGE("orange"),
   MAGENTA("magenta"),
   LIGHT_BLUE("light_blue"),
   YELLOW("yellow"),
   LIME("lime"),
   PINK("pink"),
   GRAY("gray"),
   SILVER("silver"),
   CYAN("cyan"),
   PURPLE("purple"),
   BLUE("blue"),
   BROWN("brown"),
   GREEN("green"),
   RED("red"),
   BLACK("black");

   private final String name;

   private EnumDyeColor(String name) {
      this.name = name;
   }

   public int getMetadata() {
      return this.ordinal();
   }

   public String getName() {
      return this.name;
   }

   @Override
   public String toString() {
      return this.name;
   }
}
