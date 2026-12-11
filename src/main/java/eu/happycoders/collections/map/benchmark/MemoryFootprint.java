package eu.happycoders.collections.map.benchmark;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.Supplier;
import javax.management.ObjectName;

/**
 * Not JMH: measures how much heap a {@link HashMap}, a {@link LinkedHashMap}, a {@link TreeMap}, an
 * unmodifiable map from {@code Map.copyOf()}, a {@link ConcurrentHashMap}, and a {@link
 * ConcurrentSkipListMap} occupy when each holds the same 1,000,000 entries, by class. Takes a class
 * histogram - the same as {@code jcmd <pid> GC.class_histogram}, which runs a full garbage
 * collection first - before and after creating each map and prints the difference.
 *
 * <p>The keys and values are left out of the sum: all maps share the same {@code Integer} objects.
 * The modifiable maps are filled with {@code put()} from the default capacity. The index of a
 * {@code ConcurrentSkipListMap} is built from random numbers, so its figures differ slightly from
 * run to run.
 *
 * <p>Run it once with the default settings and once with {@code -XX:-UseCompactObjectHeaders}:
 *
 * <pre>
 * java -cp target/benchmarks.jar eu.happycoders.collections.map.benchmark.MemoryFootprint
 * </pre>
 */
public class MemoryFootprint {

  private static final int SIZE = 1_000_000;

  /**
   * The classes whose objects make up the maps, without the keys and values. The histograms
   * themselves allocate strings, maps, and filler objects; a map of their own shows up as a few
   * additional instances at most.
   */
  private static final List<String> MAP_CLASSES =
      List.of(
          "java.util.HashMap",
          "[Ljava.util.HashMap$Node;",
          "java.util.HashMap$Node",
          "java.util.LinkedHashMap",
          "java.util.LinkedHashMap$Entry",
          "java.util.TreeMap",
          "java.util.TreeMap$Entry",
          "java.util.ImmutableCollections$MapN",
          "[Ljava.lang.Object;",
          "java.util.concurrent.ConcurrentHashMap",
          "[Ljava.util.concurrent.ConcurrentHashMap$Node;",
          "java.util.concurrent.ConcurrentHashMap$Node",
          "[Ljava.util.concurrent.ConcurrentHashMap$CounterCell;",
          "java.util.concurrent.ConcurrentHashMap$CounterCell",
          "java.util.concurrent.ConcurrentSkipListMap",
          "java.util.concurrent.ConcurrentSkipListMap$Node",
          "java.util.concurrent.ConcurrentSkipListMap$Index",
          "java.util.concurrent.atomic.LongAdder",
          "[Ljava.util.concurrent.atomic.Striped64$Cell;",
          "java.util.concurrent.atomic.Striped64$Cell");

  private record Entry(long instances, long bytes) {}

  private static final Entry NONE = new Entry(0, 0);

  // Kept in fields so that the keys, values and maps stay reachable during the histograms.
  private static Integer[] elements;
  private static final List<Map<Integer, Integer>> maps = new ArrayList<>();

  static void main() throws Exception {
    elements = new Integer[SIZE];
    for (int i = 0; i < SIZE; i++) {
      elements[i] = 1_000 + i;
    }

    System.out.println(
        "JDK "
            + Runtime.version()
            + ", "
            + String.join(" ", ManagementFactory.getRuntimeMXBean().getInputArguments()));

    measure("HashMap, filled with put()", () -> fill(new HashMap<>()));
    measure("LinkedHashMap, filled with put()", () -> fill(new LinkedHashMap<>()));
    measure("TreeMap, filled with put()", () -> fill(new TreeMap<>()));
    measure("Map.copyOf()", () -> Map.copyOf(maps.getFirst()));
    measure("ConcurrentHashMap, filled with put()", () -> fill(new ConcurrentHashMap<>()));
    measure("ConcurrentSkipListMap, filled with put()", () -> fill(new ConcurrentSkipListMap<>()));
  }

  private static Map<Integer, Integer> fill(Map<Integer, Integer> map) {
    for (Integer element : elements) {
      map.put(element, element);
    }
    return map;
  }

  private static void measure(String label, Supplier<Map<Integer, Integer>> supplier)
      throws Exception {
    Map<String, Entry> before = histogram();
    Map<Integer, Integer> map = supplier.get();
    maps.add(map);
    Map<String, Entry> after = histogram();

    System.out.println("== " + label + " (size: " + map.size() + ")");
    long totalBytes = 0;
    for (String className : MAP_CLASSES) {
      Entry old = before.getOrDefault(className, NONE);
      Entry now = after.getOrDefault(className, NONE);
      long instances = now.instances() - old.instances();
      long bytes = now.bytes() - old.bytes();
      if (instances != 0 || bytes != 0) {
        System.out.printf(
            Locale.ROOT, "%-55s %,10d instances %,12d bytes%n", className, instances, bytes);
        totalBytes += bytes;
      }
    }
    System.out.printf(
        Locale.ROOT,
        "%-55s %,33d bytes = %.1f bytes per entry%n",
        "total",
        totalBytes,
        (double) totalBytes / SIZE);
  }

  private static Map<String, Entry> histogram() throws Exception {
    String output =
        (String)
            ManagementFactory.getPlatformMBeanServer()
                .invoke(
                    new ObjectName("com.sun.management:type=DiagnosticCommand"),
                    "gcClassHistogram",
                    new Object[] {new String[0]},
                    new String[] {String[].class.getName()});

    Map<String, Entry> entries = new HashMap<>();
    for (String line : output.lines().toList()) {
      String[] fields = line.trim().split("\\s+");
      if (fields.length >= 4 && fields[0].endsWith(":")) {
        entries.put(fields[3], new Entry(Long.parseLong(fields[1]), Long.parseLong(fields[2])));
      }
    }
    return entries;
  }
}
