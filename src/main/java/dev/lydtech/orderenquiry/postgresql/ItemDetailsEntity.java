package dev.lydtech.orderenquiry.postgresql;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "item_details", schema = "app")
@Data
@NoArgsConstructor
public class ItemDetailsEntity {

    @Id
    @Column(name = "item_id")
    private String itemId;

    @Column(name = "type_cd")
    private String typeCd;
}
