package bg.fitness;

import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Диалог за добавяне и редактиране на клиент. */
public class ClientDialog extends JDialog {
    private final JTextField firstNameField = new JTextField(22);
    private final JTextField lastNameField = new JTextField(22);
    private final JTextField phoneField = new JTextField(22);
    private final JTextField emailField = new JTextField(22);
    private final JComboBox<String> membershipBox = new JComboBox<>(
            new String[]{"Месечен", "Тримесечен", "Шестмесечен", "Годишен"});
    private final JTextField startDateField = new JTextField(22);
    private final JTextField endDateField = new JTextField(22);
    private final JTextField feeField = new JTextField(22);
    private Client result;
    private final int clientId;

    public ClientDialog(Frame owner, Client existingClient) {
        super(owner, existingClient == null ? "Добавяне на клиент" : "Редактиране на клиент", true);
        clientId = existingClient == null ? 0 : existingClient.getId();
        buildForm();
        if (existingClient != null) {
            fillForm(existingClient);
        } else {
            startDateField.setText(LocalDate.now().toString());
            endDateField.setText(LocalDate.now().plusMonths(1).toString());
            feeField.setText("50.00");
        }
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    public Client getResult() {
        return result;
    }

    private void buildForm() {
        JPanel fields = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 7, 5, 7);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addField(fields, c, row++, "Име *", firstNameField);
        addField(fields, c, row++, "Фамилия *", lastNameField);
        addField(fields, c, row++, "Телефон", phoneField);
        addField(fields, c, row++, "Имейл", emailField);
        addField(fields, c, row++, "Вид абонамент *", membershipBox);
        addField(fields, c, row++, "Начална дата *", startDateField);
        addField(fields, c, row++, "Крайна дата *", endDateField);
        addField(fields, c, row++, "Такса (лв.) *", feeField);

        JLabel hint = new JLabel("* Задължителни полета. Датите са във формат ГГГГ-ММ-ДД.");
        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = 2;
        fields.add(hint, c);

        JButton saveButton = new JButton("Запази");
        JButton cancelButton = new JButton("Отказ");
        saveButton.addActionListener(event -> save());
        cancelButton.addActionListener(event -> dispose());
        JPanel actions = new JPanel();
        actions.add(saveButton);
        actions.add(cancelButton);

        setLayout(new BorderLayout(8, 8));
        add(fields, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveButton);
    }

    private static void addField(JPanel panel, GridBagConstraints c, int row,
                                 String label, java.awt.Component field) {
        c.gridy = row;
        c.gridx = 0;
        c.gridwidth = 1;
        c.weightx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(field, c);
    }

    private void fillForm(Client client) {
        firstNameField.setText(client.getFirstName());
        lastNameField.setText(client.getLastName());
        phoneField.setText(client.getPhone() == null ? "" : client.getPhone());
        emailField.setText(client.getEmail() == null ? "" : client.getEmail());
        membershipBox.setSelectedItem(client.getMembershipType());
        startDateField.setText(client.getStartDate().toString());
        endDateField.setText(client.getEndDate().toString());
        feeField.setText(client.getFee().toPlainString());
    }

    private void save() {
        try {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            if (firstName.isEmpty() || lastName.isEmpty()) {
                throw new IllegalArgumentException("Въведете име и фамилия.");
            }

            LocalDate startDate = LocalDate.parse(startDateField.getText().trim());
            LocalDate endDate = LocalDate.parse(endDateField.getText().trim());
            if (endDate.isBefore(startDate)) {
                throw new IllegalArgumentException("Крайната дата не може да е преди началната дата.");
            }

            BigDecimal fee = new BigDecimal(feeField.getText().trim().replace(',', '.'));
            if (fee.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Таксата не може да бъде отрицателна.");
            }

            result = new Client(clientId, firstName, lastName,
                    phoneField.getText().trim(), emailField.getText().trim(),
                    (String) membershipBox.getSelectedItem(), startDate, endDate, fee);
            dispose();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Проверете датите. Използвайте формат ГГГГ-ММ-ДД (например 2026-12-16).",
                    "Невалидна дата", JOptionPane.WARNING_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Въведете валидна сума, например 49.90.",
                    "Невалидна такса", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Проверка на данните", JOptionPane.WARNING_MESSAGE);
        }
    }
}
