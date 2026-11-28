package GUI.HumanresourcesOffice;

import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;
import java.util.logging.Logger;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import util.MySQL;
import util.SystemLogger;

public class PayrollManagement extends javax.swing.JPanel {

    private HumanresourceOffice humanresourceOffice;

    private static final Logger logger = SystemLogger.getLogger();
    
    private static HashMap<String,String> DepartmentMap = new HashMap<>();
    private static HashMap<String,String> PositionMap = new HashMap<>();
    private static HashMap<String, String> WorkerMap = new HashMap<>();
    
    private enum Month {
        JANUARY, FEBRUARY, MARCH, APRIL, MAY, JUNE,
        JULY, AUGUST, SEPTEMBER, OCTOBER, NOVEMBER, DECEMBER
    }
    
    public PayrollManagement(HumanresourceOffice humanresourceOffice) {
        initComponents();
        this.humanresourceOffice = humanresourceOffice;
        
        loadDepartment();        
        loadPosition(null); 
        loadHRPayrollTable(null, null, null, null);
        loadMonths();
        setCurrentYear();
        CurrentMonthYear();
    }
    
     private void loadMonths() {
        for (Month m : Month.values()) {
            MonthlyFilterComboBox.addItem(m.name());
        }
    }
    
    private void setCurrentYear() {
        int currentYear = LocalDate.now().getYear();
        YearSpinner.setModel(new javax.swing.SpinnerNumberModel(currentYear, 2000, 2100, 1));
    }

    private void CurrentMonthYear(){
        LocalDate now = LocalDate.now();
        String monthYearDisplay = now.format(DateTimeFormatter.ofPattern("MMMM yyyy")); 
        PayrollMonthTextField.setText(monthYearDisplay);
        PayrollMonthTextField.setEditable(false);
    }
    
    private void loadDepartment(){
        
        try {
            
            ResultSet resultSet = MySQL.execute("SELECT * FROM `department`");
            
            Vector<String> vector = new Vector<>();
            vector.add("Select");
            
            while(resultSet.next()){
                vector.add(resultSet.getString("department_name"));
                DepartmentMap.put(resultSet.getString("department_name"), resultSet.getString("department_id"));
            }
            
            DefaultComboBoxModel model = new DefaultComboBoxModel(vector);
            jComboBox1.setModel(model);
            
        } catch (Exception e) { 
            logger.severe("Failed to load department data from database: " + e.getMessage());
        }
        
    }
    
    private void loadPosition(String departmentId) {
        try {
            String query = "SELECT * FROM position";
            if (departmentId != null && !departmentId.equals("Select")) {
                query += " WHERE department_id = '" + departmentId + "'";
            }

            ResultSet resultSet = MySQL.execute(query);

            Vector<String> vector = new Vector<>();
            vector.add("Select");

            while (resultSet.next()) {
                vector.add(resultSet.getString("position_name"));
                PositionMap.put(resultSet.getString("position_name"), resultSet.getString("position_id"));
            }

            jComboBox2.setModel(new DefaultComboBoxModel<>(vector));
        } catch (Exception e) {
            logger.severe("Failed to load positions: " + e.getMessage());
        }
    }
    
    private void loadFilteredWorkers(String departmentId, String positionId) {
        try {
            WorkerMap.clear();
            Vector<String> workerNames = new Vector<>();
            workerNames.add("Select");

            StringBuilder query = new StringBuilder(
                "SELECT w.worker_id, w.name " +
                "FROM worker w " +
                "JOIN position p ON w.position_id = p.position_id " +
                "WHERE 1=1"
            );

            if (departmentId != null) {
                query.append(" AND p.department_id = '").append(departmentId).append("'");
            }

            if (positionId != null) {
                query.append(" AND w.position_id = '").append(positionId).append("'");
            }

            ResultSet rs = MySQL.execute(query.toString());

            while (rs.next()) {
                String id = rs.getString("worker_id");
                String name = rs.getString("name");

                workerNames.add(name);
                WorkerMap.put(name, id);
            }

            jComboBox3.setModel(new DefaultComboBoxModel<>(workerNames));

        } catch (Exception e) {
            logger.severe("Failed to load filtered workers: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Failed to load filtered worker names.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadHRPayrollTable(String departmentId, String positionId, String month, Integer year) {
        try {
            String baseQuery =
                    "SELECT w.worker_id AS worker_id, " +
                    "w.name AS worker_name, " +
                    "d.department_name AS department_name, " +
                    "pos.position_name AS position_name, " +
                    "pr.early_morning, pr.day_shift, pr.evening, pr.night, pr.leave_days, pr.absent_days " +
                    "FROM payroll_records pr " +
                    "JOIN worker w ON pr.worker_worker_id = w.worker_id " +
                    "JOIN position pos ON w.position_id = pos.position_id " +
                    "JOIN department d ON pos.department_id = d.department_id ";

            List<String> conditions = new ArrayList<>();

            if (departmentId != null && !departmentId.isEmpty()) {
                conditions.add("d.department_id = '" + departmentId + "'");
            }

            if (positionId != null && !positionId.isEmpty()) {
                conditions.add("pos.position_id = '" + positionId + "'");
            }

            if (month != null && year != null) {
                String monthYear = capitalize(month.toLowerCase()) + " " + year;
                conditions.add("pr.date = '" + monthYear + "'");
            } else if (month == null && year != null) {
                conditions.add("pr.date LIKE '%" + year + "'");
            }

            if (!conditions.isEmpty()) {
                baseQuery += " WHERE " + String.join(" AND ", conditions);
            }

            baseQuery += " ORDER BY pr.id DESC";

            logger.info("HR Payroll Query: " + baseQuery);

            ResultSet rs = MySQL.execute(baseQuery);

            DefaultTableModel dtm = (DefaultTableModel) jTable1.getModel();
            dtm.setRowCount(0);

            int count = 0;
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("worker_id"));
                row.add(rs.getString("worker_name"));
                row.add(rs.getString("department_name"));
                row.add(rs.getString("position_name"));
                row.add(rs.getInt("early_morning"));
                row.add(rs.getInt("day_shift"));
                row.add(rs.getInt("evening"));
                row.add(rs.getInt("night"));
                row.add(rs.getInt("leave_days"));
                row.add(rs.getInt("absent_days"));

                dtm.addRow(row);
                count++;
            }

            logger.info("Loaded " + count + " HR payroll record(s)");

        } catch (Exception e) {
            logger.severe("Failed to load HR Payroll table: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Failed to load HR payroll records",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private String capitalize(String text) {
        if (text == null || text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }

    private void addPayrollRecord() {
        try {
            String departmentName = (String) jComboBox1.getSelectedItem();
            String positionName = (String) jComboBox2.getSelectedItem();
            String workerName = (String) jComboBox3.getSelectedItem();
            String payrollMonth = PayrollMonthTextField.getText();

            if (departmentName.equals("Select") || positionName.equals("Select")
                    || workerName.equals("Select") || payrollMonth.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please select Department, Position, Worker, and Month.",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String workerId = WorkerMap.get(workerName);

            int early = Integer.parseInt(morningTextField.getText().trim());
            int day = Integer.parseInt(dayTextField.getText().trim());
            int evening = Integer.parseInt(eveningTextField.getText().trim());
            int night = Integer.parseInt(nightTextField.getText().trim());
            int leave = Integer.parseInt(LeaveTextField.getText().trim());
            int absent = Integer.parseInt(absentTextField.getText().trim());

            //validation for no.of days per month check
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
            YearMonth yearMonth = YearMonth.parse(payrollMonth, formatter);
            int daysInMonth = yearMonth.lengthOfMonth();

            int totalEnteredDays = early + day + evening + night + leave + absent;

            if (totalEnteredDays != daysInMonth) {
                JOptionPane.showMessageDialog(this,
                        "Total days (" + totalEnteredDays + ") do not match days in "
                                + payrollMonth + " (" + daysInMonth + ").",
                        "Invalid Attendance",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            //validation for duplicate record
            ResultSet rsCheck = MySQL.execute(
                    "SELECT id FROM payroll_records " +
                    "WHERE worker_worker_id = '" + workerId + "' " +
                    "AND date = '" + payrollMonth + "'"
            );

            if (rsCheck.next()) {
                JOptionPane.showMessageDialog(this,
                        "Payroll record for this employee and month already exists.",
                        "Duplicate Record",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String insertQuery =
                    "INSERT INTO payroll_records " +
                    "(worker_worker_id, early_morning, day_shift, evening, night, leave_days, absent_days, date) " +
                    "VALUES ('" + workerId + "', " +
                    early + ", " + day + ", " + evening + ", " + night + ", " +
                    leave + ", " + absent + ", '" + payrollMonth + "')";

            MySQL.execute(insertQuery);

            JOptionPane.showMessageDialog(this,
                    "Payroll attendance record added successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            reset();
            loadHRPayrollTable(null, null, null, null);

        } catch (NumberFormatException e) {
            logger.warning("Invalid numeric input: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Please enter valid numeric values for all day fields.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            logger.severe("Error while adding payroll record: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Error while adding payroll record: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        MonthlyFilterComboBox = new javax.swing.JComboBox<>();
        jLabel14 = new javax.swing.JLabel();
        YearSpinner = new javax.swing.JSpinner();
        FilterPayButton = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jButton3 = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        daylabel = new javax.swing.JLabel();
        PayrollMonthTextField = new javax.swing.JTextField();
        nightLabel = new javax.swing.JLabel();
        morninglabel = new javax.swing.JLabel();
        eveningLabel = new javax.swing.JLabel();
        leaveLabel = new javax.swing.JLabel();
        absentLabel = new javax.swing.JLabel();
        FilterBtn = new javax.swing.JButton();
        jComboBox2 = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        morningTextField = new javax.swing.JTextField();
        dayTextField = new javax.swing.JTextField();
        eveningTextField = new javax.swing.JTextField();
        nightTextField = new javax.swing.JTextField();
        absentTextField = new javax.swing.JTextField();
        LeaveTextField = new javax.swing.JTextField();
        jComboBox3 = new javax.swing.JComboBox<>();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setLayout(new java.awt.BorderLayout());

        jPanel3.setPreferredSize(new java.awt.Dimension(1000, 50));

        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resources/images/close.png"))); // NOI18N
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("Payroll Management");

        jLabel12.setText("Month :");

        MonthlyFilterComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select" }));
        MonthlyFilterComboBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MonthlyFilterComboBoxActionPerformed(evt);
            }
        });

        jLabel14.setText("Year:");

        FilterPayButton.setText("Filter");
        FilterPayButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                FilterPayButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 318, Short.MAX_VALUE)
                .addComponent(jLabel12)
                .addGap(18, 18, 18)
                .addComponent(MonthlyFilterComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel14)
                .addGap(18, 18, 18)
                .addComponent(YearSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addComponent(FilterPayButton, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(13, 13, 13))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(YearSpinner)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel12)
                                .addComponent(MonthlyFilterComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel14)
                                .addComponent(FilterPayButton))
                            .addComponent(jLabel1)
                            .addComponent(jButton1))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        add(jPanel3, java.awt.BorderLayout.PAGE_START);

        jPanel2.setPreferredSize(new java.awt.Dimension(250, 500));

        jButton3.setText("Add Record");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jLabel6.setText("Department :");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });

        jLabel2.setText("Worker Name :");

        jLabel3.setText("Position :");

        daylabel.setText("Day");

        PayrollMonthTextField.setEditable(false);

        nightLabel.setText("Night");

        morninglabel.setText("Early Morning:");

        eveningLabel.setText("Evening");

        leaveLabel.setText("Leave");

        absentLabel.setText("Absent");

        FilterBtn.setText("Filter Records");
        FilterBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                FilterBtnActionPerformed(evt);
            }
        });

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel9.setText("Payroll Month:");

        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select" }));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(FilterBtn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 11, Short.MAX_VALUE)
                        .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel9)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(PayrollMonthTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(morninglabel)
                        .addGap(15, 15, 15)
                        .addComponent(morningTextField))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(daylabel)
                        .addGap(72, 72, 72)
                        .addComponent(dayTextField))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(eveningLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(nightLabel))
                        .addGap(48, 48, 48)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(eveningTextField, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(nightTextField)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(absentLabel)
                            .addComponent(leaveLabel))
                        .addGap(55, 55, 55)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LeaveTextField, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(absentTextField))))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3))
                        .addGap(18, 18, 18)
                        .addComponent(FilterBtn)
                        .addGap(18, 18, 18)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(PayrollMonthTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel9))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(morninglabel)
                            .addComponent(morningTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(daylabel)
                            .addComponent(dayTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(eveningTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(eveningLabel))
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(11, 11, 11)
                        .addComponent(nightTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(nightLabel)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(absentTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(absentLabel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LeaveTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(leaveLabel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 63, Short.MAX_VALUE)
                .addComponent(jButton3)
                .addGap(35, 35, 35))
        );

        add(jPanel2, java.awt.BorderLayout.LINE_START);

        jPanel4.setLayout(new java.awt.BorderLayout());

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "#", "Name", "Department", "Position", "Early Morning", "Day", "Evening", "Night", "Leave", "Absent"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable1MouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(jTable1);
        if (jTable1.getColumnModel().getColumnCount() > 0) {
            jTable1.getColumnModel().getColumn(4).setResizable(false);
            jTable1.getColumnModel().getColumn(5).setResizable(false);
            jTable1.getColumnModel().getColumn(6).setResizable(false);
            jTable1.getColumnModel().getColumn(7).setResizable(false);
            jTable1.getColumnModel().getColumn(8).setResizable(false);
            jTable1.getColumnModel().getColumn(9).setResizable(false);
        }

        jPanel4.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        add(jPanel4, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        this.humanresourceOffice.removePanel();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jTable1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable1MouseClicked
        //        if (jTable1.getSelectedRow() != -1 && evt.getClickCount() == 2) {
        //            jTextField1.setText(String.valueOf(jTable1.getValueAt(jTable1.getSelectedRow(), 0)));
        //            datePicker1.setSelectedDate(LocalDate.parse(String.valueOf(jTable1.getValueAt(jTable1.getSelectedRow(), 1)), DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        //            timePicker1.setSelectedTime(LocalTime.parse(String.valueOf(jTable1.getValueAt(jTable1.getSelectedRow(), 2)), DateTimeFormatter.ofPattern("HH:mm")));
        //            if (jList1.getModel().getSize() == 0) {
        //                String[] strings = String.valueOf(jTable1.getValueAt(jTable1.getSelectedRow(), 3)).split(",");
        //                for (int i = 0; i < strings.length; i++) {
        //                    vector.add(strings[i]);
        //                }
        //                jList1.setListData(vector);
        //            }
        //        }
    }//GEN-LAST:event_jTable1MouseClicked

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        String deptName = jComboBox1.getSelectedItem().toString();
        String deptId = DepartmentMap.get(deptName);
        loadPosition(deptId); 
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void FilterBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_FilterBtnActionPerformed
        String selectedDepartment = (String) jComboBox1.getSelectedItem();
        String selectedPosition = (String) jComboBox2.getSelectedItem();

        String depId = null;
        String posId = null;

        if (selectedDepartment != null && !selectedDepartment.equals("Select")) {
            depId = DepartmentMap.get(selectedDepartment);
        }

        if (selectedPosition != null && !selectedPosition.equals("Select")) {
            posId = PositionMap.get(selectedPosition);
        }

        loadFilteredWorkers(depId, posId);
        loadHRPayrollTable(depId, posId, null, null);
    }//GEN-LAST:event_FilterBtnActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        addPayrollRecord();
        loadHRPayrollTable(null, null, null, null);
    }//GEN-LAST:event_jButton3ActionPerformed

    private void MonthlyFilterComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MonthlyFilterComboBoxActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_MonthlyFilterComboBoxActionPerformed

    private void FilterPayButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_FilterPayButtonActionPerformed

        try {
            String selectedMonth = (String) MonthlyFilterComboBox.getSelectedItem();
            int selectedYear = (Integer) YearSpinner.getValue();  // from spinner

            String selectedDepartment = (String) jComboBox1.getSelectedItem();
            String selectedPosition = (String) jComboBox2.getSelectedItem();

            String depId = null;
            String posId = null;

            if (selectedDepartment != null && !selectedDepartment.equals("Select")) {
                depId = DepartmentMap.get(selectedDepartment);
            }

            if (selectedPosition != null && !selectedPosition.equals("Select")) {
                posId = PositionMap.get(selectedPosition);
            }

            String monthParam = null;
            Integer yearParam = null;

            if (selectedMonth != null && !selectedMonth.equals("Select")) {
                monthParam = selectedMonth;
                yearParam = selectedYear;
            } else {
                yearParam = selectedYear;
            }

            loadHRPayrollTable(depId, posId, monthParam, yearParam);

        } catch (Exception e) {
            logger.severe("Error filtering payroll: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error filtering payroll: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);

        }
    }//GEN-LAST:event_FilterPayButtonActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton FilterBtn;
    private javax.swing.JButton FilterPayButton;
    private javax.swing.JTextField LeaveTextField;
    private javax.swing.JComboBox<String> MonthlyFilterComboBox;
    private javax.swing.JTextField PayrollMonthTextField;
    private javax.swing.JSpinner YearSpinner;
    private javax.swing.JLabel absentLabel;
    private javax.swing.JTextField absentTextField;
    private javax.swing.JTextField dayTextField;
    private javax.swing.JLabel daylabel;
    private javax.swing.JLabel eveningLabel;
    private javax.swing.JTextField eveningTextField;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton3;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel leaveLabel;
    private javax.swing.JTextField morningTextField;
    private javax.swing.JLabel morninglabel;
    private javax.swing.JLabel nightLabel;
    private javax.swing.JTextField nightTextField;
    // End of variables declaration//GEN-END:variables

   private void reset(){
        morningTextField.setText("");
        dayTextField.setText("");
        eveningTextField.setText("");
        nightTextField.setText("");
        LeaveTextField.setText("");
        absentTextField.setText("");
        jComboBox1.setSelectedIndex(0);
        jComboBox2.setSelectedIndex(0);
        jComboBox3.setSelectedIndex(0);
        //MonthlyFilterComboBox.setSelectedIndex(0);
        
    }
    
}
