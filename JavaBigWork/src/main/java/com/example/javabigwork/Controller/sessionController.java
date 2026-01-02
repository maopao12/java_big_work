package com.example.javabigwork.Controller;

import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.entity.staff.StaffRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class sessionController {
    @Autowired
    StaffRepository staffRepository;

    @PostMapping("/fromSessionGet")
    public Staff fromSessionGet(HttpServletRequest request) {
        Staff s=(Staff)request.getSession().getAttribute("staff");
        return staffRepository.findById(s.getId());
    }

    @PostMapping("/removeSession")
    public void removeSession(HttpServletRequest request) {
        request.getSession().invalidate();
    }

    @PostMapping("/getSession")
    public Staff getSession(HttpServletRequest request) {
        // 从 Session 中获取名为 "staff" 的对象并返回
        return (Staff) request.getSession().getAttribute("staff");
    }
}