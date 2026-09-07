package com.lad.labreservation.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lad.labreservation.entity.Equipment;
import com.lad.labreservation.entity.Reservation;
import com.lad.labreservation.mapper.EquipmentMapper;
import com.lad.labreservation.mapper.ReservationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private EquipmentMapper equipmentMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    @GetMapping("/overview")
    public Map<String, Object> overview(@RequestParam(required = false) String from,
                                        @RequestParam(required = false) String to) {
        List<Equipment> equipment = equipmentMapper.selectList(null);
        LambdaQueryWrapper<Reservation> reservationQuery = new LambdaQueryWrapper<>();
        if (from != null && !from.trim().isEmpty()) {
            reservationQuery.ge(Reservation::getCreateTime, LocalDate.parse(from).atStartOfDay());
        }
        if (to != null && !to.trim().isEmpty()) {
            reservationQuery.lt(Reservation::getCreateTime, LocalDate.parse(to).plusDays(1).atStartOfDay());
        }
        List<Reservation> reservations = reservationMapper.selectList(reservationQuery);

        Map<String, Integer> statusCounts = new HashMap<>();
        BigDecimal approvedFee = BigDecimal.ZERO;
        for (Reservation reservation : reservations) {
            statusCounts.merge(reservation.getStatus(), 1, Integer::sum);
            if ("APPROVED".equals(reservation.getStatus()) && reservation.getTotalFee() != null) {
                approvedFee = approvedFee.add(reservation.getTotalFee());
            }
        }

        LambdaQueryWrapper<Equipment> availableQuery = new LambdaQueryWrapper<>();
        availableQuery.eq(Equipment::getStatus, 1);

        Map<String, Object> data = new HashMap<>();
        data.put("equipmentTotal", equipment.size());
        data.put("equipmentAvailable", equipmentMapper.selectCount(availableQuery));
        data.put("reservationTotal", reservations.size());
        data.put("pendingReservations", statusCounts.getOrDefault("PENDING", 0));
        data.put("approvedReservations", statusCounts.getOrDefault("APPROVED", 0));
        data.put("rejectedReservations", statusCounts.getOrDefault("REJECTED", 0));
        data.put("cancelledReservations", statusCounts.getOrDefault("CANCELLED", 0));
        data.put("completedReservations", statusCounts.getOrDefault("COMPLETED", 0));
        data.put("approvedFee", approvedFee);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", data);
        return result;
    }

    @GetMapping(value = "/export", produces = "text/csv;charset=UTF-8")
    public ResponseEntity<String> exportReservations() {
        List<Reservation> reservations = reservationMapper.selectList(null);
        StringBuilder csv = new StringBuilder("预约编号,用户ID,设备ID,数量,费用,状态,开始时间,结束时间\n");
        for (Reservation reservation : reservations) {
            csv.append(csvValue(reservation.getReservationNo())).append(',')
                    .append(csvValue(reservation.getUserId())).append(',')
                    .append(csvValue(reservation.getEquipmentId())).append(',')
                    .append(csvValue(reservation.getQuantity())).append(',')
                    .append(csvValue(reservation.getTotalFee())).append(',')
                    .append(csvValue(reservation.getStatus())).append(',')
                    .append(csvValue(reservation.getStartTime())).append(',')
                    .append(csvValue(reservation.getEndTime())).append('\n');
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reservations.csv")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(csv.toString());
    }

    private String csvValue(Object value) {
        if (value == null) return "";
        String text = String.valueOf(value).replace("\"", "\"\"");
        return "\"" + text + "\"";
    }
}