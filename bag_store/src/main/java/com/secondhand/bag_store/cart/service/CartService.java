package com.secondhand.bag_store.cart.service;

import com.secondhand.bag_store.cart.dto.AddCustomizedCartItemRequest;
import com.secondhand.bag_store.cart.dto.CartItemCustomizationSelectionResponse;
import com.secondhand.bag_store.cart.dto.CartItemRequest;
import com.secondhand.bag_store.cart.dto.CartItemResponse;
import com.secondhand.bag_store.cart.dto.CartResponse;
import com.secondhand.bag_store.cart.entity.Cart;
import com.secondhand.bag_store.cart.entity.CartItem;
import com.secondhand.bag_store.cart.entity.CartItemCustomizationValue;
import com.secondhand.bag_store.cart.repository.CartRepository;
import com.secondhand.bag_store.common.exception.BadRequestException;
import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.customization.entity.CustomizableBagModel;
import com.secondhand.bag_store.customization.entity.CustomizationOption;
import com.secondhand.bag_store.customization.entity.CustomizationOptionValue;
import com.secondhand.bag_store.customization.repository.CustomizableBagModelRepository;
import com.secondhand.bag_store.customization.repository.CustomizationOptionValueRepository;
import com.secondhand.bag_store.product.entity.ProductVariant;
import com.secondhand.bag_store.product.repository.ProductVariantRepository;
import com.secondhand.bag_store.product.service.ProductPricingService;
import com.secondhand.bag_store.user.entity.User;
import com.secondhand.bag_store.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductPricingService pricingService;
    private final CustomizableBagModelRepository bagModelRepository;
    private final CustomizationOptionValueRepository optionValueRepository;

    public CartService(
            CartRepository cartRepository,
            UserRepository userRepository,
            ProductVariantRepository variantRepository,
            ProductPricingService pricingService,
            CustomizableBagModelRepository bagModelRepository,
            CustomizationOptionValueRepository optionValueRepository
    ) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.variantRepository = variantRepository;
        this.pricingService = pricingService;
        this.bagModelRepository = bagModelRepository;
        this.optionValueRepository = optionValueRepository;
    }

    @Transactional
    public CartResponse getCart(Long userId) {

        Cart cart = getOrCreateCart(userId);

        return mapToResponse(cart);
    }

    public CartResponse addItem(
            Long userId,
            CartItemRequest request
    ) {

        Cart cart = getOrCreateCart(userId);

        ProductVariant variant =
                variantRepository.findById(request.getVariantId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "نوع محصول پیدا نشد"
                                )
                        );

        if (!variant.isActive()) {
            throw new BadRequestException(
                    "Product variant is not available"
            );
        }

        if (!variant.getProduct().isActive()) {
            throw new BadRequestException(
                    "Product is not available"
            );
        }

        if (request.getQuantity() <= 0) {
            throw new BadRequestException(
                    "Quantity must be greater than zero"
            );
        }

        CartItem existingItem =
                cart.getItems()
                        .stream()
                        .filter(item ->
                                !item.isCustomized()
                                        && item.getVariant().getId()
                                        == variant.getId()
                        )
                        .findFirst()
                        .orElse(null);

        if (existingItem == null) {

            if (request.getQuantity() > variant.getStock()) {
                throw new BadRequestException(
                        "Not enough stock"
                );
            }

            CartItem item = new CartItem();

            item.setCart(cart);
            item.setVariant(variant);
            item.setQuantity(request.getQuantity());

            cart.getItems().add(item);

        } else {

            int newQuantity =
                    existingItem.getQuantity()
                            + request.getQuantity();

            if (newQuantity > variant.getStock()) {
                throw new BadRequestException(
                        "Not enough stock"
                );
            }

            existingItem.setQuantity(newQuantity);
        }

        Cart saved = cartRepository.save(cart);

        return mapToResponse(saved);
    }

    /**
     * یک کیفِ سفارشی‌سازی‌شده را به سبد خرید اضافه می‌کند. برخلاف
     * {@link #addItem}، هیچ‌چیز از سمت کلاینت به‌عنوان درست فرض
     * نمی‌شود: مدل باید فعال باشد، هر مقدارِ انتخاب‌شده باید فعال
     * باشد، گزینه‌ی مربوطه باید فعال باشد و دقیقاً متعلق به همین
     * مدل باشد، و هر گزینه‌ی فعالِ این مدل که مقدار فعال دارد باید
     * دقیقاً یک مقدار انتخاب‌شده داشته باشد - نه صفر، نه بیشتر از
     * یک. قیمت هم مثل بقیه‌ی سبد خرید هرگز ذخیره نمی‌شود؛ هر بار از
     * روی basePrice مدل + additionalPrice مقادیر انتخاب‌شده محاسبه
     * می‌شود.
     */
    public CartResponse addCustomizedItem(
            Long userId,
            AddCustomizedCartItemRequest request
    ) {

        Cart cart = getOrCreateCart(userId);

        CustomizableBagModel model =
                bagModelRepository.findById(request.getModelId())
                        .filter(CustomizableBagModel::isActive)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "مدل کیف قابل‌سفارشی‌سازی پیدا نشد"
                                )
                        );

        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new BadRequestException(
                    "تعداد باید حداقل ۱ باشد"
            );
        }

        // تکراری بودن یک آی‌دی در لیست ورودی یعنی درخواست دستکاری‌شده
        // یا معیوب است - رد می‌شود تا سکوت‌آمیز نادیده گرفته نشود.
        Set<Long> requestedIds = new LinkedHashSet<>(request.getOptionValueIds());

        if (requestedIds.size() != request.getOptionValueIds().size()) {
            throw new BadRequestException(
                    "هر گزینه فقط می‌تواند یک بار انتخاب شود"
            );
        }

        List<CustomizationOptionValue> selectedValues =
                requestedIds.stream()
                        .map(id ->
                                optionValueRepository.findById(id)
                                        .filter(CustomizationOptionValue::isActive)
                                        .orElseThrow(() ->
                                                new BadRequestException(
                                                        "یکی از گزینه‌های انتخابی معتبر نیست"
                                                )
                                        )
                        )
                        .toList();

        // هر مقدار باید متعلق به یک گزینه‌ی فعال از همین مدل باشد -
        // نه از مدل دیگری، و نه از یک گزینه‌ی غیرفعال.
        for (CustomizationOptionValue value : selectedValues) {

            CustomizationOption option = value.getOption();

            if (!option.isActive()) {
                throw new BadRequestException(
                        "یکی از گزینه‌های انتخابی دیگر فعال نیست"
                );
            }

            if (option.getModel().getId() != model.getId()) {
                throw new BadRequestException(
                        "گزینه‌ی انتخابی متعلق به این مدل کیف نیست"
                );
            }
        }

        // هر گزینه حداکثر یک مقدار انتخابی مجاز است.
        Map<Long, Integer> selectionsPerOption = new HashMap<>();

        for (CustomizationOptionValue value : selectedValues) {

            long optionId = value.getOption().getId();

            int count = selectionsPerOption.merge(optionId, 1, Integer::sum);

            if (count > 1) {
                throw new BadRequestException(
                        "برای هر گزینه فقط یک مقدار می‌توان انتخاب کرد"
                );
            }
        }

        // هر گزینه‌ی فعالِ این مدل که حداقل یک مقدار فعال دارد، باید
        // انتخاب شده باشد - وگرنه پیش‌نمایش/قیمت ناقص می‌ماند.
        Set<Long> activeOptionIdsNeedingSelection = model.getOptions()
                .stream()
                .filter(CustomizationOption::isActive)
                .filter(opt -> opt.getValues().stream().anyMatch(CustomizationOptionValue::isActive))
                .map(CustomizationOption::getId)
                .collect(Collectors.toCollection(HashSet::new));

        activeOptionIdsNeedingSelection.removeAll(selectionsPerOption.keySet());

        if (!activeOptionIdsNeedingSelection.isEmpty()) {
            throw new BadRequestException(
                    "برای تکمیل سفارشی‌سازی باید همه‌ی گزینه‌ها انتخاب شوند"
            );
        }

        CartItem item = new CartItem();
        item.setCart(cart);
        item.setCustomizedModel(model);
        item.setQuantity(request.getQuantity());

        for (CustomizationOptionValue value : selectedValues) {
            CartItemCustomizationValue selection = new CartItemCustomizationValue();
            selection.setCartItem(item);
            selection.setOptionValue(value);
            item.getCustomizationValues().add(selection);
        }

        cart.getItems().add(item);

        Cart saved = cartRepository.save(cart);

        return mapToResponse(saved);
    }

    public CartResponse updateItem(
            Long userId,
            Long itemId,
            int quantity
    ) {

        if (quantity <= 0) {
            throw new BadRequestException(
                    "Quantity must be greater than zero"
            );
        }

        Cart cart = getOrCreateCart(userId);

        CartItem item =
                cart.getItems()
                        .stream()
                        .filter(i -> i.getId() == itemId)
                        .findFirst()
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Cart item not found"
                                )
                        );

        if (!item.isCustomized()) {

            ProductVariant variant = item.getVariant();

            if (!variant.isActive()
                    || !variant.getProduct().isActive()) {

                throw new BadRequestException(
                        "Product is no longer available"
                );
            }

            if (quantity > variant.getStock()) {
                throw new BadRequestException(
                        "Not enough stock"
                );
            }
        }
        // برای آیتم‌های سفارشی موجودی محدودی در کار نیست (ساخته
        // می‌شوند، از انبار کم نمی‌شوند)، پس فقط تعداد آپدیت می‌شود.

        item.setQuantity(quantity);

        Cart saved = cartRepository.save(cart);

        return mapToResponse(saved);
    }

    public CartResponse removeItem(
            Long userId,
            Long itemId
    ) {

        Cart cart = getOrCreateCart(userId);

        CartItem item =
                cart.getItems()
                        .stream()
                        .filter(i -> i.getId() == itemId)
                        .findFirst()
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Cart item not found"
                                )
                        );

        cart.getItems().remove(item);

        Cart saved = cartRepository.save(cart);

        return mapToResponse(saved);
    }

    public void clearCart(Long userId) {

        Cart cart = getOrCreateCart(userId);

        cart.getItems().clear();

        cartRepository.save(cart);
    }

    private Cart getOrCreateCart(Long userId) {

        return cartRepository
                .findByUserId(userId)
                .orElseGet(() -> {

                    User user =
                            userRepository.findById(userId)
                                    .orElseThrow(() ->
                                            new ResourceNotFoundException(
                                                    "کاربر پیدا نشد"
                                            )
                                    );

                    Cart cart = new Cart();

                    cart.setUser(user);

                    return cartRepository.save(cart);
                });
    }

    private CartResponse mapToResponse(Cart cart) {

        CartResponse response = new CartResponse();

        response.setId(cart.getId());

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cart.getItems()) {

            CartItemResponse itemResponse = item.isCustomized()
                    ? mapCustomizedItemToResponse(item)
                    : mapVariantItemToResponse(item);

            response.getItems().add(itemResponse);

            total = total.add(itemResponse.getLineTotal());
        }

        response.setTotal(total);

        return response;
    }

    private CartItemResponse mapVariantItemToResponse(CartItem item) {

        ProductVariant variant = item.getVariant();

        BigDecimal unitPrice = pricingService.getUnitPrice(variant);

        BigDecimal lineTotal =
                unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));

        CartItemResponse itemResponse = new CartItemResponse();

        itemResponse.setId(item.getId());
        itemResponse.setVariantId(variant.getId());
        itemResponse.setProductName(variant.getProduct().getName());
        itemResponse.setSku(variant.getSku());
        itemResponse.setColor(variant.getColor());
        itemResponse.setSize(variant.getSize());
        itemResponse.setUnitPrice(unitPrice);
        itemResponse.setQuantity(item.getQuantity());
        itemResponse.setLineTotal(lineTotal);

        return itemResponse;
    }

    private CartItemResponse mapCustomizedItemToResponse(CartItem item) {

        CustomizableBagModel model = item.getCustomizedModel();

        BigDecimal unitPrice = model.getBasePrice();

        List<CartItemCustomizationSelectionResponse> customizations =
                new ArrayList<>();

        for (CartItemCustomizationValue selection : item.getCustomizationValues()) {

            CustomizationOptionValue value = selection.getOptionValue();
            CustomizationOption option = value.getOption();

            BigDecimal additionalPrice = value.getAdditionalPrice() == null
                    ? BigDecimal.ZERO
                    : value.getAdditionalPrice();

            unitPrice = unitPrice.add(additionalPrice);

            customizations.add(new CartItemCustomizationSelectionResponse(
                    option.getId(),
                    option.getName(),
                    value.getId(),
                    value.getName(),
                    value.getColorHex(),
                    additionalPrice
            ));
        }

        BigDecimal lineTotal =
                unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));

        CartItemResponse itemResponse = new CartItemResponse();

        itemResponse.setId(item.getId());
        itemResponse.setProductName(model.getName());
        itemResponse.setUnitPrice(unitPrice);
        itemResponse.setQuantity(item.getQuantity());
        itemResponse.setLineTotal(lineTotal);
        itemResponse.setCustomizedModelId(model.getId());
        itemResponse.setCustomizedModelName(model.getName());
        itemResponse.setCustomizedModelSlug(model.getSlug());
        itemResponse.setCustomizations(customizations);

        return itemResponse;
    }
}
