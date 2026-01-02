package com.example.javabigwork.Controller;

import java.io.IOException;
import java.util.Date;

import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.entity.staff.StaffRepository;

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
                            @RequestParam String loginType, // 新增参数
                            HttpServletRequest request)
    {
        // 1. 基础账号密码验证
        Staff staff = staffRepository.findByUsernameAndPassword(username, password);

        if(staff != null){
            String post = staff.getPost(); // 获取职位，例如 "管理员" 或 "营销人员"

            // 2. 身份隔离校验 (关键修改)

            // 情况A：如果是管理员登录窗口 (loginType="admin")，但角色不是管理员
            if ("admin".equals(loginType) && !"管理员".equals(post)) {
                return "role_error"; // 返回角色错误，前端提示"您不是管理员"
            }

            // 情况B：如果是普通员工登录窗口 (loginType="staff")，但角色是管理员
            // (根据您的要求：普通登录页面不能登录管理员账号)
            if ("staff".equals(loginType) && "管理员".equals(post)) {
                return "role_error"; // 返回角色错误，前端提示"管理员请使用专有通道登录"
            }

            // 3. 登录成功，写入Session
            request.getSession().setAttribute("staff", staff);
            return post; // 返回职位，用于前端跳转
        } else {
            return "error"; // 用户名或密码错误
        }
    }

    // ... 下面的 register 和 logout 方法保持不变，不需要修改 ...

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