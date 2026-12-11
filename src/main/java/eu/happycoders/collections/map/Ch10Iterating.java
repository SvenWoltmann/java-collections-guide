package eu.happycoders.collections.map;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public class Ch10Iterating {

  static void main() {
    Map<String, Integer> counts = new LinkedHashMap<>();
    counts.put("to", 2);
    counts.put("be", 2);
    counts.put("or", 1);

    System.out.println("== entrySet()");
    for (var entry : counts.entrySet()) {
      System.out.println(entry.getKey() + " = " + entry.getValue());
    }

    System.out.println("== keySet()");
    for (String word : counts.keySet()) {
      System.out.println(word);
    }

    System.out.println("== values()");
    int total = 0;
    for (int count : counts.values()) {
      total += count;
    }
    System.out.println(total);

    System.out.println("== forEach()");
    counts.forEach((word, count) -> System.out.println(word + ": " + count));

    System.out.println("== Iterator");
    Iterator<Map.Entry<String, Integer>> iterator = counts.entrySet().iterator();
    while (iterator.hasNext()) {
      Map.Entry<String, Integer> entry = iterator.next();
      if (entry.getValue() == 1) {
        iterator.remove();
      }
    }
    System.out.println(counts);

    System.out.println("== removeIf() on a view");
    counts.put("or", 1);
    counts.values().removeIf(count -> count == 1);
    System.out.println(counts);
  }
}
