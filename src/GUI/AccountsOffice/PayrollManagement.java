package GUI.AccountsOffice;

import dto.PayrollReportDTO;
import util.MySQL;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;
import java.util.logging.Logger;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import util.JasperReportGenerator;
import util.SystemLogger;

public class PayrollManagement extends javax.swing.JPanel {

    private AccountsOffice accountsOffice;
    
    private static final Logger logger = SystemLogger.getLogger();
    
    private static HashMap<String,String> DepartmentMap = new HashMap<>();
    private static HashMap<String,String> PositionMap = new HashMap<>();
    private static HashMap<String, String> WorkerMap = new HashMap<>();

    
    private enum Month {
        JANUARY, FEBRUARY, MARCH, APRIL, MAY, JUNE,
        JULY, AUGUST, SEPTEMBER, OCTOBER, NOVEMBER, DECEMBER
    }

    public PayrollManagement(AccountsOffice accountsOffice) {
        initComponents();        
        this.accountsOffice = accountsOffice;
        
        loadDepartment();        
        loadPosition(null); 
        loadSalarySummary(null, null, null, null);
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
    
    private void loadAttendanceForWorker() {
        try {
            String workerName = (String) jComboBox3.getSelectedItem();
            String payrollMonth = PayrollMonthTextField.getText(); // e.g. "September 2025"

            if (workerName == null || workerName.equals("Select")) {
                reset();
                return;
            }

            String workerId = WorkerMap.get(workerName);

            String query =
                    "SELECT early_morning, day_shift, evening, night, leave_days, absent_days " +
                    "FROM payroll_records " +
                    "WHERE worker_worker_id = '" + workerId + "' " +
                    "AND date = '" + payrollMonth + "'";

            ResultSet rs = MySQL.execute(query);

            if (rs.next()) {
                morningTextField.setText(rs.getString("early_morning"));
                dayTextField.setText(rs.getString("day_shift"));
                eveningTextField.setText(rs.getString("evening"));
                nightTextField.setText(rs.getString("night"));
                leaveTextField.setText(rs.getString("leave_days"));
                absentTextField.setText(rs.getString("absent_days"));
            } else {
                reset();
                JOptionPane.showMessageDialog(this,
                        "No HR attendance record found for this employee in " + payrollMonth,
                        "No Data", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (Exception e) {
            logger.severe("Failed to load attendance: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Error loading attendance data",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSalarySummary(String departmentId, String positionId, String month, Integer year) {
        try {
            String query = "SELECT w.worker_id AS worker_id, w.name AS worker_name, " +
                    "d.department_name AS department_name, pos.position_name AS position_name, " +
                    "pr.basic_pay, pr.allowances, pr.deduction, pr.net_pay, pr.date " +
                    "FROM payroll_records pr " +
                    "JOIN worker w ON pr.worker_worker_id = w.worker_id " +
                    "JOIN position pos ON w.position_id = pos.position_id " +
                    "JOIN department d ON pos.department_id = d.department_id";

            List<String> conditions = new ArrayList<>();

            if (departmentId != null && !departmentId.isEmpty()) {
                conditions.add("d.department_id = '" + departmentId + "'");
            }

            if (positionId != null && !positionId.isEmpty()) {
                conditions.add("pos.position_id = '" + positionId + "'");
            }

            if (month != null && !month.equals("Select") && year != null) {
                conditions.add("pr.date = '" + month + " " + year + "'");
            } else if ((month == null || month.equals("Select")) && year != null) {
                conditions.add("pr.date LIKE '%" + year + "'");
            }

            if (!conditions.isEmpty()) {
                query += " WHERE " + String.join(" AND ", conditions);
            }

            ResultSet rs = util.MySQL.execute(query);
            DefaultTableModel dtm = (DefaultTableModel) jTable2.getModel();
            dtm.setRowCount(0);

            int count = 0;
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("worker_id"));          
                row.add(rs.getString("worker_name"));        
                row.add(rs.getString("department_name"));    
                row.add(rs.getString("position_name"));      
                row.add(rs.getDouble("basic_pay"));          
                row.add(rs.getDouble("allowances"));         
                row.add(rs.getDouble("deduction"));          
                row.add(rs.getDouble("net_pay"));            
                dtm.addRow(row);
                count++;
            }

            logger.info("Loaded " + count + " filtered payroll record(s).");

        } catch (Exception e) {
            logger.severe("Failed to load filtered Salary Summary: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Failed to load Payroll details", "Error", JOptionPane.ERROR_MESSAGE);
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

            String positionId = PositionMap.get(positionName);
            String workerId = WorkerMap.get(workerName);

            // Check if record exists for worker + month
            String existQuery =
                    "SELECT id, basic_pay, allowances, deduction, net_pay " +
                    "FROM payroll_records " +
                    "WHERE worker_worker_id = '" + workerId + "' " +
                    "AND date = '" + payrollMonth + "'";

            ResultSet existRs = MySQL.execute(existQuery);

            boolean recordExists = false;
            boolean payrollAlreadyGenerated = false;

            if (existRs.next()) {
                recordExists = true;
                payrollAlreadyGenerated =
                        existRs.getObject("basic_pay") != null &&
                        existRs.getObject("allowances") != null &&
                        existRs.getObject("deduction") != null &&
                        existRs.getObject("net_pay") != null;
            }

            // If payroll already generated → block
            if (payrollAlreadyGenerated) {
                JOptionPane.showMessageDialog(this,
                        "Payroll already generated for this employee for " + payrollMonth,
                        "Duplicate Payroll", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int early = Integer.parseInt(morningTextField.getText());
            int day = Integer.parseInt(dayTextField.getText());
            int evening = Integer.parseInt(eveningTextField.getText());
            int night = Integer.parseInt(nightTextField.getText());
            int leave = Integer.parseInt(leaveTextField.getText());
            int absent = Integer.parseInt(absentTextField.getText());

            double basicPay = 0;
            ResultSet rs = MySQL.execute(
                    "SELECT basic_pay FROM position WHERE position_id = '" + positionId + "'"
            );
            if (rs.next()) {
                basicPay = rs.getDouble("basic_pay");
            }

            int totalShifts = early + day + evening + night;
            int totalLeaves = leave + absent;

            double allowance = totalShifts * 500.0;
            double deduction = totalLeaves * 300.0;
            double netPay = basicPay + allowance - deduction;

            String sql;

            // UPDATE existing HR record OR INSERT new one
            if (recordExists) {

                sql = "UPDATE payroll_records SET " +
                      "basic_pay = " + basicPay + ", " +
                      "allowances = " + allowance + ", " +
                      "deduction = " + deduction + ", " +
                      "net_pay = " + netPay + " " +
                      "WHERE worker_worker_id = '" + workerId + "' " +
                      "AND date = '" + payrollMonth + "'";

            } else {

                sql = "INSERT INTO payroll_records " +
                      "(worker_worker_id, early_morning, day_shift, evening, night, " +
                      "leave_days, absent_days, basic_pay, allowances, deduction, net_pay, date) VALUES (" +
                      "'" + workerId + "', " + early + ", " + day + ", " + evening + ", " + night + ", " +
                      leave + ", " + absent + ", " + basicPay + ", " + allowance + ", " +
                      deduction + ", " + netPay + ", '" + payrollMonth + "')";
            }

            MySQL.execute(sql);

            JOptionPane.showMessageDialog(this,
                    "Payroll generated successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            reset();
            loadSalarySummary(null, null, null, null);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Invalid attendance values.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            logger.severe("Error while adding payroll record: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Error while generating payroll: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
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
        MonthlyFilterComboBox = new javax.swing.JComboBox<>();
        jLabel12 = new javax.swing.JLabel();
        YearSpinner = new javax.swing.JSpinner();
        jLabel14 = new javax.swing.JLabel();
        FilterPayButton = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jButton6 = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        morningTextField = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        dayTextField = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        eveningTextField = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        nightTextField = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        leaveTextField = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        absentTextField = new javax.swing.JTextField();
        jButton7 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jComboBox2 = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        jButton8 = new javax.swing.JButton();
        jComboBox3 = new javax.swing.JComboBox<>();
        jLabel13 = new javax.swing.JLabel();
        PayrollMonthTextField = new javax.swing.JTextField();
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
        jLabel1.setText("Payroll Management & Salary Summary");

        MonthlyFilterComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select" }));
        MonthlyFilterComboBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MonthlyFilterComboBoxActionPerformed(evt);
            }
        });

        jLabel12.setText("Month :");

        jLabel14.setText("Year:");

        FilterPayButton.setText("Filter");
        FilterPayButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                FilterPayButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 209, Short.MAX_VALUE)
                .addComponent(jLabel12)
                .addGap(18, 18, 18)
                .addComponent(MonthlyFilterComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel14)
                .addGap(18, 18, 18)
                .addComponent(YearSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addComponent(FilterPayButton, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(13, 13, 13))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton3)
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(YearSpinner)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(jLabel12)
                            .addComponent(MonthlyFilterComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel14)
                            .addComponent(FilterPayButton))))
                .addGap(14, 14, 14))
        );

        add(jPanel5, java.awt.BorderLayout.PAGE_START);

        jPanel1.setPreferredSize(new java.awt.Dimension(300, 500));

        jButton6.setText("Add Payroll Record");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        jLabel5.setText("Early Morning Days :");

        morningTextField.setEditable(false);

        jLabel6.setText("Day Shift Days :");

        dayTextField.setEditable(false);

        jLabel7.setText("Evening Shift Days :");

        eveningTextField.setEditable(false);

        jLabel8.setText("Night Shift Days :");

        nightTextField.setEditable(false);

        jLabel9.setText("Leave Days :");

        leaveTextField.setEditable(false);

        jLabel10.setText("Absent Days :");

        absentTextField.setEditable(false);

        jButton7.setText("Filter Records");
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        jLabel2.setText("Deprtments :");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3" }));
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });

        jLabel3.setText("Position :");

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3" }));
        jComboBox2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox2ActionPerformed(evt);
            }
        });

        jLabel11.setText("Worker Name :");

        jButton8.setText("Generate Summary Report");
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });

        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select" }));
        jComboBox3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox3ActionPerformed(evt);
            }
        });

        jLabel13.setText("Payroll Month:");

        PayrollMonthTextField.setEditable(false);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(43, 43, 43))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jButton8, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton6, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addContainerGap())
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(dayTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel7)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(eveningTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel8)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(nightTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel9)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(leaveTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel10)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(absentTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addGap(18, 18, 18)
                                .addComponent(morningTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                    .addComponent(jLabel11)
                                    .addGap(169, 169, 169))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addGap(126, 126, 126)
                                    .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel13)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(PayrollMonthTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 46, Short.MAX_VALUE))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton7)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(PayrollMonthTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(morningTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(dayTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(eveningTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(nightTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(leaveTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(absentTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 90, Short.MAX_VALUE)
                .addComponent(jButton6)
                .addGap(18, 18, 18)
                .addComponent(jButton8)
                .addGap(25, 25, 25))
        );

        add(jPanel1, java.awt.BorderLayout.LINE_START);

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "#", "Name", "Department", "Position", "Basic Pay", "Allowances", "Deductions", "Net Pay"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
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
        this.accountsOffice.removePanel();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        addPayrollRecord();
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jComboBox2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox2ActionPerformed
    }//GEN-LAST:event_jComboBox2ActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        String deptName = jComboBox1.getSelectedItem().toString();
        String deptId = DepartmentMap.get(deptName);
        loadPosition(deptId); 
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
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

        loadSalarySummary(depId, posId, null, null);
        loadFilteredWorkers(depId, posId);
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        try {
            DefaultTableModel dtm = (DefaultTableModel) jTable2.getModel();
            List<PayrollReportDTO> payrollList = new ArrayList<>();

            double totalExpenses = 0;

            for (int i = 0; i < dtm.getRowCount(); i++) {

                PayrollReportDTO dto = new PayrollReportDTO(
                    i + 1, 
                    new java.util.Date(),
                    dtm.getValueAt(i, 0).toString(), 
                    dtm.getValueAt(i, 1).toString(), 
                    dtm.getValueAt(i, 3).toString(), 
                    Double.parseDouble(dtm.getValueAt(i, 4).toString()), 
                    Double.parseDouble(dtm.getValueAt(i, 5).toString()), 
                    Double.parseDouble(dtm.getValueAt(i, 6).toString()), 
                    Double.parseDouble(dtm.getValueAt(i, 7).toString())  
                );

                payrollList.add(dto);
                totalExpenses += dto.getNetPay();
            }

            JasperReportGenerator JRG = new JasperReportGenerator();
            JRG.printPayrollReport(payrollList, totalExpenses);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to print payroll report", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_jButton8ActionPerformed

    private void MonthlyFilterComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MonthlyFilterComboBoxActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_MonthlyFilterComboBoxActionPerformed

    private void FilterPayButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_FilterPayButtonActionPerformed
                                     
        try {
            String selectedMonth = (String) MonthlyFilterComboBox.getSelectedItem();
            Integer selectedYear = (Integer) YearSpinner.getValue();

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

            if (!"Select".equals(selectedMonth) && selectedYear == null) {
                JOptionPane.showMessageDialog(this,
                        "Please select a year when filtering by month.",
                        "Invalid Filter", JOptionPane.WARNING_MESSAGE);
                return;
            }

            loadSalarySummary(depId, posId, selectedMonth, selectedYear);

        } catch (Exception e) {
            logger.severe("Error filtering payroll: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Error filtering payroll: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        
    }//GEN-LAST:event_FilterPayButtonActionPerformed

    private void jComboBox3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox3ActionPerformed
        loadAttendanceForWorker();
    }//GEN-LAST:event_jComboBox3ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton FilterPayButton;
    private javax.swing.JComboBox<String> MonthlyFilterComboBox;
    private javax.swing.JTextField PayrollMonthTextField;
    private javax.swing.JSpinner YearSpinner;
    private javax.swing.JTextField absentTextField;
    private raven.datetime.component.date.DatePicker datePicker1;
    private raven.datetime.component.date.DatePicker datePicker2;
    private javax.swing.JTextField dayTextField;
    private javax.swing.JTextField eveningTextField;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTextField leaveTextField;
    private javax.swing.JTextField morningTextField;
    private javax.swing.JTextField nightTextField;
    private raven.datetime.component.time.TimePicker timePicker1;
    private raven.datetime.component.time.TimePicker timePicker2;
    // End of variables declaration//GEN-END:variables

    private void reset(){
        morningTextField.setText("");
        dayTextField.setText("");
        eveningTextField.setText("");
        nightTextField.setText("");
        leaveTextField.setText("");
        absentTextField.setText("");
        jComboBox1.setSelectedIndex(0);
        jComboBox2.setSelectedIndex(0);
        jComboBox3.setSelectedIndex(0);
        MonthlyFilterComboBox.setSelectedIndex(0);
        
    }
    
}

