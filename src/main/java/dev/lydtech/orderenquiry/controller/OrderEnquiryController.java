package dev.lydtech.orderenquiry.controller;

import dev.lydtech.orderenquiry.cassandra.ItemOrderEntity;
import dev.lydtech.orderenquiry.service.OrderEnquiryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/order/enquiry/created")
@RequiredArgsConstructor
public class OrderEnquiryController {

    private final OrderEnquiryService orderEnquiryService;

    @GetMapping("/{item}")
    public ResponseEntity<List<ItemOrderEntity>> getOrdersByItem(@PathVariable String item) {
        log.info("Received enquiry for item: {}", item);
        return ResponseEntity.ok(orderEnquiryService.getOrdersByItem(item));
    }

    @PutMapping
    public ResponseEntity<List<ItemOrderEntity>> getOrdersByItems(@RequestBody List<String> items) {
        log.info("Received batch enquiry for {} items", items.size());
        return ResponseEntity.ok(orderEnquiryService.getOrdersByItems(items));
    }
}
