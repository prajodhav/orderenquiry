package dev.lydtech.orderenquiry.service;

import dev.lydtech.orderenquiry.cassandra.ItemOrderEntity;
import dev.lydtech.orderenquiry.cassandra.ItemOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderDataLoadService {

    static final String REDIS_KEY = "order-created";

    private final ItemOrderRepository itemOrderRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    @Scheduled(fixedRate = 600_000)
    public void loadOrdersToRedis() {
        log.info("Loading all orders from Cassandra into Redis hash '{}'", REDIS_KEY);
        List<ItemOrderEntity> all = itemOrderRepository.findAll();
        Map<String, List<ItemOrderEntity>> byItem = all.stream()
                .collect(Collectors.groupingBy(e -> e.getKey().getItem()));
        redisTemplate.delete(REDIS_KEY);
        if (!byItem.isEmpty()) {
            redisTemplate.opsForHash().putAll(REDIS_KEY, byItem);
            redisTemplate.expire(REDIS_KEY, Duration.ofMinutes(10));
        }
        log.info("Loaded {} distinct items ({} total orders) into Redis hash '{}'",
                byItem.size(), all.size(), REDIS_KEY);
    }
}
