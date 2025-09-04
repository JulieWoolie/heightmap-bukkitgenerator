package com.juliewoolie.hmapgen;

import com.google.common.base.Strings;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Set;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector3d;

public class GenConfig {

  public static final byte SCALER_NEAREST = 0;
  public static final byte SCALER_BILINEAR = 1;
  public static final byte SCALER_BICUBIC = 2;

  public final Vector3d scale = new Vector3d(1);
  public final Vector3d offset = new Vector3d(0);

  public int minHeight = 0;
  public int maxHeight = 320;
  public double waterLevel = 64;

  public byte scaler = SCALER_NEAREST;
  public double dither = 0.0;
  public double ditherNoiseScale = 0.0;

  public String imageFilePath = "";
  public String biomeFilePath = "";
  public final Int2ObjectMap<NamespacedKey> biomeColors = new Int2ObjectOpenHashMap<>();

  public GenConfig() {

  }

  public void loadFrom(ConfigurationSection sect) {
    scale.x = sect.getDouble("scale.x", 1.0d);
    scale.y = sect.getDouble("scale.y", 1.0d);
    scale.z = sect.getDouble("scale.z", 1.0d);

    offset.x = sect.getDouble("offset.x", 0.0d);
    offset.y = sect.getDouble("offset.y", 0.0d);
    offset.z = sect.getDouble("offset.z", 0.0d);

    waterLevel = sect.getInt("water-level", 70);

    minHeight = sect.getInt("height-range.min", 0);
    maxHeight = sect.getInt("height-range.max", 320);

    dither = sect.getDouble("dither", 0);
    ditherNoiseScale = sect.getDouble("dither-noise-scale", 1);

    imageFilePath = sect.getString("heightmap-file", "");
    biomeFilePath = sect.getString("biomes.source", "");

    ConfigurationSection biomes = sect.getConfigurationSection("biomes.colors");
    biomeColors.clear();

    if (biomes != null) {
      Set<String> keys = biomes.getKeys(false);

      for (String key : keys) {
        String value = biomes.getString(key, "");
        if (Strings.isNullOrEmpty(value)) {
          continue;
        }

        NamespacedKey namespacedKey = NamespacedKey.fromString(key);
        if (namespacedKey == null) {
          continue;
        }

        if (!value.startsWith("#")) {
          continue;
        }

        int rgbValue;
        try {
          rgbValue = Integer.parseUnsignedInt(value.substring(1), 16);
        } catch (NumberFormatException exc) {
          continue;
        }

        biomeColors.put(rgbValue, namespacedKey);

        System.out.printf("placed biomecolor biome=%s color=%s\n",
            namespacedKey, Integer.toUnsignedString(rgbValue, 16)
        );
      }
    }

    String scalerStr = sect.getString("scaler", "bilinear").toLowerCase();

    switch (scalerStr) {
      case "bilinear":
        scaler = SCALER_BILINEAR;
        break;
      case "bicubic":
        scaler = SCALER_BICUBIC;
        break;
      default:
        scaler = SCALER_NEAREST;
        break;
    }
  }
}
