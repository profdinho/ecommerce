package br.com.profdinho.ecommerce.model;

public enum OrderStatus {
    CREATED,          // Recebido via RabbitMQ
    PENDING_REVIEW,   // Aguardando processamento em lote
    APPROVED,         // Aprovado pelo batch
    REJECTED,         // Rejeitado pelo batch
    SHIPPED           // Enviado para o cliente
}
