package eu.happycoders.collections.map;

import java.util.HashMap;
import java.util.Map;

public class Ch3WhatIsAMap {

  static void main() {
    System.out.println("== Every key once, values may repeat");
    Map<String, Integer> counts = new HashMap<>();
    counts.put("to", 1);
    counts.put("be", 2);
    counts.put("to", 2);
    System.out.println(counts);
    System.out.println(counts.size());

    System.out.println("== Map vs. HashMap");
    Map<String, Integer> map = new HashMap<>();
    map.put("or", 1);
    System.out.println(map.getClass().getName());
  }
}
