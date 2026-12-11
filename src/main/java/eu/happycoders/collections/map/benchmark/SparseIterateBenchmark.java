package eu.happycoders.collections.map.benchmark;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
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
 * Iterates over {@code entrySet()} of a {@link HashMap} and of a {@link LinkedHashMap} whose tables
 * have room for sixteen times as many entries as they hold: the {@code HashMap} walks its table,
 * the {@code LinkedHashMap} the list through its entries. The result is the time for the whole map;
 * divide it by {@code size} and compare it with {@link IterateBenchmark}, where the tables are as
 * large as filling the maps left them.
 *
 * <p>The map type is a parameter and not a benchmark method each, so that a forked JVM sees one map
 * class only, as in {@code IterateBenchmark}.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(
    value = 2,
    jvmArgsAppend = {"-Xms4g", "-Xmx4g", "-XX:+AlwaysPreTouch"})
@State(Scope.Benchmark)
public class SparseIterateBenchmark {

  private static final int SPARSE_FACTOR = 16;

  /** The two map classes, each created with room for {@code SPARSE_FACTOR * size} entries. */
  public enum SparseMapType {
    HASH_MAP,
    LINKED_HASH_MAP;

    Map<String, Integer> createMap(int size) {
      return this == HASH_MAP
          ? HashMap.newHashMap(SPARSE_FACTOR * size)
          : LinkedHashMap.newLinkedHashMap(SPARSE_FACTOR * size);
    }
  }

  @Param private SparseMapType mapType;

  @Param({"100", "10000", "1000000"})
  private int size;

  private Map<String, Integer> map;

  @Setup
  public void setUp() {
    map = mapType.createMap(size);
    for (Map.Entry<String, Integer> entry : Keys.createEntries(size).entrySet()) {
      map.put(entry.getKey(), entry.getValue());
    }
  }

  @Benchmark
  public long entrySet() {
    long sum = 0;
    for (Map.Entry<String, Integer> entry : map.entrySet()) {
      sum += entry.getValue();
    }
    return sum;
  }
}
