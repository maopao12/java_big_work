package com.example.javabigwork.entity.equipment;

import com.example.javabigwork.PageTable;
import com.example.javabigwork.entity.permission.ModulePermission;
import com.example.javabigwork.entity.permission.ModulePermissionRepository;
import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.util.SessionUtils; // 1. 引入工具类
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/equipment")
@CrossOrigin
public class EquipmentController extends PageTable {
    @Autowired
    private EquipmentRepository equipmentRepository;
    @Autowired
    private ModulePermissionRepository permissionRepository;

    // 2. 权限检查方法
    private boolean checkAuth(HttpServletRequest request, String type) {
        Staff staff = SessionUtils.getCurrentStaff(request);
        if (staff == null) return false;

        // 管理员拥有一切权限
        if ("管理员".equals(staff.getPost())) return true;

        // 普通员工默认拥有“查询”权限（业务需求：大家都要查产品报价）
        if ("query".equals(type)) return true;

        // 如果是增删改，检查是否有特定权限（模块名暂定为 'product'）
        ModulePermission mp = permissionRepository.findByStaffIdAndModuleName(staff.getId(), "product");
        if (mp == null) return false;

        switch (type) {
            case "add": return mp.isCanAdd();
            case "update": return mp.isCanUpdate();
            case "delete": return mp.isCanDelete();
            default: return false;
        }
    }

    // 分页查询接口
    @PostMapping("/findPageEquipmentByKey")
    public Page findPageEquipmentByKey(String pi, String ps, String typeKey,String nameKey,String departmentKey,String priceKey1,String priceKey2,String numKey1,String numKey2, HttpServletRequest request) {
        // 使用 SessionUtils 验证身份
        if (!checkAuth(request, "query")) {
            return Page.empty();
        }

        Pageable pageable=getPageable(pi,ps);
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("lastUpdateTime").descending());
        return equipmentRepository.findEquipmentPage(typeKey,nameKey,departmentKey,priceKey1,priceKey2,numKey1,numKey2,pageable);
    }

    @PostMapping("/saveEquipment")
    public String saveEquipmentForm(@RequestBody Equipment equipment, HttpServletRequest request){
        try {
            String opType = (equipment.getId() == 0) ? "add" : "update";
            if (!checkAuth(request, opType)) {
                return "权限不足";
            }

            equipment.setLastUpdateTime(new Date());

            if(equipment.getId() == 0){
                equipment.setCreateTime(new Date());
                equipmentRepository.save(equipment);
                return "新增成功";
            } else {
                Equipment old = equipmentRepository.findById(equipment.getId());
                if(old != null) {
                    equipment.setCreateTime(old.getCreateTime());
                }
                equipmentRepository.save(equipment);
                return "修改成功";
            }
        }catch (Exception e){
            e.printStackTrace();
            return "保存失败：" + e.getMessage();
        }
    }

    @PostMapping("/deleteEquipment")
    public String deleteEquipmentForm(@RequestParam int id, HttpServletRequest request){
        try {
            if (!checkAuth(request, "delete")) {
                return "权限不足";
            }
            equipmentRepository.deleteById(id);
            return "ok";
        }catch (Exception e){
            return e.toString();
        }
    }

    @GetMapping("/getAll")
    public List<Equipment> getAllEquipment() {
        return equipmentRepository.findAll();
    }
}