package app;

import ui.TelaPrincipal;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(TelaPrincipal::new);
    }
}