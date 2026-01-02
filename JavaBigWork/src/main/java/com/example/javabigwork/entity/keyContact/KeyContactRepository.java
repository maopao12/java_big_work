package com.example.javabigwork.entity.keyContact;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface KeyContactRepository extends JpaRepository<KeyContact, Integer> {

    KeyContact findById(int id);

    @Query("select k from KeyContact k where k.name like ?1")
    Page<KeyContact> findByCondition(String key, Pageable pageable);

    /**
     * 【修复点1】
     * 给旧方法也加上 @Query，明确指定使用 k.client.clientId
     * 解决启动报错：No property 'id' found for type 'Client'
     */
    @Query("select k from KeyContact k where k.client.clientId = ?1")
    List<KeyContact> findByClientId(Integer clientId);

    /**
     * 【修复点2】
     * 我们上一轮加的新方法
     */
    @Query("select k from KeyContact k where k.client.clientId = ?1 and k.state = ?2")
    List<KeyContact> findByClientIdAndState(Integer clientId, String state);
}