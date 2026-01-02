package com.example.javabigwork.entity.givePrice;

import com.example.javabigwork.PageTable;
import com.example.javabigwork.entity.client.ClientRepository;
import com.example.javabigwork.entity.equipment.Equipment;
import com.example.javabigwork.entity.equipment.EquipmentRepository;
import com.example.javabigwork.entity.projectChance.ProjectChance;
import com.example.javabigwork.entity.staff.StaffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@RestController
public class GivePriceController extends PageTable {
    @Autowired
    private GivePriceRepository givePriceRepository;
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private EquipmentRepository equipmentRepository;


    @PostMapping("/findPageGivePriceByKey")
    public Page findPageEquipmentByKey(String pi, String ps, String equipmentName,String clientName) {
        Pageable pageable=getPageable(pi,ps);
        Page p=givePriceRepository.findGivePricePage(equipmentName,clientName,pageable);
        return p;
    }


    @PostMapping("/saveGivePrice")
    public String saveGivePrice(@RequestBody GivePrice saveForm){
        try {
            if(saveForm.getId()==0){
                if(saveForm.getEquipment()!=null&&saveForm.getClient()!=null){
                    saveForm.setClient(clientRepository.findByName(saveForm.getClient().getName()));
                    saveForm.setEquipment(equipmentRepository.findById(saveForm.getEquipment().getId()));
                    givePriceRepository.save(saveForm);
                    return "新增成功";
                }
            }else{
                if(saveForm.getEquipment()!=null&&saveForm.getClient()!=null){
                    givePriceRepository.save(saveForm);
                    return "修改成功";
                }
            }
        }catch (Exception e){
            return e.toString();
        }
        return "保存失败";
    }

    @PostMapping("/deleteGivePrice")
    public String deleteGivePrice(int id){
        try {
            givePriceRepository.deleteById(id);
            return "ok";
        }catch (Exception e){
            return e.toString();
        }
    }







}
