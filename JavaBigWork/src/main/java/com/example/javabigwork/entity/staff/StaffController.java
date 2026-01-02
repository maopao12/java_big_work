package com.example.javabigwork.entity.staff;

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
    public void saveStaff(@RequestBody Staff staff) {
        staff.setLastUpdateTime(new Date());
        staffRepository.save(staff);
    }

    @GetMapping("/get")
    public Page<Staff> getStaff(@RequestParam String findCondition, @RequestParam Integer pageNumber, @RequestParam Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("lastUpdateTime").descending());
        return staffRepository.findByCondition("%" + findCondition + "%", pageable);
    }

    @PostMapping("delete")
    public void deleteStaff(@RequestBody Integer id) {
        staffRepository.deleteById(id);
    }
    /**
     * 【新增】获取所有待审核的员工列表
     */
    @GetMapping("/getPending")
    public List<Staff> getPendingStaff() {
        return staffRepository.findByState(0);
    }

    /**
     * 【新增】审核通过
     * 逻辑：找到这个人 -> 状态改成1 -> 密码重置为 123456
     */
    @PostMapping("/approve")
    public String approveStaff(@RequestBody Integer id) {
        try {
            Staff staff = staffRepository.findById((int)id);
            if (staff != null) {
                staff.setPassword("123456");       // 生成默认密码
                staff.setState(1);                 // 激活状态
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
     * 【新增】用户修改密码
     */
    @PostMapping("/changePassword")
    public String changePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        try {
            String oldPass = params.get("oldPass");
            String newPass = params.get("newPass");

            // 1. 从 Session 获取当前登录用户 (最安全，防止修改他人密码)
            Staff sessionStaff = (Staff) request.getSession().getAttribute("staff");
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

            // 5. 更新 Session 中的用户信息，免得用户还需要重新登录
            request.getSession().setAttribute("staff", dbStaff);

            return "ok";
        } catch (Exception e) {
            return e.toString();
        }
    }

    /**
     * 【新增】拒绝注册申请
     * 逻辑：直接删除该待审核的记录
     */
    @PostMapping("/reject")
    public String rejectStaff(@RequestBody Integer id) {
        try {
            staffRepository.deleteById(id);
            return "ok";
        } catch (Exception e) {
            return e.toString();
        }
    }

    /**
     * 【新增】重置密码
     * 逻辑：将指定用户的密码强制修改为 "123456"
     */
    @PostMapping("/resetPwd")
    public String resetPwd(@RequestBody Integer id) {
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
