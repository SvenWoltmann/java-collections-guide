package eu.happycoders.collections.map;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The section "The order changes from run to run" prints a different order in different runs of
 * this program: a map from {@code Map.of()} mixes a value into the positions of its entries that
 * the JDK derives from the time at which the JVM starts.
 */
public class Ch6Unmodifiable {

  static void main() {
    System.out.println("== Map.of() and Map.ofEntries()");
    Map<String, Integer> counts = Map.of("to", 2, "be", 2, "or", 1);
    System.out.println(counts.get("be"));

    Map<String, Integer> more =
        Map.ofEntries(
            Map.entry("to", 2),
            Map.entry("be", 2),
            Map.entry("or", 1),
            Map.entry("not", 1),
            Map.entry("that", 1),
            Map.entry("is", 1),
            Map.entry("the", 1),
            Map.entry("question", 1),
            Map.entry("whether", 1),
            Map.entry("'tis", 1),
            Map.entry("nobler", 1));
    System.out.println(more.size());

    System.out.println("== What an unmodifiable map rejects");
    try {
      counts.put("not", 1);
    } catch (UnsupportedOperationException e) {
      System.out.println("put(): " + e);
    }
    try {
      Map.of("to", 2, "be", null);
    } catch (NullPointerException e) {
      System.out.println("null value: " + e);
    }
    try {
      counts.containsKey(null);
    } catch (NullPointerException e) {
      System.out.println("containsKey(null): " + e);
    }
    try {
      Map.of("to", 2, "to", 1);
    } catch (IllegalArgumentException e) {
      System.out.println("duplicate key: " + e);
    }

    System.out.println("== The order changes from run to run");
    Map<String, Integer> line =
        Map.of("to", 2, "be", 2, "or", 1, "not", 1, "that", 1, "is", 1, "the", 1, "question", 1);
    System.out.println(line);

    System.out.println("== Map.copyOf()");
    Map<String, Integer> original = new HashMap<>();
    original.put("to", 2);
    Map<String, Integer> copy = Map.copyOf(original);
    original.put("be", 2);
    System.out.println(original);
    System.out.println(copy);
    System.out.println(Map.copyOf(copy) == copy);

    System.out.println("== Collections.unmodifiableMap() is a view");
    Map<String, Integer> view = Collections.unmodifiableMap(original);
    original.put("or", 1);
    System.out.println(view);
    try {
      view.put("not", 1);
    } catch (UnsupportedOperationException e) {
      System.out.println("put(): " + e);
    }

    System.out.println("== Unmodifiable, but not unchanged");
    Map<String, List<Integer>> positions = Map.of("to", new ArrayList<>(List.of(0, 4)));
    positions.get("to").add(9);
    System.out.println(positions);

    System.out.println("== The empty map");
    Map<String, Integer> empty = Map.of();
    Map<String, Integer> alsoEmpty = Collections.emptyMap();
    System.out.println(empty.equals(alsoEmpty));
    System.out.println(alsoEmpty.containsKey(null));
    try {
      empty.containsKey(null);
    } catch (NullPointerException e) {
      System.out.println("containsKey(null): " + e);
    }
  }
}
