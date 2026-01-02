package com.example.javabigwork.entity.client;

import com.example.javabigwork.entity.afterSale.AfterSale;
import com.example.javabigwork.entity.clientVisitInfo.ClientVisitInfo;
import com.example.javabigwork.entity.contract.Contract;
import com.example.javabigwork.entity.keyContact.KeyContact;
import com.example.javabigwork.entity.projectChance.ProjectChance;
import com.example.javabigwork.entity.salesArea.SalesArea;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@Entity
@Data
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int clientId;//编号

    @Column(unique=true,nullable = false)
    private String name;

    private String unit;//单位

    @ManyToOne
    private SalesArea area;//所属区域

    private String industry;//行业
    private String district;//地区
    private String attribute;//属性
    private String credit;//信用评级
    private String phone;//联系电话

    // 【修改点】去掉 fetch = FetchType.EAGER，使用默认的懒加载，提升速度！
    @ManyToMany
    @JsonIgnoreProperties("client")
    private List<KeyContact> keyContacts;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
    @JsonIgnoreProperties("client")
    private List<ProjectChance> projectChances;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
    @JsonIgnoreProperties("client")
    private List<Contract> contracts;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
    @JsonIgnoreProperties("client")
    private List<AfterSale> afterSales;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
    @JsonIgnoreProperties("client")
    private List<ClientVisitInfo> clientVisitInfos;

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastUpdateTime;

    public Client(){}
}