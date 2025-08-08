
package bakery.view.statement;

/**
 *
 * @author BOBO
 */
public class ManageStatement extends javax.swing.JFrame {

    /**
     * Creates new form manageStatement
     */
    public ManageStatement() {
        initComponents();
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        txtSalePanel = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        txtBaseNumber = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        txtCount = new javax.swing.JTextField();
        txtBaseNumber2 = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        itemsTable = new javax.swing.JTable();
        txtBaseNumber3 = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        txtStatementNumber = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        txtSalePanel.setBackground(new java.awt.Color(51, 51, 51));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel5.setText("اسم البيان");

        txtBaseNumber.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtBaseNumber.setForeground(new java.awt.Color(51, 51, 51));
        txtBaseNumber.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtBaseNumber.setText("0.0");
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

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel9.setText("العدد");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel10.setText("رقم فوارغ النخالة الأساس");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel11.setText("السعر");

        txtCount.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtCount.setForeground(new java.awt.Color(51, 51, 51));
        txtCount.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCount.setText("0.0");
        txtCount.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCountActionPerformed(evt);
            }
        });
        txtCount.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCountKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCountKeyReleased(evt);
            }
        });

        txtBaseNumber2.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtBaseNumber2.setForeground(new java.awt.Color(51, 51, 51));
        txtBaseNumber2.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtBaseNumber2.setText("0.0");
        txtBaseNumber2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBaseNumber2ActionPerformed(evt);
            }
        });
        txtBaseNumber2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtBaseNumber2KeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBaseNumber2KeyReleased(evt);
            }
        });

        jScrollPane1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jScrollPane1MouseClicked(evt);
            }
        });

        itemsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "السعر", "الوزن", "العدد", "البيان"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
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

        txtBaseNumber3.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtBaseNumber3.setForeground(new java.awt.Color(51, 51, 51));
        txtBaseNumber3.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtBaseNumber3.setText("0.0");
        txtBaseNumber3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBaseNumber3ActionPerformed(evt);
            }
        });
        txtBaseNumber3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtBaseNumber3KeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBaseNumber3KeyReleased(evt);
            }
        });

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel12.setText("الوزن");

        txtStatementNumber.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtStatementNumber.setForeground(new java.awt.Color(51, 51, 51));
        txtStatementNumber.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtStatementNumber.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtStatementNumberActionPerformed(evt);
            }
        });
        txtStatementNumber.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtStatementNumberKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtStatementNumberKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout txtSalePanelLayout = new javax.swing.GroupLayout(txtSalePanel);
        txtSalePanel.setLayout(txtSalePanelLayout);
        txtSalePanelLayout.setHorizontalGroup(
            txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(txtSalePanelLayout.createSequentialGroup()
                .addGap(88, 88, 88)
                .addGroup(txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(txtCount, javax.swing.GroupLayout.DEFAULT_SIZE, 237, Short.MAX_VALUE)
                        .addComponent(txtBaseNumber)
                        .addComponent(txtBaseNumber2, javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(txtBaseNumber3))
                    .addComponent(txtStatementNumber, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(54, 54, 54)
                .addGroup(txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10)
                    .addComponent(jLabel9)
                    .addComponent(jLabel5)
                    .addComponent(jLabel11)
                    .addComponent(jLabel12))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 563, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        txtSalePanelLayout.setVerticalGroup(
            txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(txtSalePanelLayout.createSequentialGroup()
                .addGap(54, 54, 54)
                .addGroup(txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(txtSalePanelLayout.createSequentialGroup()
                        .addGroup(txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtStatementNumber, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtCount, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel9))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtBaseNumber3, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel12))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel11)
                            .addComponent(txtBaseNumber, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(txtSalePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel10)
                            .addComponent(txtBaseNumber2, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 381, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(txtSalePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(txtSalePanel, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtBaseNumberActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBaseNumberActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBaseNumberActionPerformed

    private void txtBaseNumberKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBaseNumberKeyPressed
    }//GEN-LAST:event_txtBaseNumberKeyPressed

    private void txtBaseNumberKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBaseNumberKeyReleased

    }//GEN-LAST:event_txtBaseNumberKeyReleased

    private void txtCountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCountActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCountActionPerformed

    private void txtCountKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCountKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCountKeyPressed

    private void txtCountKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCountKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCountKeyReleased

    private void txtBaseNumber2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBaseNumber2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBaseNumber2ActionPerformed

    private void txtBaseNumber2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBaseNumber2KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBaseNumber2KeyPressed

    private void txtBaseNumber2KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBaseNumber2KeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBaseNumber2KeyReleased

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

    private void txtBaseNumber3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBaseNumber3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBaseNumber3ActionPerformed

    private void txtBaseNumber3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBaseNumber3KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBaseNumber3KeyPressed

    private void txtBaseNumber3KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBaseNumber3KeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBaseNumber3KeyReleased

    private void txtStatementNumberActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtStatementNumberActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtStatementNumberActionPerformed

    private void txtStatementNumberKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtStatementNumberKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtStatementNumberKeyPressed

    private void txtStatementNumberKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtStatementNumberKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_txtStatementNumberKeyReleased

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(ManageStatement.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ManageStatement.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ManageStatement.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ManageStatement.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ManageStatement().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable itemsTable;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField txtBaseNumber;
    private javax.swing.JTextField txtBaseNumber2;
    private javax.swing.JTextField txtBaseNumber3;
    private javax.swing.JTextField txtCount;
    private javax.swing.JPanel txtSalePanel;
    private javax.swing.JTextField txtStatementNumber;
    // End of variables declaration//GEN-END:variables
}
