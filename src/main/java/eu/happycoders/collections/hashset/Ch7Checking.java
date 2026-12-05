package eu.happycoders.collections.hashset;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Ch7Checking {

  static void main() {
    Set<String> words = new HashSet<>(List.of("to", "be", "or", "not"));
    System.out.println(words.contains("be"));
    System.out.println(words.contains("Be"));
    System.out.println(words.containsAll(List.of("to", "be")));
    System.out.println(words.containsAll(List.of("to", "be", "that")));
    System.out.println(words.size());
    System.out.println(words.isEmpty());
  }
}
