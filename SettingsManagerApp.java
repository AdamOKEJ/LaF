import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;

public class SettingsManagerApp extends JFrame {

    private JTable sampleTable;

    public SettingsManagerApp() {
        super("Professional Settings Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 400);

        String savedTheme = Settings.loadTheme();
        applyTheme(savedTheme, false);

        createMenuBar();
        createMainPanel();

        setLocationRelativeTo(null);
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu viewMenu = new JMenu("Widok");

        JMenuItem lightItem = new JMenuItem("Light Mode");
        JMenuItem darkItem = new JMenuItem("Dark Mode");

        lightItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                applyTheme(FlatLightLaf.class.getName(), true);
            }
        });

        darkItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                applyTheme(FlatDarkLaf.class.getName(), true);
            }
        });

        viewMenu.add(lightItem);
        viewMenu.add(darkItem);
        menuBar.add(viewMenu);

        JMenu fileMenu = new JMenu("Plik");
        JMenuItem exitItem = new JMenuItem("Wyjscie");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        setJMenuBar(menuBar);
    }

    private void createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controlPanel.add(new JButton("Przycisk akcji"));
        controlPanel.add(new JTextField("Edytowalne pole", 20));
        controlPanel.add(new JCheckBox("Zapamietaj mnie"));

        String[] columns = {"ID", "Nazwa", "Ilosc"};
        Object[][] data = {
                {1, "Monitor", 5},
                {2, "Klawiatura", 12},
                {3, "Mysz", 24},
                {4, "Kabel HDMI", 7}
        };
        DefaultTableModel model = new DefaultTableModel(data, columns);
        sampleTable = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(sampleTable);

        mainPanel.add(controlPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void applyTheme(String themeClassName, boolean saveToFile) {
        try {
            UIManager.setLookAndFeel(themeClassName);

            SwingUtilities.updateComponentTreeUI(this);

            if (saveToFile) {
                Settings.saveTheme(themeClassName);
            }

            if (themeClassName.equals(FlatDarkLaf.class.getName())) {
                setTitle("Professional Settings Manager [Tryb Ciemny]");
            } else {
                setTitle("Professional Settings Manager [Tryb Jasny]");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Nie udalo sie zastosowac motywu: " + e.getMessage(),
                    "Blad",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new SettingsManagerApp().setVisible(true);
            }
        });
    }
}

class Settings {

    private static final String CONFIG_FILE = "appconfig.properties";
    private static final String KEY_THEME = "theme";

    public static void saveTheme(String themeClassName) {
        Properties properties = new Properties();
        properties.setProperty(KEY_THEME, themeClassName);

        try (OutputStream output = new FileOutputStream(CONFIG_FILE)) {
            properties.store(output, "Konfiguracja aplikacji");
            System.out.println("Zapisano motyw: " + themeClassName);
        } catch (IOException e) {
            System.err.println("Nie udalo sie zapisac pliku konfiguracyjnego.");
            e.printStackTrace();
        }
    }

    public static String loadTheme() {
        Properties properties = new Properties();
        File configFile = new File(CONFIG_FILE);

        if (configFile.exists()) {
            try (InputStream input = new FileInputStream(configFile)) {
                properties.load(input);
                String savedTheme = properties.getProperty(KEY_THEME);
                System.out.println("Wczytano motyw: " + savedTheme);
                return savedTheme;
            } catch (IOException e) {
                System.err.println("Nie udalo sie odczytac pliku konfiguracyjnego. Uzywam domyslnego.");
                e.printStackTrace();
            }
        } else {
            System.out.println("Brak pliku konfiguracyjnego. Uzywam domyslnego motywu (Light).");
        }
        return "com.formdev.flatlaf.FlatLightLaf";
    }
}
