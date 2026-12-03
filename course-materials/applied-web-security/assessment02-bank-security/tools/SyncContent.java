import java.nio.file.*;
import java.util.Arrays;
public class SyncContent {
    public static void main(String[] args)throws Exception {
        Path source=Path.of("content/assignment.json"),output=Path.of("src/main/resources/assignment.json");
        if(Arrays.asList(args).contains("--check")){
            if(!Files.exists(output)||!Arrays.equals(Files.readAllBytes(source),Files.readAllBytes(output)))throw new IllegalStateException("Run java tools/SyncContent.java");
            System.out.println("PASS: assignment is synchronized.");
        }else{Files.copy(source,output,StandardCopyOption.REPLACE_EXISTING);System.out.println("Synchronized assignment.");}
    }
}
