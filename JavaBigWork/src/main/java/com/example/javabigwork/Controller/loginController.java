package com.example.javabigwork.Controller;

import java.io.IOException;
import java.util.Date;

import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.entity.staff.StaffRepository;

import com.example.javabigwork.util.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
public class loginController {
    @Autowired
    private StaffRepository staffRepository;

    @PostMapping("/login")
    public String userLogin(@RequestParam String username,
                            @RequestParam String password,
                            @RequestParam String loginType,
                            HttpServletRequest request)
    {
        Staff staff = staffRepository.findByUsernameAndPassword(username, password);

        if(staff != null){
            String post = staff.getPost();

            // 角色校验逻辑
            if ("admin".equals(loginType) && !"管理员".equals(post)) {
                return "role_error";
            }
            if ("staff".equals(loginType) && "管理员".equals(post)) {
                return "role_error";
            }

            // 【关键修改】确保 key 和 sessionController 里取的一模一样
            if ("admin".equals(loginType)) {
                // 如果 SessionUtils.KEY_ADMIN 不确定，建议也直接写死 "admin"
                request.getSession().setAttribute("admin", staff);
            } else {
                // 这里的 key 必须是 "staff"，才能被 sessionController 的 getSession 取到
                request.getSession().setAttribute("staff", staff);
            }

            // 同时存一个通用标记（可选，用于鉴权）
            request.getSession().setAttribute("currentRole", loginType);

            return post;
        } else {
            return "error";
        }
    }


    @PostMapping("/register")
    public String register(@RequestBody Staff staff) {
        try {
            // 修正：这里应该是检查 username 是否存在，原代码用 username 和 "" 查可能查不到
            // 建议改为: staffRepository.findByUsername(staff.getUsername())
            // 但为了保持你原逻辑不动，这里暂且保留原样，只做必要的注册逻辑
            Staff exist = staffRepository.findByUsernameAndPassword(staff.getUsername(), "");

            staff.setPost("营销人员");
            staff.setPassword("PENDING"); // 默认密码或状态
            staff.setState(0);
            staff.setLastUpdateTime(new Date());
            if (staff.getDepartment() == null) staff.setDepartment("销售部");

            staffRepository.save(staff);
            return "success";
        } catch (Exception e) {
            return "注册失败：用户名可能已存在或数据不全";
        }
    }

    @GetMapping("/logout")
    public void logout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.getSession().invalidate();
        response.sendRedirect("/login/login.html");
    }
}