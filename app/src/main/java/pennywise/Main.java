package pennywise;

import javax.swing.*;
import java.awt.*;
import java.io.File;

/**
 * Entry point of PennyWise.
 * Normal start: opens the window as usual.
 * With --screenshot <file.png>: opens the window without taking focus, draws
 * about 120 frames, saves the window's picture to the file and exits.
 */
public class Main {
    public static void main(String[] args) {
        App.launch(args);
    }
}
