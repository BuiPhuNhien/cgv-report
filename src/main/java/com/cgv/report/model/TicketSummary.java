package com.cgv.report.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Mot dong du lieu tong hop theo: Ngay - Rap - Phim - Phong chieu
 * (tuong ung voi dong "Day Total" trong bao cao PDF cua Vista).
 */
public class TicketSummary {

    private String sourceFile;   // ten file pdf goc, phuc vu truy vet
    private String cinemaName;   // ten rap, vd: "Galaxy Mipec Ha Noi"
    private LocalDate date;      // ngay chieu
    private String movieName;    // ten phim, vd: "TOY STORY 5 (2D - VIET.DUB)"
    private String room;         // phong chieu, vd: "RAP 5"
    private int roomNumber;      // so phong, dung de sap xep, vd: 5
    private int admits;          // tong so ve
    private BigDecimal gross;    // doanh thu gross
    private BigDecimal tax;      // thue
    private BigDecimal net;      // doanh thu net

    public TicketSummary() {
    }

    public TicketSummary(String sourceFile, String cinemaName, LocalDate date, String movieName,
                          String room, int roomNumber, int admits,
                          BigDecimal gross, BigDecimal tax, BigDecimal net) {
        this.sourceFile = sourceFile;
        this.cinemaName = cinemaName;
        this.date = date;
        this.movieName = movieName;
        this.room = room;
        this.roomNumber = roomNumber;
        this.admits = admits;
        this.gross = gross;
        this.tax = tax;
        this.net = net;
    }

    public String getSourceFile() {
        return sourceFile;
    }

    public void setSourceFile(String sourceFile) {
        this.sourceFile = sourceFile;
    }

    public String getCinemaName() {
        return cinemaName;
    }

    public void setCinemaName(String cinemaName) {
        this.cinemaName = cinemaName;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getMovieName() {
        return movieName;
    }

    public void setMovieName(String movieName) {
        this.movieName = movieName;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(int roomNumber) {
        this.roomNumber = roomNumber;
    }

    public int getAdmits() {
        return admits;
    }

    public void setAdmits(int admits) {
        this.admits = admits;
    }

    public BigDecimal getGross() {
        return gross;
    }

    public void setGross(BigDecimal gross) {
        this.gross = gross;
    }

    public BigDecimal getTax() {
        return tax;
    }

    public void setTax(BigDecimal tax) {
        this.tax = tax;
    }

    public BigDecimal getNet() {
        return net;
    }

    public void setNet(BigDecimal net) {
        this.net = net;
    }
}
