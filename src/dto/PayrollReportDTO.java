package dto;

import java.util.Date;

public class PayrollReportDTO {
    private int payId;
    private Date payDate;
    private String workerId;
    private String workerName;
    private String workerPosition;
    private double basicPay;
    private double allowance;
    private double deductions;
    private double netPay;

    public PayrollReportDTO() {
    }

    public PayrollReportDTO(int payId, Date payDate, String workerId, String workerName, String workerPosition, double basicPay, double allowance, double deductions, double netPay) {
        this.payId = payId;
        this.payDate = payDate;
        this.workerId = workerId;
        this.workerName = workerName;
        this.workerPosition = workerPosition;
        this.basicPay = basicPay;
        this.allowance = allowance;
        this.deductions = deductions;
        this.netPay = netPay;
    }

    public int getPayId() {
        return payId;
    }

    public void setPayId(int payId) {
        this.payId = payId;
    }

    public Date getPayDate() {
        return payDate;
    }

    public void setPayDate(Date payDate) {
        this.payDate = payDate;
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

    public double getBasicPay() {
        return basicPay;
    }

    public void setBasicPay(double basicPay) {
        this.basicPay = basicPay;
    }

    public double getAllowance() {
        return allowance;
    }

    public void setAllowance(double allowance) {
        this.allowance = allowance;
    }

    public double getDeductions() {
        return deductions;
    }

    public void setDeductions(double deductions) {
        this.deductions = deductions;
    }

    public double getNetPay() {
        return netPay;
    }

    public void setNetPay(double netPay) {
        this.netPay = netPay;
    }
    
    
}
