package dto;

import java.util.Date;

public class RoomListDTO {

    private int roomId;
    private Date startTime;
    private Date endTime;
    private String numberOfNights;
    private double total;

    public RoomListDTO() {
    }

    public RoomListDTO(int roomId, Date startDate, Date endDate, String numberOfNights, double total) {
        this.roomId = roomId;
        this.startTime = startDate;
        this.endTime = endDate;
        this.numberOfNights = numberOfNights;
        this.total = total;
    }

    public int getRoomId() {
        return roomId;
    }

    public Date getStartTime() {
        return startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public String getNumberOfNights() {
        return numberOfNights;
    }

    public double getTotal() {
        return total;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public void setNumberOfNights(String numberOfNights) {
        this.numberOfNights = numberOfNights;
    }

    public void setTotal(double total) {
        this.total = total;
    }

}
