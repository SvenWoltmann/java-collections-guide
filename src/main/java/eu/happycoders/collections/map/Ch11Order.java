package eu.happycoders.collections.map;

import java.time.DayOfWeek;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Collectors;

/**
 * The line "Map.copyOf()" prints a different order in different runs of this program; all other
 * lines are the same in every run.
 */
public class Ch11Order {

  static void main() {
    System.out.println("== The same entries in six maps");
    Map<String, Integer> hashMap = WordCounts.countInto(new HashMap<>());
    System.out.println("HashMap:               " + hashMap);
    System.out.println("LinkedHashMap:         " + WordCounts.countInto(new LinkedHashMap<>()));
    System.out.println("TreeMap:               " + WordCounts.countInto(new TreeMap<>()));
    System.out.println(
        "ConcurrentSkipListMap: " + WordCounts.countInto(new ConcurrentSkipListMap<>()));
    System.out.println("Map.copyOf():          " + Map.copyOf(hashMap));

    Map<DayOfWeek, Integer> hours = new EnumMap<>(DayOfWeek.class);
    hours.put(DayOfWeek.FRIDAY, 6);
    hours.put(DayOfWeek.MONDAY, 8);
    hours.put(DayOfWeek.WEDNESDAY, 8);
    System.out.println("EnumMap:               " + hours);

    System.out.println("== Sorted by key");
    Map<String, Integer> ascending = new TreeMap<>(hashMap);
    System.out.println(ascending);

    Map<String, Integer> descending = new TreeMap<>(Comparator.reverseOrder());
    descending.putAll(hashMap);
    System.out.println(descending);

    System.out.println("== Sorted by value");
    Map<String, Integer> byCount =
        hashMap.entrySet().stream()
            .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
            .collect(
                Collectors.toMap(
                    Map.Entry::getKey,
                    Map.Entry::getValue,
                    (first, second) -> first,
                    LinkedHashMap::new));
    System.out.println(byCount);
  }
}
