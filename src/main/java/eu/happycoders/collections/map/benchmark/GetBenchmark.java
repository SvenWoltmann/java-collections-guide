package eu.happycoders.collections.map.benchmark;

import java.util.Map;
import java.util.Random;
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
 * Calls {@code get()} with a key that the map contains, on six implementations of {@link Map} that
 * hold the same entries.
 *
 * <p>Every lookup uses a string of its own that is equal to the stored key, not the stored object
 * itself, so that {@code equals()} cannot stop at the reference comparison. The lookup strings are
 * reused, so their hash codes are computed once and cached after that, as for a key that a program
 * holds on to.
 *
 * <p>The lookups follow a fixed random sequence of 1,048,576 draws. A short repeating sequence
 * would let the branch predictor learn the path through a tree.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(
    value = 2,
    jvmArgsAppend = {"-Xms4g", "-Xmx4g", "-XX:+AlwaysPreTouch"})
@State(Scope.Benchmark)
public class GetBenchmark {

  private static final int LOOKUPS = 1 << 20;

  @Param private MapType mapType;

  @Param({"100", "10000", "1000000"})
  private int size;

  private Map<String, Integer> map;

  private String[] lookupKeys;

  private int nextLookup;

  @Setup
  public void setUp() {
    map = mapType.createMap(Keys.createEntries(size));

    // One lookup string per key, drawn 1,048,576 times
    String[] keys = new String[size];
    for (int i = 0; i < size; i++) {
      keys[i] = Keys.create(i);
    }

    lookupKeys = new String[LOOKUPS];
    Random random = new Random(4711);
    for (int i = 0; i < LOOKUPS; i++) {
      lookupKeys[i] = keys[random.nextInt(size)];
    }
  }

  @Benchmark
  public Integer get() {
    String key = lookupKeys[nextLookup];
    nextLookup = (nextLookup + 1) & (LOOKUPS - 1);
    return map.get(key);
  }
}
