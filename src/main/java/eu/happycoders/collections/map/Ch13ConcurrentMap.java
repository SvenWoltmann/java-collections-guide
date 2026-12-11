package eu.happycoders.collections.map;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Two threads count the same word 100,000 times each in a {@link ConcurrentHashMap}: first with
 * {@code get()} followed by {@code put()}, then with {@code merge()}. The map is thread-safe in
 * both cases, but only {@code merge()} reads and writes in one atomic step. The result of the first
 * variant differs from run to run.
 */
public class Ch13ConcurrentMap {

  private static final int INCREMENTS_PER_THREAD = 100_000;

  static void main() throws InterruptedException {
    for (int run = 1; run <= 5; run++) {
      System.out.println(
          "get() and put(): " + count(counts -> counts.put("to", counts.get("to") + 1)));
    }
    System.out.println("merge():         " + count(counts -> counts.merge("to", 1, Integer::sum)));

    System.out.println("== putIfAbsent()");
    Map<String, Integer> counts = new ConcurrentHashMap<>();
    System.out.println(counts.putIfAbsent("to", 1));
    System.out.println(counts.putIfAbsent("to", 2));
    System.out.println(counts);
  }

  private static int count(Consumer<Map<String, Integer>> increment) throws InterruptedException {
    Map<String, Integer> counts = new ConcurrentHashMap<>();
    counts.put("to", 0);
    Runnable task =
        () -> {
          for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
            increment.accept(counts);
          }
        };
    Thread first = Thread.ofPlatform().start(task);
    Thread second = Thread.ofPlatform().start(task);
    first.join();
    second.join();
    return counts.get("to");
  }
}
