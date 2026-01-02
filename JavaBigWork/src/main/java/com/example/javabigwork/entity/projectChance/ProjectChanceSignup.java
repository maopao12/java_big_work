package com.example.javabigwork.entity.projectChance;

import com.example.javabigwork.entity.staff.Staff;
import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;

@Entity
@Data
public class ProjectChanceSignup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int projectId; // 项目ID

    @ManyToOne
    @JoinColumn(name = "staff_id")
    private Staff staff;   // 报名人

    private Date signupTime;
}