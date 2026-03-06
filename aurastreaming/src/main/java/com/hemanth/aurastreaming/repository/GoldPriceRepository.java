package com.hemanth.aurastreaming.repository;

import com.hemanth.aurastreaming.entity.GoldPriceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GoldPriceRepository extends JpaRepository<GoldPriceEntity, Long> {
    // Spring Data JPA automatically provides save(), findAll(), etc.
    // You can add custom queries here later, e.g., finding prices between two dates.
}