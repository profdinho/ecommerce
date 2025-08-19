package br.com.profdinho.ecommerce.job;

import br.com.profdinho.ecommerce.model.Order;
import br.com.profdinho.ecommerce.model.OrderStatus;
import br.com.profdinho.ecommerce.repository.OrderRepository;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.NonTransientResourceException;
import org.springframework.batch.item.ParseException;
import org.springframework.batch.item.UnexpectedInputException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.List;

@Component
public class OrderItemReader implements ItemReader<Order> {

    private final OrderRepository orderRepository;
    private Iterator<Order> orderIterator;

    @Autowired
    public OrderItemReader(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Order read() throws Exception, UnexpectedInputException, ParseException, NonTransientResourceException {
        if (orderIterator == null) {

            List<Order> orders = orderRepository.findByStatus(OrderStatus.CREATED);
            orderIterator = orders.iterator();
        }

        if (orderIterator.hasNext()) {
            return orderIterator.next();
        } else {
            return null;
        }
    }
}
