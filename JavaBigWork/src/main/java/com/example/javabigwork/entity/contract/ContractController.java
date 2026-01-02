package com.example.javabigwork.entity.contract;

import com.example.javabigwork.contract.ContractRepository;
import com.example.javabigwork.entity.client.Client;
import com.example.javabigwork.entity.client.ClientRepository;
import com.example.javabigwork.entity.equipment.Equipment;
import com.example.javabigwork.entity.equipment.EquipmentRepository;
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
import org.springframework.transaction.annotation.Transactional;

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
    @Autowired
    private EquipmentRepository equipmentRepository;

    @PostMapping("/save")
    @Transactional
    public String saveContract(@RequestBody Contract contract, HttpServletRequest request) {
        try {
            Staff currentStaff = SessionUtils.getCurrentStaff(request);
            if (currentStaff == null) return "登录失效，请重新登录";

            System.out.println("【调试日志】开始保存合同：" + contract.getName());
            contract.setLastUpdateTime(new Date());

            // 1. 绑定客户
            if (contract.getClient() != null) {
                Client dbClient = clientRepository.findById(contract.getClient().getClientId()).orElse(null);
                contract.setClient(dbClient);
                if (dbClient != null) contract.setCustomerName(dbClient.getName());
            }

            // 2. 处理签订人
            KeyContact kc = contract.getKeyContact();
            if (kc != null && contract.getClient() != null) {
                if (kc.getId() == 0) {
                    kc.setClient(contract.getClient());
                    kc.setLastUpdateTime(new Date());
                    if(kc.getBirthday() == null) kc.setBirthday(new Date());
                    if(kc.getIsPrimaryContact() == null) kc.setIsPrimaryContact("否");
                    kc.setState("管理员".equals(currentStaff.getPost()) ? "正常" : "待审核");
                    keyContactRepository.save(kc);
                    contract.setKeyContact(kc);
                }
            }

            // 3. 处理片区
            if (contract.getArea() != null) {
                SalesArea dbArea = salesAreaRepository.findById(contract.getArea().getId()).orElse(null);
                contract.setArea(dbArea);
            }

            // 4. 核心逻辑：处理产品与库存
            Equipment dbProduct = null;
            if (contract.getEquipment() != null && contract.getEquipment().getId() != 0) {
                // 兼容查找逻辑
                try {
                    dbProduct = equipmentRepository.findById(contract.getEquipment().getId());
                } catch (Exception ex) { // 【修复】这里改名为 ex，避免和下面的 e 冲突
                    // 如果 findById 报错，这里兜底
                    dbProduct = equipmentRepository.findAll().stream()
                            .filter(e -> e.getId() == contract.getEquipment().getId())
                            .findFirst().orElse(null);
                }

                if (dbProduct != null) {
                    contract.setEquipment(dbProduct); // 关联查出来的实体

                    // 计算总价
                    try {
                        float price = Float.parseFloat(dbProduct.getPrice());
                        int count = contract.getEquipmentCount();
                        if (count <= 0) return "保存失败：数量必须大于0";
                        contract.setTotalPrice(price * count);
                    } catch (Exception ex) {
                        return "保存失败：产品价格或数量格式错误";
                    }
                }
            }

            // 5. 设置状态 & 管理员直接扣库存
            if (contract.getId() == 0) { // 新增
                if ("管理员".equals(currentStaff.getPost())) {
                    contract.setState(1); // 直接通过
                    contract.setPrincipal(currentStaff);

                    // === 管理员扣库存逻辑 ===
                    if (dbProduct != null) {
                        try {
                            // 安全解析库存
                            String numStr = dbProduct.getNum();
                            int currentStock = 0;
                            if (numStr != null && numStr.matches("-?\\d+")) {
                                currentStock = Integer.parseInt(numStr);
                            }

                            int buyNum = contract.getEquipmentCount();
                            System.out.println("【管理员新增】当前库存：" + currentStock + "，购买：" + buyNum);

                            if (currentStock < buyNum) {
                                return "保存失败：库存不足，仅剩 " + currentStock;
                            }

                            // 扣减并强制刷新
                            dbProduct.setNum(String.valueOf(currentStock - buyNum));
                            equipmentRepository.saveAndFlush(dbProduct); // 强制写入
                            System.out.println("【管理员新增】库存已扣减为：" + dbProduct.getNum());

                        } catch (Exception ex) {
                            ex.printStackTrace();
                            return "保存失败：库存更新异常";
                        }
                    }
                } else {
                    contract.setState(0); // 待审核
                    contract.setPrincipal(currentStaff);
                }
                contractRepository.save(contract);
                return "新增成功";
            } else {
                // 修改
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
    @Transactional
    public String auditContract(@RequestBody Integer id, @RequestParam String action) {
        try {
            Contract c = contractRepository.findById((int)id).orElse(null);
            if(c == null) return "合同不存在";

            if("pass".equals(action)) {
                // 审核通过：扣减库存
                if (c.getEquipment() != null) {
                    Equipment eq = c.getEquipment();
                    // 重新查一遍最新的
                    Equipment dbEq = null;
                    try {
                        dbEq = equipmentRepository.findById(eq.getId());
                    } catch (Exception ex) { // 【修复】这里也改名为 ex
                        dbEq = equipmentRepository.findAll().stream()
                                .filter(e -> e.getId() == eq.getId())
                                .findFirst().orElse(null);
                    }

                    if (dbEq != null) {
                        String numStr = dbEq.getNum();
                        int currentStock = 0;
                        if (numStr != null && numStr.matches("-?\\d+")) {
                            currentStock = Integer.parseInt(numStr);
                        }

                        int buyNum = c.getEquipmentCount();

                        if (currentStock < buyNum) {
                            return "审核失败：库存不足，仅剩 " + currentStock;
                        }

                        dbEq.setNum(String.valueOf(currentStock - buyNum));
                        equipmentRepository.saveAndFlush(dbEq); // 强制刷新
                    }
                }

                c.setState(1);
                KeyContact kc = c.getKeyContact();
                if (kc != null && "待审核".equals(kc.getState())) {
                    kc.setState("正常");
                    keyContactRepository.save(kc);
                }
                contractRepository.save(c);
                return "ok";
            } else if("reject".equals(action)) {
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