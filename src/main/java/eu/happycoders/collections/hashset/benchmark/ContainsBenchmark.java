package eu.happycoders.collections.hashset.benchmark;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.IntFunction;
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
 * Calls {@code contains()} on a {@link HashSet} and on an {@link ArrayList} holding the same
 * elements - once for an element the collection contains, once for one it does not contain.
 *
 * <p>The collections hold the elements with the even IDs 0, 2, 4, ...; the missing elements are
 * those with the odd IDs in between. {@code STRING} and {@code INTEGER} number their elements
 * consecutively. For the integers that is the best case of a hash table: every element has a bucket
 * to itself, and every missing element finds an empty bucket. {@code RANDOM_STRING} and {@code
 * RANDOM_INTEGER} scatter the IDs first, so that the elements share buckets as often as chance has
 * it.
 *
 * <p>Every lookup uses an object of its own that is equal to the stored element, not the stored
 * object itself, so that {@code equals()} cannot stop at the reference comparison.
 *
 * <p>The lookups follow a fixed random sequence of 131,072 draws. A short repeating sequence would
 * let the branch predictor learn at which position the list search ends.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(
    value = 2,
    jvmArgsAppend = {"-Xms4g", "-Xmx4g", "-XX:+AlwaysPreTouch"})
@State(Scope.Benchmark)
public class ContainsBenchmark {

  private static final int LOOKUPS = 1 << 17;

  /** The kinds of elements: strings and boxed integers, numbered consecutively or scattered. */
  public enum ElementType {
    STRING(id -> "element-" + (1_000 + id)),
    INTEGER(id -> 1_000 + id),
    RANDOM_STRING(id -> "element-" + Integer.toUnsignedString(scatter(id), 36)),
    // ID + 1: scatter(0) is 0, and Integer.valueOf(0) would return the same cached object for the
    // stored element and for the lookup.
    RANDOM_INTEGER(id -> scatter(id + 1));

    private final IntFunction<Object> factory;

    ElementType(IntFunction<Object> factory) {
      this.factory = factory;
    }

    Object createElement(int id) {
      return factory.apply(id);
    }

    /**
     * The finalizer of MurmurHash3: maps every {@code int} to another {@code int}, no two to the
     * same one - different IDs stay different elements.
     */
    private static int scatter(int id) {
      int h = id;
      h ^= h >>> 16;
      h *= 0x85ebca6b;
      h ^= h >>> 13;
      h *= 0xc2b2ae35;
      h ^= h >>> 16;
      return h;
    }
  }

  @Param private ElementType elementType;

  @Param({"2", "4", "8", "16", "64", "1000", "100000"})
  private int size;

  private Set<Object> hashSet;
  private List<Object> arrayList;

  private Object[] existingElements;
  private Object[] missingElements;

  private int nextLookup;

  @Setup
  public void setUp() {
    hashSet = new HashSet<>();
    arrayList = new ArrayList<>();
    for (int i = 0; i < size; i++) {
      hashSet.add(elementType.createElement(2 * i));
      arrayList.add(elementType.createElement(2 * i));
    }

    // One lookup object per element, drawn 131,072 times
    Object[] existing = new Object[size];
    Object[] missing = new Object[size];
    for (int i = 0; i < size; i++) {
      existing[i] = elementType.createElement(2 * i);
      missing[i] = elementType.createElement(2 * i + 1);
    }

    existingElements = new Object[LOOKUPS];
    missingElements = new Object[LOOKUPS];
    Random random = new Random(4711);
    for (int i = 0; i < LOOKUPS; i++) {
      existingElements[i] = existing[random.nextInt(size)];
      missingElements[i] = missing[random.nextInt(size)];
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

  @Benchmark
  public boolean arrayListExisting() {
    return arrayList.contains(nextOf(existingElements));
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
