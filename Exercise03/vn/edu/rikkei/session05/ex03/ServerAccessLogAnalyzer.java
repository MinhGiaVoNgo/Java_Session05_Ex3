package vn.edu.rikkei.session05.ex03;

import java.util.Scanner;

public class ServerAccessLogAnalyzer {
    private static final String IP_MARKER = "IP: ";
    private static final String STATUS_MARKER = "STATUS: ";
    private static final String MESSAGE_MARKER = "MSG: ";
    private static final String BORDER = "+-------------------------------------------------------+";
    private static final String SEPARATOR = "|-------------------------------------------------------|";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("--- MODULE PHÂN TÍCH SERVER ACCESS LOG ---");
        System.out.print("Nhập dòng log: ");
        String logLine = scanner.nextLine();

        int timestampStart = logLine.indexOf('[');
        int timestampEnd = logLine.indexOf(']', timestampStart + 1);
        int ipStart = logLine.indexOf(IP_MARKER);
        int ipEnd = ipStart < 0 ? -1 : logLine.indexOf(" |", ipStart);
        int statusStart = logLine.indexOf(STATUS_MARKER);
        int statusEnd = statusStart < 0 ? -1 : logLine.indexOf(" |", statusStart);
        int messageStart = logLine.indexOf(MESSAGE_MARKER);

        if (!hasValidStructure(timestampStart, timestampEnd, ipStart, ipEnd,
                statusStart, statusEnd, messageStart)) {
            System.out.println("Dòng log không đúng cấu trúc tiêu chuẩn.");
            return;
        }

        String timestamp = logLine.substring(timestampStart + 1, timestampEnd).trim();
        String ipAddress = logLine.substring(ipStart + IP_MARKER.length(), ipEnd).trim();
        String statusText = logLine.substring(statusStart + STATUS_MARKER.length(), statusEnd).trim();
        String message = logLine.substring(messageStart + MESSAGE_MARKER.length()).trim();

        int statusCode;
        try {
            statusCode = Integer.parseInt(statusText);
        } catch (NumberFormatException exception) {
            System.out.println("Mã trạng thái HTTP phải là một số nguyên.");
            return;
        }

        boolean hasError = logLine.contains("ERROR") || statusCode >= 400;

        System.out.println();
        System.out.println(BORDER);
        printRow("            BÁO CÁO TRÍCH XUẤT NHẬT KÝ LOG");
        System.out.println(BORDER);
        printRow("Thời gian (Timestamp): " + timestamp);
        printRow("Địa chỉ Client IP:     " + ipAddress);
        printRow("HTTP Status Code:      " + statusCode);
        printRow("Nội dung thông điệp:   " + message);
        System.out.println(SEPARATOR);

        if (hasError) {
            printRow("CẢNH BÁO: PHÁT HIỆN LỖI TRUY CẬP (" + statusCode + ")");
        } else {
            printRow("CẢNH BÁO: KHÔNG PHÁT HIỆN LỖI");
        }
        System.out.println(BORDER);
    }

    private static boolean hasValidStructure(int timestampStart, int timestampEnd,
                                             int ipStart, int ipEnd,
                                             int statusStart, int statusEnd,
                                             int messageStart) {
        return timestampStart >= 0
                && timestampEnd > timestampStart
                && ipStart > timestampEnd
                && ipEnd > ipStart
                && statusStart > ipEnd
                && statusEnd > statusStart
                && messageStart > statusEnd;
    }

    private static void printRow(String content) {
        System.out.printf("| %-53s |%n", content);
    }
}
