import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;
import java.util.stream.*;
import java.util.zip.*;

/**
 * Builds the mod jars from source. Needs only a JDK 22 or newer:  java Build.java [1.8.9] [1.7.10]
 * Downloads Minecraft, its libraries, the Ornithe mappings and the Fabric loader from their official servers into .cache.
 */
public class Build {
   static final String LOADER = "0.20.1", REMAPPER = "0.11.1", VERSION = "0.5.12";
   static final HttpClient HTTP = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
   static final Path ROOT = Path.of("").toAbsolutePath(), BIN = Path.of(System.getProperty("java.home"), "bin");

   static byte[] get(String url) throws Exception {
      HttpResponse<byte[]> r = HTTP.send(HttpRequest.newBuilder(URI.create(url)).build(), HttpResponse.BodyHandlers.ofByteArray());
      if (r.statusCode() != 200) throw new IOException(r.statusCode() + " " + url);
      return r.body();
   }

   static String sha1(byte[] b) throws Exception {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(b));
   }

   static void fetch(String url, Path to, String sha1) throws Exception {
      if (Files.exists(to)) return;
      byte[] b = get(url);
      if (sha1 == null) sha1 = new String(get(url + ".sha1")).trim().split("\\s+")[0];
      if (!sha1(b).equals(sha1)) throw new IOException("checksum mismatch: " + url);
      Path part = to.resolveSibling(to.getFileName() + ".part");
      Files.write(part, b);
      Files.move(part, to, StandardCopyOption.REPLACE_EXISTING);
   }

   static void run(Path dir, Object... command) throws Exception {
      int code = new ProcessBuilder(Stream.of(command).map(String::valueOf).toList()).directory(dir.toFile()).inheritIO().start().waitFor();
      if (code != 0) throw new IOException("failed (" + code + "): " + command[0]);
   }

   static String maven(String base, String name) {
      String[] p = name.split(":");
      return base + p[0].replace('.', '/') + "/" + p[1] + "/" + p[2] + "/" + p[1] + "-" + p[2] + ".jar";
   }

   static void build(String mc) throws Exception {
      Path cache = ROOT.resolve(".cache").resolve(mc), libs = cache.resolve("libs"), src = ROOT.resolve("mc" + mc + "/src/main");
      Files.createDirectories(libs);
      String manifest = new String(get("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"));
      Matcher m = Pattern.compile("\"id\":\\s*\"" + Pattern.quote(mc) + "\"[^}]*?\"url\":\\s*\"([^\"]+)\"").matcher(manifest);
      if (!m.find()) throw new IOException("Minecraft " + mc + " is not in the version manifest");
      String json = new String(get(m.group(1)));
      Map<String, Callable<Void>> jobs = new LinkedHashMap<>();
      // every download entry of Mojang's version file: {"path"?, "sha1", "size", "url"}
      Matcher d = Pattern.compile("\\{[^{}]*\"sha1\":\\s*\"([0-9a-f]{40})\"[^{}]*\"url\":\\s*\"([^\"]+\\.jar)\"[^{}]*\\}").matcher(json);
      while (d.find()) {
         String sha = d.group(1), url = d.group(2);
         if (url.contains("-natives-") || url.endsWith("/server.jar")) continue;
         Path to = url.endsWith("/client.jar") ? cache.resolve("client.jar") : libs.resolve(url.substring(url.lastIndexOf('/') + 1));
         jobs.put(url, () -> { fetch(url, to, sha); return null; });
      }
      String profile = new String(get("https://meta.ornithemc.net/v3/versions/gen2/fabric-loader/" + mc + "/" + LOADER + "/profile/json"));
      Path mappings = cache.resolve("intermediary.jar"), remapper = cache.resolve("tiny-remapper.jar");
      Matcher l = Pattern.compile("\"name\":\\s*\"([^\"]+)\",\\s*\"url\":\\s*\"(https://maven\\.(?:fabricmc|ornithemc)\\.net/[^\"]*)\"").matcher(profile);
      while (l.find()) {
         String url = maven(l.group(2), l.group(1));
         Path to = l.group(1).contains(":calamus-intermediary") ? mappings : libs.resolve(url.substring(url.lastIndexOf('/') + 1));
         jobs.put(url, () -> { fetch(url, to, null); return null; });
      }
      String tool = "https://maven.fabricmc.net/net/fabricmc/tiny-remapper/" + REMAPPER + "/tiny-remapper-" + REMAPPER + "-fat.jar";
      jobs.put(tool, () -> { fetch(tool, remapper, null); return null; });
      System.out.println("[" + mc + "] " + jobs.size() + " dependencies");
      try (ExecutorService pool = Executors.newFixedThreadPool(8)) {
         for (Future<Void> f : pool.invokeAll(jobs.values())) f.get();
      }
      try (ZipFile z = new ZipFile(mappings.toFile())) {
         Files.write(cache.resolve("mappings.tiny"), z.getInputStream(z.getEntry("mappings/mappings.tiny")).readAllBytes());
      }
      try (ZipFile z = new ZipFile(libs.resolve("fabric-loader-" + LOADER + ".jar").toFile())) {
         for (ZipEntry e : Collections.list(z.entries()))
            if (e.getName().matches("META-INF/jars/[^/]+\\.jar")) Files.write(libs.resolve(e.getName().substring(14)), z.getInputStream(e).readAllBytes());
      }
      Path game = cache.resolve("minecraft-intermediary.jar");
      if (!Files.exists(game)) run(cache, BIN.resolve("java"), "-jar", remapper, "client.jar", game, "mappings.tiny", "official", "intermediary");
      Path tweaks = src.resolve("resources/aetheris.classtweaker");
      if (Files.exists(tweaks)) {
         Path tweaked = cache.resolve("minecraft-tweaked.jar");
         run(cache, BIN.resolve("java"), "-cp", "libs/*", ROOT.resolve("buildtools/TweakJar.java"), game, tweaked, tweaks);
         game = tweaked;
      }
      Path out = ROOT.resolve("build"), classes = Files.createTempDirectory(Files.createDirectories(out), "classes-" + mc + "-");
      Path list = cache.resolve("sources.txt");
      try (Stream<Path> s = Files.walk(src.resolve("java"))) {
         Files.write(list, s.filter(p -> p.toString().endsWith(".java")).map(p -> "\"" + p.toString().replace('\\', '/') + "\"").sorted().toList());
      }
      run(cache, BIN.resolve("javac"), "-J-Xmx2g", "-encoding", "UTF-8", "-proc:none", "-nowarn", "-source", "21", "-target", "21",
         "-cp", game + File.pathSeparator + "libs/*", "-d", classes, "@" + list);
      Path jar = out.resolve("aetheris-" + VERSION + "-mc" + mc + ".jar");
      int n = 0;
      try (ZipOutputStream z = new ZipOutputStream(Files.newOutputStream(jar))) {
         for (Path from : List.of(src.resolve("resources"), classes)) {
            List<Path> files;
            try (Stream<Path> s = Files.walk(from)) { files = s.filter(Files::isRegularFile).sorted().toList(); }
            for (Path f : files) {
               ZipEntry e = new ZipEntry(from.relativize(f).toString().replace('\\', '/'));
               e.setTime(315619200000L);
               z.putNextEntry(e);
               Files.copy(f, z);
               n++;
            }
         }
      }
      System.out.println("[" + mc + "] " + jar + " (" + n + " files, " + Files.size(jar) + " bytes)");
   }

   public static void main(String[] args) throws Exception {
      if (Runtime.version().feature() < 22) throw new IllegalStateException("JDK 22 or newer is needed (25 was tested)");
      for (String mc : args.length == 0 ? new String[]{"1.8.9", "1.7.10"} : args) build(mc);
   }
}
