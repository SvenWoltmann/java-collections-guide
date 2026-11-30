package eu.happycoders.collections.hashset.benchmark;

import eu.happycoders.collections.hashset.benchmark.ContainsBenchmark.ElementType;
import java.util.ArrayList;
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
 * {@link ContainsBenchmark} for an existing string, with a lookup string that is created for every
 * call. A {@code String} stores its hash code after the first {@code hashCode()}; the lookup
 * strings of {@code ContainsBenchmark} are reused and bring theirs along. Here the {@link HashSet}
 * has to compute the hash code on every call, as it does for a string that was just read or put
 * together.
 *
 * <p>{@code newString()} measures the creation of the lookup string alone; subtract it from the
 * other two results.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(
    value = 2,
    jvmArgsAppend = {"-Xms4g", "-Xmx4g", "-XX:+AlwaysPreTouch"})
@State(Scope.Benchmark)
public class ContainsFreshStringBenchmark {

  private static final int LOOKUPS = 1 << 17;

  @Param({"2", "4", "8", "16", "64", "1000"})
  private int size;

  private Set<Object> hashSet;
  private List<Object> arrayList;

  private char[][] existingElements;

  private int nextLookup;

  @Setup
  public void setUp() {
    hashSet = new HashSet<>();
    arrayList = new ArrayList<>();
    char[][] existing = new char[size][];
    for (int i = 0; i < size; i++) {
      String element = (String) ElementType.RANDOM_STRING.createElement(2 * i);
      hashSet.add(element);
      arrayList.add(element);
      existing[i] = element.toCharArray();
    }

    existingElements = new char[LOOKUPS][];
    Random random = new Random(4711);
    for (int i = 0; i < LOOKUPS; i++) {
      existingElements[i] = existing[random.nextInt(size)];
    }
  }

  @Benchmark
  public String newString() {
    return nextString();
  }

  @Benchmark
  public boolean hashSetExisting() {
    return hashSet.contains(nextString());
  }

  @Benchmark
  public boolean arrayListExisting() {
    return arrayList.contains(nextString());
  }

  private String nextString() {
    char[] chars = existingElements[nextLookup];
    nextLookup = (nextLookup + 1) & (LOOKUPS - 1);
    return new String(chars);
  }
}
