package eu.happycoders.collections.map;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Ch8Views {

  static void main() {
    System.out.println("== The three views");
    Map<String, Integer> counts = WordCounts.countInto(new HashMap<>());
    Set<String> keys = counts.keySet();
    Collection<Integer> values = counts.values();
    Set<Map.Entry<String, Integer>> entries = counts.entrySet();
    System.out.println(keys);
    System.out.println(values);
    System.out.println(entries);

    System.out.println("== Views, not copies");
    counts.put("whether", 1);
    System.out.println(keys);
    keys.remove("whether");
    values.removeIf(count -> count == 2);
    System.out.println(counts);
    try {
      keys.add("nobler");
    } catch (UnsupportedOperationException e) {
      System.out.println("add(): " + e);
    }

    System.out.println("== Copies");
    List<String> keyList = new ArrayList<>(counts.keySet());
    List<Integer> valueList = List.copyOf(counts.values());
    counts.clear();
    System.out.println(keyList);
    System.out.println(valueList);

    System.out.println("== The keys for a value");
    Map<String, Integer> all = WordCounts.countInto(new HashMap<>());
    List<String> twice =
        all.entrySet().stream()
            .filter(entry -> entry.getValue() == 2)
            .map(Map.Entry::getKey)
            .toList();
    System.out.println(twice);
  }
}
