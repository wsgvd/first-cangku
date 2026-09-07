package com.lad.labreservation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("comment_votes")
public class CommentVote {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer commentId;
    private Integer userId;
    private String voteType;
    private LocalDateTime createTime;
}