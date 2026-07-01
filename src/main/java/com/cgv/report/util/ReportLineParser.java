package com.cgv.report.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Chi chiu trach nhiem nhan dien tung LOAI dong trong bao cao "Detailed Distributors Report"
 * cua Vista (CGV/Galaxy...). Khong giu trang thai - moi phuong thuc nhan vao 1 dong va tra ve
 * ket qua neu dong do khop mau, nguoc lai tra ve null.
 */
@Component
public class ReportLineParser {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // "29/06/2026"
    private static final Pattern DATE_LINE = Pattern.compile("^(\\d{2}/\\d{2}/\\d{4})$");

    // "TOY STORY 5 (2D - VIET.DUB) RAP 5"  hoac  "OBSESSION RAP 2"
    // Phong chieu luon la token cuoi cung dang: RAP <so>, PHONG <so>, SCREEN <so>, CINEMA <so>...
    private static final Pattern MOVIE_ROOM_LINE = Pattern.compile(
            "^(.+?)\\s+((?:RAP|PHONG|PH\\u00d2NG|SCREEN|CINEMA)\\s*\\d+[A-Za-z]?)\\s*$",
            Pattern.CASE_INSENSITIVE);

    // "Day Total   13   880.00   65.18   814.82"
    private static final Pattern DAY_TOTAL_LINE = Pattern.compile(
            "^Day\\s+Total\\s+([\\d,]+)\\s+([\\d,]+\\.\\d{2})\\s+([\\d,]+\\.\\d{2})\\s+([\\d,]+\\.\\d{2})\\s*$",
            Pattern.CASE_INSENSITIVE);

    // dong tieu de bao cao, dung de biet dong ngay truoc no la ten rap
    private static final String REPORT_TITLE = "Detailed Distributors Report";

    // cac dong can bo qua, khong duoc coi la ten phim/rap
    private static final Pattern IGNORED_PREFIX = Pattern.compile(
            "^(Total for Film|Ticket Type|From\\s|Format:|Detailed Distributors Report|" +
                    "C:\\\\VISTA|©|vista)", Pattern.CASE_INSENSITIVE);

    private static final Pattern ROOM_NUMBER = Pattern.compile("(\\d+)");

    public boolean isReportTitleLine(String line) {
        return line.trim().equalsIgnoreCase(REPORT_TITLE);
    }

    public boolean isIgnorable(String line) {
        return IGNORED_PREFIX.matcher(line.trim()).find();
    }

    public LocalDate parseDateLine(String line) {
        Matcher m = DATE_LINE.matcher(line.trim());
        if (m.matches()) {
            return LocalDate.parse(m.group(1), DATE_FMT);
        }
        return null;
    }

    /**
     * Ket qua nhan dien dong "Ten phim + Phong chieu".
     */
    public record MovieRoom(String movieName, String room, int roomNumber) {
    }

    public MovieRoom parseMovieRoomLine(String line) {
        String trimmed = line.trim();
        if (isIgnorable(trimmed)) {
            return null;
        }
        Matcher m = MOVIE_ROOM_LINE.matcher(trimmed);
        if (m.matches()) {
            String movie = m.group(1).trim();
            String room = m.group(2).trim().replaceAll("\\s+", " ");
            Matcher numMatcher = ROOM_NUMBER.matcher(room);
            int roomNumber = numMatcher.find() ? Integer.parseInt(numMatcher.group(1)) : 0;
            return new MovieRoom(movie, room, roomNumber);
        }
        return null;
    }

    /**
     * Ket qua nhan dien dong "Day Total" (tong hop 1 ngay chieu cho 1 phim/phong).
     */
    public record DayTotal(int admits, BigDecimal gross, BigDecimal tax, BigDecimal net) {
    }

    public DayTotal parseDayTotalLine(String line) {
        Matcher m = DAY_TOTAL_LINE.matcher(line.trim());
        if (m.matches()) {
            int admits = Integer.parseInt(m.group(1).replace(",", ""));
            BigDecimal gross = new BigDecimal(m.group(2).replace(",", ""));
            BigDecimal tax = new BigDecimal(m.group(3).replace(",", ""));
            BigDecimal net = new BigDecimal(m.group(4).replace(",", ""));
            return new DayTotal(admits, gross, tax, net);
        }
        return null;
    }
}
