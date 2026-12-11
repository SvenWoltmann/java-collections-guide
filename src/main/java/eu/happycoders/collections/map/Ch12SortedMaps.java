package eu.happycoders.collections.map;

import java.util.LinkedHashMap;
import java.util.NavigableMap;
import java.util.SequencedMap;
import java.util.SortedMap;
import java.util.TreeMap;

public class Ch12SortedMaps {

  static void main() {
    System.out.println("== SequencedMap");
    SequencedMap<String, Integer> sequenced = WordCounts.countInto(new LinkedHashMap<>());
    System.out.println(sequenced);
    System.out.println(sequenced.firstEntry());
    System.out.println(sequenced.lastEntry());
    System.out.println(sequenced.reversed());
    sequenced.putFirst("question", 1);
    System.out.println(sequenced);
    System.out.println(sequenced.pollLastEntry());
    System.out.println(sequenced);

    System.out.println("== SortedMap");
    SortedMap<String, Integer> sorted = WordCounts.countInto(new TreeMap<>());
    System.out.println(sorted);
    System.out.println(sorted.firstKey());
    System.out.println(sorted.lastKey());
    System.out.println(sorted.headMap("o"));
    System.out.println(sorted.tailMap("t"));
    System.out.println(sorted.subMap("n", "r"));

    System.out.println("== headMap() is a view");
    SortedMap<String, Integer> beforeO = sorted.headMap("o");
    sorted.put("in", 1);
    System.out.println(beforeO);
    try {
      beforeO.put("suffer", 1);
    } catch (IllegalArgumentException e) {
      System.out.println("put(): " + e);
    }
    sorted.remove("in");

    System.out.println("== NavigableMap");
    NavigableMap<String, Integer> navigable = WordCounts.countInto(new TreeMap<>());
    System.out.println(navigable.floorKey("p"));
    System.out.println(navigable.ceilingKey("p"));
    System.out.println(navigable.higherKey("that"));
    System.out.println(navigable.lowerKey("be"));
    System.out.println(navigable.floorEntry("or"));
    System.out.println(navigable.headMap("or", true));
    System.out.println(navigable.descendingMap());
    System.out.println(navigable.pollFirstEntry());
    System.out.println(navigable);
  }
}
