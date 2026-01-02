package com.example.javabigwork.entity.equipment;

import com.example.javabigwork.entity.attachment.Attachment;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // 务必导入这个
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@Entity
@Data
public class Equipment {//单体设备
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;//编号

    private String type; // 单体设备 成套设备 备品备件

    private String name;

    private String model;//型号

    private String size;//尺寸

    private String weight;//重量

    private String deliveryCycle;//交货周期


    @OneToMany(cascade = CascadeType.ALL)
    @JsonIgnoreProperties("equipment")
    private List<Attachment> attachmentList;

    private String remark;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;//入库时间

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastUpdateTime;//最后一次修改时间

    private String price;//价格

    private String num;//数量

    private String department;//部门（销售、成套、外贸）

    public Equipment(){}


    public Equipment(int id, String type, String name, String model, String size, String weight, String deliveryCycle, List<Attachment> attachmentList, String remark, Date createTime, Date lastUpdateTime, String price, String num, String department) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.model = model;
        this.size = size;
        this.weight = weight;
        this.deliveryCycle = deliveryCycle;
        this.attachmentList = attachmentList;
        this.remark = remark;
        this.createTime = createTime;
        this.lastUpdateTime = lastUpdateTime;
        this.price = price;
        this.num = num;
        this.department = department;
    }
}