package com.example.javabigwork.entity.keyContact;

import com.example.javabigwork.entity.client.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List; // 记得导入 List

@RestController
@RequestMapping("/keyContact")
@CrossOrigin
public class KeyContactController {

    @Autowired
    private KeyContactRepository keyContactRepository;

    @Autowired
    private ClientRepository clientRepository;

    @PostMapping("/save")
    public String saveKeyContact(@RequestBody KeyContact keyContact) {
        try {
            keyContact.setLastUpdateTime(new Date());

            if(keyContact.getClient() != null && keyContact.getClient().getName() != null){
                keyContact.setClient(clientRepository.findByName(keyContact.getClient().getName()));
            }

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