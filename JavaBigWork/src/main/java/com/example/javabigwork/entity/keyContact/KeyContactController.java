package com.example.javabigwork.entity.keyContact;

import com.example.javabigwork.contract.ContractRepository;
import com.example.javabigwork.entity.client.ClientRepository;
import com.example.javabigwork.entity.clientVisitInfo.ClientVisitInfo;
import com.example.javabigwork.entity.clientVisitInfo.ClientVisitRepository;
import com.example.javabigwork.entity.contract.Contract;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/keyContact")
@CrossOrigin
public class KeyContactController {

    @Autowired
    private KeyContactRepository keyContactRepository;
    @Autowired
    private ClientRepository clientRepository;

    // 【新增注入】用于查关联信息
    @Autowired
    private ClientVisitRepository clientVisitRepository;
    @Autowired
    private ContractRepository contractRepository;

    @PostMapping("/save")
    public String saveKeyContact(@RequestBody KeyContact keyContact) {
        try {
            keyContact.setLastUpdateTime(new Date());
            if(keyContact.getClient() != null && keyContact.getClient().getName() != null){
                keyContact.setClient(clientRepository.findByName(keyContact.getClient().getName()));
            }
            if(keyContact.getState() == null) keyContact.setState("正常");

            keyContactRepository.save(keyContact);
            return "ok";
        } catch (Exception e) {
            e.printStackTrace();
            return "保存失败：" + e.getMessage();
        }
    }

    @GetMapping("/get")
    public Page<KeyContact> getKeyContact(@RequestParam String findCondition, @RequestParam Integer pageNumber, @RequestParam Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("lastUpdateTime").descending());
        return keyContactRepository.findByCondition("%" + findCondition + "%", pageable);
    }

    @GetMapping("/getByClientId")
    public List<KeyContact> getByClientId(@RequestParam Integer clientId) {
        // 只查正常的
        return keyContactRepository.findByClientIdAndState(clientId, "正常");
    }

    /**
     * 【新增接口】查询该关键人物关联的来访记录和合同
     */
    @GetMapping("/getRelatedInfo")
    public Map<String, Object> getRelatedInfo(@RequestParam Integer contactId) {
        Map<String, Object> result = new HashMap<>();

        // 查来访记录 (JPA自动生成的findByKeyContactId方法如果没有，我们下面去Repository加)
        // 这里为了简单，我们用已有的Repository方法，如果没有就得去加。
        // 为了稳妥，我们直接在 KeyContactRepository 里不用加，因为 Contract 和 VisitInfo 实体里都有 KeyContact 字段
        // 所以我们应该去 ContractRepository 和 ClientVisitRepository 里查

        List<ClientVisitInfo> visits = clientVisitRepository.findByKeyContactId(contactId);
        List<Contract> contracts = contractRepository.findByKeyContactId(contactId);

        result.put("visits", visits);
        result.put("contracts", contracts);
        return result;
    }

    @PostMapping("delete")
    public String deleteKeyContact(@RequestBody Integer id) {
        try {
            keyContactRepository.deleteById(id);
            return "ok";
        } catch (Exception e) {
            return "删除失败";
        }
    }
}