import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

public class ListExtrasDemo {
    public static void main(String[] args) {
        List<String> fixed = List.of("Ana", "Ivan");
        List<String> editable = new ArrayList<>(fixed);
        List<String> snapshot = List.copyOf(editable);
        editable.set(0, "Maria");
        System.out.println("Original: " + fixed);
        System.out.println("Snapshot: " + snapshot);

        ListIterator<String> iterator = editable.listIterator();
        while (iterator.hasNext()) {
            if (iterator.next().equals("Ivan")) {
                iterator.set("Ivo");
            }
        }
        iterator.add("Georgi");
        List<String> backwards = new ArrayList<>();
        while (iterator.hasPrevious()) {
            backwards.add(iterator.previous());
        }
        System.out.println("Edited: " + editable);
        System.out.println("Backwards: " + backwards);
    }
}
