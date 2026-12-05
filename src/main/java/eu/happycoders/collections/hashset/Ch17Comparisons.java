package eu.happycoders.collections.hashset;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Ch17Comparisons {

  static void main() throws InterruptedException {
    System.out.println("== HashSet in two threads");
    for (int run = 0; run < 5; run++) {
      System.out.println("HashSet: " + fill(new HashSet<>()));
    }
    for (int run = 0; run < 5; run++) {
      System.out.println("newKeySet(): " + fill(ConcurrentHashMap.newKeySet()));
    }
    for (int run = 0; run < 5; run++) {
      System.out.println(
          "synchronizedSet(): " + fill(Collections.synchronizedSet(new HashSet<>())));
    }
  }

  private static int fill(Set<Integer> set) throws InterruptedException {
    Thread first = Thread.ofPlatform().start(() -> addRange(set, 0));
    Thread second = Thread.ofPlatform().start(() -> addRange(set, 100_000));
    first.join();
    second.join();
    return set.size();
  }

  private static void addRange(Set<Integer> set, int start) {
    for (int i = start; i < start + 100_000; i++) {
      try {
        set.add(i);
      } catch (RuntimeException e) {
        System.out.println(e);
        return;
      }
    }
  }
}
