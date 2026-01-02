package com.example.javabigwork.entity.equipment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface EquipmentRepository extends JpaRepository<Equipment, Integer> {


    @Query(value = "select e from Equipment e where e.name like :findCondition")
    Page<Equipment> findByCondition(String findCondition, Pageable pageable);


    @Query("select e from Equipment e where " +
            "(:typeKey is null or :typeKey = '' or e.type like %:typeKey%) and " +
            "(:nameKey is null or :nameKey = '' or e.name like %:nameKey%) and " +
            "(:departmentKey is null or :departmentKey = '' or e.department like %:departmentKey%) and " +
            "(:priceKey1 is null or :priceKey1 = '' or e.price >= :priceKey1) and " +
            "(:priceKey2 is null or :priceKey2 = '' or e.price <= :priceKey2) and"+
            "(:numKey1 is null or :numKey1 = '' or e.num >= :numKey1) and"+
            "(:numKey2 is null or :numKey2 = '' or e.num <= :numKey2)")
    Page<Equipment> findEquipmentPage(String typeKey,String nameKey,String departmentKey,String priceKey1,String priceKey2,String numKey1,String numKey2,Pageable pageable);

    Equipment findById(int id);
}