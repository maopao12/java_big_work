package com.example.javabigwork.entity.contract;

import com.example.javabigwork.contract.ContractRepository;
import com.example.javabigwork.entity.client.Client;
import com.example.javabigwork.entity.client.ClientRepository;
import com.example.javabigwork.entity.keyContact.KeyContact;
import com.example.javabigwork.entity.keyContact.KeyContactRepository;
import com.example.javabigwork.entity.salesArea.SalesArea;
import com.example.javabigwork.entity.salesArea.SalesAreaRepository;
import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.entity.staff.StaffRepository;
import com.example.javabigwork.util.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/contract")
@CrossOrigin
public class ContractController {
    @Autowired
    private ContractRepository contractRepository;
    @Autowired
    private StaffRepository staffRepository;
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private SalesAreaRepository salesAreaRepository;
    @Autowired
    private KeyContactRepository keyContactRepository;

    @PostMapping("/save")
    public String saveContract(@RequestBody Contract contract, HttpServletRequest request) {
        try {
            Staff currentStaff = SessionUtils.getCurrentStaff(request);
            if (currentStaff == null) return "登录失效，请重新登录";

            contract.setLastUpdateTime(new Date());

            // 1. 绑定客户
            Client dbClient = null;
            if (contract.getClient() != null) {
                dbClient = clientRepository.findById(contract.getClient().getClientId()).orElse(null);
                contract.setClient(dbClient);
                if (dbClient != null) {
                    contract.setCustomerName(dbClient.getName());
                }
            }

            // 2. 处理签订人（关键人物）
            KeyContact kc = contract.getKeyContact();
            if (kc != null && dbClient != null) {
                if (kc.getId() == 0) {
                    // === 新增模式 ===
                    kc.setClient(dbClient);
                    kc.setLastUpdateTime(new Date());
                    if(kc.getBirthday() == null) kc.setBirthday(new Date());

                    // 默认值处理
                    if(kc.getIsPrimaryContact() == null) kc.setIsPrimaryContact("否");

                    // 权限逻辑：管理员添加直接生效，员工添加待审核
                    // 只有状态为“正常”的，才会在下拉框里显示，达到“不通过不存入”的视觉效果
                    if ("管理员".equals(currentStaff.getPost())) {
                        kc.setState("正常");
                    } else {
                        kc.setState("待审核");
                    }
                    keyContactRepository.save(kc);
                    contract.setKeyContact(kc);
                }
            }

            // 3. 处理片区
            if (contract.getArea() != null) {
                SalesArea dbArea = salesAreaRepository.findById(contract.getArea().getId()).orElse(null);
                contract.setArea(dbArea);
            }

            // 4. 处理合同状态
            if (contract.getId() == 0) { // 新增
                if ("管理员".equals(currentStaff.getPost())) {
                    contract.setState(1); // 直接通过
                    if (contract.getPrincipal() == null) contract.setPrincipal(currentStaff);
                } else {
                    contract.setState(0); // 待审核
                    contract.setPrincipal(currentStaff);
                }
                contractRepository.save(contract);
                return "新增成功";
            } else { // 修改
                contractRepository.save(contract);
                return "修改成功";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "保存失败：" + e.getMessage();
        }
    }

    @GetMapping("/get")
    public Page<Contract> getContract(@RequestParam String findCondition,
                                      @RequestParam Integer pageNumber,
                                      @RequestParam Integer pageSize,
                                      @RequestParam(defaultValue = "all") String type,
                                      HttpServletRequest request) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("lastUpdateTime").descending());
        Staff currentStaff = SessionUtils.getCurrentStaff(request);

        if ("my".equals(type) && currentStaff != null) {
            return contractRepository.findByStaffId("%" + findCondition + "%", currentStaff.getId(), pageable);
        } else if ("pending".equals(type)) {
            return contractRepository.findByConditionAndState("%" + findCondition + "%", 0, pageable);
        } else {
            return contractRepository.findByConditionAndState("%" + findCondition + "%", 1, pageable);
        }
    }

    @PostMapping("/audit")
    public String auditContract(@RequestBody Integer id, @RequestParam String action) {
        try {
            Contract c = contractRepository.findById((int)id).orElse(null);
            if(c == null) return "合同不存在";

            if("pass".equals(action)) {
                // 通过：合同生效，关联人转正
                c.setState(1);
                KeyContact kc = c.getKeyContact();
                if (kc != null && "待审核".equals(kc.getState())) {
                    kc.setState("正常");
                    keyContactRepository.save(kc);
                }
                contractRepository.save(c);
                return "ok";
            } else if("reject".equals(action)) {
                // 驳回：删除合同，彻底删除关联的临时人（不留痕迹）
                KeyContact kc = c.getKeyContact();
                contractRepository.delete(c);
                if (kc != null && "待审核".equals(kc.getState())) {
                    keyContactRepository.delete(kc);
                }
                return "ok";
            }
            return "参数错误";
        } catch (Exception e) {
            return e.toString();
        }
    }

    @PostMapping("delete")
    public String deleteContract(@RequestBody Integer id) {
        try {
            contractRepository.deleteById(id);
            return "ok";
        } catch (Exception e) {
            return "删除失败";
        }
    }
}