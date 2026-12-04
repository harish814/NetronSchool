package com.school.backoffice.repository;

import com.school.backoffice.model.FeeComponent;
import com.school.backoffice.model.FeeStructure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeeComponentRepository extends JpaRepository<FeeComponent, Long> {
    List<FeeComponent> findByFeeStructureOrderByDisplayOrderAsc(FeeStructure feeStructure);
    
    List<FeeComponent> findByFeeStructureAndType(FeeStructure feeStructure, FeeComponent.FeeComponentType type);

    // Missing method for FeeService
    List<FeeComponent> findByIsActiveTrue();
}
