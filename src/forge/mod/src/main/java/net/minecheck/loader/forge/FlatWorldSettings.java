package net.minecheck.loader.forge;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 || 1.14.4 || 1.15.2 {
import com.google.gson.JsonElement;
//?}
//? if 1.16.4 || 1.16.5 {
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.StructureSettings;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
//?}
//? if 1.18.1 {
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
//?}
//? if 1.18.2 || 1.19 || 1.19.2 {
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.structure.StructureSet;
//?}
//? if 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureSet;
//?}
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureSet;
//?}
/**
 * The flat world every Minecheck suite runs in, taken from the declaration the harness also hands
 * the dedicated server.
 *
 * <p>{@code tests/flat-world.json} is the one description of the world's layers and biome: it is
 * bundled into this mod, handed to level creation for the worlds a script creates, and written
 * verbatim into the server's {@code generator-settings}. Both sides therefore build the same
 * surface, so the fixed coordinates and surface heights the fixtures assume cannot drift from the
 * world they run in.
 *
 * <p>1.7.10's {@code WorldSettings} takes the flat generator's settings as the option string, so
 * this line hands the declaration over as text rather than as a parsed element.
 */
  /** The declaration, validated, ready for {@code WorldSettings}' generator options. */
//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 {
final class FlatWorldSettings {

  private static final String RESOURCE = "/flat-world.json";

  private FlatWorldSettings() {}

  static String declaration() {
    try (InputStream in = FlatWorldSettings.class.getResourceAsStream(RESOURCE)) {
      if (in == null) {
        throw new IllegalStateException(RESOURCE + " is missing from the mod's resources");
      }
      JsonElement declared =
          new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), JsonElement.class);
      if (declared == null || !declared.isJsonObject()) {
        throw new IllegalStateException(RESOURCE + " is not a JSON object");
      }
      JsonElement layers = declared.getAsJsonObject().get("layers");
      if (layers == null || !layers.isJsonArray() || layers.getAsJsonArray().size() == 0) {
        throw new IllegalStateException(RESOURCE + " declares no layers");
      }
      return declared.toString();
    } catch (IOException e) {
      throw new UncheckedIOException("could not read " + RESOURCE, e);
    }
  }
}
//?}
//? if 1.12 || 1.12.2 {
final class FlatWorldSettings {

  private static final String RESOURCE = "/flat-world.json";

  private FlatWorldSettings() {}

  static String declaration() {
    try (InputStream in = FlatWorldSettings.class.getResourceAsStream(RESOURCE)) {
      if (in == null) {
        throw new IllegalStateException(RESOURCE + " is missing from the mod's resources");
      }
      JsonElement declared =
          new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), JsonElement.class);
      if (declared == null || !declared.isJsonObject()) {
        throw new IllegalStateException(RESOURCE + " is not a JSON object");
      }
      JsonElement layers = declared.getAsJsonObject().get("layers");
      if (layers == null || !layers.isJsonArray() || layers.getAsJsonArray().size() == 0) {
        throw new IllegalStateException(RESOURCE + " declares no layers");
      }
      return declared.toString();
    } catch (IOException e) {
      throw new UncheckedIOException("could not read " + RESOURCE, e);
    }
  }
}
//?}
//? if 1.14.4 || 1.15.2 {
final class FlatWorldSettings {

  private static final String RESOURCE = "/flat-world.json";

  private FlatWorldSettings() {}

  static JsonElement declaration() {
    try (InputStream in = FlatWorldSettings.class.getResourceAsStream(RESOURCE)) {
      if (in == null) {
        throw new IllegalStateException(RESOURCE + " is missing from the mod's resources");
      }
      JsonElement declared =
          new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), JsonElement.class);
      if (declared == null || !declared.isJsonObject()) {
        throw new IllegalStateException(RESOURCE + " is not a JSON object");
      }
      JsonElement layers = declared.getAsJsonObject().get("layers");
      if (layers == null || !layers.isJsonArray() || layers.getAsJsonArray().size() == 0) {
        throw new IllegalStateException(RESOURCE + " declares no layers");
      }
      return declared;
    } catch (IOException e) {
      throw new UncheckedIOException("could not read " + RESOURCE, e);
    }
  }
}
//?}
//? if 1.16.4 || 1.16.5 {
final class FlatWorldSettings {

  private static final String RESOURCE = "/flat-world.json";

  private FlatWorldSettings() {}

  private static final class Layer {
    private String block;
    private int height;
  }

  private static final class Declaration {
    private List<Layer> layers;
    private String biome;
  }

  private static Declaration declaration() {
    try (InputStream in = FlatWorldSettings.class.getResourceAsStream(RESOURCE)) {
      if (in == null) {
        throw new IllegalStateException(RESOURCE + " is missing from the mod's resources");
      }
      Declaration declared =
          new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), Declaration.class);
      if (declared == null || declared.layers == null || declared.layers.isEmpty()) {
        throw new IllegalStateException(RESOURCE + " declares no layers");
      }
      return declared;
    } catch (IOException e) {
      throw new UncheckedIOException("could not read " + RESOURCE, e);
    }
  }

  static FlatLevelGeneratorSettings settings(Registry<Biome> biomes) {
    Declaration declared = declaration();
    List<FlatLayerInfo> layers = new ArrayList<>();
    for (Layer layer : declared.layers) {
      Block block = Registry.BLOCK.get(new ResourceLocation(layer.block));
      layers.add(new FlatLayerInfo(layer.height, block));
    }
    StructureSettings structures = new StructureSettings(Optional.empty(), java.util.Map.of());
    FlatLevelGeneratorSettings settings =
        new FlatLevelGeneratorSettings(structures, biomes).withLayers(layers, structures);
    Biome biome = biomes.get(new ResourceLocation(declared.biome));
    if (biome == null) {
      throw new IllegalStateException(RESOURCE + " names an unknown biome: " + declared.biome);
    }
    settings.setBiome(() -> biome);
    return settings;
  }
}
//?}
//? if 1.18.1 {
final class FlatWorldSettings {

  private static final String RESOURCE = "/flat-world.json";

  private FlatWorldSettings() {}

  private static final class Layer {
    private String block;
    private int height;
  }

  private static final class Declaration {
    private List<Layer> layers;
    private String biome;
  }

  private static Declaration declaration() {
    try (InputStream in = FlatWorldSettings.class.getResourceAsStream(RESOURCE)) {
      if (in == null) {
        throw new IllegalStateException(RESOURCE + " is missing from the mod's resources");
      }
      Declaration declared =
          new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), Declaration.class);
      if (declared == null || declared.layers == null || declared.layers.isEmpty()) {
        throw new IllegalStateException(RESOURCE + " declares no layers");
      }
      return declared;
    } catch (IOException e) {
      throw new UncheckedIOException("could not read " + RESOURCE, e);
    }
  }

  static FlatLevelGeneratorSettings settings(Registry<Biome> biomes) {
    Declaration declared = declaration();
    List<FlatLayerInfo> layers = new ArrayList<>();
    for (Layer layer : declared.layers) {
      Block block = Registry.BLOCK.get(new ResourceLocation(layer.block));
      layers.add(new FlatLayerInfo(layer.height, block));
    }
    FlatLevelGeneratorSettings base = FlatLevelGeneratorSettings.getDefault(biomes);
    FlatLevelGeneratorSettings settings = base.withLayers(layers, base.structureSettings());
    Biome biome = biomes.get(new ResourceLocation(declared.biome));
    if (biome != null) {
      settings.setBiome(() -> biome);
    }
    return settings;
  }
}
//?}
//? if 1.18.2 || 1.19 || 1.19.2 {
final class FlatWorldSettings {

  private static final String RESOURCE = "/flat-world.json";

  private FlatWorldSettings() {}

  private static final class Layer {
    private String block;
    private int height;
  }

  private static final class Declaration {
    private List<Layer> layers;
    private String biome;
  }

  private static Declaration declaration() {
    try (InputStream in = FlatWorldSettings.class.getResourceAsStream(RESOURCE)) {
      if (in == null) {
        throw new IllegalStateException(RESOURCE + " is missing from the mod's resources");
      }
      Declaration declared =
          new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), Declaration.class);
      if (declared == null || declared.layers == null || declared.layers.isEmpty()) {
        throw new IllegalStateException(RESOURCE + " declares no layers");
      }
      return declared;
    } catch (IOException e) {
      throw new UncheckedIOException("could not read " + RESOURCE, e);
    }
  }

  static FlatLevelGeneratorSettings settings(
      Registry<Biome> biomes, Registry<StructureSet> structureSets) {
    Declaration declared = declaration();
    List<FlatLayerInfo> layers = new ArrayList<>();
    for (Layer layer : declared.layers) {
      Block block = Registry.BLOCK.get(new ResourceLocation(layer.block));
      layers.add(new FlatLayerInfo(layer.height, block));
    }
    FlatLevelGeneratorSettings base = FlatLevelGeneratorSettings.getDefault(biomes, structureSets);
    FlatLevelGeneratorSettings settings = base.withLayers(layers, Optional.empty());
    biomes
        .getHolder(
            ResourceKey.create(Registry.BIOME_REGISTRY, new ResourceLocation(declared.biome)))
        .ifPresent(settings::setBiome);
    return settings;
  }
}
//?}
//? if 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 {
final class FlatWorldSettings {

  private static final String RESOURCE = "/flat-world.json";

  private FlatWorldSettings() {}

  private static final class Layer {
    private String block;
    private int height;
  }

  private static final class Declaration {
    private List<Layer> layers;
    private String biome;
  }

  private static Declaration declaration() {
    try (InputStream in = FlatWorldSettings.class.getResourceAsStream(RESOURCE)) {
      if (in == null) {
        throw new IllegalStateException(RESOURCE + " is missing from the mod's resources");
      }
      Declaration declared =
          new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), Declaration.class);
      if (declared == null || declared.layers == null || declared.layers.isEmpty()) {
        throw new IllegalStateException(RESOURCE + " declares no layers");
      }
      return declared;
    } catch (IOException e) {
      throw new UncheckedIOException("could not read " + RESOURCE, e);
    }
  }

  static FlatLevelGeneratorSettings settings(
      HolderGetter<Biome> biomes,
      HolderGetter<StructureSet> structureSets,
      HolderGetter<PlacedFeature> placedFeatures) {
    Declaration declared = declaration();
    List<FlatLayerInfo> layers = new ArrayList<>();
    for (Layer layer : declared.layers) {
      Block block = BuiltInRegistries.BLOCK.get(new ResourceLocation(layer.block));
      layers.add(new FlatLayerInfo(layer.height, block));
    }
    FlatLevelGeneratorSettings base =
        FlatLevelGeneratorSettings.getDefault(biomes, structureSets, placedFeatures);
    Holder<Biome> biome =
        biomes
            .get(ResourceKey.create(Registries.BIOME, new ResourceLocation(declared.biome)))
            .<Holder<Biome>>map(holder -> holder)
            .orElseGet(base::getBiome);
    return base.withBiomeAndLayers(layers, Optional.empty(), biome);
  }
}
//?}
//? if 1.21 || 1.21.1 {
final class FlatWorldSettings {

  private static final String RESOURCE = "/flat-world.json";

  private FlatWorldSettings() {}

  private static final class Layer {
    private String block;
    private int height;
  }

  private static final class Declaration {
    private List<Layer> layers;
    private String biome;
  }

  private static Declaration declaration() {
    try (InputStream in = FlatWorldSettings.class.getResourceAsStream(RESOURCE)) {
      if (in == null) {
        throw new IllegalStateException(RESOURCE + " is missing from the mod's resources");
      }
      Declaration declared =
          new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), Declaration.class);
      if (declared == null || declared.layers == null || declared.layers.isEmpty()) {
        throw new IllegalStateException(RESOURCE + " declares no layers");
      }
      return declared;
    } catch (IOException e) {
      throw new UncheckedIOException("could not read " + RESOURCE, e);
    }
  }

  static FlatLevelGeneratorSettings settings(
      HolderGetter<Biome> biomes,
      HolderGetter<StructureSet> structureSets,
      HolderGetter<PlacedFeature> placedFeatures) {
    Declaration declared = declaration();
    List<FlatLayerInfo> layers = new ArrayList<>();
    for (Layer layer : declared.layers) {
      Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(layer.block));
      layers.add(new FlatLayerInfo(layer.height, block));
    }
    FlatLevelGeneratorSettings base =
        FlatLevelGeneratorSettings.getDefault(biomes, structureSets, placedFeatures);
    Holder<Biome> biome =
        biomes
            .get(ResourceKey.create(Registries.BIOME, ResourceLocation.parse(declared.biome)))
            .<Holder<Biome>>map(holder -> holder)
            .orElseGet(base::getBiome);
    return base.withBiomeAndLayers(layers, Optional.empty(), biome);
  }
}
//?}
//? if 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
final class FlatWorldSettings {

  private static final String RESOURCE = "/flat-world.json";

  private FlatWorldSettings() {}

  private static final class Layer {
    private String block;
    private int height;
  }

  private static final class Declaration {
    private List<Layer> layers;
    private String biome;
  }

  private static Declaration declaration() {
    try (InputStream in = FlatWorldSettings.class.getResourceAsStream(RESOURCE)) {
      if (in == null) {
        throw new IllegalStateException(RESOURCE + " is missing from the mod's resources");
      }
      Declaration declared =
          new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), Declaration.class);
      if (declared == null || declared.layers == null || declared.layers.isEmpty()) {
        throw new IllegalStateException(RESOURCE + " declares no layers");
      }
      return declared;
    } catch (IOException e) {
      throw new UncheckedIOException("could not read " + RESOURCE, e);
    }
  }

  static FlatLevelGeneratorSettings settings(
      HolderGetter<Biome> biomes,
      HolderGetter<StructureSet> structureSets,
      HolderGetter<PlacedFeature> placedFeatures) {
    Declaration declared = declaration();
    List<FlatLayerInfo> layers = new ArrayList<>();
    for (Layer layer : declared.layers) {
      Block block =
          BuiltInRegistries.BLOCK
              .get(ResourceLocation.parse(layer.block))
              .map(Holder.Reference::value)
              .orElse(null);
      layers.add(new FlatLayerInfo(layer.height, block));
    }
    FlatLevelGeneratorSettings base =
        FlatLevelGeneratorSettings.getDefault(biomes, structureSets, placedFeatures);
    Holder<Biome> biome =
        biomes
            .get(ResourceKey.create(Registries.BIOME, ResourceLocation.parse(declared.biome)))
            .<Holder<Biome>>map(holder -> holder)
            .orElseGet(base::getBiome);
    return base.withBiomeAndLayers(layers, Optional.empty(), biome);
  }
}
//?}
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
final class FlatWorldSettings {

  private static final String RESOURCE = "/flat-world.json";

  private FlatWorldSettings() {}

  private static final class Layer {
    private String block;
    private int height;
  }

  private static final class Declaration {
    private List<Layer> layers;
    private String biome;
  }

  private static Declaration declaration() {
    try (InputStream in = FlatWorldSettings.class.getResourceAsStream(RESOURCE)) {
      if (in == null) {
        throw new IllegalStateException(RESOURCE + " is missing from the mod's resources");
      }
      Declaration declared =
          new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), Declaration.class);
      if (declared == null || declared.layers == null || declared.layers.isEmpty()) {
        throw new IllegalStateException(RESOURCE + " declares no layers");
      }
      return declared;
    } catch (IOException e) {
      throw new UncheckedIOException("could not read " + RESOURCE, e);
    }
  }

  static FlatLevelGeneratorSettings settings(
      HolderGetter<Biome> biomes,
      HolderGetter<StructureSet> structureSets,
      HolderGetter<PlacedFeature> placedFeatures) {
    Declaration declared = declaration();
    List<FlatLayerInfo> layers = new ArrayList<>();
    for (Layer layer : declared.layers) {
      Block block =
          BuiltInRegistries.BLOCK
              .get(Identifier.parse(layer.block))
              .map(Holder.Reference::value)
              .orElse(null);
      layers.add(new FlatLayerInfo(layer.height, block));
    }
    FlatLevelGeneratorSettings base =
        FlatLevelGeneratorSettings.getDefault(biomes, structureSets, placedFeatures);
    Holder<Biome> biome =
        biomes
            .get(ResourceKey.create(Registries.BIOME, Identifier.parse(declared.biome)))
            .<Holder<Biome>>map(holder -> holder)
            .orElseGet(base::getBiome);
    return base.withBiomeAndLayers(layers, Optional.empty(), biome);
  }
}
//?}
