package dev.lydtech.orderenquiry.service;

import dev.lydtech.orderenquiry.postgresql.ItemDetailsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItemCategoryService {

    private static final String DEFAULT_CATEGORY = "Z";

    private final ItemDetailsRepository itemDetailsRepository;

    public String getItemCategory(String itemId) {
        return itemDetailsRepository.findById(itemId)
                .map(e -> {
                    String typeCd = e.getTypeCd();
                    return (typeCd != null) ? typeCd : DEFAULT_CATEGORY;
                })
                .orElseGet(() -> {
                    log.info("Item not found in item_details: {}", itemId);
                    return DEFAULT_CATEGORY;
                });
    }
}
