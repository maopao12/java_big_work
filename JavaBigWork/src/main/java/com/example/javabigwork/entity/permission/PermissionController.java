package com.example.javabigwork.entity.permission;

import com.example.javabigwork.entity.staff.Staff;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/permission")
@CrossOrigin
public class PermissionController {

    @Autowired
    private ModulePermissionRepository permissionRepository;

    // 管理员获取某员工在某模块的权限
    @GetMapping("/get")
    public ModulePermission getPermission(@RequestParam Integer staffId, @RequestParam String module) {
        ModulePermission mp = permissionRepository.findByStaffIdAndModuleName(staffId, module);
        if (mp == null) {
            // 如果还没设置过，默认全都是 false (无权限)，返回一个空对象给前端回显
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

    // 获取当前登录用户的权限（用于前端控制按钮显示）
    @GetMapping("/my")
    public ModulePermission getMyPermission(@RequestParam String module, HttpServletRequest request) {
        Staff staff = (Staff) request.getSession().getAttribute("staff");
        if (staff == null) return null;

        // 如果是管理员，直接返回一个全True的权限对象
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

    // 管理员保存权限设置
    @PostMapping("/save")
    public String savePermission(@RequestBody ModulePermission permission) {
        // 先查一下有没有旧记录
        ModulePermission old = permissionRepository.findByStaffIdAndModuleName(permission.getStaffId(), permission.getModuleName());
        if (old != null) {
            permission.setId(old.getId()); // 保持ID不变，进行更新
        }
        try {
            permissionRepository.save(permission);
            return "权限保存成功";
        } catch (Exception e) {
            return "保存失败: " + e.getMessage();
        }
    }
}