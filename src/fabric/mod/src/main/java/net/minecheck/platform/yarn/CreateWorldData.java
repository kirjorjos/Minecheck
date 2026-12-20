//? if 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
package net.minecheck.platform.yarn;

import java.util.ArrayList;
import java.util.List;
import net.minecheck.platform.api.CreateWorldOptions;
import net.minecraft.resource.DataPackSettings;
//? if 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
import net.minecraft.resource.DataConfiguration;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.util.Identifier;
//?}

final class CreateWorldData {
  private CreateWorldData() {}

  static DataPackSettings packs(CreateWorldOptions options) {
    if (options.datapacks().isEmpty() && options.disabledDatapacks().isEmpty()) {
      return DataPackSettings.SAFE_MODE;
    }
    List<String> enabled = new ArrayList<>(DataPackSettings.SAFE_MODE.getEnabled());
    List<String> disabled = new ArrayList<>(DataPackSettings.SAFE_MODE.getDisabled());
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
    return new DataPackSettings(enabled, disabled);
  }

//? if 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  static DataConfiguration configuration(CreateWorldOptions options) {
    DataConfiguration configuration = DataConfiguration.SAFE_MODE;
    if (!options.datapacks().isEmpty() || !options.disabledDatapacks().isEmpty()) {
      configuration =
          new DataConfiguration(packs(options), configuration.enabledFeatures());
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
      configuration =
          configuration.withFeaturesAdded(FeatureFlags.FEATURE_MANAGER.featureSetOf(ids));
    }
    return configuration;
  }
//?}
}
//?}
