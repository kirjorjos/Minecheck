//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
package net.minecheck.platform.yarn;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
//? if 1.14.4 || 1.15.2 {
import com.google.gson.JsonElement;
//?}
//? if 1.16.4 || 1.16.5 {
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.chunk.FlatChunkGeneratorConfig;
import net.minecraft.world.gen.chunk.FlatChunkGeneratorLayer;
import net.minecraft.world.gen.chunk.StructuresConfig;
//?}
//? if 1.18.1 {
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.chunk.FlatChunkGeneratorConfig;
import net.minecraft.world.gen.chunk.FlatChunkGeneratorLayer;
//?}
//? if 1.18.2 || 1.19 || 1.19.2 {
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.structure.StructureSet;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.chunk.FlatChunkGeneratorConfig;
import net.minecraft.world.gen.chunk.FlatChunkGeneratorLayer;
//?}
//? if 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryEntryLookup;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.structure.StructureSet;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.chunk.FlatChunkGeneratorConfig;
import net.minecraft.world.gen.chunk.FlatChunkGeneratorLayer;
import net.minecraft.world.gen.feature.PlacedFeature;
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
 * <p>1.15 has no dimension set to build a generator into: the world is created from a {@code
 * LevelInfo} whose generator type selects flat generation and whose generator options are this
 * JSON, so this class hands the declaration over as it stands.
 */
  /** The declaration, validated, ready for {@code LevelInfo#setGeneratorOptions}. */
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

  static FlatChunkGeneratorConfig config(Registry<Biome> biomes) {
    Declaration declared = declaration();
    List<FlatChunkGeneratorLayer> layers = new ArrayList<>();
    for (Layer layer : declared.layers) {
      Block block = Registry.BLOCK.get(new Identifier(layer.block));
      layers.add(new FlatChunkGeneratorLayer(layer.height, block));
    }
    Biome biome = biomes.get(new Identifier(declared.biome));
    return new FlatChunkGeneratorConfig(
        biomes,
        new StructuresConfig(Optional.empty(), java.util.Map.of()),
        layers,
        false,
        false,
        Optional.empty());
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

  static FlatChunkGeneratorConfig config(Registry<Biome> biomes) {
    Declaration declared = declaration();
    List<FlatChunkGeneratorLayer> layers = new ArrayList<>();
    for (Layer layer : declared.layers) {
      Block block = Registry.BLOCK.get(new Identifier(layer.block));
      layers.add(new FlatChunkGeneratorLayer(layer.height, block));
    }
    FlatChunkGeneratorConfig base = FlatChunkGeneratorConfig.getDefaultConfig(biomes);
    FlatChunkGeneratorConfig config = base.withLayers(layers, base.getStructuresConfig());
    Biome biome = biomes.get(new Identifier(declared.biome));
    if (biome != null) {
      config.setBiome(() -> biome);
    }
    return config;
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

  static FlatChunkGeneratorConfig config(
      Registry<Biome> biomes, Registry<StructureSet> structureSets) {
    Declaration declared = declaration();
    List<FlatChunkGeneratorLayer> layers = new ArrayList<>();
    for (Layer layer : declared.layers) {
      Block block = Registry.BLOCK.get(new Identifier(layer.block));
      layers.add(new FlatChunkGeneratorLayer(layer.height, block));
    }
    FlatChunkGeneratorConfig base =
        FlatChunkGeneratorConfig.getDefaultConfig(biomes, structureSets);
    FlatChunkGeneratorConfig config = base.withLayers(layers, Optional.empty());
    biomes
        .getEntry(RegistryKey.of(Registry.BIOME_KEY, new Identifier(declared.biome)))
        .ifPresent(config::setBiome);
    return config;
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

  static FlatChunkGeneratorConfig config(
      RegistryEntryLookup<Biome> biomes,
      RegistryEntryLookup<StructureSet> structureSets,
      RegistryEntryLookup<PlacedFeature> placedFeatures) {
    Declaration declared = declaration();
    List<FlatChunkGeneratorLayer> layers = new ArrayList<>();
    for (Layer layer : declared.layers) {
      Block block = Registries.BLOCK.get(new Identifier(layer.block));
      layers.add(new FlatChunkGeneratorLayer(layer.height, block));
    }
    FlatChunkGeneratorConfig base =
        FlatChunkGeneratorConfig.getDefaultConfig(biomes, structureSets, placedFeatures);
    RegistryEntry<Biome> biome =
        biomes
            .getOptional(RegistryKey.of(RegistryKeys.BIOME, new Identifier(declared.biome)))
            .<RegistryEntry<Biome>>map(entry -> entry)
            .orElseGet(base::getBiome);
    return base.with(layers, Optional.empty(), biome);
  }
}
//?}
//? if 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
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

  static FlatChunkGeneratorConfig config(
      RegistryEntryLookup<Biome> biomes,
      RegistryEntryLookup<StructureSet> structureSets,
      RegistryEntryLookup<PlacedFeature> placedFeatures) {
    Declaration declared = declaration();
    List<FlatChunkGeneratorLayer> layers = new ArrayList<>();
    for (Layer layer : declared.layers) {
      Block block = Registries.BLOCK.get(Identifier.tryParse(layer.block));
      layers.add(new FlatChunkGeneratorLayer(layer.height, block));
    }
    FlatChunkGeneratorConfig base =
        FlatChunkGeneratorConfig.getDefaultConfig(biomes, structureSets, placedFeatures);
    RegistryEntry<Biome> biome =
        biomes
            .getOptional(RegistryKey.of(RegistryKeys.BIOME, Identifier.tryParse(declared.biome)))
            .<RegistryEntry<Biome>>map(entry -> entry)
            .orElseGet(base::getBiome);
    return base.with(layers, Optional.empty(), biome);
  }
}
//?}
//?}
