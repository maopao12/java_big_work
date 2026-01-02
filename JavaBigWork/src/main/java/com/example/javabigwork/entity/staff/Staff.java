package com.example.javabigwork.entity.staff;

import com.example.javabigwork.entity.salesArea.SalesArea;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Entity
@Data
public class Staff {//人员
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;//编号

    @Column(unique=true, nullable=false)
    private String username;

    @Column(nullable = false)
    private String password;

    private String name;

    private String sex;

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date birthday;

    @ManyToOne
    private SalesArea area;

    @Column(nullable = false)
    private String post;//职务(营销人员、片区负责人、管理员)

    private String phone;

    private String remark;

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastUpdateTime;//最后一次修改时间

    @Column(columnDefinition = "int default 1")
    private Integer state;

    @Column(nullable = false)
    private String department;//部门（销售、成套、外贸）

    public Staff(){}
    public Staff(int id, String username, String password, String name, String sex, Date birthday, SalesArea area, String post, String phone, String remark, Date lastUpdateTime, String department) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.name = name;
        this.sex = sex;
        this.birthday = birthday;
        this.area = area;
        this.post = post;
        this.phone = phone;
        this.remark = remark;
        this.lastUpdateTime = lastUpdateTime;
        this.department = department;
    }
}
