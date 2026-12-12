package net.minecheck.loader.neoforge;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureSet;
//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
import net.minecraft.resources.ResourceLocation;
//?}
//? if 1.21.11 || 26.1.2 || 26.2 || 26.3 {
import net.minecraft.resources.Identifier;
//?}
/**
 * The flat world every Minecheck suite runs in, built from the declaration the harness also hands
 * the dedicated server.
 *
 * <p>{@code tests/flat-world.json} is the one description of the world's layers and biome: it is
 * bundled into this mod, parsed here for the client worlds a script creates, and written verbatim
 * into the server's {@code generator-settings}. Both sides therefore build the same surface, so the
 * fixed coordinates and surface heights the fixtures assume cannot drift from the world they run
 * in.
 */
final class FlatWorldSettings {

  private static final String RESOURCE = "/flat-world.json";

  private FlatWorldSettings() {}

  /**
   * One block layer and how many blocks thick it is, counted up from the bottom of the world.
   *
   * <p>Plain fields rather than a record: the Gson bundled with this Minecraft version predates
   * record support and fails to bind their final fields.
   */
  private static final class Layer {
    private String block;
    private int height;
  }

  /** The declaration as written in {@code tests/flat-world.json}. */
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

  /** The declared world, laid over the preset this version would build so nothing else shifts. */
  static FlatLevelGeneratorSettings settings(
      HolderGetter<Biome> biomes,
      HolderGetter<StructureSet> structureSets,
      HolderGetter<PlacedFeature> placedFeatures) {
    Declaration declared = declaration();
    List<FlatLayerInfo> layers = new ArrayList<>();
    for (Layer layer : declared.layers) {
//? if 1.20.1 || 1.20.4 {
      Block block = BuiltInRegistries.BLOCK.get(new ResourceLocation(layer.block));
//?}
//? if 1.21 || 1.21.1 {
      Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(layer.block));
//?}
//? if 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
      Block block =
          BuiltInRegistries.BLOCK
              .get(ResourceLocation.parse(layer.block))
              .map(Holder.Reference::value)
              .orElse(null);
//?}
//? if 1.21.11 || 26.1.2 || 26.2 || 26.3 {
      Block block =
          BuiltInRegistries.BLOCK
              .get(Identifier.parse(layer.block))
              .map(Holder.Reference::value)
              .orElse(null);
//?}
      layers.add(new FlatLayerInfo(layer.height, block));
    }
    FlatLevelGeneratorSettings base =
        FlatLevelGeneratorSettings.getDefault(biomes, structureSets, placedFeatures);
    // A registry-backed holder, not Holder.direct: a direct holder is not a registry element, and
    // the game refuses to write a level whose flat settings name one.
    Holder<Biome> biome =
        biomes
//? if 1.20.1 || 1.20.4 {
            .get(ResourceKey.create(Registries.BIOME, new ResourceLocation(declared.biome)))
//?}
//? if 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
            .get(ResourceKey.create(Registries.BIOME, ResourceLocation.parse(declared.biome)))
//?}
//? if 1.21.11 || 26.1.2 || 26.2 || 26.3 {
            .get(ResourceKey.create(Registries.BIOME, Identifier.parse(declared.biome)))
//?}
            .<Holder<Biome>>map(holder -> holder)
            .orElseGet(base::getBiome);
    // No structure overrides: the declaration describes bare ground, and the suites place the
    // structures they assert on themselves.
    return base.withBiomeAndLayers(layers, Optional.empty(), biome);
  }
}
