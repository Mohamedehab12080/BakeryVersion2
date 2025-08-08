package bakery.view.invoice;

import bakery.TOOLS.ReportView2;
import bakery.TOOLS.TableCustomForInvoiceAdd;
import bakery.dao.ConstantDAOImpl;
import bakery.dao.ContractorCarDao;
import bakery.dao.DayModelDAOImpl;
import bakery.dao.requests.BakeryInvoiceDTO;
import bakery.model.BakeryInvoice;
import bakery.model.Constant;
import bakery.model.ContractorCar;
import bakery.model.Customer;
import bakery.model.DayModel;
import bakery.model.InvStatement;
import bakery.model.InvoiceItem;
import bakery.service.BakeryInvoiceService;
import bakery.service.CustomerServiceImpl;
import bakery.service.DayModelServiceImpl;
import bakery.service.InvStatementServiceImpl;
import bakery.service.InvoiceItemServiceImpl;
import bakery.service.interfaces.CustomerServiceInterface;
import bakery.service.interfaces.DayModelServiceInterface;
import bakery.service.interfaces.InvStatementServiceInterface;
import bakery.service.interfaces.InvoiceItemServiceInterface;
import bakery.utils.components.FilterableComboBox;
import bakery.utils.constants.ArabicCurrencyFormatter;
import bakery.utils.constants.CustomerComboItem;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Vector;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JCheckBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

/**
 *
 * @author BOBO
 */
public class InvoiceShowControll extends javax.swing.JPanel {

    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final int COMPONENT_HEIGHT = 36;
    private static final Color TABLE_SELECTION = new Color(25, 118, 210); // Modern Blue
    private static final Color SECONDARY_COLOR = new Color(245, 245, 245); // Light Gray
    private static final Color TEXT_COLOR = new Color(51, 51, 51); // Dark Gray for readability
    private static final Color ERROR_COLOR = new Color(239, 83, 80); // Soft Red

// State tracking variables
    private int lastEditingRow = -1;
    private int lastEditingCol = -1;
    private Long dayModelId;
    private Long globalBillCount;

// UI Components
    private FilterableComboBox<ContractorCar> carNumberComboFilter;
    private FilterableComboBox<CustomerComboItem> contractorComboFilter;
    private FilterableComboBox<CustomerComboItem> driverComboFilter;

// Services
    private final ContractorCarDao carService = new ContractorCarDao();
    private final CustomerServiceInterface customerService = new CustomerServiceImpl();
    private final InvStatementServiceInterface statementService = new InvStatementServiceImpl();
    private ConstantDAOImpl constantDao = new ConstantDAOImpl();
    private final BakeryInvoiceService invoiceService = new BakeryInvoiceService();
    private DayModelServiceInterface dayModelService = new DayModelServiceImpl();
    private final InvoiceItemServiceInterface invoiceItemService = new InvoiceItemServiceImpl();

// Data collections
    private List<CustomerComboItem> allContractorCustomers = new ArrayList<>();
    private List<CustomerComboItem> allBakeryCustomers = new ArrayList<>();
    private List<ContractorCar> allCars = new ArrayList<>();
    private List<CustomerComboItem> allDrivers = new ArrayList<>();
    private List<InvStatement> loadedStatements = new ArrayList<>();
    private Map<Integer, BakeryInvoiceDTO> bakeryInvoiceMap = new HashMap<>();

// Table model
    private DefaultTableModel itemsTableModel = new DefaultTableModel();

    /**
     * Creates new form InvoiceShowControl
     */
    public InvoiceShowControll(Long dayModelId) {
        if (dayModelId == null) {
            throw new IllegalArgumentException("DayModel ID cannot be null");
        }
        this.dayModelId = dayModelId;
        initComponents();
        loadBillCount();
        loadBakeryNumber();
        initializeData();

    }

    public void loadBillCount() {

        if (dayModelId != null) {
            Optional<DayModel> optD = dayModelService.findById(dayModelId);
            System.out.println("Called Bill Count ");
            if (optD.isPresent()) {
                txtInVID.setText("" + optD.get().getBillCount());
                globalBillCount = optD.get().getBillCount();
                System.out.println("Updated Bill count : " + (optD.get().getBillCount()));
            }
        }

    }

    private void loadBakeryNumber() {
        Optional<Constant> retrieved = constantDao.getByName("رقم المطحن");
        txtBakeryNumber.setText(retrieved.isPresent() ? retrieved.get().getValue() : "");
    }

    private void initializeData() {
        TableCustomForInvoiceAdd.apply(jScrollPane1, TableCustomForInvoiceAdd.TableType.MULTI_LINE);
        this.itemsTableModel = (DefaultTableModel) itemsTable.getModel();
        setupItemsTable();
        setupContractorComboBox();
        setupDriverComboBox();
        setupCarComboBox();
        loadStatements();
    }

    private void setupDriverComboBox() {
        // Apply font and colors
        txtDriverName.setFont(LABEL_FONT);
        txtDriverName.setBackground(SECONDARY_COLOR);
        txtDriverName.setForeground(TEXT_COLOR);
        txtDriverName.setPreferredSize(new Dimension(250, COMPONENT_HEIGHT)); // Optional if not needed in layout

        // Custom renderer
        txtDriverName.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? TABLE_SELECTION : SECONDARY_COLOR);
                setForeground(isSelected ? Color.WHITE : TEXT_COLOR);
                if (value instanceof CustomerComboItem) {
                    setText(((CustomerComboItem) value).getDisplayName());
                }
                return this;
            }
        });
        driverComboFilter = new FilterableComboBox<>(txtDriverName);
        driverComboFilter.setSelectionListener(this::onDriverSelected); 
    }

    private void setupCarComboBox() {
        // Apply font and colors
        txtCarNumber.setFont(LABEL_FONT);
        txtCarNumber.setBackground(SECONDARY_COLOR);
        txtCarNumber.setForeground(TEXT_COLOR);
        txtCarNumber.setPreferredSize(new Dimension(250, COMPONENT_HEIGHT)); // Optional if not needed in layout

        // Custom renderer
        txtCarNumber.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? TABLE_SELECTION : SECONDARY_COLOR);
                setForeground(isSelected ? Color.WHITE : TEXT_COLOR);
                if (value instanceof ContractorCar) {
                    setText(((ContractorCar) value).getCarNumber());
                }
                return this;
            }
        });
        carNumberComboFilter = new FilterableComboBox<>(txtCarNumber);
        carNumberComboFilter.setSelectionListener(this::onCarSelected);
    }

    private void onCarSelected(ContractorCar selected) {
        for (BakeryInvoiceDTO dto : bakeryInvoiceMap.values()) {
            dto.setCarNumber(selected.getCarNumber());
        }
    }

    private void onDriverSelected(CustomerComboItem selected) {
        for (BakeryInvoiceDTO dto : bakeryInvoiceMap.values()) {
           dto.setDriverId(selected.getId()); 
        }
    }

    private Vector<String> getColumnNames() {
        Vector<String> columnNames = new Vector<>();
        for (int i = 0; i < itemsTableModel.getColumnCount(); i++) {
            columnNames.add(itemsTableModel.getColumnName(i));
        }
        return columnNames;
    }

    private void handleSetupError(Exception e) {
        showError("Error setting up items table", e.getMessage());
        // Fallback to basic model
        itemsTableModel = new DefaultTableModel();
        itemsTable.setModel(itemsTableModel);
        e.printStackTrace();
    }

    private void calculateGrandTotal() {
        double grandTotal = 0.0;
        for (int i = 0; i < itemsTableModel.getRowCount(); i++) {
            try {
                grandTotal += Double.parseDouble(itemsTableModel.getValueAt(i, 0).toString());
            } catch (Exception e) {
                // Skip invalid rows
            }
        }
        txtGrandTotal.setText(String.format("%.2f", grandTotal));
        txtwrittenTotal.setText(ArabicCurrencyFormatter.formatCurrency(grandTotal));
        if (!txtPayedValue.getText().isEmpty() || txtPayedValue.getText().equals("0.0")) {
            try {
                double payedVal = Double.parseDouble(txtPayedValue.getText());
                if (payedVal <= grandTotal) {
                    txtGrandRemain.setText(String.valueOf(String.format("%.2f", (grandTotal - payedVal))));
                }
            } catch (NumberFormatException e) {
                showError("لا يسمح الا ب ارقام في المدفوع", e.getMessage());
            } catch (Exception e) {
                showError("هناخ خطأ في المدفوع", e.getMessage());
            }
        }
    }

    private void onContractorSelected(CustomerComboItem selectedItem) {
        if (selectedItem == null || selectedItem.getType() == null) {
            return;
        }

        try {
            loadBakeryAndDriverCustomers(selectedItem.getId());

            if (selectedItem.getType().equals(Customer.CustomerType.CONTRACTOR_DRIVER)
                    || selectedItem.getType().equals(Customer.CustomerType.CONTRACTOR)) {

                if (selectedItem.getType().equals(Customer.CustomerType.CONTRACTOR_DRIVER) && allDrivers != null) {
                    allDrivers.add(selectedItem);
                }

                if (driverComboFilter != null) {
                    driverComboFilter.setItems(allDrivers);
                }
                loadCarsBySelectedContracor(selectedItem);
            }
        } catch (Exception e) {
            logError("Error in contractor selection", e);
            showError("Selection Error", "Failed to process selected contractor");
        }
    }

    private void loadCarsBySelectedContracor(CustomerComboItem selected) {
        if (selected == null || carService == null || allCars == null || carNumberComboFilter == null) {
            return;
        }

        try {
            List<ContractorCar> cars = carService.findByContractorId(selected.getId());
            JOptionPane.showMessageDialog(this, "Loaded Cars : " + cars.stream().map(ContractorCar::getCarNumber).collect(Collectors.joining(", ")));
            if (cars != null) {
                allCars.clear();
                allCars.addAll(cars);

                if (carNumberComboFilter != null) {
                    carNumberComboFilter.setItems(cars);
                }
            }
        } catch (Exception e) {
            logError("Failed to load cars for contractor", e);
            showError("Loading Error", "Failed to load cars for selected contractor");
        }
    }

    private void loadBakeryAndDriverCustomers(int contractorId) {
        if (customerService == null || allBakeryCustomers == null || allDrivers == null) {
            return;
        }

        try {
            // Clear existing data first
            itemsTableModel.setRowCount(0);
            bakeryInvoiceMap.clear();

            List<Customer> customers = customerService.findSubCustomers(contractorId);
            if (customers == null || customers.isEmpty()) {
                System.out.println("No customers found for contractor: " + contractorId);
                return;
            }

            List<Customer> bakeryCustomers = new ArrayList<>();
            System.out.println("Loaded Customers and drivers: "
                    + customers.stream()
                            .map(c -> c != null ? c.getName() : "null")
                            .collect(Collectors.joining(", ")));

            allBakeryCustomers.clear();
            allDrivers.clear();

            for (Customer customer : customers) {
                if (customer == null || customer.getCUSTOMER_TYPE() == null) {
                    continue;
                }

                if (customer.getCUSTOMER_TYPE().equals(Customer.CustomerType.BAKERY)) {
                    CustomerComboItem item = new CustomerComboItem(
                            customer.getId(),
                            customer.getName(),
                            customer.getCUSTOMER_TYPE(),
                            customer.getAddress(),
                            customer.getRemained()
                    );
                    allBakeryCustomers.add(item);
                    bakeryCustomers.add(customer);
                } else {
                    allDrivers.add(new CustomerComboItem(
                            customer.getId(),
                            customer.getName(),
                            customer.getCUSTOMER_TYPE()
                    ));
                }
            }

            // Update UI components
            SwingUtilities.invokeLater(() -> {
                if (driverComboFilter != null) {
                    driverComboFilter.setItems(allDrivers);
                }

                if (!bakeryCustomers.isEmpty()) {
                    for (int i = 0; i < bakeryCustomers.size(); i++) {
                        addZeroRow(bakeryCustomers.get(i), (i + 1));
                    }

                    // Force table update
                    itemsTableModel.fireTableDataChanged();

                    if (itemsTable.getColumnCount() > 2) {
                        setupCountCellEditor();
                        if (itemsTable.getRowCount() > 0) {
                            itemsTable.editCellAt(0, 2);
                        }
                    }
                }
            });
        } catch (Exception e) {
            logError("Failed to load bakery and driver customers", e);
            showError("Loading Error", "Failed to load bakery and driver customers");
        }
    }

    private void loadStatements() {
        try {
            loadedStatements = statementService.findAll();
            if (loadedStatements == null || loadedStatements.isEmpty()) {
                logWarning("No statements found when loading statements");
            }
        } catch (Exception e) {
            logError("Failed to load statements", e);
            showError("Loading Error", "Failed to load statements");
        }
    }

    private Integer getRealTimeBillCount() {
        try {
            return (itemsTable.getRowCount() + Integer.valueOf(txtInVID.getText()));
        } catch (NumberFormatException e) {
            logError("Invalid bill count value", e);
            return 0;
        }
    }

    private void addZeroRow(Customer customerLoaded, int rowIndex) {
        try {
            // Check for null customer or UI components
            if (customerLoaded == null || txtCarNumber == null || txtDriverName == null) {
                return;
            }

            // Safely get count with default to 0 if null
            double count = customerLoaded.getRemained() != null ? customerLoaded.getRemained() : 0;
            double weight = count * 1.5;
            double total = count * 2 * 2;
            double totalOfTotals = total;

            // Safely get car number
            String carNumber = "";
            if (txtCarNumber.getSelectedItem() instanceof ContractorCar) {
                carNumber = ((ContractorCar) txtCarNumber.getSelectedItem()).getCarNumber();
            }

            // Safely get driver ID
            Integer driverId = null;
            if (txtDriverName.getSelectedItem() instanceof CustomerComboItem) {
                driverId = ((CustomerComboItem) txtDriverName.getSelectedItem()).getId();
            }

            // Safely get address with empty string default
            String address = customerLoaded.getAddress() != null ? customerLoaded.getAddress() : "";

            BakeryInvoiceDTO.Builder bakeryBuilder = new BakeryInvoiceDTO.Builder()
                    .customerId(customerLoaded.getId())
                    .dayModelId(dayModelId)
                    .carNumber(carNumber)
                    .destination(address)
                    .driverId(driverId)
                    .invoiceDayCount(String.valueOf(globalBillCount + rowIndex));

            List<InvoiceItem> invItems = new ArrayList<>();

            if (loadedStatements != null) {
                for (InvStatement invStatement : loadedStatements) {
                    if (invStatement == null) {
                        continue;
                    }

                    InvoiceItem.Builder itemBuilder = new InvoiceItem.Builder()
                            .statementId(invStatement.getId());

                    switch (invStatement.getId()) {
                        case 1:
                            itemBuilder.count(count).weight(0).rowTotal(0);
                            break;
                        case 2:
                            itemBuilder.count(0).weight(weight).rowTotal(total);
                            break;
                        case 5:
                            if (weight > 0) {
                                double localTotal = (weight > 42) ? (int) ((weight + 41) / 42) * 10 : 10;
                                itemBuilder.count(0).weight(0).rowTotal(localTotal);
                                totalOfTotals += localTotal;
                            }
                            break;
                        case 7:
                        case 9:
                            double price = invStatement.getPrice();
                            double formattedValue = formatDoubleValue(price * count);
                            itemBuilder.count(0).weight(0).rowTotal(formattedValue);
                            totalOfTotals += formattedValue;
                            break;
                        default:
                            itemBuilder.count(0).weight(0).rowTotal(0);
                    }

                    invItems.add(itemBuilder.build());
                }
            }

            bakeryBuilder.total(totalOfTotals).invoiceItems(invItems);
            if (customerLoaded.getId() != null) {
                bakeryInvoiceMap.put(customerLoaded.getId(), bakeryBuilder.build());
            }

            Vector<Object> rowData = new Vector<>();
            rowData.add(totalOfTotals);
            rowData.add(total);
            rowData.add(weight);
            rowData.add(count);
            rowData.add(customerLoaded.getName() != null ? customerLoaded.getName() : "");
            rowData.add(customerLoaded.getId());

            if (itemsTableModel != null && itemsTableModel.getColumnCount() > 5) {
                rowData.add(false);
            }

            if (itemsTableModel != null) {
                System.out.println("Adding row for customer: " + customerLoaded.getName()
                        + " with data: " + rowData);

                SwingUtilities.invokeLater(() -> {
                    itemsTableModel.addRow(rowData);
                    itemsTableModel.fireTableRowsInserted(
                            itemsTableModel.getRowCount() - 1,
                            itemsTableModel.getRowCount() - 1
                    );
                    calculateGrandTotal();
                });
            }
        } catch (Exception e) {
            // Log the error or handle it appropriately
            System.err.println("Error in addZeroRow: " + e.getMessage());
        }
    }

    private double formatDoubleValue(double value) {
        return Double.parseDouble(String.format("%.3f", value).replaceAll("\\.?0+$", ""));
    }

    private void setupCountCellEditor() {
        JTextField editorField = new JTextField();
        editorField.setFont(LABEL_FONT);
        editorField.setBackground(Color.WHITE);
        editorField.setForeground(TEXT_COLOR);
        editorField.setBorder(BorderFactory.createLineBorder(SECONDARY_COLOR));

        DefaultCellEditor countEditor = new DefaultCellEditor(editorField) {
            @Override
            public boolean stopCellEditing() {
                try {
                    String text = editorField.getText().trim();
                    if (text.isEmpty()) {
                        throw new NumberFormatException("Empty value");
                    }

                    double count = Double.parseDouble(text);
                    if (count < 0) {
                        editorField.setForeground(ERROR_COLOR);
                        showError("Invalid Value", "Please enter a positive number");
                        return false;
                    }

                    editorField.setForeground(TEXT_COLOR);
                    int row = lastEditingRow != -1 ? lastEditingRow : itemsTable.getSelectedRow();

                    if (row >= 0 && row < itemsTableModel.getRowCount()) {
                        Object idObj = itemsTableModel.getValueAt(row, 5);
                        if (idObj == null) {
                            return false;
                        }

                        int id = Integer.parseInt(idObj.toString());
                        BakeryInvoiceDTO dto = bakeryInvoiceMap.get(id);

                        if (dto != null) {
                            updateInvoiceDTO(dto, count, row);
                        }
                    }

                    return super.stopCellEditing();
                } catch (NumberFormatException e) {
                    showError("Input Error", "Please enter a valid number");
                    editorField.setForeground(ERROR_COLOR);
                    return false;
                }
            }
        };

        itemsTable.getColumnModel().getColumn(3).setCellEditor(countEditor);
    }

    private void updateInvoiceDTO(BakeryInvoiceDTO dto, double count, int row) {
        double weight = count * 1.5;
        double nekhalaTotal = count * 2 * 2;
        double totalOfTotals = 0;

        List<InvoiceItem> items = dto.getInvoiceItmes();
        for (InvoiceItem item : items) {
            switch (item.getStatementId()) {
                case 1:
                    item.setCount(count);
                    item.setWeight(0);
                    item.setRowTotal(0);
                    break;
                case 2:
                    item.setCount(0);
                    item.setWeight(weight);
                    item.setRowTotal(nekhalaTotal);
                    totalOfTotals += nekhalaTotal;
                    break;
                case 5:
                    double localTotal = (weight > 42) ? (int) ((weight + 41) / 42) * 10 : 10;
                    item.setCount(0);
                    item.setWeight(0);
                    item.setRowTotal(localTotal);
                    totalOfTotals += localTotal;
                    break;
                case 7:
                case 9:
                    double formattedValue = formatDoubleValue(
                            loadedStatements.stream()
                                    .filter(s -> s.getId() == item.getStatementId())
                                    .findFirst()
                                    .map(InvStatement::getPrice)
                                    .orElse(0.0) * count
                    );
                    item.setCount(0);
                    item.setWeight(0);
                    item.setRowTotal(formattedValue);
                    totalOfTotals += formattedValue;
                    break;
            }
        }

        // Update table values
        itemsTableModel.setValueAt(count, row, 3);
        itemsTableModel.setValueAt(weight, row, 2);
        itemsTableModel.setValueAt(nekhalaTotal, row, 1);
        itemsTableModel.setValueAt(totalOfTotals, row, 0);
        dto.setInvoiceItmes(items);
        // Update DTO total
        dto.setTotal(totalOfTotals);
    }

    private void setupItemsTable() {
        try {
            Vector<Vector> dataVector = itemsTableModel.getDataVector();
            Vector<String> columnIdentifiers = new Vector<>(getColumnNames());

            itemsTableModel = new DefaultTableModel(dataVector, columnIdentifiers) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    if (row < 0 || row >= getRowCount() || column < 0 || column >= getColumnCount()) {
                        return false;
                    }
                    return column >= 1 && column <= 6;
                }

                @Override
                public Class<?> getColumnClass(int columnIndex) {
                    return columnIndex == 6 ? Boolean.class : super.getColumnClass(columnIndex);
                }
            };

            itemsTable.setModel(itemsTableModel);
            setupTableListeners();

            if (itemsTable.getColumnModel().getColumnCount() > 5) {
                configureRemoveColumn();
            }

            itemsTableModel.addTableModelListener(this::handleTableModelChanges);

        } catch (Exception e) {
            logError("Failed to setup items table", e);
            showError("Setup Error", "Failed to initialize table");
        }
    }

    private void handleTableModelChanges(TableModelEvent e) {
        if (e.getFirstRow() < 0 || e.getFirstRow() >= itemsTableModel.getRowCount()) {
            return;
        }

        try {
            if (e.getColumn() == 6) {
                handleRemoveCheckboxChange(e);
            } else if (e.getColumn() == 1 || e.getColumn() == 2 || e.getColumn() == 3) {
                SwingUtilities.invokeLater(this::calculateGrandTotal);
            }
        } catch (Exception ex) {
            logError("Error handling table change", ex);
            showError("Table Error", "Error processing table changes");
        }
    }

    private void handleRemoveCheckboxChange(TableModelEvent e) {
        // First check if the event is valid
        if (e.getFirstRow() < 0 || e.getFirstRow() >= itemsTableModel.getRowCount()) {
            return;
        }

        // Get the remove checkbox value
        Boolean remove = (Boolean) itemsTableModel.getValueAt(e.getFirstRow(), 6);
        if (remove == null || !remove) {
            return;
        }

        // Get the customer ID from the row (assuming it's in column 5)
        Object idObj = itemsTableModel.getValueAt(e.getFirstRow(), 5);
        if (idObj == null) {
            return;
        }

        try {
            int customerId = Integer.parseInt(idObj.toString());

            SwingUtilities.invokeLater(() -> {
                // Remove from map first
                bakeryInvoiceMap.remove(customerId);

                // Then remove from table model
                itemsTableModel.removeRow(e.getFirstRow());

                // Recalculate totals
                calculateGrandTotal();
            });

        } catch (NumberFormatException ex) {
            System.err.println("Invalid customer ID format in row: " + ex.getMessage());
        }
    }

    private void configureRemoveColumn() {
        TableColumn removeColumn = itemsTable.getColumnModel().getColumn(6);

        // Renderer
        removeColumn.setCellRenderer(new DefaultTableCellRenderer() {
            private final JCheckBox checkBox = new JCheckBox("الغاء الصف");

            {
                checkBox.setFont(LABEL_FONT);
                checkBox.setHorizontalAlignment(JCheckBox.CENTER);
            }

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                checkBox.setSelected(value instanceof Boolean && (Boolean) value);
                checkBox.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                return checkBox;
            }
        });

        // Editor
        removeColumn.setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                    boolean isSelected, int row, int column) {
                JCheckBox cb = (JCheckBox) super.getTableCellEditorComponent(table, value, isSelected, row, column);
                cb.setSelected(value instanceof Boolean && (Boolean) value);
                cb.setText("الغاء الصف");
                cb.setFont(LABEL_FONT);
                cb.setHorizontalAlignment(JCheckBox.CENTER);
                return cb;
            }
        });
    }

    private void setupTableListeners() {
        itemsTable.addPropertyChangeListener("tableCellEditor", evt -> {
            if (itemsTable.getCellEditor() == null) {
                lastEditingRow = -1;
                lastEditingCol = -1;
            } else {
                lastEditingRow = itemsTable.getEditingRow();
                lastEditingCol = itemsTable.getEditingColumn();
            }
        });
    }

    private void logError(String message, Exception e) {
        // Implement your logging mechanism here
        System.err.println(message + ": " + e.getMessage());
        e.printStackTrace();
    }

    private void logWarning(String message) {
        // Implement your logging mechanism here
        System.out.println("WARNING: " + message);
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private void setupContractorComboBox() {
        // Apply font and colors
        txtCustomerName.setFont(LABEL_FONT);
        txtCustomerName.setBackground(SECONDARY_COLOR);
        txtCustomerName.setForeground(TEXT_COLOR);
        txtCustomerName.setPreferredSize(new Dimension(250, COMPONENT_HEIGHT)); // Optional if not needed in layout

        // Custom renderer
        txtCustomerName.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? TABLE_SELECTION : SECONDARY_COLOR);
                setForeground(isSelected ? Color.WHITE : TEXT_COLOR);
                if (value instanceof CustomerComboItem) {
                    setText(((CustomerComboItem) value).getDisplayName());
                }
                return this;
            }
        });

        // Wrap in FilterableComboBox (if you have a custom class)
        contractorComboFilter = new FilterableComboBox<>(txtCustomerName);
        contractorComboFilter.setSelectionListener(this::onContractorSelected);

        // Load data
        loadContractorsCustomers();
    }

    private void loadContractorsCustomers() {
        try {
            List<Customer> customers = customerService.findContractors();
            allContractorCustomers.clear();
            for (Customer customer : customers) {
                String displayName = customer.getName();
                allContractorCustomers.add(new CustomerComboItem(customer.getId(), displayName, customer.getCUSTOMER_TYPE(), customer.getCarNumber()));
            }
            contractorComboFilter.setItems(allContractorCustomers);
        } catch (Exception e) {
//            showError("فشل تحميل المتعهدين", e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        InvoiceDialog = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        itemsTable = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        btnAdd = new javax.swing.JButton();
        btnUpdateStatements = new javax.swing.JButton();
        txtDateOfInvoiceForBack = new javax.swing.JLabel();
        txtLastCasherNameForBack = new javax.swing.JLabel();
        btnDeleteAll1 = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        txtGrandTotal = new javax.swing.JTextField();
        txtGrandRemain = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtPayedValue = new javax.swing.JTextField();
        TodayDate = new javax.swing.JLabel();
        LiveTimes = new javax.swing.JLabel();
        txtwrittenTotal = new javax.swing.JLabel();
        btnPrint = new javax.swing.JButton();
        txtSalePanel = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        try {
            txtCustomerName =(javax.swing.JComboBox)java.beans.Beans.instantiate(getClass().getClassLoader(), "bakery/view/invoice.InvoicePanelDrag_txtCustomerName");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
        jLabel4 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        try {
            txtDriverName =(javax.swing.JComboBox)java.beans.Beans.instantiate(getClass().getClassLoader(), "bakery/view/invoice.InvoicePanelDrag_txtCustomerName");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
        jLabel19 = new javax.swing.JLabel();
        try {
            txtCarNumber =(javax.swing.JComboBox)java.beans.Beans.instantiate(getClass().getClassLoader(), "bakery/view/invoice.InvoicePanelDrag_txtCarNumber");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
        txtBakeryNumber = new javax.swing.JTextField();
        jLabel17 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtInVID = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtReturnCustomername = new javax.swing.JLabel();
        txtEmpName = new javax.swing.JLabel();
        txtInvIdSearch = new javax.swing.JTextField();
        txtInVIDReturn = new javax.swing.JLabel();

        InvoiceDialog.setBackground(new java.awt.Color(0, 153, 204));
        InvoiceDialog.setAutoscrolls(true);

        jPanel2.setBackground(new java.awt.Color(0, 153, 204));
        jPanel2.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jScrollPane1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jScrollPane1MouseClicked(evt);
            }
        });

        itemsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "الاجمالي", "السعر", "الوزن", "العدد", "اسم المخبز", "ID", "الغاء"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, true, false, true, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        itemsTable.setColumnSelectionAllowed(true);
        itemsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                itemsTableMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                itemsTableMouseEntered(evt);
            }
        });
        itemsTable.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                itemsTableKeyReleased(evt);
            }
        });
        jScrollPane1.setViewportView(itemsTable);

        jPanel4.setBackground(new java.awt.Color(51, 51, 51));
        jPanel4.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        btnAdd.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(0, 0, 0));
        btnAdd.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/add.png"))); // NOI18N
        btnAdd.setText("اضافة");
        btnAdd.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });

        btnUpdateStatements.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnUpdateStatements.setForeground(new java.awt.Color(0, 0, 0));
        btnUpdateStatements.setText("تعديل في الثوابت");
        btnUpdateStatements.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnUpdateStatements.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateStatementsActionPerformed(evt);
            }
        });

        txtDateOfInvoiceForBack.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtDateOfInvoiceForBack.setForeground(new java.awt.Color(255, 255, 255));

        txtLastCasherNameForBack.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtLastCasherNameForBack.setForeground(new java.awt.Color(255, 255, 255));

        btnDeleteAll1.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnDeleteAll1.setForeground(new java.awt.Color(0, 0, 0));
        btnDeleteAll1.setText("حذف الجميع");
        btnDeleteAll1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnDeleteAll1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteAll1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(txtLastCasherNameForBack, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDateOfInvoiceForBack, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUpdateStatements, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDeleteAll1, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(29, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(63, 63, 63)
                .addComponent(btnAdd)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnUpdateStatements)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnDeleteAll1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtDateOfInvoiceForBack, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtLastCasherNameForBack, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(58, Short.MAX_VALUE))
        );

        jPanel5.setBackground(new java.awt.Color(51, 51, 51));
        jPanel5.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jPanel6.setBackground(new java.awt.Color(51, 51, 51));
        jPanel6.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setText("المتبقي:");

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(255, 255, 255));
        jLabel18.setText("الاجمالي");

        txtGrandTotal.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtGrandTotal.setForeground(new java.awt.Color(0, 0, 0));
        txtGrandTotal.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtGrandTotal.setText("0.0");
        txtGrandTotal.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtGrandTotalFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtGrandTotalFocusLost(evt);
            }
        });
        txtGrandTotal.addInputMethodListener(new java.awt.event.InputMethodListener() {
            public void caretPositionChanged(java.awt.event.InputMethodEvent evt) {
                txtGrandTotalCaretPositionChanged(evt);
            }
            public void inputMethodTextChanged(java.awt.event.InputMethodEvent evt) {
            }
        });
        txtGrandTotal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtGrandTotalActionPerformed(evt);
            }
        });
        txtGrandTotal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtGrandTotalKeyReleased(evt);
            }
        });

        txtGrandRemain.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtGrandRemain.setForeground(new java.awt.Color(0, 0, 0));
        txtGrandRemain.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtGrandRemain.setText("0.0");
        txtGrandRemain.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtGrandRemainFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtGrandRemainFocusLost(evt);
            }
        });
        txtGrandRemain.addInputMethodListener(new java.awt.event.InputMethodListener() {
            public void caretPositionChanged(java.awt.event.InputMethodEvent evt) {
                txtGrandRemainCaretPositionChanged(evt);
            }
            public void inputMethodTextChanged(java.awt.event.InputMethodEvent evt) {
            }
        });
        txtGrandRemain.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtGrandRemainActionPerformed(evt);
            }
        });
        txtGrandRemain.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtGrandRemainKeyReleased(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("المدفوع");

        txtPayedValue.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtPayedValue.setForeground(new java.awt.Color(0, 0, 0));
        txtPayedValue.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtPayedValue.setText("0.0");
        txtPayedValue.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtPayedValueFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtPayedValueFocusLost(evt);
            }
        });
        txtPayedValue.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPayedValueKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtGrandTotal, javax.swing.GroupLayout.DEFAULT_SIZE, 137, Short.MAX_VALUE)
                    .addComponent(txtGrandRemain)
                    .addComponent(txtPayedValue, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel18)
                    .addComponent(jLabel12)
                    .addComponent(jLabel6))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel18)
                    .addComponent(txtGrandTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtPayedValue, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 9, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(txtGrandRemain, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        TodayDate.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        TodayDate.setForeground(new java.awt.Color(255, 255, 255));
        TodayDate.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        LiveTimes.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        LiveTimes.setForeground(new java.awt.Color(255, 255, 255));
        LiveTimes.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        txtwrittenTotal.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtwrittenTotal.setForeground(new java.awt.Color(255, 255, 255));
        txtwrittenTotal.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        txtwrittenTotal.setText("القيمة");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(39, 39, 39)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(LiveTimes, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(TodayDate, javax.swing.GroupLayout.DEFAULT_SIZE, 215, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txtwrittenTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 378, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 24, Short.MAX_VALUE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(txtwrittenTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(TodayDate, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(LiveTimes, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())))
        );

        btnPrint.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnPrint.setForeground(new java.awt.Color(0, 0, 0));
        btnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/print.png"))); // NOI18N
        btnPrint.setText("دفع/طباعة");
        btnPrint.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrintActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1073, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnPrint, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnPrint, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        txtSalePanel.setBackground(new java.awt.Color(51, 51, 51));

        jPanel7.setBackground(new java.awt.Color(51, 51, 51));
        jPanel7.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        txtCustomerName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCustomerNameActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("السواق");

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(255, 255, 255));
        jLabel16.setText("المتعهد");

        txtDriverName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDriverNameActionPerformed(evt);
            }
        });

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(255, 255, 255));
        jLabel19.setText("رقم السيارة");

        txtCarNumber.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCarNumberActionPerformed(evt);
            }
        });

        txtBakeryNumber.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtBakeryNumber.setForeground(new java.awt.Color(51, 51, 51));
        txtBakeryNumber.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtBakeryNumber.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBakeryNumberActionPerformed(evt);
            }
        });
        txtBakeryNumber.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtBakeryNumberKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBakeryNumberKeyReleased(evt);
            }
        });

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(255, 255, 255));
        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("رقم المطحن");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtCustomerName, javax.swing.GroupLayout.Alignment.TRAILING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtDriverName, javax.swing.GroupLayout.Alignment.TRAILING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtCarNumber, javax.swing.GroupLayout.Alignment.TRAILING, 0, 344, Short.MAX_VALUE)
                    .addComponent(txtBakeryNumber))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel17)
                    .addComponent(jLabel4)
                    .addComponent(jLabel19)
                    .addComponent(jLabel16))
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCustomerName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCarNumber, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDriverName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtBakeryNumber, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel17))
                .addContainerGap(32, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout txtSalePanelLayout = new javax.swing.GroupLayout(txtSalePanel);
        txtSalePanel.setLayout(txtSalePanelLayout);
        txtSalePanelLayout.setHorizontalGroup(
            txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(txtSalePanelLayout.createSequentialGroup()
                .addGap(419, 419, 419)
                .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(457, 457, 457))
        );
        txtSalePanelLayout.setVerticalGroup(
            txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, txtSalePanelLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel3.setBackground(new java.awt.Color(51, 51, 51));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("رقم الفاتورة:");

        txtInVID.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtInVID.setForeground(new java.awt.Color(255, 255, 255));
        txtInVID.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        txtInVID.setText("0");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/reports.png"))); // NOI18N
        jLabel3.setText("ادارة الفواتير");

        txtReturnCustomername.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtReturnCustomername.setForeground(new java.awt.Color(255, 255, 255));

        txtEmpName.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtEmpName.setForeground(new java.awt.Color(255, 255, 255));
        txtEmpName.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        txtInvIdSearch.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtInvIdSearch.setForeground(new java.awt.Color(0, 0, 0));
        txtInvIdSearch.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtInvIdSearch.setText("0");
        txtInvIdSearch.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtInvIdSearchFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtInvIdSearchFocusLost(evt);
            }
        });
        txtInvIdSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtInvIdSearchActionPerformed(evt);
            }
        });
        txtInvIdSearch.addPropertyChangeListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                txtInvIdSearchPropertyChange(evt);
            }
        });
        txtInvIdSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtInvIdSearchKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtInvIdSearchKeyTyped(evt);
            }
        });

        txtInVIDReturn.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtInVIDReturn.setForeground(new java.awt.Color(255, 255, 255));
        txtInVIDReturn.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        txtInVIDReturn.setText("0");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtEmpName, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtReturnCustomername, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 309, Short.MAX_VALUE)
                .addComponent(txtInVIDReturn, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtInvIdSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtInVID, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel1)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtReturnCustomername, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtEmpName, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtInVID, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel3)
                        .addComponent(txtInvIdSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtInVIDReturn, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(21, 21, 21))
        );

        javax.swing.GroupLayout InvoiceDialogLayout = new javax.swing.GroupLayout(InvoiceDialog);
        InvoiceDialog.setLayout(InvoiceDialogLayout);
        InvoiceDialogLayout.setHorizontalGroup(
            InvoiceDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(InvoiceDialogLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(InvoiceDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, InvoiceDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(txtSalePanel, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(280, 280, 280))
        );
        InvoiceDialogLayout.setVerticalGroup(
            InvoiceDialogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(InvoiceDialogLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(txtSalePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(InvoiceDialog, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(InvoiceDialog, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void itemsTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_itemsTableMouseClicked

    }//GEN-LAST:event_itemsTableMouseClicked

    private void itemsTableMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_itemsTableMouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_itemsTableMouseEntered

    private void itemsTableKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_itemsTableKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_itemsTableKeyReleased

    private void jScrollPane1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jScrollPane1MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_jScrollPane1MouseClicked

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
//        addNewItemRow();
//        SwingUtilities.invokeLater(() -> {
//            setupCountCellEditor();
//            if (newRow < itemsTableModel.getRowCount()) {
//                itemsTable.editCellAt(newRow, 2);
//                Component editor = itemsTable.getEditorComponent();
//                if (editor != null) {
//                    editor.requestFocusInWindow();
//                }
//            }
//        });
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnUpdateStatementsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateStatementsActionPerformed
        try {

            Object[] options = {"نعم", "لا"};
            int result = JOptionPane.showOptionDialog(
                    this,
                    "هل تريد بالتأكيد حذف هذا البند؟",
                    "تأكيد",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[1] // default selection
            );

            if (result == 0) { // "نعم" was pressed
//                removeSelectedItemRow();
            }
        } catch (Exception e) {
            showError("خطأ", e.getMessage());
        }
    }//GEN-LAST:event_btnUpdateStatementsActionPerformed

    private void btnDeleteAll1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteAll1ActionPerformed

    }//GEN-LAST:event_btnDeleteAll1ActionPerformed

    private void txtGrandTotalFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtGrandTotalFocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_txtGrandTotalFocusGained

    private void txtGrandTotalFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtGrandTotalFocusLost
        // TODO add your handling code here:
    }//GEN-LAST:event_txtGrandTotalFocusLost

    private void txtGrandTotalCaretPositionChanged(java.awt.event.InputMethodEvent evt) {//GEN-FIRST:event_txtGrandTotalCaretPositionChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_txtGrandTotalCaretPositionChanged

    private void txtGrandTotalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtGrandTotalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtGrandTotalActionPerformed
    private double parseDoubleSafe(Object value) {
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (Exception e) {
            return 0.0;
        }
    }
    private void txtGrandTotalKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtGrandTotalKeyReleased
        txtwrittenTotal.setText(ArabicCurrencyFormatter.formatCurrency(parseDoubleSafe(txtGrandTotal.getText())));
    }//GEN-LAST:event_txtGrandTotalKeyReleased

    private void txtGrandRemainFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtGrandRemainFocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_txtGrandRemainFocusGained

    private void txtGrandRemainFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtGrandRemainFocusLost
        // TODO add your handling code here:
    }//GEN-LAST:event_txtGrandRemainFocusLost

    private void txtGrandRemainCaretPositionChanged(java.awt.event.InputMethodEvent evt) {//GEN-FIRST:event_txtGrandRemainCaretPositionChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_txtGrandRemainCaretPositionChanged

    private void txtGrandRemainActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtGrandRemainActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtGrandRemainActionPerformed

    private void txtGrandRemainKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtGrandRemainKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtGrandRemainKeyReleased

    private void txtPayedValueFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtPayedValueFocusGained

    }//GEN-LAST:event_txtPayedValueFocusGained

    private void txtPayedValueFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtPayedValueFocusLost

    }//GEN-LAST:event_txtPayedValueFocusLost

    private void txtPayedValueKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPayedValueKeyReleased

    }//GEN-LAST:event_txtPayedValueKeyReleased

    private void btnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrintActionPerformed
        try {
            // Validate bakery number
            if (txtBakeryNumber.getText() == null || txtBakeryNumber.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "يرجى إدخال رقم المطحن", "خطأ", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate driver selection
            if (txtDriverName.getSelectedItem() == null || !(txtDriverName.getSelectedItem() instanceof CustomerComboItem)) {
                JOptionPane.showMessageDialog(this, "يرجى اختيار السائق", "خطأ", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate bakery invoice map
            if (bakeryInvoiceMap == null || bakeryInvoiceMap.isEmpty()) {
                JOptionPane.showMessageDialog(this, "لا يوجد بيانات للطباعة", "خطأ", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Process bakery number constant
            Constant cons = processBakeryNumberConstant();
            if (cons == null) {
                return; // Error already shown to user
            }

            // Process each invoice
            boolean anySuccess = false;
            for (BakeryInvoiceDTO value : bakeryInvoiceMap.values()) {
                if (value == null) {
                    continue;
                }

                try {
                    // Update customer remained values
                    updateCustomerRemainedValues(value);

                    BakeryInvoice invoiceToSave = convertToBakeryInvoice(value);
                    // Save invoice and items
                    if (!invoiceService.save(invoiceToSave)) {
                        JOptionPane.showMessageDialog(this, "فشل حفظ الفاتورة", "خطأ", JOptionPane.ERROR_MESSAGE);
                        continue;
                    }

                    // Save invoice items
                    if (!saveInvoiceItems(value, invoiceToSave.getId())) {
                        continue;
                    }

                    // Print dialog
                    printInvoice(invoiceToSave.getId(), cons);
                    anySuccess = true;

                } catch (Exception e) {
                    logError("Error processing invoice for customer: " + value.getCustomerId(), e);
                    JOptionPane.showMessageDialog(this,
                            "حدث خطأ أثناء معالجة الفاتورة للعميل: " + value.getCustomerId(),
                            "خطأ", JOptionPane.ERROR_MESSAGE);
                }
            }

            if (anySuccess) {
                // Clear table only if at least one invoice was processed successfully
                itemsTableModel.setRowCount(0);
                calculateGrandTotal();
                bakeryInvoiceMap.clear();
            }

        } catch (Exception ex) {
            logError("Unexpected error in print action", ex);
            JOptionPane.showMessageDialog(this,
                    "حدث خطأ غير متوقع: " + ex.getMessage(),
                    "خطأ", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnPrintActionPerformed
    private Constant processBakeryNumberConstant() {
        try {
            Optional<Constant> retrieved = constantDao.getByValue(txtBakeryNumber.getText());
            Constant cons = new Constant();
            cons.setName("رقم المطحن");
            cons.setValue(txtBakeryNumber.getText());

            if (!retrieved.isPresent()) {
                if (!constantDao.insert(cons)) {
                    JOptionPane.showMessageDialog(this, "فشل حفظ رقم المطحن", "خطأ", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
            } else {
                cons = retrieved.get();
            }
            return cons;
        } catch (Exception e) {
            logError("Error processing bakery number", e);
            JOptionPane.showMessageDialog(this, "حدث خطأ أثناء معالجة رقم المطحن", "خطأ", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void updateCustomerRemainedValues(BakeryInvoiceDTO value) {
        try {
            for (int i = 0; i < itemsTableModel.getRowCount(); i++) {
                Object idObj = itemsTableModel.getValueAt(i, 5);
                if (idObj == null) {
                    continue;
                }

                int id = Integer.parseInt(idObj.toString());
                if (id == value.getCustomerId()) {
                    Object countObj = itemsTableModel.getValueAt(i, 3);
                    if (countObj == null) {
                        continue;
                    }

                    double countForCheck = Double.parseDouble(countObj.toString());
                    Customer customer = customerService.findById(value.getCustomerId()).orElse(null);
                    if (customer != null && customer.getRemained() != countForCheck) {
                        customer.setRemained(countForCheck);
                        if (customerService.update(customer)) {
                            System.out.println("تم تعديل حصة المخبز للعميل: " + value.getCustomerId());
                        }
                    }
                }
            }
        } catch (Exception e) {
            logError("Error updating customer remained values", e);
            throw e;
        }
    }

    private boolean saveInvoiceItems(BakeryInvoiceDTO value, Long invoiceId) {
        try {
            List<InvoiceItem> invoiceitems = value.getInvoiceItmes();
            if (invoiceitems == null) {
                return false;
            }

            for (InvoiceItem inv : invoiceitems) {
                inv.setBakeryInvoiceId(invoiceId);
                if (!invoiceItemService.save(inv)) {
                    JOptionPane.showMessageDialog(this,
                            "فشل حفظ عناصر الفاتورة",
                            "خطأ", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            logError("Error saving invoice items", e);
            throw e;
        }
    }

    private void printInvoice(Long invoiceId, Constant cons) {
        try {
            int result = JOptionPane.showConfirmDialog(this, "هل تريد طباعة الفاتورة الآن؟", "طباعة", JOptionPane.YES_NO_OPTION);

            HashMap<String, Object> para = new HashMap<>();
            para.put("invoiceId", invoiceId);
            para.put("constantId", cons.getId());
            para.put("driverName", ((CustomerComboItem) txtDriverName.getSelectedItem()).getDisplayName());

            String reportPath = "src\\bakery\\Reports\\LastInvoice.jasper";
            ReportView2 r = new ReportView2(reportPath, para);

            if (result == JOptionPane.YES_OPTION) {
                r.view1(); // Immediate print
            } else {
                r.view(); // Preview
            }
        } catch (Exception e) {
            logError("Error printing invoice", e);
            JOptionPane.showMessageDialog(this,
                    "حدث خطأ أثناء الطباعة",
                    "خطأ", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBillCount() {
        try {
            Long countbill = Long.parseLong(txtInVID.getText());
            if (dayModelService.updateBillCount(dayModelId, (globalBillCount + itemsTableModel.getRowCount()))) {
                System.out.println("Updated Day Model count : " + (globalBillCount + itemsTableModel.getRowCount()));
                loadBillCount();
            } else {
                JOptionPane.showMessageDialog(null, "لم يتم تعديل العدد");
            }

        } catch (Exception e) {
            e.getStackTrace();
        }
    }

    private BakeryInvoice convertToBakeryInvoice(BakeryInvoiceDTO dto) {
        return BakeryInvoice.builder()
                .id(dto.getId())
                .customerId(dto.getCustomerId())
                .dayModelId(dto.getDayModelId())
                .total(dto.getTotal())
                .carNumber(dto.getCarNumber())
                .destination(dto.getDestination())
                .invoiceDayCount(dto.getInvoiceDayCount())
                .driverId(dto.getDriverId())
                .writenTotal(dto.getWritenTotal())
                .createdBy(dto.getCreatedBy())
                .createdDate(dto.getCreatedDate())
                .updatedBy(dto.getUpdatedBy())
                .updatedDate(dto.getUpdatedDate())
                .build();
    }
    private void txtBakeryNumberActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBakeryNumberActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBakeryNumberActionPerformed

    private void txtBakeryNumberKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBakeryNumberKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBakeryNumberKeyPressed

    private void txtBakeryNumberKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBakeryNumberKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBakeryNumberKeyReleased

    private void txtCustomerNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCustomerNameActionPerformed

    }//GEN-LAST:event_txtCustomerNameActionPerformed

    private void txtDriverNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDriverNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDriverNameActionPerformed

    private void txtCarNumberActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCarNumberActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCarNumberActionPerformed

    private void txtInvIdSearchFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtInvIdSearchFocusGained
        if (txtInvIdSearch.getText().equals("0")) {
            txtInvIdSearch.setText("");
        }
    }//GEN-LAST:event_txtInvIdSearchFocusGained

    private void txtInvIdSearchFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtInvIdSearchFocusLost
        if (txtInvIdSearch.getText().equals("")) {
            txtInvIdSearch.setText("0");
        }
    }//GEN-LAST:event_txtInvIdSearchFocusLost

    private void txtInvIdSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtInvIdSearchActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtInvIdSearchActionPerformed

    private void txtInvIdSearchPropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_txtInvIdSearchPropertyChange
        // TODO add your handling code here:
    }//GEN-LAST:event_txtInvIdSearchPropertyChange

    private void txtInvIdSearchKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtInvIdSearchKeyReleased
//        try {
//            Long invId = Long.parseLong(txtInvIdSearch.getText());
//            Optional<BakeryInvoice> found = invoiceService.findById(invId);
//            if (found.isPresent()) {
//                invoiceForUpdate = found.get();
//                loadInvoiceData();
//            } else {
//                showError("لا يوجد فاتورة ب هذا الرقم", "خطأ");
//            }
//
//        } catch (NumberFormatException e) {
//            showError("لا يسمح الا ب ارقام في رقم الفاتورة", e.getMessage());
//        }
    }//GEN-LAST:event_txtInvIdSearchKeyReleased

    private void txtInvIdSearchKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtInvIdSearchKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtInvIdSearchKeyTyped


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel InvoiceDialog;
    private javax.swing.JLabel LiveTimes;
    private javax.swing.JLabel TodayDate;
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnDeleteAll1;
    private javax.swing.JButton btnPrint;
    private javax.swing.JButton btnUpdateStatements;
    private javax.swing.JTable itemsTable;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField txtBakeryNumber;
    private javax.swing.JComboBox<ContractorCar> txtCarNumber;
    private javax.swing.JComboBox<CustomerComboItem> txtCustomerName;
    private javax.swing.JLabel txtDateOfInvoiceForBack;
    private javax.swing.JComboBox<CustomerComboItem> txtDriverName;
    private javax.swing.JLabel txtEmpName;
    private javax.swing.JTextField txtGrandRemain;
    private javax.swing.JTextField txtGrandTotal;
    private javax.swing.JLabel txtInVID;
    private javax.swing.JLabel txtInVIDReturn;
    private javax.swing.JTextField txtInvIdSearch;
    private javax.swing.JLabel txtLastCasherNameForBack;
    private javax.swing.JTextField txtPayedValue;
    private javax.swing.JLabel txtReturnCustomername;
    private javax.swing.JPanel txtSalePanel;
    private javax.swing.JLabel txtwrittenTotal;
    // End of variables declaration//GEN-END:variables
}
