package eu.happycoders.collections.map.benchmark;

import java.util.LinkedHashMap;
import java.util.Map;

/** The keys of the map benchmarks: strings of one to seven characters without a common prefix. */
final class Keys {

  private Keys() {}

  /**
   * Creates the key with the given ID as a new string. Two calls with the same ID return two equal
   * strings, not the same object.
   */
  static String create(int id) {
    return Integer.toUnsignedString(scatter(id), 36);
  }

  /** Creates {@code size} entries, key {@code create(i)} to value {@code i}, in the order of i. */
  static Map<String, Integer> createEntries(int size) {
    Map<String, Integer> entries = new LinkedHashMap<>();
    for (int i = 0; i < size; i++) {
      entries.put(create(i), i);
    }
    return entries;
  }

  /**
   * The finalizer of MurmurHash3: maps every {@code int} to another {@code int}, no two to the same
   * one - different IDs stay different keys, and consecutive IDs give keys that neither sort nor
   * hash next to each other.
   */
  private static int scatter(int id) {
    int h = id;
    h ^= h >>> 16;
    h *= 0x85ebca6b;
    h ^= h >>> 13;
    h *= 0xc2b2ae35;
    h ^= h >>> 16;
    return h;
  }
}
