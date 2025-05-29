package com.coursework.miwrp.repositories;

import com.coursework.miwrp.models.EnterpriseData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EnterpriseDataRepository extends JpaRepository<EnterpriseData, Long> {
}
