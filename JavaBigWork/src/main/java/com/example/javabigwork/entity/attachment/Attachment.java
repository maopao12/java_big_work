package com.example.javabigwork.entity.attachment;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Data
public class Attachment {//附件
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;//编号

    private String filePath;//文件路径

    private String fileName;

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastUpdateTime;//最后一次修改时间


}
