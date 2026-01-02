package com.example.javabigwork.entity.permission;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ModulePermissionRepository extends JpaRepository<ModulePermission, Integer> {
    ModulePermission findByStaffIdAndModuleName(int staffId, String moduleName);

    void deleteByStaffId(int staffId);
}