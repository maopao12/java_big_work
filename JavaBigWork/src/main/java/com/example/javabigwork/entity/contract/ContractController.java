package com.example.javabigwork.entity.contract;

import com.example.javabigwork.contract.ContractRepository;
import com.example.javabigwork.entity.client.Client;
import com.example.javabigwork.entity.client.ClientRepository;
import com.example.javabigwork.entity.salesArea.SalesArea;
import com.example.javabigwork.entity.salesArea.SalesAreaRepository;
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

    @PostMapping("/save")
    public String saveContract(@RequestBody Contract contract, HttpServletRequest request) {
        try {
            Staff currentStaff = (Staff) request.getSession().getAttribute("staff");
            if (currentStaff == null) return "登录失效，请重新登录";

            contract.setLastUpdateTime(new Date());

            if (contract.getClient() != null) {
                // 注意：Client的主键是 clientId
                Client dbClient = clientRepository.findById(contract.getClient().getClientId()).orElse(null);
                contract.setClient(dbClient);
                // 冗余字段处理
                if (dbClient != null) {
                    contract.setCustomerName(dbClient.getName());
                }
            }
            if (contract.getArea() != null) {
                // 注意：SalesArea的主键是 id
                SalesArea dbArea = salesAreaRepository.findById(contract.getArea().getId()).orElse(null);
                contract.setArea(dbArea);
            }

            // 权限与状态控制
            if (contract.getId() == 0) { // 新增
                if ("管理员".equals(currentStaff.getPost())) {
                    contract.setState(1);
                    if (contract.getPrincipal() == null) {
                        contract.setPrincipal(currentStaff);
                    }
                } else {
                    contract.setState(0);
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
        Staff currentStaff = (Staff) request.getSession().getAttribute("staff");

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
                c.setState(1);
                contractRepository.save(c);
                return "ok";
            } else if("reject".equals(action)) {
                contractRepository.delete(c);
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