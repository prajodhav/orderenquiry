package dev.lydtech.orderenquiry.postgresql;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemDetailsRepository extends JpaRepository<ItemDetailsEntity, String> {
}
