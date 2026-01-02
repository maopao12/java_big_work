package com.example.javabigwork.entity.keyContact;

import com.example.javabigwork.contract.ContractRepository;
import com.example.javabigwork.entity.client.ClientRepository;
import com.example.javabigwork.entity.clientVisitInfo.ClientVisitRepository;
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
    @Autowired
    private ClientVisitRepository clientVisitRepository; // 新增注入
    @Autowired
    private ContractRepository contractRepository;       // 新增注入

    @PostMapping("/save")
    public String saveKeyContact(@RequestBody KeyContact keyContact) {
        try {
            keyContact.setLastUpdateTime(new Date());
            if(keyContact.getClient() != null && keyContact.getClient().getName() != null){
                keyContact.setClient(clientRepository.findByName(keyContact.getClient().getName()));
            }
            // 默认为正常，但在合同/来访模块调用时会根据身份覆盖此状态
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
        return keyContactRepository.findByClientId(clientId);
    }

    // 【新增接口】获取关联信息
    @GetMapping("/getRelatedInfo")
    public Map<String, Object> getRelatedInfo(@RequestParam Integer contactId) {
        Map<String, Object> result = new HashMap<>();
        result.put("visits", clientVisitRepository.findByKeyContactId(contactId));
        result.put("contracts", contractRepository.findByKeyContactId(contactId));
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