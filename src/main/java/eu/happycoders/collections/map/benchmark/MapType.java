package eu.happycoders.collections.map.benchmark;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.UnaryOperator;

/**
 * The map classes under test. Each one is built from a {@link LinkedHashMap} that holds the entries
 * in the order in which they are to be inserted.
 *
 * <p>The map type is a benchmark parameter and not a benchmark method each, so that a forked JVM
 * sees one map class only and the calls on {@link Map} stay monomorphic.
 */
public enum MapType {
  HASH_MAP(entries -> putAll(new HashMap<>(), entries)),
  LINKED_HASH_MAP(entries -> putAll(new LinkedHashMap<>(), entries)),
  TREE_MAP(entries -> putAll(new TreeMap<>(), entries)),
  /** The unmodifiable map that {@code Map.of()}, {@code Map.ofEntries()} and this method return. */
  MAP_COPY_OF(Map::copyOf),
  CONCURRENT_HASH_MAP(entries -> putAll(new ConcurrentHashMap<>(), entries)),
  CONCURRENT_SKIP_LIST_MAP(entries -> putAll(new ConcurrentSkipListMap<>(), entries));

  private final UnaryOperator<Map<String, Integer>> factory;

  MapType(UnaryOperator<Map<String, Integer>> factory) {
    this.factory = factory;
  }

  Map<String, Integer> createMap(Map<String, Integer> entries) {
    return factory.apply(entries);
  }

  /** Inserts entry by entry, from the default capacity, as a program that fills a map would. */
  private static Map<String, Integer> putAll(
      Map<String, Integer> map, Map<String, Integer> entries) {
    for (Map.Entry<String, Integer> entry : entries.entrySet()) {
      map.put(entry.getKey(), entry.getValue());
    }
    return map;
  }
}
