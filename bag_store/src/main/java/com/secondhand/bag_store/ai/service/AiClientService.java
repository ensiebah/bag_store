package com.secondhand.bag_store.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.secondhand.bag_store.common.exception.BadRequestException;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiClientService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    private final String apiKey;
    private final String model;

    private final ProductSearchToolService productSearchToolService;
    private final OrderToolService orderToolService;

    private final ProductRecommendationToolService
            productRecommendationToolService;
    public AiClientService(
            RestClient.Builder restClientBuilder,
            ObjectMapper objectMapper,

            @Value("${app.ai.api-key:}")
            String apiKey,

            @Value("${app.ai.model:gpt-5.6-luna}")
            String model,

            ProductSearchToolService productSearchToolService,
            OrderToolService orderToolService, ProductRecommendationToolService productRecommendationToolService
    ) {

        this.restClient =
                restClientBuilder
                        .baseUrl(
                                "https://api.openai.com"
                        )
                        .build();

        this.objectMapper =
                objectMapper;

        this.apiKey =
                apiKey;

        this.model =
                model;

        this.productSearchToolService =
                productSearchToolService;

        this.orderToolService =
                orderToolService;
        this.productRecommendationToolService = productRecommendationToolService;
    }

    public String generateResponse(
            String systemInstructions,
            String input,
            Long userId
    ) {

        if (apiKey == null
                || apiKey.isBlank()) {

            throw new BadRequestException(
                    "AI API key is not configured"
            );
        }

        try {

            List<JsonNode> conversation =
                    new ArrayList<>();

            conversation.add(
                    objectMapper.createObjectNode()
                            .put(
                                    "role",
                                    "user"
                            )
                            .put(
                                    "content",
                                    input
                            )
            );

            /*
             * Maximum number of tool rounds.
             *
             * This prevents an accidental infinite
             * tool-calling loop.
             */
            for (int round = 0; round < 3; round++) {

                JsonNode response =
                        callModel(
                                systemInstructions,
                                conversation
                        );

                JsonNode output =
                        response.path(
                                "output"
                        );

                if (!output.isArray()) {

                    throw new BadRequestException(
                            "Invalid AI response"
                    );
                }

                boolean hasToolCall =
                        false;

                String finalText =
                        extractText(
                                output
                        );

                /*
                 * We must preserve model output items
                 * for the next Responses API turn.
                 */
                for (JsonNode item :
                        output) {

                    if ("function_call".equals(
                            item.path("type")
                                    .asText()
                    )) {

                        hasToolCall = true;

                        conversation.add(
                                item
                        );

                        String functionName =
                                item.path("name")
                                        .asText();

                        String arguments =
                                item.path("arguments")
                                        .asText();

                        String callId =
                                item.path("call_id")
                                        .asText();

                        String toolResult =
                                executeTool(
                                        functionName,
                                        arguments,
                                        userId
                                );

                        conversation.add(
                                createToolResult(
                                        callId,
                                        toolResult
                                )
                        );
                    } else {

                        conversation.add(
                                item
                        );
                    }
                }

                if (!hasToolCall) {

                    if (finalText == null
                            || finalText.isBlank()) {

                        throw new BadRequestException(
                                "AI returned an empty response"
                        );
                    }

                    return finalText;
                }
            }

            throw new BadRequestException(
                    "AI tool-calling limit reached"
            );

        } catch (BadRequestException exception) {

            throw exception;

        } catch (Exception exception) {

            throw new BadRequestException(
                    "AI service is currently unavailable"
            );
        }
    }

    private JsonNode callModel(
            String instructions,
            List<JsonNode> input
    ) {

        Map<String, Object> request =
                new HashMap<>();

        request.put(
                "model",
                model
        );

        request.put(
                "instructions",
                instructions
        );

        request.put(
                "input",
                input
        );

        request.put(
                "tools",
                buildTools()
        );

        request.put(
                "tool_choice",
                "auto"
        );

        request.put(
                "max_output_tokens",
                1000
        );

        String raw =
                restClient
                        .post()
                        .uri(
                                "/v1/responses"
                        )
                        .header(
                                "Authorization",
                                "Bearer " + apiKey
                        )
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .body(request)
                        .retrieve()
                        .body(String.class);

        try {

            return objectMapper.readTree(raw);

        } catch (Exception exception) {

            throw new BadRequestException(
                    "Invalid response from AI service"
            );
        }
    }

    private List<Map<String, Object>> buildTools() {

        List<Map<String, Object>> tools =
                new ArrayList<>();

        Map<String, Object> searchProducts =
                new HashMap<>();

        searchProducts.put(
                "type",
                "function"
        );

        searchProducts.put(
                "name",
                "search_products"
        );

        searchProducts.put(
                "description",
                """
                Search the store catalog for products matching
                the customer's request. Use this when the customer
                asks for recommendations, available products,
                prices, colors, categories, brands, or stock.
                Never invent product information when this tool
                can provide the real data.
                """
        );

        Map<String, Object> searchParameters =
                new HashMap<>();

        searchParameters.put(
                "type",
                "object"
        );

        Map<String, Object> properties =
                new HashMap<>();

        properties.put(
                "keyword",
                stringProperty(
                        "Product search keywords"
                )
        );

        properties.put(
                "category",
                stringProperty(
                        "Product category name"
                )
        );

        properties.put(
                "minPrice",
                numberProperty(
                        "Minimum final product price"
                )
        );

        properties.put(
                "maxPrice",
                numberProperty(
                        "Maximum final product price"
                )
        );

        properties.put(
                "brand",
                stringProperty(
                        "Product brand"
                )
        );

        properties.put(
                "color",
                stringProperty(
                        "Product color"
                )
        );

        properties.put(
                "limit",
                integerProperty(
                        "Maximum number of products to return"
                )
        );

        searchParameters.put(
                "properties",
                properties
        );

        searchProducts.put(
                "parameters",
                searchParameters
        );

        tools.add(
                searchProducts
        );

        Map<String, Object> orderStatus =
                new HashMap<>();

        orderStatus.put(
                "type",
                "function"
        );

        orderStatus.put(
                "name",
                "get_my_order_status"
        );

        orderStatus.put(
                "description",
                """
                Get the status and details of an order belonging
                to the currently authenticated customer.
                Use this only when the customer asks about their order.
                """
        );

        Map<String, Object> orderParameters =
                new HashMap<>();

        orderParameters.put(
                "type",
                "object"
        );

        Map<String, Object> orderProperties =
                new HashMap<>();

        orderProperties.put(
                "orderNumber",
                stringProperty(
                        "The customer's order number"
                )
        );

        orderParameters.put(
                "properties",
                orderProperties
        );

        orderParameters.put(
                "required",
                List.of(
                        "orderNumber"
                )
        );

        orderStatus.put(
                "parameters",
                orderParameters
        );

        tools.add(
                orderStatus
        );
        Map<String, Object> recommendProducts =
                new HashMap<>();

        recommendProducts.put(
                "type",
                "function"
        );

        recommendProducts.put(
                "name",
                "recommend_products"
        );

        recommendProducts.put(
                "description",
                """
                Recommend the best products for the customer's needs.
                Use this when the customer is asking for buying advice,
                recommendations, comparisons or wants the best options
                within a budget.
                """.trim()
        );

        Map<String, Object> recommendationParameters =
                new HashMap<>();

        recommendationParameters.put(
                "type",
                "object"
        );

        Map<String, Object> recommendationProperties =
                new HashMap<>();

        recommendationProperties.put(
                "category",
                stringProperty(
                        "Preferred product category"
                )
        );

        recommendationProperties.put(
                "color",
                stringProperty(
                        "Preferred color"
                )
        );

        recommendationProperties.put(
                "material",
                stringProperty(
                        "Preferred material"
                )
        );

        recommendationProperties.put(
                "maxPrice",
                numberProperty(
                        "Maximum acceptable final price"
                )
        );

        recommendationProperties.put(
                "limit",
                integerProperty(
                        "Number of recommendations"
                )
        );

        recommendationParameters.put(
                "properties",
                recommendationProperties
        );

        recommendProducts.put(
                "parameters",
                recommendationParameters
        );

        tools.add(
                recommendProducts
        );

        return tools;
    }

    private Map<String, Object> stringProperty(
            String description
    ) {

        Map<String, Object> property =
                new HashMap<>();

        property.put(
                "type",
                "string"
        );

        property.put(
                "description",
                description
        );

        return property;
    }

    private Map<String, Object> numberProperty(
            String description
    ) {

        Map<String, Object> property =
                new HashMap<>();

        property.put(
                "type",
                "number"
        );

        property.put(
                "description",
                description
        );

        return property;
    }

    private Map<String, Object> integerProperty(
            String description
    ) {

        Map<String, Object> property =
                new HashMap<>();

        property.put(
                "type",
                "integer"
        );

        property.put(
                "description",
                description
        );

        return property;
    }

    private String executeTool(
            String functionName,
            String arguments,
            Long userId
    ) {

        try {

            JsonNode args =
                    objectMapper.readTree(
                            arguments
                    );

            return switch (functionName) {

                case "search_products" -> {

                    String keyword =
                            textArg(
                                    args,
                                    "keyword"
                            );

                    String category =
                            textArg(
                                    args,
                                    "category"
                            );

                    BigDecimal minPrice =
                            decimalArg(
                                    args,
                                    "minPrice"
                            );

                    BigDecimal maxPrice =
                            decimalArg(
                                    args,
                                    "maxPrice"
                            );

                    String brand =
                            textArg(
                                    args,
                                    "brand"
                            );

                    String color =
                            textArg(
                                    args,
                                    "color"
                            );

                    Integer limit =
                            integerArg(
                                    args,
                                    "limit"
                            );

                    yield productSearchToolService
                            .searchProducts(
                                    keyword,
                                    category,
                                    minPrice,
                                    maxPrice,
                                    brand,
                                    color,
                                    limit
                            );
                }

                case "get_my_order_status" -> {

                    String orderNumber =
                            textArg(
                                    args,
                                    "orderNumber"
                            );

                    if (orderNumber == null
                            || orderNumber.isBlank()) {

                        yield """
                                {"error":"Order number is required"}
                                """;
                    }

                    yield orderToolService
                            .getMyOrderStatus(
                                    userId,
                                    orderNumber
                            );
                }
                case "recommend_products" -> {

                    String category =
                            textArg(
                                    args,
                                    "category"
                            );

                    String color =
                            textArg(
                                    args,
                                    "color"
                            );

                    String material =
                            textArg(
                                    args,
                                    "material"
                            );

                    BigDecimal maxPrice =
                            decimalArg(
                                    args,
                                    "maxPrice"
                            );

                    Integer limit =
                            integerArg(
                                    args,
                                    "limit"
                            );

                    yield productRecommendationToolService
                            .recommendProducts(
                                    category,
                                    color,
                                    material,
                                    maxPrice,
                                    limit
                            );
                }

                default ->
                        """
                        {"error":"Unknown tool"}
                        """;
            };

        } catch (Exception exception) {

            /*
             * Tool errors are returned to the model as data.
             * The model can then explain the problem naturally.
             */
            try {

                return objectMapper.writeValueAsString(
                        Map.of(
                                "error",
                                exception.getMessage()
                                        == null
                                        ? "Tool execution failed"
                                        : exception.getMessage()
                        )
                );

            } catch (Exception ignored) {

                return """
                        {"error":"Tool execution failed"}
                        """;
            }
        }
    }

    private JsonNode createToolResult(
            String callId,
            String result
    ) {

        return objectMapper.createObjectNode()
                .put(
                        "type",
                        "function_call_output"
                )
                .put(
                        "call_id",
                        callId
                )
                .put(
                        "output",
                        result
                );
    }

    private String extractText(
            JsonNode output
    ) {

        StringBuilder result =
                new StringBuilder();

        for (JsonNode item :
                output) {

            if (!"message".equals(
                    item.path("type")
                            .asText()
            )) {
                continue;
            }

            JsonNode content =
                    item.path(
                            "content"
                    );

            if (!content.isArray()) {
                continue;
            }

            for (JsonNode contentItem :
                    content) {

                if ("output_text".equals(
                        contentItem.path(
                                "type"
                        ).asText()
                )) {

                    String text =
                            contentItem.path(
                                    "text"
                            ).asText("");

                    if (!text.isBlank()) {

                        if (!result.isEmpty()) {
                            result.append("\n");
                        }

                        result.append(text);
                    }
                }
            }
        }

        return result.toString()
                .trim();
    }

    private String textArg(
            JsonNode node,
            String field
    ) {

        JsonNode value =
                node.get(field);

        if (value == null
                || value.isNull()) {

            return null;
        }

        String result =
                value.asText();

        return result.isBlank()
                ? null
                : result.trim();
    }

    private BigDecimal decimalArg(
            JsonNode node,
            String field
    ) {

        JsonNode value =
                node.get(field);

        if (value == null
                || value.isNull()) {

            return null;
        }

        if (!value.isNumber()) {
            return null;
        }

        return value.decimalValue();
    }

    private Integer integerArg(
            JsonNode node,
            String field
    ) {

        JsonNode value =
                node.get(field);

        if (value == null
                || value.isNull()) {

            return null;
        }

        if (!value.isInt()
                && !value.isLong()) {

            return null;
        }

        return value.asInt();
    }
}