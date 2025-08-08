package bakery.view.main;

import bakery.model.DayModel;
import bakery.model.Employee;
import bakery.service.DayModelServiceImpl;
import bakery.service.interfaces.DayModelServiceInterface;
import bakery.view.customer.CustomerManagement;
import bakery.view.invoice.InvoicePanelDrag;
import bakery.view.invoice.InvoiceShowControll;
import bakery.view.invoice.InvoicesPrintManage;
import java.time.LocalDate;
import javax.swing.JFrame;

public class Homes extends javax.swing.JFrame {

    private JpanelLoader Jpload = new JpanelLoader();
    private DayModelServiceInterface dayModelService;
    private Employee employee;
    DayModel dayModel;

    public Homes() {
        // setUndecorated must be called before setVisible or any display-related code
//        setUndecorated(true); // Optional: only if you want borderless window
        initComponents();
        setFullScreen();
        loadDayModel();
    }

    public Homes(Employee emp) {
//        setUndecorated(true); // Optional
        initComponents();
        this.employee = emp;
        setFullScreen();
        loadDayModel();
    }

    private void setFullScreen() {
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setVisible(true); // show after decorations are set
    }

    private void loadDayModel() {
        this.dayModelService = new DayModelServiceImpl();
        dayModel = dayModelService.getLastRow();
        if (dayModel != null) {
            if (dayModel.isDayFlag()) {
                btnStartDate.setText("انهاء اليوم");
            } else {
                btnStartDate.setText("بدء يوم جديد");
            }
        }

//        else {
//            DayModel.Builder builder = new DayModel.Builder();
//            builder
//                    .billCount(Long.valueOf(0))
//                    .date(LocalDate.now())
//                    .dayFlag(true);
//            dayModel = builder.build();
//            dayModelService.save(dayModel);
//
//        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        btnInvoiceManage = new javax.swing.JToggleButton();
        txtCustomerManage = new javax.swing.JToggleButton();
        txtSales = new javax.swing.JToggleButton();
        panelHome = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        btnInvoiceManage1 = new javax.swing.JToggleButton();
        largePanel = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        btnStartDate = new javax.swing.JToggleButton();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        txtEmpName = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(102, 102, 102));
        jPanel1.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        jLabel14.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        btnInvoiceManage.setBackground(new java.awt.Color(0, 153, 204));
        btnInvoiceManage.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnInvoiceManage.setForeground(new java.awt.Color(0, 0, 0));
        btnInvoiceManage.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/reports.png"))); // NOI18N
        btnInvoiceManage.setText("ادارة الفواتير");
        btnInvoiceManage.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnInvoiceManage.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnInvoiceManageActionPerformed(evt);
            }
        });

        txtCustomerManage.setBackground(new java.awt.Color(0, 153, 204));
        txtCustomerManage.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        txtCustomerManage.setForeground(new java.awt.Color(0, 0, 0));
        txtCustomerManage.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/supplier.png"))); // NOI18N
        txtCustomerManage.setText("ادارة العملاء");
        txtCustomerManage.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        txtCustomerManage.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCustomerManageActionPerformed(evt);
            }
        });

        txtSales.setBackground(new java.awt.Color(0, 153, 204));
        txtSales.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        txtSales.setForeground(new java.awt.Color(0, 0, 0));
        txtSales.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/print.png"))); // NOI18N
        txtSales.setText("الطباعة والبحث");
        txtSales.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        txtSales.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSalesActionPerformed(evt);
            }
        });

        panelHome.setBackground(new java.awt.Color(0, 153, 204));
        panelHome.setLayout(new javax.swing.BoxLayout(panelHome, javax.swing.BoxLayout.LINE_AXIS));
        panelHome.add(jLabel10);

        jLabel9.setFont(new java.awt.Font("MV Boli", 1, 18)); // NOI18N
        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/removed bg.png"))); // NOI18N
        jLabel9.setText("MO_SoftWare");
        panelHome.add(jLabel9);

        btnInvoiceManage1.setBackground(new java.awt.Color(0, 153, 204));
        btnInvoiceManage1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnInvoiceManage1.setForeground(new java.awt.Color(0, 0, 0));
        btnInvoiceManage1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/reports.png"))); // NOI18N
        btnInvoiceManage1.setText("ادارة الفواتير");
        btnInvoiceManage1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnInvoiceManage1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnInvoiceManage1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel14)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(77, 77, 77)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnInvoiceManage, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCustomerManage, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtSales)
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnInvoiceManage1, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(panelHome, javax.swing.GroupLayout.PREFERRED_SIZE, 316, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(panelHome, javax.swing.GroupLayout.PREFERRED_SIZE, 219, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnInvoiceManage)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(40, 40, 40)
                        .addComponent(txtCustomerManage))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(80, 80, 80)
                        .addComponent(txtSales)))
                .addGap(4, 4, 4)
                .addComponent(jLabel14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnInvoiceManage1)
                .addGap(276, 276, 276)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(85, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout largePanelLayout = new javax.swing.GroupLayout(largePanel);
        largePanel.setLayout(largePanelLayout);
        largePanelLayout.setHorizontalGroup(
            largePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        largePanelLayout.setVerticalGroup(
            largePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPanel8.setBackground(new java.awt.Color(51, 51, 51));
        jPanel8.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel8.setForeground(new java.awt.Color(51, 51, 51));

        btnStartDate.setBackground(new java.awt.Color(0, 153, 204));
        btnStartDate.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnStartDate.setForeground(new java.awt.Color(0, 0, 0));
        btnStartDate.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/start.png"))); // NOI18N
        btnStartDate.setText("بدء يوم جديد");
        btnStartDate.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnStartDate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStartDateActionPerformed(evt);
            }
        });

        jButton1.setBackground(new java.awt.Color(204, 0, 51));
        jButton1.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        jButton1.setText("-");
        jButton1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(204, 204, 204));
        jButton2.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        jButton2.setForeground(new java.awt.Color(0, 0, 0));
        jButton2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/tapsmall.png"))); // NOI18N
        jButton2.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        btnLogout.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        btnLogout.setIcon(new javax.swing.ImageIcon(getClass().getResource("/bakery/Images/exit.png"))); // NOI18N
        btnLogout.setText("تسجيل الخروج");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addComponent(txtEmpName, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 498, Short.MAX_VALUE)
                .addComponent(btnStartDate, javax.swing.GroupLayout.PREFERRED_SIZE, 226, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(59, 59, 59)
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 297, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addComponent(jButton1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(356, 356, 356))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                        .addComponent(txtEmpName, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(29, 29, 29))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(btnStartDate, javax.swing.GroupLayout.DEFAULT_SIZE, 45, Short.MAX_VALUE)
                            .addComponent(btnLogout, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap())))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(largePanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(largePanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnInvoiceManageActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInvoiceManageActionPerformed
        if (dayModel != null && dayModel.isDayFlag()) {
            InvoicePanelDrag invPanel = new InvoicePanelDrag(dayModel);
            Jpload.jPanelLoader(largePanel, invPanel);
        }
    }//GEN-LAST:event_btnInvoiceManageActionPerformed

    private void txtCustomerManageActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCustomerManageActionPerformed
        if (dayModel != null && dayModel.isDayFlag()) {
            CustomerManagement customerM = new CustomerManagement(dayModel, employee);
            Jpload.jPanelLoader(largePanel, customerM);
        }
    }//GEN-LAST:event_txtCustomerManageActionPerformed

    private void txtSalesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSalesActionPerformed

        if (dayModel != null && dayModel.isDayFlag()) {
            InvoicesPrintManage printManage = new InvoicesPrintManage(dayModel);
            Jpload.jPanelLoader(largePanel, printManage);
        }

    }//GEN-LAST:event_txtSalesActionPerformed

    private void btnStartDateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStartDateActionPerformed
        if (dayModel != null) {
            if (!dayModel.isDayFlag()) {
                dayModel.setBillCount(Long.valueOf(0));
                dayModel.setDate(LocalDate.now());
                dayModel.setDayFlag(true);
                if (dayModelService.save(dayModel)) {
                    btnStartDate.setText("انهاء اليوم");
                }
            } else {
                dayModel.setDayFlag(false);
                if (dayModelService.update(dayModel)) {
                    btnStartDate.setText("بدء يوم جديد");
                }
            }
        } else {
            dayModel = new DayModel.Builder().build();
            dayModel.setBillCount(Long.valueOf(0));
            dayModel.setDate(LocalDate.now());
            dayModel.setDayFlag(true);
            if (dayModelService.save(dayModel)) {
                btnStartDate.setText("انهاء اليوم");
            }
        }

    }//GEN-LAST:event_btnStartDateActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        this.setExtendedState(Homes.ICONIFIED);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        this.setExtendedState(Homes.MAXIMIZED_BOTH);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed

        System.exit(0);

    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnInvoiceManage1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInvoiceManage1ActionPerformed
        if (dayModel != null && dayModel.isDayFlag()) {
            InvoiceShowControll customerM = new InvoiceShowControll(dayModel.getId());
            Jpload.jPanelLoader(largePanel, customerM);
        }
    }//GEN-LAST:event_btnInvoiceManage1ActionPerformed

    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Homes().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JToggleButton btnInvoiceManage;
    private javax.swing.JToggleButton btnInvoiceManage1;
    private javax.swing.JButton btnLogout;
    private javax.swing.JToggleButton btnStartDate;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel largePanel;
    private javax.swing.JPanel panelHome;
    private javax.swing.JToggleButton txtCustomerManage;
    private javax.swing.JLabel txtEmpName;
    private javax.swing.JToggleButton txtSales;
    // End of variables declaration//GEN-END:variables
}
