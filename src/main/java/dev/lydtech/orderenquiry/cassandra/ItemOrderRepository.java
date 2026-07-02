package dev.lydtech.orderenquiry.cassandra;

import org.springframework.data.cassandra.repository.CassandraRepository;

import java.util.List;

public interface ItemOrderRepository extends CassandraRepository<ItemOrderEntity, ItemOrderKey> {

    List<ItemOrderEntity> findByKeyItem(String item);
}
