package com.example.javabigwork.entity.keyContact;

import com.example.javabigwork.entity.client.Client;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Entity
@Data
public class KeyContact { // 关键人物
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id; // 编号

    @ManyToOne
    @JoinColumn(name = "client_id")
    @JsonIgnoreProperties({"contracts", "projectChances", "afterSales", "clientVisitInfos", "keyContacts"})
    private Client client;

    private String name;

    private String gender; // 性别

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date birthday;

    private String post; // 职位

    @Column(columnDefinition = "varchar(255) default '待审核'")
    private String state; // 状态：正常、待审核

    private String maritalStatus; // 婚姻状况

    private String hobbies; // 个人爱好

    private String phone; // 电话

    // 【新增字段】是否为主要联系人 (是/否)
    private String isPrimaryContact;

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastUpdateTime; // 最后一次修改时间
}