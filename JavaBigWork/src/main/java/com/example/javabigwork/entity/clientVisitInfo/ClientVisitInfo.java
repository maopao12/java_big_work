package com.example.javabigwork.entity.clientVisitInfo;

import com.example.javabigwork.entity.client.Client;
import com.example.javabigwork.entity.staff.Staff;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Entity
@Data
public class ClientVisitInfo { // 客户来访信息
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id; // 编号

    @ManyToOne
    @JoinColumn(name = "client_id")
    @JsonIgnoreProperties({"clientVisitInfos", "projectChances", "contracts", "afterSales", "keyContacts", "bids"})
    private Client client;

    private String state;

    private String auditState;

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date visitTime; // 来访日期

    @ManyToOne
    private Staff liaisonMan; // 联络员

    private String visitForWhat;

    private String remark; // 备注

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastUpdateTime; // 最后一次修改时间

    public ClientVisitInfo(){}
}