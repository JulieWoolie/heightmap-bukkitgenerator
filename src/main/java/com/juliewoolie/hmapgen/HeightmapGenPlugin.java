package com.juliewoolie.hmapgen;

import com.google.common.base.Strings;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.Nullable;

public class HeightmapGenPlugin extends JavaPlugin {

  @Override
  public void onEnable() {

  }

  @Override
  public void onDisable() {

  }

  @Override
  public @Nullable ChunkGenerator getDefaultWorldGenerator(String worldName, @Nullable String id) {
    return createGenerator(id);
  }

  public HeightmapGenerator createGenerator(String id) {
    if (Strings.isNullOrEmpty(id)) {
      id = "default";
    }

    Path configPath = getDataPath().resolve("configs").resolve(id + ".yml");
    if (!Files.exists(configPath)) {
      getSLF4JLogger().error("Cannot find heightmap world generator with id {}", id);
      return null;
    }

    YamlConfiguration config;
    try (BufferedReader reader = Files.newBufferedReader(configPath)) {
      config = YamlConfiguration.loadConfiguration(reader);
    } catch (IOException e) {
      getSLF4JLogger().error("Error reading config file {}", configPath, e);
      return null;
    }

    GenConfig cfg = new GenConfig();
    cfg.loadFrom(config);

    if (Strings.isNullOrEmpty(cfg.imageFilePath)) {
      getSLF4JLogger().error("No image file specified in heightmap config {}", configPath);
      return null;
    }

    HeightmapGenerator gen = new HeightmapGenerator();
    gen.config = cfg;
    gen.logger = getSLF4JLogger();
    gen.hmap = loadHeightMap(cfg.imageFilePath, "heightmap", configPath);

    loadBiomeSettings(configPath, cfg, gen);

    if (gen.hmap == null) {
      return null;
    }

    return gen;
  }

  float averageColors(int argb) {
    int r = argb >> 16 & 0xff;
    int g = argb >>  8 & 0xff;
    int b = argb >>  0 & 0xff;
    float c = r + g + b;
    return (c / 3.0f) / 255.0f;
  }

  private void loadBiomeSettings(Path configPath, GenConfig cfg, HeightmapGenerator gen) {
    if (Strings.isNullOrEmpty(cfg.biomeFilePath)) {
      return;
    }

    Path p = getDataPath().resolve("hmaps").resolve(cfg.biomeFilePath);
    if (!Files.exists(p)) {
      getSLF4JLogger().error("Biome map {}, specified in {}, doesn't exist", p, configPath);
      return;
    }

    try (InputStream in = Files.newInputStream(p)) {
      BufferedImage img = ImageIO.read(in);
      gen.biomeProvider.biomeMap = img;
    } catch (IOException exc) {
      getSLF4JLogger().error("Error reading biome map {}, specified in {}", p, configPath, exc);
    }
  }

  private HeightMapBuf loadHeightMap(String path, String type, Path configPath) {
    if (Strings.isNullOrEmpty(path)) {
      return null;
    }

    Path p = getDataPath().resolve("hmaps").resolve(path);
    return loadHeightMap(path, p, type, configPath);
  }

  private HeightMapBuf loadHeightMap(String cfgValue, Path hmapPath, String type, Path configPath) {
    if (!Files.exists(hmapPath)) {
      getSLF4JLogger().error("Couldn't find {} {} (path: {}) specified in {}",
          type, cfgValue, hmapPath, configPath
      );
      return null;
    }

    HeightMapBuf buf;

    try (InputStream in = Files.newInputStream(hmapPath)) {
      BufferedImage read = ImageIO.read(in);
      buf = new HeightMapBuf(read.getWidth(), read.getHeight());

      int writePtr = 0;

      for (int y = 0; y < read.getHeight(); y++) {
        for (int x = 0; x < read.getWidth(); x++) {
          int rgb = read.getRGB(x, y);
          buf.data[writePtr++] = averageColors(rgb);
        }
      }
    } catch (IOException e) {
      getSLF4JLogger().error("Failed to load {} image {} specified in {}",
          type, hmapPath, configPath, e
      );
      return null;
    }

    return buf;
  }
}
