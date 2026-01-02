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
// 引入 RequestParam 注解，用于接收 loginType
import org.springframework.web.bind.annotation.RequestParam;

@RestController
public class loginController {
    @Autowired
    private StaffRepository staffRepository;

    /**
      修改后的登录接口
     增加了 loginType 参数，用于区分是 "staff"(普通用户) 还是 "admin"(管理员)
     */
    @PostMapping("/login")
    public String userLogin(@RequestParam String username,
                            @RequestParam String password,
                            @RequestParam String loginType,
                            HttpServletRequest request)
    {
        Staff staff = staffRepository.findByUsernameAndPassword(username, password);

        if(staff != null){
            String post = staff.getPost();

            // ... (原本的角色校验逻辑保持不变) ...
            if ("admin".equals(loginType) && !"管理员".equals(post)) {
                return "role_error";
            }
            if ("staff".equals(loginType) && "管理员".equals(post)) {
                return "role_error";
            }

            // 【重点修改这里】不再存单一的 "staff"，而是分开存
            if ("admin".equals(loginType)) {
                request.getSession().setAttribute(SessionUtils.KEY_ADMIN, staff);
            } else {
                request.getSession().setAttribute(SessionUtils.KEY_STAFF, staff);
            }

            return post;
        } else {
            return "error";
        }
    }


    @PostMapping("/register")
    public String register(@RequestBody Staff staff) {
        try {
            Staff exist = staffRepository.findByUsernameAndPassword(staff.getUsername(), "");
            staff.setPost("营销人员");
            staff.setPassword("PENDING");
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