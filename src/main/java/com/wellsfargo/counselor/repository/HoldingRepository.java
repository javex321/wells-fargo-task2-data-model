package com.wellsfargo.counselor.repository;

import com.wellsfargo.counselor.entity.Holding;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HoldingRepository extends JpaRepository<Holding, Long> {
}

