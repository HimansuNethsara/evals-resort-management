package GUI.MarketingAndSale;

import GUI.FrontOffice.*;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import util.MySQL;
import util.SystemLogger;

public class Reservation_Summary extends javax.swing.JPanel {

    private MarketingAndSales marketingAndSales;
    
    private static final Logger logger = SystemLogger.getLogger();

    public Reservation_Summary(MarketingAndSales marketingAndSales) {
        initComponents();
        
        jComboBox1.setSelectedItem("Today");
        loadReservationSummary("Today");
        jComboBox2.setSelectedItem("Sort by ID DESC");
        
        this.marketingAndSales = marketingAndSales;
        
    }

    private void loadReservationSummary(String dateRange) {
        try {
            logger.info("Loading reservation summary for date range: " + dateRange);
            String condition = "";

            switch (dateRange.toLowerCase()) {
                case "today":
                    condition = "WHERE DATE(g.arrival_date_time) = CURDATE()";
                    break;
                case "this week":
                    condition = "WHERE YEARWEEK(g.arrival_date_time, 1) = YEARWEEK(CURDATE(), 1)";
                    break;
                case "this month":
                    condition = "WHERE MONTH(g.arrival_date_time) = MONTH(CURDATE()) AND YEAR(g.arrival_date_time) = YEAR(CURDATE())";
                    break;
                default:
                    condition = ""; 
            }

            String sortOption = jComboBox2.getSelectedItem().toString();
            String sortOrder = sortOption.equals("Sort by ID ASC") ? "ASC" : "DESC";

            String query = "SELECT g.guest_id, g.guest_name, g.arrival_date_time, g.departure_date_time, " +
                           "p.name AS package_name, g.price " +
                           "FROM guest g " +
                           "JOIN package p ON g.package_id = p.id " +
                           condition + " ORDER BY g.guest_id " + sortOrder;

            ResultSet rs = util.MySQL.execute(query);
            DefaultTableModel dtm = (DefaultTableModel) jTable2.getModel();
            dtm.setRowCount(0); 

            int count = 0;

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("guest_id"));
                row.add(rs.getString("guest_name"));
                row.add(rs.getString("arrival_date_time"));
                row.add(rs.getString("departure_date_time"));
                row.add(rs.getString("package_name"));
                row.add(rs.getString("price"));

                dtm.addRow(row);
                count++;
            }
            logger.info("Loaded " + count + " reservation(s).");

        } catch (Exception e) {
            logger.severe("Failed to load reservation summary: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Failed to load reservation summary", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    
    private void generateReservationTrendChart(String dateRange) {
        try {
            logger.info("Generating reservation trend line chart for: " + dateRange);
            String condition = "";
            String groupBy = "";
            String selectGroup = "";

            switch (dateRange.toLowerCase()) {
                case "today":
                    condition = "WHERE DATE(g.arrival_date_time) = CURDATE()";
                    groupBy = "HOUR(g.arrival_date_time)";
                    selectGroup = "HOUR(g.arrival_date_time)";
                    break;
                case "this week":
                    condition = "WHERE YEARWEEK(g.arrival_date_time, 1) = YEARWEEK(CURDATE(), 1)";
                    groupBy = "DATE(g.arrival_date_time)";
                    selectGroup = "DATE(g.arrival_date_time)";
                    break;
                case "this month":
                    condition = "WHERE MONTH(g.arrival_date_time) = MONTH(CURDATE()) AND YEAR(g.arrival_date_time) = YEAR(CURDATE())";
                    groupBy = "DATE(g.arrival_date_time)";
                    selectGroup = "DATE(g.arrival_date_time)";
                    break;
                default:
                    throw new IllegalArgumentException("Invalid date range: " + dateRange);
            }

            String query = "SELECT " + selectGroup + " AS day_label, COUNT(*) AS total_reservations " +
                           "FROM guest g " +
                           condition + " GROUP BY " + groupBy + " ORDER BY " + groupBy;

            // Transform labels before drawing chart
            ResultSet rs = MySQL.execute(query);
            java.util.List<String> labels = new java.util.ArrayList<>();
            java.util.List<Double> values = new java.util.ArrayList<>();

            while (rs.next()) {
                String label = rs.getString("day_label");
                double val = rs.getDouble("total_reservations");

                if (dateRange.equalsIgnoreCase("this week")) {
                    // Only show day of month for this week
                    label = java.time.LocalDate.parse(label).format(java.time.format.DateTimeFormatter.ofPattern("dd"));
                } else if (dateRange.equalsIgnoreCase("this month")) {
                    // Show week number for this month
                    java.time.LocalDate date = java.time.LocalDate.parse(label);
                    int weekOfMonth = (date.getDayOfMonth() - 1) / 7 + 1;
                    label = "Week " + weekOfMonth;
                }

                labels.add(label);
                values.add(val);
            }

            // Now use a new helper in LineChart to draw from lists
            util.LineChart.drawLineChartFromLists(jPanel2, "Reservation Trend", "Date/Time", "Total Reservations", labels, values);

            logger.info("Line chart generated.");

        } catch (Exception e) {
            logger.severe("Failed to generate reservation trend chart: " + e.getMessage());
            e.printStackTrace();
        }
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        datePicker1 = new raven.datetime.component.date.DatePicker();
        datePicker2 = new raven.datetime.component.date.DatePicker();
        timePicker1 = new raven.datetime.component.time.TimePicker();
        timePicker2 = new raven.datetime.component.time.TimePicker();
        jPanel5 = new javax.swing.JPanel();
        jButton3 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jComboBox2 = new javax.swing.JComboBox<>();
        jComboBox1 = new javax.swing.JComboBox<>();
        jPanel1 = new javax.swing.JPanel();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();

        setLayout(new java.awt.BorderLayout());

        jPanel5.setPreferredSize(new java.awt.Dimension(1000, 50));

        jButton3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resources/images/close.png"))); // NOI18N
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("Reservation Summary");

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Sort by ID ASC", "Sort by ID DESC" }));
        jComboBox2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox2ActionPerformed(evt);
            }
        });

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Today", "this Week", "this Month" }));
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 540, Short.MAX_VALUE)
                .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(13, 13, 13))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jButton3)
                        .addComponent(jLabel1)))
                .addContainerGap(13, Short.MAX_VALUE))
        );

        add(jPanel5, java.awt.BorderLayout.PAGE_START);

        jButton5.setText("Generate Summary Chart");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jButton6.setText("Generate Summary Report");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 373, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton6, javax.swing.GroupLayout.DEFAULT_SIZE, 388, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton6)
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        add(jPanel1, java.awt.BorderLayout.LINE_START);

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "#", "Name", "Arrival Date/Time", "Depature Date/Time", "Package", "Price"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable2.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(jTable2);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        this.marketingAndSales.removePanel();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jComboBox2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox2ActionPerformed
        if (jComboBox1.getSelectedItem() != null) {
            String selectedRange = jComboBox1.getSelectedItem().toString();
            loadReservationSummary(selectedRange);
        }
    }//GEN-LAST:event_jComboBox2ActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        if (jComboBox1.getSelectedItem() != null) {
            String selectedRange = jComboBox1.getSelectedItem().toString();
            loadReservationSummary(selectedRange);
        }
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        String selectedRange = jComboBox1.getSelectedItem().toString();
        generateReservationTrendChart(selectedRange);
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed

    }//GEN-LAST:event_jButton6ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private raven.datetime.component.date.DatePicker datePicker1;
    private raven.datetime.component.date.DatePicker datePicker2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable2;
    private raven.datetime.component.time.TimePicker timePicker1;
    private raven.datetime.component.time.TimePicker timePicker2;
    // End of variables declaration//GEN-END:variables
}
