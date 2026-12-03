import java.util.ArrayList;
import java.util.List;

public class ListSearchDemo {
    public static void main(String[] args) {
        List<String> names = new ArrayList<>(List.of("Ana", "Ivan", "Ana", "Maria"));
        System.out.println("Contains Ana: " + names.contains("Ana"));
        System.out.println("First Ana: " + names.indexOf("Ana"));
        System.out.println("Last Ana: " + names.lastIndexOf("Ana"));
        System.out.println("Missing: " + names.indexOf("Petar"));

        names.add(1, "Boris");
        String oldName = names.set(0, "Anna");
        System.out.println("Replaced: " + oldName);
        System.out.println("Names: " + names);

        List<Integer> numbers = new ArrayList<>(List.of(10, 20, 10, 30));
        System.out.println("Removed by index: " + numbers.remove(1));
        System.out.println("Removed by value: " + numbers.remove(Integer.valueOf(10)));
        System.out.println("Numbers: " + numbers);
        System.out.println("Empty search: " + new ArrayList<String>().indexOf("Ana"));
    }
}
