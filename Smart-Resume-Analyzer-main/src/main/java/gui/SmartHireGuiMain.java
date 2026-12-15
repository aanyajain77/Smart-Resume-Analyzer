package gui;

import gui.components.Theme;
import main.Main;

import javax.swing.*;

// added a coomment
/**
 * GUI Entry Point for SmartHire: Resume Analyzer and Job Matching System.
 * Supports passing --console to launch the original console interface.
 */
public class SmartHireGuiMain {

    public static void main(String[] args) {
        if (args != null) {
            for (String arg : args) {
                if ("--console".equalsIgnoreCase(arg) || "-console".equalsIgnoreCase(arg)) {
                    Main.main(args);
                    return;
                }
            }
        }

        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            Theme.installDefaults();

            AppContext context = new AppContext();
            MainFrame frame = new MainFrame(context);
            frame.setVisible(true);
        });
    }
}
