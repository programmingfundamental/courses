import java.util.ArrayList;
import java.util.List;

public class BulkUpdateDemo {
    public static void main(String[] args) {
        List<String> names = new ArrayList<>(List.of(" Ana ", "", "  ", "Ivan", " Ana "));
        boolean removed = names.removeIf(String::isBlank);
        names.replaceAll(String::trim);
        System.out.println("Removed blanks: " + removed);
        System.out.println("Cleaned: " + names);

        names.removeIf(name -> name.length() < 4);
        System.out.println("At least 4 characters: " + names);
        System.out.println("Removed again: " + names.removeIf(String::isBlank));

        List<String> empty = new ArrayList<>();
        empty.replaceAll(String::trim);
        System.out.println("Empty removal: " + empty.removeIf(String::isBlank));
    }
}
