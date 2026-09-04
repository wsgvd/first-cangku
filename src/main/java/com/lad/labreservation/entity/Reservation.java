package com.lad.labreservation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("reservations")
public class Reservation {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String reservationNo;
    private Integer userId;
    private Integer equipmentId;
    private Integer quantity;
    private BigDecimal totalFee;
    private String status;        // PENDING, APPROVED, REJECTED, COMPLETED, CANCELLED
    private String applicantName;
    private String applicantPhone;
    private String purpose;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer approverId;
    private LocalDateTime approveTime;
    private String rejectReason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
