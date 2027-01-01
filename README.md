# Aetheris Client 0.5.12: reconstructed sources

Java code **decompiled** (with Vineflower) from `Aetheris-Setup-0.5.12.exe`
(SHA-256 `29e815abfba121651b1f4b184b5020390a889359771e492fa7fe57265a4b7007`), then fixed so that it compiles.
This is not the authors' repository. Original license: MIT (`LICENSE`), "Aetheris contributors".

The rebuilt jars have not been tested in game yet.

## Building

All you need is JDK 22 or newer (tested with 25), no Gradle:

    java Build.java            # both versions
    java Build.java 1.8.9      # only one

The jars are written to `build/`. Minecraft, its libraries, Fabric and the Ornithe mappings are downloaded
from their official servers into `.cache/`, with SHA-1 checks. The game itself is not in this repository.

The capes in `assets/aetheris/capes/` belong to Mojang/Microsoft and are not covered by the MIT license
(see their `NOTICE.txt`).

## Contents

- `mc1.8.9/`, `mc1.7.10/`: sources and resources of each version
- `buildtools/TweakJar.java`: applies `aetheris.classtweaker` to Minecraft for compiling
- `buildtools/CompareClasses.java`: compares the rebuilt bytecode with the original

The names `C_...`, `m_...` and `f_...` are Ornithe's "intermediary" names for Minecraft's classes, methods and fields.

## Still binary (no source)

- `natives/windows-x64/aetheris_arc.dll`: DirectX 11/12 rendering
- `natives/windows-x64/aetheris_glsl.dll`: shader compilation
- `natives/windows-x64/aetheris_encode.exe`: video and sound encoding
- the `Aetheris.exe` launcher, the installer and the uninstaller (C++), which are not in this repository
