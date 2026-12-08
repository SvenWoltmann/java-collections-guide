package eu.happycoders.collections.hashset;

import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class Ch11Iterating {

  static void main() {
    Set<String> words = new HashSet<>(List.of("to", "be", "or", "not"));

    System.out.println("== for-each");
    for (String word : words) {
      System.out.print(word + " ");
    }
    System.out.println();

    System.out.println("== forEach()");
    words.forEach(word -> System.out.print(word.toUpperCase() + " "));
    System.out.println();

    System.out.println("== Iterator");
    Iterator<String> iterator = words.iterator();
    while (iterator.hasNext()) {
      System.out.print(iterator.next());
      if (iterator.hasNext()) {
        System.out.print(" / ");
      }
    }
    System.out.println();

    System.out.println("== Stream");
    String joined = words.stream().collect(Collectors.joining(", "));
    System.out.println(joined);

    System.out.println("== remove() in a for-each loop");
    Set<String> shortWords =
        new HashSet<>(List.of("to", "be", "or", "not", "that", "is", "the", "question"));
    try {
      for (String word : shortWords) {
        if (word.length() == 2) {
          shortWords.remove(word);
        }
      }
    } catch (ConcurrentModificationException e) {
      System.out.println(e);
    }
    System.out.println(shortWords);

    System.out.println("== removeIf()");
    Set<String> a =
        new HashSet<>(List.of("to", "be", "or", "not", "that", "is", "the", "question"));
    a.removeIf(word -> word.length() == 2);
    System.out.println(a);

    System.out.println("== Iterator.remove()");
    Set<String> b =
        new HashSet<>(List.of("to", "be", "or", "not", "that", "is", "the", "question"));
    Iterator<String> it = b.iterator();
    while (it.hasNext()) {
      if (it.next().length() == 2) {
        it.remove();
      }
    }
    System.out.println(b);
  }
}
