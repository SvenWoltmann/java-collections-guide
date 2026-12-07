package eu.happycoders.collections.hashset;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Creating a {@link HashSet}. The sets are filled from {@code List.of()}, not from {@code
 * Set.of()}: {@code Set.of()} hands out its elements in an order that can change from one program
 * to the next, and for elements in the same bucket that order would decide the printed order.
 */
public class Ch4Creating {

  static void main() {
    System.out.println("== With elements");
    Set<String> words = new HashSet<>(List.of("to", "be", "or", "not"));
    words.add("that");
    System.out.println(words);

    System.out.println("== Set.of() alone");
    Set<String> fixed = Set.of("to", "be", "or", "not");
    try {
      fixed.add("that");
    } catch (UnsupportedOperationException e) {
      System.out.println("add(): " + e);
    }
    try {
      Set.of("to", "be", "to");
    } catch (IllegalArgumentException e) {
      System.out.println("duplicate: " + e);
    }
    try {
      Set.of("to", null);
    } catch (NullPointerException e) {
      System.out.println("null: " + e);
    }

    System.out.println("== Copy");
    Set<String> original = new HashSet<>(List.of("to", "be", "or", "not"));
    Set<String> copy = new HashSet<>(original);
    original.add("that");
    copy.remove("or");
    System.out.println(original);
    System.out.println(copy);

    System.out.println("== Numbers");
    Set<Integer> numbers = new HashSet<>();
    numbers.add(42);
    numbers.add(7);
    System.out.println(numbers.contains(42));

    System.out.println("== From a stream");
    Set<String> fromStream =
        Stream.of("to", "be", "or", "not", "to", "be").collect(Collectors.toSet());
    System.out.println(fromStream + " " + fromStream.getClass().getName());
    HashSet<String> hashSet =
        Stream.of("to", "be", "or", "not", "to", "be")
            .collect(Collectors.toCollection(HashSet::new));
    System.out.println(hashSet);
  }
}
