package com.example.javabigwork.entity.afterSale;

import com.example.javabigwork.entity.client.Client; // 导入Client
import com.example.javabigwork.entity.contract.Contract;
import com.example.javabigwork.entity.staff.Staff;
import com.example.javabigwork.entity.salesArea.SalesArea;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // 导入注解
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Entity
@Data
public class AfterSale {//售后信息
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;//编号

    private String name;

    // 【新增】为了支持 Client 类的 mappedBy="client"
    // 【新增】防止死循环
    @ManyToOne
    @JoinColumn(name = "client_id")
    @JsonIgnoreProperties({"contracts", "projectChances", "afterSales", "clientVisitInfos", "keyContacts"})
    private Client client;

    @ManyToOne
    private SalesArea area;

    @ManyToOne
    private Staff staff;

    @ManyToOne
    private Contract contract;

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastUpdateTime;//最后一次修改时间
}