package br.com.profdinho.ecommerce.job;

import br.com.profdinho.ecommerce.model.Order;
import br.com.profdinho.ecommerce.model.OrderItem;
import br.com.profdinho.ecommerce.model.OrderStatus;
import br.com.profdinho.ecommerce.model.Product;
import br.com.profdinho.ecommerce.repository.ProductRepository;
import br.com.profdinho.ecommerce.service.FraudDetectionService;
import br.com.profdinho.ecommerce.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class OrderItemProcessor implements ItemProcessor<Order, Order> {

    private static final Logger logger = LoggerFactory.getLogger(OrderItemProcessor.class);

    private final FraudDetectionService fraudDetectionService;
    private final InventoryService inventoryService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    public OrderItemProcessor(
            FraudDetectionService fraudDetectionService,
            InventoryService inventoryService) {
        this.fraudDetectionService = fraudDetectionService;
        this.inventoryService = inventoryService;
    }

    @Override
    public Order process(Order order) throws Exception {
        MDC.put("correlationId", order.getCorrelationId());
        logger.debug("Processing order: {}", order.getId());

        try {

            Map<Long, Product> products = loadProductDetails(order);

            enrichOrderItems(order, products);

            boolean isFraudulent = fraudDetectionService.checkForFraud(order);
            if (isFraudulent) {
                order.setStatus(OrderStatus.REJECTED);
                order.setRejectionReason("Suspected fraud");
                return order;
            }

            if (!inventoryService.checkInventory(order)) {
                order.setStatus(OrderStatus.REJECTED);
                order.setRejectionReason("Insufficient inventory");
                return order;
            }

            inventoryService.updateInventory(order);

            order.setStatus(OrderStatus.APPROVED);

            return order;
        } catch (Exception e) {
            logger.error("Batch processing failed for order: {}", order.getId(), e);
            throw e;
        } finally {
            MDC.remove("correlationId");
        }
    }

    private Map<Long, Product> loadProductDetails(Order order) {
        List<Long> productIds = order.getItems().stream()
                .map(OrderItem::getProductId)
                .collect(Collectors.toList());

        return productRepository.findByIds(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
    }

    private void enrichOrderItems(Order order, Map<Long, Product> products) {
        for (OrderItem item : order.getItems()) {
            Product product = products.get(item.getProductId());
            if (product != null) {
                item.setProductName(product.getName());
                item.setUnitPrice(product.getPrice());
            }
        }
    }
}
