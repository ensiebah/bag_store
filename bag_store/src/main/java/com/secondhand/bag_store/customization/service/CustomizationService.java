package com.secondhand.bag_store.customization.service;

import com.secondhand.bag_store.common.exception.ResourceNotFoundException;
import com.secondhand.bag_store.customization.dto.CustomizableBagModelDetailResponse;
import com.secondhand.bag_store.customization.dto.CustomizableBagModelSummaryResponse;
import com.secondhand.bag_store.customization.dto.CustomizationOptionResponse;
import com.secondhand.bag_store.customization.dto.CustomizationOptionValueResponse;
import com.secondhand.bag_store.customization.entity.CustomizableBagModel;
import com.secondhand.bag_store.customization.entity.CustomizationOption;
import com.secondhand.bag_store.customization.entity.CustomizationOptionValue;
import com.secondhand.bag_store.customization.repository.CustomizableBagModelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CustomizationService {

    private final CustomizableBagModelRepository bagModelRepository;

    public CustomizationService(CustomizableBagModelRepository bagModelRepository) {
        this.bagModelRepository = bagModelRepository;
    }

    /**
     * Every active, customizable model - just enough to render a
     * "pick a model to customize" gallery. Full option data comes
     * from getModelConfiguration() once one is picked.
     */
    public List<CustomizableBagModelSummaryResponse> getActiveModels() {

        return bagModelRepository
                .findAllActiveOrdered()
                .stream()
                .map(this::mapToSummary)
                .toList();
    }

    /**
     * The full, ready-to-render configuration for one model: base
     * image + every active option and active option value, in
     * display order. Never trusts anything from the caller beyond
     * the slug - every filter here (model active, option active,
     * value active) is enforced server-side regardless of what a
     * malicious or stale frontend might try to render.
     */
    public CustomizableBagModelDetailResponse getModelConfiguration(String slug) {

        CustomizableBagModel model = bagModelRepository
                .findBySlug(slug)
                .filter(CustomizableBagModel::isActive)
                .orElseThrow(() ->
                        new ResourceNotFoundException("مدل کیف قابل‌سفارشی‌سازی پیدا نشد")
                );

        List<CustomizationOptionResponse> options = model.getOptions()
                .stream()
                .filter(CustomizationOption::isActive)
                // belongs-to-model is implicit: we only ever read from
                // model.getOptions(), never from an option id supplied
                // by the caller, so there is no path for an option
                // from a different model to end up in this response.
                .sorted(Comparator.comparingInt(CustomizationOption::getDisplayOrder))
                .map(this::mapOptionToResponse)
                .toList();

        return new CustomizableBagModelDetailResponse(
                model.getId(),
                model.getName(),
                model.getSlug(),
                model.getDescription(),
                model.getBasePrice(),
                model.getBaseImageUrl(),
                options
        );
    }

    private CustomizationOptionResponse mapOptionToResponse(CustomizationOption option) {

        List<CustomizationOptionValueResponse> values = option.getValues()
                .stream()
                .filter(CustomizationOptionValue::isActive)
                .sorted(Comparator.comparingInt(CustomizationOptionValue::getDisplayOrder))
                .map(this::mapValueToResponse)
                .toList();

        return new CustomizationOptionResponse(
                option.getId(),
                option.getName(),
                option.getType(),
                option.getLayerKey(),
                option.getDisplayOrder(),
                values
        );
    }

    private CustomizationOptionValueResponse mapValueToResponse(CustomizationOptionValue value) {

        return new CustomizationOptionValueResponse(
                value.getId(),
                value.getName(),
                value.getColorHex(),
                value.getAdditionalPrice(),
                value.getLayerImageUrl(),
                value.getDisplayOrder()
        );
    }

    private CustomizableBagModelSummaryResponse mapToSummary(CustomizableBagModel model) {

        return new CustomizableBagModelSummaryResponse(
                model.getId(),
                model.getName(),
                model.getSlug(),
                model.getBasePrice(),
                model.getBaseImageUrl()
        );
    }
}
