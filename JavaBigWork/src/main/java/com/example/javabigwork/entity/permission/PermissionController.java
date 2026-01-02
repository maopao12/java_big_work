package com.example.javabigwork.entity.permission;

import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.util.SessionUtils; // 引入工具类
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PermissionController {
    @Autowired
    private ModulePermissionRepository modulePermissionRepository;

    @GetMapping("/permission/my")
    public ModulePermission getMyPermission(@RequestParam String module, HttpServletRequest request){
        // 【修改前】 Old
        // Staff staff = (Staff) request.getSession().getAttribute("staff");

        // 【修改后】 New: 使用工具类获取当前登录用户
        Staff staff = SessionUtils.getCurrentStaff(request);

        if(staff == null) return null;

        // 如果是管理员，直接给最高权限（造一个假的满权限对象返回）
        if("管理员".equals(staff.getPost())){
            ModulePermission adminPerm = new ModulePermission();
            adminPerm.setCanQuery(true);
            adminPerm.setCanAdd(true);
            adminPerm.setCanUpdate(true);
            adminPerm.setCanDelete(true);
            return adminPerm;
        }

        // 普通员工查数据库
        return modulePermissionRepository.findByStaffIdAndModuleName(staff.getId(), module);
    }
}