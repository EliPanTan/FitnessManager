package bg.fitness;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/** Главен прозорец на приложението за управление на фитнес клиенти. */
public class Main extends JFrame {
    private final Database database;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel statusLabel = new JLabel("Готово");
    private List<Client> clients = new ArrayList<>();

    private Main(Database database) {
        super("Fitness Manager – клиенти и абонаменти");
        this.database = database;

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Име", "Фамилия", "Телефон", "Имейл",
                        "Абонамент", "От дата", "До дата", "Такса (лв.)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(25);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        table.setFillsViewportHeight(true);

        buildWindow();
        reloadClients();
    }

    private void buildWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 520));
        setLayout(new BorderLayout(8, 8));
        setJMenuBar(createMenuBar());

        JLabel heading = new JLabel("  Управление на клиенти и фитнес абонаменти");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 18f));
        JPanel top = new JPanel(new BorderLayout());
        top.add(heading, BorderLayout.CENTER);

        JButton addButton = new JButton("Добави клиент");
        JButton editButton = new JButton("Редактирай");
        JButton deleteButton = new JButton("Изтрий");
        JButton refreshButton = new JButton("Обнови");
        addButton.addActionListener(event -> addClient());
        editButton.addActionListener(event -> editSelectedClient());
        deleteButton.addActionListener(event -> deleteSelectedClient());
        refreshButton.addActionListener(event -> reloadClients());
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);
        toolbar.add(refreshButton);
        top.add(toolbar, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.add(statusLabel, BorderLayout.WEST);
        add(statusPanel, BorderLayout.SOUTH);

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    editSelectedClient();
                }
            }
        });

        setLocationRelativeTo(null);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("Файл");
        JMenuItem exitItem = new JMenuItem("Изход");
        exitItem.addActionListener(event -> dispose());
        fileMenu.add(exitItem);

        JMenu dataMenu = new JMenu("Данни");
        JMenuItem addItem = new JMenuItem("Добави клиент");
        JMenuItem editItem = new JMenuItem("Редактирай избрания клиент");
        JMenuItem deleteItem = new JMenuItem("Изтрий избрания клиент");
        JMenuItem refreshItem = new JMenuItem("Обнови таблицата");
        addItem.addActionListener(event -> addClient());
        editItem.addActionListener(event -> editSelectedClient());
        deleteItem.addActionListener(event -> deleteSelectedClient());
        refreshItem.addActionListener(event -> reloadClients());
        dataMenu.add(addItem);
        dataMenu.add(editItem);
        dataMenu.add(deleteItem);
        dataMenu.addSeparator();
        dataMenu.add(refreshItem);

        menuBar.add(fileMenu);
        menuBar.add(dataMenu);
        return menuBar;
    }

    private void reloadClients() {
        try {
            clients = database.getAllClients();
            tableModel.setRowCount(0);
            for (Client client : clients) {
                tableModel.addRow(new Object[]{client.getId(), client.getFirstName(),
                        client.getLastName(), client.getPhone(), client.getEmail(),
                        client.getMembershipType(), client.getStartDate(), client.getEndDate(),
                        client.getFee()});
            }
            statusLabel.setText("Брой клиенти: " + clients.size());
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void addClient() {
        ClientDialog dialog = new ClientDialog(this, null);
        dialog.setVisible(true);
        Client client = dialog.getResult();
        if (client == null) return;

        try {
            database.addClient(client);
            reloadClients();
            statusLabel.setText("Клиентът е добавен успешно.");
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void editSelectedClient() {
        Client selected = getSelectedClient();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Първо изберете клиент от таблицата.",
                    "Няма избран клиент", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        ClientDialog dialog = new ClientDialog(this, selected);
        dialog.setVisible(true);
        Client updated = dialog.getResult();
        if (updated == null) return;

        try {
            database.updateClient(updated);
            reloadClients();
            statusLabel.setText("Данните за клиента са редактирани успешно.");
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void deleteSelectedClient() {
        Client selected = getSelectedClient();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Първо изберете клиент от таблицата.",
                    "Няма избран клиент", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this,
                "Сигурни ли сте, че искате да изтриете клиента "
                        + selected.getFirstName() + " " + selected.getLastName() + "?",
                "Потвърждение за изтриване", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;

        try {
            database.deleteClient(selected.getId());
            reloadClients();
            statusLabel.setText("Клиентът е изтрит успешно.");
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private Client getSelectedClient() {
        int selectedViewRow = table.getSelectedRow();
        if (selectedViewRow < 0) return null;
        int selectedModelRow = table.convertRowIndexToModel(selectedViewRow);
        int id = ((Number) tableModel.getValueAt(selectedModelRow, 0)).intValue();
        return clients.stream().filter(client -> client.getId() == id).findFirst().orElse(null);
    }

    private void showDatabaseError(SQLException exception) {
        String message = "Възникна проблем при работа с базата данни.\n\n"
                + exception.getMessage()
                + "\n\nПроверете настройките в db.properties, дали SQL Server работи "
                + "и дали SQL скриптът create_database.sql е изпълнен.";
        JOptionPane.showMessageDialog(this, message, "Грешка при връзка с базата данни",
                JOptionPane.ERROR_MESSAGE);
        statusLabel.setText("Грешка при работа с базата данни.");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                Database database = new Database();
                try {
                    database.testConnection();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null,
                            "Не може да се осъществи връзка с MS SQL Server.\n\n"
                                    + ex.getMessage()
                                    + "\n\nПроверете db.properties и изпълнете create_database.sql.",
                            "Грешка при стартиране", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                new Main(database).setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        "Приложението не може да бъде стартирано: " + ex.getMessage(),
                        "Грешка", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
