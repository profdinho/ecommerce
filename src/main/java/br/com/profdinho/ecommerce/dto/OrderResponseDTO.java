package br.com.profdinho.ecommerce.dto;

import java.math.BigDecimal;

public class OrderResponseDTO {
    private String orderId;
    private String message;
    private BigDecimal totalAmount;

    public OrderResponseDTO(){}

    public OrderResponseDTO(String orderId, String message, BigDecimal totalAmount) {
        this.orderId = orderId;
        this.message = message;
        this.totalAmount = totalAmount;
    }

    public String getOrderId() { return orderId; }
    public String getMessage() { return message; }
    public BigDecimal getTotalAmount() { return totalAmount; }
}
