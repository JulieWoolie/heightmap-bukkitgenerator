package com.juliewoolie.hmapgen;

import static com.juliewoolie.hmapgen.GenConfig.SCALER_BICUBIC;
import static com.juliewoolie.hmapgen.GenConfig.SCALER_BILINEAR;

import com.google.common.base.Strings;
import java.util.Random;
import org.bukkit.HeightMap;
import org.bukkit.block.BlockType;
import org.bukkit.block.data.BlockData;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.bukkit.util.noise.NoiseGenerator;
import org.bukkit.util.noise.SimplexNoiseGenerator;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public class HeightmapGenerator extends ChunkGenerator {

  static final boolean DELEGATE_TO_VANILLA = true;

  static final int NOBLOCK = Integer.MIN_VALUE;
  static final float NOBLOCK_SAMPLE = -1;

  GenConfig config;
  HeightMapBuf hmap;
  NoiseGenerator ditherNoise;

  Logger logger;

  public final HmapBiomeProvider biomeProvider;

  public HeightmapGenerator() {
    this.biomeProvider = new HmapBiomeProvider(this);
  }

  public double sample(int x, int y, long seed) {
    if (hmap == null) {
      return NOBLOCK_SAMPLE;
    }

    double pxx = (config.scale.x * (x + config.offset.x)) + (hmap.width * 0.5);
    double pxy = (config.scale.z * (y + config.offset.z)) + (hmap.height * 0.5);

    double h;
    switch (config.scaler) {
      case SCALER_BILINEAR:
        h = hmap.sampleBilinear(pxx, pxy);
        break;
      case SCALER_BICUBIC:
        h = hmap.sampleBicubic(pxx, pxy);
        break;

      default:
        h = hmap.sampleNearest(pxx, pxy);
        break;
    }

    if (h == -1) {
      return NOBLOCK;
    }

    if (config.dither > 0) {
      if (ditherNoise == null) {
        ditherNoise = new SimplexNoiseGenerator(seed);
      }

      double ns = config.ditherNoiseScale;
      double noise = (ditherNoise.noise(pxx * ns, pxy * ns) + 1.0) * 2.0;

      h += (1.0 / 255.0) * (noise * config.dither);
    }

    h *= config.scale.y;

    return h;
  }

  public int sampleHeight(int x, int y, long seed) {
    double h = sample(x, y, seed);
    if (h == NOBLOCK_SAMPLE) {
      return NOBLOCK;
    }

    return (int) Math.floor(((config.maxHeight - config.minHeight) * h) + config.minHeight + config.offset.y);
  }

  int waterLevel() {
    return (int) (config.waterLevel * config.scale.y);
  }

  @Override
  public int getBaseHeight(
      @NotNull WorldInfo worldInfo,
      @NotNull Random random,
      int x,
      int z,
      @NotNull HeightMap heightMap
  ) {
    int h = sampleHeight(x, z, worldInfo.getSeed());
    int w = waterLevel();

    switch (heightMap) {
      case WORLD_SURFACE_WG:
        return Math.max(h, w);
      default:
        return h;
    }
  }

  @Override
  public void generateNoise(
      @NotNull WorldInfo worldInfo,
      @NotNull Random random,
      int chunkX,
      int chunkZ,
      @NotNull ChunkData chunkData
  ) {
    int startx = chunkX << 4;
    int startz = chunkZ << 4;

    long seed = worldInfo.getSeed();

    BlockData stone = BlockType.STONE.createBlockData();

    for (int ox = 0; ox < 16; ox++) {
      for (int oz = 0; oz < 16; oz++) {
        int bx = ox + startx;
        int bz = oz + startz;

        int height = sampleHeight(bx, bz, seed);
        if (height == NOBLOCK) {
          continue;
        }

        for (int y = height; y >= worldInfo.getMinHeight(); y--) {
          chunkData.setBlock(ox, y, oz, stone);
        }
      }
    }
  }

  @Override
  public void generateCaves(
      @NotNull WorldInfo worldInfo,
      @NotNull Random random,
      int chunkX,
      int chunkZ,
      @NotNull ChunkData chunkData
  ) {
    int water = waterLevel();
    BlockData waterData = BlockType.WATER.createBlockData();

    for (int ox = 0; ox < 16; ox++) {
      for (int oz = 0; oz < 16; oz++) {
        int h = sampleHeight(
            (chunkX << 4) + ox,
            (chunkZ << 4) + oz,
            worldInfo.getSeed()
        );

        if (h >= water) {
          continue;
        }

        int y = water;
        while (y > worldInfo.getMinHeight() && chunkData.getType(ox, y, oz).isAir()) {
          chunkData.setBlock(ox, y, oz, waterData);
          y--;
        }
      }
    }
  }

  @Override
  public @Nullable BiomeProvider getDefaultBiomeProvider(@NotNull WorldInfo worldInfo) {
    if (Strings.isNullOrEmpty(config.biomeFilePath)) {
      return null;
    }
    return biomeProvider;
  }

  @Override
  public boolean shouldGenerateDecorations() {
    return DELEGATE_TO_VANILLA;
  }

  @Override
  public boolean shouldGenerateMobs() {
    return DELEGATE_TO_VANILLA;
  }

  @Override
  public boolean shouldGenerateSurface() {
    return DELEGATE_TO_VANILLA;
  }

  @Override
  public boolean shouldGenerateCaves() {
    return DELEGATE_TO_VANILLA;
  }

  @Override
  public boolean shouldGenerateStructures() {
    return DELEGATE_TO_VANILLA;
  }
}
