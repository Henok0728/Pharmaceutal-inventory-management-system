package com.pharmacy.inventory.service;

import java.util.List;
import java.util.Objects;

public record SaleCommand(
        Long customerId,
        String paymentMethod,
        double discount,
        List<SaleLine> items
) {
    public SaleCommand(Long customerId, String paymentMethod, List<SaleLine> items) {
        this(customerId, paymentMethod, 0.0, items);
    }

    public SaleCommand {
        items = items == null ? List.of() : List.copyOf(items);
    }

    public record SaleLine(int itemId, int quantity, double unitPrice) {
        public SaleLine {
            if (itemId <= 0) {
                throw new IllegalArgumentException("itemId must be positive");
            }
            if (quantity <= 0) {
                throw new IllegalArgumentException("quantity must be positive");
            }
            if (unitPrice <= 0) {
                throw new IllegalArgumentException("unitPrice must be positive");
            }
        }
    }
}
