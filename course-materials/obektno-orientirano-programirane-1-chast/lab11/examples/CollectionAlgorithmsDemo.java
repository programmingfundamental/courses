import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class CollectionAlgorithmsDemo {
    public static void main(String[] args) {
        List<Integer> values = new ArrayList<>(List.of(30, 10, 20, 20));
        System.out.println("Min: " + Collections.min(values));
        System.out.println("Max: " + Collections.max(values));
        System.out.println("Frequency of 20: " + Collections.frequency(values, 20));
        System.out.println("Frequency of 99: " + Collections.frequency(values, 99));

        Collections.reverse(values);
        System.out.println("Reversed: " + values);
        Collections.swap(values, 0, 3);
        System.out.println("Swapped: " + values);

        List<Integer> before = new ArrayList<>(values);
        Collections.shuffle(values, new Random(7));
        List<Integer> sortedBefore = new ArrayList<>(before);
        List<Integer> sortedAfter = new ArrayList<>(values);
        Collections.sort(sortedBefore);
        Collections.sort(sortedAfter);
        System.out.println("Shuffle preserves elements: " + sortedBefore.equals(sortedAfter));

        List<String> words = List.of("pear", "fig", "banana");
        System.out.println("Longest: " + Collections.max(words, Comparator.comparingInt(String::length)));
        List<Integer> empty = new ArrayList<>();
        System.out.println("Empty minimum: " + (empty.isEmpty() ? "none" : Collections.min(empty)));
    }
}
