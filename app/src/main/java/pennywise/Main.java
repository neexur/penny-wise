package pennywise;

/**
 * Entry point of PennyWise.
 * Normal start: opens the phone-shaped window as usual.
 * With --screenshot <file.png>: opens without taking focus, waits for the
 * UI to settle, saves the window's picture to the file and exits.
 */
public class Main {
    public static void main(String[] args) {
        String shot = null;
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equalsIgnoreCase("--screenshot")) shot = args[i + 1];
        }
        java.io.File home;
        if (shot != null) {
            home = new java.io.File("build", "pennywise-data");
        } else {
            home = new java.io.File(System.getProperty("user.home"), ".pennywise");
        }
        if (!home.exists()) home.mkdirs();
        App.AppShell.store = new Store(home.toPath());
        App.AppShell.shotPath = shot;
        if (shot != null) App.seedDemo(App.AppShell.store);
        javafx.application.Application.launch(App.class, args);
    }
}
