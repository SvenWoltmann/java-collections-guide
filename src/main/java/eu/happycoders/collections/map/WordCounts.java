package eu.happycoders.collections.map;

import java.util.Map;

/** The data of the examples: how often each word occurs in the most famous line of Hamlet. */
final class WordCounts {

  static final String LINE = "to be or not to be that is the question";

  private WordCounts() {}

  /** Counts the words of {@link #LINE} in the given map and returns it. */
  static <M extends Map<String, Integer>> M countInto(M counts) {
    for (String word : LINE.split(" ")) {
      counts.merge(word, 1, Integer::sum);
    }
    return counts;
  }
}
