package bakery.utils.inputUtils;

import bakery.model.ContractorCar;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CarNumberInputPanel extends JPanel {
    private final List<ContractorCar> contractorCars; // Reference to original list
    private final List<JTextField> carNumberFields = new ArrayList<>();
    private final JPanel inputPanel;
    private final JScrollPane scrollPane;

    public CarNumberInputPanel(List<ContractorCar> contractorCars) {
        if (contractorCars == null) {
            throw new IllegalArgumentException("Contractor cars list cannot be null");
        }
        this.contractorCars = contractorCars; // Use the original list directly

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("إدخال أرقام السيارات"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));
        inputPanel.setBackground(Color.WHITE);

        // Initialize with existing cars
        for (ContractorCar car : this.contractorCars) {
            addCarNumberField(car.getCarNumber());
        }

        // Always add one empty field if list was empty
        if (this.contractorCars.isEmpty()) {
            this.contractorCars.add(new ContractorCar()); // Add new empty car to list
            addCarNumberField("");
        }

        scrollPane = new JScrollPane(inputPanel);
        scrollPane.setPreferredSize(new Dimension(500, 350));
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(Color.WHITE);

        JButton addButton = new JButton("إضافة سيارة أخرى");
        styleButton(addButton, new Color(76, 175, 80));
        addButton.addActionListener(e -> {
            contractorCars.add(new ContractorCar()); // Add new car to list
            addCarNumberField("");
            scrollToBottom();
        });
        
        buttonPanel.add(addButton);
        return buttonPanel;
    }

    private void addCarNumberField(String initialValue) {
        JTextField carNumberField = new JTextField(initialValue, 15);
        carNumberField.setFont(new Font("Tahoma", Font.PLAIN, 14));
        carNumberField.setMaximumSize(new Dimension(250, 30));

        final int fieldIndex = carNumberFields.size();
        carNumberFields.add(carNumberField);

        carNumberField.getDocument().addDocumentListener(new DocumentListener() {
            public void update() {
                String text = carNumberField.getText().trim();
                // Update the corresponding ContractorCar's number
                if (fieldIndex < contractorCars.size()) {
                    contractorCars.get(fieldIndex).setCarNumber(text);
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { update(); }
            @Override public void removeUpdate(DocumentEvent e) { update(); }
            @Override public void changedUpdate(DocumentEvent e) { update(); }
        });

        JButton removeButton = new JButton("إزالة");
        styleButton(removeButton, new Color(244, 67, 54));
        removeButton.addActionListener(e -> {
            if (fieldIndex < contractorCars.size()) {
                contractorCars.remove(fieldIndex); // Remove from original list
            }
            inputPanel.remove(carNumberField.getParent());
            carNumberFields.remove(carNumberField);
            updateFieldNumbers();
            refreshPanel();
        });

        JPanel fieldPanel = createFieldPanel(fieldIndex, carNumberField, removeButton);
        inputPanel.add(fieldPanel);
        refreshPanel();
    }
    
    private JPanel createFieldPanel(int index, JTextField field, JButton removeButton) {
        JPanel fieldPanel = new JPanel();
        fieldPanel.setLayout(new BoxLayout(fieldPanel, BoxLayout.X_AXIS));
        fieldPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        fieldPanel.setBackground(Color.WHITE);
        fieldPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel numberLabel = new JLabel("رقم السيارة " + (index + 1) + ":");
        numberLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
        numberLabel.setPreferredSize(new Dimension(120, 30));

        fieldPanel.add(Box.createHorizontalGlue());
        fieldPanel.add(numberLabel);
        fieldPanel.add(Box.createHorizontalStrut(10));
        fieldPanel.add(field);
        fieldPanel.add(Box.createHorizontalStrut(10));
        fieldPanel.add(removeButton);
        fieldPanel.add(Box.createHorizontalGlue());

        return fieldPanel;
    }

    private void updateFieldNumbers() {
        for (int i = 0; i < carNumberFields.size(); i++) {
            JPanel fieldPanel = (JPanel) inputPanel.getComponent(i);
            JLabel label = (JLabel) fieldPanel.getComponent(1);
            label.setText("رقم السيارة " + (i + 1) + ":");
        }
    }

    private void refreshPanel() {
        inputPanel.revalidate();
        inputPanel.repaint();
    }

    private void scrollToBottom() {
        SwingUtilities.invokeLater(() -> {
            scrollPane.getVerticalScrollBar().setValue(
                scrollPane.getVerticalScrollBar().getMaximum()
            );
        });
    }

    private void styleButton(JButton button, Color color) {
        button.setFont(new Font("Tahoma", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}