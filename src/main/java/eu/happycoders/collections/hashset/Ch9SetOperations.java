package eu.happycoders.collections.hashset;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Ch9SetOperations {

  static void main() {
    Set<String> first = words("to be or not to be that is the question");
    Set<String> second = words("whether 'tis nobler in the mind to suffer");

    System.out.println("== Union, intersection, difference");
    Set<String> union = new HashSet<>(first);
    union.addAll(second);
    System.out.println(union);

    Set<String> intersection = new HashSet<>(first);
    intersection.retainAll(second);
    System.out.println(intersection);

    Set<String> difference = new HashSet<>(first);
    difference.removeAll(second);
    System.out.println(difference);

    System.out.println("== Symmetric difference");
    Set<String> symmetric = new HashSet<>(union);
    symmetric.removeAll(intersection);
    System.out.println(symmetric);

    System.out.println("== Subset, disjoint");
    System.out.println(first.containsAll(intersection));
    System.out.println(Collections.disjoint(first, second));
    System.out.println(Collections.disjoint(first, Set.of("whether", "nobler")));

    System.out.println("== With streams");
    List<String> common = first.stream().filter(second::contains).sorted().toList();
    System.out.println(common);
  }

  private static Set<String> words(String line) {
    return new HashSet<>(List.of(line.split(" ")));
  }
}
