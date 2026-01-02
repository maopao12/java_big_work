package com.example.javabigwork.entity.clientVisitInfo;

import com.example.javabigwork.entity.client.Client;
import com.example.javabigwork.entity.client.ClientRepository;
import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.entity.staff.StaffRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/clientVisit")
@CrossOrigin
public class ClientVisitController {

    @Autowired
    private ClientVisitRepository clientVisitRepository;
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private StaffRepository staffRepository;

    @GetMapping("/get")
    public Page<ClientVisitInfo> getList(@RequestParam String findCondition,
                                         @RequestParam Integer pageNumber,
                                         @RequestParam Integer pageSize,
                                         @RequestParam(defaultValue = "all") String type, // all, my, pending
                                         HttpServletRequest request) {
        // 按最后更新时间倒序
        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("lastUpdateTime").descending());
        Staff currentStaff = (Staff) request.getSession().getAttribute("staff");

        if ("my".equals(type) && currentStaff != null) {
            // 员工：查自己
            return clientVisitRepository.findByStaffId("%" + findCondition + "%", currentStaff.getId(), pageable);
        } else if ("pending".equals(type)) {
            return clientVisitRepository.findPending(pageable);
        } else {
            // 管理员：查所有
            return clientVisitRepository.findClientVisitInfoPage("%" + findCondition + "%", pageable);
        }
    }

    @PostMapping("/save")
    public String saveClientVisit(@RequestBody ClientVisitInfo saveForm, HttpServletRequest request){
        try {
            Staff currentStaff = (Staff) request.getSession().getAttribute("staff");
            if (currentStaff == null) return "登录失效";

            saveForm.setLastUpdateTime(new Date());

            // 1. 补全关联对象 (防止游离态错误)
            if(saveForm.getClient() != null){
                Client dbClient = clientRepository.findById(saveForm.getClient().getClientId()).orElse(null);
                saveForm.setClient(dbClient);
            }
            // 联络人处理
            if ("管理员".equals(currentStaff.getPost())) {
                // 管理员可以指定联络人，如果没传，需重新查询
                if (saveForm.getLiaisonMan() != null) {
                    Staff dbStaff = staffRepository.findById(saveForm.getLiaisonMan().getId());
                    saveForm.setLiaisonMan(dbStaff);
                }
            } else {
                // 普通员工：联络人强制为自己
                saveForm.setLiaisonMan(currentStaff);
            }

            // 2. 状态控制
            if(saveForm.getId() == 0) { // 新增
                if ("管理员".equals(currentStaff.getPost())) {
                    saveForm.setState("预约");
                } else {
                    saveForm.setState("待审核");
                }
                clientVisitRepository.save(saveForm);
                return "新增成功";
            } else { // 修改
                ClientVisitInfo old = clientVisitRepository.findById(saveForm.getId()).orElse(null);
                if(old != null) {
                    saveForm.setState(old.getState());
                    saveForm.setAuditState(old.getAuditState()); // 保持申请状态不变
                }
                clientVisitRepository.save(saveForm);
                return "修改成功";
            }
        } catch (Exception e){
            e.printStackTrace();
            return "保存失败：" + e.getMessage();
        }
    }

    // 员工申请推进下一阶段
    @PostMapping("/applyNext")
    public String applyNext(@RequestBody Integer id) {
        ClientVisitInfo c = clientVisitRepository.findById((int)id).orElse(null);
        if(c == null) return "记录不存在";

        if("预约".equals(c.getState())) {
            c.setAuditState("进行中"); // 申请变为进行中
        } else if("进行中".equals(c.getState())) {
            c.setAuditState("完成"); // 申请变为完成
        } else {
            return "当前状态无法推进";
        }
        c.setLastUpdateTime(new Date());
        clientVisitRepository.save(c);
        return "ok";
    }

    // 管理员审核
    @PostMapping("/audit")
    public String audit(@RequestBody Integer id, @RequestParam String type, @RequestParam String action) {
        ClientVisitInfo c = clientVisitRepository.findById((int)id).orElse(null);
        if(c == null) return "记录不存在";

        if ("pass".equals(action)) {
            if ("new".equals(type)) {
                c.setState("预约"); // 新增通过
            } else if ("advance".equals(type)) {
                if (c.getAuditState() != null) {
                    c.setState(c.getAuditState()); // 推进通过
                    c.setAuditState(null); // 清空申请
                }
            }
            clientVisitRepository.save(c);
            return "ok";
        } else { // reject
            if ("new".equals(type)) {
                clientVisitRepository.delete(c); // 新增驳回直接删除
            } else if ("advance".equals(type)) {
                c.setAuditState(null); // 推进驳回，清除申请，保持原状态
                clientVisitRepository.save(c);
            }
            return "ok";
        }
    }

    @PostMapping("/forceChangeState")
    public String forceChangeState(@RequestParam Integer id, @RequestParam String targetState) {
        ClientVisitInfo c = clientVisitRepository.findById((int)id).orElse(null);
        if(c != null) {
            c.setState(targetState);
            c.setAuditState(null); // 强制调整时清空申请
            clientVisitRepository.save(c);
            return "ok";
        }
        return "error";
    }

    @PostMapping("/delete")
    public String deleteClientVisit(@RequestBody Integer id){
        try {
            clientVisitRepository.deleteById(id);
            return "ok";
        }catch (Exception e){
            return e.toString();
        }
    }
}