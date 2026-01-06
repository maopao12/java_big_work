package com.example.javabigwork.entity.staff;

import com.example.javabigwork.util.SessionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/staff")
@CrossOrigin
public class StaffController {
    @Autowired
    private StaffRepository staffRepository;

    /**
     * 【关键修改】获取所有员工列表
     * 改为返回 List<Map>，避免因关联对象(SalesArea)导致的无限递归死循环问题
     */
    @GetMapping("/getAll")
    public List<Map<String, Object>> getAll() {
        List<Staff> staffList = staffRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Staff staff : staffList) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", staff.getId());
            map.put("name", staff.getName());
            map.put("post", staff.getPost()); // 前端显示职位需要用到
            // 如果还需要其他字段，可以在这里继续 map.put("key", value)
            result.add(map);
        }
        return result;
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

    @PostMapping("/changePassword")
    public String changePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        try {
            String oldPass = params.get("oldPass");
            String newPass = params.get("newPass");

            Staff sessionStaff = SessionUtils.getCurrentStaff(request);
            if (sessionStaff == null) {
                return "登录已过期，请重新登录";
            }

            Staff dbStaff = staffRepository.findById(sessionStaff.getId());
            if (dbStaff == null) {
                return "用户不存在";
            }

            if (!dbStaff.getPassword().equals(oldPass)) {
                return "原密码错误";
            }

            dbStaff.setPassword(newPass);
            dbStaff.setLastUpdateTime(new Date());
            staffRepository.save(dbStaff);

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