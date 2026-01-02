package com.example.javabigwork.entity.contract;

import com.example.javabigwork.entity.client.Client;
import com.example.javabigwork.entity.equipment.Equipment; // 【引入产品实体】
import com.example.javabigwork.entity.keyContact.KeyContact;
import com.example.javabigwork.entity.salesArea.SalesArea;
import com.example.javabigwork.entity.staff.Staff;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Entity
@Data
public class Contract { // 合同
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id; // 编号

    private String name;

    @ManyToOne
    private SalesArea area;

    @ManyToOne
    @JoinColumn(name = "client_id")
    @JsonIgnoreProperties({"contracts", "projectChances", "afterSales", "clientVisitInfos", "keyContacts"})
    private Client client;

    // --- 新增功能开始 ---

    // 关联的产品
    @ManyToOne
    @JoinColumn(name = "equipment_id")
    private Equipment equipment;

    // 购买数量
    private Integer equipmentCount;

    // --- 新增功能结束 ---

    @ManyToOne
    @JoinColumn(name = "key_contact_id")
    private KeyContact keyContact;

    // 负责人
    @ManyToOne
    @JoinColumn(name = "staff_id")
    private Staff principal;

    // 状态：0=待审核，1=已通过
    @Column(columnDefinition = "int default 1")
    private Integer state;

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime; // 合同创建时间

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime; // 合同交货期

    private Float totalPrice; // 总价（现在将由后端自动计算）

    private String customerName; // 客户名称备份

    private String content; // 合同内容

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastUpdateTime; // 最后一次修改时间
}