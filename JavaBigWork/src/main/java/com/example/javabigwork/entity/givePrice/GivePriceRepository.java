package com.example.javabigwork.entity.givePrice;

import com.example.javabigwork.entity.equipment.Equipment;
import com.example.javabigwork.entity.projectChance.ProjectChance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface GivePriceRepository extends JpaRepository<GivePrice, Integer> {
    @Query("select g from GivePrice g where " +
            "(:equipmentName is null or :equipmentName = '' or g.equipment.name like %:equipmentName%) and " +
            "(:clientName is null or :clientName = '' or g.client.name like %:clientName%)")
    public Page findGivePricePage(String equipmentName,String clientName, Pageable pageable);

    public GivePrice findById(int id);
}
