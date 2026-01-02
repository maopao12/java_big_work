package com.example.javabigwork.entity.staff;

import com.example.javabigwork.util.SessionUtils; // 1. 引入工具类
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/staff")
@CrossOrigin
public class StaffController {
    @Autowired
    private StaffRepository staffRepository;

    @GetMapping("/getAll")
    public List<Staff> getAll() {
        return staffRepository.findAll();
    }

    @PostMapping("/save")
    public String saveStaff(@RequestBody Staff staff, HttpServletRequest request) {
        // 仅管理员可新增/修改他人
        Staff current = SessionUtils.getCurrentStaff(request);
        if (current == null || !"管理员".equals(current.getPost())) return "权限不足";

        staff.setLastUpdateTime(new Date());
        staffRepository.save(staff);
        return "ok";
    }

    @GetMapping("/get")
    public Page<Staff> getStaff(@RequestParam String findCondition,
                                @RequestParam Integer pageNumber,
                                @RequestParam Integer pageSize,
                                HttpServletRequest request) {
        if (SessionUtils.getCurrentStaff(request) == null) return Page.empty();

        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("lastUpdateTime").descending());
        return staffRepository.findByCondition("%" + findCondition + "%", pageable);
    }

    @PostMapping("delete")
    public void deleteStaff(@RequestBody Integer id, HttpServletRequest request) {
        Staff current = SessionUtils.getCurrentStaff(request);
        if (current != null && "管理员".equals(current.getPost())) {
            staffRepository.deleteById(id);
        }
    }

    @GetMapping("/getPending")
    public List<Staff> getPendingStaff(HttpServletRequest request) {
        Staff current = SessionUtils.getCurrentStaff(request);
        if (current != null && "管理员".equals(current.getPost())) {
            return staffRepository.findByState(0);
        }
        return null;
    }

    @PostMapping("/approve")
    public String approveStaff(@RequestBody Integer id, HttpServletRequest request) {
        Staff current = SessionUtils.getCurrentStaff(request);
        if (current == null || !"管理员".equals(current.getPost())) return "权限不足";

        try {
            Staff staff = staffRepository.findById((int)id);
            if (staff != null) {
                staff.setPassword("123456");
                staff.setState(1);
                staff.setLastUpdateTime(new Date());
                staffRepository.save(staff);
                return "ok";
            }
            return "未找到该用户";
        } catch (Exception e) {
            return e.toString();
        }
    }

    /**
     * 【重点修复】用户修改密码
     */
    @PostMapping("/changePassword")
    public String changePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        try {
            String oldPass = params.get("oldPass");
            String newPass = params.get("newPass");

            // 1. 使用 SessionUtils 获取当前登录用户 (兼容 Admin 和 Staff)
            Staff sessionStaff = SessionUtils.getCurrentStaff(request);
            if (sessionStaff == null) {
                return "登录已过期，请重新登录";
            }

            // 2. 重新查库确保数据最新
            Staff dbStaff = staffRepository.findById(sessionStaff.getId());
            if (dbStaff == null) {
                return "用户不存在";
            }

            // 3. 校验旧密码
            if (!dbStaff.getPassword().equals(oldPass)) {
                return "原密码错误";
            }

            // 4. 更新密码
            dbStaff.setPassword(newPass);
            dbStaff.setLastUpdateTime(new Date());
            staffRepository.save(dbStaff);

            // 5. 更新 Session (这里需要根据角色更新对应的 Key)
            if ("管理员".equals(dbStaff.getPost())) {
                request.getSession().setAttribute(SessionUtils.KEY_ADMIN, dbStaff);
            } else {
                request.getSession().setAttribute(SessionUtils.KEY_STAFF, dbStaff);
            }

            return "ok";
        } catch (Exception e) {
            return e.toString();
        }
    }

    @PostMapping("/reject")
    public String rejectStaff(@RequestBody Integer id, HttpServletRequest request) {
        Staff current = SessionUtils.getCurrentStaff(request);
        if (current == null || !"管理员".equals(current.getPost())) return "权限不足";

        try {
            staffRepository.deleteById(id);
            return "ok";
        } catch (Exception e) {
            return e.toString();
        }
    }

    @PostMapping("/resetPwd")
    public String resetPwd(@RequestBody Integer id, HttpServletRequest request) {
        Staff current = SessionUtils.getCurrentStaff(request);
        if (current == null || !"管理员".equals(current.getPost())) return "权限不足";

        try {
            Staff staff = staffRepository.findById((int)id);
            if (staff != null) {
                staff.setPassword("123456");
                staff.setLastUpdateTime(new Date());
                staffRepository.save(staff);
                return "ok";
            }
            return "用户不存在";
        } catch (Exception e) {
            return e.toString();
        }
    }
}