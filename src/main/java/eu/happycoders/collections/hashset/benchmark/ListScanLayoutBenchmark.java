package eu.happycoders.collections.hashset.benchmark;

import eu.happycoders.collections.hashset.benchmark.ContainsBenchmark.ElementType;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

/**
 * {@code contains()} for a missing string on an {@link ArrayList} - the search compares every
 * element. {@link ContainsBenchmark} needs 3.4 times as long for 100,000 scattered strings as for
 * consecutively numbered ones; this benchmark separates what the strings contain from where they
 * lie in the heap.
 *
 * <p>{@code content} decides what the strings contain:
 *
 * <ul>
 *   <li>{@code CONSECUTIVE} - "element-1000", "element-1002", ...: neighbours in the list have the
 *       same length (apart from the steps to five and to six digits).
 *   <li>{@code SCATTERED} - "element-" and a scattered number in base 36: half of the strings have
 *       14 characters, the other half 15, without a pattern. {@code String.equals()} ends at the
 *       length comparison for some elements and at the characters for others.
 *   <li>{@code SCATTERED_SAME_LENGTH} - the same number padded to seven digits: all strings have 15
 *       characters.
 * </ul>
 *
 * <p>{@code layout} decides where the strings of the list lie:
 *
 * <ul>
 *   <li>{@code AS_CREATED} - as in {@code ContainsBenchmark}: every string of the list is created
 *       between a string for a {@code HashSet} and, for the scattered strings, the temporary
 *       objects that building the string leaves behind.
 *   <li>{@code DENSE} - the strings of the list are created again, one directly after the other,
 *       with nothing in between.
 *   <li>{@code AFTER_GC} - {@code AS_CREATED}, followed by {@code System.gc()}: the full collection
 *       moves the live objects together and keeps their order.
 *   <li>{@code SHUFFLED} - {@code AS_CREATED}, with the list in random order: the search jumps
 *       through the heap.
 * </ul>
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(
    value = 2,
    jvmArgsAppend = {"-Xms4g", "-Xmx4g", "-XX:+AlwaysPreTouch"})
@State(Scope.Benchmark)
public class ListScanLayoutBenchmark {

  private static final int LOOKUPS = 1 << 17;

  /** Where the strings of the list lie in the heap. */
  public enum Layout {
    AS_CREATED,
    DENSE,
    AFTER_GC,
    SHUFFLED
  }

  /** What the strings contain. */
  public enum Content {
    CONSECUTIVE,
    SCATTERED,
    SCATTERED_SAME_LENGTH;

    Object createElement(int id) {
      return switch (this) {
        case CONSECUTIVE -> ElementType.STRING.createElement(id);
        case SCATTERED -> ElementType.RANDOM_STRING.createElement(id);
        case SCATTERED_SAME_LENGTH -> {
          String scattered = (String) ElementType.RANDOM_STRING.createElement(id);
          String number = scattered.substring("element-".length());
          yield "element-" + "0".repeat(7 - number.length()) + number;
        }
      };
    }
  }

  @Param private Content content;

  @Param private Layout layout;

  @Param({"1000", "10000", "100000"})
  private int size;

  // Kept in a field so that its strings stay alive, as in ContainsBenchmark.
  private Set<Object> hashSet;
  private List<Object> arrayList;

  private Object[] missingElements;

  private int nextLookup;

  @Setup
  public void setUp() {
    hashSet = new HashSet<>();
    arrayList = new ArrayList<>();
    for (int i = 0; i < size; i++) {
      hashSet.add(content.createElement(2 * i));
      arrayList.add(content.createElement(2 * i));
    }

    Object[] missing = new Object[size];
    for (int i = 0; i < size; i++) {
      missing[i] = content.createElement(2 * i + 1);
    }

    missingElements = new Object[LOOKUPS];
    Random random = new Random(4711);
    for (int i = 0; i < LOOKUPS; i++) {
      missingElements[i] = missing[random.nextInt(size)];
    }

    switch (layout) {
      case AS_CREATED -> {
        // nothing to do
      }
      case DENSE -> arrayList = denseCopy(arrayList);
      case AFTER_GC -> System.gc();
      case SHUFFLED -> Collections.shuffle(arrayList, new Random(4712));
    }
  }

  private static List<Object> denseCopy(List<Object> list) {
    byte[][] bytes = new byte[list.size()][];
    for (int i = 0; i < bytes.length; i++) {
      bytes[i] = ((String) list.get(i)).getBytes(StandardCharsets.ISO_8859_1);
    }

    // Only the new string and its array are allocated per pass
    List<Object> copy = new ArrayList<>(bytes.length);
    for (byte[] stringBytes : bytes) {
      copy.add(new String(stringBytes, StandardCharsets.ISO_8859_1));
    }
    return copy;
  }

  @Benchmark
  public boolean arrayListMissing() {
    return arrayList.contains(nextOf(missingElements));
  }

  private Object nextOf(Object[] elements) {
    Object element = elements[nextLookup];
    nextLookup = (nextLookup + 1) & (LOOKUPS - 1);
    return element;
  }
}
