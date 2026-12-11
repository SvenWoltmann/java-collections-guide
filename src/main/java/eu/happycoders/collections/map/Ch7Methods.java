package eu.happycoders.collections.map;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;

public class Ch7Methods {

  static void main() {
    System.out.println("== The basic operations");
    Map<String, Integer> counts = new HashMap<>();
    System.out.println(counts.put("to", 1));
    System.out.println(counts.put("to", 2));
    System.out.println(counts.get("to"));
    System.out.println(counts.get("be"));
    System.out.println(counts.containsKey("be"));
    System.out.println(counts.size());
    System.out.println(counts.remove("to"));
    System.out.println(counts.isEmpty());

    System.out.println("== null has two meanings");
    Map<String, Integer> nullable = new HashMap<>();
    nullable.put("to", null);
    System.out.println(nullable.get("to"));
    System.out.println(nullable.get("be"));
    System.out.println(nullable.containsKey("to"));
    System.out.println(nullable.containsKey("be"));
    System.out.println(nullable.getOrDefault("be", 0));

    System.out.println("== The default methods: key absent, key present");
    row("getOrDefault(key, 0)", (map, key) -> map.getOrDefault(key, 0));
    row("putIfAbsent(key, 9)", (map, key) -> map.putIfAbsent(key, 9));
    row("computeIfAbsent(key, k -> 9)", (map, key) -> map.computeIfAbsent(key, k -> 9));
    row(
        "computeIfPresent(key, (k, v) -> v + 1)",
        (map, key) -> map.computeIfPresent(key, (k, v) -> v + 1));
    row(
        "compute(key, (k, v) -> v == null ? 1 : v + 1)",
        (map, key) -> map.compute(key, (k, v) -> v == null ? 1 : v + 1));
    row("merge(key, 1, Integer::sum)", (map, key) -> map.merge(key, 1, Integer::sum));
    row("replace(key, 9)", (map, key) -> map.replace(key, 9));

    System.out.println("== Counting with merge()");
    Map<String, Integer> wordCounts = new HashMap<>();
    for (String word : WordCounts.LINE.split(" ")) {
      wordCounts.merge(word, 1, Integer::sum);
    }
    System.out.println(wordCounts);

    System.out.println("== Grouping with computeIfAbsent()");
    Map<Integer, Set<String>> wordsByLength = new HashMap<>();
    for (String word : WordCounts.LINE.split(" ")) {
      wordsByLength.computeIfAbsent(word.length(), length -> new TreeSet<>()).add(word);
    }
    System.out.println(wordsByLength);

    System.out.println("== replaceAll() and forEach()");
    wordCounts.replaceAll((word, count) -> count * 10);
    wordCounts.forEach((word, count) -> System.out.println(word + ": " + count));
  }

  private interface Call {
    Integer apply(Map<String, Integer> map, String key);
  }

  /**
   * Calls the method on the map {to=2} with a key that is absent ("be") and with one that is
   * present ("to") and prints what it returns and what the map contains afterward.
   */
  private static void row(String method, Call call) {
    Function<String, String> run =
        key -> {
          Map<String, Integer> map = new HashMap<>();
          map.put("to", 2);
          Integer result = call.apply(map, key);
          return "returns " + result + ", map: " + map;
        };
    System.out.println(method);
    System.out.println("  absent:  " + run.apply("be"));
    System.out.println("  present: " + run.apply("to"));
  }
}
