package com.cgv.report.service;

import com.cgv.report.model.TicketSummary;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

/**
 * Chi chiu trach nhiem xuat danh sach TicketSummary ra file Excel (.xlsx),
 * da duoc sap xep theo Rap -> Phong (theo so) -> Ngay -> Phim.
 */
@Service
public class ExcelExportService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final String[] HEADERS = {
            "Ngày", "Rạp", "Phòng chiếu", "Phim", "Số vé", "Gross", "Tax", "Net", "File nguồn"
    };

    public byte[] export(List<TicketSummary> data) throws IOException {
        List<TicketSummary> sorted = data.stream()
                .sorted(Comparator
                        .comparing(TicketSummary::getCinemaName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(TicketSummary::getRoomNumber)
                        .thenComparing(TicketSummary::getRoom, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(TicketSummary::getDate)
                        .thenComparing(TicketSummary::getMovieName, String.CASE_INSENSITIVE_ORDER))
                .toList();

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Tổng hợp doanh thu");

            CellStyle headerStyle = buildHeaderStyle(workbook);
            CellStyle moneyStyle = buildMoneyStyle(workbook);
            CellStyle totalStyle = buildTotalStyle(workbook, moneyStyle);

            writeHeader(sheet, headerStyle);

            int rowIdx = 1;
            int totalAdmits = 0;
            BigDecimal totalGross = BigDecimal.ZERO;
            BigDecimal totalTax = BigDecimal.ZERO;
            BigDecimal totalNet = BigDecimal.ZERO;

            for (TicketSummary t : sorted) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(t.getDate().format(DATE_FMT));
                row.createCell(1).setCellValue(t.getCinemaName());
                row.createCell(2).setCellValue(t.getRoom());
                row.createCell(3).setCellValue(t.getMovieName());
                row.createCell(4).setCellValue(t.getAdmits());

                Cell grossCell = row.createCell(5);
                grossCell.setCellValue(t.getGross().doubleValue());
                grossCell.setCellStyle(moneyStyle);

                Cell taxCell = row.createCell(6);
                taxCell.setCellValue(t.getTax().doubleValue());
                taxCell.setCellStyle(moneyStyle);

                Cell netCell = row.createCell(7);
                netCell.setCellValue(t.getNet().doubleValue());
                netCell.setCellStyle(moneyStyle);

                row.createCell(8).setCellValue(t.getSourceFile() != null ? t.getSourceFile() : "");

                totalAdmits += t.getAdmits();
                totalGross = totalGross.add(t.getGross());
                totalTax = totalTax.add(t.getTax());
                totalNet = totalNet.add(t.getNet());
            }

            // Dong tong cong cuoi bang
            Row totalRow = sheet.createRow(rowIdx);
            Cell labelCell = totalRow.createCell(0);
            labelCell.setCellValue("TỔNG CỘNG");
            labelCell.setCellStyle(totalStyle);
            sheet.addMergedRegion(new CellRangeAddress(rowIdx, rowIdx, 0, 3));
            for (int c = 1; c <= 3; c++) {
                totalRow.createCell(c).setCellStyle(totalStyle);
            }

            Cell admitsTotalCell = totalRow.createCell(4);
            admitsTotalCell.setCellValue(totalAdmits);
            admitsTotalCell.setCellStyle(totalStyle);

            Cell grossTotalCell = totalRow.createCell(5);
            grossTotalCell.setCellValue(totalGross.doubleValue());
            grossTotalCell.setCellStyle(totalStyle);

            Cell taxTotalCell = totalRow.createCell(6);
            taxTotalCell.setCellValue(totalTax.doubleValue());
            taxTotalCell.setCellStyle(totalStyle);

            Cell netTotalCell = totalRow.createCell(7);
            netTotalCell.setCellValue(totalNet.doubleValue());
            netTotalCell.setCellStyle(totalStyle);

            totalRow.createCell(8).setCellStyle(totalStyle);

            for (int i = 0; i < HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
            }
            sheet.createFreezePane(0, 1);

            workbook.write(out);
            return out.toByteArray();
        }
    }

    private void writeHeader(Sheet sheet, CellStyle headerStyle) {
        Row header = sheet.createRow(0);
        for (int i = 0; i < HEADERS.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(HEADERS[i]);
            cell.setCellStyle(headerStyle);
        }
    }

    private CellStyle buildHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle buildMoneyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        DataFormat format = workbook.createDataFormat();
        style.setDataFormat(format.getFormat("#,##0.00"));
        return style;
    }

    private CellStyle buildTotalStyle(Workbook workbook, CellStyle moneyStyle) {
        CellStyle style = workbook.createCellStyle();
        style.cloneStyleFrom(moneyStyle);
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }
}
