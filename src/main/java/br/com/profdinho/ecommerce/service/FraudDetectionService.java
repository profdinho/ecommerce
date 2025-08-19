package br.com.profdinho.ecommerce.service;

import br.com.profdinho.ecommerce.model.Order;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class FraudDetectionService {

    public boolean checkForFraud(Order order) {

        return order.getTotalAmount().compareTo(BigDecimal.valueOf(5000)) > 0;
    }
}
