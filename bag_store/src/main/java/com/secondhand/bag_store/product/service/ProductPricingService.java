package com.secondhand.bag_store.product.service;

import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.product.entity.Product;
import com.secondhand.bag_store.product.entity.ProductVariant;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class ProductPricingService {

    public BigDecimal getBasePrice(Product product) {

        if (product == null) {
            throw new BadRequestException("محصول الزامی است");
        }

        BigDecimal regularPrice = product.getPrice();

        if (regularPrice == null || regularPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("قیمت محصول نامعتبر است");
        }

        BigDecimal discountedPrice = product.getDiscountedPrice();

        if (discountedPrice == null) {
            return regularPrice;
        }

        if (discountedPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("قیمت با تخفیف نمی‌تواند منفی باشد");
        }

        if (discountedPrice.compareTo(regularPrice) > 0) {
            throw new BadRequestException(
                    "تخفیف نمیتواند از قیمت محصول بیشتر باشد"
            );
        }

        return discountedPrice;
    }

    public BigDecimal getUnitPrice(ProductVariant variant) {

        if (variant == null) {
            throw new BadRequestException("گزینه محصول الزامی است");
        }

        BigDecimal additionalPrice = variant.getAdditionalPrice();

        if (additionalPrice == null) {
            additionalPrice = BigDecimal.ZERO;
        }

        if (additionalPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException(
                    "نمیتواند منفی باشد"
            );
        }

        return getBasePrice(variant.getProduct())
                .add(additionalPrice);
    }
}