package bakery.TOOLS;

import bakery.model.InvStatement;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import javax.swing.DefaultCellEditor;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

/**
 *
 * @author BOBO
 */
public class TableCustomForInvoiceAdd {

    private static final Color TEXT_COLOR = new Color(230, 230, 230);       // Light Text

    public static void apply(JScrollPane scroll, TableType type) {
        JTable table = (JTable) scroll.getViewport().getComponent(0);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new TableHeaderCustomCellRender(table));
        table.setRowHeight(40);
        table.setFont(new Font("Serif", Font.BOLD, 16));
        HoverIndex hoverRow = new HoverIndex();
        TableCellRenderer cellRender;
        if (type == TableType.DEFAULT) {
            cellRender = new TableCustomCellRender(hoverRow);
        } else {
            cellRender = new TextAreaCellRenderer(hoverRow);
        }
        table.setDefaultRenderer(Object.class, cellRender);
        table.setShowVerticalLines(true);
        table.setGridColor(new Color(220, 220, 220));
        table.setForeground(new Color(51, 51, 51));
        table.setSelectionForeground(new Color(51, 51, 51));
        scroll.setBorder(new LineBorder(new Color(220, 220, 220)));

        // Add mouse listeners for hover effect
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoverRow.setIndex(-1);
                table.repaint();
            }
        });

        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row != hoverRow.getIndex()) {
                    hoverRow.setIndex(row);
                    table.repaint();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row != hoverRow.getIndex()) {
                    hoverRow.setIndex(row);
                    table.repaint();
                }
            }
        });

        // Custom panel for scroll corner
        JPanel panel = new JPanel() {
            @Override
            public void paint(Graphics grphcs) {
                super.paint(grphcs);
                grphcs.setColor(new Color(220, 220, 220));
                grphcs.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                grphcs.dispose();
            }
        };
        panel.setBackground(new Color(50, 92, 92));
        scroll.setCorner(JScrollPane.UPPER_RIGHT_CORNER, panel);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUI(new ScrollBarCustomUI());
        scroll.getHorizontalScrollBar().setUI(new ScrollBarCustomUI());
        table.getTableHeader().setBackground(new Color(250, 250, 250));
    }

    // Add the count cell editor setup method
    public static void setupCountCellEditor(JTable table, DefaultTableModel model, JTextField totalField) {
        DefaultCellEditor countEditor = new DefaultCellEditor(new JTextField()) {
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                    boolean isSelected,
                    int row, int column) {
                JTextField editor = (JTextField) super.getTableCellEditorComponent(
                        table, value, isSelected, row, column);

                editor.getDocument().addDocumentListener(new DocumentListener() {
                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        validateAndCalculate(row);
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        validateAndCalculate(row);
                    }

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        validateAndCalculate(row);
                    }

                    private void validateAndCalculate(int editedRow) {
                        try {
                            double count = Double.parseDouble(editor.getText());
                            if (count < 0) {
                                editor.setForeground(Color.RED);
                            } else {
                                editor.setForeground(Color.BLACK);

                                // Check ALL ROWS except the current one
                                for (int r = 0; r < model.getRowCount(); r++) {
                                    if (r != editedRow) { // Skip current row
                                        Object statement = model.getValueAt(r, 3);
                                        if (statement != null && statement.toString().startsWith("نخالة")) {
                                            double weight = count * 1.5;
                                            model.setValueAt(weight, r, 1);
                                            JOptionPane.showMessageDialog(null, "Weight is :"+weight);
                                        }
                                        JOptionPane.showMessageDialog(null, "Weight is :"+count);
                                    }
                                }

//                                calculateRowTotal(model, editedRow);
                                calculateGrandTotal(model, totalField);
                            }
                        } catch (NumberFormatException ex) {
                            editor.setForeground(Color.RED);
                        }
                    }
                });

                return editor;
            }

            @Override
            public boolean stopCellEditing() {
                try {
                    Double.parseDouble(getCellEditorValue().toString());
                    return super.stopCellEditing();
                } catch (NumberFormatException e) {
                     showError("خطأ في الإدخال", "الرجاء إدخال رقم صحيح");
                    return false;
                }
            }
        };

        table.getColumnModel().getColumn(1).setCellEditor(countEditor);
    }

    private static void showError(String title, String message) {
        JOptionPane.showMessageDialog(null,
                "<html><body><p style='width: 200px; color: " + toHex(TEXT_COLOR) + ";'>" + message + "</p></body></html>",
                title,
                JOptionPane.ERROR_MESSAGE);
    }

    private static String toHex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }

    public static void calculateRowTotal(DefaultTableModel model, int row) {
        try {
            Object statement = model.getValueAt(row, 3);
            double count = Double.parseDouble(model.getValueAt(row, 2).toString());
            double weight = Double.parseDouble(model.getValueAt(row, 1).toString());
            double rowTotal = 0.0;

            if (statement instanceof InvStatement) {
                InvStatement inv = (InvStatement) statement;
                double price = inv.getPrice(); // Or getUnitPrice(), etc.
                
                rowTotal = price;

                if (count != 0.0) {
                    rowTotal *= count;
                }
                if (weight != 0.0) {
                    rowTotal *= weight;
                }
            }

            model.setValueAt(rowTotal, row, 0); // Assuming column 3 is where total goes
        } catch (Exception e) {
            
            model.setValueAt(0.0, row, 0); // Same column as above
            showError("خطأ في عملية الجدول", e.getMessage());
        }
    }

    public static void calculateGrandTotal(DefaultTableModel model, JTextField totalField) {
        double grandTotal = 0.0;
        for (int i = 0; i < model.getRowCount(); i++) {
            try {
                grandTotal += Double.parseDouble(model.getValueAt(i, 0).toString());
            } catch (Exception e) {
                // Skip invalid rows
            }
        }
        totalField.setText(String.format("%.2f", grandTotal));
    }

    public static enum TableType {
        MULTI_LINE, DEFAULT
    }
}
