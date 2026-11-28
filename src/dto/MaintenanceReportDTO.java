package dto;

import java.util.Date;

public class MaintenanceReportDTO {

    private int maintenanceId;
    private int guestId;
    private String GuestName;
    private String jobDescription;
    private String workerId;
    private String workerName;
    private Date requestDate;
    private Date compleateDate;
    private String status;

    public MaintenanceReportDTO() {
    }

    public MaintenanceReportDTO(int maintenanceId, int guestId, String GuestName, String jobDescription, String workerId, String workerName, Date requestDate, Date compleateDate, String status) {
        this.maintenanceId = maintenanceId;
        this.guestId = guestId;
        this.GuestName = GuestName;
        this.jobDescription = jobDescription;
        this.workerId = workerId;
        this.workerName = workerName;
        this.requestDate = requestDate;
        this.compleateDate = compleateDate;
        this.status = status;
    }

    public int getMaintenanceId() {
        return maintenanceId;
    }

    public void setMaintenanceId(int maintenanceId) {
        this.maintenanceId = maintenanceId;
    }

    public int getGuestId() {
        return guestId;
    }

    public void setGuestId(int guestId) {
        this.guestId = guestId;
    }

    public String getGuestName() {
        return GuestName;
    }

    public void setGuestName(String GuestName) {
        this.GuestName = GuestName;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public String getWorkerId() {
        return workerId;
    }

    public void setWorkerId(String workerId) {
        this.workerId = workerId;
    }

    public String getWorkerName() {
        return workerName;
    }

    public void setWorkerName(String workerName) {
        this.workerName = workerName;
    }

    public Date getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(Date requestDate) {
        this.requestDate = requestDate;
    }

    public Date getCompleateDate() {
        return compleateDate;
    }

    public void setCompleateDate(Date compleateDate) {
        this.compleateDate = compleateDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}
