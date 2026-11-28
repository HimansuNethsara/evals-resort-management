package dto;

import java.util.List;

public class CheckoutInvoiceDTO {

    private int invoiceId;
    private int customerId;
    private String customerName;
    private double roomTotal;
    private double foodTotal;
    private double extraCharges;
    private double discount;
    private double deductions;
    private double total;
    private List<RoomListDTO> roomList;
    private List<FoodListDTO> foodList;

    public CheckoutInvoiceDTO() {
    }

    public CheckoutInvoiceDTO(int invoiceId, int customerId, String customerName, double roomTotal, double foodTotal, double extraCharges, double discount, double deductions, double total, List<RoomListDTO> roomList, List<FoodListDTO> foodList) {
        this.invoiceId = invoiceId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.roomTotal = roomTotal;
        this.foodTotal = foodTotal;
        this.extraCharges = extraCharges;
        this.discount = discount;
        this.deductions = deductions;
        this.total = total;
        this.roomList = roomList;
        this.foodList = foodList;
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public double getRoomTotal() {
        return roomTotal;
    }

    public double getFoodTotal() {
        return foodTotal;
    }

    public double getExtraCharges() {
        return extraCharges;
    }

    public double getDiscount() {
        return discount;
    }

    public double getDeductions() {
        return deductions;
    }

    public double getTotal() {
        return total;
    }

    public List<RoomListDTO> getRoomList() {
        return roomList;
    }

    public List<FoodListDTO> getFoodList() {
        return foodList;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setRoomTotal(double roomTotal) {
        this.roomTotal = roomTotal;
    }

    public void setFoodTotal(double foodTotal) {
        this.foodTotal = foodTotal;
    }

    public void setExtraCharges(double extraCharges) {
        this.extraCharges = extraCharges;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public void setDeductions(double deductions) {
        this.deductions = deductions;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public void setRoomList(List<RoomListDTO> roomList) {
        this.roomList = roomList;
    }

    public void setFoodList(List<FoodListDTO> foodList) {
        this.foodList = foodList;
    }

}
