package com.example.javabigwork.entity.staff;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StaffRepository extends JpaRepository<Staff, Integer> {
    @Query(value = "select s from Staff s where s.name like :findCondition")
    Page<Staff> findByCondition(String findCondition, Pageable pageable);


    // 【新增】根据状态查询员工 (用于查出 state=0 的待审核人员)
    List<Staff> findByState(Integer state);

    //////////////////////////
    public Staff findById(int id);

    public Staff findByName(String name);

    public Staff findByUsernameAndPassword(String username, String password);

}
