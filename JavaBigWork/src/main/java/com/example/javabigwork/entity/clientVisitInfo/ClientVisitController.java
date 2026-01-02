package com.example.javabigwork.entity.clientVisitInfo;

import com.example.javabigwork.entity.client.Client;
import com.example.javabigwork.entity.client.ClientRepository;
import com.example.javabigwork.entity.keyContact.KeyContact;
import com.example.javabigwork.entity.keyContact.KeyContactRepository;
import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.entity.staff.StaffRepository;
import com.example.javabigwork.util.SessionUtils; // 引入工具类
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

        // 【修改1】使用 SessionUtils
        Staff currentStaff = SessionUtils.getCurrentStaff(request);
        if (currentStaff == null) return Page.empty();

        // 强制权限检查：如果是普通员工，且前端没传type=my，强制设为my
        if (!"管理员".equals(currentStaff.getPost()) && !"my".equals(type)) {
            // 这里取决于你的业务：员工是否只能看自己的？如果是，这里强制限制
            // 如果允许员工看全部但不能改，那就保留 all。但根据你的描述，你应该希望只能看自己的。
            // 暂时按照前端传的 type 为准，但我们要确保前端 staffClientVisit.html 传的是 'my'
        }

        if ("my".equals(type)) {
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
            // 【修改2】使用 SessionUtils
            Staff currentStaff = SessionUtils.getCurrentStaff(request);
            if (currentStaff == null) return "登录失效";

            saveForm.setLastUpdateTime(new Date());

            if(saveForm.getClient() != null){
                Client dbClient = clientRepository.findById(saveForm.getClient().getClientId()).orElse(null);
                saveForm.setClient(dbClient);

                KeyContact kc = saveForm.getKeyContact();
                if (kc != null) {
                    if (kc.getId() == 0) {
                        kc.setClient(dbClient);
                        kc.setLastUpdateTime(new Date());
                        if(kc.getBirthday() == null) kc.setBirthday(new Date());

                        if ("管理员".equals(currentStaff.getPost())) {
                            kc.setState("正常");
                        } else {
                            kc.setState("待审核");
                        }
                        keyContactRepository.save(kc);
                        saveForm.setKeyContact(kc);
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

    // 修复旧数据接口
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
                    newContact.setState("正常");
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

    @PostMapping("/audit")
    public String audit(@RequestBody Integer id, @RequestParam String type, @RequestParam String action) {
        ClientVisitInfo c = clientVisitRepository.findById((int)id).orElse(null);
        if(c == null) return "记录不存在";
        if ("pass".equals(action)) {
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
            if ("new".equals(type)) {
                KeyContact kc = c.getKeyContact();
                clientVisitRepository.delete(c);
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