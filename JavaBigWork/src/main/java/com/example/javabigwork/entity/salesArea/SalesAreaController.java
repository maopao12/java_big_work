package com.example.javabigwork.entity.salesArea;

import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.entity.staff.StaffRepository;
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

    // 【新增】注入 StaffRepository 以便查询员工
    @Autowired
    private StaffRepository staffRepository;

    @GetMapping("/getAll")
    public List<SalesArea> getAll() {
        return salesAreaRepository.findAll();
    }

    @PostMapping("/save")
    public String saveSalesArea(@RequestBody SalesArea salesArea) {
        try {
            salesArea.setLastUpdateTime(new Date());

            // 处理负责人关联
            // 前端传来的 salesArea 对象里，principal 可能只有 id
            if (salesArea.getPrincipal() != null && salesArea.getPrincipal().getId() != 0) {
                Staff principal = staffRepository.findById(salesArea.getPrincipal().getId());
                salesArea.setPrincipal(principal);
            } else {
                salesArea.setPrincipal(null);
            }

            salesAreaRepository.save(salesArea);
            return "ok"; // 返回字符串方便前端判断
        } catch (Exception e) {
            e.printStackTrace();
            return "保存失败：" + e.getMessage();
        }
    }

    @GetMapping("/get")
    public Page<SalesArea> getSalesArea(@RequestParam String findCondition, @RequestParam Integer pageNumber, @RequestParam Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("id").ascending());
        return salesAreaRepository.findByCondition("%" + findCondition + "%", pageable);
    }

    @PostMapping("delete")
    public String deleteSalesArea(@RequestBody Integer id) {
        try {
            salesAreaRepository.deleteById(id);
            return "ok";
        } catch (Exception e) {
            return "删除失败，该片区可能已被使用";
        }
    }
}