package com.example.javabigwork.entity.givePrice;

import com.example.javabigwork.PageTable;
import com.example.javabigwork.entity.client.ClientRepository;
import com.example.javabigwork.entity.equipment.EquipmentRepository;
import com.example.javabigwork.entity.permission.ModulePermission;
import com.example.javabigwork.entity.permission.ModulePermissionRepository;
import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.util.SessionUtils; // 【1. 新增：引入工具类】
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GivePriceController extends PageTable {
    @Autowired
    private GivePriceRepository givePriceRepository;
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private EquipmentRepository equipmentRepository;
    @Autowired
    private ModulePermissionRepository permissionRepository;

    // 【2. 重点修改这里】
    private boolean checkAuth(HttpServletRequest request, String type) {
        // 旧代码：Staff staff = (Staff) request.getSession().getAttribute("staff");
        // 新代码：使用 SessionUtils 智能获取
        Staff staff = SessionUtils.getCurrentStaff(request);

        if (staff == null) return false;
        if ("管理员".equals(staff.getPost())) return true;

        ModulePermission mp = permissionRepository.findByStaffIdAndModuleName(staff.getId(), "price");
        if (mp == null) return false;

        switch (type) {
            case "query": return mp.isCanQuery();
            case "add": return mp.isCanAdd();
            case "update": return mp.isCanUpdate();
            case "delete": return mp.isCanDelete();
            default: return false;
        }
    }

    // 下面的代码保持原样，不需要改动，因为它们都调用了 checkAuth
    @PostMapping("/findPageGivePriceByKey")
    public Page findPageEquipmentByKey(String pi, String ps, String equipmentName, String clientName, HttpServletRequest request) {

        if (!checkAuth(request, "query")) {
            return Page.empty();
        }

        Pageable pageable = getPageable(pi, ps);
        return givePriceRepository.findGivePricePage(equipmentName, clientName, pageable);
    }

    @PostMapping("/saveGivePrice")
    public String saveGivePrice(@RequestBody GivePrice saveForm, HttpServletRequest request){
        try {
            String opType = (saveForm.getId() == 0) ? "add" : "update";
            if (!checkAuth(request, opType)) {
                return "权限不足";
            }

            if(saveForm.getId()==0){
                if(saveForm.getEquipment()!=null&&saveForm.getClient()!=null){
                    saveForm.setClient(clientRepository.findByName(saveForm.getClient().getName()));
                    saveForm.setEquipment(equipmentRepository.findById(saveForm.getEquipment().getId()));
                    givePriceRepository.save(saveForm);
                    return "新增成功";
                }
            }else{
                if(saveForm.getEquipment()!=null&&saveForm.getClient()!=null){
                    givePriceRepository.save(saveForm);
                    return "修改成功";
                }
            }
        }catch (Exception e){
            return e.toString();
        }
        return "保存失败";
    }

    @PostMapping("/deleteGivePrice")
    public String deleteGivePrice(int id, HttpServletRequest request){
        try {
            if (!checkAuth(request, "delete")) {
                return "权限不足";
            }
            givePriceRepository.deleteById(id);
            return "ok";
        }catch (Exception e){
            return e.toString();
        }
    }
}