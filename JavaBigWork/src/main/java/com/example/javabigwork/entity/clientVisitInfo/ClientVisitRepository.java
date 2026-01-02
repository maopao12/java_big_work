package com.example.javabigwork.entity.clientVisitInfo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ClientVisitRepository extends JpaRepository<ClientVisitInfo, Integer>{

    @Query("select c from ClientVisitInfo c where (:clientName is null or :clientName = '' or c.client.name like %:clientName%)")
    Page<ClientVisitInfo> findClientVisitInfoPage(String clientName, Pageable pageable);

    @Query("select c from ClientVisitInfo c where c.state = '待审核' or c.auditState is not null")
    Page<ClientVisitInfo> findPending(Pageable pageable);

    @Query("select c from ClientVisitInfo c where (:clientName is null or :clientName = '' or c.client.name like %:clientName%) and c.liaisonMan.id = :staffId")
    Page<ClientVisitInfo> findByStaffId(String clientName, int staffId, Pageable pageable);

    // 【新增】根据关键人物ID查询关联记录
    @Query("select c from ClientVisitInfo c where c.keyContact.id = ?1")
    List<ClientVisitInfo> findByKeyContactId(int contactId);
}