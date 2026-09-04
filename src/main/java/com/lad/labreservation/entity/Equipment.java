package com.lad.labreservation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("equipment")
public class Equipment {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String name;
    private String description;
    private BigDecimal fee;
    private Integer totalQuantity;
    private String labName;
    private String model;
    private String statusDesc;
    private Integer status;       // 0不可用 1可用
    private LocalDateTime createTime;
}
