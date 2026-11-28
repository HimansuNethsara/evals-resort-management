package util;

import dto.*;
import java.util.ArrayList;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;
import java.util.HashMap;
import java.util.List;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.util.JRLoader;

public class JasperReportGenerator {

    private static final String REPORT_PATH = "C:\\Users\\User\\Documents\\JavaProjects\\EvalsResort\\src\\Resources\\reports\\";
    private static final String LOGO_PATH = "C:\\Users\\User\\Documents\\JavaProjects\\EvalsResort\\src\\Resources\\images\\EvalsLogoSeeThrough.png";

    public void printCustomerInvoice(CheckoutInvoiceDTO invoiceData) throws JRException {
        JasperReport jasperReport = (JasperReport) JRLoader.loadObjectFromFile(REPORT_PATH + "CheckoutInvoice.jasper");

        List<CheckoutInvoiceDTO> invoiceList = new ArrayList<CheckoutInvoiceDTO>();
        invoiceList.add(invoiceData);
        List<RoomListDTO> roomList = invoiceData.getRoomList();
        List<FoodListDTO> foodList = invoiceData.getFoodList();
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(invoiceList);
        JRBeanCollectionDataSource roomDataSource = new JRBeanCollectionDataSource(roomList);
        JRBeanCollectionDataSource foodDataSource = new JRBeanCollectionDataSource(foodList);

        try {
            HashMap<String, Object> reportParams = new HashMap<String, Object>();
            reportParams.put("ROOMLIST_DATA", roomDataSource);
            reportParams.put("FOODLIST_DATA", foodDataSource);
            reportParams.put("LOGO_PATH", LOGO_PATH);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, reportParams, dataSource);
            JasperViewer.viewReport(jasperPrint, false);
        } catch (JRException ex) {
            ex.printStackTrace();
        }
    }

    public void printBarInvoice(BarInvoiceDTO barInvoice) throws JRException {
        JasperReport jasperReport = (JasperReport) JRLoader.loadObjectFromFile(REPORT_PATH + "BarInvoice.jasper");
        JREmptyDataSource dataSource = new JREmptyDataSource();
        JRBeanCollectionDataSource drinkList = new JRBeanCollectionDataSource(barInvoice.getDrinkList());

        try {
            HashMap<String, Object> reportParams = new HashMap<String, Object>();
            reportParams.put("BAR_INVOICE_ID", barInvoice.getBarInvoiceId());
            reportParams.put("TOTAL", barInvoice.getTotal());
            reportParams.put("BEVERAGELIST_DATA", drinkList);
            reportParams.put("LOGO_PATH", LOGO_PATH);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, reportParams, dataSource);
            JasperViewer.viewReport(jasperPrint, false);
        } catch (JRException ex) {
            ex.printStackTrace();
        }
    }

    public void printReservationInvoice(ReservationInvoiceDTO invoiceData) throws JRException {
        JasperReport jasperReport = (JasperReport) JRLoader.loadObjectFromFile(REPORT_PATH + "ReservationInvoice.jasper");

        List<ReservationFoodListDTO> foodList = invoiceData.getFoodList();
        JREmptyDataSource dataSource = new JREmptyDataSource();
        JRBeanCollectionDataSource foodDataSource = new JRBeanCollectionDataSource(foodList);

        try {
            HashMap<String, Object> reportParams = new HashMap<String, Object>();
            reportParams.put("RESERVATION_ID", invoiceData.getReservationId());
            reportParams.put("TOTAL", invoiceData.getTotal());
            reportParams.put("FOODLIST_DATA", foodDataSource);
            reportParams.put("LOGO_PATH", LOGO_PATH);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, reportParams, dataSource);
            JasperViewer.viewReport(jasperPrint, false);
        } catch (JRException ex) {
            ex.printStackTrace();
        }
    }

    public void printMaintenanceReport(MaintenanceReportDTO maintenanceReportData) throws JRException {
        JasperReport jasperReport = (JasperReport) JRLoader.loadObjectFromFile(REPORT_PATH + "MaintenanceReport.jasper");
        JREmptyDataSource dataSource = new JREmptyDataSource();

        try {
            HashMap<String, Object> reportParams = new HashMap<String, Object>();
            reportParams.put("MAINTENANCE_ID", maintenanceReportData.getMaintenanceId());
            reportParams.put("GUEST_ID", maintenanceReportData.getGuestId());
            reportParams.put("GUEST_NAME", maintenanceReportData.getGuestName());
            reportParams.put("JOB_DESCRIPTION", maintenanceReportData.getJobDescription());
            reportParams.put("WORKER_ID", maintenanceReportData.getWorkerId());
            reportParams.put("WORKER_NAME", maintenanceReportData.getWorkerName());
            reportParams.put("REQUEST_DATE", maintenanceReportData.getRequestDate());
            reportParams.put("COMPLETED_DATE", maintenanceReportData.getCompleateDate());
            reportParams.put("STATUS", maintenanceReportData.getStatus());
            reportParams.put("LOGO_PATH", LOGO_PATH);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, reportParams, dataSource);
            JasperViewer.viewReport(jasperPrint, false);
        } catch (JRException ex) {
            ex.printStackTrace();
        }
    }

    public void printAttendenceReport(List<AttendanceReportDTO> attendanceReport) throws JRException {
        JasperReport jasperReport = (JasperReport) JRLoader.loadObjectFromFile(REPORT_PATH + "AttendanceReport.jasper");

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(attendanceReport);

        try {
            HashMap<String, Object> reportParams = new HashMap<String, Object>();
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, reportParams, dataSource);
            JasperViewer.viewReport(jasperPrint, false);
        } catch (JRException ex) {
            ex.printStackTrace();
        }
    }

    public void printPayrollReport(List<PayrollReportDTO> payrols, double total) throws JRException {
        JasperReport jasperReport = (JasperReport) JRLoader.loadObjectFromFile(REPORT_PATH + "PayrollReport.jasper");

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(payrols);

        try {
            HashMap<String, Object> reportParams = new HashMap<String, Object>();
            reportParams.put("TOTAL_EXPENSES", total);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, reportParams, dataSource);
            JasperViewer.viewReport(jasperPrint, false);
        } catch (JRException ex) {
            ex.printStackTrace();
        }
    }

    public void printWorkerListReport(List<WorkerListReportDTO> workerList) throws JRException {
        JasperReport jasperReport = (JasperReport) JRLoader.loadObjectFromFile(REPORT_PATH + "WorkerListReport.jasper");

        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(workerList);

        try {
            HashMap<String, Object> reportParams = new HashMap<String, Object>();
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, reportParams, dataSource);
            JasperViewer.viewReport(jasperPrint, false);
        } catch (JRException ex) {
            ex.printStackTrace();
        }
    }

    public void printRoomBookingReport(RoomBookingReportDTO bookingReport) throws JRException {
        JasperReport jasperReport = (JasperReport) JRLoader.loadObjectFromFile(REPORT_PATH + "RoomBookingReport.jasper");
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(bookingReport.getRoomList());

        try {
            HashMap<String, Object> reportParams = new HashMap<String, Object>();
            reportParams.put("START_DATE", bookingReport.getStartDate());
            reportParams.put("END_DATE", bookingReport.getEndDate());
            reportParams.put("TOTAL_GUESTS", bookingReport.getTotalGuests());
            reportParams.put("TOTAL_ROOM_BOOKINGS", bookingReport.getTotalRoomsBooked());
            reportParams.put("TOTAL_EARNINGS", bookingReport.getTotalEarnings());
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, reportParams, dataSource);
            JasperViewer.viewReport(jasperPrint, false);
        } catch (JRException ex) {
            ex.printStackTrace();
        }
    }
}
