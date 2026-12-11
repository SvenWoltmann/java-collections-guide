package eu.happycoders.collections.map;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

public class Intro {

  static void main() {
    System.out.println(countWords(new HashMap<>()));
    System.out.println(countWords(new LinkedHashMap<>()));
    System.out.println(countWords(new TreeMap<>()));
  }

  private static Map<String, Integer> countWords(Map<String, Integer> counts) {
    for (String word : "to be or not to be that is the question".split(" ")) {
      counts.merge(word, 1, Integer::sum);
    }
    return counts;
  }
}
