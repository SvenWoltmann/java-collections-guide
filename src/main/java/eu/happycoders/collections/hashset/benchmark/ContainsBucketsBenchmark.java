package eu.happycoders.collections.hashset.benchmark;

import eu.happycoders.collections.hashset.benchmark.ContainsBenchmark.ElementType;
import java.util.ArrayList;
import java.util.Arrays;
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
 * {@code contains()} on a {@link HashSet} of scattered integers - to find out why {@link
 * ContainsBenchmark} needs 2.6 ns while every element has a bucket to itself and 4 to 6 ns once
 * elements share buckets.
 *
 * <p>{@code buckets} decides how the elements lie in the table:
 *
 * <ul>
 *   <li>{@code SHARED} - as chance has it, like {@code RANDOM_INTEGER} in {@code
 *       ContainsBenchmark}: some buckets hold two or more elements, and a missing element finds an
 *       empty bucket in some lookups and an occupied one in others.
 *   <li>{@code OWN} - only elements that get a bucket to themselves; every missing element is one
 *       that lands in an occupied bucket. Every lookup then takes the same path through {@code
 *       HashMap.getNode()}.
 * </ul>
 *
 * <p>{@code order} decides the sequence of the lookups: {@code RANDOM} draws 131,072 times, {@code
 * REPEATING} goes through the elements in one fixed order again and again - a pattern that the
 * branch predictor can learn if it is short enough.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(
    value = 2,
    jvmArgsAppend = {"-Xms4g", "-Xmx4g", "-XX:+AlwaysPreTouch"})
@State(Scope.Benchmark)
public class ContainsBucketsBenchmark {

  private static final int LOOKUPS = 1 << 17;

  /** How the elements lie in the table. */
  public enum Buckets {
    SHARED,
    OWN
  }

  /** The sequence of the lookups. */
  public enum Order {
    RANDOM,
    REPEATING
  }

  @Param({"16", "64", "1000"})
  private int size;

  @Param private Buckets buckets;

  @Param private Order order;

  private Set<Object> hashSet;

  private Object[] existingElements;
  private Object[] missingElements;

  private int nextLookup;

  @Setup
  public void setUp() {
    List<Integer> existingIds = new ArrayList<>();
    List<Integer> missingIds = new ArrayList<>();
    if (buckets == Buckets.SHARED) {
      for (int i = 0; i < size; i++) {
        existingIds.add(2 * i);
        missingIds.add(2 * i + 1);
      }
    } else {
      chooseIdsWithOwnBuckets(existingIds, missingIds);
    }

    hashSet = new HashSet<>();
    Object[] existing = new Object[size];
    Object[] missing = new Object[size];
    for (int i = 0; i < size; i++) {
      hashSet.add(ElementType.RANDOM_INTEGER.createElement(existingIds.get(i)));
      existing[i] = ElementType.RANDOM_INTEGER.createElement(existingIds.get(i));
      missing[i] = ElementType.RANDOM_INTEGER.createElement(missingIds.get(i));
    }
    Collections.shuffle(Arrays.asList(existing), new Random(4712));

    existingElements = new Object[LOOKUPS];
    missingElements = new Object[LOOKUPS];
    Random random = new Random(4711);
    for (int i = 0; i < LOOKUPS; i++) {
      int existingIndex = order == Order.RANDOM ? random.nextInt(size) : i % size;
      int missingIndex = order == Order.RANDOM ? random.nextInt(size) : i % size;
      existingElements[i] = existing[existingIndex];
      missingElements[i] = missing[missingIndex];
    }
  }

  /**
   * Goes through the IDs 0, 1, 2, ... and takes an ID as an existing element if its bucket is still
   * free, and as a missing element if its bucket is already occupied.
   */
  private void chooseIdsWithOwnBuckets(List<Integer> existingIds, List<Integer> missingIds) {
    int capacity = 16;
    while (size > 0.75 * capacity) {
      capacity *= 2;
    }

    boolean[] occupied = new boolean[capacity];
    for (int id = 0; existingIds.size() < size || missingIds.size() < size; id++) {
      int hashCode = ElementType.RANDOM_INTEGER.createElement(id).hashCode();
      int bucket = (hashCode ^ (hashCode >>> 16)) & (capacity - 1); // as HashMap.hash() does
      if (!occupied[bucket] && existingIds.size() < size) {
        occupied[bucket] = true;
        existingIds.add(id);
      } else if (occupied[bucket] && missingIds.size() < size) {
        missingIds.add(id);
      }
    }
  }

  @Benchmark
  public boolean hashSetExisting() {
    return hashSet.contains(nextOf(existingElements));
  }

  @Benchmark
  public boolean hashSetMissing() {
    return hashSet.contains(nextOf(missingElements));
  }

  private Object nextOf(Object[] elements) {
    Object element = elements[nextLookup];
    nextLookup = (nextLookup + 1) & (LOOKUPS - 1);
    return element;
  }
}
