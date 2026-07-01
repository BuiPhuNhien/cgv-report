package com.cgv.report.util;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Chi lam mot viec duy nhat: doc file PDF va tra ve danh sach cac dong text.
 * Khong chua logic nghiep vu phan tich du lieu (tach rieng sang ReportLineParser).
 */
@Component
public class PdfTextExtractor {

    /**
     * Trich xuat toan bo text cua file PDF, tach thanh danh sach dong (giu thu tu tu tren xuong,
     * theo tung trang, sap xep theo vi tri de giu duoc cau truc bang bao cao).
     */
    public List<String> extractLines(byte[] pdfBytes) throws IOException {
        List<String> lines = new ArrayList<>();
        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(document);
            for (String raw : text.split("\\r?\\n")) {
                String line = raw.stripTrailing();
                if (!line.isBlank()) {
                    lines.add(line);
                }
            }
        }
        return lines;
    }
}
