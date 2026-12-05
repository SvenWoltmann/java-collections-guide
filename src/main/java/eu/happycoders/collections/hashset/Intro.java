package eu.happycoders.collections.hashset;

import java.util.HashSet;
import java.util.Set;

public class Intro {

  static void main() {
    Set<String> words = new HashSet<>();
    for (String word : "to be or not to be that is the question".split(" ")) {
      words.add(word);
    }

    System.out.println(words.size());
    System.out.println(words.contains("be"));
    System.out.println(words.contains("whether"));
    System.out.println(words);
  }
}
