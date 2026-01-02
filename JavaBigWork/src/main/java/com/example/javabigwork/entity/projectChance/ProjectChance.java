package com.example.javabigwork.entity.projectChance;

import com.example.javabigwork.entity.client.Client;
import com.example.javabigwork.entity.salesArea.SalesArea;
import com.example.javabigwork.entity.staff.Staff;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // 务必导入
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Entity
@Data
public class ProjectChance { // 项目机会
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id; // 编号

    private String name; // 机会主题（机会名称）

    private String projectName; // 项目名称

    @ManyToOne
    @JoinColumn(name = "client_id")
    // 【关键修复】忽略 Client 内部的列表
    @JsonIgnoreProperties({"clientVisitInfos", "projectChances", "contracts", "afterSales", "keyContacts", "bids"})
    private Client client; // 客户

    @ManyToOne
    private SalesArea area; // 片区

    private String state; // 状态(待分配，已分配/跟踪，已完成，已关闭)

    @ManyToOne
    private Staff principal; // 负责人

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date createTime; // 创建时间

    private String remark; // 备注

    private String closeReason; // 关闭原因

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastUpdateTime; // 最后一次修改时间

    public ProjectChance(){}
}