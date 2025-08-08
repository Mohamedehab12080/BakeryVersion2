package bakery.view.invoice;

import bakery.TOOLS.ReportView2;
import bakery.TOOLS.TableCustomForInvoiceAdd;
import bakery.dao.ConstantDAOImpl;
import bakery.dao.ContractorCarDao;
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
import bakery.service.InventoryServiceImpl;
import bakery.service.InvoiceItemServiceImpl;
import bakery.service.interfaces.CustomerServiceInterface;
import bakery.service.interfaces.DayModelServiceInterface;
import bakery.service.interfaces.InvStatementServiceInterface;
import bakery.service.interfaces.InventoryServiceInterface;
import bakery.service.interfaces.InvoiceItemServiceInterface;
import bakery.utils.components.FilterableComboBox;
import bakery.utils.constants.ArabicCurrencyFormatter;
import bakery.utils.constants.CustomerComboItem;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.TimeZone;
import java.util.Vector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;

import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableCellRenderer;

import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

public final class InvoicePanelDrag extends javax.swing.JPanel {

    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final int COMPONENT_HEIGHT = 36;
    private static final Color TABLE_SELECTION = new Color(25, 118, 210); // Modern Blue
    private static final Color SECONDARY_COLOR = new Color(245, 245, 245); // Light Gray
    private static final Color TEXT_COLOR = new Color(51, 51, 51); // Dark Gray for readability
    private static final Color ERROR_COLOR = new Color(239, 83, 80);        // Soft Red

    private final BakeryInvoiceService invoiceService;
    private final InvoiceItemServiceInterface invoiceItemService;
    private final InvStatementServiceInterface statementService;
    private final CustomerServiceInterface customerService;
    private final InventoryServiceInterface inventoryService;
    private List<CustomerComboItem> allContractorCustomers = new ArrayList<>();
    private List<CustomerComboItem> allBakeryCustomers = new ArrayList<>();
    private List<ContractorCar> allCars = new ArrayList<>();
    private List<CustomerComboItem> allDrivers = new ArrayList<>();
    private FilterableComboBox<CustomerComboItem> bakeryComboFilter;
    private FilterableComboBox<ContractorCar> carNumberComboFilter;
    private ContractorCarDao carService;
    private FilterableComboBox<CustomerComboItem> contractorComboFilter;
    private FilterableComboBox<CustomerComboItem> driverComboFilter;

    private FilterableComboBox<InvStatement> statementsComboFilter;
    private boolean success = false;
    private List<InvoiceItem> invoiceItems = new ArrayList<>();
    private BakeryInvoice invoiceForUpdate;
    List<InvStatement> availableStatements = new ArrayList<>();
    DefaultTableModel itemsTableModel;
    private Long dayModelId;
    private int lastEditingRow = -1;
    private int lastEditingCol = -1;
    private SimpleDateFormat df;
    private double globalCount = 0.0;
    private LocalDate todayDate;
    private String formattedDate;
    private SimpleDateFormat timeFormat;
    private Timer t;
    private DayModel dayModel;
    private ConstantDAOImpl constantDao;
    private DayModelServiceInterface dayModelService;

    private double globalWeight;

    public InvoicePanelDrag(DayModel dayModel) {
        initComponents();
        txtInvIdSearch.setEnabled(false);
        txtProductNameCompo.setEnabled(false);
        txtPayedValue.setEnabled(false);
        jPanel4.setEnabled(false);
        btnAdd.setEnabled(false);
        btnUpdateStatements.setEnabled(false);
        btnDeleteAll1.setEnabled(false);
        this.carService = new ContractorCarDao();
        this.globalWeight = 0.0;
        TableCustomForInvoiceAdd.apply(jScrollPane1, TableCustomForInvoiceAdd.TableType.MULTI_LINE);
        todayDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH);
        formattedDate = todayDate.format(formatter);
        TodayDate.setText(formattedDate);
        getLiveTime();
        this.itemsTableModel = (DefaultTableModel) itemsTable.getModel();
        this.customerService = new CustomerServiceImpl();
        this.statementService = new InvStatementServiceImpl();
        this.invoiceItemService = new InvoiceItemServiceImpl();
        this.invoiceService = new BakeryInvoiceService();
        this.inventoryService = new InventoryServiceImpl();
        this.constantDao = new ConstantDAOImpl();
        this.dayModelService = new DayModelServiceImpl();
        this.dayModel = dayModel;
        this.dayModelId = dayModel.getId();
        loadBillCountForFirst();
        loadBakeryNumber();
        setupContractorComboBox();
        setupStatementComboBox();
        setupItemsTable();
        setupBakeryComboBox();
        setupCarNumberCompo();
        setupDriverComboBox();

    }

    public InvoicePanelDrag(Long InvoiceId, BakeryInvoice bakeryInvoice) {
        initComponents();
        TableCustomForInvoiceAdd.apply(jScrollPane1, TableCustomForInvoiceAdd.TableType.MULTI_LINE);
        todayDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH);
        formattedDate = todayDate.format(formatter);
        TodayDate.setText(formattedDate);
        getLiveTime();
        this.itemsTableModel = (DefaultTableModel) itemsTable.getModel();
        this.customerService = new CustomerServiceImpl();
        this.statementService = new InvStatementServiceImpl();
        this.invoiceItemService = new InvoiceItemServiceImpl();
        this.invoiceService = new BakeryInvoiceService();
        this.inventoryService = new InventoryServiceImpl();
        this.constantDao = new ConstantDAOImpl();
        loadBakeryNumber();
        setupContractorComboBox();
        setupStatementComboBox();
        setupItemsTable();
        setupBakeryComboBox();
        setupDriverComboBox();

        this.invoiceForUpdate = bakeryInvoice;
        txtInvIdSearch.setText(String.valueOf(InvoiceId));

    }

    private void loadBakeryNumber() {
        Optional<Constant> retrieved = constantDao.getByName("رقم المطحن");
        txtBakeryNumber.setText(retrieved.isPresent() ? retrieved.get().getValue() : "");
    }

    public void loadBillCountForFirst() {
        if (dayModel != null) {
            txtInVID.setText(String.valueOf(dayModel.getBillCount() + 1));
        } else {
            txtInVID.setText("1"); // Fallback if no dayModel found
        }
    }

    public void loadBillCount() {

        if (dayModelId != null) {
            Optional<DayModel> optD = dayModelService.findById(dayModelId);
            System.out.println("Called Bill Count ");
            if (optD.isPresent()) {
                dayModel = optD.get();
                txtInVID.setText("" + (dayModel.getBillCount() + 1));
                System.out.println("Updated Bill count : " + dayModel.getBillCount() + 1);
            }
        }

    }

    public void getLiveTime() {
        TimeZone.setDefault(TimeZone.getTimeZone("Egypt"));
        t = new Timer(0, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                timeFormat = new SimpleDateFormat("hh:mm:ss a", new Locale("en"));
                String tt = timeFormat.format(new Date());
                LiveTimes.setText(tt);
            }
        });
        t.start();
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

    private static final String PREFERRED_KEYWORD_1 = "دقيق";
    private static final String PREFERRED_KEYWORD_2 = "نخالة";

    private void loadAvailableStatements() {
        try {
            List<InvStatement> statements = statementService.findAll();
            availableStatements.clear();
            statementsComboFilter.clear();

            // ✅ Extract and order statements
            List<InvStatement> orderedStatements = orderStatements(statements);

            // ✅ Populate availableStatements and ComboBox
            for (InvStatement statement : orderedStatements) {
                availableStatements.add(statement);
                statementsComboFilter.addItem(statement);
            }

            // ✅ Add rows for each statement
            addZeroRows(orderedStatements);

        } catch (Exception e) {
            showError("فشل تحميل البيانات", e.getMessage());
        }
    }

    private List<InvStatement> orderStatements(List<InvStatement> statements) {
        InvStatement preferredStatement = null;
        InvStatement secondPreferredStatement = null;
        List<InvStatement> remaining = new ArrayList<>();

        for (InvStatement statement : statements) {
            if (preferredStatement == null && statement.getName().startsWith(PREFERRED_KEYWORD_1)) {
                preferredStatement = statement;
            } else if (secondPreferredStatement == null && statement.getName().startsWith(PREFERRED_KEYWORD_2)) {
                secondPreferredStatement = statement;
            } else {
                remaining.add(statement);
            }
        }

        List<InvStatement> ordered = new ArrayList<>();
        if (preferredStatement != null) {
            ordered.add(preferredStatement);
        }
        if (secondPreferredStatement != null) {
            ordered.add(secondPreferredStatement);
        }
        ordered.addAll(remaining);
        return ordered;
    }

    private void addZeroRows(List<InvStatement> statements) {
        for (int i = 0; i < statements.size(); i++) {
            boolean focus = (i == 0); // ✅ Focus only on the first statement
            addZeroRow(statements.get(i), focus);
        }
    }

    private void addZeroRow(InvStatement statement, boolean focus) {
        Vector<Object> rowData = new Vector<>();
        rowData.add(0.0);  // price
        rowData.add(0.0);  // weight
        rowData.add(0.0);  // quantity
        rowData.add(statement);  // statement
        if (itemsTableModel.getColumnCount() > 4) {
            rowData.add(false);  // Remove checkbox if column exists
        }

        int newRow = itemsTableModel.getRowCount();
        itemsTableModel.addRow(rowData);

        if (focus) {
            SwingUtilities.invokeLater(() -> {
                setupCountCellEditor();
                if (newRow < itemsTableModel.getRowCount()) {
                    itemsTable.editCellAt(newRow, 2);
                    Component editor = itemsTable.getEditorComponent();
                    if (editor != null) {
                        editor.requestFocusInWindow();
                    }
                }
            });
        }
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

    private void setupBakeryComboBox() {
        // Apply font and colors
        txtBakeryName.setFont(LABEL_FONT);
        txtBakeryName.setBackground(SECONDARY_COLOR);
        txtBakeryName.setForeground(TEXT_COLOR);
        txtBakeryName.setPreferredSize(new Dimension(250, COMPONENT_HEIGHT)); // Optional if not needed in layout

        // Custom renderer
        txtBakeryName.setRenderer(new DefaultListCellRenderer() {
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
        bakeryComboFilter = new FilterableComboBox<>(txtBakeryName);
        bakeryComboFilter.setSelectionListener(this::onBakerySelected);
    }

    private void setupCarNumberCompo() {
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

    }

    private void loadCarsBySelectedContracor(CustomerComboItem selected) {
        if (selected != null) {
            List<ContractorCar> cars = carService.findByContractorId(selected.getId());
            allCars.clear();
            allCars.addAll(cars);

            carNumberComboFilter.setItems(cars);

        }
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
    }

    private void setupStatementComboBox() {
        // Apply font and colors
        txtProductNameCompo.setFont(LABEL_FONT);
        txtProductNameCompo.setBackground(Color.WHITE);
        txtProductNameCompo.setForeground(Color.BLACK);
        txtProductNameCompo.setPreferredSize(new Dimension(250, COMPONENT_HEIGHT)); // Optional if not needed in layout

        // Custom renderer
        txtProductNameCompo.setRenderer(new DefaultListCellRenderer() {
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
        statementsComboFilter = new FilterableComboBox<>(txtProductNameCompo);
        statementsComboFilter.setSelectionListener(this::onStatementSelection);
        loadAvailableStatements();
    }

    private Vector<String> getColumnNames() {
        Vector<String> columnNames = new Vector<>();
        for (int i = 0; i < itemsTableModel.getColumnCount(); i++) {
            columnNames.add(itemsTableModel.getColumnName(i));
        }
        return columnNames;
    }

    // Call this during table initialization
    private void setupTableListeners() {
        itemsTable.addPropertyChangeListener("tableCellEditor", evt -> {
            if (itemsTable.getCellEditor() == null) {
                // Editing finished
                lastEditingRow = -1;
                lastEditingCol = -1;
            } else {
                // Editing started
                lastEditingRow = itemsTable.getEditingRow();
                lastEditingCol = itemsTable.getEditingColumn();
            }
        });
    }

    private void setupItemsTable() {
        try {
            // 1. Preserve existing data and columns
            Vector<Vector> dataVector = itemsTableModel.getDataVector();
            Vector<String> columnIdentifiers = new Vector<>(getColumnNames());

            // 2. Create custom table model
            itemsTableModel = new DefaultTableModel(dataVector, columnIdentifiers) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    if (row < 0 || row >= getRowCount() || column < 0 || column >= getColumnCount()) {
                        return false;
                    }
                    // Column 4 (remove checkbox) is always editable
                    return column == 4 || (column >= 1 && column <= 3);
                }

                @Override
                public Class<?> getColumnClass(int columnIndex) {
                    return columnIndex == 4 ? Boolean.class : super.getColumnClass(columnIndex);
                }
            };

            itemsTable.setModel(itemsTableModel);
            setupTableListeners(); // Initialize editing tracking

            // 3. Configure statement column (column 3)
            if (itemsTable.getColumnModel().getColumnCount() > 3) {
                configureStatementColumn();
            }

            // 4. Configure remove checkbox column (column 4)
            if (itemsTable.getColumnModel().getColumnCount() > 4) {
                configureRemoveColumn();
            }

            // 5. Add table model listener
            itemsTableModel.addTableModelListener(this::handleTableModelChanges);

            // 6. Pre-select "دقيق" in first row if available
            preselectDefaultStatement();

        } catch (Exception e) {
            handleSetupError(e);
        }
    }

    private void configureStatementColumn() {
        TableColumn statementColumn = itemsTable.getColumnModel().getColumn(3);

        statementColumn.setCellEditor(new DefaultCellEditor(statementsComboFilter.getComboBox()) {
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                    boolean isSelected, int row, int column) {
                try {
                    // Filter out statements already used in other rows
                    List<InvStatement> usedStatements = getUsedStatements(row);
                    List<InvStatement> available = availableStatements.stream()
                            .filter(st -> !usedStatements.contains(st))
                            .collect(Collectors.toList());

                    statementsComboFilter.setItems(available);
                    return super.getTableCellEditorComponent(table, value, isSelected, row, column);
                } catch (Exception e) {
                    showError("Error setting up statement editor", e.getMessage());
                    return new JLabel("Error");
                }
            }
        });

        // Add selection listener to handle statement selection
        statementsComboFilter.getComboBox().addActionListener(e -> {
            InvStatement selected = (InvStatement) statementsComboFilter.getComboBox().getSelectedItem();
            onStatementSelection(selected);
        });
    }

    private List<InvStatement> getUsedStatements(int excludeRow) {
        List<InvStatement> usedStatements = new ArrayList<>();
        for (int i = 0; i < itemsTableModel.getRowCount(); i++) {
            if (i != excludeRow) {
                Object value = itemsTableModel.getValueAt(i, 3);
                if (value instanceof InvStatement) {
                    usedStatements.add((InvStatement) value);
                }
            }
        }
        return usedStatements;
    }

    private void configureRemoveColumn() {
        TableColumn removeColumn = itemsTable.getColumnModel().getColumn(4);

        // Create a proper checkbox for editing
        JCheckBox checkBoxEditor = new JCheckBox("الغاء الصف");
        checkBoxEditor.setFont(LABEL_FONT);
        checkBoxEditor.setHorizontalAlignment(JCheckBox.CENTER);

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
        removeColumn.setCellEditor(new DefaultCellEditor(checkBoxEditor) {
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                    boolean isSelected, int row, int column) {
                JCheckBox cb = (JCheckBox) super.getTableCellEditorComponent(table, value, isSelected, row, column);
                cb.setSelected(value instanceof Boolean && (Boolean) value);
                return cb;
            }

            // Ensure the editor stops editing when the checkbox is clicked
            @Override
            public boolean stopCellEditing() {
                fireEditingStopped();
                return super.stopCellEditing();
            }
        });

        // Make sure the column is editable
        removeColumn.setCellEditor(removeColumn.getCellEditor());
    }

    private void handleTableModelChanges(TableModelEvent e) {
        if (e.getFirstRow() < 0 || e.getFirstRow() >= itemsTableModel.getRowCount()) {
            return;
        }

        try {
            if (e.getColumn() == 4) { // Remove checkbox column
                JOptionPane.showMessageDialog(null, "Called Column 4 ");
                handleRemoveCheckboxChange(e);
            } else if (e.getColumn() == 1 || e.getColumn() == 2 || e.getColumn() == 3) {
                // Recalculate totals when quantity, price, or statement changes
                SwingUtilities.invokeLater(this::calculateGrandTotal);
            }
        } catch (Exception ex) {
            showError("Error handling table change", ex.getMessage());
        }
    }

    private void handleRemoveCheckboxChange(TableModelEvent e) {
        if (e.getColumn() != 4) {
            return;
        }

        Boolean remove = (Boolean) itemsTableModel.getValueAt(e.getFirstRow(), 4);
        if (remove != null && remove) {
            SwingUtilities.invokeLater(() -> {
                if (e.getFirstRow() < itemsTableModel.getRowCount()) {
                    itemsTableModel.removeRow(e.getFirstRow());
                    calculateGrandTotal();
                }
            });
        }
    }

    private void preselectDefaultStatement() {
        if (itemsTableModel.getRowCount() > 0 && availableStatements != null) {
            SwingUtilities.invokeLater(() -> {
                availableStatements.stream()
                        .filter(st -> st.getName() != null && st.getName().startsWith("دقيق"))
                        .findFirst()
                        .ifPresent(flour -> itemsTableModel.setValueAt(flour, 0, 3));
            });
        }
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

    private void removeSelectedItemRow() {
        int selectedRow = itemsTable.getSelectedRow();
        if (selectedRow >= 0) {
            ((DefaultTableModel) itemsTableModel).removeRow(selectedRow);
            calculateGrandTotal();
        } else {
            showError("خطأ", "الرجاء اختيار بند للحذف");
        }
    }

    private void removeAllRows() {
        int result = JOptionPane.showConfirmDialog(
                this,
                "هل أنت متأكد أنك تريد حذف جميع البنود؟",
                "تأكيد الحذف",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (result == JOptionPane.YES_OPTION) {
            itemsTableModel.setRowCount(0);
            calculateGrandTotal();
        }
    }

    private void addNewItemRow() {
        try {
            // Check if availableStatements is null or empty
            if (availableStatements == null || availableStatements.isEmpty()) {
                showError("تنبيه", "لا توجد بيانات متاحة لإضافتها.");
                return;
            }

            // 1. Collect selected statements using stream API
            List<InvStatement> selectedStatements = IntStream.range(0, itemsTableModel.getRowCount())
                    .mapToObj(i -> itemsTableModel.getValueAt(i, 3))
                    .filter(InvStatement.class::isInstance)
                    .map(InvStatement.class::cast)
                    .collect(Collectors.toList());
            if (selectedStatements.isEmpty()) {
                List<InvStatement> orderedStatements = orderStatements(availableStatements);
                addZeroRows(orderedStatements);
                return;
            }
            // 2. Filter available statements (using Set for better performance)
            Set<InvStatement> availableSet = new HashSet<>(availableStatements);
            availableSet.removeAll(selectedStatements);
            List<InvStatement> filteredStatements = new ArrayList<>(availableSet);

            if (filteredStatements.isEmpty()) {
                showError("تنبيه", "لا توجد بيانات متاحة لإضافتها.");
                return;
            }

            // 3. Add new row with the first available statement
            InvStatement newStatement = filteredStatements.get(0);
            if (newStatement.getName().equals("نخالة خشنة")) {
                if (filteredStatements.size() > 1) {
                    newStatement = filteredStatements.get(1);
                } else {
                    return;
                }

            }

            int newRow = itemsTableModel.getRowCount();
            System.out.println("Row before : " + newRow);
            // Create new row data - ensure proper column count
            Vector<Object> rowData = new Vector<>();
            rowData.add(0.0);  // Column 0
            rowData.add(0.0);  // Column 1
            rowData.add(0.0);  // Column 2
            rowData.add(newStatement);  // Column 3
            if (itemsTableModel.getColumnCount() > 4) {
                rowData.add(false);  // Column 4 (Remove checkbox)
            }

            itemsTableModel.addRow(rowData);
            double count = parseDoubleSafe(itemsTableModel.getValueAt(0, 2));
            for (int i = 1; i < itemsTableModel.getRowCount(); i++) {
                validateAndCalculate2(i, count);
            }

//// validateAndCalculate2(newRow, count);
//            SwingUtilities.invokeLater(() -> {
//                setupCountCellEditor();
//                if (newRow < itemsTableModel.getRowCount()) {  // Verify row still exists
//                    itemsTable.editCellAt(newRow, 2);
//                    Component editor = itemsTable.getEditorComponent();
//                    if (editor != null) {
//                        editor.requestFocusInWindow();
//                    }
//                }
//            });
        } catch (Exception e) {
            System.out.println("" + e);
            showError("خطأ", "حدث خطأ أثناء إضافة عنصر جديد.");
        }
    }

    private void addNewItemRowForFirstTime(int index) {
        try {
            // 1. Validate available statements
            if (availableStatements == null || availableStatements.isEmpty()) {
                showError("تنبيه", "لا توجد بيانات متاحة لإضافتها.");
                return;
            }

            // 2. Collect currently selected statements using streams
            List<InvStatement> selectedStatements = IntStream.range(0, itemsTableModel.getRowCount())
                    .mapToObj(i -> itemsTableModel.getValueAt(i, 3))
                    .filter(InvStatement.class::isInstance)
                    .map(InvStatement.class::cast)
                    .collect(Collectors.toList());

            // 3. Filter available statements (using Set for better performance)
            Set<InvStatement> availableSet = new HashSet<>(availableStatements);
            availableSet.removeAll(selectedStatements);
            List<InvStatement> filteredStatements = new ArrayList<>(availableSet);

            if (filteredStatements.isEmpty()) {
                showError("تنبيه", "لا توجد بيانات متاحة لإضافتها.");
                return;
            }

            // 4. Validate and adjust index
            index = Math.max(0, Math.min(index, filteredStatements.size() - 1));

            // 5. Create new row with proper data
            InvStatement newStatement = filteredStatements.get(index);
            Vector<Object> rowData = new Vector<>();// Take this into function of addZero table 
            rowData.add(0.0);  //price
            rowData.add(0.0);  //weight
            rowData.add(0.0); //Quantity
            rowData.add(newStatement);  // Statement
            if (itemsTableModel.getColumnCount() > 4) {
                rowData.add(false);  // Remove checkbox if column exists
            }

            // 6. Add row and setup editor
            int newRow = itemsTableModel.getRowCount();
            itemsTableModel.addRow(rowData);

            SwingUtilities.invokeLater(() -> {
                setupCountCellEditor();
                if (newRow < itemsTableModel.getRowCount()) {  // Verify row still exists
                    itemsTable.editCellAt(newRow, 2);
                    Component editor = itemsTable.getEditorComponent();
                    if (editor != null) {
                        editor.requestFocusInWindow();
                    }
                }
            });

        } catch (Exception e) {
            showError("خطأ", "حدث خطأ أثناء إضافة عنصر جديد.");
        }
    }

    private void saveInvoice() {
        try {
            if (!validateInputs()) {
                return;
            }
            prepareInvoiceItems();
            if (invoiceForUpdate == null) {
                createNewInvoice();
            } else {
                updateExistingInvoice();
            }
            success = true;
        } catch (Exception e) {
            e.printStackTrace();
            showError("خطأ أثناء الحفظ", e.getMessage());
        }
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
                    double count = Double.parseDouble(editorField.getText());
                    editorField.setForeground(count < 0 ? ERROR_COLOR : TEXT_COLOR);
                    validateAndCalculate1(count);
                    return super.stopCellEditing();
                } catch (NumberFormatException e) {
                    showError("خطأ في الإدخال", "الرجاء إدخال رقم صحيح");
                    editorField.setForeground(ERROR_COLOR);
                    return false;
                }

            }
        };

        itemsTable.getColumnModel().getColumn(2).setCellEditor(countEditor);
    }

    private void validateAndCalculate1(double count) {
        try {
            if (itemsTableModel.getRowCount() > 1) {
                InvStatement statement = (InvStatement) itemsTableModel.getValueAt(1, 3);
                if (statement != null) {
                    double rowTotal = statement.getPrice();
                    if (statement.getName() != null && statement.getName().startsWith("نخالة")) {
                        globalWeight = count * 1.5;
                        itemsTableModel.setValueAt(globalWeight, 1, 1);
                        rowTotal *= count * 2;
                        itemsTableModel.setValueAt(rowTotal, 1, 0);
                    }
                    for (int i = 2; i < itemsTableModel.getRowCount(); i++) {
                        validateAndCalculate2(i, count);
                    }
                    calculateGrandTotal();

                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            showError("خطأ أثناء الحساب", ex.getMessage());
        }
    }

    private void validateAndCalculate2(int row, double count) {
        try {
            if (itemsTableModel.getRowCount() <= 1 || row < 0) {
                return; // No calculation needed
            }

            Object obj = itemsTableModel.getValueAt(row, 3);
            if (!(obj instanceof InvStatement)) {
                return; // Invalid data type
            }

            InvStatement statement = (InvStatement) obj;
            String statementName = statement.getName();
            double price = statement.getPrice();
            double rowTotal = price;
            System.out.println("Row Total : " + rowTotal);
            if (statementName != null) {
                if (statementName.startsWith("نخالة")) {
                    // نخالة: apply weight and double count
                    globalWeight = count * 1.5;
                    itemsTableModel.setValueAt(String.format("%.2f", globalWeight), row, 1); // Use correct row instead of hard-coded 1
                    rowTotal = price * count * 2;
                } else if (statementName.contains("فوارغ نخالة")) {
                    if (globalWeight > 42) {
                        rowTotal = (int) ((globalWeight + 41) / 42) * 10;
                    } else {
                        rowTotal = 10;
                    }
                    itemsTableModel.setValueAt(String.format("%.2f", rowTotal), row, 0); // Use correct row instead of hard-coded 1
                } else {
                    rowTotal = price * count;

                }

            }

            itemsTableModel.setValueAt(String.format("%.2f", rowTotal), row, 0);
            calculateGrandTotal();

        } catch (Exception ex) {
            ex.printStackTrace();
            showError("خطأ أثناء الحساب", ex.getMessage());
        }
    }

    private void updateExistingInvoice() throws Exception {
        CustomerComboItem selectedBakery = (CustomerComboItem) bakeryComboFilter.getComboBox().getSelectedItem();
        BakeryInvoice updated = new BakeryInvoice.Builder()
                .id(invoiceForUpdate.getId())
                .customerId(selectedBakery.getId())
                .dayModelId(dayModelId)
                .carNumber(((ContractorCar) txtCarNumber.getSelectedItem()).getCarNumber())
                .destination(txtDestination.getText())
                .total(Double.parseDouble(txtGrandTotal.getText()))
                .updatedBy(txtEmpName.getText())
                .updatedDate(LocalDateTime.now())
                .build();
        invoiceService.update(updated);
        invoiceItemService.deleteByInvoiceId(invoiceForUpdate.getId());
        for (InvoiceItem item : invoiceItems) {
            item.setBakeryInvoiceId(invoiceForUpdate.getId());
            invoiceItemService.save(item);
        }
    }

    private void loadInvoiceData() {
        if (invoiceForUpdate != null) {
            for (CustomerComboItem item : allBakeryCustomers) {
                if (item.getId() == invoiceForUpdate.getCustomerId()) {
                    bakeryComboFilter.getComboBox().setSelectedItem(item);
                    break;
                }
            }
            loadInvoiceItems();
            dayModelId = invoiceForUpdate.getDayModelId();
            txtCarNumber.setSelectedItem(allCars.stream().filter(c -> c.getCarNumber().equals(invoiceForUpdate.getCarNumber())).findFirst());
            txtDestination.setText(invoiceForUpdate.getDestination());
            txtGrandTotal.setText(String.format("%.2f", invoiceForUpdate.getTotal()));
        }
    }

    private void loadInvoiceItems() {
        if (invoiceForUpdate != null) {
            try {
                List<InvoiceItem> items = invoiceItemService.findByInvoiceId(invoiceForUpdate.getId());
                for (InvoiceItem item : items) {
                    Optional<InvStatement> statementOptional = availableStatements.stream().filter(s -> s.getId() == item.getStatementId()).findFirst();
                    if (statementOptional.isPresent()) {
                        itemsTableModel.addRow(new Object[]{
                            item.getRowTotal(),
                            item.getWeight(),
                            item.getCount(),
                            statementOptional.get()
                        });
                    }
                }
                calculateGrandTotal();
            } catch (Exception e) {
                showError("فشل تحميل بنود الفاتورة", e.getMessage());
            }
        }
    }

    private void createNewInvoice() throws Exception {
        CustomerComboItem selectedBakery = (CustomerComboItem) bakeryComboFilter.getComboBox().getSelectedItem();
        invoiceForUpdate = new BakeryInvoice.Builder()
                .customerId(selectedBakery.getId())
                .dayModelId(dayModelId)
                .carNumber(((ContractorCar) txtCarNumber.getSelectedItem()).getCarNumber())
                .driverId(((CustomerComboItem) txtDriverName.getSelectedItem()).getId())
                .destination(txtDestination.getText())
                .total(Double.parseDouble(txtGrandTotal.getText()))
                .createdBy(txtEmpName.getText())
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .invoiceDayCount(txtInVID.getText())
                .writenTotal(txtwrittenTotal.getText())
                .build();

        System.out.println("TXT DRIVER ID : " + invoiceForUpdate.getDriverId());

        if (invoiceService.save(invoiceForUpdate)) {
            for (InvoiceItem item : invoiceItems) {
                item.setBakeryInvoiceId(invoiceForUpdate.getId());
                if (invoiceItemService.save(item)) {
                    System.out.println("Saved Item : " + item.getStatementId());
                }
            }
            updateBillCount();

        } else {
            showError("لم يتم تسجيل الفاتورة", "خطأ");
        }

    }

    private void updateBillCount() {
        try {
            Long countbill = Long.parseLong(txtInVID.getText());
            if (dayModelService.updateBillCount(dayModelId, countbill)) {
                System.out.println("Updated Day Model count : " + countbill);
                loadBillCount();
            } else {
                JOptionPane.showMessageDialog(null, "لم يتم تعديل العدد");
            }

        } catch (Exception e) {
            e.getStackTrace();
        }
    }

    private void prepareInvoiceItems() {
        invoiceItems.clear();
        double countForCheck = Double.parseDouble(itemsTableModel.getValueAt(0, 2).toString());
        CustomerComboItem comboItem = (CustomerComboItem) txtBakeryName.getSelectedItem();
        if (comboItem != null && comboItem.getRemained() != countForCheck) {
            Customer.Builder customer = new Customer.Builder();
            customer.id(comboItem.getId());
            if (!comboItem.getAddress().equals(txtDestination.getText())) {
                customer.address(txtDestination.getText());
            }
            customer.remained(countForCheck);
            if (customerService.update(customer.build())) {
                JOptionPane.showMessageDialog(null, "تم تعديل حصة المخبز");
            }

        }
        for (int i = 0; i < itemsTableModel.getRowCount(); i++) {
            try {
                InvStatement statement = (InvStatement) itemsTableModel.getValueAt(i, 3);
                double count = Double.parseDouble(itemsTableModel.getValueAt(i, 2).toString());
                double weight = Double.parseDouble(itemsTableModel.getValueAt(i, 1).toString());
                double rowTotal = Double.parseDouble(itemsTableModel.getValueAt(i, 0).toString());
                System.out.println("Prepared Values : " + count + " " + weight + " " + rowTotal);
                InvoiceItem item = new InvoiceItem.Builder()
                        .statementId(statement.getId())
                        .count(count)
                        .weight(weight)
                        .rowTotal(rowTotal)
                        .build();
                invoiceItems.add(item);
                System.out.println("statement : " + item.getStatementId());
            } catch (Exception e) {
                // Skip invalid rows
            }
        }
    }

    private boolean validateInputs() {
        if (bakeryComboFilter.getComboBox().getSelectedItem() == null) {
            showError("خطأ في الإدخال", "الرجاء اختيار المخبز");
            return false;
        }
        if (itemsTableModel.getRowCount() == 0) {
            showError("خطأ في الإدخال", "الرجاء إضافة بنود للفاتورة");
            return false;
        }
        return true;
    }

    private void calculateRowTotal(int row) {
        try {
            InvStatement statement = (InvStatement) itemsTableModel.getValueAt(row, 3);
            double count = Double.parseDouble(itemsTableModel.getValueAt(row, 2).toString());
            double weight = Double.parseDouble(itemsTableModel.getValueAt(row, 1).toString());
            double rowTotal = statement.getPrice() * count;
            itemsTableModel.setValueAt(rowTotal, row, 0);
        } catch (Exception e) {
            itemsTableModel.setValueAt(0.0, row, 0);
        }
    }

    private void onContractorSelected(CustomerComboItem selectedItem) {
        if (selectedItem != null) {
            loadBakeryAndDriverCustomers(selectedItem.getId());
            if (selectedItem.getType().equals(Customer.CustomerType.CONTRACTOR_DRIVER) || selectedItem.getType().equals(Customer.CustomerType.CONTRACTOR)) {

                if (selectedItem.getType().equals(Customer.CustomerType.CONTRACTOR_DRIVER)) {
                    allDrivers.add(selectedItem);
                }
                driverComboFilter.setItems(allDrivers);
                loadCarsBySelectedContracor(selectedItem);
            }
        }
    }

    private void onBakerySelected(CustomerComboItem selectedItem) {
        if (selectedItem != null) {
            txtDestination.setText(selectedItem.getAddress());
            if (itemsTable.getRowCount() > 0) {

                if (itemsTable.isEditing()) {
                    itemsTable.getCellEditor().stopCellEditing();
                }
                itemsTableModel.setValueAt(selectedItem.getRemained(), 0, 2);
                itemsTable.editCellAt(0, 2);
                SwingUtilities.invokeLater(() -> {
                    setupCountCellEditor();
                    itemsTable.editCellAt(0, 2);
                    Component editor = itemsTable.getEditorComponent();
                    if (editor != null) {
                        editor.requestFocusInWindow();
                    }
                });
            }
        }
    }

    private void onStatementSelection(InvStatement selectedItem) {
        try {
            // Use last editing position if available, otherwise use selection
            int row = lastEditingRow != -1 ? lastEditingRow : itemsTable.getSelectedRow();
            int col = lastEditingCol != -1 ? lastEditingCol : itemsTable.getSelectedColumn();

            System.out.println("Selection Called Col: " + col + " row: " + row);
            if (selectedItem == null || row < 0) {
                return;
            }
            double count = parseDoubleSafe(itemsTableModel.getValueAt(0, 2));

            // ✅ Special case: if the statement is "نخالة" and we have at least 2 rows
            if (selectedItem.getName() != null && selectedItem.getName().startsWith("نخالة") && itemsTableModel.getRowCount() <= 2) {
                double weight = count * 1.5;
                itemsTableModel.setValueAt(weight, 1, 1);
                double rowTotal = count * selectedItem.getPrice() * 2;
                itemsTableModel.setValueAt(rowTotal, 1, 0);
                calculateGrandTotal();
            }

            // ✅ If column is the statement column, recalculate row total
            if (col == 3) {
                validateAndCalculate2(row, count);
            }

        } catch (Exception e) {
            System.out.println(e);
            showError("خطأ أثناء اختيار البيان", e.getMessage());
        }
    }

// ✅ Safe parsing utility
    private double parseDoubleSafe(Object value) {
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (Exception e) {
            return 0.0;
        }
    }

// ✅ Helper method to check if statement exists in another row
    private boolean isStatementAlreadySelected(InvStatement selectedItem) {
        int editingRow = itemsTable.getEditingRow(); // current row being edited
        for (int i = 1; i < itemsTableModel.getRowCount(); i++) {
            if (i == editingRow) {
                continue; // skip current row
            }
            Object cellValue = itemsTableModel.getValueAt(i, 3); // assuming column 3 stores statements
            if (cellValue instanceof InvStatement && ((InvStatement) cellValue).getId().equals(selectedItem.getId())) {
                return true;
            }
        }
        return false;
    }

    private void loadBakeryAndDriverCustomers(int contractorId) {
        try {
            List<Customer> customers = customerService.findSubCustomers(contractorId);
            allBakeryCustomers.clear();
            allDrivers.clear();
            for (Customer customer : customers) {
                if (customer.getCUSTOMER_TYPE().equals(Customer.CustomerType.BAKERY)) {
                    allBakeryCustomers.add(new CustomerComboItem(customer.getId(), customer.getName(), customer.getCUSTOMER_TYPE(), customer.getAddress(), customer.getRemained()));
                } else {
                    allDrivers.add(new CustomerComboItem(customer.getId(), customer.getName(), customer.getCUSTOMER_TYPE(), customer.getCarNumber()));
                }
            }
            driverComboFilter.setItems(allDrivers);
            bakeryComboFilter.setItems(allBakeryCustomers);
        } catch (Exception e) {
//            showError("فشل تحميل العملاء", e.getMessage());
        }
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this,
                "<html><body><p style='width: 200px; color: " + toHex(TEXT_COLOR) + ";'>" + message + "</p></body></html>",
                title,
                JOptionPane.ERROR_MESSAGE);
    }

    private String toHex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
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
        txtBaseNumber = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        try {
            txtProductNameCompo =(javax.swing.JComboBox)java.beans.Beans.instantiate(getClass().getClassLoader(), "bakery/view/invoice.InvoicePanelDrag_txtProductNameCompo");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
        jLabel17 = new javax.swing.JLabel();
        txtBakeryNumber = new javax.swing.JTextField();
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
        jLabel8 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        txtDestination = new javax.swing.JTextField();
        try {
            txtCarNumber =(javax.swing.JComboBox)java.beans.Beans.instantiate(getClass().getClassLoader(), "bakery/view/invoice.InvoicePanelDrag_txtCarNumber");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
        try {
            txtBakeryName =(javax.swing.JComboBox)java.beans.Beans.instantiate(getClass().getClassLoader(), "bakery/view/invoice.InvoicePanelDrag_txtCustomerName");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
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
                "السعر", "الوزن", "العدد", "البيان", "الغاء"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                true, false, true, false, true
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
        itemsTable.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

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
            public void inputMethodTextChanged(java.awt.event.InputMethodEvent evt) {
            }
            public void caretPositionChanged(java.awt.event.InputMethodEvent evt) {
                txtGrandTotalCaretPositionChanged(evt);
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
            public void inputMethodTextChanged(java.awt.event.InputMethodEvent evt) {
            }
            public void caretPositionChanged(java.awt.event.InputMethodEvent evt) {
                txtGrandRemainCaretPositionChanged(evt);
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
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1051, javax.swing.GroupLayout.PREFERRED_SIZE)))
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

        txtBaseNumber.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtBaseNumber.setForeground(new java.awt.Color(51, 51, 51));
        txtBaseNumber.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtBaseNumber.setText("42");
        txtBaseNumber.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBaseNumberActionPerformed(evt);
            }
        });
        txtBaseNumber.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtBaseNumberKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBaseNumberKeyReleased(evt);
            }
        });

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel10.setText("رقم فوارغ النخالة الأساس");

        txtProductNameCompo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtProductNameCompoActionPerformed(evt);
            }
        });

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(255, 255, 255));
        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("رقم المطحن");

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

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("المخبز");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setText("الوجهة");

        txtDestination.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtDestination.setForeground(new java.awt.Color(0, 0, 0));
        txtDestination.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDestination.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtDestinationFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtDestinationFocusLost(evt);
            }
        });
        txtDestination.addInputMethodListener(new java.awt.event.InputMethodListener() {
            public void inputMethodTextChanged(java.awt.event.InputMethodEvent evt) {
            }
            public void caretPositionChanged(java.awt.event.InputMethodEvent evt) {
                txtDestinationCaretPositionChanged(evt);
            }
        });
        txtDestination.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDestinationActionPerformed(evt);
            }
        });
        txtDestination.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDestinationKeyReleased(evt);
            }
        });

        txtCarNumber.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCarNumberActionPerformed(evt);
            }
        });

        txtBakeryName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBakeryNameActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtCustomerName, javax.swing.GroupLayout.Alignment.TRAILING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtDriverName, javax.swing.GroupLayout.Alignment.TRAILING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtDestination, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(txtCarNumber, javax.swing.GroupLayout.Alignment.TRAILING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtBakeryName, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addComponent(jLabel19)
                    .addComponent(jLabel16)
                    .addComponent(jLabel8)
                    .addComponent(jLabel13)))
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
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtBakeryName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(txtDestination, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout txtSalePanelLayout = new javax.swing.GroupLayout(txtSalePanel);
        txtSalePanel.setLayout(txtSalePanelLayout);
        txtSalePanelLayout.setHorizontalGroup(
            txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(txtSalePanelLayout.createSequentialGroup()
                .addGroup(txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(txtSalePanelLayout.createSequentialGroup()
                        .addGap(118, 118, 118)
                        .addComponent(txtBaseNumber, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel10))
                    .addGroup(txtSalePanelLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(txtBakeryNumber, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel17)))
                .addGap(47, 47, 47)
                .addComponent(txtProductNameCompo, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(133, 133, 133)
                .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        txtSalePanelLayout.setVerticalGroup(
            txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(txtSalePanelLayout.createSequentialGroup()
                .addGroup(txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(txtSalePanelLayout.createSequentialGroup()
                        .addComponent(txtProductNameCompo, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)
                        .addGroup(txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel10)
                            .addComponent(txtBaseNumber, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(2, 2, 2)
                        .addGroup(txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel17)
                            .addComponent(txtBakeryNumber, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, Short.MAX_VALUE))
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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 290, Short.MAX_VALUE)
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
                .addContainerGap(25, Short.MAX_VALUE)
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
        addNewItemRow();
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
                removeSelectedItemRow();
            }
        } catch (Exception e) {
            showError("خطأ", e.getMessage());
        }
    }//GEN-LAST:event_btnUpdateStatementsActionPerformed

    private void txtPayedValueFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtPayedValueFocusGained

    }//GEN-LAST:event_txtPayedValueFocusGained

    private void txtPayedValueFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtPayedValueFocusLost

    }//GEN-LAST:event_txtPayedValueFocusLost

    private void txtPayedValueKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPayedValueKeyReleased

    }//GEN-LAST:event_txtPayedValueKeyReleased

    private void btnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrintActionPerformed
        try {
            Optional<Constant> retrieved = constantDao.getByValue(txtBakeryNumber.getText());
            Constant cons = new Constant();
            if (!retrieved.isPresent()) {
                cons.setName("رقم المطحن");
                cons.setValue(txtBakeryNumber.getText());
                constantDao.insert(cons);
            } else {
                cons = retrieved.get();
            }
            saveInvoice();
            if (invoiceForUpdate != null) {
                int result = JOptionPane.showConfirmDialog(null, "طباعة فورية");
                HashMap para = new HashMap();
                para.put("invoiceId", invoiceForUpdate.getId());
                System.out.println(invoiceForUpdate.getInvoiceDayCount());
                para.put("constantId", cons.getId());
                para.put("driverName", ((CustomerComboItem) txtDriverName.getSelectedItem()).getDisplayName());
                ReportView2 r = new ReportView2("src\\bakery\\Reports\\LastInvoice.jasper", para);
                if (result == 0) {
                    r.view1();
                } else {
                    r.view();
                }
                itemsTableModel.setRowCount(0);
                addZeroRows(orderStatements(availableStatements));
                calculateGrandTotal();
                invoiceForUpdate = null;
            }

        } catch (Exception ex) {
            ex.getStackTrace();
        }
    }//GEN-LAST:event_btnPrintActionPerformed

    private void txtBakeryNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBakeryNameActionPerformed

    }//GEN-LAST:event_txtBakeryNameActionPerformed

    private void txtBaseNumberActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBaseNumberActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBaseNumberActionPerformed

    private void txtBaseNumberKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBaseNumberKeyPressed
        btnAdd.setEnabled(false);
    }//GEN-LAST:event_txtBaseNumberKeyPressed

    private void txtBaseNumberKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBaseNumberKeyReleased

    }//GEN-LAST:event_txtBaseNumberKeyReleased


    private void txtProductNameCompoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtProductNameCompoActionPerformed

    }//GEN-LAST:event_txtProductNameCompoActionPerformed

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
        try {
            Long invId = Long.parseLong(txtInvIdSearch.getText());
            Optional<BakeryInvoice> found = invoiceService.findById(invId);
            if (found.isPresent()) {
                invoiceForUpdate = found.get();
                loadInvoiceData();
            } else {
                showError("لا يوجد فاتورة ب هذا الرقم", "خطأ");
            }

        } catch (NumberFormatException e) {
            showError("لا يسمح الا ب ارقام في رقم الفاتورة", e.getMessage());
        }
    }//GEN-LAST:event_txtInvIdSearchKeyReleased

    private void txtInvIdSearchKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtInvIdSearchKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtInvIdSearchKeyTyped

    private void txtCustomerNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCustomerNameActionPerformed

    }//GEN-LAST:event_txtCustomerNameActionPerformed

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

    private void txtDestinationFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtDestinationFocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDestinationFocusGained

    private void txtDestinationFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtDestinationFocusLost
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDestinationFocusLost

    private void txtDestinationCaretPositionChanged(java.awt.event.InputMethodEvent evt) {//GEN-FIRST:event_txtDestinationCaretPositionChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDestinationCaretPositionChanged

    private void txtDestinationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDestinationActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDestinationActionPerformed

    private void txtDestinationKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDestinationKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDestinationKeyReleased

    private void btnDeleteAll1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteAll1ActionPerformed
        removeAllRows();
    }//GEN-LAST:event_btnDeleteAll1ActionPerformed

    private void txtBakeryNumberActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBakeryNumberActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBakeryNumberActionPerformed

    private void txtBakeryNumberKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBakeryNumberKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBakeryNumberKeyPressed

    private void txtBakeryNumberKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBakeryNumberKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBakeryNumberKeyReleased

    private void txtDriverNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDriverNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDriverNameActionPerformed

    private void txtCarNumberActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCarNumberActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCarNumberActionPerformed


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
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JComboBox<CustomerComboItem> txtBakeryName;
    private javax.swing.JTextField txtBakeryNumber;
    private javax.swing.JTextField txtBaseNumber;
    private javax.swing.JComboBox<ContractorCar> txtCarNumber;
    private javax.swing.JComboBox<CustomerComboItem> txtCustomerName;
    private javax.swing.JLabel txtDateOfInvoiceForBack;
    private javax.swing.JTextField txtDestination;
    private javax.swing.JComboBox<CustomerComboItem> txtDriverName;
    private javax.swing.JLabel txtEmpName;
    private javax.swing.JTextField txtGrandRemain;
    private javax.swing.JTextField txtGrandTotal;
    private javax.swing.JLabel txtInVID;
    private javax.swing.JLabel txtInVIDReturn;
    private javax.swing.JTextField txtInvIdSearch;
    private javax.swing.JLabel txtLastCasherNameForBack;
    private javax.swing.JTextField txtPayedValue;
    private javax.swing.JComboBox<InvStatement> txtProductNameCompo;
    private javax.swing.JLabel txtReturnCustomername;
    private javax.swing.JPanel txtSalePanel;
    private javax.swing.JLabel txtwrittenTotal;
    // End of variables declaration//GEN-END:variables
}
