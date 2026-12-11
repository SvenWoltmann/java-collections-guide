package eu.happycoders.collections.map;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Ch17Streams {

  static void main() {
    Map<String, Integer> counts = WordCounts.countInto(new HashMap<>());

    System.out.println("== Filtering a map");
    Map<String, Integer> frequent =
        counts.entrySet().stream()
            .filter(entry -> entry.getValue() > 1)
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    System.out.println(frequent);

    System.out.println("== Map to list");
    List<String> words = counts.keySet().stream().sorted().toList();
    System.out.println(words);

    System.out.println("== List to map");
    Map<String, Integer> lengths =
        words.stream().collect(Collectors.toMap(word -> word, String::length));
    System.out.println(new TreeMap<>(lengths));

    Map<Integer, List<String>> byLength =
        words.stream().collect(Collectors.groupingBy(String::length));
    System.out.println(byLength);
  }
}
