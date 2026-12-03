import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class BinarySearchDemo {
    public static void main(String[] args) {
        List<Integer> numbers = new ArrayList<>(List.of(40, 20, 10, 30, 20));
        Collections.sort(numbers);
        System.out.println("Sorted: " + numbers);
        System.out.println("Found 30: " + Collections.binarySearch(numbers, 30));

        int result = Collections.binarySearch(numbers, 25);
        System.out.println("Missing 25: " + result);
        if (result < 0) {
            int insertionPoint = -result - 1;
            System.out.println("Insertion point: " + insertionPoint);
            numbers.add(insertionPoint, 25);
        }
        System.out.println("After insertion: " + numbers);
        System.out.println("Empty search: " + Collections.binarySearch(new ArrayList<Integer>(), 25));

        List<String> words = new ArrayList<>(List.of("banana", "fig", "pear"));
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        words.sort(byLength);
        int position = Collections.binarySearch(words, "kiwi", byLength);
        System.out.println("Words: " + words);
        System.out.println("Same length as kiwi: " + words.get(position));
        System.out.println("Contains kiwi: " + words.contains("kiwi"));
    }
}
