package com.lad.labreservation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("equipment_comments")
public class EquipmentComment {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer equipmentId;
    private Integer userId;
    private Integer parentId;
    private String content;
    private Integer likeCount;
    private Integer dislikeCount;
    private LocalDateTime createTime;
}