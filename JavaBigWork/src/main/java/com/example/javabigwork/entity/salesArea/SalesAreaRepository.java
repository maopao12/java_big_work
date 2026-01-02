package com.example.javabigwork.entity.salesArea;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SalesAreaRepository extends JpaRepository<SalesArea, Integer> {

    @Query(value = "select sa from SalesArea sa where sa.name like :findCondition")
    Page<SalesArea> findByCondition(String findCondition, Pageable pageable);
}
