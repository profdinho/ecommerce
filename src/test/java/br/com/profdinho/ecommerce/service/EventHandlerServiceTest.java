package br.com.profdinho.ecommerce.service;

import br.com.profdinho.ecommerce.dto.OrderEventDTO;
import br.com.profdinho.ecommerce.dto.OrderItemDTO;
import br.com.profdinho.ecommerce.model.Order;
import br.com.profdinho.ecommerce.model.OrderStatus;
import br.com.profdinho.ecommerce.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class EventHandlerServiceTest {

    private final OrderRepository orderRepository = Mockito.mock(OrderRepository.class);
    private final EventHandlerService eventHandlerService = new EventHandlerService(orderRepository);

    @Test
    void testProcessInitialOrderEvent_Success() {
        // Arrange
        List<OrderItemDTO> items = List.of(
                new OrderItemDTO(1L, 2, BigDecimal.valueOf(50.0)),
                new OrderItemDTO(2L, 1, BigDecimal.valueOf(50.0))
        );
        OrderEventDTO orderEvent = new OrderEventDTO();
        orderEvent.setOrderId("1");
        orderEvent.setCustomerId("123");
        orderEvent.setTotalAmount(BigDecimal.valueOf(100.0));
        orderEvent.setItems(items);

        when(orderRepository.existsById(orderEvent.getOrderId())).thenReturn(false);

        // Act
        eventHandlerService.processInitialOrderEvent(orderEvent);

        // Assert
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void testProcessInitialOrderEvent_InvalidData() {
        // Arrange
        OrderEventDTO orderEvent = new OrderEventDTO();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> eventHandlerService.processInitialOrderEvent(orderEvent));
    }

    @Test
    void testProcessInitialOrderEvent_OrderAlreadyExists() {
        // Arrange
        List<OrderItemDTO> items = List.of(
                new OrderItemDTO(1L, 2, BigDecimal.valueOf(50.0)),
                new OrderItemDTO(2L, 1, BigDecimal.valueOf(50.0))
        );
        OrderEventDTO orderEvent = new OrderEventDTO();
        orderEvent.setOrderId("1");
        orderEvent.setCustomerId("123");
        orderEvent.setTotalAmount(BigDecimal.valueOf(100.0));
        orderEvent.setItems(items);

        when(orderRepository.existsById(orderEvent.getOrderId())).thenReturn(true);

        // Act
        eventHandlerService.processInitialOrderEvent(orderEvent);

        // Assert
        verify(orderRepository, never()).save(any(Order.class));
    }
}