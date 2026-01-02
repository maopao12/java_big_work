package com.example.javabigwork.entity.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/client")
@CrossOrigin
public class ClientController {

    @Autowired
    private ClientRepository clientRepository;

    @PostMapping("/save")
    public void saveClient(@RequestBody Client client) {
        client.setLastUpdateTime(new Date());
        clientRepository.save(client);
    }


    @GetMapping("/get")
    public Page<Client> getClient(@RequestParam String findCondition, @RequestParam Integer pageNumber, @RequestParam Integer pageSize) {

        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("clientId").ascending());

        return clientRepository.findByCondition("%" + findCondition + "%", pageable);
    }

    @PostMapping("/getAll")
    public List<Client> getAllClient() {
        return clientRepository.findAll();
    }

    @PostMapping("delete")
    public void deleteClient(@RequestBody Integer id) {
        clientRepository.deleteById(id);
    }
}
