package com.example.javabigwork.entity.permission;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "module_permission")
@Data
public class ModulePermission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "staff_id")
    private int staffId;

    @Column(name = "module_name")
    private String moduleName; // "price" (报价) 或 "bid" (投标)

    @Column(name = "can_add")
    private boolean canAdd;

    @Column(name = "can_delete")
    private boolean canDelete;

    @Column(name = "can_update")
    private boolean canUpdate;

    @Column(name = "can_query")
    private boolean canQuery;
}