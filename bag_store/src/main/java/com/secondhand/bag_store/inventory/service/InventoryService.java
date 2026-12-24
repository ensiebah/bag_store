package com.secondhand.bag_store.inventory.service;

import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.inventory.dto.InventoryMovementRequest;
import com.secondhand.bag_store.inventory.dto.InventoryMovementResponse;
import com.secondhand.bag_store.inventory.entity.InventoryMovement;
import com.secondhand.bag_store.inventory.entity.InventoryMovementType;
import com.secondhand.bag_store.inventory.repository.InventoryMovementRepository;
import com.secondhand.bag_store.product.entity.ProductVariant;
import com.secondhand.bag_store.product.repository.ProductVariantRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InventoryService {

    private final InventoryMovementRepository movementRepository;
    private final ProductVariantRepository variantRepository;

    public InventoryService(
            InventoryMovementRepository movementRepository,
            ProductVariantRepository variantRepository
    ) {
        this.movementRepository = movementRepository;
        this.variantRepository = variantRepository;
    }

    @Transactional(readOnly = true)
    public Page<InventoryMovementResponse> getHistory(
            Long variantId,
            Pageable pageable
    ) {

        variantRepository.findById(variantId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "نوع محصول پیدا نشد"
                        )
                );

        return movementRepository
                .findByVariantIdOrderByCreatedAtDesc(
                        variantId,
                        pageable
                )
                .map(this::mapToResponse);
    }

    public InventoryMovementResponse recordMovement(
            InventoryMovementRequest request
    ) {

        if (request.getType() == null) {
            throw new BadRequestException(
                    "Movement type is required"
            );
        }

        if (request.getQuantity() == null) {
            throw new BadRequestException(
                    "Quantity is required"
            );
        }

        ProductVariant variant =
                variantRepository.findById(
                        request.getVariantId()
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "نوع محصول پیدا نشد"
                        )
                );

        int quantity =
                request.getQuantity();

        int stockChange;

        switch (request.getType()) {

            case PURCHASE:
            case RETURN:

                if (quantity <= 0) {
                    throw new BadRequestException(
                            "Quantity must be greater than zero"
                    );
                }

                stockChange = quantity;
                break;

            case SALE:

                if (quantity <= 0) {
                    throw new BadRequestException(
                            "Quantity must be greater than zero"
                    );
                }

                stockChange = -quantity;
                break;

            case ADJUSTMENT:

                if (quantity == 0) {
                    throw new BadRequestException(
                            "Adjustment cannot be zero"
                    );
                }

                stockChange = quantity;
                break;

            default:
                throw new BadRequestException(
                        "Unsupported inventory movement type"
                );
        }

        int newStock =
                variant.getStock()
                        + stockChange;

        if (newStock < 0) {
            throw new BadRequestException(
                    "Stock cannot become negative"
            );
        }

        variant.setStock(newStock);

        InventoryMovement movement =
                new InventoryMovement();

        movement.setType(
                request.getType()
        );

        movement.setQuantity(
                stockChange
        );

        movement.setReason(
                request.getReason()
        );

        movement.setVariant(
                variant
        );

        InventoryMovement saved =
                movementRepository.save(movement);

        return mapToResponse(saved);
    }

    public void decreaseStock(
            Long variantId,
            int quantity,
            String reason
    ) {

        if (quantity <= 0) {
            throw new BadRequestException(
                    "Quantity must be greater than zero"
            );
        }

        ProductVariant variant =
                variantRepository.findById(variantId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "نوع محصول پیدا نشد"
                                )
                        );

        int updatedRows =
                movementRepository
                        .decreaseStockIfAvailable(
                                variantId,
                                quantity
                        );

        if (updatedRows == 0) {
            throw new BadRequestException(
                    "Not enough stock"
            );
        }

        InventoryMovement movement =
                new InventoryMovement();

        movement.setType(
                InventoryMovementType.SALE
        );

        movement.setQuantity(
                -quantity
        );

        movement.setReason(reason);

        movement.setVariant(variant);

        movementRepository.save(movement);
    }

    public void increaseStock(
            Long variantId,
            int quantity,
            InventoryMovementType type,
            String reason
    ) {

        if (quantity <= 0) {
            throw new BadRequestException(
                    "Quantity must be greater than zero"
            );
        }

        if (type != InventoryMovementType.PURCHASE
                && type != InventoryMovementType.RETURN) {

            throw new BadRequestException(
                    "Invalid movement type for increasing stock"
            );
        }

        ProductVariant variant =
                variantRepository.findById(variantId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "نوع محصول پیدا نشد"
                                )
                        );

        variant.setStock(
                variant.getStock() + quantity
        );

        InventoryMovement movement =
                new InventoryMovement();

        movement.setType(type);
        movement.setQuantity(quantity);
        movement.setReason(reason);
        movement.setVariant(variant);

        movementRepository.save(movement);
    }

    private InventoryMovementResponse mapToResponse(
            InventoryMovement movement
    ) {

        InventoryMovementResponse response =
                new InventoryMovementResponse();

        response.setId(
                movement.getId()
        );

        response.setType(
                movement.getType()
        );

        response.setQuantity(
                movement.getQuantity()
        );

        response.setReason(
                movement.getReason()
        );

        response.setVariantId(
                movement.getVariant().getId()
        );

        response.setVariantSku(
                movement.getVariant().getSku()
        );

        response.setCreatedAt(
                movement.getCreatedAt()
        );

        return response;
    }
}