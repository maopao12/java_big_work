package com.example.javabigwork.entity.payment;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column
    private String num;
    @Column
    private Float sum;
    @Column
    private String name;
    @Temporal(TemporalType.DATE)
    private Date day;
    @Column
    private String remark;
}
