package GUI.Resturant;

import dto.ReservationFoodListDTO;
import java.awt.HeadlessException;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import javax.swing.DefaultListModel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import util.MySQL;

public class EditReservation extends javax.swing.JFrame {

    private int reservationId;
    private double totalAmount = 0.0;
    private ArrayList<Integer> currentTableIds = new ArrayList<>();
    private ArrayList<Integer> availableTableIds = new ArrayList<>();
    private ArrayList<ReservationFoodListDTO> currentFoodItems = new ArrayList<>();

    public EditReservation(int reservationId) {
        this.reservationId = reservationId;
        initComponents();
        loadPaymentMethods();
        loadReservationData();
        loadAvailableTables();
        loadAvailableFoodItems();
        calculateTotal();
    }

    public EditReservation() throws HeadlessException {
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

    private void loadReservationData() {
        try {
            timePicker1.set24HourView(true);
            timePicker1.setOrientation(SwingConstants.HORIZONTAL);
            timePicker1.setEditor(jFormattedTextField2);
            datePicker1.setEditor(jFormattedTextField1);

            ResultSet rs = MySQL.execute("SELECT * FROM restaurant_reservations WHERE reservations_id = " + reservationId);
            if (rs.next()) {

//                jFormattedTextField1.setText(new SimpleDateFormat("yyyy/MM/dd").format(rs.getTimestamp("dine_date")));
                jFormattedTextField2.setText(new SimpleDateFormat("HH:mm").format(rs.getTimestamp("dine_date")));

                java.sql.Timestamp dineDate = rs.getTimestamp("dine_date");
                java.time.LocalDate localDate = dineDate.toLocalDateTime().toLocalDate();
                datePicker1.setSelectedDate(localDate);

                int paymentMethodId = rs.getInt("payment_method");
                jComboBox1.setSelectedIndex(paymentMethodId);

                totalAmount = rs.getDouble("total");
                updateTotalLabel();
            }

            loadCurrentTables();

            loadCurrentFoodItems();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading reservation data", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadCurrentTables() {
        try {
            currentTableIds.clear();
            DefaultListModel<String> model = new DefaultListModel<>();

            ResultSet rs = MySQL.execute(
                    "SELECT rt.id, rt.table_no, rt.capacity "
                    + "FROM restaurant_table rt "
                    + "JOIN reservations_has_table rht ON rt.id = rht.restaurant_table_id "
                    + "WHERE rht.restaurant_reservations_id = " + reservationId
            );

            while (rs.next()) {
                int tableId = rs.getInt("id");
                currentTableIds.add(tableId);
                model.addElement("Table " + rs.getInt("table_no") + " (Capacity: " + rs.getInt("capacity") + ")");
            }

            jList1.setModel(model);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadAvailableTables() {
        try {
            availableTableIds.clear();
            DefaultListModel<String> model = new DefaultListModel<>();

            ResultSet reservationRs = MySQL.execute(
                    "SELECT dine_date FROM restaurant_reservations WHERE reservations_id = " + reservationId
            );

            if (reservationRs.next()) {
                String dineDateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(reservationRs.getTimestamp("dine_date"));

                ResultSet rs = MySQL.execute(
                        "SELECT rt.id, rt.table_no, rt.capacity "
                        + "FROM restaurant_table rt "
                        + "WHERE rt.id NOT IN ("
                        + "SELECT rht.restaurant_table_id FROM reservations_has_table rht "
                        + "JOIN restaurant_reservations rr ON rht.restaurant_reservations_id = rr.reservations_id "
                        + "WHERE rr.dine_date BETWEEN '" + dineDateTime + "' AND DATE_ADD('" + dineDateTime + "', INTERVAL 1 HOUR) "
                        + "AND rr.reservations_id != " + reservationId + ")"
                );

                while (rs.next()) {
                    int tableId = rs.getInt("id");
                    availableTableIds.add(tableId);
                    model.addElement("Table " + rs.getInt("table_no") + " (Capacity: " + rs.getInt("capacity") + ")");
                }
            }

            jList2.setModel(model);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadCurrentFoodItems() {
        try {
            currentFoodItems.clear();
            DefaultTableModel model = (DefaultTableModel) jTable4.getModel();
            model.setRowCount(0);

            ResultSet rs = MySQL.execute(
                    "SELECT fl.id, fl.name, ft.`name` AS type, tfl.quantity, fl.price "
                    + "FROM table_food_list tfl JOIN food_list fl ON tfl.food_list_id = fl.id "
                    + "JOIN reservations_has_table rht ON tfl.reservations_has_table_id = rht.id "
                    + "JOIN food_type ft ON fl.food_type_id = ft.id "
                    + "WHERE rht.restaurant_reservations_id = '" + reservationId + "'"
            );

            int count = 1;
            while (rs.next()) {
                ReservationFoodListDTO item = new ReservationFoodListDTO(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price")
                );
                currentFoodItems.add(item);

                model.addRow(new Object[]{
                    count++,
                    item.getFoodName(),
                    item.getPrice(),
                    rs.getString("type"),
                    item.getQuantity(),
                    false
                });
            }

            calculateTotal();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadAvailableFoodItems() {
        try {
            DefaultTableModel model = (DefaultTableModel) jTable5.getModel();
            model.setRowCount(0);

            ResultSet rs = MySQL.execute(
                    "SELECT fl.*, ft.name as food_type_name FROM food_list fl JOIN food_type ft ON fl.food_type_id = ft.id"
            );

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
        }
    }

    private void calculateTotal() {
        totalAmount = 0.0;
        for (ReservationFoodListDTO item : currentFoodItems) {
            totalAmount += item.getPrice() * item.getQuantity();
        }
        updateTotalLabel();
    }

    private void updateTotalLabel() {
        jLabel11.setText(String.format("Total: Rs. %.2f", totalAmount));
    }

    private void updateCurrentFoodTable() {
        DefaultTableModel model = (DefaultTableModel) jTable4.getModel();
        model.setRowCount(0);

        int count = 1;
        for (ReservationFoodListDTO item : currentFoodItems) {

            String foodType = getFoodType(item.getFoodId());

            model.addRow(new Object[]{
                count++,
                item.getFoodName(),
                item.getPrice(),
                foodType,
                item.getQuantity(),
                false
            });
        }
    }

    private String getFoodType(int foodId) {
        try {
            ResultSet rs = MySQL.execute(
                    "SELECT ft.name FROM food_list fl "
                    + "JOIN food_type ft ON fl.food_type_id = ft.id "
                    + "WHERE fl.id = " + foodId
            );
            if (rs.next()) {
                return rs.getString("name");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "Unknown";
    }

    private void updateCurrentTablesDisplay() {
        DefaultListModel<String> model = new DefaultListModel<>();

        for (int tableId : currentTableIds) {
            try {
                ResultSet rs = MySQL.execute("SELECT table_no, capacity FROM restaurant_table WHERE id = " + tableId);
                if (rs.next()) {
                    model.addElement("Table " + rs.getInt("table_no") + " (Capacity: " + rs.getInt("capacity") + ")");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        jList1.setModel(model);
        jLabel12.setText(currentTableIds.size() + " Tables Selected");
    }

    private void updateAvailableTablesDisplay() {
        DefaultListModel<String> model = new DefaultListModel<>();

        for (int tableId : availableTableIds) {

            if (!currentTableIds.contains(tableId)) {
                try {
                    ResultSet rs = MySQL.execute("SELECT table_no, capacity FROM restaurant_table WHERE id = " + tableId);
                    if (rs.next()) {
                        model.addElement("Table " + rs.getInt("table_no") + " (Capacity: " + rs.getInt("capacity") + ")");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        jList2.setModel(model);
        jLabel13.setText(model.getSize() + " Tables Available");
    }

    private void updateTableSelectionInfo() {
        int selectedIndex = jList1.getSelectedIndex();
        if (selectedIndex != -1) {
            try {
                int tableId = currentTableIds.get(selectedIndex);
                ResultSet rs = MySQL.execute("SELECT table_no, capacity FROM restaurant_table WHERE id = " + tableId);
                if (rs.next()) {
                    jLabel14.setText("Selected Table: " + rs.getInt("table_no"));
                    jLabel7.setText("Capacity: " + rs.getInt("capacity"));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        timePicker1 = new raven.datetime.component.time.TimePicker();
        datePicker1 = new raven.datetime.component.date.DatePicker();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jButton3 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jList1 = new javax.swing.JList<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        jList2 = new javax.swing.JList<>();
        jLabel6 = new javax.swing.JLabel();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane5 = new javax.swing.JScrollPane();
        jTable4 = new javax.swing.JTable();
        jLabel9 = new javax.swing.JLabel();
        jSpinner2 = new javax.swing.JSpinner();
        jButton9 = new javax.swing.JButton();
        jScrollPane6 = new javax.swing.JScrollPane();
        jTable5 = new javax.swing.JTable();
        jButton10 = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jFormattedTextField1 = new javax.swing.JFormattedTextField();
        jLabel4 = new javax.swing.JLabel();
        jFormattedTextField2 = new javax.swing.JFormattedTextField();
        jLabel15 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        jButton11 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);

        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setPreferredSize(new java.awt.Dimension(400, 55));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel2.setPreferredSize(new java.awt.Dimension(398, 55));

        jButton3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resources/images/close.png"))); // NOI18N
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("Edit Reservation");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 856, Short.MAX_VALUE)
                .addComponent(jButton3)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton3))
                .addContainerGap(19, Short.MAX_VALUE))
        );

        jPanel1.add(jPanel2, java.awt.BorderLayout.PAGE_START);

        jPanel4.setPreferredSize(new java.awt.Dimension(250, 443));
        jPanel4.setLayout(null);

        jLabel5.setText("Current Table(s)");
        jPanel4.add(jLabel5);
        jLabel5.setBounds(6, 0, 85, 16);

        jList1.addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent evt) {
                jList1ValueChanged(evt);
            }
        });
        jScrollPane1.setViewportView(jList1);

        jPanel4.add(jScrollPane1);
        jScrollPane1.setBounds(6, 22, 284, 134);

        jList2.addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent evt) {
                jList2ValueChanged(evt);
            }
        });
        jScrollPane2.setViewportView(jList2);

        jPanel4.add(jScrollPane2);
        jScrollPane2.setBounds(6, 226, 284, 134);

        jLabel6.setText("Available Table(s)");
        jPanel4.add(jLabel6);
        jLabel6.setBounds(6, 204, 93, 16);

        jButton5.setText("Add Table");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton5);
        jButton5.setBounds(6, 366, 140, 30);

        jButton6.setText("Remove Table");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton6);
        jButton6.setBounds(6, 162, 140, 30);

        jLabel7.setText("--");
        jPanel4.add(jLabel7);
        jLabel7.setBounds(6, 408, 140, 25);

        jLabel12.setText("Available Table(s)");
        jPanel4.add(jLabel12);
        jLabel12.setBounds(152, 169, 138, 16);

        jLabel13.setText("Available Table(s)");
        jPanel4.add(jLabel13);
        jLabel13.setBounds(152, 373, 138, 16);

        jLabel14.setText("--");
        jPanel4.add(jLabel14);
        jLabel14.setBounds(152, 408, 138, 25);

        jPanel1.add(jPanel4, java.awt.BorderLayout.CENTER);

        jPanel3.setPreferredSize(new java.awt.Dimension(500, 443));

        jTable4.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "#", "Name", "Price", "Type", "Qty", "Select"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Boolean.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane5.setViewportView(jTable4);

        jLabel9.setText("Quantity :");

        jButton9.setText("Add");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });

        jTable5.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane6.setViewportView(jTable5);

        jButton10.setText("Remove");
        jButton10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton10ActionPerformed(evt);
            }
        });

        jLabel8.setText("Current");

        jLabel10.setText("Available");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jLabel9)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jSpinner2, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel10)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jButton10, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jScrollPane5)
                            .addComponent(jScrollPane6, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 488, Short.MAX_VALUE))))
                .addContainerGap())
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel8)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 173, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jButton10)
                    .addComponent(jLabel10))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 172, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton9)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(1, 1, 1)
                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jSpinner2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel1.add(jPanel3, java.awt.BorderLayout.LINE_END);

        jPanel5.setPreferredSize(new java.awt.Dimension(200, 443));

        jLabel3.setText("Reservation Date");

        jFormattedTextField1.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.NumberFormatter()));

        jLabel4.setText("Reservation Time");

        jFormattedTextField2.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.DateFormatter(new java.text.SimpleDateFormat("HH:mm "))));

        jLabel15.setText("Payment Method");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });

        jLabel11.setFont(new java.awt.Font("Yu Gothic UI Semibold", 0, 14)); // NOI18N
        jLabel11.setText("Total:");

        jButton11.setFont(new java.awt.Font("Yu Gothic UI Semibold", 0, 14)); // NOI18N
        jButton11.setText("Update Reservation");
        jButton11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton11ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jFormattedTextField1)
                    .addComponent(jFormattedTextField2)
                    .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel15))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jButton11, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 183, Short.MAX_VALUE)
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton11, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );

        jPanel1.add(jPanel5, java.awt.BorderLayout.LINE_START);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 998, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 509, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        this.dispose();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jList1ValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_jList1ValueChanged
        if (!evt.getValueIsAdjusting()) {
            updateTableSelectionInfo();
        }
    }//GEN-LAST:event_jList1ValueChanged

    private void jList2ValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_jList2ValueChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_jList2ValueChanged

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        int selectedIndex = jList2.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Please select a table from available tables",
                    "Warning", JOptionPane.WARNING_MESSAGE);
        } else {
            try {
                int tableId = availableTableIds.get(selectedIndex);
                if (currentTableIds.contains(tableId)) {
                    JOptionPane.showMessageDialog(this, "This table is already selected",
                            "Warning", JOptionPane.WARNING_MESSAGE);
                } else {

                    currentTableIds.add(tableId);
                    updateCurrentTablesDisplay();
                    updateAvailableTablesDisplay();
                    updateTableSelectionInfo();
                }

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error adding table: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        int selectedIndex = jList1.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Please select a table to remove",
                    "Warning", JOptionPane.WARNING_MESSAGE);
        } else {
            try {
                int tableId = currentTableIds.get(selectedIndex);

                currentTableIds.remove(selectedIndex);
                updateCurrentTablesDisplay();
                updateAvailableTablesDisplay();

                if (currentTableIds.isEmpty()) {
                    jLabel14.setText("Selected Table: None");
                    jLabel7.setText("Capacity: 0");
                }

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error removing table: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed

        DefaultTableModel menuModel = (DefaultTableModel) jTable5.getModel();
        int quantity = (Integer) jSpinner2.getValue();

        for (int i = 0; i < menuModel.getRowCount(); i++) {
            Boolean isSelected = (Boolean) menuModel.getValueAt(i, 4);
            if (isSelected != null && isSelected) {
                String name = (String) menuModel.getValueAt(i, 1);
                double price = (Double) menuModel.getValueAt(i, 2);
                String type = (String) menuModel.getValueAt(i, 3);

                try {

                    ResultSet rs = MySQL.execute("SELECT id FROM food_list WHERE name = '" + name + "'");
                    if (rs.next()) {
                        int foodId = rs.getInt("id");

                        boolean exists = false;
                        for (ReservationFoodListDTO item : currentFoodItems) {
                            if (item.getFoodId() == foodId) {
                                item.setQuantity(item.getQuantity() + quantity);
                                exists = true;
                                break;
                            }
                        }

                        if (!exists) {
                            currentFoodItems.add(new ReservationFoodListDTO(foodId, name, quantity, price));
                        }

                        menuModel.setValueAt(false, i, 4);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        jSpinner2.setValue(1);
        updateCurrentFoodTable();
        calculateTotal();
    }//GEN-LAST:event_jButton9ActionPerformed

    private void jButton10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton10ActionPerformed
        DefaultTableModel model = (DefaultTableModel) jTable4.getModel();

        for (int i = model.getRowCount() - 1; i >= 0; i--) {
            Boolean isSelected = (Boolean) model.getValueAt(i, 5);
            if (isSelected != null && isSelected) {
                String name = (String) model.getValueAt(i, 1);
                //                double price = (Double) model.getValueAt(i, 2);
                try {
                    ResultSet rs = MySQL.execute("SELECT id FROM food_list WHERE name = '" + name + "'");
                    if (rs.next()) {
                        int foodId = rs.getInt("id");

                        for (ReservationFoodListDTO item : currentFoodItems) {
                            if (item.getFoodId() == foodId) {
                                currentFoodItems.remove(item);
                                break;
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                model.removeRow(i);
            }
        }

        updateCurrentFoodTable();
        calculateTotal();

        for (int i = 0; i < model.getRowCount(); i++) {
            model.setValueAt(i + 1, i, 0);
        }
    }//GEN-LAST:event_jButton10ActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jButton11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton11ActionPerformed
        try {

            int selectedPaymentMethod = jComboBox1.getSelectedIndex();
            String dateStr = jFormattedTextField1.getText();
            String timeStr = jFormattedTextField2.getText();
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            Date dineDate = dateFormat.parse(dateStr + " " + timeStr);

            MySQL.execute(
                    "UPDATE restaurant_reservations SET "
                    + "dine_date = '" + new java.sql.Timestamp(dineDate.getTime()) + "', "
                    + "total = " + totalAmount + ", "
                    + "payment_method = " + selectedPaymentMethod + " "
                    + "WHERE reservations_id = " + reservationId
            );

            try {

                String getRhtIdQuery = "SELECT id FROM reservations_has_table WHERE restaurant_reservations_id = " + reservationId + " LIMIT 1";
                ResultSet rhtRs = MySQL.execute(getRhtIdQuery);
                int rhtId = 0;

                if (rhtRs.next()) {
                    rhtId = rhtRs.getInt("id");

                    String deleteQuery = "DELETE FROM table_food_list WHERE reservations_has_table_id = " + rhtId;
                    MySQL.execute(deleteQuery);
                }

                try {

                    MySQL.execute("DELETE FROM reservations_has_table WHERE restaurant_reservations_id = " + reservationId);

                    for (int tableId : currentTableIds) {
                        MySQL.execute(
                                "INSERT INTO reservations_has_table (restaurant_reservations_id, restaurant_table_id) "
                                + "VALUES (" + reservationId + ", " + tableId + ")"
                        );
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    throw new RuntimeException("Error updating tables: " + e.getMessage(), e);
                }

                ResultSet newRhtRs = MySQL.execute(getRhtIdQuery);
                int newRhtId = 0;
                if (newRhtRs.next()) {
                    newRhtId = newRhtRs.getInt("id");
                } else {

                    if (!currentTableIds.isEmpty()) {
                        MySQL.execute(
                                "INSERT INTO reservations_has_table (restaurant_reservations_id, restaurant_table_id) "
                                + "VALUES (" + reservationId + ", " + currentTableIds.get(0) + ")"
                        );
                        ResultSet createdRhtRs = MySQL.execute(getRhtIdQuery);
                        if (createdRhtRs.next()) {
                            newRhtId = createdRhtRs.getInt("id");
                        }
                    } else {
                        throw new Exception("No tables assigned to this reservation");
                    }
                }

                for (ReservationFoodListDTO foodItem : currentFoodItems) {
                    String insertQuery = "INSERT INTO table_food_list (food_list_id, reservations_has_table_id, quantity) "
                            + "VALUES (" + foodItem.getFoodId() + ", " + newRhtId + ", " + foodItem.getQuantity() + ")";
                    MySQL.execute(insertQuery);
                }

                System.out.println("Updated " + currentFoodItems.size() + " food items for reservation " + reservationId);

            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("Error updating food items: " + e.getMessage(), e);
            }

            JOptionPane.showMessageDialog(this, "Reservation updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            this.dispose();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating reservation: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_jButton11ActionPerformed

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
//            java.util.logging.Logger.getLogger(EditReservation.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
//        } catch (InstantiationException ex) {
//            java.util.logging.Logger.getLogger(EditReservation.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
//        } catch (IllegalAccessException ex) {
//            java.util.logging.Logger.getLogger(EditReservation.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
//        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
//            java.util.logging.Logger.getLogger(EditReservation.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
//        }
//        //</editor-fold>
//
//        /* Create and display the form */
//        java.awt.EventQueue.invokeLater(new Runnable() {
//            public void run() {
//                new EditReservation().setVisible(true);
//            }
//        });
//    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private raven.datetime.component.date.DatePicker datePicker1;
    private javax.swing.JButton jButton10;
    private javax.swing.JButton jButton11;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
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
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JList<String> jList1;
    private javax.swing.JList<String> jList2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JSpinner jSpinner2;
    private javax.swing.JTable jTable4;
    private javax.swing.JTable jTable5;
    private raven.datetime.component.time.TimePicker timePicker1;
    // End of variables declaration//GEN-END:variables
}
