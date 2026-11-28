package dto;

import java.util.Date;

public class WorkerListReportDTO {
    private String workerId;
    private String workerName;
    private String nic;
    private Date registerDate;
    private String position;
    private double basicPay;
    private String status;

    public WorkerListReportDTO() {
    }

    public WorkerListReportDTO(String workerId, String workerName, String nic, Date registerDate, String position, double basicPay, String status) {
        this.workerId = workerId;
        this.workerName = workerName;
        this.nic = nic;
        this.registerDate = registerDate;
        this.position = position;
        this.basicPay = basicPay;
        this.status = status;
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

    public String getNic() {
        return nic;
    }

    public void setNic(String nic) {
        this.nic = nic;
    }

    public Date getRegisterDate() {
        return registerDate;
    }

    public void setRegisterDate(Date registerDate) {
        this.registerDate = registerDate;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public double getBasicPay() {
        return basicPay;
    }

    public void setBasicPay(double basicPay) {
        this.basicPay = basicPay;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    
}
