package com.cgv.report.service;

import com.cgv.report.model.TicketSummary;
import com.cgv.report.util.PdfTextExtractor;
import com.cgv.report.util.ReportLineParser;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Dieu phoi qua trinh: doc file PDF -> tach dong -> chay state machine nhan dien
 * Rap / Phim / Phong / Ngay / Day Total -> tra ve danh sach TicketSummary.
 *
 * Logic nhan dien tung dong duoc tach rieng trong ReportLineParser,
 * logic doc PDF duoc tach rieng trong PdfTextExtractor.
 */
@Service
public class PdfReportParsingService {

    private final PdfTextExtractor pdfTextExtractor;
    private final ReportLineParser lineParser;

    public PdfReportParsingService(PdfTextExtractor pdfTextExtractor, ReportLineParser lineParser) {
        this.pdfTextExtractor = pdfTextExtractor;
        this.lineParser = lineParser;
    }

    /**
     * Xu ly nhieu file PDF cung luc, tra ve danh sach tong hop cua tat ca cac file.
     */
    public List<TicketSummary> parseFiles(List<MultipartFile> files) throws IOException {
        List<TicketSummary> all = new ArrayList<>();
        for (MultipartFile file : files) {
            all.addAll(parseSingleFile(file.getOriginalFilename(), file.getBytes()));
        }
        return all;
    }

    public List<TicketSummary> parseSingleFile(String fileName, byte[] pdfBytes) throws IOException {
        List<String> lines = pdfTextExtractor.extractLines(pdfBytes);
        List<TicketSummary> results = new ArrayList<>();

        String cinemaName = null;
        String previousLine = null;
        String currentMovie = null;
        String currentRoom = null;
        int currentRoomNumber = 0;
        LocalDate currentDate = null;

        for (String line : lines) {
            String trimmed = line.trim();

            // 1) Nhan dien ten rap: dong ngay truoc dong tieu de "Detailed Distributors Report"
            if (lineParser.isReportTitleLine(trimmed)) {
                if (previousLine != null && !previousLine.isBlank()) {
                    cinemaName = previousLine.trim();
                }
                previousLine = trimmed;
                continue;
            }

            // 2) Nhan dien ngay chieu
            LocalDate date = lineParser.parseDateLine(trimmed);
            if (date != null) {
                currentDate = date;
                previousLine = trimmed;
                continue;
            }

            // 3) Nhan dien dong "Day Total" -> chot 1 ban ghi
            ReportLineParser.DayTotal dayTotal = lineParser.parseDayTotalLine(trimmed);
            if (dayTotal != null) {
                if (currentMovie != null && currentRoom != null && currentDate != null) {
                    results.add(new TicketSummary(
                            fileName,
                            cinemaName != null ? cinemaName : "UNKNOWN",
                            currentDate,
                            currentMovie,
                            currentRoom,
                            currentRoomNumber,
                            dayTotal.admits(),
                            dayTotal.gross(),
                            dayTotal.tax(),
                            dayTotal.net()
                    ));
                }
                previousLine = trimmed;
                continue;
            }

            // 4) Nhan dien dong "Ten phim + Phong chieu" (phai kiem tra sau cung vi it dac trung nhat)
            ReportLineParser.MovieRoom movieRoom = lineParser.parseMovieRoomLine(trimmed);
            if (movieRoom != null) {
                currentMovie = movieRoom.movieName();
                currentRoom = movieRoom.room();
                currentRoomNumber = movieRoom.roomNumber();
                previousLine = trimmed;
                continue;
            }

            previousLine = trimmed;
        }

        return results;
    }
}
