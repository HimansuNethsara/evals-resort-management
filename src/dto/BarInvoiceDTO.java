package dto;

import java.util.List;

public class BarInvoiceDTO {

    private int barInvoiceId;
    private List<DrinkListDTO> drinkList;
    private double total;

    public BarInvoiceDTO() {
    }

    public BarInvoiceDTO(int barInvoiceId, List<DrinkListDTO> drinkList, double total) {
        this.barInvoiceId = barInvoiceId;
        this.drinkList = drinkList;
        this.total = total;
    }

    public int getBarInvoiceId() {
        return barInvoiceId;
    }

    public void setBarInvoiceId(int barInvoiceId) {
        this.barInvoiceId = barInvoiceId;
    }

    public List<DrinkListDTO> getDrinkList() {
        return drinkList;
    }

    public void setDrinkList(List<DrinkListDTO> drinkList) {
        this.drinkList = drinkList;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

}
