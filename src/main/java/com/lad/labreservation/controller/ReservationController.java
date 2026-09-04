package com.lad.labreservation.controller;

import com.lad.labreservation.entity.Reservation;
import com.lad.labreservation.service.ReservationService;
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

    @PostMapping("/create")
    public Map<String, Object> create(@RequestBody Reservation reservation) {
        Map<String, Object> result = new HashMap<>();
        try {
            Reservation r = reservationService.createReservation(
                    reservation.getUserId(),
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
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/user/{userId}")
    public Map<String, Object> listByUser(@PathVariable Integer userId) {
        Map<String, Object> result = new HashMap<>();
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
        result.put("success", success);
        return result;
    }

    @PutMapping("/reject/{id}")
    public Map<String, Object> reject(@PathVariable Integer id, @RequestParam String reason) {
        Map<String, Object> result = new HashMap<>();
        boolean success = reservationService.rejectReservation(id, reason);
        result.put("success", success);
        return result;
    }

    @PutMapping("/cancel/{id}")
    public Map<String, Object> cancel(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        boolean success = reservationService.cancelReservation(id);
        result.put("success", success);
        return result;
    }
}
