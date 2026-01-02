package com.example.javabigwork.entity.clientVisitInfo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ClientVisitRepository extends JpaRepository<ClientVisitInfo, Integer>{

    // 管理员
    @Query("select c from ClientVisitInfo c where " +
            "(:clientName is null or :clientName = '' or c.client.name like %:clientName%)")
    Page<ClientVisitInfo> findClientVisitInfoPage(String clientName, Pageable pageable);

    // 查待办
    @Query("select c from ClientVisitInfo c where c.state = '待审核' or c.auditState is not null")
    Page<ClientVisitInfo> findPending(Pageable pageable);

    // 员工
    @Query("select c from ClientVisitInfo c where " +
            "(:clientName is null or :clientName = '' or c.client.name like %:clientName%) and " +
            "c.liaisonMan.id = :staffId")
    Page<ClientVisitInfo> findByStaffId(String clientName, int staffId, Pageable pageable);
}