package GUI.MaintainerOffice;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Vector;
import javax.swing.table.DefaultTableModel;
import util.MySQL;
import java.sql.ResultSet;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class MaintenanceRequests extends javax.swing.JPanel {

    private int currentPage = 0;
    private final int pageSize = 40;
    private List<Vector> allData = new ArrayList<>();

    public MaintenanceRequests() {
        System.out.println("this panel was called within the scroll container");
        initComponents();
        loadData(null);
    }

    private void loadData(Integer id) {
        String query = "SELECT * FROM `maintenance_request`";
        if (id != null) {
            query += "where id=" + id;
        }
        try {

            ResultSet resultSet = MySQL.execute(query);
            allData.clear();
            while (resultSet.next()) {
                int maintenanceId = resultSet.getInt("id");
                String jobDescription = resultSet.getString("job_description");
                String status = resultSet.getString("status");
                int requesterId = resultSet.getInt("guest_guest_id");
                String requesterName = "saman kumara";
                String workerId = resultSet.getString("worker_worker_id");
                String workerName = "kamal kumara";
                Date requestDate = resultSet.getDate("request_date");
                Date compleatedDate = resultSet.getDate("compleated_date");
                System.out.println(maintenanceId + "," + jobDescription + "," + status + "," + requesterId + "," + requestDate + "," + workerId + "," + compleatedDate);

                for (int i = 0; i < 5; i++) {
                    Vector<Object> row = new Vector<>();
                    row.add(maintenanceId);
                    row.add(requesterId);
                    row.add(requesterName);
                    row.add(jobDescription);
                    row.add(workerId);
                    row.add(workerName);
                    row.add(requestDate);
                    row.add(compleatedDate);
                    row.add(status);
                    allData.add(row);
                }
            }

        } catch (Exception ex) {
            System.out.println("loading Maintenance Data failed. Id :" + id);
            ex.printStackTrace();
        }
        loadPage();
    }

    private void loadPage() {
        DefaultTableModel model = (DefaultTableModel) MaintenanceRequestTable.getModel();
        model.setRowCount(0); // clear table

        int start = currentPage * pageSize;
        int end = Math.min(start + pageSize, allData.size());

        for (int i = start; i < end; i++) {
            model.addRow(allData.get(i));
        }
    }

    private void nextPage() {
        if ((currentPage + 1) * pageSize < allData.size()) {
            currentPage++;
            loadPage();
        }
    }

    private void prevPage() {
        if (currentPage > 0) {
            currentPage--;
            loadPage();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        ClosePanelButton = new javax.swing.JButton();
        IdSearchBar = new javax.swing.JTextField();
        SearchButton = new javax.swing.JButton();
        RequestEditButton = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        MaintenanceRequestTable = new javax.swing.JTable();
        NextButton = new javax.swing.JButton();
        PreviousButton = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();

        setPreferredSize(new java.awt.Dimension(1000, 700));
        setLayout(new java.awt.BorderLayout());

        jPanel2.setMaximumSize(new java.awt.Dimension(0, 0));

        jPanel4.setPreferredSize(new java.awt.Dimension(1000, 50));

        ClosePanelButton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resources/images/close.png"))); // NOI18N
        ClosePanelButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ClosePanelButtonActionPerformed(evt);
            }
        });

        IdSearchBar.setText("Enter a maintenance Id");
        IdSearchBar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                IdSearchBarMouseClicked(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                IdSearchBarMouseExited(evt);
            }
        });
        IdSearchBar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                IdSearchBarActionPerformed(evt);
            }
        });

        SearchButton.setText("Search");
        SearchButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SearchButtonActionPerformed(evt);
            }
        });

        RequestEditButton.setText("Add Request");
        RequestEditButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                RequestEditButtonActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("Job Request");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(IdSearchBar, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(SearchButton, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(RequestEditButton, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(50, 50, 50)
                .addComponent(ClosePanelButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(ClosePanelButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(IdSearchBar, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(SearchButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(RequestEditButton)))
                .addContainerGap())
        );

        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane1.setToolTipText("");

        MaintenanceRequestTable.setAutoCreateRowSorter(true);
        MaintenanceRequestTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Maintenance Id", "Requester Id", "Requester Name", "Description", "Worker ID", "Worker Name", "Requested Date", "Completed Date", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Object.class, java.lang.Object.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        MaintenanceRequestTable.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        MaintenanceRequestTable.setMinimumSize(new java.awt.Dimension(400, 600));
        MaintenanceRequestTable.setOpaque(false);
        MaintenanceRequestTable.setRequestFocusEnabled(false);
        MaintenanceRequestTable.setRowSorter(null);
        MaintenanceRequestTable.getTableHeader().setReorderingAllowed(false);
        MaintenanceRequestTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                MaintenanceRequestTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(MaintenanceRequestTable);

        NextButton.setText("Next");
        NextButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                NextButtonActionPerformed(evt);
            }
        });

        PreviousButton.setText("Previous");
        PreviousButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                PreviousButtonActionPerformed(evt);
            }
        });

        jLabel2.setText("Didn't fInd what you were looking for. Look in other pages");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(PreviousButton, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(NextButton, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 600, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(PreviousButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(NextButton, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        add(jPanel2, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void ClosePanelButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ClosePanelButtonActionPerformed
        jPanel2.setVisible(false);
    }//GEN-LAST:event_ClosePanelButtonActionPerformed

    private void RequestEditButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RequestEditButtonActionPerformed
        System.out.println("called add record");
        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        MaintainerDataEntry dialog = new MaintainerDataEntry(parentFrame, true);
        dialog.setLocationRelativeTo(this); // centers it
        dialog.setVisible(true); // show it
    }//GEN-LAST:event_RequestEditButtonActionPerformed

    private void SearchButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SearchButtonActionPerformed
        System.out.println("called search");
        if (IdSearchBar.getText().equals("Enter a maintenance Id")) {
            loadData(null);
        } else {
            loadData(Integer.parseInt(IdSearchBar.getText()));
        }
    }//GEN-LAST:event_SearchButtonActionPerformed

    private void MaintenanceRequestTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_MaintenanceRequestTableMouseClicked
        if (evt.getClickCount() == 2) {
            System.out.println("clicked the table two times");
        } else if (evt.getClickCount() == 3) {
            System.out.println("clicked the table three times");
        } else {
            System.out.println("clicked the table");
        }
    }//GEN-LAST:event_MaintenanceRequestTableMouseClicked

    private void PreviousButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_PreviousButtonActionPerformed
        System.out.println("Called the previous page");
        prevPage();
    }//GEN-LAST:event_PreviousButtonActionPerformed

    private void NextButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NextButtonActionPerformed
        System.out.println("called the next page");
        nextPage();
    }//GEN-LAST:event_NextButtonActionPerformed

    private void IdSearchBarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_IdSearchBarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_IdSearchBarActionPerformed

    private void IdSearchBarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_IdSearchBarMouseClicked
        if (IdSearchBar.getText().equals("Enter a maintenance Id")) {
            IdSearchBar.setText("");
        }
    }//GEN-LAST:event_IdSearchBarMouseClicked

    private void IdSearchBarMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_IdSearchBarMouseExited
        if (IdSearchBar.getText().isBlank()) {
            IdSearchBar.setText("Enter a maintenance Id");
        }
        IdSearchBar.transferFocus();
    }//GEN-LAST:event_IdSearchBarMouseExited


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton ClosePanelButton;
    private javax.swing.JTextField IdSearchBar;
    private javax.swing.JTable MaintenanceRequestTable;
    private javax.swing.JButton NextButton;
    private javax.swing.JButton PreviousButton;
    private javax.swing.JButton RequestEditButton;
    private javax.swing.JButton SearchButton;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
