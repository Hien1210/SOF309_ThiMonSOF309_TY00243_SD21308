package com.demo.model;

public class MovieShow {
    private int id;
    private String code;
    private String title;
    private double ticketPrice;
    private int seats;
    private String genre;

    public MovieShow() {
    }

    public MovieShow(int id, String code, String title, double ticketPrice, int seats, String genre) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.ticketPrice = ticketPrice;
        this.seats = seats;
        this.genre = genre;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(double ticketPrice) {
        this.ticketPrice = ticketPrice;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }
}
