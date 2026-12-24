package com.secondhand.bag_store.wishlist.service;

import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.product.entity.Product;
import com.secondhand.bag_store.product.repository.ProductRepository;
import com.secondhand.bag_store.user.entity.User;
import com.secondhand.bag_store.user.repository.UserRepository;
import com.secondhand.bag_store.wishlist.dto.WishlistItemRequest;
import com.secondhand.bag_store.wishlist.dto.WishlistItemResponse;
import com.secondhand.bag_store.wishlist.dto.WishlistResponse;
import com.secondhand.bag_store.wishlist.entity.Wishlist;
import com.secondhand.bag_store.wishlist.entity.WishlistItem;
import com.secondhand.bag_store.wishlist.repository.WishlistItemRepository;
import com.secondhand.bag_store.wishlist.repository.WishlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final WishlistItemRepository wishlistItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public WishlistService(
            WishlistRepository wishlistRepository,
            WishlistItemRepository wishlistItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository
    ) {
        this.wishlistRepository = wishlistRepository;
        this.wishlistItemRepository = wishlistItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public WishlistResponse getWishlist(Long userId) {

        Wishlist wishlist = getOrCreateWishlist(userId);

        return mapToResponse(wishlist);
    }

    public WishlistResponse addProduct(
            Long userId,
            WishlistItemRequest request
    ) {

        Wishlist wishlist =
                getOrCreateWishlist(userId);

        Product product =
                productRepository.findById(
                        request.getProductId()
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "محصول پیدا نشد"
                        )
                );

        if (!product.isActive()) {
            throw new BadRequestException(
                    "محصول در دسترس نیست"
            );
        }

        if (wishlistItemRepository
                .existsByWishlistIdAndProductId(
                        wishlist.getId(),
                        product.getId()
                )) {

            throw new BadRequestException(
                    "محصول در علاقمندی های شما موجود است"
            );
        }

        WishlistItem item = new WishlistItem();

        item.setWishlist(wishlist);
        item.setProduct(product);

        wishlist.getItems().add(item);

        wishlistRepository.save(wishlist);

        return mapToResponse(wishlist);
    }

    public WishlistResponse removeProduct(
            Long userId,
            Long productId
    ) {

        Wishlist wishlist =
                getOrCreateWishlist(userId);

        WishlistItem item =
                wishlistItemRepository
                        .findByWishlistIdAndProductId(
                                wishlist.getId(),
                                productId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "محصول در علاقمندی های شما نیست"
                                )
                        );

        wishlist.getItems().remove(item);

        wishlistRepository.save(wishlist);

        return mapToResponse(wishlist);
    }

    private Wishlist getOrCreateWishlist(Long userId) {

        return wishlistRepository
                .findByUserId(userId)
                .orElseGet(() -> {

                    User user =
                            userRepository.findById(userId)
                                    .orElseThrow(() ->
                                            new ResourceNotFoundException(
                                                    "کاربر پیدا نشد"
                                            )
                                    );

                    Wishlist wishlist =
                            new Wishlist();

                    wishlist.setUser(user);

                    return wishlistRepository.save(wishlist);
                });
    }

    private WishlistResponse mapToResponse(
            Wishlist wishlist
    ) {

        WishlistResponse response =
                new WishlistResponse();

        response.setId(wishlist.getId());

        List<WishlistItemResponse> items =
                new ArrayList<>();

        for (WishlistItem item :
                wishlist.getItems()) {

            items.add(
                    mapItemToResponse(item)
            );
        }

        response.setItems(items);

        return response;
    }

    private WishlistItemResponse mapItemToResponse(
            WishlistItem item
    ) {

        Product product =
                item.getProduct();

        WishlistItemResponse response =
                new WishlistItemResponse();

        response.setId(item.getId());

        response.setProductId(
                product.getId()
        );

        response.setProductName(
                product.getName()
        );

        response.setPrice(
                product.getDiscountedPrice() != null
                        ? product.getDiscountedPrice()
                        : product.getPrice()
        );

        if (product.getImages() != null
                && !product.getImages().isEmpty()) {

            response.setProductImageUrl(
                    product.getImages()
                            .get(0)
                            .getImageUrl()
            );
        }

        return response;
    }
}