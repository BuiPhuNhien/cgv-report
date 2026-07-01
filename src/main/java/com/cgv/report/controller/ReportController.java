package com.cgv.report.controller;

import com.cgv.report.model.TicketSummary;
import com.cgv.report.service.ExcelExportService;
import com.cgv.report.service.PdfReportParsingService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin
public class ReportController {

    private final PdfReportParsingService parsingService;
    private final ExcelExportService excelExportService;

    public ReportController(PdfReportParsingService parsingService, ExcelExportService excelExportService) {
        this.parsingService = parsingService;
        this.excelExportService = excelExportService;
    }

    /**
     * Nhan 1 hoac nhieu file PDF, tra ve du lieu da trich xuat duoi dang JSON
     * (dung de xem truoc tren giao dien truoc khi tai Excel).
     */
    @PostMapping("/preview")
    public ResponseEntity<List<TicketSummary>> preview(@RequestParam("files") List<MultipartFile> files) throws IOException {
        List<TicketSummary> data = parsingService.parseFiles(files);
        return ResponseEntity.ok(data);
    }

    /**
     * Nhan 1 hoac nhieu file PDF, tra ve truc tiep file Excel tong hop de tai xuong.
     */
    @PostMapping("/export")
    public ResponseEntity<byte[]> export(@RequestParam("files") List<MultipartFile> files) throws IOException {
        List<TicketSummary> data = parsingService.parseFiles(files);
        byte[] excelBytes = excelExportService.export(data);

        String fileName = "Bao_cao_doanh_thu_tong_hop.xlsx";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelBytes);
    }
}
