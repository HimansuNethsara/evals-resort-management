/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package GUI.Resturant;

import util.MySQL;
import dto.ReservationFoodListDTO;
import dto.ReservationInvoiceDTO;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import util.JasperReportGenerator;

/**
 *
 * @author User
 */
public class GuestFoodRequestBill extends javax.swing.JPanel {

    private Integer GuestId = null;

    private ResturantOffice resturantOffice;

    public GuestFoodRequestBill(ResturantOffice resturantOffice) {
        initComponents();
        this.resturantOffice = resturantOffice;
        disableAll();
        loadUser();
        loadFood();
jLabel8.setText("0.00");
    }

    private void disableAll() {

        jTextField2.setEditable(false);
        jButton5.setEnabled(false);
        jButton3.setEnabled(false);
    }

    private void enableAll() {
        jTextField2.setEditable(true);
        jButton5.setEnabled(true);
        jButton3.setEnabled(true);
    }

    private void loadFood() {

        try {
            ResultSet rs = MySQL.execute("SELECT * FROM `food_list`");

            DefaultTableModel table = (DefaultTableModel) jTable4.getModel();
            table.setRowCount(0);

            while (rs.next()) {
                Vector row = new Vector();

                row.add(rs.getInt("id"));      
                row.add(rs.getString("name"));
                row.add(rs.getString("price"));

                table.addRow(row);

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void loadFoodByName() {

        String name = jTextField2.getText();

        try {
            ResultSet rs = MySQL.execute("SELECT * FROM `food_list` WHERE `name` LIKE '%" + name + "%'  ");

            DefaultTableModel table = (DefaultTableModel) jTable4.getModel();
            table.setRowCount(0);

            while (rs.next()) {
                Vector row = new Vector();

                row.add(rs.getInt("id"));     // db id
                row.add(rs.getString("name"));
                row.add(rs.getString("price"));

                table.addRow(row);

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void loadUser() {

        try {
           
            ResultSet rs = MySQL.execute("SELECT * FROM `guest`");

            DefaultTableModel table = (DefaultTableModel) jTable3.getModel();
            table.setRowCount(0);

            int sn = 0;
            while (rs.next()) {
                sn++;
                Vector row = new Vector();
             
                row.add(rs.getInt("guest_id"));         
                row.add(rs.getString("guest_name"));
                row.add(rs.getString("mobile"));

                table.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void loadUserByName() {

        String name = jTextField1.getText().trim(); 

        try {
           
            String query = "SELECT * FROM `guest` WHERE `guest_name` LIKE '%" + name + "%'";
            ResultSet rs = MySQL.execute(query);

            DefaultTableModel table = (DefaultTableModel) jTable3.getModel();
            table.setRowCount(0);

            int sn = 0;
            while (rs.next()) {
                sn++;
                Vector row = new Vector();

                row.add(rs.getInt("guest_id"));        
                row.add(rs.getString("guest_name"));
                row.add(rs.getString("mobile"));
                table.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void calculateGrandTotal() {
        try {
            DefaultTableModel billTable = (DefaultTableModel) jTable2.getModel();
            int rowCount = billTable.getRowCount();
            double grandTotal = 0.0;

            for (int i = 0; i < rowCount; i++) {
                Object value = billTable.getValueAt(i, 4);
                if (value != null) {
                    double rowTotal = Double.parseDouble(value.toString());
                    grandTotal += rowTotal;
                }
            }

            jLabel8.setText(String.format("%.2f", grandTotal)); 
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void resetFood() {
        loadFood();
        jLabel14.setText("");
        jLabel6.setText("");
        jTextField2.setText("");
        jFormattedTextField1.setText("1");

    }



    private void addToBill() {
        try {

            Object selectedItem = jComboBox1.getSelectedItem();

            String PayementStatus = selectedItem != null ? selectedItem.toString() : "";

            DefaultTableModel billTable = (DefaultTableModel) jTable2.getModel();

            if (billTable.getRowCount() == 0) {
                javax.swing.JOptionPane.showMessageDialog(null, "No items in the bill!");
                return;
            }

            double grandTotal = Double.parseDouble(jLabel8.getText().trim());

            if (PayementStatus.equals("PAID")) {
                String requestQuery = "INSERT INTO guest_food_request "
                        + "(requested_time, price, guest_guest_id, status, payment_time) "
                        + "VALUES (NOW(), " + grandTotal + ", " + GuestId + ", '" + PayementStatus + "', NOW())";
                MySQL.execute(requestQuery);
            } else {
                String requestQuery = "INSERT INTO guest_food_request "
                        + "(requested_time, price, guest_guest_id, status) "
                        + "VALUES (NOW(), " + grandTotal + ", " + GuestId + ", '" + PayementStatus + "')";
                MySQL.execute(requestQuery);
            }

       
            ResultSet rs = MySQL.execute("SELECT LAST_INSERT_ID() AS last_id");
            int requestId = -1;
            if (rs.next()) {
                requestId = rs.getInt("last_id");
            }

            if (requestId == -1) {
                javax.swing.JOptionPane.showMessageDialog(null, "Error creating food request!");
                return;
            }

            List<ReservationFoodListDTO> foodList = new ArrayList<>();

            for (int i = 0; i < billTable.getRowCount(); i++) {
                int foodId = (int) Double.parseDouble(billTable.getValueAt(i, 0).toString());
                String name = billTable.getValueAt(i, 1).toString();
                int qty = (int) Double.parseDouble(billTable.getValueAt(i, 3).toString());
                double total = Double.parseDouble(billTable.getValueAt(i, 4).toString());

                String foodQuery = "INSERT INTO guest_has_food "
                        + "(food_list_id, quantity, guest_food_request_id) "
                        + "VALUES (" + foodId + ", " + qty + ", " + requestId + ")";
                MySQL.execute(foodQuery);

                foodList.add(new ReservationFoodListDTO(foodId, name, qty, total));
            }

            ReservationInvoiceDTO invoiceData = new ReservationInvoiceDTO(requestId, foodList, grandTotal);

            JasperReportGenerator JRG = new JasperReportGenerator();

            if (PayementStatus.equals("PAID")) {

                JRG.printReservationInvoice(invoiceData);

            }else{
                       javax.swing.JOptionPane.showMessageDialog(null, "Bill saved successfully!");
            }

     

            billTable.setRowCount(0);
            jLabel8.setText("0");
            
            
               disableAll();

        } catch (Exception e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Error saving bill: " + e.getMessage());
        }

    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel5 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        jPanel11 = new javax.swing.JPanel();
        jTextField1 = new javax.swing.JTextField();
        jButton2 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jPanel12 = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTable4 = new javax.swing.JTable();
        jPanel13 = new javax.swing.JPanel();
        jTextField2 = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jButton5 = new javax.swing.JButton();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jFormattedTextField1 = new javax.swing.JFormattedTextField();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();
        jLabel15 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();

        setLayout(new java.awt.BorderLayout());

        jPanel5.setMinimumSize(new java.awt.Dimension(16, 50));
        jPanel5.setPreferredSize(new java.awt.Dimension(1130, 500));
        jPanel5.setLayout(new java.awt.BorderLayout());

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "#", "Name", "price", "qty", "Total"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable2MouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(jTable2);

        jPanel5.add(jScrollPane2, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1178, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 43, Short.MAX_VALUE)
        );

        jPanel5.add(jPanel1, java.awt.BorderLayout.PAGE_START);

        add(jPanel5, java.awt.BorderLayout.CENTER);

        jPanel6.setMinimumSize(new java.awt.Dimension(116, 60));
        jPanel6.setPreferredSize(new java.awt.Dimension(1130, 300));
        jPanel6.setLayout(new javax.swing.BoxLayout(jPanel6, javax.swing.BoxLayout.LINE_AXIS));

        jPanel8.setLayout(new java.awt.BorderLayout());

        jPanel10.setPreferredSize(new java.awt.Dimension(561, 100));
        jPanel10.setLayout(new java.awt.BorderLayout());

        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "#", "Name", "Mobile"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable3MouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(jTable3);

        jPanel10.add(jScrollPane3, java.awt.BorderLayout.CENTER);

        jPanel8.add(jPanel10, java.awt.BorderLayout.CENTER);

        jTextField1.setText(" ");
        jTextField1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jTextField1KeyReleased(evt);
            }
        });

        jButton2.setText("Confirm Guest");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jLabel1.setText("Id :  ");

        jLabel3.setText("  ");

        jLabel9.setText("Name :");

        jLabel10.setText(" ");

        jLabel11.setText("Mobile :");

        jLabel12.setText("  ");

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel11Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel1)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel9)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel11)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel11Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 276, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, 0))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2))
                .addGap(27, 27, 27)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel11, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(15, 15, 15))
        );

        jPanel8.add(jPanel11, java.awt.BorderLayout.PAGE_START);

        jPanel6.add(jPanel8);

        jPanel9.setLayout(new java.awt.BorderLayout());

        jPanel12.setLayout(new java.awt.BorderLayout());

        jTable4.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "#", "Name", "Price"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable4MouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(jTable4);

        jPanel12.add(jScrollPane4, java.awt.BorderLayout.CENTER);

        jPanel9.add(jPanel12, java.awt.BorderLayout.CENTER);

        jTextField2.setText(" ");
        jTextField2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField2ActionPerformed(evt);
            }
        });
        jTextField2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jTextField2KeyReleased(evt);
            }
        });

        jLabel4.setText("Food Name :");

        jLabel5.setText("Qty :");

        jLabel6.setText("  ");

        jButton5.setText("Add Item");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jLabel13.setText("Id :");

        jLabel14.setText(" ");

        jFormattedTextField1.setText(" 1");

        jLabel16.setText("Price :");

        jLabel17.setText("    ");

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 282, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel4)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(29, 29, 29)
                        .addComponent(jLabel16)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel13Layout.createSequentialGroup()
                        .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5)
                        .addGap(18, 18, 18)
                        .addComponent(jFormattedTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jButton5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(65, 65, 65))
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton5))
                .addGap(29, 29, 29)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14)
                    .addComponent(jFormattedTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel16)
                    .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18))
        );

        jPanel9.add(jPanel13, java.awt.BorderLayout.PAGE_START);

        jPanel6.add(jPanel9);

        add(jPanel6, java.awt.BorderLayout.PAGE_START);

        jLabel7.setText("Grand Total");

        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel8.setText("000");

        jButton3.setText("Add Bill");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jLabel15.setText("Payment Status");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "UNPAID", "PAID" }));

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addContainerGap(911, Short.MAX_VALUE)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(61, 61, 61))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(28, 28, 28))))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jLabel8))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 26, Short.MAX_VALUE)
                .addComponent(jButton3)
                .addGap(19, 19, 19))
        );

        add(jPanel7, java.awt.BorderLayout.PAGE_END);
    }// </editor-fold>//GEN-END:initComponents

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        addToBill();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed

        if (GuestId == null) {
            javax.swing.JOptionPane.showMessageDialog(null, "Please select a Guest");
            return;
        }

        enableAll();

    }//GEN-LAST:event_jButton2ActionPerformed

    private void jTable3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable3MouseClicked

        if (evt.getClickCount() == 2) {

            int rowId = jTable3.getSelectedRow();

            if (rowId != -1) {

                int columnCount = jTable3.getColumnCount();
                if (columnCount < 3) {
                    System.err.println("Table does not have enough columns");
                    return;
                }

                String id = String.valueOf(jTable3.getValueAt(rowId, 0));
                String name = String.valueOf(jTable3.getValueAt(rowId, 1));
                String mobile = String.valueOf(jTable3.getValueAt(rowId, 2));

                GuestId = Integer.parseInt(id);

                jLabel3.setText(id);
                jLabel10.setText(name);
                jLabel12.setText(mobile);

            }

        }


    }//GEN-LAST:event_jTable3MouseClicked

    private void jTextField1KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jTextField1KeyReleased

        loadUserByName();

    }//GEN-LAST:event_jTextField1KeyReleased

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
String id = jLabel14.getText().trim();
String foodName = jLabel6.getText().trim();
String text = jLabel17.getText().trim();
String qtyText = jFormattedTextField1.getText().trim();


if (id.isEmpty() || foodName.isEmpty() || text.isEmpty() || qtyText.isEmpty()) {
    javax.swing.JOptionPane.showMessageDialog(null, "Select food item First");
    return;
}

try {
    double price = Double.parseDouble(text);
    int qty = Integer.parseInt(qtyText);

    if (price <= 0 || qty <= 0) {
        javax.swing.JOptionPane.showMessageDialog(null, "Price and Quantity must be greater than 0!");
        return;
    }

    double total = price * qty;

    DefaultTableModel billTable = (DefaultTableModel) jTable2.getModel();
    boolean found = false;


    for (int i = 0; i < billTable.getRowCount(); i++) {
        String existingId = billTable.getValueAt(i, 0).toString();
        if (existingId.equals(id)) {
   
            int existingQty = Integer.parseInt(billTable.getValueAt(i, 3).toString());
            int newQty = existingQty + qty;
            double newTotal = price * newQty;

            billTable.setValueAt(newQty, i, 3);   
            billTable.setValueAt(newTotal, i, 4); 
            found = true;
            break;
        }
    }

 
    if (!found) {
        Vector<Object> v = new Vector<>();
        v.add(id);
        v.add(foodName);
        v.add(price);
        v.add(qty);
        v.add(total);
        billTable.addRow(v);
    }

    jTable2.revalidate();
    jTable2.repaint();

    calculateGrandTotal();  
    resetFood();

} catch (NumberFormatException e) {
    javax.swing.JOptionPane.showMessageDialog(null, "Invalid number format for price or quantity!");
}


    }//GEN-LAST:event_jButton5ActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField2ActionPerformed

    private void jTextField2KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jTextField2KeyReleased
        loadFoodByName();
    }//GEN-LAST:event_jTextField2KeyReleased

    private void jTable4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable4MouseClicked

        if (evt.getClickCount() == 2) {

            int rowId = jTable4.getSelectedRow();

            if (rowId != -1) {

                int columnCount = jTable4.getColumnCount();
                if (columnCount < 2) {
                    System.err.println("Table does not have enough columns");
                    return;
                }

                String id = String.valueOf(jTable4.getValueAt(rowId, 0));
                String name = String.valueOf(jTable4.getValueAt(rowId, 1));
                String price = String.valueOf(jTable4.getValueAt(rowId, 2));

                jLabel14.setText(id);
                jLabel6.setText(name);
                jLabel17.setText(price);

            }

        }
    }//GEN-LAST:event_jTable4MouseClicked

    private void jTable2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable2MouseClicked
        if (evt.getClickCount() == 2) {
            int row = jTable2.getSelectedRow();
            if (row != -1) {
                DefaultTableModel model = (DefaultTableModel) jTable2.getModel();

                int confirm = javax.swing.JOptionPane.showConfirmDialog(
                        null,
                        "Are you sure you want to remove this item?",
                        "Confirm Remove",
                        javax.swing.JOptionPane.YES_NO_OPTION
                );

                if (confirm == javax.swing.JOptionPane.YES_OPTION) {
                    model.removeRow(row);
                    calculateGrandTotal();
                }
            }
        }
    }//GEN-LAST:event_jTable2MouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton5;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JFormattedTextField jFormattedTextField1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JTable jTable2;
    private javax.swing.JTable jTable3;
    private javax.swing.JTable jTable4;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    // End of variables declaration//GEN-END:variables
}
