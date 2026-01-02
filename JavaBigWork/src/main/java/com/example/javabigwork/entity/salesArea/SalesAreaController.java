package com.example.javabigwork.entity.salesArea;

import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.entity.staff.StaffRepository;
import com.example.javabigwork.util.SessionUtils; // 1. 引入工具类
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/salesArea")
@CrossOrigin
public class SalesAreaController {
    @Autowired
    private SalesAreaRepository salesAreaRepository;
    @Autowired
    private StaffRepository staffRepository;

    @GetMapping("/getAll")
    public List<SalesArea> getAll() {
        return salesAreaRepository.findAll();
    }

    @PostMapping("/save")
    public String saveSalesArea(@RequestBody SalesArea salesArea, HttpServletRequest request) {
        try {
            // 2. 权限检查
            Staff currentStaff = SessionUtils.getCurrentStaff(request);
            if (currentStaff == null) return "登录失效";
            if (!"管理员".equals(currentStaff.getPost())) return "权限不足：仅管理员可维护片区";

            salesArea.setLastUpdateTime(new Date());

            if (salesArea.getPrincipal() != null && salesArea.getPrincipal().getId() != 0) {
                Staff principal = staffRepository.findById(salesArea.getPrincipal().getId());
                salesArea.setPrincipal(principal);
            } else {
                salesArea.setPrincipal(null);
            }

            salesAreaRepository.save(salesArea);
            return "ok";
        } catch (Exception e) {
            e.printStackTrace();
            return "保存失败：" + e.getMessage();
        }
    }

    @GetMapping("/get")
    public Page<SalesArea> getSalesArea(@RequestParam String findCondition,
                                        @RequestParam Integer pageNumber,
                                        @RequestParam Integer pageSize,
                                        HttpServletRequest request) { // 加上 request
        // 3. 查询通常允许所有人，但加上身份验证更安全
        if (SessionUtils.getCurrentStaff(request) == null) return Page.empty();

        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("id").ascending());
        return salesAreaRepository.findByCondition("%" + findCondition + "%", pageable);
    }

    @PostMapping("delete")
    public String deleteSalesArea(@RequestBody Integer id, HttpServletRequest request) {
        try {
            Staff currentStaff = SessionUtils.getCurrentStaff(request);
            if (currentStaff == null || !"管理员".equals(currentStaff.getPost())) {
                return "权限不足";
            }

            salesAreaRepository.deleteById(id);
            return "ok";
        } catch (Exception e) {
            return "删除失败，该片区可能已被使用";
        }
    }
}