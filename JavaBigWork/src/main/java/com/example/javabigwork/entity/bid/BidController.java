package com.example.javabigwork.entity.bid;

import com.example.javabigwork.PageTable;
import com.example.javabigwork.entity.client.ClientRepository;
import com.example.javabigwork.entity.givePrice.GivePrice;
import com.example.javabigwork.entity.projectChance.ProjectChanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BidController extends PageTable {
    @Autowired
    private BidRepository bidRepository;
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private ProjectChanceRepository projectChanceRepository;

    @PostMapping("/findPageBidByKey")
    public Page findPageBidByKey(String pi, String ps, String bidNameKey,String clientNameKey,String stateKey) {
        Pageable pageable=getPageable(pi,ps);
        Page p=bidRepository.findBidPage(bidNameKey,clientNameKey,stateKey,pageable);
        return p;
    }

    @PostMapping("/saveBid")
    public String saveBid(@RequestBody Bid saveForm){
        try{
            if(!saveForm.getState().equals("未总结")){
                saveForm.getProjectChance().setState("已完成");
            }
            if(saveForm.getId()==0){
                if(saveForm.getBidName()!=null){
                    saveForm.setClient(clientRepository.findByName(saveForm.getClient().getName()));
                    saveForm.setProjectChance(projectChanceRepository.findById(saveForm.getProjectChance().getId()));
                    bidRepository.save(saveForm);
                    return "新增成功";
                }
            }else{
                if(saveForm.getBidName()!=null){
                    bidRepository.save(saveForm);
                    return "修改成功";
                }
            }
        }catch (Exception e){
            return e.toString();
        }
        return "保存失败";
    }

    @PostMapping("/deleteBid")
    public String deleteBid(int id){
        try {
            bidRepository.deleteById(id);
            return "ok";
        }catch (Exception e){
            return e.toString();
        }
    }


}
