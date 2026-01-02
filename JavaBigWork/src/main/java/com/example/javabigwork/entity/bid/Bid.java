package com.example.javabigwork.entity.bid;

import com.example.javabigwork.entity.client.Client;
import com.example.javabigwork.entity.projectChance.ProjectChance;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // 务必导入
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Bid {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id; // 编号

    private String bidName; // 投标项目

    @ManyToOne(cascade = CascadeType.MERGE)
    // 【关键修复】防止 ProjectChance 死循环
    @JsonIgnoreProperties({"client", "principal", "area"})
    private ProjectChance projectChance; // 该投标对应的机会

    @ManyToOne
    // 【关键修复】防止 Client 死循环
    @JsonIgnoreProperties({"clientVisitInfos", "projectChances", "contracts", "afterSales", "keyContacts", "bids"})
    private Client client; // 投标人

    private String state; // 已中、未中、流标、废标

    private String summary; // 总结

    public Bid() {}
}