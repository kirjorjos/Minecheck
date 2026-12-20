package net.minecheck.platform.api;

/**
 * A sound playable/playing on the client.
 *
 * @param id sound event registry id (e.g. {@code minecraft:block.note_block.pling})
 * @param x world x of the sound source
 * @param y world y of the sound source
 * @param z world z of the sound source
 * @param volume playback volume
 * @param pitch playback pitch
 * @param category sound category name ({@code master}, {@code blocks}, ...)
 * @param looping whether the sound loops
 */
public record SoundInfo(
    String id,
    double x,
    double y,
    double z,
    double volume,
    double pitch,
    String category,
    boolean looping) {}
