package com.secondhand.bag_store.ai.service;

import com.secondhand.bag_store.order.entity.Order;
import com.secondhand.bag_store.order.repository.OrderRepository;
import com.secondhand.bag_store.product.entity.Product;
import com.secondhand.bag_store.product.entity.ProductVariant;
import com.secondhand.bag_store.product.repository.ProductRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class StoreContextService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public StoreContextService(
            ProductRepository productRepository,
            OrderRepository orderRepository
    ) {

        this.productRepository =
                productRepository;

        this.orderRepository =
                orderRepository;
    }

    public String buildContext(
            Long userId
    ) {

        StringBuilder context =
                new StringBuilder();

        context.append(
                "STORE INFORMATION:\n"
        );

        context.append(
                "- Online bag store.\n"
        );

        context.append(
                "- Reviews are allowed only after successful purchase.\n"
        );

        context.append(
                "- Online payment is required.\n"
        );

        context.append(
                "- Never invent store policies.\n\n"
        );

        context.append(
                "RECENT USER ORDERS:\n"
        );

        if (userId != null) {

            orderRepository
                    .findByUserId(
                            userId,
                            PageRequest.of(
                                    0,
                                    5,
                                    Sort.by(
                                            Sort.Direction.DESC,
                                            "createdAt"
                                    )
                            )
                    )
                    .getContent()
                    .forEach(
                            order ->
                                    appendOrder(
                                            context,
                                            order
                                    )
                    );
        }

        return context.toString();
    }

    private void appendProduct(
            StringBuilder context,
            Product product
    ) {

        context.append("- ");

        context.append(
                product.getName()
        );

        context.append(" | category=");

        if (product.getCategory() != null) {
            context.append(
                    product.getCategory().getName()
            );
        } else {
            context.append("unknown");
        }

        context.append(" | price=");

        BigDecimal finalPrice =
                product.getDiscountedPrice() != null
                        ? product.getDiscountedPrice()
                        : product.getPrice();

        context.append(
                finalPrice
        );

        context.append(" | originalPrice=");

        context.append(
                product.getPrice()
        );

        context.append(" | brand=");

        context.append(
                safe(product.getBrand())
        );

        context.append(" | material=");

        context.append(
                safe(product.getMaterial())
        );

        context.append(" | color=");

        context.append(
                safe(product.getColor())
        );

        context.append(" | rating=");

        context.append(
                product.getAverageRating()
        );

        context.append(" | reviews=");

        context.append(
                product.getReviewCount()
        );

        context.append(" | variants=[");

        boolean first =
                true;

        for (ProductVariant variant :
                product.getVariants()) {

            if (!variant.isActive()) {
                continue;
            }

            if (!first) {
                context.append("; ");
            }

            context.append(
                    "sku="
                            + safe(variant.getSku())
            );

            context.append(
                    ", color="
                            + safe(variant.getColor())
            );

            context.append(
                    ", size="
                            + safe(variant.getSize())
            );

            context.append(
                    ", stock="
                            + variant.getStock()
            );

            first = false;
        }

        context.append(
                "]\n"
        );
    }

    private void appendOrder(
            StringBuilder context,
            Order order
    ) {

        context.append(
                "- orderNumber="
        );

        context.append(
                order.getOrderNumber()
        );

        context.append(
                " | status="
        );

        context.append(
                order.getStatus()
        );

        context.append(
                " | total="
        );

        context.append(
                order.getTotalAmount()
        );

        context.append(
                " | createdAt="
        );

        context.append(
                order.getCreatedAt()
        );

        context.append("\n");

        order.getItems()
                .forEach(
                        item -> {

                            context.append(
                                    "  item="
                            );

                            context.append(
                                    item.getProductName()
                            );

                            context.append(
                                    " | quantity="
                            );

                            context.append(
                                    item.getQuantity()
                            );

                            context.append(
                                    " | price="
                            );

                            context.append(
                                    item.getUnitPrice()
                            );

                            context.append("\n");
                        }
                );
    }

    private String safe(
            String value
    ) {

        return value == null
                ? "unknown"
                : value;
    }
}