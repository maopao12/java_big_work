package com.example.javabigwork.entity.salesArea;

import com.example.javabigwork.entity.staff.Staff;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // 务必导入
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Entity
@Data
public class SalesArea { // 销售片区
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id; // 编号

    @Column(unique=true, nullable = false)
    private String name;

    private String superiorDepartment; // 上级部门

    // 片区负责人
    @ManyToOne
    @JoinColumn(name = "principal_id")
    @JsonIgnoreProperties({"area", "password", "username", "department"})
    private Staff principal;

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date createTime; // 创建时间

    private String remark; // 备注

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastUpdateTime; // 最后一次修改时间
}