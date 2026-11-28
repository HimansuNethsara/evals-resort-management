package GUI.Resturant;

import dto.ReservationFoodListDTO;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Vector;
import javax.swing.JOptionPane;
import util.MySQL;

public class NewReservation extends javax.swing.JFrame {

    private int currentStep = 1;
    private double totalAmount = 0.0;
    private ArrayList<FoodOrderItem> selectedFoodItems = new ArrayList<>();
    private ArrayList<Integer> selectedTableIds = new ArrayList<>();

    private class FoodOrderItem {

        int foodId;
        String name;
        double price;
        int quantity;

        public FoodOrderItem(int foodId, String name, double price, int quantity) {
            this.foodId = foodId;
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }

        public double getSubtotal() {
            return price * quantity;
        }
    }

    public NewReservation() {
        initComponents();
        loadPickers();
        initializeFoodMenu();
        loadAvailableTablesList();
        updateNavigationButtons();
    }

    private void loadPickers() {
        timePicker1.set24HourView(true);
        timePicker1.setOrientation(SwingConstants.HORIZONTAL);
        timePicker1.setEditor(jFormattedTextField2);
        datePicker1.setEditor(jFormattedTextField1);

        jFormattedTextField1.setText(new SimpleDateFormat("yyyy/MM/dd").format(new Date()));
        jFormattedTextField2.setText(new SimpleDateFormat("HH:mm").format(new Date()));
        loadPaymentMethods();
    }

    private void initializeFoodMenu() {
        try {
            DefaultTableModel model = (DefaultTableModel) jTable4.getModel();
            model.setRowCount(0);

            ResultSet rs = MySQL.execute("SELECT fl.*, ft.name as food_type_name FROM food_list fl JOIN food_type ft ON fl.food_type_id = ft.id");
            int count = 1;
            while (rs.next()) {
                model.addRow(new Object[]{
                    count++,
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getString("food_type_name"),
                    false
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading food menu: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadPaymentMethods() {
        try {
            jComboBox1.removeAllItems();
            jComboBox1.addItem("Select a Payment Method");

            ResultSet rs = MySQL.execute("SELECT * FROM `payment_method`");
            while (rs.next()) {
                jComboBox1.addItem(rs.getString("name"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading Payment methods: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadAvailableTablesList() {
        try {

            String date = jFormattedTextField1.getText();
            String time = jFormattedTextField2.getText();
            int guestCount = (Integer) jSpinner1.getValue();

            DefaultTableModel tableModel = (DefaultTableModel) jTable3.getModel();
            tableModel.setRowCount(0);

            Vector<String> availableTables = new Vector<>();
            ResultSet rs = MySQL.execute("SELECT rt.* FROM restaurant_table rt "
                    + "WHERE rt.capacity >= " + guestCount + " AND rt.id NOT IN ("
                    + "SELECT rht.restaurant_table_id FROM reservations_has_table rht "
                    + "JOIN restaurant_reservations rr ON rht.restaurant_reservations_id = rr.reservations_id "
                    + "WHERE rr.dine_date BETWEEN '" + date + " " + time + ":00' AND '" + date + " " + time + ":59'"
                    + ") ORDER BY rt.capacity");
            int count = 1;
            int availableCount = 0;

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getInt("table_no"),
                    rs.getInt("capacity"),
                    "Available"
                });
                availableTables.add("Table " + rs.getInt("table_no") + " (Capacity: " + rs.getInt("capacity") + ")");
                availableCount++;
            }

            jList1.setListData(availableTables);
            jLabel12.setText(availableCount + " Tables Available");
            jLabel13.setText("0 Tables Selected");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateNavigationButtons() {
        jButton6.setEnabled(currentStep > 1);
        jButton5.setEnabled(currentStep < 3);
        jButton7.setEnabled(currentStep == 3);

        switch (currentStep) {
            case 1:
                jPanel7.setVisible(true);
                jPanel9.setVisible(false);
                jPanel8.setVisible(false);
                break;
            case 2:
                jPanel7.setVisible(true);
                jPanel9.setVisible(true);
                jPanel8.setVisible(false);
                loadAvailableTablesList();
                break;
            case 3:
                jPanel7.setVisible(true);
                jPanel9.setVisible(true);
                jPanel8.setVisible(true);
                updateSelectedFoodTable();
                break;
        }
    }

    private void updateSelectedFoodTable() {
        DefaultTableModel model = (DefaultTableModel) jTable2.getModel();
        model.setRowCount(0);

        totalAmount = 0.0;
        int count = 1;
        for (FoodOrderItem item : selectedFoodItems) {
            model.addRow(new Object[]{
                count++,
                item.name,
                item.price,
                item.quantity
            });
            totalAmount += item.getSubtotal();
        }

        jLabel10.setText(String.format("Rs. %.2f", totalAmount));
    }

    private void updateTableSelectionInfo() {
        jLabel13.setText(selectedTableIds.size() + " Tables Selected");

        if (!jList1.isSelectionEmpty()) {
            String selected = jList1.getSelectedValue();
            if (selected != null) {

                String[] parts = selected.split("Capacity: ");
                if (parts.length > 1) {
                    String capacity = parts[1].replace(")", "").trim();
                    jLabel7.setText("Capacity: " + capacity);
                }
            }
        }
    }

    private boolean validateCurrentStep() {
        switch (currentStep) {
            case 1:
                if (jSpinner1.getValue() == null || (Integer) jSpinner1.getValue() < 1) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid number of guests",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return false;
                }
                if (jFormattedTextField1.getText().trim().isEmpty()
                        || jFormattedTextField2.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please select date and time",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return false;
                }
                if (jComboBox1.getSelectedIndex() == 0) {
                    JOptionPane.showMessageDialog(this, "Please select a payment method",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return false;
                }
                return true;

            case 2:
                if (selectedTableIds.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please select at least one table",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return false;
                }
                return true;

            case 3:
                return true;

            default:
                return true;
        }
    }

    private void createReservation() {
        try {

            String dateStr = jFormattedTextField1.getText();
            String timeStr = jFormattedTextField2.getText();

//            System.out.println("Raw Date String: " + dateStr);
//            System.out.println("Raw Time String: " + timeStr);
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");

            Date dineDate = dateFormat.parse(dateStr + " " + timeStr);

//            System.out.println("Parsed Date: " + dineDate);
//            System.out.println("Formatted for DB: " + dateTimeFormat.format(dineDate));
            int paymentMethod = 1;
            if (jComboBox1.getSelectedIndex() > 0) {
                String selectedPayment = jComboBox1.getSelectedItem().toString();
                ResultSet rs = MySQL.execute("SELECT id FROM payment_method WHERE name = '" + selectedPayment + "'");
                if (rs.next()) {
                    paymentMethod = rs.getInt("id");
                }
            }

//            System.out.println("Creating reservation with:");
//            System.out.println("Total: " + totalAmount);
//            System.out.println("Payment Method ID: " + paymentMethod);
//            System.out.println("Date: " + dineDate);
//            System.out.println("Selected Tables: " + selectedTableIds.size());
//            System.out.println("Selected Food Items: " + selectedFoodItems.size());
            ArrayList<ReservationFoodListDTO> foodItemsDTO = new ArrayList<>();
            for (FoodOrderItem item : selectedFoodItems) {
                foodItemsDTO.add(new ReservationFoodListDTO(
                        item.foodId,
                        item.name,
                        item.quantity,
                        item.price
                ));
            }

            int reservationId = createReservation(totalAmount, paymentMethod, dineDate, selectedTableIds, foodItemsDTO);

            JOptionPane.showMessageDialog(this,
                    "Reservation created successfully!\nReservation ID: " + reservationId
                    + "\nTotal Amount: Rs. " + String.format("%.2f", totalAmount),
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            this.dispose();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error creating reservation: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static int createReservation(double total, int paymentMethod, Date dineDate,
            ArrayList<Integer> tableIds, ArrayList<ReservationFoodListDTO> foodItems) throws Exception {

//        SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        String sqlDate = sqlDateFormat.format(dineDate);
//        System.out.println("Parsed Date: " + dineDate);
//        System.out.println("SQL Timestamp: " + new java.sql.Timestamp(dineDate.getTime()));
        String insertQuery = "INSERT INTO restaurant_reservations (total, payment_method, dine_date) VALUES ("
                + total + ", " + paymentMethod + ", '" + new java.sql.Timestamp(dineDate.getTime()) + "')";

//        System.out.println("Executing: " + insertQuery);
        MySQL.execute(insertQuery);

        ResultSet rs1 = MySQL.execute("SELECT LAST_INSERT_ID() as id");
        int reservationId = 0;
        if (rs1.next()) {
            reservationId = rs1.getInt("id");
        }

//        System.out.println("Created reservation ID: " + reservationId);
        for (int tableId : tableIds) {
            String query = "INSERT INTO reservations_has_table (restaurant_reservations_id, restaurant_table_id) "
                    + "VALUES (" + reservationId + ", " + tableId + ")";
            MySQL.execute(query);
//            System.out.println("Linked table ID: " + tableId + " to reservation");
        }

        for (ReservationFoodListDTO foodItem : foodItems) {
            int foodId = foodItem.getFoodId();
            int quantity = foodItem.getQuantity();

            String getRhtId = "SELECT id FROM reservations_has_table WHERE restaurant_reservations_id = "
                    + reservationId + " LIMIT 1";
            ResultSet rhtRs = MySQL.execute(getRhtId);
            int rhtId = 0;
            if (rhtRs.next()) {
                rhtId = rhtRs.getInt("id");
            }

            String foodQuery = "INSERT INTO table_food_list (food_list_id, reservations_has_table_id, quantity) VALUES ("
                    + foodId + ", " + rhtId + ", " + quantity + ")";
            MySQL.execute(foodQuery);

//            System.out.println("Added food ID: " + foodId + " with quantity: " + quantity);
        }

        return reservationId;
    }

    //--------------------------------------------------------------------------------------------------------
    private void debugCurrentState() {
        System.out.println("=== DEBUG CURRENT STATE ===");
        System.out.println("Current Step: " + currentStep);
        System.out.println("Total Amount: " + totalAmount);
        System.out.println("Selected Table IDs: " + selectedTableIds);
        System.out.println("Selected Food Items: " + selectedFoodItems.size());

        for (FoodOrderItem item : selectedFoodItems) {
            System.out.println("  - " + item.name + " (ID: " + item.foodId + ", Qty: " + item.quantity + ")");
        }
        System.out.println("===========================");
    }
    //---------------------------------------------------------------------------------------------------------

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        timePicker1 = new raven.datetime.component.time.TimePicker();
        datePicker1 = new raven.datetime.component.date.DatePicker();
        jPanel6 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jButton2 = new javax.swing.JButton();
        jPanel7 = new javax.swing.JPanel();
        jSpinner1 = new javax.swing.JSpinner();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jFormattedTextField1 = new javax.swing.JFormattedTextField();
        jFormattedTextField2 = new javax.swing.JFormattedTextField();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        jLabel15 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jPanel8 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jLabel9 = new javax.swing.JLabel();
        jSpinner2 = new javax.swing.JSpinner();
        jLabel10 = new javax.swing.JLabel();
        jButton9 = new javax.swing.JButton();
        jScrollPane5 = new javax.swing.JScrollPane();
        jTable4 = new javax.swing.JTable();
        jPanel9 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jList1 = new javax.swing.JList<>();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(0, 102, 102));
        setUndecorated(true);

        jPanel6.setPreferredSize(new java.awt.Dimension(1000, 50));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("New Reservation Form");

        jButton2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resources/images/close.png"))); // NOI18N
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 805, Short.MAX_VALUE)
                .addComponent(jButton2)
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(10, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jButton2)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10))
        );

        getContentPane().add(jPanel6, java.awt.BorderLayout.PAGE_START);

        jPanel7.setPreferredSize(new java.awt.Dimension(200, 450));

        jLabel2.setText("Number Of Guests");

        jLabel3.setText("Reservation Date");

        jLabel4.setText("Reservation Time");

        jFormattedTextField1.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.NumberFormatter()));

        jFormattedTextField2.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.DateFormatter(new java.text.SimpleDateFormat("HH:mm "))));

        jButton5.setText("Next");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jButton6.setText("Previous");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        jButton7.setText("Confirm");
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        jButton8.setText("Cancel");
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });

        jLabel15.setText("Payment Method");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSpinner1)
                    .addComponent(jFormattedTextField1)
                    .addComponent(jFormattedTextField2)
                    .addComponent(jButton5, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(jButton6, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(jButton7, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(jButton8, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel15))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jFormattedTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jFormattedTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel15)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 80, Short.MAX_VALUE)
                .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton8, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        getContentPane().add(jPanel7, java.awt.BorderLayout.LINE_START);

        jPanel8.setPreferredSize(new java.awt.Dimension(400, 450));
        jPanel8.setLayout(new java.awt.GridBagLayout());

        jLabel8.setText("Total Amount :");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.ipadx = 10;
        gridBagConstraints.ipady = 9;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 6, 0);
        jPanel8.add(jLabel8, gridBagConstraints);

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "#", "Name", "Price", "Qty"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(jTable2);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 11;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.ipadx = 372;
        gridBagConstraints.ipady = 163;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 6);
        jPanel8.add(jScrollPane3, gridBagConstraints);

        jLabel9.setText("Quantity :");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.ipady = 9;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(7, 0, 0, 0);
        jPanel8.add(jLabel9, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.ipadx = 70;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 0, 0);
        jPanel8.add(jSpinner2, gridBagConstraints);

        jLabel10.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel10.setText("Amount");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.ipadx = 94;
        gridBagConstraints.ipady = 9;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 6, 0);
        jPanel8.add(jLabel10, gridBagConstraints);

        jButton9.setText("Add");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 6;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 5;
        gridBagConstraints.ipadx = 132;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 10, 0, 6);
        jPanel8.add(jButton9, gridBagConstraints);

        jTable4.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "#", "Name", "Price", "Type", "Select"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Boolean.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane5.setViewportView(jTable4);
        if (jTable4.getColumnModel().getColumnCount() > 0) {
            jTable4.getColumnModel().getColumn(4).setHeaderValue("test");
        }

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 11;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.ipadx = 372;
        gridBagConstraints.ipady = 163;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 0, 0, 6);
        jPanel8.add(jScrollPane5, gridBagConstraints);

        getContentPane().add(jPanel8, java.awt.BorderLayout.LINE_END);

        jPanel9.setPreferredSize(new java.awt.Dimension(400, 458));

        jPanel1.setPreferredSize(new java.awt.Dimension(0, 450));
        jPanel1.setLayout(new java.awt.GridBagLayout());

        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "#", "Table No", "Capacity", "Availability"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable3.setShowGrid(true);
        jTable3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable3MouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(jTable3);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.ipadx = 366;
        gridBagConstraints.ipady = 214;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 0, 6);
        jPanel1.add(jScrollPane4, gridBagConstraints);

        jLabel11.setText("Available Tables :");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.ipadx = 5;
        gridBagConstraints.ipady = 9;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 0, 0);
        jPanel1.add(jLabel11, gridBagConstraints);

        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel12.setText("0 Tables Available");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.ipadx = 38;
        gridBagConstraints.ipady = 9;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 0, 0);
        jPanel1.add(jLabel12, gridBagConstraints);

        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel13.setText("0 Tables Reserved");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.ipadx = 39;
        gridBagConstraints.ipady = 9;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 17, 0);
        jPanel1.add(jLabel13, gridBagConstraints);

        jLabel14.setText("Reserved Tables :");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.ipadx = 6;
        gridBagConstraints.ipady = 9;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 6, 17, 0);
        jPanel1.add(jLabel14, gridBagConstraints);

        jLabel5.setText("Available Tables");

        jList1.addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent evt) {
                jList1ValueChanged(evt);
            }
        });
        jScrollPane1.setViewportView(jList1);

        jLabel6.setText("Selected Table");

        jLabel7.setText("Capacity");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 254, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 242, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
                            .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 325, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );

        getContentPane().add(jPanel9, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        this.dispose();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        if (validateCurrentStep()) {
            currentStep++;
            updateNavigationButtons();
        }
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        currentStep--;
        updateNavigationButtons();
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        if (validateCurrentStep()) {
//            debugCurrentState();
            createReservation();
        }
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel this reservation?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
        }
    }//GEN-LAST:event_jButton8ActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
        DefaultTableModel menuModel = (DefaultTableModel) jTable4.getModel();
        int quantity = (Integer) jSpinner2.getValue();

        for (int i = 0; i < menuModel.getRowCount(); i++) {
            Boolean isSelected = (Boolean) menuModel.getValueAt(i, 4);
            if (isSelected != null && isSelected) {
                String name = (String) menuModel.getValueAt(i, 1);
                double price = (Double) menuModel.getValueAt(i, 2);

                try {

                    ResultSet rs = MySQL.execute("SELECT id FROM food_list WHERE name = '" + name + "'");
                    if (rs.next()) {
                        int foodId = rs.getInt("id");

                        boolean exists = false;
                        for (FoodOrderItem item : selectedFoodItems) {
                            if (item.foodId == foodId) {
                                item.quantity += quantity;
                                exists = true;
                                break;
                            }
                        }

                        if (!exists) {
                            selectedFoodItems.add(new FoodOrderItem(foodId, name, price, quantity));
                        }

                        menuModel.setValueAt(false, i, 4);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        jSpinner2.setValue(1);
        updateSelectedFoodTable();
    }//GEN-LAST:event_jButton9ActionPerformed

    private void jTable3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable3MouseClicked
        if (evt.getClickCount() == 2) {
            int selectedRow = jTable3.getSelectedRow();
            if (selectedRow != -1) {
                int tableNo = (Integer) jTable3.getValueAt(selectedRow, 1);

                try {

                    ResultSet rs = MySQL.execute("SELECT id FROM restaurant_table WHERE table_no = " + tableNo);
                    if (rs.next()) {
                        int tableId = rs.getInt("id");

                        if (!selectedTableIds.contains(tableId)) {
                            selectedTableIds.add(tableId);
                            int capacity = (Integer) jTable3.getValueAt(selectedRow, 2);
                            jLabel6.setText("Selected Table: " + tableNo);
                            jLabel7.setText("Capacity: " + capacity);
                            updateTableSelectionInfo();
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }//GEN-LAST:event_jTable3MouseClicked

    private void jList1ValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_jList1ValueChanged
        if (!evt.getValueIsAdjusting()) {
            String selected = jList1.getSelectedValue();
            if (selected != null) {

                String[] parts = selected.split("Table ");
                if (parts.length > 1) {
                    String tableInfo = parts[1];
                    String tableNoStr = tableInfo.split(" ")[0];
                    try {
                        int tableNo = Integer.parseInt(tableNoStr);

                        ResultSet rs = MySQL.execute("SELECT id, capacity FROM restaurant_table WHERE table_no = " + tableNo);
                        if (rs.next()) {
                            int tableId = rs.getInt("id");
                            int capacity = rs.getInt("capacity");

                            if (!selectedTableIds.contains(tableId)) {
                                selectedTableIds.add(tableId);
                                jLabel6.setText("Selected Table: " + tableNo);
                                jLabel7.setText("Capacity: " + capacity);
                                updateTableSelectionInfo();
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }//GEN-LAST:event_jList1ValueChanged

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox1ActionPerformed

    /**
     * @param args the command line arguments
     */
//    public static void main(String args[]) {
//        /* Set the Nimbus look and feel */
//        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
//        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
//         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
//         */
//        try {
//            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
//                if ("Nimbus".equals(info.getName())) {
//                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
//                    break;
//                }
//            }
//        } catch (ClassNotFoundException ex) {
//            java.util.logging.Logger.getLogger(NewReservation.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
//        } catch (InstantiationException ex) {
//            java.util.logging.Logger.getLogger(NewReservation.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
//        } catch (IllegalAccessException ex) {
//            java.util.logging.Logger.getLogger(NewReservation.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
//        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
//            java.util.logging.Logger.getLogger(NewReservation.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
//        }
//        //</editor-fold>
//
//        /* Create and display the form */
//        java.awt.EventQueue.invokeLater(new Runnable() {
//            public void run() {
//                new NewReservation().setVisible(true);
//            }
//        });
//    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private raven.datetime.component.date.DatePicker datePicker1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JFormattedTextField jFormattedTextField1;
    private javax.swing.JFormattedTextField jFormattedTextField2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JList<String> jList1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JSpinner jSpinner1;
    private javax.swing.JSpinner jSpinner2;
    private javax.swing.JTable jTable2;
    private javax.swing.JTable jTable3;
    private javax.swing.JTable jTable4;
    private raven.datetime.component.time.TimePicker timePicker1;
    // End of variables declaration//GEN-END:variables
}
