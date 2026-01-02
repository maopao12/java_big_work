package com.example.javabigwork.contract;

import com.example.javabigwork.entity.contract.Contract;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ContractRepository extends JpaRepository<Contract, Integer> {

    @Query(value = "select c from Contract c where c.name like :findCondition and (:state is null or c.state = :state)")
    Page<Contract> findByConditionAndState(String findCondition, Integer state, Pageable pageable);

    @Query(value = "select c from Contract c where c.name like :findCondition and c.principal.id = :staffId")
    Page<Contract> findByStaffId(String findCondition, int staffId, Pageable pageable);

    // 【新增】根据关键人物ID查询关联合同
    @Query("select c from Contract c where c.keyContact.id = ?1")
    List<Contract> findByKeyContactId(int contactId);
}