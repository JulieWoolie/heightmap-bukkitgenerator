package com.juliewoolie.hmapgen;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Objects;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Biome;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

public class HmapBiomeProvider extends BiomeProvider {

  static final int ALPHA_CLEAR = ~(0xff << 24);

  private final HeightmapGenerator gen;
  public BufferedImage biomeMap;

  public HmapBiomeProvider(HeightmapGenerator gen) {
    this.gen = gen;
  }

  @Override
  public @NotNull Biome getBiome(@NotNull WorldInfo worldInfo, int x, int y, int z) {
    if (biomeMap == null) {
      return Biome.PLAINS;
    }

    GenConfig config = gen.config;
    int pxx = (int) ((config.scale.x * (x + config.offset.x)) + (biomeMap.getWidth() * 0.5));
    int pxy = (int) ((config.scale.z * (z + config.offset.z)) + (biomeMap.getHeight() * 0.5));

    if (pxx < 0 || pxy < 0 || pxx >= biomeMap.getWidth() || pxy >= biomeMap.getHeight()) {
      return Biome.PLAINS;
    }

    int rgb = biomeMap.getRGB(pxx, pxy) & ALPHA_CLEAR;
    NamespacedKey key = config.biomeColors.get(rgb);

    if (key == null) {
      return Biome.PLAINS;
    }

    Biome b = RegistryAccess.registryAccess().getRegistry(RegistryKey.BIOME).get(key);
    if (b == null) {
      return Biome.PLAINS;
    }

    return b;
  }

  @Override
  public @NotNull List<Biome> getBiomes(@NotNull WorldInfo worldInfo) {
    return gen.config.biomeColors.values().stream()
        .map(k -> {
          return RegistryAccess.registryAccess()
              .getRegistry(RegistryKey.BIOME)
              .get(k);
        })
        .filter(Objects::nonNull)
        .toList();
  }
}
