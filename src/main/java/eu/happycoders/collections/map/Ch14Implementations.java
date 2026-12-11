package eu.happycoders.collections.map;

import java.time.DayOfWeek;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.Supplier;

public class Ch14Implementations {

  static void main() throws InterruptedException {
    System.out.println("== LinkedHashMap in access order");
    Map<String, Integer> accessOrder = new LinkedHashMap<>(16, 0.75f, true);
    accessOrder.put("to", 2);
    accessOrder.put("be", 2);
    accessOrder.put("or", 1);
    accessOrder.get("to");
    System.out.println(accessOrder);

    System.out.println("== EnumMap");
    Map<DayOfWeek, Integer> hours = new EnumMap<>(DayOfWeek.class);
    hours.put(DayOfWeek.FRIDAY, 6);
    hours.put(DayOfWeek.MONDAY, 8);
    System.out.println(hours);

    System.out.println("== IdentityHashMap");
    String first = new String("to");
    String second = new String("to");
    Map<String, Integer> byEquals = new HashMap<>();
    byEquals.put(first, 1);
    byEquals.put(second, 2);
    Map<String, Integer> byIdentity = new IdentityHashMap<>();
    byIdentity.put(first, 1);
    byIdentity.put(second, 2);
    System.out.println(byEquals);
    System.out.println(byIdentity);
    System.out.println(byIdentity.get("to"));

    System.out.println("== WeakHashMap");
    Map<Object, String> weak = new WeakHashMap<>();
    Object key = new Object();
    weak.put(key, "collected with its key");
    weak.put("literal", "stays");
    System.out.println(weak.size());
    key = null;
    for (int attempt = 0; attempt < 50 && weak.size() > 1; attempt++) {
      System.gc();
      Thread.sleep(20);
    }
    System.out.println(weak);

    System.out.println("== null as key and value");
    nulls("HashMap", HashMap::new, "to");
    nulls("LinkedHashMap", LinkedHashMap::new, "to");
    nulls("TreeMap", TreeMap::new, "to");
    nulls(
        "TreeMap with nullsFirst()",
        () -> new TreeMap<>(Comparator.nullsFirst(Comparator.naturalOrder())),
        "to");
    nulls("EnumMap", () -> new EnumMap<>(DayOfWeek.class), DayOfWeek.MONDAY);
    nulls("IdentityHashMap", IdentityHashMap::new, "to");
    nulls("WeakHashMap", WeakHashMap::new, "to");
    nulls("ConcurrentHashMap", ConcurrentHashMap::new, "to");
    nulls("ConcurrentSkipListMap", ConcurrentSkipListMap::new, "to");
    nulls("Hashtable", Hashtable::new, "to");
  }

  private static <K> void nulls(String name, Supplier<Map<K, Integer>> factory, K key) {
    System.out.printf(
        "%-26s null key: %-22s null value: %s%n",
        name,
        attempt(() -> factory.get().put(null, 1)),
        attempt(() -> factory.get().put(key, null)));
  }

  private static String attempt(Runnable put) {
    try {
      put.run();
      return "yes";
    } catch (NullPointerException e) {
      return "NullPointerException";
    }
  }
}
