package eu.happycoders.collections.hashset.benchmark;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;
import javax.management.ObjectName;

/**
 * Not JMH: measures how much heap a {@link HashSet}, a {@link LinkedHashSet}, a {@link TreeSet}, an
 * unmodifiable set from {@code Set.copyOf()}, and an {@link ArrayList} occupy when each holds the
 * same 1,000,000 {@code Integer} elements, by class. Takes a class histogram - the same as {@code
 * jcmd <pid> GC.class_histogram}, which runs a full garbage collection first - before and after
 * creating each collection and prints the difference.
 *
 * <p>The elements are left out of the sum: all collections share the same {@code Integer} objects.
 * The three modifiable sets and the first {@code ArrayList} are filled with {@code add()} from the
 * default capacity; the second {@code ArrayList} is created with the copy constructor and has no
 * unused capacity.
 *
 * <p>Run it once with the default settings and once with {@code -XX:-UseCompactObjectHeaders}:
 *
 * <pre>
 * java -cp target/benchmarks.jar eu.happycoders.collections.hashset.benchmark.MemoryFootprint
 * </pre>
 */
public class MemoryFootprint {

  private static final int SIZE = 1_000_000;

  /**
   * The classes whose objects make up the collections, without the elements. The histograms
   * themselves allocate strings, maps, and filler objects; a collection of their own shows up as a
   * few additional instances at most.
   */
  private static final List<String> COLLECTION_CLASSES =
      List.of(
          "java.util.HashSet",
          "java.util.HashMap",
          "[Ljava.util.HashMap$Node;",
          "java.util.HashMap$Node",
          "java.util.LinkedHashSet",
          "java.util.LinkedHashMap",
          "java.util.LinkedHashMap$Entry",
          "java.util.TreeSet",
          "java.util.TreeMap",
          "java.util.TreeMap$Entry",
          "java.util.ImmutableCollections$SetN",
          "java.util.ArrayList",
          "[Ljava.lang.Object;");

  private record Entry(long instances, long bytes) {}

  private static final Entry NONE = new Entry(0, 0);

  // Kept in fields so that the elements and the collections stay reachable during the histograms.
  private static Integer[] elements;
  private static final List<Collection<Integer>> collections = new ArrayList<>();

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

    measure("HashSet, filled with add()", () -> fill(new HashSet<>()));
    measure("LinkedHashSet, filled with add()", () -> fill(new LinkedHashSet<>()));
    measure("TreeSet, filled with add()", () -> fill(new TreeSet<>()));
    measure("Set.copyOf()", () -> Set.copyOf(collections.getFirst()));
    measure("ArrayList, filled with add()", () -> fill(new ArrayList<>()));
    measure("ArrayList, copy constructor", () -> new ArrayList<>(collections.getFirst()));
  }

  private static Collection<Integer> fill(Collection<Integer> collection) {
    for (Integer element : elements) {
      collection.add(element);
    }
    return collection;
  }

  private static void measure(String label, Supplier<Collection<Integer>> supplier)
      throws Exception {
    Map<String, Entry> before = histogram();
    Collection<Integer> collection = supplier.get();
    collections.add(collection);
    Map<String, Entry> after = histogram();

    System.out.println("== " + label + " (size: " + collection.size() + ")");
    long totalBytes = 0;
    for (String className : COLLECTION_CLASSES) {
      Entry old = before.getOrDefault(className, NONE);
      Entry now = after.getOrDefault(className, NONE);
      long instances = now.instances() - old.instances();
      long bytes = now.bytes() - old.bytes();
      if (instances != 0 || bytes != 0) {
        System.out.printf(
            Locale.ROOT, "%-35s %,10d instances %,12d bytes%n", className, instances, bytes);
        totalBytes += bytes;
      }
    }
    System.out.printf(
        Locale.ROOT,
        "%-35s %,33d bytes = %.1f bytes per element%n",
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
