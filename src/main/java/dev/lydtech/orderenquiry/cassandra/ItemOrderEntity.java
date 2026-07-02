package dev.lydtech.orderenquiry.cassandra;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.io.Serializable;
import java.time.Instant;

@Table("item_order")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemOrderEntity implements Serializable {

    @PrimaryKey
    private ItemOrderKey key;

    private String status;

    @Column("last_upd_ts")
    private Instant lastUpdTs;
}
