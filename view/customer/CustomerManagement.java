package bakery.view.customer;

import bakery.model.Customer;
import java.util.List;
import javax.swing.JOptionPane;
import bakery.TOOLS.TableCustom;
import bakery.dao.ContractorCarDao;
import bakery.dao.ContractorCustomerRelationsDAOImpl;
import bakery.dao.CustomerDAOImpl;
import bakery.db.DBConnection;
import bakery.model.ContractorCar;
import bakery.model.ContractorCustomerRelations;
import bakery.model.DayModel;
import bakery.model.Employee;
import bakery.utils.components.FilterableComboBox;
import bakery.utils.constants.CustomerComboItem;
import bakery.utils.inputUtils.CarNumberInputPanel;
import bakery.view.main.JpanelLoader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class CustomerManagement extends javax.swing.JPanel {

    private static final Color TABLE_SELECTION = new Color(25, 118, 210); // Modern Blue
    private static final Color SECONDARY_COLOR = new Color(245, 245, 245); // Light Gray
    private static final int COMPONENT_HEIGHT = 36;
    private static final Color TEXT_COLOR = new Color(51, 51, 51); // Dark Gray for readability
    private static final Color ERROR_COLOR = new Color(239, 83, 80);        // Soft Red
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final String NA = "N/A";

    private DefaultTableModel customerTableModel;
    private CustomerDAOImpl customerService;
    private List<Customer> allCustomers = new ArrayList<>();
    private List<Customer> allBakeryCustomers = new ArrayList<>();
    private List<Customer> allContractorCustomers = new ArrayList<>();
    private List<Customer> allContractorDriverCustomers = new ArrayList<>();
    private List<Customer> allDriverCustomers = new ArrayList<>();
    private List<Customer> filteredCustomers = new ArrayList<>();
    private List<ContractorCar> selectedContractorCars = new ArrayList<>();
    private List<ContractorCar> updatedContractorCars = new ArrayList<>();
    private List<ContractorCar> selectedSetCarsPast = new ArrayList<>();
    private List<ContractorCar> addContractorCars = new ArrayList<>();
    private List<ContractorCar> carNumbers = new ArrayList<>();
    private FilterableComboBox<CustomerComboItem> contractorComboFilter;
    private DayModel dayModel;
    private Employee employee;
    private ContractorCarDao contractorCarService;
    private JpanelLoader loader = new JpanelLoader();
    private List<String> newCarListForAdd = new ArrayList<>();
    private List<String> updatedCarList = new ArrayList<>();
    private List<CustomerComboItem> selectedContractors = new ArrayList();
    private ContractorCustomerRelationsDAOImpl relationService = new ContractorCustomerRelationsDAOImpl();

    public CustomerManagement() {
        initComponents();
        TableCustom.apply(jScrollPane2, TableCustom.TableType.DEFAULT);
        this.customerTableModel = (DefaultTableModel) customerTable.getModel();
        this.customerService = new CustomerDAOImpl();
        this.contractorCarService = new ContractorCarDao();
        setupContractorComboBox();
        setupCustomerTypeComboBox();
        loadAllCustomers();
        setupCustomerTable();
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);
        txtContractor.setEnabled(false);
        txtRemain.setEnabled(false);
        txtAddCar.setEnabled(false);
    }

    public CustomerManagement(DayModel dayModel, Employee employee) {
        initComponents();
        this.dayModel = dayModel;
        this.employee = employee;
        TableCustom.apply(jScrollPane2, TableCustom.TableType.DEFAULT);
        this.customerTableModel = (DefaultTableModel) customerTable.getModel();
        this.customerService = new CustomerDAOImpl();
        this.contractorCarService = new ContractorCarDao();

        setupContractorComboBox();
        setupCustomerTypeComboBox();
        setupCustomerTable();
        loadAllCustomers();

        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);
        txtContractor.setEnabled(false);
        txtRemain.setEnabled(false);
        txtAddCar.setEnabled(false);
    }

    private void loadAllCustomers() {
        try {
            List<Customer> customers = new ArrayList<>();
            customers.addAll(customerService.getAll()
                    .stream().filter(c -> !c.isIsDeleted()).collect(Collectors.toList()));
            if (!customers.isEmpty()) {
                allCustomers.clear();
                allCustomers.addAll(customers);
                filterContractorAndBakeryCustomers(customers);
                populateContractorCombo();
                updateCustomerList(customers);
            }
        } catch (Exception e) {
            showError("Error loading customers", e.getMessage());
        }
    }

    private void filterContractorAndBakeryCustomers(List<Customer> customers) {
        // Clear all lists first
        allContractorCustomers.clear();
        allBakeryCustomers.clear();
        allContractorDriverCustomers.clear();
        allDriverCustomers.clear();

        // Customers without contractorId
        List<Customer> noContractorId = customers.stream()
                .filter(c -> c.getContractorIds() == null)
                .collect(Collectors.toList());

        allContractorCustomers.addAll(noContractorId.stream()
                .filter(c -> c.getCUSTOMER_TYPE() == Customer.CustomerType.CONTRACTOR)
                .collect(Collectors.toList()));

        allContractorDriverCustomers.addAll(noContractorId.stream()
                .filter(c -> c.getCUSTOMER_TYPE() == Customer.CustomerType.CONTRACTOR_DRIVER)
                .collect(Collectors.toList()));

        // Customers with contractorId
        List<Customer> withContractorId = customers.stream()
                .filter(c -> c.getCUSTOMER_TYPE().equals(Customer.CustomerType.BAKERY))
                .collect(Collectors.toList());

        allBakeryCustomers.addAll(withContractorId);

        allDriverCustomers.addAll(customers.stream()
                .filter(c -> c.getCUSTOMER_TYPE() == Customer.CustomerType.DRIVER)
                .collect(Collectors.toList()));
    }

//    private void groupBakeriesByContractor(List<Customer> customers) {
//        contractorBakeriesMap = customers.stream()
//                .filter(c -> c.getContracotrId() != null && c.getCUSTOMER_TYPE() == Customer.CustomerType.BAKERY)
//                .collect(Collectors.groupingBy(Customer::getContracotrId));
//    }
    private void populateContractorCombo() {
        allContractorCustomers.clear();
        allContractorDriverCustomers.clear();
// Filter and map contractor customers
        List<CustomerComboItem> contractorItems = allCustomers.stream()
                .filter(x -> x.getCUSTOMER_TYPE().equals(Customer.CustomerType.CONTRACTOR)
                || x.getCUSTOMER_TYPE().equals(Customer.CustomerType.CONTRACTOR_DRIVER))
                .map(this::mapToCustomerComboItem)
                .collect(Collectors.toList());

        contractorComboFilter.setItems(contractorItems);

// Separate the contractors and contractor drivers
        List<Customer> contractors = allCustomers.stream()
                .filter(x -> x.getCUSTOMER_TYPE().equals(Customer.CustomerType.CONTRACTOR))
                .collect(Collectors.toList());

        List<Customer> contractorDrivers = allCustomers.stream()
                .filter(x -> x.getCUSTOMER_TYPE().equals(Customer.CustomerType.CONTRACTOR_DRIVER))
                .collect(Collectors.toList());

// Add to your collections (assuming these are the correct variable names)
        allContractorCustomers.addAll(contractors);
        allContractorDriverCustomers.addAll(contractorDrivers);
    }

    private void updateCustomerList(List<Customer> customers) {
        System.out.println("Sent updated List from search " + customers.stream().map(Customer::getName).collect(Collectors.joining(", ")));
        filteredCustomers.clear();
        filteredCustomers.addAll(customers);
        updateTable(filteredCustomers);
    }

    private void updateTable(List<Customer> customers) {
        SwingUtilities.invokeLater(() -> {
            customerTableModel.setRowCount(0);
            Map<Integer, String> contractorMap = allCustomers.stream()
                    .collect(Collectors.toMap(Customer::getId, Customer::getName, (v1, v2) -> v1));
            System.out.println("Returned Customers : " + customers.stream()
                    .map(Customer::getName)
                    .collect(Collectors.joining(", ")));

            for (Customer customer : customers) {
                List<Integer> contractorIds = customerService.findContractorsIdsByCustomerId(customer.getId());
                String contractorNames = allCustomers.stream() // FIXED HERE
                        .filter(c -> contractorIds.contains(c.getId()))
                        .map(Customer::getName)
                        .filter(Objects::nonNull)
                        .collect(Collectors.joining(", "));

                customerTableModel.addRow(new Object[]{
                    customer.getId(),
                    safeString(customer.getName()),
                    safeString(customer.getCarNumber()),
                    safeString(customer.getAddress()),
                    safeString(customer.getCUSTOMER_TYPE() != null ? customer.getCUSTOMER_TYPE().toString() : ""),
                    customer.getRemained() != null ? customer.getRemained() : 0,
                    contractorNames
                });
            }

        });
    }

    private void setupContractorComboBox() {
        txtContractor.setFont(LABEL_FONT);
        txtContractor.setBackground(SECONDARY_COLOR);
        txtContractor.setForeground(TEXT_COLOR);
        txtContractor.setPreferredSize(new Dimension(250, COMPONENT_HEIGHT));

        txtContractor.setRenderer(new DefaultListCellRenderer() {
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

        contractorComboFilter = new FilterableComboBox<>(txtContractor);
        contractorComboFilter.setSelectionListener(this::onContractorSelected);

    }

    private void setupCustomerTypeComboBox() {
        txtType.setFont(LABEL_FONT);
        txtType.setBackground(SECONDARY_COLOR);
        txtType.setForeground(TEXT_COLOR);
        txtType.setPreferredSize(new Dimension(250, COMPONENT_HEIGHT));

        txtType.setRenderer(new DefaultListCellRenderer() {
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
    }

    private void onContractorSelected(CustomerComboItem selectedItem) {
        if (selectedItem != null) {
            if (!selectedContractors.contains(selectedItem)) {
                selectedContractors.add(selectedItem);

                // Append to text area only if not already there
                String currentText = txtAreaOfContractorCustomers.getText();
                if (!currentText.contains(selectedItem.getDisplayName())) {
                    if (!currentText.isEmpty()) {
                        currentText += ", ";
                    }
                    currentText += selectedItem.getDisplayName();
                    txtAreaOfContractorCustomers.setText(currentText);
                }

                List<Customer> returneddCustomers = findAllBakeryByContractorId(selectedItem.getId());
                System.out.println("Returned customers from selection : " + returneddCustomers.stream().map(Customer::getName).collect(Collectors.joining(", ")));
                // Only update customer list if contractor not already processed
                updateCustomerList(returneddCustomers);

                JOptionPane.showMessageDialog(null, selectedItem.getDisplayName() + " " + selectedContractors.size());
            }
        } else {
            updateCustomerList(allCustomers); // Reset if no contractor selected
        }
    }

    private List<Customer> findAllBakeryByContractorId(Integer contractorId) {
        return customerService.findSubCustomers(contractorId);
    }

    private CustomerComboItem mapToCustomerComboItem(Customer customer) {
        return new CustomerComboItem(customer.getId(), customer.getName(), customer.getCUSTOMER_TYPE(), customer.getCarNumber());
    }

    private String safeString(String value) {
        return value != null ? value : "";
    }

    private void search() {
        String name = txtName.getText().trim();
        String address = txtAddress.getText().trim();
        String remained = txtRemain.getText().trim();
        Object type = txtType.getSelectedItem();
        Object contractor = txtContractor.getSelectedItem();

        System.out.println("All Customers: " + allCustomers.stream().map(Customer::getName).collect(Collectors.joining(", ")));
        System.out.println("Filter criteria - Name: " + name + ", Address: " + address + ", Remained: " + remained + ", Type: " + type + ", Contractor: " + contractor);

        Stream<Customer> stream = allCustomers.stream();

        if (!name.isEmpty()) {
            stream = stream.peek(c -> System.out.println("Before name filter: " + c.getName()))
                    .filter(c -> c.getName() != null && c.getName().toLowerCase().contains(name.toLowerCase()))
                    .peek(c -> System.out.println("Passed name filter: " + c.getName()));
        }

        if (!address.isEmpty()) {
            stream = stream.peek(c -> System.out.println("Before address filter: " + c.getAddress()))
                    .filter(c -> c.getAddress() != null && c.getAddress().contains(address))
                    .peek(c -> System.out.println("Passed address filter: " + c.getAddress()));
        }

        if (!remained.isEmpty()) {
            try {
                double remainedVal = Double.parseDouble(remained);
                stream = stream.peek(c -> System.out.println("Before remained filter: " + c.getRemained()))
                        .filter(c -> Double.compare(c.getRemained(), remainedVal) == 0)
                        .peek(c -> System.out.println("Passed remained filter: " + c.getRemained()));
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Remained must be a valid number.");
                return;
            }
        }

        if (type != null && !type.toString().trim().isEmpty()) {
            String typeStr = type.toString().trim();
            stream = stream.filter(c -> c.getCUSTOMER_TYPE() != null
                    && (c.getCUSTOMER_TYPE().toString().equalsIgnoreCase(typeStr)
                    || c.getCUSTOMER_TYPE().toString().contains(typeStr)));
        }

        if (contractor != null) {
            // First make sure we can get the ID safely
            Object contractorItem = ((CustomerComboItem) contractor).getId();
            Integer contractorId;
            try {
                contractorId = Integer.valueOf(contractorItem.toString());
                stream = stream.filter(c
                        -> c.getContractorIds() != null
                        && !c.getContractorIds().isEmpty()
                        && c.getContractorIds().contains(contractorId)
                );
            } catch (NumberFormatException e) {
                System.err.println("Invalid contractor ID format");
            }
        }

        List<Customer> result = stream.collect(Collectors.toList());
        System.out.println("Filter result: " + result);
        updateCustomerList(result);
    }

    private void search2() {
        String name = txtName.getText().trim();

        List<Customer> customerList = allCustomers;

        if (!name.isEmpty()) {
            customerList = allCustomers.stream().filter(c -> c.getName() != null && c.getName().toLowerCase().contains(name.toLowerCase())).collect(Collectors.toList());
        }

        updateCustomerList(customerList);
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

    private void setupCustomerTable() {
        customerTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                int selectedRow = customerTable.getSelectedRow();
                if (selectedRow != -1) {
                    setSelectedCustomerDataToFields();
                }
            }
        });

    }

    private void setSelectedCustomerDataToFields() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row first.");
            return;
        }

        int modelRow = customerTable.convertRowIndexToModel(selectedRow);

        // ✅ Get values from table
        Integer customerId = (Integer) customerTableModel.getValueAt(modelRow, 0);
        String name = (String) customerTableModel.getValueAt(modelRow, 1);
        String address = (String) customerTableModel.getValueAt(modelRow, 3);
        String type = (String) customerTableModel.getValueAt(modelRow, 4);
        String remained = String.valueOf(customerTableModel.getValueAt(modelRow, 5));
        String contractorName = (String) customerTableModel.getValueAt(modelRow, 6);
        List<Integer> contractorsIds = customerService.findContractorsIdsByCustomerId(customerId);
        allContractorCustomers = allCustomers;
        if (contractorsIds != null && !contractorsIds.isEmpty() && allContractorCustomers != null) {
            // Clear and update selected contractors
            selectedContractors.clear();
            selectedContractors.addAll(
                    allContractorCustomers.stream()
                            .filter(c -> contractorsIds.contains(c.getId()))
                            .map(this::mapToCustomerComboItem)
                            .collect(Collectors.toList())
            );
            for (CustomerComboItem item : selectedContractors) {
                System.out.println("Selected : " + item.getDisplayName());
            }
            // Build the result string directly from selectedContractors
            String result = selectedContractors.stream()
                    .map(CustomerComboItem::getDisplayName) // Use getDisplayName instead of getName
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining(", "));
            System.out.println("Result : " + result);
            // Always set text, even if empty (to clear previous values)
            txtAreaOfContractorCustomers.setText(result);

            System.out.println("Contractors IDs: " + contractorsIds);
            System.out.println("All Contractor Customers: ");
            allContractorCustomers.forEach(c -> System.out.println(" - ID: " + c.getId() + ", Name: " + c.getName()));
        }
        // ✅ Set them to fields
        txtId.setText(String.valueOf(customerId));
        txtName.setText(name != null ? name : "");
        txtAddress.setText(address != null ? address : "");
        txtRemain.setText(remained != null ? remained : "");
        txtAddCar.setEnabled(false);
        // ✅ Set combo values
        if (type != null) {
            txtType.setSelectedItem(type);
            if (type.equals("متعهد") || type.equals("متعهد_سائق")) {
                List<ContractorCar> cars = contractorCarService.findByContractorId(customerId);
                selectedContractorCars.clear();
                selectedContractorCars.addAll(cars);
                txtContractor.setSelectedIndex(-1);
                txtContractor.setEnabled(false);
                initialCarNumbersForSelected();

            } else {
                if (contractorName != null && !contractorName.equals("N/A")) {
                    allCustomers.stream()
                            .filter(c -> c.getName().equals(contractorName))
                            .findFirst()
                            .ifPresent(c -> txtContractor.setSelectedItem(mapToCustomerComboItem(c)));
                    txtContractor.setEnabled(true);
                } else {
                    txtContractor.setSelectedIndex(-1);
                    txtContractor.setEnabled(false);
                }
            }

        } else {
            txtType.setSelectedIndex(-1);
        }

        btnUpdate.setEnabled(true);
        btnDelete.setEnabled(true);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        txtSalePanel5 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        customerTable = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        jPanel9 = new javax.swing.JPanel();
        jLabel30 = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        jLabel37 = new javax.swing.JLabel();
        txtAddress = new javax.swing.JTextField();
        jLabel34 = new javax.swing.JLabel();
        txtRemain = new javax.swing.JTextField();
        txtType = new javax.swing.JComboBox<>();
        jLabel33 = new javax.swing.JLabel();
        try {
            txtContractor =(javax.swing.JComboBox)java.beans.Beans.instantiate(getClass().getClassLoader(), "bakery/view/customer.CustomerManagement_txtContractor");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
        jLabel36 = new javax.swing.JLabel();
        txtId = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        txtAddCar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtAreaOfContractorCustomers = new javax.swing.JTextArea();
        btnDelete1 = new javax.swing.JButton();
        jPanel10 = new javax.swing.JPanel();
        btnSearch4 = new javax.swing.JButton();
        btnAllBakeries = new javax.swing.JButton();
        txtAllContractors = new javax.swing.JButton();
        btnSearch2 = new javax.swing.JButton();
        btnSearcAllContractors1 = new javax.swing.JButton();
        jPanelLarge = new javax.swing.JPanel();

        txtSalePanel5.setBackground(new java.awt.Color(51, 51, 51));

        jScrollPane2.setAutoscrolls(true);

        customerTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "الرقم", "الاسم", "رقم السيارة", "العنوان", "النوع", "الحصة", "المتعهد"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        customerTable.setColumnSelectionAllowed(true);
        customerTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                customerTableMousePressed(evt);
            }
        });
        jScrollPane2.setViewportView(customerTable);
        customerTable.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_INTERVAL_SELECTION);

        jPanel1.setBackground(new java.awt.Color(51, 51, 51));

        jPanel6.setBackground(new java.awt.Color(51, 51, 51));
        jPanel6.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel6.setForeground(new java.awt.Color(51, 51, 51));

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

        btnUpdate.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnUpdate.setForeground(new java.awt.Color(0, 0, 0));
        btnUpdate.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/update.png"))); // NOI18N
        btnUpdate.setText("تعديل");
        btnUpdate.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });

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

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(78, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(47, 47, 47))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(45, 45, 45)
                .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40)
                .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel9.setBackground(new java.awt.Color(51, 51, 51));
        jPanel9.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel9.setForeground(new java.awt.Color(51, 51, 51));

        jLabel30.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(255, 255, 255));
        jLabel30.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel30.setText("اسم العميل");

        txtName.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtName.setForeground(new java.awt.Color(51, 51, 51));
        txtName.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtName.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNameKeyReleased(evt);
            }
        });

        jLabel37.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel37.setForeground(new java.awt.Color(255, 255, 255));
        jLabel37.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel37.setText("العنوان");

        txtAddress.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtAddress.setForeground(new java.awt.Color(51, 51, 51));
        txtAddress.setHorizontalAlignment(javax.swing.JTextField.CENTER);

        jLabel34.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel34.setForeground(new java.awt.Color(255, 255, 255));
        jLabel34.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel34.setText("الحصة");

        txtRemain.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtRemain.setForeground(new java.awt.Color(51, 51, 51));
        txtRemain.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtRemain.setText("0.0");

        txtType.setFont(new java.awt.Font("Dialog", 1, 16)); // NOI18N
        txtType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "مخبز", "متعهد", "سائق", "متعهد_سائق", " " }));
        txtType.setSelectedIndex(-1);
        txtType.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        txtType.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTypeActionPerformed(evt);
            }
        });

        jLabel33.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(255, 255, 255));
        jLabel33.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel33.setText("النوع");

        txtContractor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtContractorActionPerformed(evt);
            }
        });

        jLabel36.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel36.setForeground(new java.awt.Color(255, 255, 255));
        jLabel36.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel36.setText("المتعهد");

        txtId.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        txtId.setForeground(new java.awt.Color(255, 255, 255));
        txtId.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtId.setText("0");

        jLabel32.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(255, 255, 255));
        jLabel32.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel32.setText("ID");

        txtAddCar.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        txtAddCar.setForeground(new java.awt.Color(0, 0, 0));
        txtAddCar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/add.png"))); // NOI18N
        txtAddCar.setText("اضافة سيارة");
        txtAddCar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        txtAddCar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtAddCarActionPerformed(evt);
            }
        });

        txtAreaOfContractorCustomers.setColumns(20);
        txtAreaOfContractorCustomers.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        txtAreaOfContractorCustomers.setLineWrap(true);
        txtAreaOfContractorCustomers.setRows(5);
        txtAreaOfContractorCustomers.setWrapStyleWord(true);
        jScrollPane1.setViewportView(txtAreaOfContractorCustomers);

        btnDelete1.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnDelete1.setForeground(new java.awt.Color(0, 0, 0));
        btnDelete1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/update.png"))); // NOI18N
        btnDelete1.setText("الغاء المتعهدين");
        btnDelete1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnDelete1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDelete1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel9Layout.createSequentialGroup()
                .addGap(0, 12, Short.MAX_VALUE)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addComponent(jLabel32)
                        .addGap(18, 18, 18)
                        .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addComponent(txtName, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(jLabel30))
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addComponent(txtAddress, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(jLabel37))
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addComponent(txtContractor, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(jLabel36))
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtRemain)
                            .addComponent(txtType, 0, 237, Short.MAX_VALUE))
                        .addGap(30, 30, 30)
                        .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel33)
                            .addComponent(jLabel34)))))
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addComponent(txtAddCar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnDelete1, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel32, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtName, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel30, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtAddress, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel37, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel33))
                .addGap(7, 7, 7)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel34)
                    .addComponent(txtRemain, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtContractor, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addComponent(jLabel36)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnDelete1, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtAddCar, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel10.setBackground(new java.awt.Color(51, 51, 51));
        jPanel10.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel10.setForeground(new java.awt.Color(51, 51, 51));

        btnSearch4.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnSearch4.setForeground(new java.awt.Color(0, 0, 0));
        btnSearch4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/search x30.png"))); // NOI18N
        btnSearch4.setText("جميع المحذوفين");
        btnSearch4.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSearch4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearch4ActionPerformed(evt);
            }
        });

        btnAllBakeries.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnAllBakeries.setForeground(new java.awt.Color(0, 0, 0));
        btnAllBakeries.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/search x30.png"))); // NOI18N
        btnAllBakeries.setText("جميع المخابز");
        btnAllBakeries.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAllBakeries.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAllBakeriesActionPerformed(evt);
            }
        });

        txtAllContractors.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        txtAllContractors.setForeground(new java.awt.Color(0, 0, 0));
        txtAllContractors.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/search x30.png"))); // NOI18N
        txtAllContractors.setText("جميع المتعهدين");
        txtAllContractors.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        txtAllContractors.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtAllContractorsActionPerformed(evt);
            }
        });

        btnSearch2.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnSearch2.setForeground(new java.awt.Color(0, 0, 0));
        btnSearch2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/reports.png"))); // NOI18N
        btnSearch2.setText("تحرير الجدول");
        btnSearch2.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSearch2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearch2ActionPerformed(evt);
            }
        });

        btnSearcAllContractors1.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        btnSearcAllContractors1.setForeground(new java.awt.Color(0, 0, 0));
        btnSearcAllContractors1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/search x30.png"))); // NOI18N
        btnSearcAllContractors1.setText("جميع السواقين");
        btnSearcAllContractors1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSearcAllContractors1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearcAllContractors1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(64, 64, 64)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(txtAllContractors, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearch2, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAllBakeries, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearch4, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearcAllContractors1, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(81, Short.MAX_VALUE))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addComponent(btnSearch4, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnAllBakeries, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnSearcAllContractors1, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtAllContractors, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnSearch2, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(22, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanelLargeLayout = new javax.swing.GroupLayout(jPanelLarge);
        jPanelLarge.setLayout(jPanelLargeLayout);
        jPanelLargeLayout.setHorizontalGroup(
            jPanelLargeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 498, Short.MAX_VALUE)
        );
        jPanelLargeLayout.setVerticalGroup(
            jPanelLargeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanelLarge, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanelLarge, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout txtSalePanel5Layout = new javax.swing.GroupLayout(txtSalePanel5);
        txtSalePanel5.setLayout(txtSalePanel5Layout);
        txtSalePanel5Layout.setHorizontalGroup(
            txtSalePanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(txtSalePanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(txtSalePanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 1219, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        txtSalePanel5Layout.setVerticalGroup(
            txtSalePanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(txtSalePanel5Layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 491, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(txtSalePanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(txtSalePanel5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTypeActionPerformed
        try {
            String type = txtType.getSelectedItem().toString();
            if (type.equals("مخبز")) {
                txtContractor.setSelectedIndex(-1);
                txtContractor.setEnabled(true);
                txtRemain.setEnabled(true);
                txtRemain.requestFocus();
                txtAddCar.setEnabled(false);
                loader.jPanelLoader(jPanelLarge, new JPanel());
            } else if (type.equals("متعهد")) {
                txtContractor.setSelectedIndex(-1);
                txtContractor.setEnabled(false);
                txtRemain.setEnabled(false);
                if (txtId.getText().equals("0")) {
                    txtAddCar.setEnabled(true);
                    txtAddCar.doClick();
                } else {
                    txtAddCar.setEnabled(false);
                }
            } else if (type.contains("متعهد_سائق")) {
                txtContractor.setSelectedIndex(-1);
                txtContractor.setEnabled(false);
                txtRemain.setEnabled(false);
                if (txtId.getText().equals("0")) {
                    txtAddCar.setEnabled(true);
                    txtAddCar.doClick();
                } else {
                    txtAddCar.setEnabled(false);
                }
            } else if (type.contains("سائق")) {
                txtContractor.setSelectedIndex(-1);
                txtContractor.setEnabled(true);
                txtAddCar.setEnabled(false);
                txtRemain.setEnabled(false);
                txtContractor.requestFocus();
                loader.jPanelLoader(jPanelLarge, new JPanel());
            }
        } catch (Exception e) {
            showError("خطأ في النوع", e.getMessage());
        }
    }//GEN-LAST:event_txtTypeActionPerformed
    private boolean validateCustomerFields() {
        String name = txtName.getText().trim();
        String addres = txtAddress.getText().trim();
        String remained = txtRemain.getText().trim();
        Object type = txtType.getSelectedItem();
        Object contractor = txtContractor.getSelectedItem();

        // ✅ Required: Name
        if (name.isEmpty()) {
            showError("خطأ في الادخال", "اسم العميل مطلوب");
            txtName.requestFocus();
            return false;
        }

        // ✅ Required: Type
        if (type == null || type.toString().isEmpty()) {
            showError("خطأ في الادخال", "نوع العميل مطلوب");
            txtType.requestFocus();
            return false;
        }

        // ✅ Required: Address only if type is "مخبز"
        if ("مخبز".equals(type.toString()) && addres.isEmpty()) {
            showError("خطأ في الادخال", "العنوان مطلوب للمخبز");
            txtAddress.requestFocus();
            return false;
        }

        // ✅ Optional: Remained (validate numeric if provided)
        if (!remained.isEmpty()) {
            try {
                Double.parseDouble(remained);
            } catch (NumberFormatException e) {
                showError("خطأ في الادخال", "يجب ان تكون قيمة المتبقي رقم");
                txtRemain.requestFocus();
                return false;
            }
        }

        // ✅ Optional: Contractor (only validate if required by type)
        if (requiresContractor(type) && contractor == null) {
            showError("خطأ في الادخال", "من فضلك قم ب اختيار المتعهد ل هذا المخبز");
            txtContractor.requestFocus();
            return false;
        }

        return true; // ✅ Passed all checks
    }

    private Customer buildCustomerFromFields() {
        // Validate fields before building object
        if (!validateCustomerFields()) {
            return null;
        }

        // Builder instance
        Customer.Builder builder = new Customer.Builder();

        // Get values from UI
        String name = txtName.getText().trim();
        String address = txtAddress.getText().trim();
        String remainedStr = txtRemain.getText().trim();
        Object typeObj = txtType.getSelectedItem();
        Object contractorObj = txtContractor.getSelectedItem();

        // ✅ Set ID if exists (update scenario)
        if (!txtId.getText().trim().isEmpty() && !txtId.getText().equals("0")) {
            int id = Integer.parseInt(txtId.getText().trim());
            builder.id(id);
        }

        // ✅ Required fields
        builder.name(name);
        builder.address(address);

        // ✅ Optional: remained
        if (!remainedStr.isEmpty()) {
            try {
                double remained = Double.parseDouble(remainedStr);
                builder.remained(remained);
            } catch (NumberFormatException e) {
                showError("خطأ في الادخال", "الحصة يجب أن يكون رقم");
            }
        } else {
            builder.remained(0.0);
        }

        // ✅ Customer type
        Customer.CustomerType customerType = null;
        if (typeObj != null) {
            if (typeObj.toString().equals(Customer.CustomerType.BAKERY.toString())) {
                customerType = Customer.CustomerType.BAKERY;
            } else if (typeObj.toString().equals(Customer.CustomerType.CONTRACTOR.toString())) {
                customerType = Customer.CustomerType.CONTRACTOR;
            } else if (typeObj.toString().equals(Customer.CustomerType.CONTRACTOR_DRIVER.toString())) {
                customerType = Customer.CustomerType.CONTRACTOR_DRIVER;
            } else {
                customerType = Customer.CustomerType.DRIVER;
            }
            builder.customerType(customerType);
        }

        // ✅ Contractor ID if type is BAKERY
        if ((customerType == Customer.CustomerType.BAKERY || customerType == Customer.CustomerType.DRIVER) && contractorObj instanceof CustomerComboItem) {

            selectedContractors = new ArrayList<>(new HashSet(selectedContractors));
            builder.contractorIds(selectedContractors.stream().map(CustomerComboItem::getId).collect(Collectors.toList()));
        }

        // ✅ Build and return
        return builder.build();
    }

    private boolean requiresContractor(Object type) {
        // Example: If type is "Bakery" then contractor is required
        return type != null && (type.toString().equalsIgnoreCase("مخبز") || type.toString().equalsIgnoreCase("سائق"));
    }

    private void txtContractorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtContractorActionPerformed

    }//GEN-LAST:event_txtContractorActionPerformed
    private void reset() {
        txtName.setText("");
        txtAddress.setText("");
        txtRemain.setText("0.0");
        txtType.setSelectedIndex(0);
        txtContractor.setSelectedIndex(-1);
        txtContractor.setEnabled(false);
        txtRemain.setEnabled(false);
        selectedContractorCars.clear();
        carNumbers.clear();
        txtId.setText("0");
        loader.jPanelLoader(jPanelLarge, new JPanel());
    }
    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        try {
            if (!validateCustomerFields()) {
                System.out.println("Validation failed");
                return;
            }

            if (txtId == null) {
                System.out.println("txtId is null!");
                return;
            }

            String idText = txtId.getText();
            System.out.println("txtId text: " + idText);

            Customer customer = buildCustomerFromFields();
            if (customer == null) {
                System.out.println("buildCustomerFromFields returned null");
                return;
            }

            if (customerService == null) {
                System.out.println("customerService is null!");
                return;
            }
            Customer customerREt = customerService.getByName(customer.getName());
            if (customerREt != null) {
                showError("خطأ في الاضافة", "هذا الاسم موجود بالفعل");
                return;
            }

            boolean saved = customerService.insert(customer);
            if (saved) {
                txtAreaOfContractorCustomers.setText("");
                selectedContractors.clear();
                JOptionPane.showMessageDialog(this, "تم اضافة العميل بنجاح");
                if (!carNumbers.isEmpty()) {
                    List<String> existingCars = new ArrayList<>();
                    for (ContractorCar carNumber : carNumbers) {
                        Optional<ContractorCar> existingCar = contractorCarService.findByCarNumber(carNumber.getCarNumber())
                                .stream()
                                .findFirst();
                        if (existingCar.isPresent()) {
                            existingCars.add(carNumber.getCarNumber());
                        } else {
                            carNumber.setContractorId(customer.getId());
                            contractorCarService.insert(carNumber);
                        }
                    }

                    if (!existingCars.isEmpty()) {
                        String message = "السيارات التالية موجودة بالفعل ولن تُضاف:\n" + String.join(", ", existingCars);
                        JOptionPane.showMessageDialog(null, message);
                    } else {
                        JOptionPane.showMessageDialog(null, "تم إضافة جميع السيارات بنجاح");
                    }
                }

                reset();
                loadAllCustomers();
            } else {
                showError("خطأ في اضافة العميل", "لم يتم الاضافة");
            }

            if ("0".equals(idText)) {

            } else {
                txtId.setText("0");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            showError("Exception caught", ex.toString());
        }


    }//GEN-LAST:event_btnAddActionPerformed


    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        if (customerService.delete(Integer.valueOf(txtId.getText()))) {
//            JOptionPane.showMessageDialog(null, "تم الحذف");
            reset();
        }
        loadAllCustomers();
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        // Validate fields and check for new customer (ID = 0)
        if (!validateCustomerFields() || txtId.getText().equals("0")) {
            return;
        }

        // Build customer object
        Customer customer = buildCustomerFromFields();
        if (customer == null) {
            showError("خطأ", "تعذر إنشاء بيانات العميل");
            return;
        }

        Connection connection = null;
        boolean originalAutoCommit = false;
        try {
            // Get connection and manage transaction
            connection = DBConnection.getConnection(); // Assuming you have a connection utility
            originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            if (customer.getCUSTOMER_TYPE().equals(Customer.CustomerType.BAKERY)
                    || customer.getCUSTOMER_TYPE().equals(Customer.CustomerType.DRIVER)) {
                JOptionPane.showMessageDialog(this, "Entered the condition");
                int deletedCount = 0;
                int addedCount = 0;
                // Handle contractor relations
                List<Integer> existingContractors = customerService.findContractorsIdsByCustomerId(customer.getId());
                if (existingContractors != null && !existingContractors.isEmpty()) {
                    for (Integer id : existingContractors) {
                        JOptionPane.showMessageDialog(this, "Existing id : " + id);
                        if (relationService.deleteByContractorAndCustomerId(customer.getId(), id)) {
                            deletedCount++;
                        }
                    }
                    if (deletedCount > 0) {
                        JOptionPane.showMessageDialog(null, "تم حذف عدد : " + deletedCount + " من المتعهدين");
                    }
                }

                if (selectedContractors != null && !selectedContractors.isEmpty()) {
                    List<Integer> newContractorIds = selectedContractors.stream()
                            .map(CustomerComboItem::getId)
                            .collect(Collectors.toList());

                    for (Integer id : newContractorIds) {
                        ContractorCustomerRelations relation = new ContractorCustomerRelations();
                        relation.setContractor_id(id);
                        relation.setCustomer_id(customer.getId());
                        if (relationService.insert(relation)) {
                            addedCount++;
                        }
                    }
                    if (addedCount > 0) {
                        JOptionPane.showMessageDialog(null, "تم اضافة عدد : " + addedCount + " من المتعهدين");
                    }
                }
            }

            // Update customer
            if (!customerService.update(customer)) {
                connection.rollback();
                showError("خطأ", "تعذر تعديل بيانات العميل");
                return;
            }

            // Handle contractor cars if applicable
            if (customer.getCUSTOMER_TYPE() == Customer.CustomerType.CONTRACTOR
                    || customer.getCUSTOMER_TYPE() == Customer.CustomerType.CONTRACTOR_DRIVER) {
                handleContractorCarsUpdate(customer);
            }

            connection.commit();
            JOptionPane.showMessageDialog(this, "تم تعديل العميل بنجاح");
            reset();
            txtAreaOfContractorCustomers.setText("");
            selectedContractors.clear();
            loadAllCustomers();
        } catch (Exception ex) {
            try {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException e) {
                Logger.getLogger(CustomerManagement.class.getName()).log(Level.SEVERE, "Failed to rollback transaction", e);
            }
            showError("خطأ في تعديل العميل", ex.getMessage());
            Logger.getLogger(CustomerManagement.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            try {
                if (connection != null) {
                    connection.setAutoCommit(originalAutoCommit);
                    connection.close();
                }
            } catch (SQLException e) {
                Logger.getLogger(CustomerManagement.class.getName()).log(Level.SEVERE, "Failed to restore autocommit or close connection", e);
            }
        }
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void handleContractorCarsUpdate(Customer customer) {
        // Safely get selected contractor cars
//        Set<String> selectedCarNumbers = Optional.ofNullable(selectedContractorCars)
//                .orElse(Collections.emptyList())
//                .stream()
//                .map(ContractorCar::getCarNumber)
//                .filter(Objects::nonNull)
//                .collect(Collectors.toSet());
        int contractorId = customer.getId();
        List<String> existingCars = new ArrayList<>();

        for (ContractorCar car : selectedContractorCars) {
            car.setContractorId(contractorId);

            if (car.getId() != null) {
                // Update existing car
                if (contractorCarService.update(car)) {
                    System.out.println("Updated car: " + car.getId() + " - " + car.getCarNumber());
                }
            } else {
                // Before inserting, check if the car number exists
                boolean exists = contractorCarService.findByCarNumber(car.getCarNumber())
                        .stream()
                        .findFirst()
                        .isPresent();

                if (exists) {
                    existingCars.add(car.getCarNumber());
                    continue;
                }

                if (contractorCarService.insert(car)) {
                    System.out.println("Inserted new car: " + car.getCarNumber() + " -> contractor ID: " + contractorId);
                }
            }
        }

// Optional: Show duplicates warning
        if (!existingCars.isEmpty()) {
            String message = "السيارات التالية موجودة بالفعل ولن تُضاف:\n" + String.join(", ", existingCars);
            JOptionPane.showMessageDialog(this, message);
        }

//        if(!newCarListForAdd.isEmpty()){
//            for (String car:newCarListForAdd) {
//                ContractorCar insertCar = new ContractorCar();
//                    insertCar.setCarNumber(car);
//                    insertCar.setContractorId(contractorId);
//                    if (contractorCarService.insert(insertCar)) {
//                        JOptionPane.showMessageDialog(null, "تم اضافة السيارات للمتعهد");
//                    }
//            }
//        }
//        
        // Process car numbers
//        for (String car : carNumbers) {
//            try {
//                if (car != null && !selectedCarNumbers.contains(car)) {
//                    ContractorCar insertCar = new ContractorCar();
//                    insertCar.setCarNumber(car);
//                    insertCar.setContractorId(contractorId);
//
//                    if (contractorCarService.insert(insertCar)) {
//                        JOptionPane.showMessageDialog(null, "تم تعديل السيارات للمتعهد");
//                    }
//                }
//            } catch (Exception ex) {
//                Logger.getLogger(CustomerManagement.class.getName()).log(Level.WARNING, "Failed to process car: " + car, ex);
//            }
//        }
    }

    private void txtAllContractorsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAllContractorsActionPerformed
        List<Customer> filteredList = allCustomers.stream()
                .filter(c -> c.getCUSTOMER_TYPE() != null
                && (c.getCUSTOMER_TYPE().equals(Customer.CustomerType.CONTRACTOR)
                || c.getCUSTOMER_TYPE().equals(Customer.CustomerType.CONTRACTOR_DRIVER)))
                .collect(Collectors.toList());

        updateCustomerList(filteredList);
        allContractorCustomers.clear();
        allContractorCustomers.addAll(filteredList);

//        List<Customer> merged = new ArrayList(allContractorCustomers);
//        merged.addAll(allContractorDriverCustomers);
//        if (allContractorCustomers.isEmpty()) {
//            JOptionPane.showMessageDialog(null, "فارغ");
//        }
//        updateCustomerList(merged.isEmpty() ? allBakeryCustomers : merged);
    }//GEN-LAST:event_txtAllContractorsActionPerformed

    private void btnSearch2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearch2ActionPerformed

    }//GEN-LAST:event_btnSearch2ActionPerformed

    private void customerTableMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_customerTableMousePressed
        setSelectedCustomerDataToFields();
    }//GEN-LAST:event_customerTableMousePressed

    private void btnAllBakeriesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAllBakeriesActionPerformed
        List<Customer> stream = allCustomers.stream()
                .filter(c -> c.getCUSTOMER_TYPE() != null
                && c.getCUSTOMER_TYPE().equals(Customer.CustomerType.BAKERY))
                .collect(Collectors.toList());

        updateCustomerList(stream);
        allBakeryCustomers.clear();
        allBakeryCustomers.addAll(stream);

//        updateCustomerList(allBakeryCustomers);
    }//GEN-LAST:event_btnAllBakeriesActionPerformed

    private void btnSearch4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearch4ActionPerformed
        updateCustomerList(customerService.findDeletedCustomers());
    }//GEN-LAST:event_btnSearch4ActionPerformed

    private void btnSearcAllContractors1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearcAllContractors1ActionPerformed
        List<Customer> stream = allCustomers.stream()
                .filter(c -> c.getCUSTOMER_TYPE() != null
                && c.getCUSTOMER_TYPE().equals(Customer.CustomerType.DRIVER))
                .collect(Collectors.toList());

        updateCustomerList(stream);
        allDriverCustomers.clear();
        allDriverCustomers.addAll(stream);

//        updateCustomerList(allDriverCustomers);
    }//GEN-LAST:event_btnSearcAllContractors1ActionPerformed

    private void initialCarNumbersForAdd() {
        carNumbers.clear();
        CarNumberInputPanel carPanel = new CarNumberInputPanel(carNumbers);
        loader.jPanelLoader(jPanelLarge, carPanel);
        JButton printButton = new JButton("حفظ");
        printButton.addActionListener(e -> {
            System.out.println("Current car numbers:");
            for (ContractorCar sts : carNumbers) {
                System.out.println("Car Added : " + sts.getCarNumber());
            }
        });
        carPanel.add(printButton, BorderLayout.NORTH);
    }

    private void initialCarNumbersForSelected() {
        Set<ContractorCar> selectedSet = new HashSet<>(selectedContractorCars);
        for (ContractorCar car : selectedSet) {
            System.out.println("selectedSet : " + car.getCarNumber());
        }
        newCarListForAdd.clear();
        addContractorCars.clear();
        updatedContractorCars.clear();
        selectedSetCarsPast.clear();
        CarNumberInputPanel carPanel = new CarNumberInputPanel(selectedContractorCars);
        loader.jPanelLoader(jPanelLarge, carPanel);

        JButton printButton = new JButton("حفظ");
        printButton.addActionListener(e -> {
            System.out.println("Current car numbers (from original list):");
            for (ContractorCar car : selectedContractorCars) {
                if (!selectedSet.contains(car)) {
                    addContractorCars.add(car);
                    System.out.println("Car to add : " + car.getCarNumber());
                } else {
                    if (car.getId() != null) {
                        updatedContractorCars.add(car);
                    } else {
                        addContractorCars.add(car);
                    }
                    System.out.println("Car to update : " + car.getCarNumber() + ": " + car.getContractorId() + ": " + car.getId());
                }
            }

        });
        carPanel.add(printButton, BorderLayout.NORTH);

        jPanelLarge.revalidate();
        jPanelLarge.repaint();

    }

    private void txtAddCarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAddCarActionPerformed
        initialCarNumbersForAdd();
    }//GEN-LAST:event_txtAddCarActionPerformed

    private void txtNameKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNameKeyReleased
        search2();       // TODO add your handling code here:
    }//GEN-LAST:event_txtNameKeyReleased

    private void btnDelete1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDelete1ActionPerformed
        selectedContractors.clear();
        txtAreaOfContractorCustomers.setText("");
    }//GEN-LAST:event_btnDelete1ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnAllBakeries;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnDelete1;
    private javax.swing.JButton btnSearcAllContractors1;
    private javax.swing.JButton btnSearch2;
    private javax.swing.JButton btnSearch4;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JTable customerTable;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JPanel jPanelLarge;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JButton txtAddCar;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JButton txtAllContractors;
    private javax.swing.JTextArea txtAreaOfContractorCustomers;
    private javax.swing.JComboBox<CustomerComboItem> txtContractor;
    private javax.swing.JLabel txtId;
    private javax.swing.JTextField txtName;
    private javax.swing.JTextField txtRemain;
    private javax.swing.JPanel txtSalePanel5;
    private javax.swing.JComboBox<String> txtType;
    // End of variables declaration//GEN-END:variables
}
