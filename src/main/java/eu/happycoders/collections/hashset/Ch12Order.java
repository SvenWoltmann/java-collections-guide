package eu.happycoders.collections.hashset;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.SequencedSet;
import java.util.Set;
import java.util.TreeSet;

public class Ch12Order {

  static void main() {
    System.out.println("== HashSet");
    Set<String> words = new HashSet<>();
    for (String word : "to be or not to be that is the question".split(" ")) {
      words.add(word);
    }
    System.out.println(words);
    for (String word : "whether 'tis nobler in the mind to suffer".split(" ")) {
      words.add(word);
    }
    System.out.println(words);

    System.out.println("== LinkedHashSet");
    SequencedSet<String> linked = new LinkedHashSet<>();
    for (String word : "to be or not to be that is the question".split(" ")) {
      linked.add(word);
    }
    System.out.println(linked);
    System.out.println(linked.getFirst() + " " + linked.getLast());
    System.out.println(linked.reversed());

    System.out.println("== TreeSet");
    Set<String> sorted = new TreeSet<>(words);
    System.out.println(sorted);

    System.out.println("== Sorted once");
    List<String> sortedList = words.stream().sorted().toList();
    System.out.println(sortedList);
  }
}
