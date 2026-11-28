package dto;

import java.util.Date;

public class FoodListDTO {

    private int orderId;
    private Date requestedTime;
    private String status;
    private double total;

    public FoodListDTO() {
    }

    public FoodListDTO(int orderId, Date requestedTime, String status, double total) {
        this.orderId = orderId;
        this.requestedTime = requestedTime;
        this.status = status;
        this.total = total;
    }

    public int getOrderId() {
        return orderId;
    }

    public Date getRequestedTime() {
        return requestedTime;
    }

    public String getStatus() {
        return status;
    }

    public double getTotal() {
        return total;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public void setRequestedTime(Date requestedTime) {
        this.requestedTime = requestedTime;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setTotal(double total) {
        this.total = total;
    }
}
