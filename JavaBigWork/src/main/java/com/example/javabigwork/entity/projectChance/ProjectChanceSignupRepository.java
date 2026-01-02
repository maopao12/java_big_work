package com.example.javabigwork.entity.projectChance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProjectChanceSignupRepository extends JpaRepository<ProjectChanceSignup, Integer> {
    // 查询某项目的所有报名记录
    List<ProjectChanceSignup> findByProjectId(int projectId);

    // 查询某员工是否已报名某项目
    ProjectChanceSignup findByProjectIdAndStaffId(int projectId, int staffId);

    // 查询某员工所有的报名记录
    List<ProjectChanceSignup> findByStaffId(int staffId);

    // 项目分配后，删除该项目的所有报名记录
    void deleteByProjectId(int projectId);
}