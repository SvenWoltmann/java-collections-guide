package eu.happycoders.collections.hashset;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Ch6Adding {

  static void main() {
    System.out.println("== add()");
    Set<String> words = new HashSet<>();
    System.out.println(words.add("to"));
    System.out.println(words.add("be"));
    System.out.println(words.add("to"));
    System.out.println(words);

    System.out.println("== The first duplicate");
    Set<String> seen = new HashSet<>();
    for (String word : "to be or not to be that is the question".split(" ")) {
      if (!seen.add(word)) {
        System.out.println("first duplicate: " + word);
        break;
      }
    }

    System.out.println("== The old object stays");
    Set<String> objects = new HashSet<>();
    String first = new String("to");
    String second = new String("to");
    objects.add(first);
    objects.add(second);
    for (String word : objects) {
      System.out.println((word == first) + " " + (word == second));
    }

    System.out.println("== addAll()");
    Set<String> more = new HashSet<>(List.of("to", "be"));
    System.out.println(more.addAll(List.of("or", "not", "to")));
    System.out.println(more.addAll(List.of("to", "be")));
    System.out.println(more);
  }
}
