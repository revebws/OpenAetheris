package dev.aetheris.render;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record DisplayInfo(String vendor, String adapter, String version) {
   private static final Pattern DX = Pattern.compile("^D3D1[12] FL (\\d+_\\d+) on ([^|]+)");
   private static final Pattern VK = Pattern.compile("^Vulkan (\\d+\\.\\d+) on (.+?) \\(driver .+?\\) \\| swapchain \\d+x\\d+ x(\\d+) \\(min \\d+\\) (\\S+) ");

   public static DisplayInfo resolve(String description, boolean vulkan, String glVendor, String glRenderer) {
      Matcher match = (vulkan ? VK : DX).matcher(description);
      String backend = vulkan ? "Vulkan" : (description.startsWith("D3D12") ? "DirectX 12" : "DirectX 11");
      if (!match.find()) {
         return new DisplayInfo(backend, "Unknown adapter", backend);
      } else {
         String level = match.group(1).replace('_', '.');
         String gpu = match.group(2).trim();
         String version = vulkan ? "Vulkan " + level + " | " + match.group(4) + " x" + match.group(3) : backend + " FL " + level;
         boolean same = glRenderer != null
            && !gpu.isEmpty()
            && (glRenderer.equalsIgnoreCase(gpu) || glRenderer.regionMatches(true, 0, gpu + "/", 0, gpu.length() + 1));
         return new DisplayInfo(same && glVendor != null && !glVendor.isBlank() ? glVendor : backend, same ? glRenderer : gpu, version);
      }
   }
}
