package eu.happycoders.collections.hashset.benchmark;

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
 * Calls {@code removeAll()} on a {@link HashSet} of {@code size} integers - with an {@link
 * ArrayList} that holds one element fewer than the set, with an {@code ArrayList} that holds as
 * many, and with a second {@code HashSet} that holds as many.
 *
 * <p>{@code AbstractSet.removeAll()} decides by the two sizes: if the set is larger than the
 * argument, it removes the argument's elements one by one; otherwise it iterates over the set and
 * calls {@code contains()} on the argument - a linear search if the argument is a list.
 *
 * <p>{@code removeAll()} changes the set, so every invocation works on a fresh copy. {@code
 * copyOnly()} measures the copy alone; subtract it from the other results.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(
    value = 2,
    jvmArgsAppend = {"-Xms4g", "-Xmx4g", "-XX:+AlwaysPreTouch"})
@State(Scope.Benchmark)
public class RemoveAllBenchmark {

  @Param({"1000", "10000", "100000"})
  private int size;

  private Set<Integer> set;

  private List<Integer> listOneShorter;
  private List<Integer> listSameSize;
  private Set<Integer> setSameSize;

  @Setup
  public void setUp() {
    set = new HashSet<>();
    List<Integer> elements = new ArrayList<>();
    for (int i = 0; i < size; i++) {
      // Objects of their own, outside the cache of Integer.valueOf()
      set.add(1_000 + i);
      elements.add(1_000 + i);
    }
    Collections.shuffle(elements, new Random(4711));

    listSameSize = new ArrayList<>(elements);
    listOneShorter = new ArrayList<>(elements.subList(0, size - 1));
    setSameSize = new HashSet<>(elements);
  }

  @Benchmark
  public Set<Integer> copyOnly() {
    return new HashSet<>(set);
  }

  @Benchmark
  public Set<Integer> removeAllListOneShorter() {
    Set<Integer> copy = new HashSet<>(set);
    copy.removeAll(listOneShorter);
    return copy;
  }

  @Benchmark
  public Set<Integer> removeAllListSameSize() {
    Set<Integer> copy = new HashSet<>(set);
    copy.removeAll(listSameSize);
    return copy;
  }

  @Benchmark
  public Set<Integer> removeAllSetSameSize() {
    Set<Integer> copy = new HashSet<>(set);
    copy.removeAll(setSameSize);
    return copy;
  }
}
