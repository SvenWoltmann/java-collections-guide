package eu.happycoders.collections.map;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Ch5Creating {

  static void main() {
    System.out.println("== Four ways");
    Map<String, Integer> empty = new HashMap<>();
    Map<String, Integer> fixed = Map.of("to", 2, "be", 2, "or", 1);
    Map<String, Integer> modifiable = new HashMap<>(fixed);
    Map<String, Integer> copy = Map.copyOf(modifiable);

    modifiable.put("not", 1);
    System.out.println(empty);
    System.out.println(fixed.size());
    System.out.println(modifiable);
    System.out.println(copy.size());

    System.out.println("== From a stream");
    Map<String, Integer> lengths =
        Stream.of("to", "be", "question").collect(Collectors.toMap(word -> word, String::length));
    System.out.println(new TreeMap<>(lengths));

    Map<Integer, List<String>> byLength =
        Stream.of("to", "be", "question").collect(Collectors.groupingBy(String::length));
    System.out.println(byLength);
  }
}
