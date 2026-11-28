package dto;

import java.util.List;

public class ReservationInvoiceDTO {

    private int reservationId;
    private List<ReservationFoodListDTO> foodList;
    private double total;

    public ReservationInvoiceDTO() {
    }

    public ReservationInvoiceDTO(int reservationId, List<ReservationFoodListDTO> foodList, double total) {
        this.reservationId = reservationId;
        this.foodList = foodList;
        this.total = total;
    }

    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public List<ReservationFoodListDTO> getFoodList() {
        return foodList;
    }

    public void setFoodList(List<ReservationFoodListDTO> foodList) {
        this.foodList = foodList;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

}
