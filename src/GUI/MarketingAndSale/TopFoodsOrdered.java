package GUI.MarketingAndSale;

import util.MySQL;
import java.sql.ResultSet;
import java.util.Vector;
import java.util.logging.Logger;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import util.SystemLogger;

public class TopFoodsOrdered extends javax.swing.JPanel {

    private MarketingAndSales marketingAndSales;
    private static final Logger logger = SystemLogger.getLogger();

    public TopFoodsOrdered(MarketingAndSales marketingAndSales) {
        initComponents();
        this.marketingAndSales = marketingAndSales;
    }

    private void loadTopFoodItems(String category) {
        try {
            String query = "";

            switch (category.toLowerCase()) {
                case "breakfast":
                    query = "SELECT fl.name AS item_name, ft.name AS category_name, " +
                            "SUM(ghf.quantity) AS usage_count, " +
                            "SUM(ghf.quantity * fl.price) AS total_revenue " +
                            "FROM guest_has_food ghf " +
                            "JOIN guest_food_request gfr ON ghf.guest_food_request_id = gfr.id " +
                            "JOIN food_list fl ON ghf.food_list_id = fl.id " +
                            "JOIN food_type ft ON fl.food_type_id = ft.id " +
                            "WHERE TIME(gfr.requested_time) BETWEEN '06:00:00' AND '11:59:59' " +
                            "GROUP BY fl.name, ft.name " +
                            "ORDER BY usage_count DESC";
                    break;
                case "lunch":
                    query = "SELECT fl.name AS item_name, ft.name AS category_name, " +
                            "SUM(ghf.quantity) AS usage_count, " +
                            "SUM(ghf.quantity * fl.price) AS total_revenue " +
                            "FROM guest_has_food ghf " +
                            "JOIN guest_food_request gfr ON ghf.guest_food_request_id = gfr.id " +
                            "JOIN food_list fl ON ghf.food_list_id = fl.id " +
                            "JOIN food_type ft ON fl.food_type_id = ft.id " +
                            "WHERE TIME(gfr.requested_time) BETWEEN '12:00:00' AND '16:59:59' " +
                            "GROUP BY fl.name, ft.name " +
                            "ORDER BY usage_count DESC";
                    break;
                case "dinner":
                    query = "SELECT fl.name AS item_name, ft.name AS category_name, " +
                            "SUM(ghf.quantity) AS usage_count, " +
                            "SUM(ghf.quantity * fl.price) AS total_revenue " +
                            "FROM guest_has_food ghf " +
                            "JOIN guest_food_request gfr ON ghf.guest_food_request_id = gfr.id " +
                            "JOIN food_list fl ON ghf.food_list_id = fl.id " +
                            "JOIN food_type ft ON fl.food_type_id = ft.id " +
                            "WHERE TIME(gfr.requested_time) BETWEEN '17:00:00' AND '22:00:00' " +
                            "GROUP BY fl.name, ft.name " +
                            "ORDER BY usage_count DESC";
                    break;
                case "bar":
                    query = "SELECT bi.name AS item_name, 'Bar' AS category_name, " +
                            "SUM(bih.quantity) AS usage_count, " +
                            "SUM(bi.price * bih.quantity) AS total_revenue " +
                            "FROM bar_invoice_has_bar_item bih " +
                            "JOIN bar_invoice bi_inv ON bih.bar_invoice_id = bi_inv.id " +
                            "JOIN bar_item bi ON bih.bar_item_id = bi.id " +
                            "GROUP BY bi.name " +
                            "ORDER BY total_revenue DESC";
                    break;
                default:
                    JOptionPane.showMessageDialog(this, "Invalid category selected.");
                    return;
            }

            ResultSet rs = util.MySQL.execute(query);
            DefaultTableModel dtm = (DefaultTableModel) foodItemTable.getModel();
            dtm.setRowCount(0);

            int index = 1;
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(index++);
                row.add(rs.getString("item_name"));
                row.add(rs.getInt("usage_count"));
                row.add(rs.getDouble("total_revenue"));
                dtm.addRow(row);

                logger.info("Loaded " + category + " item: " + rs.getString("item_name"));
            }

        } catch (Exception e) {
            logger.severe("Failed to load top food items for category '" + category + "': " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Failed to load data for " + category, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        breakfastButton = new javax.swing.JButton();
        lunchButton = new javax.swing.JButton();
        dinnerButton = new javax.swing.JButton();
        barButton = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        foodItemTable = new javax.swing.JTable();

        setPreferredSize(new java.awt.Dimension(1000, 500));
        setLayout(new java.awt.BorderLayout());

        jPanel3.setPreferredSize(new java.awt.Dimension(1000, 50));

        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resources/images/close.png"))); // NOI18N
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("Top Foods Ordered");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 820, Short.MAX_VALUE)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(13, 13, 13))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jButton1))
                .addContainerGap(9, Short.MAX_VALUE))
        );

        add(jPanel3, java.awt.BorderLayout.PAGE_START);

        jPanel1.setPreferredSize(new java.awt.Dimension(200, 500));

        breakfastButton.setText("Breakfast");
        breakfastButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                breakfastButtonActionPerformed(evt);
            }
        });

        lunchButton.setText("Lunch");
        lunchButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                lunchButtonActionPerformed(evt);
            }
        });

        dinnerButton.setText("Dinner");
        dinnerButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                dinnerButtonActionPerformed(evt);
            }
        });

        barButton.setText("Bar");
        barButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                barButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(breakfastButton, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(lunchButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(dinnerButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(barButton, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(breakfastButton)
                .addGap(18, 18, 18)
                .addComponent(lunchButton)
                .addGap(18, 18, 18)
                .addComponent(dinnerButton)
                .addGap(18, 18, 18)
                .addComponent(barButton)
                .addContainerGap(290, Short.MAX_VALUE))
        );

        add(jPanel1, java.awt.BorderLayout.LINE_START);

        jPanel2.setLayout(new java.awt.BorderLayout());

        foodItemTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "#", "Item", "Count", "Revenue"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        foodItemTable.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(foodItemTable);
        if (foodItemTable.getColumnModel().getColumnCount() > 0) {
            foodItemTable.getColumnModel().getColumn(0).setResizable(false);
            foodItemTable.getColumnModel().getColumn(1).setResizable(false);
            foodItemTable.getColumnModel().getColumn(2).setResizable(false);
            foodItemTable.getColumnModel().getColumn(3).setResizable(false);
        }

        jPanel2.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        add(jPanel2, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        this.marketingAndSales.removePanel();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void breakfastButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_breakfastButtonActionPerformed
        loadTopFoodItems("breakfast");
    }//GEN-LAST:event_breakfastButtonActionPerformed

    private void lunchButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lunchButtonActionPerformed
        loadTopFoodItems("lunch");
    }//GEN-LAST:event_lunchButtonActionPerformed

    private void dinnerButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_dinnerButtonActionPerformed
        loadTopFoodItems("dinner");
    }//GEN-LAST:event_dinnerButtonActionPerformed

    private void barButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_barButtonActionPerformed
       loadTopFoodItems("bar");
    }//GEN-LAST:event_barButtonActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton barButton;
    private javax.swing.JButton breakfastButton;
    private javax.swing.JButton dinnerButton;
    private javax.swing.JTable foodItemTable;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton lunchButton;
    // End of variables declaration//GEN-END:variables
}
