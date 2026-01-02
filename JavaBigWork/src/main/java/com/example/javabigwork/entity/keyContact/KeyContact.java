package com.example.javabigwork.entity.keyContact;

import com.example.javabigwork.entity.client.Client;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Entity
@Data
public class KeyContact { // 客户关键人物
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id; // 编号

    private String name;

    private String gender;

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date birthday;

    private String post; // 职务

    // 婚姻状况
    private String maritalStatus;

    // 个人爱好
    private String hobbies;

    // 备注
    private String remark;

    private String state;

    private String superior; // 直接上级

    private String phone;

    private String isPrimaryContact; // 是否为主要联系人

    @ManyToOne
    @JoinColumn(name = "client_id")
    @JsonIgnoreProperties({"keyContacts", "projectChances", "contracts", "afterSales", "clientVisitInfos"})
    private Client client;

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastUpdateTime;
}