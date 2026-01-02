package com.example.javabigwork.entity.equipment;

import com.example.javabigwork.PageTable;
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

    // 分页查询接口
    @PostMapping("/findPageEquipmentByKey")
    public Page findPageEquipmentByKey(String pi, String ps, String typeKey,String nameKey,String departmentKey,String priceKey1,String priceKey2,String numKey1,String numKey2) {
        Pageable pageable=getPageable(pi,ps);
        // 按最后更新时间倒序
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("lastUpdateTime").descending());
        return equipmentRepository.findEquipmentPage(typeKey,nameKey,departmentKey,priceKey1,priceKey2,numKey1,numKey2,pageable);
    }


    @PostMapping("/saveEquipment")
    public String saveEquipmentForm(@RequestBody Equipment equipment){
        try {
            equipment.setLastUpdateTime(new Date());

            // 如果是新增，设置创建时间
            if(equipment.getId() == 0){
                equipment.setCreateTime(new Date());
                equipmentRepository.save(equipment);
                return "新增成功";
            } else {
                // 如果是修改，保留原有的创建时间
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
    public String deleteEquipmentForm(@RequestParam int id){ // 使用 RequestParam 接收 form-data 格式
        try {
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