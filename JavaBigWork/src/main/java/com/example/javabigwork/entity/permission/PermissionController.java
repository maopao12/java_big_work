package com.example.javabigwork.entity.permission;

import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.util.SessionUtils; // 必须引入这个工具类
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/permission")
@CrossOrigin
public class PermissionController {

    @Autowired
    private ModulePermissionRepository permissionRepository;

    // 管理员获取某员工权限（齿轮功能用）
    @GetMapping("/get")
    public ModulePermission getPermission(@RequestParam Integer staffId, @RequestParam String module) {
        ModulePermission mp = permissionRepository.findByStaffIdAndModuleName(staffId, module);
        if (mp == null) {
            mp = new ModulePermission();
            mp.setStaffId(staffId);
            mp.setModuleName(module);
            mp.setCanAdd(false);
            mp.setCanDelete(false);
            mp.setCanUpdate(false);
            mp.setCanQuery(false);
        }
        return mp;
    }

    // 获取当前登录用户的权限（控制按钮显示）
    @GetMapping("/my")
    public ModulePermission getMyPermission(@RequestParam String module, HttpServletRequest request) {
        // 【关键】使用 SessionUtils 获取当前用户
        Staff staff = SessionUtils.getCurrentStaff(request);
        if (staff == null) return null;

        // 【关键】如果是管理员，直接返回“全满”权限
        if ("管理员".equals(staff.getPost())) {
            ModulePermission adminPerm = new ModulePermission();
            adminPerm.setCanAdd(true);
            adminPerm.setCanDelete(true);
            adminPerm.setCanUpdate(true);
            adminPerm.setCanQuery(true);
            return adminPerm;
        }

        return getPermission(staff.getId(), module);
    }

    // 保存权限
    @PostMapping("/save")
    public String savePermission(@RequestBody ModulePermission permission) {
        ModulePermission old = permissionRepository.findByStaffIdAndModuleName(permission.getStaffId(), permission.getModuleName());
        if (old != null) {
            permission.setId(old.getId());
        }
        try {
            permissionRepository.save(permission);
            return "权限保存成功";
        } catch (Exception e) {
            return "保存失败: " + e.getMessage();
        }
    }
}