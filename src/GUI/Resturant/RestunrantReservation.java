package GUI.Resturant;

import dto.ReservationFoodListDTO;
import dto.ReservationInvoiceDTO;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import util.JasperReportGenerator;
import util.MySQL;

public class RestunrantReservation extends javax.swing.JPanel {

    private ResturantOffice restunrantOffice;

    public RestunrantReservation(ResturantOffice restunrantOffice) {
        initComponents();
        this.restunrantOffice = restunrantOffice;
        loadPickers();
        setupStatusFilter();
        loadReservations();
    }

    private void loadPickers() {
        try {
            datePicker1.setEditor(jFormattedTextField1);

            if (jFormattedTextField1.getText() == null || jFormattedTextField1.getText().trim().isEmpty() || jFormattedTextField1.getText().equals("----------")) {
                jFormattedTextField1.setText(new SimpleDateFormat("yyyy/MM/dd").format(new Date()));

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadReservations() {
        try {
            DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
            model.setRowCount(0);

            String query = buildReservationQuery();
//            System.out.println("Executing query: " + query);
            ResultSet rs = MySQL.execute(query);
            int count = 1;
            while (rs.next()) {
                String tables = rs.getString("tables");
                java.sql.Timestamp dineDate = rs.getTimestamp("dine_date");

                model.addRow(new Object[]{
                    count++,
                    rs.getInt("reservations_id"),
                    tables != null ? tables : "No tables",
                    dineDate != null ? new SimpleDateFormat("yyyy-MM-dd HH:mm").format(dineDate) : "No date"
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading reservations: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String buildReservationQuery() {
        String baseQuery = "SELECT rr.reservations_id, rr.total, rr.payment_method, rr.dine_date, "
                + "GROUP_CONCAT(rt.table_no) as tables "
                + "FROM restaurant_reservations rr "
                + "LEFT JOIN reservations_has_table rht ON rr.reservations_id = rht.restaurant_reservations_id "
                + "LEFT JOIN restaurant_table rt ON rht.restaurant_table_id = rt.id ";

        StringBuilder whereClause = new StringBuilder();
        ArrayList<String> conditions = new ArrayList<>();

        String searchTerm = "";
        String statusFilter = "";
        String dateFilter = "";

        try {
            if (jTextField2 != null) {
                searchTerm = jTextField2.getText() != null ? jTextField2.getText().trim() : "";
            }
            if (jComboBox3 != null && jComboBox3.getSelectedItem() != null) {
                statusFilter = jComboBox3.getSelectedItem().toString();
            }
            if (jFormattedTextField1 != null) {
                dateFilter = jFormattedTextField1.getText() != null ? jFormattedTextField1.getText().trim() : "";
            }
        } catch (Exception e) {
            System.out.println("Error getting filter values: " + e.getMessage());
        }

        if (!searchTerm.isEmpty()) {
            conditions.add("(rt.table_no LIKE '%" + searchTerm + "%' OR rr.reservations_id LIKE '%" + searchTerm + "%')");
        }

        if (statusFilter != null && !statusFilter.equals("All Reservations") && !statusFilter.equals("Item 1")) {
            String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            switch (statusFilter) {
                case "Today's Reservations":
                    conditions.add("DATE(rr.dine_date) = '" + today + "'");
                    break;
                case "Future Reservations":
                    conditions.add("DATE(rr.dine_date) > '" + today + "'");
                    break;
                case "Past Reservations":
                    conditions.add("DATE(rr.dine_date) < '" + today + "'");
                    break;
            }
        }

        if (!dateFilter.isEmpty() && !dateFilter.equals("----------")) {
            try {

                if (dateFilter.matches("\\d{4}/\\d{2}/\\d{2}")) {
                    String sqlDate = dateFilter.replace("/", "-");
                    conditions.add("DATE(rr.dine_date) = '" + sqlDate + "'");
                }
            } catch (Exception e) {
                System.out.println("Invalid date format: " + dateFilter);
            }
        }

        if (!conditions.isEmpty()) {
            whereClause.append("WHERE ").append(String.join(" AND ", conditions));
        }

        return baseQuery + whereClause.toString() + " GROUP BY rr.reservations_id ORDER BY rr.dine_date DESC";
    }

    private void setupStatusFilter() {
        try {

            jComboBox3.removeActionListener(jComboBox3.getActionListeners()[0]);
        } catch (Exception e) {

        }

        jComboBox3.removeAllItems();
        jComboBox3.addItem("All Reservations");
        jComboBox3.addItem("Today's Reservations");
        jComboBox3.addItem("Future Reservations");
        jComboBox3.addItem("Past Reservations");

        jComboBox3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox3ActionPerformed(evt);
            }
        });
    }

    private void generateReservationInvoice(int reservationId) {
        try {

            ReservationInvoiceDTO invoiceData = getReservationInvoiceData(reservationId);

            if (invoiceData == null) {
                JOptionPane.showMessageDialog(this, "Reservation not found or has no data",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JasperReportGenerator reportGenerator = new JasperReportGenerator();
            reportGenerator.printReservationInvoice(invoiceData);

            int option = JOptionPane.showConfirmDialog(this,
                    "Invoice generated successfully! Would you like to mark this reservation as completed?",
                    "Reservation Status",
                    JOptionPane.YES_NO_OPTION);

            if (option == JOptionPane.YES_OPTION) {
//                markReservationAsCompleted(reservationId);
                loadReservations();
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error generating invoice: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private ReservationInvoiceDTO getReservationInvoiceData(int reservationId) {
        try {

            ResultSet reservationRs = MySQL.execute(
                    "SELECT total FROM restaurant_reservations WHERE reservations_id = " + reservationId
            );

            if (!reservationRs.next()) {
                return null;
            }

            double total = reservationRs.getDouble("total");

            List<ReservationFoodListDTO> foodList = getReservationFoodItems(reservationId);

            ReservationInvoiceDTO invoiceData = new ReservationInvoiceDTO();
            invoiceData.setReservationId(reservationId);
            invoiceData.setFoodList(foodList);
            invoiceData.setTotal(total);

            return invoiceData;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private List<ReservationFoodListDTO> getReservationFoodItems(int reservationId) {
        List<ReservationFoodListDTO> foodList = new ArrayList<>();

        try {
            ResultSet rs = MySQL.execute(
                    "SELECT fl.id, fl.name, tfl.quantity, fl.price "
                    + "FROM table_food_list tfl "
                    + "JOIN food_list fl ON tfl.food_list_id = fl.id "
                    + "JOIN reservations_has_table rht ON tfl.reservations_has_table_id = rht.id "
                    + "WHERE rht.restaurant_reservations_id = " + reservationId
            );

            while (rs.next()) {
                ReservationFoodListDTO foodItem = new ReservationFoodListDTO(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price")
                );
                foodList.add(foodItem);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return foodList;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        datePicker1 = new raven.datetime.component.date.DatePicker();
        jPanel4 = new javax.swing.JPanel();
        jButton2 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jButton9 = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jButton5 = new javax.swing.JButton();
        jComboBox3 = new javax.swing.JComboBox<>();
        jButton6 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jFormattedTextField1 = new javax.swing.JFormattedTextField();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setLayout(new java.awt.BorderLayout());

        jPanel4.setPreferredSize(new java.awt.Dimension(1000, 50));

        jButton2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resources/images/close.png"))); // NOI18N
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("Restunrant Reservation");

        jTextField2.setPreferredSize(new java.awt.Dimension(71, 26));

        jButton9.setText("Search");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 257, Short.MAX_VALUE)
                .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 305, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(109, 109, 109)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(13, 13, 13))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jButton2))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        add(jPanel4, java.awt.BorderLayout.PAGE_START);

        jPanel1.setPreferredSize(new java.awt.Dimension(200, 500));

        jLabel4.setText("Filter Status");

        jButton5.setText("New Reservation");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox3ActionPerformed(evt);
            }
        });

        jButton6.setText("Edit Reservation");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        jButton7.setText("Cancel Reservation");
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        jButton8.setText("Checkout");
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });

        jLabel5.setText("Filter Date");

        jFormattedTextField1.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.DateFormatter(new java.text.SimpleDateFormat("yyyy/MM/dd"))));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton5, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(jButton6, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(jButton7, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(jButton8, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(jComboBox3, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jFormattedTextField1, javax.swing.GroupLayout.Alignment.TRAILING))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jFormattedTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(184, 184, 184)
                .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton8, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        add(jPanel1, java.awt.BorderLayout.LINE_START);

        jPanel2.setLayout(new java.awt.BorderLayout());

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "#", "Restaurant Reservation ID", "Restaurent Table", "Dine Date"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);
        if (jTable1.getColumnModel().getColumnCount() > 0) {
            jTable1.getColumnModel().getColumn(1).setResizable(false);
            jTable1.getColumnModel().getColumn(2).setResizable(false);
            jTable1.getColumnModel().getColumn(3).setResizable(false);
        }

        jPanel2.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        add(jPanel2, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        this.restunrantOffice.removePanel();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        new NewReservation().setVisible(true);
        loadReservations();
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a reservation to edit",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int reservationId = (Integer) jTable1.getValueAt(selectedRow, 1);

        try {

            ResultSet rs = MySQL.execute("SELECT * FROM restaurant_reservations WHERE reservations_id = " + reservationId);
            if (rs.next()) {

                new EditReservation(reservationId).setVisible(true);

                loadReservations();
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading reservation: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a reservation to cancel",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int reservationId = (Integer) jTable1.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel reservation #" + reservationId + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {

                MySQL.execute("DELETE FROM table_food_list WHERE reservations_has_table_id IN "
                        + "(SELECT id FROM reservations_has_table WHERE restaurant_reservations_id = " + reservationId + ")");
                MySQL.execute("DELETE FROM reservations_has_table WHERE restaurant_reservations_id = " + reservationId);
                MySQL.execute("DELETE FROM restaurant_reservations WHERE reservations_id = " + reservationId);

                JOptionPane.showMessageDialog(this, "Reservation cancelled successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                loadReservations();

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error cancelling reservation: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a reservation to checkout",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int reservationId = (Integer) jTable1.getValueAt(selectedRow, 1);

        try {

            generateReservationInvoice(reservationId);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error generating invoice: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_jButton8ActionPerformed

    private void jComboBox3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox3ActionPerformed
        loadReservations();
    }//GEN-LAST:event_jComboBox3ActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
        loadReservations();
    }//GEN-LAST:event_jButton9ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private raven.datetime.component.date.DatePicker datePicker1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JFormattedTextField jFormattedTextField1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField2;
    // End of variables declaration//GEN-END:variables
}
