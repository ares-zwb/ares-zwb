package com.campus.textbook.service;

import com.campus.textbook.entity.Store;
import com.campus.textbook.entity.User;
import com.campus.textbook.repository.StoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StoreService {

    private final StoreRepository storeRepository;

    public StoreService(StoreRepository storeRepository) {
        this.storeRepository = storeRepository;
    }

    public Store getByMerchant(User merchant) {
        return storeRepository.findByMerchant(merchant).orElse(null);
    }

    public Store getByMerchantId(Long merchantId) {
        return storeRepository.findByMerchantId(merchantId).orElse(null);
    }

    @Transactional
    public Store createOrUpdate(User merchant, String storeName, String description, String address, String contactPhone, String logo) {
        Store store = storeRepository.findByMerchant(merchant).orElse(new Store());
        store.setMerchant(merchant);
        store.setStoreName(storeName);
        store.setDescription(description);
        store.setAddress(address);
        store.setContactPhone(contactPhone);
        if (logo != null) store.setLogo(logo);
        store.setUpdateTime(java.time.LocalDateTime.now());
        if (store.getId() == null) {
            store.setCreateTime(java.time.LocalDateTime.now());
        }
        return storeRepository.save(store);
    }
}
