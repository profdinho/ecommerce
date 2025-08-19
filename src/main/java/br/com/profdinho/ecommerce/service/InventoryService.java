package br.com.profdinho.ecommerce.service;

import br.com.profdinho.ecommerce.model.Order;
import br.com.profdinho.ecommerce.model.OrderItem;
import br.com.profdinho.ecommerce.model.Product;
import br.com.profdinho.ecommerce.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    private static final Logger logger = LoggerFactory.getLogger(InventoryService.class);
    private final ProductRepository productRepository;

    public InventoryService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public boolean checkInventory(Order order) {

        List<Long> productIds = order.getItems().stream()
                .map(OrderItem::getProductId)
                .collect(Collectors.toList());

        Map<Long, Integer> productStocks = productRepository.findByIds(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Product::getStockQuantity));

        for (OrderItem item : order.getItems()) {
            Integer stock = productStocks.get(item.getProductId());
            if (stock == null || stock < item.getQuantity()) {
                logger.warn("Insufficient stock for product: {}", item.getProductId());
                return false;
            }
        }
        return true;
    }

    @Transactional
    public void updateInventory(Order order) {

        for (OrderItem item : order.getItems()) {
            int updated = productRepository.decreaseStock(
                    item.getProductId(),
                    item.getQuantity()
            );

            if (updated == 0) {
                logger.error("Failed to update stock for product: {}", item.getProductId());
                throw new RuntimeException("Stock update failed for product: " + item.getProductId());
            }
        }
    }
}
