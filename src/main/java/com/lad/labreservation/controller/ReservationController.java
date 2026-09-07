package com.lad.labreservation.controller;

import com.lad.labreservation.entity.Reservation;
import com.lad.labreservation.service.ReservationService;
import com.lad.labreservation.service.OperationLogService;
import com.lad.labreservation.service.NotificationService;
import com.lad.labreservation.service.UserService;
import com.lad.labreservation.entity.User;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservation")
@CrossOrigin
public class ReservationController {

    @Autowired
    private ReservationService reservationService;
    @Autowired
    private OperationLogService operationLogService;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private UserService userService;

    @PostMapping("/create")
    public Map<String, Object> create(@RequestBody Reservation reservation) {
        Map<String, Object> result = new HashMap<>();
        try {
            Reservation r = reservationService.createReservation(
                    currentUserId(),
                    reservation.getEquipmentId(),
                    reservation.getQuantity(),
                    reservation.getApplicantName(),
                    reservation.getApplicantPhone(),
                    reservation.getPurpose(),
                    reservation.getStartTime(),
                    reservation.getEndTime()
            );
            result.put("success", true);
            result.put("data", r);
            operationLogService.record(currentUsername(), "RESERVATION_CREATE", "RESERVATION", r.getId(), r.getReservationNo());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/user/{userId}")
    public Map<String, Object> listByUser(@PathVariable Integer userId) {
        Map<String, Object> result = new HashMap<>();
        if (!isAdmin() && !currentUserId().equals(userId)) {
            result.put("success", false);
            result.put("message", "无权查看其他用户的预约");
            return result;
        }
        List<Reservation> list = reservationService.findByUserId(userId);
        result.put("success", true);
        result.put("data", list);
        return result;
    }

    @GetMapping("/pending")
    public Map<String, Object> listPending() {
        Map<String, Object> result = new HashMap<>();
        List<Reservation> list = reservationService.findAllPending();
        result.put("success", true);
        result.put("data", list);
        return result;
    }

    @PutMapping("/approve/{id}")
    public Map<String, Object> approve(@PathVariable Integer id, @RequestParam Integer approverId) {
        Map<String, Object> result = new HashMap<>();
        boolean success = reservationService.approveReservation(id, approverId);
        if (success) {
            operationLogService.record(currentUsername(), "RESERVATION_APPROVE", "RESERVATION", id, "通过预约");
            Reservation reservation = reservationService.findById(id);
            if (reservation != null) notificationService.send(reservation.getUserId(), "预约已通过", "你的预约申请已通过审批。");
        }
        result.put("success", success);
        return result;
    }

    @PutMapping("/reject/{id}")
    public Map<String, Object> reject(@PathVariable Integer id,
                                      @RequestParam Integer approverId,
                                      @RequestParam String reason) {
        Map<String, Object> result = new HashMap<>();
        boolean success = reservationService.rejectReservation(id, approverId, reason);
        if (success) {
            operationLogService.record(currentUsername(), "RESERVATION_REJECT", "RESERVATION", id, reason);
            Reservation reservation = reservationService.findById(id);
            if (reservation != null) notificationService.send(reservation.getUserId(), "预约未通过", "你的预约申请未通过审批：" + reason);
        }
        result.put("success", success);
        return result;
    }

    @PutMapping("/cancel/{id}")
    public Map<String, Object> cancel(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        boolean success = reservationService.cancelReservation(id);
        if (success) {
            operationLogService.record(currentUsername(), "RESERVATION_CANCEL", "RESERVATION", id, "取消预约");
            Reservation reservation = reservationService.findById(id);
            if (reservation != null) notificationService.send(reservation.getUserId(), "预约已取消", "你的预约申请已取消。");
        }
        result.put("success", success);
        return result;
    }

    @PutMapping("/complete/{id}")
    public Map<String, Object> complete(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        boolean success = reservationService.completeReservation(id);
        if (success) operationLogService.record(currentUsername(), "RESERVATION_COMPLETE", "RESERVATION", id, "完成预约");
        result.put("success", success);
        return result;
    }

    private String currentUsername() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return principal == null ? "unknown" : principal.toString();
    }

    private Integer currentUserId() {
        User user = userService.findByUsername(currentUsername());
        if (user == null) throw new RuntimeException("登录用户不存在");
        return user.getId();
    }

    private boolean isAdmin() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
