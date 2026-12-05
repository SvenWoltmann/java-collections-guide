package eu.happycoders.collections.hashset;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Ch10Converting {

  static void main() {
    System.out.println("== List and set");
    List<String> list = List.of("to", "be", "or", "not", "to", "be");
    Set<String> set = new HashSet<>(list);
    System.out.println(set);
    List<String> back = new ArrayList<>(set);
    System.out.println(back);
    List<String> fixed = List.copyOf(set);
    System.out.println(fixed);

    System.out.println("== Array and set");
    String[] array = {"to", "be", "or", "not", "to", "be"};
    Set<String> fromArray = new HashSet<>(Arrays.asList(array));
    System.out.println(fromArray);
    try {
      Set.of(array);
    } catch (IllegalArgumentException e) {
      System.out.println(e);
    }
    String[] toArray = fromArray.toArray(String[]::new);
    System.out.println(Arrays.toString(toArray));

    System.out.println("== Removing duplicates");
    List<String> words = List.of("to", "be", "or", "not", "to", "be", "that", "is");
    System.out.println(new ArrayList<>(new HashSet<>(words)));
    System.out.println(new ArrayList<>(new LinkedHashSet<>(words)));
    System.out.println(words.stream().distinct().toList());
  }
}
