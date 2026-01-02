package com.example.javabigwork.entity.bid;

import com.example.javabigwork.PageTable;
import com.example.javabigwork.entity.client.ClientRepository;
import com.example.javabigwork.entity.permission.ModulePermission;
import com.example.javabigwork.entity.permission.ModulePermissionRepository;
import com.example.javabigwork.entity.projectChance.ProjectChanceRepository;
import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.util.SessionUtils; // 【1. 引入工具类】
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BidController extends PageTable {
    @Autowired
    private BidRepository bidRepository;
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private ProjectChanceRepository projectChanceRepository;
    @Autowired
    private ModulePermissionRepository permissionRepository;

    // 【2. 重点修改这里：权限检查】
    private boolean checkAuth(HttpServletRequest request, String type) {
        // 使用 SessionUtils 智能获取
        Staff staff = SessionUtils.getCurrentStaff(request);

        if (staff == null) return false;

        // 如果是管理员，直接放行
        if ("管理员".equals(staff.getPost())) return true;

        // 普通员工检查权限表
        ModulePermission mp = permissionRepository.findByStaffIdAndModuleName(staff.getId(), "bid");
        if (mp == null) return false;

        switch (type) {
            case "query": return mp.isCanQuery();
            case "add": return mp.isCanAdd();
            case "update": return mp.isCanUpdate();
            case "delete": return mp.isCanDelete();
            default: return false;
        }
    }

    @PostMapping("/findPageBidByKey")
    public Page findPageBidByKey(String pi, String ps, String bidNameKey, String clientNameKey, String stateKey, HttpServletRequest request) {
        if (!checkAuth(request, "query")) {
            return Page.empty();
        }

        // 防止 null 参数导致数据库报错
        if (bidNameKey == null) bidNameKey = "";
        if (clientNameKey == null) clientNameKey = "";
        if (stateKey == null) stateKey = "";

        Pageable pageable = getPageable(pi, ps);
        Page p = bidRepository.findBidPage(bidNameKey, clientNameKey, stateKey, pageable);
        return p;
    }

    @PostMapping("/saveBid")
    public String saveBid(@RequestBody Bid saveForm, HttpServletRequest request){
        try{
            String opType = (saveForm.getId() == 0) ? "add" : "update";
            if (!checkAuth(request, opType)) {
                return "权限不足";
            }

            if(!saveForm.getState().equals("未总结")){
                // 如果已总结，关联的项目机会状态改为已完成
                if(saveForm.getProjectChance() != null) {
                    saveForm.getProjectChance().setState("已完成");
                }
            }
            if(saveForm.getId()==0){
                if(saveForm.getBidName()!=null){
                    // 重新关联对象，防止只有ID导致的空指针
                    if(saveForm.getClient() != null) {
                        saveForm.setClient(clientRepository.findByName(saveForm.getClient().getName()));
                    }
                    if(saveForm.getProjectChance() != null) {
                        saveForm.setProjectChance(projectChanceRepository.findById(saveForm.getProjectChance().getId()));
                    }
                    bidRepository.save(saveForm);
                    return "新增成功";
                }
            }else{
                if(saveForm.getBidName()!=null){
                    bidRepository.save(saveForm);
                    return "修改成功";
                }
            }
        }catch (Exception e){
            e.printStackTrace();
            return e.toString();
        }
        return "保存失败";
    }

    @PostMapping("/deleteBid")
    public String deleteBid(int id, HttpServletRequest request){
        try {
            if (!checkAuth(request, "delete")) {
                return "权限不足";
            }
            bidRepository.deleteById(id);
            return "ok";
        }catch (Exception e){
            return e.toString();
        }
    }
}