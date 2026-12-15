package gui;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Open the login window on the Swing event thread.
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    new LoginFrame();
                } catch (RuntimeException error) {
                    JOptionPane.showMessageDialog(null, error.getMessage(), "Cannot start HMS", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}
