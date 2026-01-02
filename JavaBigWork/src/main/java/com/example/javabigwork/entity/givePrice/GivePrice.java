package com.example.javabigwork.entity.givePrice;

import com.example.javabigwork.entity.client.Client;
import com.example.javabigwork.entity.equipment.Equipment;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // 务必导入
import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
public class GivePrice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id; // 编号

    @ManyToOne
    private Equipment equipment; // 产品

    private double price; // 报价

    @ManyToOne
    @JsonIgnoreProperties({"clientVisitInfos", "projectChances", "contracts", "afterSales", "keyContacts", "bids"})
    private Client client; // 报价人

    private Date time; // 日期

    private String remark; // 备注

    public GivePrice() {}
}