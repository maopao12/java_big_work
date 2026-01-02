package com.example.javabigwork.entity.keyContact;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface KeyContactRepository extends JpaRepository<KeyContact, Integer> {

    @Query(value = "select kc from KeyContact kc where kc.name like :findCondition")
    Page<KeyContact> findByCondition(@Param("findCondition") String findCondition, Pageable pageable);

    @Query("select kc from KeyContact kc where kc.client.clientId = :clientId and kc.state = '正常'")
    List<KeyContact> findByClientId(@Param("clientId") int clientId);
}