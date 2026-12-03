import java.util.ArrayList;
import java.util.List;

public class SubListDemo {
    public static void main(String[] args) {
        List<String> names = new ArrayList<>(List.of("Ana", "Boris", "Vera", "Dana"));
        List<String> view = names.subList(1, 3);
        List<String> copy = new ArrayList<>(view);
        System.out.println("View: " + view);

        view.set(0, "Bob");
        System.out.println("Original after set: " + names);
        System.out.println("Copy: " + copy);

        view.clear();
        System.out.println("Original after clear: " + names);
        System.out.println("Copy after clear: " + copy);
        System.out.println("Empty range: " + names.subList(1, 1));
    }
}
