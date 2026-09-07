package com.lad.labreservation.service;

import com.lad.labreservation.entity.Reservation;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationService {

    // 创建预约申请
    Reservation createReservation(Integer userId, Integer equipmentId, Integer quantity,
                                  String applicantName, String applicantPhone, String purpose,
                                  LocalDateTime startTime, LocalDateTime endTime);

    // 根据用户ID查询预约列表
    List<Reservation> findByUserId(Integer userId);

    Reservation findById(Integer reservationId);

    // 查询所有待审批的预约
    List<Reservation> findAllPending();

    // 查询所有已批准的预约
    List<Reservation> findAllApproved();

    // 审批通过
    boolean approveReservation(Integer reservationId, Integer approverId);

    // 审批拒绝
    boolean rejectReservation(Integer reservationId, Integer approverId, String reason);

    // 用户取消预约（仅限待审批状态可取消）
    boolean cancelReservation(Integer reservationId);

    // 完成预约（使用完毕后标记完成）
    boolean completeReservation(Integer reservationId);

    boolean finalApproved(Integer reservationId, Integer approverId);

}
