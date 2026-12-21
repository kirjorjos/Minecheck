package net.minecheck.platform.api;

/**
 * A particle currently alive on the client.
 *
 * @param id particle type registry id
 * @param x world x
 * @param y world y
 * @param z world z
 */
public record ParticleInfo(String id, double x, double y, double z) {}
