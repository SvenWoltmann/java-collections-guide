package eu.happycoders.collections.map;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public class Ch9Entry {

  private record WordCount(String word, int count) {}

  static void main() {
    System.out.println("== An entry of a modifiable map writes through");
    Map<String, Integer> counts = WordCounts.countInto(new HashMap<>());
    for (Map.Entry<String, Integer> entry : counts.entrySet()) {
      if (entry.getKey().equals("to")) {
        entry.setValue(20);
      }
    }
    System.out.println(counts.get("to"));

    System.out.println("== Entries that cannot be changed");
    Map.Entry<String, Integer> created = Map.entry("to", 2);
    System.out.println(created.getKey() + " -> " + created.getValue());
    try {
      created.setValue(3);
    } catch (UnsupportedOperationException e) {
      System.out.println("Map.entry(): " + e);
    }

    Map.Entry<String, Integer> first = new TreeMap<>(counts).firstEntry();
    System.out.println(first);
    try {
      first.setValue(3);
    } catch (UnsupportedOperationException e) {
      System.out.println("firstEntry(): " + e);
    }

    try {
      Map.entry("to", null);
    } catch (NullPointerException e) {
      System.out.println("Map.entry() with null: " + e);
    }

    System.out.println("== SimpleEntry and Map.Entry.copyOf()");
    Map.Entry<String, Integer> simple = new AbstractMap.SimpleEntry<>("to", 2);
    simple.setValue(null);
    System.out.println(simple);

    Map<String, Integer> small = new HashMap<>();
    small.put("be", 2);
    Map.Entry<String, Integer> live = small.entrySet().iterator().next();
    Map.Entry<String, Integer> snapshot = Map.Entry.copyOf(live);
    small.put("be", 3);
    System.out.println(live);
    System.out.println(snapshot);

    System.out.println("== Comparing entries");
    Map<String, Integer> all = WordCounts.countInto(new TreeMap<>());
    System.out.println(Collections.max(all.entrySet(), Map.Entry.comparingByValue()));
    System.out.println(Collections.max(all.entrySet(), Map.Entry.comparingByKey()));

    System.out.println("== A pair in Java?");
    Map.Entry<String, Integer> pair = Map.entry("to", 2);
    System.out.println(pair.getKey() + " " + pair.getValue());
    System.out.println(pair);

    WordCount wordCount = new WordCount("to", 2);
    System.out.println(wordCount.word() + " " + wordCount.count());
    System.out.println(wordCount);
  }
}
