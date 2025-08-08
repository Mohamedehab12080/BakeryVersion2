
package bakery.view.customer;

import bakery.dao.CustomerDAOImpl;
import bakery.service.interfaces.CustomerServiceInterface;
import bakery.utils.components.FilterableComboBox;
import bakery.utils.constants.CustomerComboItem;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author BOBO
 */
public class ContractorAssignment extends javax.swing.JPanel {
    private static final Color TABLE_SELECTION = new Color(25, 118, 210); // Modern Blue
    private static final Color SECONDARY_COLOR = new Color(245, 245, 245); // Light Gray
    private static final int COMPONENT_HEIGHT = 36;
    private static final Color TEXT_COLOR = new Color(51, 51, 51); // Dark Gray for readability
    private static final Color ERROR_COLOR = new Color(239, 83, 80);        // Soft Red
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final String NA = "N/A";
   
    private DefaultTableModel customerTableModel;
    private CustomerDAOImpl customerService;
       
    public ContractorAssignment() {
        initComponents();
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
        btnSearch = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        jPanel9 = new javax.swing.JPanel();
        jLabel30 = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        jLabel37 = new javax.swing.JLabel();
        txtAddress = new javax.swing.JTextField();
        txtType = new javax.swing.JComboBox<>();
        jLabel33 = new javax.swing.JLabel();
        txtId = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        txtAddCar = new javax.swing.JButton();
        jPanel10 = new javax.swing.JPanel();
        btnSearch4 = new javax.swing.JButton();
        btnAllBakeries = new javax.swing.JButton();
        txtAllContractors = new javax.swing.JButton();
        btnSearch2 = new javax.swing.JButton();
        btnSearcAllContractors1 = new javax.swing.JButton();
        jPanelLarge = new javax.swing.JPanel();

        txtSalePanel5.setBackground(new java.awt.Color(51, 51, 51));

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
                    .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(47, 47, 47))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel9.setBackground(new java.awt.Color(51, 51, 51));
        jPanel9.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel9.setForeground(new java.awt.Color(51, 51, 51));

        jLabel30.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(255, 255, 255));
        jLabel30.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel30.setText("اسم المتعهد");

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
                        .addComponent(txtType, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(jLabel33))))
            .addComponent(txtAddCar, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                .addGap(46, 46, 46)
                .addComponent(txtAddCar, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING))
                .addContainerGap())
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
    private void customerTableMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_customerTableMousePressed
        setSelectedCustomerDataToFields();
    }//GEN-LAST:event_customerTableMousePressed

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
            boolean saved = customerService.save(customer);
            if (saved) {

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

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        search();
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        try {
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

            // Update customer
            if (!customerService.update(customer)) {
                showError("خطأ", "تعذر تعديل بيانات العميل");
                return;
            }

            // Handle contractor cars if applicable
            if (customer.getCUSTOMER_TYPE() == Customer.CustomerType.CONTRACTOR || customer.getCUSTOMER_TYPE() == Customer.CustomerType.CONTRACTOR_DRIVER) {
                handleContractorCarsUpdate(customer);
            }

            JOptionPane.showMessageDialog(this, "تم تعديل العميل بنجاح");
            reset();
            loadAllCustomers();
        } catch (Exception ex) {
            showError("خطأ في تعديل العميل", ex.getMessage());
            Logger.getLogger(CustomerManagement.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        if (customerService.delete(Integer.valueOf(txtId.getText()))) {
            //            JOptionPane.showMessageDialog(null, "تم الحذف");
            reset();
        }
        loadAllCustomers();
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void txtNameKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNameKeyReleased
        search2();       // TODO add your handling code here:
    }//GEN-LAST:event_txtNameKeyReleased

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

    private void txtContractorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtContractorActionPerformed

    }//GEN-LAST:event_txtContractorActionPerformed

    private void txtAddCarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAddCarActionPerformed
        initialCarNumbersForAdd();
    }//GEN-LAST:event_txtAddCarActionPerformed

    private void btnSearch4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearch4ActionPerformed
        updateCustomerList(customerService.findDeletedCustomers());
    }//GEN-LAST:event_btnSearch4ActionPerformed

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


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnAllBakeries;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnSearcAllContractors1;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnSearch2;
    private javax.swing.JButton btnSearch4;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JTable customerTable;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JPanel jPanelLarge;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JButton txtAddCar;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JButton txtAllContractors;
    private javax.swing.JLabel txtId;
    private javax.swing.JTextField txtName;
    private javax.swing.JPanel txtSalePanel5;
    private javax.swing.JComboBox<String> txtType;
    // End of variables declaration//GEN-END:variables
}
