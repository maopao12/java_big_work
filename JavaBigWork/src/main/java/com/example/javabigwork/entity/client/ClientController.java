package com.example.javabigwork.entity.client;

import com.example.javabigwork.entity.permission.ModulePermission;
import com.example.javabigwork.entity.permission.ModulePermissionRepository;
import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.util.SessionUtils;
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
@RequestMapping("/client")
@CrossOrigin
public class ClientController {

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ModulePermissionRepository permissionRepository; // 引入权限仓库

    // 辅助方法：检查权限
    private boolean checkPermission(HttpServletRequest request, String actionType) {
        Staff current = SessionUtils.getCurrentStaff(request);
        if (current == null) return false;
        // 管理员拥有一切权限
        if ("管理员".equals(current.getPost())) return true;

        // 查询当前员工在 "client" 模块的权限
        ModulePermission mp = permissionRepository.findByStaffIdAndModuleName(current.getId(), "client");
        if (mp == null) return false;

        switch (actionType) {
            case "add": return mp.isCanAdd();
            case "delete": return mp.isCanDelete();
            case "update": return mp.isCanUpdate();
            case "query": return mp.isCanQuery();
            default: return false;
        }
    }

    @PostMapping("/save")
    public String saveClient(@RequestBody Client client, HttpServletRequest request) {
        // 判断是新增还是修改
        String action = (client.getClientId() == 0) ? "add" : "update";

        if (!checkPermission(request, action)) {
            return "权限不足：您没有" + (action.equals("add") ? "新增" : "修改") + "客户的权限";
        }

        try {
            client.setLastUpdateTime(new Date());
            clientRepository.save(client);
            return "ok"; // 成功返回 ok
        } catch (Exception e) {
            return "保存失败: " + e.getMessage();
        }
    }

    @GetMapping("/get")
    public Page<Client> getClient(@RequestParam String findCondition,
                                  @RequestParam Integer pageNumber,
                                  @RequestParam Integer pageSize,
                                  HttpServletRequest request) {

        // 如果没有查询权限，直接返回空页面
        if (!checkPermission(request, "query")) {
            return Page.empty();
        }

        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("clientId").ascending());
        return clientRepository.findByCondition("%" + findCondition + "%", pageable);
    }

    @PostMapping("/getAll")
    public List<Client> getAllClient(HttpServletRequest request) {
        if (!checkPermission(request, "query")) {
            return null;
        }
        return clientRepository.findAll();
    }

    @PostMapping("delete")
    public String deleteClient(@RequestBody Integer id, HttpServletRequest request) {
        if (!checkPermission(request, "delete")) {
            return "权限不足：您没有删除客户的权限";
        }
        try {
            clientRepository.deleteById(id);
            return "ok";
        } catch (Exception e) {
            return "删除失败：" + e.getMessage();
        }
    }
}