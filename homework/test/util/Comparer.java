import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        String file1 = Files.readString(Path.of(args[0])).trim();
        String file2 = Files.readString(Path.of(args[1])).trim();

        if (!file1.equals(file2)) {
            System.exit(1);
        }
    }
}