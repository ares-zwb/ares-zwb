package com.campus.textbook.repository;

import com.campus.textbook.entity.Store;
import com.campus.textbook.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StoreRepository extends JpaRepository<Store, Long> {

    Optional<Store> findByMerchant(User merchant);

    Optional<Store> findByMerchantId(Long merchantId);

    boolean existsByMerchant(User merchant);
}
