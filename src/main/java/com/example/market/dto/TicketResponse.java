package com.example.market.dto;

public class TicketResponse {
    private Ticket ticket;
    private String signature;

    // Геттеры и сеттеры
    public Ticket getTicket() { return ticket; }
    public void setTicket(Ticket ticket) { this.ticket = ticket; }

    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }
}