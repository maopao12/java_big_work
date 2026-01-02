package com.example.javabigwork.entity.keyContact;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface KeyContactRepository extends JpaRepository<KeyContact, Integer> {

    // 【核心修复】列表查询强制过滤掉 '待审核' 的数据
    @Query(value = "select kc from KeyContact kc where kc.name like :findCondition and kc.state = '正常'")
    Page<KeyContact> findByCondition(@Param("findCondition") String findCondition, Pageable pageable);

    // 下拉框查询也强制过滤
    @Query("select kc from KeyContact kc where kc.client.clientId = :clientId and kc.state = '正常'")
    List<KeyContact> findByClientId(@Param("clientId") int clientId);
}