package com.example.javabigwork.entity.bid;

import com.example.javabigwork.entity.client.Client;
import com.example.javabigwork.entity.projectChance.ProjectChance;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Entity
@Data
public class Bid {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id; // 编号

    private String bidName; // 标书名称

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date bidTime; // 投标日期

    private String lecturer; // 讲标人

    private String state; // 状态：未总结、已中标、未中标

    @ManyToOne
    @JoinColumn(name = "client_id")
    // 【关键修复】禁止查询 bids, projectChances 等，防止死循环
    @JsonIgnoreProperties({"bids", "contracts", "projectChances", "clientVisitInfos", "keyContacts"})
    private Client client;

    @ManyToOne
    @JoinColumn(name = "project_chance_id")
    @JsonIgnoreProperties({"bids", "client", "contracts"})
    private ProjectChance projectChance;
}