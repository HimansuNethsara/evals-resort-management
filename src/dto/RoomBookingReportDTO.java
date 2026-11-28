package dto;

import java.util.Date;
import java.util.List;

public class RoomBookingReportDTO {

    private Date startDate;
    private Date endDate;
    private int totalGuests;
    private int totalRoomsBooked;
    private double totalEarnings;
    private List<BookedRoomListDTO> roomList;

    public RoomBookingReportDTO() {
    }

    public RoomBookingReportDTO(Date startDate, Date endDate, int totalGuests, int totalRoomsBooked, double totalEarnings, List<BookedRoomListDTO> roomList) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalGuests = totalGuests;
        this.totalRoomsBooked = totalRoomsBooked;
        this.totalEarnings = totalEarnings;
        this.roomList = roomList;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public int getTotalGuests() {
        return totalGuests;
    }

    public void setTotalGuests(int totalGuests) {
        this.totalGuests = totalGuests;
    }

    public int getTotalRoomsBooked() {
        return totalRoomsBooked;
    }

    public void setTotalRoomsBooked(int totalRoomsBooked) {
        this.totalRoomsBooked = totalRoomsBooked;
    }

    public double getTotalEarnings() {
        return totalEarnings;
    }

    public void setTotalEarnings(double totalEarnings) {
        this.totalEarnings = totalEarnings;
    }

    public List<BookedRoomListDTO> getRoomList() {
        return roomList;
    }

    public void setRoomList(List<BookedRoomListDTO> roomList) {
        this.roomList = roomList;
    }

}
