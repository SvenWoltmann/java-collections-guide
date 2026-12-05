package eu.happycoders.collections.hashset;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Ch8Removing {

  static void main() {
    Set<String> words =
        new HashSet<>(List.of("to", "be", "or", "not", "that", "is", "the", "question"));
    System.out.println(words.remove("or"));
    System.out.println(words.remove("or"));
    System.out.println(words.removeIf(word -> word.length() == 2));
    System.out.println(words);
    words.clear();
    System.out.println(words + " " + words.isEmpty());
  }
}
