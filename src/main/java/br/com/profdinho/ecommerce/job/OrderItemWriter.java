package br.com.profdinho.ecommerce.job;

import br.com.profdinho.ecommerce.model.Order;
import br.com.profdinho.ecommerce.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderItemWriter implements ItemWriter<Order> {

    private static final Logger logger = LoggerFactory.getLogger(OrderItemWriter.class);
    private final OrderRepository orderRepository;

    @Autowired
    public OrderItemWriter(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public void write(Chunk<? extends Order> chunk) throws Exception {
        logger.info("Writing chunk of {} orders to database", chunk.size());

        orderRepository.saveAll(chunk.getItems());

        chunk.getItems().forEach(order ->
                logger.debug("Order {} updated to status: {}", order.getId(), order.getStatus())
        );
    }
}