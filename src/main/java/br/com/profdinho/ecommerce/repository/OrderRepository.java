package br.com.profdinho.ecommerce.repository;

import br.com.profdinho.ecommerce.model.Order;
import br.com.profdinho.ecommerce.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {

    List<Order> findByStatus(OrderStatus status);

    List<Order> findByCreatedAtAfter(LocalDateTime date);

    List<Order> findByCustomerId(String customerId);
}
