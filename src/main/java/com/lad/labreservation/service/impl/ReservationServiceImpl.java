package com.lad.labreservation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lad.labreservation.entity.Equipment;
import com.lad.labreservation.entity.Reservation;
import com.lad.labreservation.mapper.ReservationMapper;
import com.lad.labreservation.service.ReservationService;
import com.lad.labreservation.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class ReservationServiceImpl implements ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;
    @Autowired
    private EquipmentService equipmentService;

    @Override
    @Transactional
    public Reservation createReservation(Integer userId, Integer equipmentId, Integer quantity,
                                         String applicantName, String applicantPhone, String purpose,
                                         LocalDateTime startTime, LocalDateTime endTime) {
        if (userId == null || equipmentId == null) throw new RuntimeException("用户和设备不能为空");
        if (quantity == null || quantity <= 0) throw new RuntimeException("预约数量必须大于0");
        if (startTime == null || endTime == null || !endTime.isAfter(startTime)) {
            throw new RuntimeException("预约结束时间必须晚于开始时间");
        }
        if (startTime.isBefore(LocalDateTime.now())) throw new RuntimeException("开始时间不能早于当前时间");

        Equipment equipment = equipmentService.findById(equipmentId);
        if (equipment == null) throw new RuntimeException("设备不存在");
        if (equipment.getTotalQuantity() == null || equipment.getTotalQuantity() < quantity) {
            throw new RuntimeException("设备数量不足");
        }
        if (equipment.getStatus() != 1) throw new RuntimeException("设备当前不可预约");

        LambdaQueryWrapper<Reservation> conflictQuery = new LambdaQueryWrapper<>();
        conflictQuery.eq(Reservation::getEquipmentId, equipmentId)
            .in(Reservation::getStatus, "PENDING", "APPROVED")
            .lt(Reservation::getStartTime, endTime)
            .gt(Reservation::getEndTime, startTime);
        int reservedQuantity = reservationMapper.selectList(conflictQuery).stream()
            .map(Reservation::getQuantity)
            .filter(value -> value != null)
            .mapToInt(Integer::intValue)
            .sum();
        if (reservedQuantity + quantity > equipment.getTotalQuantity()) {
            throw new RuntimeException("该时间段设备可用数量不足");
        }

        // 扣减可用数量（实际项目中可改为扣减库存）
        // 这里简单演示，不真正扣减，只做数量校验

        Reservation reservation = new Reservation();
        reservation.setReservationNo(generateReservationNo());
        reservation.setUserId(userId);
        reservation.setEquipmentId(equipmentId);
        reservation.setQuantity(quantity);
        reservation.setTotalFee(equipment.getFee().multiply(new BigDecimal(quantity)));
        reservation.setStatus("PENDING");
        reservation.setApplicantName(applicantName);
        reservation.setApplicantPhone(applicantPhone);
        reservation.setPurpose(purpose);
        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);
        reservation.setCreateTime(LocalDateTime.now());
        reservation.setUpdateTime(LocalDateTime.now());

        reservationMapper.insert(reservation);
        return reservation;
    }

    @Override
    public List<Reservation> findByUserId(Integer userId) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getUserId, userId)
                .orderByDesc(Reservation::getCreateTime);
        return reservationMapper.selectList(wrapper);
    }

    @Override
    public Reservation findById(Integer reservationId) {
        return reservationMapper.selectById(reservationId);
    }

    @Override
    public List<Reservation> findAllPending() {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getStatus, "PENDING");
        return reservationMapper.selectList(wrapper);
    }

    @Override
    public boolean approveReservation(Integer reservationId, Integer approverId) {
        Reservation existing = reservationMapper.selectById(reservationId);
        if (existing == null || !"PENDING".equals(existing.getStatus())) {
            return false;
        }
        Reservation r = new Reservation();
        r.setId(reservationId);
        r.setStatus("APPROVED");
        r.setApproverId(approverId);
        r.setApproveTime(LocalDateTime.now());
        return reservationMapper.updateById(r) > 0;
    }

    @Override
    public boolean rejectReservation(Integer reservationId, Integer approverId, String reason) {
        if (approverId == null) {
            return false;
        }
        Reservation existing = reservationMapper.selectById(reservationId);
        if (existing == null || !"PENDING".equals(existing.getStatus())) {
            return false;
        }
        Reservation r = new Reservation();
        r.setId(reservationId);
        r.setStatus("REJECTED");
        r.setApproverId(approverId);
        r.setApproveTime(LocalDateTime.now());
        r.setRejectReason(reason);
        return reservationMapper.updateById(r) > 0;
    }

    @Override
    public boolean cancelReservation(Integer reservationId) {
        if (reservationId == null) {
            return false;
        }
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null || !"PENDING".equals(reservation.getStatus())) {
            return false;
        }
        Reservation r = new Reservation();
        r.setId(reservationId);
        r.setStatus("CANCELLED");
        r.setUpdateTime(LocalDateTime.now());
        return reservationMapper.updateById(r) > 0;
    }

    private String generateReservationNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String random = UUID.randomUUID().toString().substring(0,4).toUpperCase();
        return time + random;
    }

    @Override
    public boolean completeReservation(Integer reservationId) {
        if (reservationId == null) {
            throw new RuntimeException("预约ID不能为空");
        }
        // 先查询预约是否存在
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }
        // 只有"已批准"的预约才能完成
        if (!"APPROVED".equals(reservation.getStatus())) {
            throw new RuntimeException("只有已批准的预约才能标记为已完成");
        }
        // 更新状态为已完成
        Reservation update = new Reservation();
        update.setId(reservationId);
        update.setStatus("COMPLETED");
        update.setUpdateTime(LocalDateTime.now());
        int result = reservationMapper.updateById(update);
        return result > 0;
    }
    @Override
    public boolean finalApproved(Integer reservationId, Integer approverId) {
        // 实际业务中，finalApprove 可能和 approve 逻辑一样，但作为单独方法便于区分权限
        Reservation r = new Reservation();
        r.setId(reservationId);
        r.setStatus("APPROVED");
        r.setApproverId(approverId);
        r.setApproveTime(LocalDateTime.now());
        return reservationMapper.updateById(r) > 0;
    }
    @Override
    public List<Reservation> findAllApproved() {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getStatus, "APPROVED")
                .orderByDesc(Reservation::getCreateTime);
        return reservationMapper.selectList(wrapper);
    }
}
