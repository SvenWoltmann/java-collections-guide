package eu.happycoders.collections.map;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Ch18MultipleValues {

  static void main() {
    String[] words = WordCounts.LINE.split(" ");

    System.out.println("== Several values per key");
    Map<String, List<Integer>> positions = new TreeMap<>();
    for (int i = 0; i < words.length; i++) {
      positions.computeIfAbsent(words[i], word -> new ArrayList<>()).add(i);
    }
    System.out.println(positions);
    System.out.println(positions.get("be"));

    System.out.println("== Both directions");
    Map<String, Integer> firstPosition = new HashMap<>();
    Map<Integer, String> wordAtFirstPosition = new HashMap<>();
    for (int i = 0; i < words.length; i++) {
      if (firstPosition.putIfAbsent(words[i], i) == null) {
        wordAtFirstPosition.put(i, words[i]);
      }
    }
    System.out.println(firstPosition.get("not"));
    System.out.println(wordAtFirstPosition.get(3));
  }
}
