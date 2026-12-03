import java.nio.file.*;
import java.util.List;
import java.util.zip.*;

public class PackageProject {
    public static void main(String[] args) throws Exception {
        Path root = Path.of("").toAbsolutePath().normalize();
        Path output = root.resolve("target/bank-security-assessment2-project.zip");
        Files.createDirectories(output.getParent());
        List<String> entries = List.of("pom.xml", "mvnw", "mvnw.cmd", ".mvn", ".gitignore", "README.md", "hint.md", "src", "content", "tools");
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(output))) {
            try (ZipFile student = new ZipFile(root.resolve("target/bank-security-assessment2-student.zip").toFile())) {
                for (String name : List.of("bank-security-assessment2.jar", "start.cmd", "start.sh")) {
                    zip.putNextEntry(new ZipEntry("bank-security-assessment2/" + name));
                    try (var input = student.getInputStream(student.getEntry(name))) { input.transferTo(zip); }
                    zip.closeEntry();
                }
            }
            for (String name : entries) {
                try (var files = Files.walk(root.resolve(name))) {
                    for (Path file : files.filter(Files::isRegularFile).sorted().toList()) {
                        zip.putNextEntry(new ZipEntry("bank-security-assessment2/" + root.relativize(file).toString().replace('\\','/')));
                        Files.copy(file, zip); zip.closeEntry();
                    }
                }
            }
        }
        System.out.println("Created source project with instructor notes: " + output);
    }
}
