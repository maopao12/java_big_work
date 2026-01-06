package com.example.javabigwork.entity.salesArea;

import com.example.javabigwork.entity.permission.ModulePermission;
import com.example.javabigwork.entity.permission.ModulePermissionRepository;
import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.entity.staff.StaffRepository;
import com.example.javabigwork.util.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/salesArea")
@CrossOrigin
public class SalesAreaController {
    @Autowired
    private SalesAreaRepository salesAreaRepository;
    @Autowired
    private StaffRepository staffRepository;
    @Autowired
    private ModulePermissionRepository permissionRepository; // 1. 引入权限仓库

    // 2. 辅助方法：检查权限 (模块名: salesArea)
    private boolean checkPermission(HttpServletRequest request, String actionType) {
        Staff current = SessionUtils.getCurrentStaff(request);
        if (current == null) return false;
        if ("管理员".equals(current.getPost())) return true;

        ModulePermission mp = permissionRepository.findByStaffIdAndModuleName(current.getId(), "salesArea");
        if (mp == null) return false;

        switch (actionType) {
            case "add": return mp.isCanAdd();
            case "delete": return mp.isCanDelete();
            case "update": return mp.isCanUpdate();
            case "query": return mp.isCanQuery();
            default: return false;
        }
    }

    @GetMapping("/getAll")
    public List<SalesArea> getAll(HttpServletRequest request) {
        // 下拉框一般允许查询
        if (!checkPermission(request, "query")) return null;
        return salesAreaRepository.findAll();
    }

    @PostMapping("/save")
    public String saveSalesArea(@RequestBody SalesArea salesArea, HttpServletRequest request) {
        try {
            // 判断是新增还是修改
            String action = (salesArea.getId() == 0) ? "add" : "update";

            if (!checkPermission(request, action)) {
                return "权限不足：您没有" + (action.equals("add") ? "新增" : "修改") + "片区的权限";
            }

            salesArea.setLastUpdateTime(new Date());

            // 关联负责人逻辑
            if (salesArea.getPrincipal() != null && salesArea.getPrincipal().getId() != 0) {
                Staff principal = staffRepository.findById(salesArea.getPrincipal().getId());
                salesArea.setPrincipal(principal);
            } else {
                salesArea.setPrincipal(null);
            }

            salesAreaRepository.save(salesArea);
            return "ok";
        } catch (Exception e) {
            e.printStackTrace();
            return "保存失败：" + e.getMessage();
        }
    }

    @GetMapping("/get")
    public Page<SalesArea> getSalesArea(@RequestParam String findCondition,
                                        @RequestParam Integer pageNumber,
                                        @RequestParam Integer pageSize,
                                        HttpServletRequest request) {
        // 权限检查
        if (!checkPermission(request, "query")) return Page.empty();

        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("id").ascending());
        return salesAreaRepository.findByCondition("%" + findCondition + "%", pageable);
    }

    @PostMapping("delete")
    public String deleteSalesArea(@RequestBody Integer id, HttpServletRequest request) {
        if (!checkPermission(request, "delete")) {
            return "权限不足：您没有删除片区的权限";
        }
        try {
            salesAreaRepository.deleteById(id);
            return "ok";
        } catch (Exception e) {
            return "删除失败，该片区可能已被使用";
        }
    }
}