package eu.happycoders.collections.hashset;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Ch13Elements {

  static class Point {
    final int x;
    final int y;

    Point(int x, int y) {
      this.x = x;
      this.y = y;
    }
  }

  record PointRecord(int x, int y) {}

  static void main() {
    System.out.println("== Without equals() and hashCode()");
    Set<Point> points = new HashSet<>();
    points.add(new Point(1, 2));
    points.add(new Point(1, 2));
    System.out.println(points.size());
    System.out.println(points.contains(new Point(1, 2)));

    Set<PointRecord> records = new HashSet<>();
    records.add(new PointRecord(1, 2));
    records.add(new PointRecord(1, 2));
    System.out.println(records.size());
    System.out.println(records.contains(new PointRecord(1, 2)));

    System.out.println("== Changing an element after add()");
    List<String> phrase = new ArrayList<>(List.of("to", "be"));
    Set<List<String>> phrases = new HashSet<>();
    phrases.add(phrase);
    phrase.add("or");

    System.out.println(phrases.contains(phrase));
    System.out.println(phrases.remove(phrase));
    for (List<String> p : phrases) {
      System.out.println(p);
    }
    System.out.println(phrases.size());

    System.out.println("== Arrays as elements");
    Set<int[]> arrays = new HashSet<>();
    arrays.add(new int[] {1, 2});
    System.out.println(arrays.contains(new int[] {1, 2}));
    Set<List<Integer>> lists = new HashSet<>();
    lists.add(List.of(1, 2));
    System.out.println(lists.contains(List.of(1, 2)));
  }
}
