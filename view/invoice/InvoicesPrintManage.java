package bakery.view.invoice;

import bakery.TOOLS.ReportView2;
import bakery.TOOLS.TableCustomForInvoiceAdd;
import bakery.dao.DayModelDAOImpl;
import bakery.dao.Joins.BakeryInvoiceJoins;
import bakery.dao.Joins.BakeryInvoiceJoinsResponse;
import bakery.model.Customer;
import bakery.model.DayModel;
import bakery.model.InvoiceReportRow;
import bakery.service.BakeryInvoiceService;
import bakery.service.CustomerServiceImpl;

import bakery.service.InvoiceItemServiceImpl;
import bakery.service.interfaces.CustomerServiceInterface;

import bakery.service.interfaces.InvoiceItemServiceInterface;
import bakery.utils.BakeryInvoiceFilter;
import bakery.utils.components.FilterableComboBox;
import bakery.utils.constants.CustomerComboItem;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.TimeZone;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import javax.swing.DefaultCellEditor;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JCheckBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

public class InvoicesPrintManage extends javax.swing.JPanel {

    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final int COMPONENT_HEIGHT = 36;
    private static final Color TABLE_SELECTION = new Color(25, 118, 210); // Modern Blue
    private static final Color SECONDARY_COLOR = new Color(245, 245, 245); // Light Gray
    private static final Color TEXT_COLOR = new Color(51, 51, 51); // Dark Gray for readability
    private static final Color ERROR_COLOR = new Color(239, 83, 80);        // Soft Red

    private FilterableComboBox<CustomerComboItem> contractorComboFilter;
    private FilterableComboBox<CustomerComboItem> driverCompoFilter;
    private FilterableComboBox<CustomerComboItem> bakeryComboFilter;
    private final List<CustomerComboItem> filteredDriverCustomers = new ArrayList();
    private final List<CustomerComboItem> filteredContractorCustomers = new ArrayList<>();
    private final List<CustomerComboItem> filteredBakeryCustomers = new ArrayList<>();
    private List<InvoiceReportRow> filteredBakeryInvoices = new ArrayList<>();
    private List<Long> selectedRows = new ArrayList<>();

    private int lastEditingRow = -1;
    private int lastEditingCol = -1;
    private SimpleDateFormat df;
    private LocalDate todayDate;
    private SimpleDateFormat timeFormat;
    private Timer t;
    private DefaultTableModel itemsTableModel;
    private Long dayModelId;
    private DayModel dayModel;
    private final BakeryInvoiceService invoiceService;
    private final InvoiceItemServiceInterface invoiceItemService;
    private final CustomerServiceInterface customerService;
    private String formattedDate;
    DateTimeFormatter formatter2;
    DateTimeFormatter formatter;
    BakeryInvoiceFilter.Builder filter = new BakeryInvoiceFilter.Builder();
    private DayModelDAOImpl dayModelDAO = new DayModelDAOImpl();

    public InvoicesPrintManage(DayModel dayModel) {
        initComponents();
        initialComponents();
        TableCustomForInvoiceAdd.apply(jScrollPane1, TableCustomForInvoiceAdd.TableType.MULTI_LINE);
        todayDate = LocalDate.now();
        formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH);
        this.formatter2 = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss a", Locale.ENGLISH);
        formattedDate = todayDate.format(formatter);
        getLiveTime();
        this.itemsTableModel = (DefaultTableModel) itemsTable.getModel();
        this.customerService = new CustomerServiceImpl();
        this.invoiceItemService = new InvoiceItemServiceImpl();
        this.invoiceService = new BakeryInvoiceService();
        this.dayModel = dayModel;
        this.dayModelId = dayModel.getId();
        setupContractorComboBox();
        setupBakeryComboBox();
        setupDrivers();
        setupItemsTable();
        loadJoins(dayModelId);
    }

    private void initialComponents() {
        txtInvId.setEnabled(false);

        txtFromDate.setDate(new Date());
        txtFromDate.setEnabled(false);
        txtToDate.setEnabled(false);
        txtFromDate.setDate(new Date());
        txtDestination.setEnabled(false);
        txtDestination.setText("");

        txtCustomerName.setEnabled(false);
        txtCustomerName.setSelectedIndex(-1);
        txtCarNumber.setText("");
        txtCarNumber.setEnabled(false);
        txtDriverName.setSelectedIndex(-1);
        txtDriverName.setEnabled(false);
        txtBakeryCustomerComboBox.setEnabled(false);
        txtBakeryCustomerComboBox.setSelectedIndex(-1);

        txtTotalSelected.setText("0");
        selectedRows.clear();
    }

    private void resetSearch() {
        if (txtCheckInvId.isSelected()) {
            txtInvId.setEnabled(false);
            txtCheckInvId.setSelected(false);
        }
        if (txtCheckDate.isSelected()) {
            txtCheckDate.setSelected(false);
            txtFromDate.setDate(new Date());
            txtFromDate.setEnabled(false);
            txtToDate.setEnabled(false);
            txtFromDate.setDate(new Date());
        }
        if (txtCheckDestination.isSelected()) {
            txtDestination.setEnabled(false);
            txtDestination.setText("");
            txtCheckDestination.setSelected(false);
        }
        if (txtCheckCombo.isSelected()) {
            txtCheckCombo.setSelected(false);
            txtCustomerName.setEnabled(false);
            txtCustomerName.setSelectedIndex(-1);
            txtCarNumber.setText("");
            txtCarNumber.setEnabled(false);
            txtDriverName.setSelectedIndex(-1);
            txtDriverName.setEnabled(false);
            txtBakeryCustomerComboBox.setEnabled(false);
            txtBakeryCustomerComboBox.setSelectedIndex(-1);
        }
        txtTotalSelected.setText("0");
        selectedRows.clear();
        loadJoins(dayModelId);
    }

    private void setupBakeryComboBox() {
        // Apply font and colors
        txtBakeryCustomerComboBox.setFont(LABEL_FONT);
        txtBakeryCustomerComboBox.setBackground(SECONDARY_COLOR);
        txtBakeryCustomerComboBox.setForeground(TEXT_COLOR);
        txtBakeryCustomerComboBox.setPreferredSize(new Dimension(250, COMPONENT_HEIGHT)); // Optional if not needed in layout

        // Custom renderer
        txtBakeryCustomerComboBox.setRenderer(new DefaultListCellRenderer() {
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
        bakeryComboFilter = new FilterableComboBox<>(txtBakeryCustomerComboBox);
        bakeryComboFilter.setSelectionListener(this::onBakeryComboSelected);
    }

    private static class selectedHelper {

        private static Long id;
        private String driverName;
    }

    private void onBakeryComboSelected(CustomerComboItem selectedItem) {
        if (selectedItem != null) {
            filter.customerId(selectedItem.getId());
        }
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
                    return column == 11;
                }

                @Override
                public Class<?> getColumnClass(int columnIndex) {
                    return columnIndex == 11 ? Boolean.class : super.getColumnClass(columnIndex);
                }
            };

            itemsTable.setModel(itemsTableModel);
            setupTableListeners();

            configureSelectColumn();

            // 5. Add table model listener
            itemsTableModel.addTableModelListener(this::handleTableModelChanges);

        } catch (Exception e) {
            showError("خطأ في اعداد الجدول", e.getMessage());
        }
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

    private Vector<String> getColumnNames() {
        Vector<String> columnNames = new Vector<>();
        for (int i = 0; i < itemsTableModel.getColumnCount(); i++) {
            columnNames.add(itemsTableModel.getColumnName(i));
        }
        return columnNames;
    }

    private void loadJoins(Long dayModelId) {
        System.out.println("Searched By : " + dayModelId);
        BakeryInvoiceJoinsResponse response = BakeryInvoiceJoins.bakeryInvoiceReportJoin(dayModelId);
        List<Object[]> tableContent = response.getTableItems();
        filteredBakeryInvoices.clear();
        filteredBakeryInvoices = response.getListItems();
        selectedRows.clear();
//        for (InvoiceReportRow row:filteredBakeryInvoices) {
//            selectedRows.add(row.getInvoiceId());
//        }
//        txtTotalSelected.setText(""+selectedRows.size()); 
        itemsTableModel.setRowCount(0);
        for (Object[] obj : tableContent) {
            itemsTableModel.addRow(obj);
        }

    }

    private void updateListTable(List<InvoiceReportRow> listItems) {
        filteredBakeryInvoices.clear();
        filteredBakeryInvoices = listItems.stream().filter(e -> !e.isIsDeleted()).collect(Collectors.toList());
        selectedRows.clear();
        itemsTableModel.setRowCount(0);
        for (InvoiceReportRow rowOfList : filteredBakeryInvoices) {
            Object[] row = new Object[]{
                formatter2.format(rowOfList.getCreatedDate()),
                rowOfList.getTotal(),
                rowOfList.getPrice(), // This is the price in your object array
                rowOfList.getWeight(),
                rowOfList.getCount(),
                rowOfList.getDestination(),
                rowOfList.getContractorCustomerCarNumber(),
                rowOfList.getContractorCustomerName(),
                rowOfList.getBakeryCustomerName(),
                rowOfList.getInvoiceDayCount(),
                rowOfList.getInvoiceId(),
                Boolean.FALSE
            };
            itemsTableModel.addRow(row);
        }
        txtTotalSelected.setText("" + selectedRows.size());
    }

    public void getLiveTime() {
        TimeZone.setDefault(TimeZone.getTimeZone("Egypt"));
        t = new Timer(0, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                timeFormat = new SimpleDateFormat("hh:mm:ss a", new Locale("en"));
                String tt = timeFormat.format(new Date());
                txtDateTime.setText(formattedDate + " " + tt);
            }
        });
        t.start();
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

    private void setupDrivers() {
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

        // Wrap in FilterableComboBox (if you have a custom class)
        driverCompoFilter = new FilterableComboBox<>(txtDriverName);
        driverCompoFilter.setSelectionListener(this::onDriverSelected);
    }

    private void loadContractorsCustomers() {
        try {
            List<Customer> customers = customerService.findContractors();
            filteredContractorCustomers.clear();
            for (Customer customer : customers) {
                String displayName = customer.getName();
                filteredContractorCustomers.add(new CustomerComboItem(customer.getId(), displayName, customer.getCUSTOMER_TYPE(), customer.getCarNumber()));
            }
            contractorComboFilter.setItems(filteredContractorCustomers);
        } catch (Exception e) {
            showError("فشل تحميل المتعهدين", e.getMessage());
        }
    }

    private void onContractorSelected(CustomerComboItem selectedItem) {
        if (selectedItem != null) {
            loadBakeryCustomers(selectedItem.getId());
            loadContractorDriverCustomers(selectedItem);
            filter.contractor_id(selectedItem.getId());
            System.out.println("Setted Id from Contractor selection : " + selectedItem.getId() + "/ " + selectedItem.getDisplayName());
        }
    }

    private void onDriverSelected(CustomerComboItem selectedItem) {
        if (selectedItem != null) {
            txtCarNumber.setText(selectedItem.getCarNumber());
            filter.contractor_id(selectedItem.getId());
            System.out.println("Setted Id from driver selection : " + selectedItem.getId() + "/ " + selectedItem.getDisplayName());
        }
    }

    private void loadBakeryCustomers(int contractorId) {
        try {
            List<Customer> customers = customerService.findSubCustomers(contractorId);
            filteredBakeryCustomers.clear();
            filteredDriverCustomers.clear();
            for (Customer customer : customers) {
                if (customer.getCUSTOMER_TYPE().equals(Customer.CustomerType.BAKERY)) {
                    filteredBakeryCustomers.add(new CustomerComboItem(customer.getId(), customer.getName(), customer.getCUSTOMER_TYPE()));
                } else {
                    filteredDriverCustomers.add(new CustomerComboItem(customer.getId(), customer.getName(), customer.getCUSTOMER_TYPE(), customer.getCarNumber()));
                }
            }

            bakeryComboFilter.setItems(filteredBakeryCustomers);
            driverCompoFilter.setItems(filteredDriverCustomers);
        } catch (Exception e) {
//            showError("فشل تحميل العملاء", e.getMessage());
        }
    }

    private void loadContractorDriverCustomers(CustomerComboItem selectedItem) {
        try {

            if (selectedItem.getType().equals(Customer.CustomerType.CONTRACTOR_DRIVER)) {
                List<CustomerComboItem> merged = new ArrayList(filteredDriverCustomers);
                merged.addAll(filteredContractorCustomers.stream().filter(c -> c.getType().equals(Customer.CustomerType.CONTRACTOR_DRIVER)).collect(Collectors.toList()));
                driverCompoFilter.setItems(merged);
                txtDriverName.setSelectedItem(selectedItem);
                txtCarNumber.setText(selectedItem.getCarNumber());
            }

        } catch (Exception e) {
//            showError("فشل تحميل العملاء", e.getMessage());
        }
    }

    private void configureSelectColumn() {
        TableColumn removeColumn = itemsTable.getColumnModel().getColumn(11);
        JCheckBox checkBoxTemplate = new JCheckBox();
        checkBoxTemplate.setFont(LABEL_FONT);

        // Renderer
        removeColumn.setCellRenderer(new DefaultTableCellRenderer() {
            private final JCheckBox checkBox = new JCheckBox();

            {
                checkBox.setFont(LABEL_FONT);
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
        removeColumn.setCellEditor(new DefaultCellEditor(checkBoxTemplate) {
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                    boolean isSelected, int row, int column) {
                JCheckBox cb = (JCheckBox) super.getTableCellEditorComponent(table, value, isSelected, row, column);
                cb.setSelected(value instanceof Boolean && (Boolean) value);
                return cb;
            }
        });
    }

    private void handleTableModelChanges(TableModelEvent e) {
        if (e.getFirstRow() < 0 || e.getFirstRow() >= itemsTable.getRowCount()) {
            return;
        }

        try {
            if (e.getColumn() == 11) {
                handleSelectCheckBoxChange(e);
            }
            SwingUtilities.invokeLater(this::calculateGrandTotal);
        } catch (Exception ex) {
            showError("Error handling table change", ex.getMessage());
        }
    }

    private double getTotalInvoicesMony() {
        return totalOfAnyColumn(1);

    }

    private double getTotalInvoicesNekhala() {
        return totalOfAnyColumn(2);

    }

    private double getTotalInvoicesCount() {
        return totalOfAnyColumn(3);
    }

    private double getTotalInvoicesWeight() {
        return totalOfAnyColumn(4);
    }

    private int getTotalOfBillInvCount() {
        return itemsTableModel.getRowCount();
    }

    private void calculateGrandTotal() {
        NumberFormat nf = NumberFormat.getInstance(new Locale("ar"));
        nf.setMaximumFractionDigits(2);
        txtTotalInvoicesMony.setText(nf.format(getTotalInvoicesMony()));
        txtTotalInvoicesNekhala.setText(nf.format(getTotalInvoicesNekhala()));
        txtTotalCount.setText("" + getTotalInvoicesCount());
        txtTotalInvoicesWeight.setText(nf.format(getTotalInvoicesWeight()));
        txtTotalBillCount.setText(getTotalOfBillInvCount() + "");
    }

    private double totalOfAnyColumn(int column) {
        double total = 0.0;
        for (int i = 0; i < itemsTableModel.getRowCount(); i++) {
            total += Double.parseDouble(itemsTableModel.getValueAt(i, column).toString());
        }
        return total;
    }

    private void handleSelectCheckBoxChange(TableModelEvent e) {
        int row = e.getFirstRow();
        if (row < 0 || row >= itemsTableModel.getRowCount()) {
            return; // safety check
        }
        Object value = itemsTableModel.getValueAt(row, 11); // checkbox column
        Object idValue = itemsTableModel.getValueAt(row, 10); // ID column

        if (idValue == null) {
            System.out.println("Returned Value ");
            return;
        }

        Long id = Long.parseLong(idValue.toString());

        SwingUtilities.invokeLater(() -> {
            if (Boolean.TRUE.equals(value)) {
                // Checkbox was checked
                if (!selectedRows.contains(id)) {
                    selectedRows.add(id);
                }
            } else {
                // Checkbox was unchecked
                selectedRows = selectedRows.stream()
                        .filter(s -> !s.equals(id))
                        .collect(Collectors.toList());
            }
            txtTotalSelected.setText(selectedRows.size() + "");
        });
    }

    private void selectedInvoicesPrint(List<Long> selectedInvs) throws SQLException {
        int result = JOptionPane.showConfirmDialog(null, "طباعة فورية");
        for (Long ll : selectedInvs) {
            HashMap para = new HashMap();
            para.put("invoiceId", ll + "");
            para.put("constantId", "1");
            para.put("driverName", "DRIVER");
            ReportView2 r = new ReportView2("src\\bakery\\Reports\\LastInvoice.jasper", para);
            if (result == 0) {
                r.view1();
            } else {
                r.view();
            }
            invoiceService.updateState(false, ll);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        try {
            txtCustomerName =(javax.swing.JComboBox)java.beans.Beans.instantiate(getClass().getClassLoader(), "bakery/view/invoice.InvoicePanelDrag_txtCustomerName");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        try {
            txtBakeryCustomerComboBox =(javax.swing.JComboBox)java.beans.Beans.instantiate(getClass().getClassLoader(), "bakery/view/invoice.InvoicePanelDrag_txtCustomerName");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
        txtCarNumber = new javax.swing.JTextField();
        txtCheckCombo = new javax.swing.JCheckBox();
        jLabel25 = new javax.swing.JLabel();
        try {
            txtDriverName =(javax.swing.JComboBox)java.beans.Beans.instantiate(getClass().getClassLoader(), "bakery/view/invoice.InvoicePanelDrag_txtCustomerName");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
        jPanel8 = new javax.swing.JPanel();
        jLabel21 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        txtFromDate = new com.toedter.calendar.JDateChooser();
        txtToDate = new com.toedter.calendar.JDateChooser();
        txtCheckDate = new javax.swing.JCheckBox();
        jPanel9 = new javax.swing.JPanel();
        btnSearch = new javax.swing.JButton();
        btnPrint = new javax.swing.JButton();
        txtTotalSelected = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        txtCheckInvId = new javax.swing.JCheckBox();
        txtInvId = new javax.swing.JTextField();
        jLabel22 = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        txtCheckDestination = new javax.swing.JCheckBox();
        txtDestination = new javax.swing.JTextField();
        jLabel24 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        itemsTable = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        txtTotalInvoicesMony = new javax.swing.JLabel();
        txtTotalCount = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtTotalInvoicesWeight = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtTotalInvoicesNekhala = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        txtDateTime = new javax.swing.JLabel();
        txtDate2 = new javax.swing.JLabel();
        txtDate = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        txtTotalBillCount = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        btnDelete = new javax.swing.JButton();
        txtDeletId = new javax.swing.JTextField();

        jPanel1.setBackground(new java.awt.Color(0, 153, 204));

        jPanel2.setBackground(new java.awt.Color(51, 51, 51));
        jPanel2.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel2.setForeground(new java.awt.Color(51, 51, 51));

        jPanel4.setBackground(new java.awt.Color(204, 204, 204));
        jPanel4.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel4.setForeground(new java.awt.Color(51, 51, 51));

        txtCustomerName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCustomerNameActionPerformed(evt);
            }
        });

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(0, 0, 0));
        jLabel18.setText("المتعهد");

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(0, 0, 0));
        jLabel19.setText("رقم السيارة");

        jLabel20.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(0, 0, 0));
        jLabel20.setText("السواق");

        txtBakeryCustomerComboBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBakeryCustomerComboBoxActionPerformed(evt);
            }
        });

        txtCarNumber.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtCarNumber.setForeground(new java.awt.Color(0, 0, 0));
        txtCarNumber.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCarNumber.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtCarNumberFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtCarNumberFocusLost(evt);
            }
        });
        txtCarNumber.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCarNumberActionPerformed(evt);
            }
        });
        txtCarNumber.addPropertyChangeListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                txtCarNumberPropertyChange(evt);
            }
        });
        txtCarNumber.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCarNumberKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtCarNumberKeyTyped(evt);
            }
        });

        txtCheckCombo.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        txtCheckCombo.setForeground(new java.awt.Color(0, 0, 0));
        txtCheckCombo.setText("تفعيل");
        txtCheckCombo.setToolTipText("");
        txtCheckCombo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        txtCheckCombo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtCheckCombo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCheckComboActionPerformed(evt);
            }
        });

        jLabel25.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(0, 0, 0));
        jLabel25.setText("المخبز");

        txtDriverName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDriverNameActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(txtCheckCombo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtBakeryCustomerComboBox, 0, 289, Short.MAX_VALUE)
                                    .addComponent(txtDriverName, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                                .addComponent(txtCustomerName, javax.swing.GroupLayout.PREFERRED_SIZE, 289, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(22, 22, 22)))
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel18)
                            .addComponent(jLabel25)
                            .addComponent(jLabel20))
                        .addGap(30, 30, 30))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addComponent(txtCarNumber)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel19)
                        .addContainerGap())))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCustomerName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDriverName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtBakeryCustomerComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCarNumber, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtCheckCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(23, 23, 23))
        );

        jPanel8.setBackground(new java.awt.Color(204, 204, 204));
        jPanel8.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel8.setForeground(new java.awt.Color(51, 51, 51));

        jLabel21.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(0, 0, 0));
        jLabel21.setText("من تاريخ");

        jLabel23.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(0, 0, 0));
        jLabel23.setText("الي تاريخ");

        txtFromDate.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        txtFromDate.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtFromDateFocusGained(evt);
            }
        });
        txtFromDate.addPropertyChangeListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                txtFromDatePropertyChange(evt);
            }
        });

        txtToDate.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        txtToDate.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtToDateFocusGained(evt);
            }
        });
        txtToDate.addPropertyChangeListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                txtToDatePropertyChange(evt);
            }
        });

        txtCheckDate.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        txtCheckDate.setForeground(new java.awt.Color(0, 0, 0));
        txtCheckDate.setText("تفعيل");
        txtCheckDate.setToolTipText("");
        txtCheckDate.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        txtCheckDate.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtCheckDate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCheckDateActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtToDate, javax.swing.GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE)
                    .addComponent(txtFromDate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel23)
                    .addComponent(jLabel21)))
            .addComponent(txtCheckDate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtFromDate, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtToDate, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(txtCheckDate, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25))
        );

        jPanel9.setBackground(new java.awt.Color(204, 204, 204));
        jPanel9.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel9.setForeground(new java.awt.Color(51, 51, 51));

        btnSearch.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnSearch.setForeground(new java.awt.Color(0, 0, 0));
        btnSearch.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/search x30.png"))); // NOI18N
        btnSearch.setText("بحث");
        btnSearch.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
            }
        });

        btnPrint.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnPrint.setForeground(new java.awt.Color(0, 0, 0));
        btnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/reports.png"))); // NOI18N
        btnPrint.setText("تقرير");
        btnPrint.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrintActionPerformed(evt);
            }
        });

        txtTotalSelected.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        txtTotalSelected.setForeground(new java.awt.Color(0, 0, 0));
        txtTotalSelected.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtTotalSelected.setText("0");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(53, 53, 53)
                .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(61, Short.MAX_VALUE))
            .addComponent(txtTotalSelected, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnPrint, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(76, 76, 76)
                .addComponent(btnSearch)
                .addGap(18, 18, 18)
                .addComponent(btnPrint)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 15, Short.MAX_VALUE)
                .addComponent(txtTotalSelected, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jPanel10.setBackground(new java.awt.Color(204, 204, 204));
        jPanel10.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel10.setForeground(new java.awt.Color(51, 51, 51));

        txtCheckInvId.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        txtCheckInvId.setForeground(new java.awt.Color(0, 0, 0));
        txtCheckInvId.setText("تفعيل");
        txtCheckInvId.setToolTipText("");
        txtCheckInvId.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        txtCheckInvId.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtCheckInvId.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCheckInvIdActionPerformed(evt);
            }
        });

        txtInvId.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtInvId.setForeground(new java.awt.Color(0, 0, 0));
        txtInvId.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtInvId.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtInvIdFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtInvIdFocusLost(evt);
            }
        });
        txtInvId.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtInvIdActionPerformed(evt);
            }
        });
        txtInvId.addPropertyChangeListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                txtInvIdPropertyChange(evt);
            }
        });
        txtInvId.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtInvIdKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtInvIdKeyTyped(evt);
            }
        });

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(0, 0, 0));
        jLabel22.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel22.setText("رقم الفاتورة");

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(txtInvId)
            .addComponent(jLabel22, javax.swing.GroupLayout.DEFAULT_SIZE, 249, Short.MAX_VALUE)
            .addComponent(txtCheckInvId, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtInvId, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(txtCheckInvId, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25))
        );

        jPanel11.setBackground(new java.awt.Color(204, 204, 204));
        jPanel11.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel11.setForeground(new java.awt.Color(51, 51, 51));

        txtCheckDestination.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        txtCheckDestination.setForeground(new java.awt.Color(0, 0, 0));
        txtCheckDestination.setText("تفعيل");
        txtCheckDestination.setToolTipText("");
        txtCheckDestination.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        txtCheckDestination.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtCheckDestination.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCheckDestinationActionPerformed(evt);
            }
        });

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
        txtDestination.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDestinationActionPerformed(evt);
            }
        });
        txtDestination.addPropertyChangeListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                txtDestinationPropertyChange(evt);
            }
        });
        txtDestination.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDestinationKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDestinationKeyTyped(evt);
            }
        });

        jLabel24.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(0, 0, 0));
        jLabel24.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel24.setText("عنوان");

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(txtCheckDestination, javax.swing.GroupLayout.DEFAULT_SIZE, 193, Short.MAX_VALUE)
            .addComponent(txtDestination)
            .addComponent(jLabel24, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addContainerGap(64, Short.MAX_VALUE)
                .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtDestination, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(txtCheckDestination, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        itemsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "تاريخ", "توتال", "اجمالي", "الوزن", "العدد", "الجهة", "رقم السيارة", "المتعهد", "اسم المخبز", "رقم الفاتورة", "ID", "اخنيار"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        itemsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                itemsTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(itemsTable);

        jPanel3.setBackground(new java.awt.Color(51, 51, 51));
        jPanel3.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jPanel5.setBackground(new java.awt.Color(51, 51, 51));
        jPanel5.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel5.setForeground(new java.awt.Color(51, 51, 51));

        txtTotalInvoicesMony.setBackground(new java.awt.Color(0, 204, 153));
        txtTotalInvoicesMony.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtTotalInvoicesMony.setForeground(new java.awt.Color(255, 255, 255));
        txtTotalInvoicesMony.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtTotalInvoicesMony.setText("0");
        txtTotalInvoicesMony.setOpaque(true);

        txtTotalCount.setBackground(new java.awt.Color(153, 153, 255));
        txtTotalCount.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtTotalCount.setForeground(new java.awt.Color(255, 255, 255));
        txtTotalCount.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtTotalCount.setText("0");
        txtTotalCount.setOpaque(true);

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("توتال عدد");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("توتال الفواتير");

        txtTotalInvoicesWeight.setBackground(new java.awt.Color(153, 153, 255));
        txtTotalInvoicesWeight.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtTotalInvoicesWeight.setForeground(new java.awt.Color(255, 255, 255));
        txtTotalInvoicesWeight.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtTotalInvoicesWeight.setText("0");
        txtTotalInvoicesWeight.setOpaque(true);

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("توتال وزن");

        txtTotalInvoicesNekhala.setBackground(new java.awt.Color(0, 204, 153));
        txtTotalInvoicesNekhala.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtTotalInvoicesNekhala.setForeground(new java.awt.Color(255, 255, 255));
        txtTotalInvoicesNekhala.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtTotalInvoicesNekhala.setText("0");
        txtTotalInvoicesNekhala.setOpaque(true);

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("اجمالي النخالة");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(txtTotalInvoicesMony, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel4))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(txtTotalCount, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel6))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(txtTotalInvoicesWeight, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel8))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(txtTotalInvoicesNekhala, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5)))
                .addContainerGap(69, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalInvoicesMony, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(11, 11, 11)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalInvoicesNekhala, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalCount, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalInvoicesWeight, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel6.setBackground(new java.awt.Color(51, 51, 51));
        jPanel6.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel6.setForeground(new java.awt.Color(51, 51, 51));

        txtDateTime.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtDateTime.setForeground(new java.awt.Color(255, 255, 255));
        txtDateTime.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        txtDate2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtDate2.setForeground(new java.awt.Color(255, 255, 255));
        txtDate2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtDate2.setText("تاريخ");

        txtDate.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtDate.setForeground(new java.awt.Color(255, 255, 255));
        txtDate.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(30, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtDateTime, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                        .addComponent(txtDate, javax.swing.GroupLayout.DEFAULT_SIZE, 147, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtDate2, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(24, 24, 24))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(txtDateTime, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(txtDate2, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDate, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel7.setBackground(new java.awt.Color(51, 51, 51));
        jPanel7.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel7.setForeground(new java.awt.Color(51, 51, 51));

        txtTotalBillCount.setBackground(new java.awt.Color(0, 204, 204));
        txtTotalBillCount.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        txtTotalBillCount.setForeground(new java.awt.Color(255, 255, 255));
        txtTotalBillCount.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtTotalBillCount.setText("0");
        txtTotalBillCount.setOpaque(true);

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("عدد الفواتير");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(txtTotalBillCount, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 229, Short.MAX_VALUE)
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTotalBillCount, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jPanel12.setBackground(new java.awt.Color(51, 51, 51));
        jPanel12.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel12.setForeground(new java.awt.Color(51, 51, 51));

        btnDelete.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnDelete.setForeground(new java.awt.Color(0, 0, 0));
        btnDelete.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/small delete.png"))); // NOI18N
        btnDelete.setText("حذف");
        btnDelete.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });

        txtDeletId.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtDeletId.setForeground(new java.awt.Color(0, 0, 0));
        txtDeletId.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDeletId.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtDeletIdFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                txtDeletIdFocusLost(evt);
            }
        });
        txtDeletId.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDeletIdActionPerformed(evt);
            }
        });
        txtDeletId.addPropertyChangeListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                txtDeletIdPropertyChange(evt);
            }
        });
        txtDeletId.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDeletIdKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDeletIdKeyTyped(evt);
            }
        });

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(btnDelete, javax.swing.GroupLayout.DEFAULT_SIZE, 282, Short.MAX_VALUE)
            .addComponent(txtDeletId)
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(txtDeletId, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addComponent(btnDelete)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(46, 46, 46)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 475, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents
 private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this,
                "<html><body><p style='width: 200px; color: " + toHex(TEXT_COLOR) + ";'>" + message + "</p></body></html>",
                title,
                JOptionPane.ERROR_MESSAGE);
    }

    private String toHex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }
    private void itemsTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_itemsTableMouseClicked

    }//GEN-LAST:event_itemsTableMouseClicked

    private void btnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrintActionPerformed
        try {
            selectedInvoicesPrint(selectedRows);
        } catch (SQLException ex) {
            Logger.getLogger(InvoicesPrintManage.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_btnPrintActionPerformed

    private void txtCustomerNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCustomerNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCustomerNameActionPerformed

    private void txtBakeryCustomerComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBakeryCustomerComboBoxActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBakeryCustomerComboBoxActionPerformed

    private void txtCarNumberFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtCarNumberFocusGained
        if (txtCarNumber.getText().equals("0")) {
            txtCarNumber.setText("");
        }
    }//GEN-LAST:event_txtCarNumberFocusGained

    private void txtCarNumberFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtCarNumberFocusLost
        if (txtCarNumber.getText().equals("")) {
            txtCarNumber.setText("0");
        }
    }//GEN-LAST:event_txtCarNumberFocusLost

    private void txtCarNumberActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCarNumberActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCarNumberActionPerformed

    private void txtCarNumberPropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_txtCarNumberPropertyChange
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCarNumberPropertyChange

    private void txtCarNumberKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCarNumberKeyReleased
        try {
            if (txtCustomerName.getSelectedIndex() == -1) {
                txtCustomerName.setSelectedItem(filteredContractorCustomers.stream().filter(c -> c.getCarNumber().equals(txtCarNumber.getText())));
            }
        } catch (Exception e) {
            showError("خطأ في رقم السيارة", e.getMessage());
        }
    }//GEN-LAST:event_txtCarNumberKeyReleased

    private void txtCarNumberKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCarNumberKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCarNumberKeyTyped

    private void txtFromDateFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtFromDateFocusGained

    }//GEN-LAST:event_txtFromDateFocusGained

    private void txtFromDatePropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_txtFromDatePropertyChange

    }//GEN-LAST:event_txtFromDatePropertyChange

    private void txtToDateFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtToDateFocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_txtToDateFocusGained

    private void txtToDatePropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_txtToDatePropertyChange
        // TODO add your handling code here:
    }//GEN-LAST:event_txtToDatePropertyChange

    private void txtCheckComboActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCheckComboActionPerformed
        if (txtCheckCombo.isSelected()) {
            txtCustomerName.setEnabled(true);
            txtBakeryCustomerComboBox.setEnabled(true);
            txtDriverName.setEnabled(true);
        } else {
            txtCustomerName.setEnabled(false);
            txtBakeryCustomerComboBox.setEnabled(false);
            txtDriverName.setEnabled(false);
            txtDriverName.setSelectedIndex(-1);
            txtCustomerName.setSelectedIndex(-1);
            txtBakeryCustomerComboBox.setSelectedIndex(-1);

        }
    }//GEN-LAST:event_txtCheckComboActionPerformed

    private void txtCheckDateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCheckDateActionPerformed
        if (txtCheckDate.isSelected()) {
            txtFromDate.setEnabled(true);
            txtToDate.setEnabled(true);
        } else {
            txtFromDate.setEnabled(false);
            txtFromDate.setDate(null);
            txtToDate.setEnabled(false);
            txtToDate.setDate(null);
        }
    }//GEN-LAST:event_txtCheckDateActionPerformed

    private LocalDate fromDateToLocalDate(Date date) {
        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed

// ID
        String id = txtInvId.getText().trim();
        if (!id.isEmpty() && !id.equals("0")) {
            try {
                Long invId = Long.parseLong(id);
                filter.id(invId);
            } catch (NumberFormatException e) {
                showError("خطأ ادخال رقم", id);
            }
        }

//        Object contractorItem = txtCustomerName.getSelectedItem();
//        if (contractorItem instanceof CustomerComboItem) {
//            Integer customerId = ((CustomerComboItem) contractorItem).getId(); // assuming getId() exists
//            filter.contractor_id(customerId);
//        }
//// Bakery
//        Object bakeryItem = txtBakeryCustomerComboBox.getSelectedItem();
//        if (bakeryItem instanceof CustomerComboItem) {
//            CustomerComboItem bakeryComboItem = (CustomerComboItem) bakeryItem;
//            Integer bakeryId = bakeryComboItem.getId(); // assuming getId() exists
//            filter.customerId(bakeryId);
//        }
// Car Number
        String carNumber = txtCarNumber.getText().trim();
        if (!carNumber.isEmpty()) {
            filter.carNumber(carNumber);
        }

        String destination = txtDestination.getText().trim();
        if (!destination.isEmpty()) {
            filter.destination(destination);
        }

// From Date
        Date fromDateRaw = txtFromDate.getDate();
        if (fromDateRaw != null) {
            filter.fromDate(fromDateToLocalDate(fromDateRaw));
        } else {
            filter.fromDate(fromDateToLocalDate(new Date()));
        }

// To Date
        Date toDateRaw = txtToDate.getDate();
        if (toDateRaw != null) {
            filter.toDate(fromDateToLocalDate(toDateRaw));
        } else {
            filter.toDate(fromDateToLocalDate(new Date()));
        }

        List<Long> dayModelIds = new ArrayList<>();
        BakeryInvoiceFilter builtFilter = filter.build();
        if (builtFilter.getFromDate().equals(LocalDate.now()) && builtFilter.getToDate().equals(LocalDate.now())) {
//            builtFilter.setFromDate(null);
//            builtFilter.setToDate(null);
            dayModelIds = dayModelDAO.findDayModelIdsBetweenDates(builtFilter.getFromDate(), builtFilter.getToDate());  
            Set<Long> dayModelSet=new HashSet<>(dayModelIds);
            if (dayModelIds.size() > 1) {
                Long[] options = dayModelIds.toArray(new Long[0]);

                Long selectedDayModelId = (Long) JOptionPane.showInputDialog(
                        null,
                        "اختر يوم المعالجة:",
                        "تحديد يوم",
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        options,
                        options[0] // default selection
                );

                if (selectedDayModelId != null) {
                    dayModelIds.clear();
                    dayModelIds.add(selectedDayModelId);
                    System.out.println("Selected dayModelId: " + selectedDayModelId);
                    // Proceed with processing...
                } else {
                    dayModelIds.clear();
                    dayModelIds=new ArrayList<>(dayModelSet);
                    // User canceled
                    System.out.println("No selection made.");
                }
            }

        } else {
            if (builtFilter.getFromDate() != null && builtFilter.getToDate() != null) {
                dayModelIds = dayModelDAO.findDayModelIdsBetweenDates(builtFilter.getFromDate(), builtFilter.getToDate());
            }
        }
        builtFilter.setDayModelIds(dayModelIds);

        BakeryInvoiceJoinsResponse response = BakeryInvoiceJoins.bakeryInvoiceReportJoinSearch(builtFilter);
        filter = new BakeryInvoiceFilter.Builder();

//     updateListTable(response != null ? response.getListItems() : filteredBakeryInvoices);
        itemsTableModel.setRowCount(0);
        selectedRows.clear();
        filteredBakeryInvoices.clear();
        List<Object[]> tableItems = response != null ? response.getTableItems() : new ArrayList<>();
        for (Object[] obj : tableItems) {
            itemsTableModel.addRow(obj);
        }

        filteredBakeryInvoices = response != null ? response.getListItems() : new ArrayList<>();
        if (filteredBakeryInvoices.isEmpty()) {
            resetSearch();
        }
    }//GEN-LAST:event_btnSearchActionPerformed

    private void txtCheckInvIdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCheckInvIdActionPerformed
        if (txtCheckInvId.isSelected()) {
            txtCheckCombo.setSelected(false);
            txtCheckDate.setSelected(false);
            txtCheckDestination.setSelected(false);
            txtInvId.setEnabled(true);
        } else {
            txtInvId.setEnabled(false);
        }

    }//GEN-LAST:event_txtCheckInvIdActionPerformed

    private void txtInvIdFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtInvIdFocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_txtInvIdFocusGained

    private void txtInvIdFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtInvIdFocusLost
        // TODO add your handling code here:
    }//GEN-LAST:event_txtInvIdFocusLost

    private void txtInvIdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtInvIdActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtInvIdActionPerformed

    private void txtInvIdPropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_txtInvIdPropertyChange
        // TODO add your handling code here:
    }//GEN-LAST:event_txtInvIdPropertyChange

    private void txtInvIdKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtInvIdKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtInvIdKeyReleased

    private void txtInvIdKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtInvIdKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtInvIdKeyTyped

    private void txtCheckDestinationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCheckDestinationActionPerformed
        if (txtCheckDestination.isSelected()) {
            txtDestination.setEnabled(true);
        } else {
            txtDestination.setEnabled(false);
        }
    }//GEN-LAST:event_txtCheckDestinationActionPerformed

    private void txtDestinationFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtDestinationFocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDestinationFocusGained

    private void txtDestinationFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtDestinationFocusLost
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDestinationFocusLost

    private void txtDestinationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDestinationActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDestinationActionPerformed

    private void txtDestinationPropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_txtDestinationPropertyChange
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDestinationPropertyChange

    private void txtDestinationKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDestinationKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDestinationKeyReleased

    private void txtDestinationKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDestinationKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDestinationKeyTyped

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        try {
            if (invoiceService.delete(Long.valueOf(txtDeletId.getText()))) {
                JOptionPane.showMessageDialog(null, "تم الحذف");
                updateListTable(filteredBakeryInvoices);
            } else {
                showError("خطأ في الحذف", "لم يتم الحذف");
            }
        } catch (Exception e) {
        }
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void txtDeletIdFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtDeletIdFocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDeletIdFocusGained

    private void txtDeletIdFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtDeletIdFocusLost
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDeletIdFocusLost

    private void txtDeletIdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDeletIdActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDeletIdActionPerformed

    private void txtDeletIdPropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_txtDeletIdPropertyChange
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDeletIdPropertyChange

    private void txtDeletIdKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDeletIdKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDeletIdKeyReleased

    private void txtDeletIdKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDeletIdKeyTyped
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDeletIdKeyTyped

    private void txtDriverNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDriverNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDriverNameActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnPrint;
    private javax.swing.JButton btnSearch;
    private javax.swing.JTable itemsTable;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JComboBox<CustomerComboItem> txtBakeryCustomerComboBox;
    private javax.swing.JTextField txtCarNumber;
    private javax.swing.JCheckBox txtCheckCombo;
    private javax.swing.JCheckBox txtCheckDate;
    private javax.swing.JCheckBox txtCheckDestination;
    private javax.swing.JCheckBox txtCheckInvId;
    private javax.swing.JComboBox<CustomerComboItem> txtCustomerName;
    private javax.swing.JLabel txtDate;
    private javax.swing.JLabel txtDate2;
    private javax.swing.JLabel txtDateTime;
    private javax.swing.JTextField txtDeletId;
    private javax.swing.JTextField txtDestination;
    private javax.swing.JComboBox<CustomerComboItem> txtDriverName;
    private com.toedter.calendar.JDateChooser txtFromDate;
    private javax.swing.JTextField txtInvId;
    private com.toedter.calendar.JDateChooser txtToDate;
    private javax.swing.JLabel txtTotalBillCount;
    private javax.swing.JLabel txtTotalCount;
    private javax.swing.JLabel txtTotalInvoicesMony;
    private javax.swing.JLabel txtTotalInvoicesNekhala;
    private javax.swing.JLabel txtTotalInvoicesWeight;
    private javax.swing.JLabel txtTotalSelected;
    // End of variables declaration//GEN-END:variables
}
