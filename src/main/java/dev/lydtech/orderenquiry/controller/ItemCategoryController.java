package dev.lydtech.orderenquiry.controller;

import dev.lydtech.orderenquiry.service.ItemCategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/item/category")
@RequiredArgsConstructor
public class ItemCategoryController {

    private final ItemCategoryService itemCategoryService;

    @GetMapping("/{itemId}")
    public ResponseEntity<String> getItemCategory(@PathVariable String itemId) {
        log.info("Received item category enquiry for itemId: {}", itemId);
        return ResponseEntity.ok(itemCategoryService.getItemCategory(itemId));
    }
}
