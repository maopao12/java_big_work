package com.example.javabigwork.entity.clientVisitInfo;

import com.example.javabigwork.entity.client.Client;
import com.example.javabigwork.entity.client.ClientRepository;
import com.example.javabigwork.entity.keyContact.KeyContact;
import com.example.javabigwork.entity.keyContact.KeyContactRepository;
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
import java.util.List;
import java.util.Random;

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
    @Autowired
    private KeyContactRepository keyContactRepository;

    @GetMapping("/get")
    public Page<ClientVisitInfo> getList(@RequestParam String findCondition,
                                         @RequestParam Integer pageNumber,
                                         @RequestParam Integer pageSize,
                                         @RequestParam(defaultValue = "all") String type,
                                         HttpServletRequest request) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("lastUpdateTime").descending());
        Staff currentStaff = (Staff) request.getSession().getAttribute("staff");

        if ("my".equals(type) && currentStaff != null) {
            return clientVisitRepository.findByStaffId("%" + findCondition + "%", currentStaff.getId(), pageable);
        } else if ("pending".equals(type)) {
            return clientVisitRepository.findPending(pageable);
        } else {
            return clientVisitRepository.findClientVisitInfoPage("%" + findCondition + "%", pageable);
        }
    }

    @PostMapping("/save")
    public String saveClientVisit(@RequestBody ClientVisitInfo saveForm, HttpServletRequest request){
        try {
            Staff currentStaff = (Staff) request.getSession().getAttribute("staff");
            if (currentStaff == null) return "登录失效";

            saveForm.setLastUpdateTime(new Date());

            if(saveForm.getClient() != null){
                Client dbClient = clientRepository.findById(saveForm.getClient().getClientId()).orElse(null);
                saveForm.setClient(dbClient);

                // --- 核心修改：处理关键人物 ---
                KeyContact kc = saveForm.getKeyContact();
                if (kc != null) {
                    if (kc.getId() == 0) {
                        // 新增模式
                        kc.setClient(dbClient);
                        kc.setLastUpdateTime(new Date());
                        if(kc.getBirthday() == null) kc.setBirthday(new Date());

                        if ("管理员".equals(currentStaff.getPost())) {
                            kc.setState("正常");
                        } else {
                            kc.setState("待审核"); // 只有审核通过后才变正常
                        }

                        keyContactRepository.save(kc);
                        saveForm.setKeyContact(kc);
                    } else {
                        // 已有模式，无需修改 KeyContact，只关联 ID
                    }
                }
            }

            if ("管理员".equals(currentStaff.getPost())) {
                if (saveForm.getLiaisonMan() != null) {
                    Staff dbStaff = staffRepository.findById(saveForm.getLiaisonMan().getId());
                    saveForm.setLiaisonMan(dbStaff);
                }
            } else {
                saveForm.setLiaisonMan(currentStaff);
            }

            if(saveForm.getId() == 0) {
                if ("管理员".equals(currentStaff.getPost())) {
                    saveForm.setState("预约");
                } else {
                    saveForm.setState("待审核");
                }
                clientVisitRepository.save(saveForm);
                return "新增成功";
            } else {
                ClientVisitInfo old = clientVisitRepository.findById(saveForm.getId()).orElse(null);
                if(old != null) {
                    saveForm.setState(old.getState());
                    saveForm.setAuditState(old.getAuditState());
                }
                clientVisitRepository.save(saveForm);
                return "修改成功";
            }
        } catch (Exception e){
            e.printStackTrace();
            return "保存失败：" + e.getMessage();
        }
    }

    // 修复旧数据接口（保持状态为正常）
    @GetMapping("/fixLegacyData")
    public String fixLegacyData() {
        List<ClientVisitInfo> visits = clientVisitRepository.findAll();
        int count = 0;
        Random random = new Random();

        for (ClientVisitInfo v : visits) {
            if (v.getClient() != null && v.getKeyContact() == null) {
                List<KeyContact> contacts = keyContactRepository.findByClientId(v.getClient().getClientId());
                if (!contacts.isEmpty()) {
                    KeyContact randomOne = contacts.get(random.nextInt(contacts.size()));
                    v.setKeyContact(randomOne);
                } else {
                    KeyContact newContact = new KeyContact();
                    newContact.setName("关键人(补)-" + v.getClient().getName());
                    newContact.setClient(v.getClient());
                    newContact.setGender("男");
                    newContact.setBirthday(new Date());
                    newContact.setLastUpdateTime(new Date());
                    newContact.setState("正常"); // 修复的数据默认为正常

                    keyContactRepository.save(newContact);
                    v.setKeyContact(newContact);
                }
                clientVisitRepository.save(v);
                count++;
            }
        }
        return "数据修复完成，共处理 " + count + " 条。";
    }

    @PostMapping("/applyNext")
    public String applyNext(@RequestBody Integer id) {
        ClientVisitInfo c = clientVisitRepository.findById((int)id).orElse(null);
        if(c == null) return "记录不存在";
        if("预约".equals(c.getState())) c.setAuditState("进行中");
        else if("进行中".equals(c.getState())) c.setAuditState("完成");
        else return "无法推进";

        c.setLastUpdateTime(new Date());
        clientVisitRepository.save(c);
        return "ok";
    }

    // --- 核心修改：审核逻辑 ---
    @PostMapping("/audit")
    public String audit(@RequestBody Integer id, @RequestParam String type, @RequestParam String action) {
        ClientVisitInfo c = clientVisitRepository.findById((int)id).orElse(null);
        if(c == null) return "记录不存在";

        if ("pass".equals(action)) {
            // 审核通过
            if ("new".equals(type)) {
                c.setState("预约");
                KeyContact kc = c.getKeyContact();
                if (kc != null && "待审核".equals(kc.getState())) {
                    kc.setState("正常");
                    keyContactRepository.save(kc);
                }
            } else if ("advance".equals(type)) {
                if (c.getAuditState() != null) {
                    c.setState(c.getAuditState());
                    c.setAuditState(null);
                }
            }
            clientVisitRepository.save(c);
            return "ok";
        } else {
            // 审核驳回
            if ("new".equals(type)) {
                KeyContact kc = c.getKeyContact();

                // 先删来访记录
                clientVisitRepository.delete(c);

                // 再删关联的临时联系人
                if (kc != null && "待审核".equals(kc.getState())) {
                    keyContactRepository.delete(kc);
                }
            } else if ("advance".equals(type)) {
                c.setAuditState(null);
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
            c.setAuditState(null);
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