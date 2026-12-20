package net.minecheck.platform.api;

/**
 * Options for {@link ClientPlatform#createWorld(CreateWorldOptions)}.
 *
 * <p>Deterministic defaults are applied at the Lua layer (superflat, no structures, no mob
 * spawning); only explicit overrides reach the platform.
 *
 * @param name world / save folder name
 * @param seed world seed
 * @param gamemode "survival" | "creative" | "adventure" | "spectator"
 * @param difficulty "peaceful" | "easy" | "normal" | "hard"
 * @param structures generate structures (default false — deterministic)
 * @param mobSpawning allow natural mob spawning (default false — deterministic)
 * @param allowCheats allow commands / cheats (default true — dev helper)
 * @param daylightCycle allow the daylight cycle (default false — deterministic)
 * @param weatherCycle allow the weather cycle (default false — deterministic)
 * @param insomnia allow phantoms to spawn for sleepless players (default false — deterministic)
 * @param datapacks datapack ids to enable when the world is created (1.16.4+)
 * @param disabledDatapacks datapack ids to disable when the world is created (1.16.4+)
 * @param features feature flag ids to enable when the world is created (1.19.3+)
 */
public record CreateWorldOptions(
    String name,
    long seed,
    String gamemode,
    String difficulty,
    boolean structures,
    boolean mobSpawning,
    boolean allowCheats,
    boolean daylightCycle,
    boolean weatherCycle,
    boolean insomnia,
    java.util.List<String> datapacks,
    java.util.List<String> disabledDatapacks,
    java.util.List<String> features) {}
