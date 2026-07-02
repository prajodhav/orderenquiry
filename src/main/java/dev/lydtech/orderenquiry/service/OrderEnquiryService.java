package dev.lydtech.orderenquiry.service;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.AsyncResultSet;
import com.datastax.oss.driver.api.core.cql.PreparedStatement;
import com.datastax.oss.driver.api.core.cql.Row;
import dev.lydtech.orderenquiry.cassandra.ItemOrderEntity;
import dev.lydtech.orderenquiry.cassandra.ItemOrderKey;
import dev.lydtech.orderenquiry.cassandra.ItemOrderRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderEnquiryService {

    private final ItemOrderRepository itemOrderRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final CqlSession cqlSession;

    @Value("${orderenquiry.use-redis}")
    private boolean useRedis;

    private PreparedStatement findByItemStmt;

    @PostConstruct
    public void prepareStatements() {
        findByItemStmt = cqlSession.prepare(
                "SELECT item, order_id, status, last_upd_ts FROM item_order WHERE item = ?");
    }

    @Cacheable(cacheNames = "orders-created", key = "#item")
    public List<ItemOrderEntity> getOrdersByItem(String item) {
        log.info("Cache miss — querying Cassandra for item: {}", item);
        return itemOrderRepository.findByKeyItem(item);
    }

    public List<ItemOrderEntity> getOrdersByItems(List<String> items) {
        if (useRedis) {
            log.info("Fetching {} items from Redis", items.size());
            return getOrdersByItemsFromRedis(items);
        } else {
            log.info("Fetching {} items from Cassandra async", items.size());
            return getOrdersByItemsFromCassandra(items);
        }
    }

    @SuppressWarnings("unchecked")
    private List<ItemOrderEntity> getOrdersByItemsFromRedis(List<String> items) {
        List<Object> values = redisTemplate.opsForHash().multiGet(
                OrderDataLoadService.REDIS_KEY, new ArrayList<>(items));
        return values.stream()
                .filter(Objects::nonNull)
                .flatMap(v -> ((List<ItemOrderEntity>) v).stream())
                .collect(Collectors.toList());
    }

    private List<ItemOrderEntity> getOrdersByItemsFromCassandra(List<String> items) {
        List<CompletableFuture<List<ItemOrderEntity>>> futures = items.stream()
                .map(item -> cqlSession.executeAsync(findByItemStmt.bind(item))
                        .toCompletableFuture()
                        .thenApply(this::mapResultSet))
                .collect(Collectors.toList());

        return futures.stream()
                .map(CompletableFuture::join)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    private List<ItemOrderEntity> mapResultSet(AsyncResultSet rs) {
        List<ItemOrderEntity> result = new ArrayList<>();
        for (Row row : rs.currentPage()) {
            ItemOrderKey key = new ItemOrderKey(
                    row.getString("item"),
                    row.getString("order_id"));
            result.add(new ItemOrderEntity(key, row.getString("status"), row.getInstant("last_upd_ts")));
        }
        return result;
    }
}
