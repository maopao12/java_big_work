package com.example.javabigwork.entity.projectChance;

import com.example.javabigwork.entity.keyContact.KeyContact;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;


public interface ProjectChanceRepository extends JpaRepository<ProjectChance, Integer> {


    @Query("select p from ProjectChance p " +
            "left join p.client c " +
            "left join p.area a " +
            "left join p.principal pr " +
            "where " +
            "(:nameKey is null or :nameKey = '' or p.name like %:nameKey%) and" +
            "(:projectNameKey is null or :projectNameKey = '' or p.projectName like %:projectNameKey%) and" +
            "(:clientNameKey is null or :clientNameKey = '' or c.name like %:clientNameKey%) and" +
            "(:areaNameKey is null or :areaNameKey = '' or a.name like %:areaNameKey%) and" +
            "(:stateKey is null or :stateKey = '' or p.state like %:stateKey%) and" +
            "(:principalNameKey is null or :principalNameKey = '' or pr.name like %:principalNameKey%)")
    public Page findProjectChancePage(String nameKey,String projectNameKey,String clientNameKey,String areaNameKey,String stateKey,String principalNameKey, Pageable pageable);

    public ProjectChance findById(int id);

    @Modifying
    @Transactional
    @Query("UPDATE ProjectChance p SET p.state = '已关闭',p.closeReason=:closeString WHERE p.id = :closeId")
    int updateContentById(String closeString,int closeId);
}