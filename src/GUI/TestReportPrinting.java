package GUI;

import util.JasperReportGenerator;
import dto.*;
import java.util.*;
import net.sf.jasperreports.engine.JRException;

public class TestReportPrinting {

    public static void main(String[] args) throws JRException {
        TestReportPrinting invoiceReport = new TestReportPrinting();
        invoiceReport.testAttendenceReportPrinting();
        invoiceReport.testBarInvoicePrinting();
        invoiceReport.testCustomerInvoicePrinting();
        invoiceReport.testMaintenanceReportPrinting();
        invoiceReport.testPayrollReportPrinting();
        invoiceReport.testReservationInvoicePrinting();
        invoiceReport.testWorkerListReportPrinting();
        invoiceReport.testRoomBookingReportPrinting();
    }

    public void testCustomerInvoicePrinting() throws JRException {
        List<RoomListDTO> rooms = new ArrayList<RoomListDTO>();
        List<FoodListDTO> foods = new ArrayList<FoodListDTO>();
        for (int i = 0; i < 10; i++) {
            foods.add(new FoodListDTO(1001, new Date(), "payed", 200.00));
            rooms.add(new RoomListDTO(10020, new Date(), new Date(), "5 nights", 5000.00));
        }
        CheckoutInvoiceDTO invoice = new CheckoutInvoiceDTO(0, 0, "Saman Kumara", 0.00, 0.00, 0.00, 0.00, 0.00, 0.00, rooms, foods);
        new JasperReportGenerator().printCustomerInvoice(invoice);
    }

    public void testBarInvoicePrinting() throws JRException {
        List<DrinkListDTO> drinkList = new ArrayList<DrinkListDTO>();
        for (int i = 0; i < 10; i++) {
            drinkList.add(new DrinkListDTO(1, "water", 5, 1000));
        }
        BarInvoiceDTO barInvoice = new BarInvoiceDTO(100, drinkList, 10000);
        new JasperReportGenerator().printBarInvoice(barInvoice);
    }

    public void testReservationInvoicePrinting() throws JRException {
        List<ReservationFoodListDTO> reservationFoodList = new ArrayList<ReservationFoodListDTO>();
        for (int i = 0; i < 10; i++) {
            reservationFoodList.add(new ReservationFoodListDTO(1, "cake", 1, 2000));
        }
        ReservationInvoiceDTO reservationInvoice = new ReservationInvoiceDTO(1001, reservationFoodList, 50000);
        new JasperReportGenerator().printReservationInvoice(reservationInvoice);
    }

    public void testMaintenanceReportPrinting() throws JRException {
        String jibarish = "wada thama";
        MaintenanceReportDTO maintenanceReport = new MaintenanceReportDTO(01, 1001, "pagaya", jibarish, "haf1fakfkl1", "httige Putha", new Date(), new Date(), "thama wada pago");
        new JasperReportGenerator().printMaintenanceReport(maintenanceReport);
    }

    public void testAttendenceReportPrinting() throws JRException {
        List<AttendanceReportDTO> attendanceReport = new ArrayList<AttendanceReportDTO>();
        for (int i = 0; i < 35; i++) {
            attendanceReport.add(new AttendanceReportDTO("1023adjfa", "PAGAYA", "MANAGER", "TRANSFORMERS", new Date(), new Date(), "MORNING"));
        }
        new JasperReportGenerator().printAttendenceReport(attendanceReport);
    }

    public void testPayrollReportPrinting() throws JRException {
        List<PayrollReportDTO> payrolls = new ArrayList<PayrollReportDTO>();
        for (int i = 0; i < 100; i++) {
            payrolls.add(new PayrollReportDTO(101, new Date(), "heeei1234", "saman kumara", "toilet cleaner", 1000000, 20000000, 0, 1000000000));
        }
        new JasperReportGenerator().printPayrollReport(payrolls, 1000000000000000.00);
    }

    public void testWorkerListReportPrinting() throws JRException {
        List<WorkerListReportDTO> workerList = new ArrayList<WorkerListReportDTO>();
        for (int i = 0; i < 50; i++) {
            workerList.add(new WorkerListReportDTO("hw1111003", "Saman kumara", "20050888822", new Date(), "ceo", 999999999, "legendary"));
        }
        new JasperReportGenerator().printWorkerListReport(workerList);
    }

    public void testRoomBookingReportPrinting() throws JRException {
        List<BookedRoomListDTO> roomList = new ArrayList<BookedRoomListDTO>();
        for (int i = 0; i < 60; i++) {
            roomList.add(new BookedRoomListDTO(101, 205, new Date(), new Date(), 10000));
        }
        new JasperReportGenerator().printRoomBookingReport(new RoomBookingReportDTO(new Date(), new Date(), 1000, 1000, 10000, roomList));
    }
}
