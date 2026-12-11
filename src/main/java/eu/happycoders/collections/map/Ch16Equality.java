package eu.happycoders.collections.map;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public class Ch16Equality {

  static void main() {
    System.out.println("== Same entries, different classes");
    Map<String, Integer> hashMap = new HashMap<>();
    hashMap.put("to", 2);
    hashMap.put("be", 2);
    hashMap.put("or", 1);
    Map<String, Integer> treeMap = new TreeMap<>(hashMap);
    Map<String, Integer> fixed = Map.of("or", 1, "be", 2, "to", 2);

    System.out.println(hashMap.equals(treeMap));
    System.out.println(treeMap.equals(fixed));
    System.out.println(fixed.equals(hashMap));
    System.out.println(hashMap.hashCode() + " " + treeMap.hashCode() + " " + fixed.hashCode());

    System.out.println("== A comparator that is not consistent with equals()");
    Map<String, Integer> ignoringCase = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    ignoringCase.put("To", 2);
    Map<String, Integer> lowerCase = new HashMap<>();
    lowerCase.put("to", 2);

    System.out.println(lowerCase.equals(ignoringCase));
    System.out.println(ignoringCase.equals(lowerCase));
  }
}
