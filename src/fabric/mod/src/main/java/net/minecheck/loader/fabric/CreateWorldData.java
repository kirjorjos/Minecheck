//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.loader.fabric;

import java.util.ArrayList;
import java.util.List;
import net.minecheck.platform.api.CreateWorldOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.WorldDataConfiguration;

final class CreateWorldData {
  private CreateWorldData() {}

  static DataPackConfig packs(CreateWorldOptions options) {
    if (options.datapacks().isEmpty() && options.disabledDatapacks().isEmpty()) {
      return DataPackConfig.DEFAULT;
    }
    List<String> enabled = new ArrayList<>(DataPackConfig.DEFAULT.getEnabled());
    List<String> disabled = new ArrayList<>(DataPackConfig.DEFAULT.getDisabled());
    for (String id : options.datapacks()) {
      if (!enabled.contains(id)) {
        enabled.add(id);
      }
      disabled.remove(id);
    }
    for (String id : options.disabledDatapacks()) {
      enabled.remove(id);
      if (!disabled.contains(id)) {
        disabled.add(id);
      }
    }
    return new DataPackConfig(enabled, disabled);
  }

  static WorldDataConfiguration configuration(CreateWorldOptions options) {
    WorldDataConfiguration configuration = WorldDataConfiguration.DEFAULT;
    if (!options.datapacks().isEmpty() || !options.disabledDatapacks().isEmpty()) {
      configuration =
          new WorldDataConfiguration(packs(options), configuration.enabledFeatures());
    }
    if (!options.features().isEmpty()) {
      List<Identifier> ids = new ArrayList<>();
      for (String id : options.features()) {
        Identifier parsed = Identifier.tryParse(id);
        if (parsed == null) {
          throw new IllegalArgumentException("createWorld: invalid feature flag id '" + id + "'");
        }
        ids.add(parsed);
      }
      configuration = configuration.expandFeatures(FeatureFlags.REGISTRY.fromNames(ids));
    }
    return configuration;
  }
}
//?}
