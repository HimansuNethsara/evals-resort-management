package dto;

import java.util.Date;

public class AttendanceReportDTO {

    private String workerId;
    private String workerName;
    private String workerPosition;
    private String department;
    private Date startTime;
    private Date endTime;
    private String shift;

    public AttendanceReportDTO() {
    }

    public AttendanceReportDTO(String workerId, String workerName, String workerPosition, String department, Date startTime, Date endDate, String shift) {
        this.workerId = workerId;
        this.workerName = workerName;
        this.workerPosition = workerPosition;
        this.department = department;
        this.startTime = startTime;
        this.endTime = endDate;
        this.shift = shift;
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

    public String getWorkerPosition() {
        return workerPosition;
    }

    public void setWorkerPosition(String workerPosition) {
        this.workerPosition = workerPosition;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

}
