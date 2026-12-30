import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public final class Main {
    public static void main(String[] args) {
        if (args.length != 1 || !args[0].matches("[A-Za-z0-9_-]{1,32}")) {
            System.err.println("Usage: java Main <environment-label>");
            System.exit(2);
        }

        Runtime runtime = Runtime.getRuntime();
        System.out.println("Cloud VM Inspector 1.0");
        System.out.println("Environment: " + args[0]);
        System.out.println("Hostname: " + hostname());
        System.out.println("OS: " + System.getProperty("os.name"));
        System.out.println("Architecture: " + System.getProperty("os.arch"));
        System.out.println("Java runtime: " + System.getProperty("java.runtime.version"));
        System.out.println("Available processors: " + runtime.availableProcessors());
        System.out.printf(Locale.ROOT, "Maximum JVM heap: %.1f MiB%n", runtime.maxMemory() / 1048576.0);
        try {
            long usable = Files.getFileStore(Path.of(".")).getUsableSpace();
            System.out.printf(Locale.ROOT, "Usable working directory space: %.2f GiB%n", usable / 1073741824.0);
        } catch (IOException | SecurityException e) {
            System.out.println("Usable working directory space: unavailable");
        }
        System.out.println("Application execution: SUCCESS");
    }

    private static String hostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException | SecurityException e) {
            return "unavailable";
        }
    }
}
