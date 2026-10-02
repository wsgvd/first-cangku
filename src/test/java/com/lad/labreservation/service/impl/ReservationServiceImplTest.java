package com.lad.labreservation.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.lad.labreservation.entity.Equipment;
import com.lad.labreservation.entity.Reservation;
import com.lad.labreservation.mapper.EquipmentMapper;
import com.lad.labreservation.mapper.ReservationMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

    @Mock
    private ReservationMapper reservationMapper;

    @Mock
    private EquipmentMapper equipmentMapper;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    @Test
    void createReservationLocksEquipmentBeforeCheckingConflicts() {
        Equipment equipment = equipment(2);
        Reservation existing = new Reservation();
        existing.setQuantity(1);
        when(equipmentMapper.lockById(7)).thenReturn(equipment);
        when(reservationMapper.selectList(any(Wrapper.class))).thenReturn(List.of(existing));

        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        Reservation created = reservationService.createReservation(
                3, 7, 1, "Applicant", "1234567890", "Research",
                startTime, startTime.plusHours(1));

        InOrder order = inOrder(equipmentMapper, reservationMapper);
        order.verify(equipmentMapper).lockById(7);
        order.verify(reservationMapper).selectList(any(Wrapper.class));
        verify(reservationMapper).insert(any(Reservation.class));
        assertEquals("PENDING", created.getStatus());
        assertEquals(new BigDecimal("10.00"), created.getTotalFee());
    }

    @Test
    void createReservationRejectsWhenOverlappingReservationsExhaustQuantity() {
        Reservation existing = new Reservation();
        existing.setQuantity(2);
        when(equipmentMapper.lockById(7)).thenReturn(equipment(2));
        when(reservationMapper.selectList(any(Wrapper.class))).thenReturn(List.of(existing));
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);

        RuntimeException error = assertThrows(RuntimeException.class, () ->
                reservationService.createReservation(
                        3, 7, 1, "Applicant", "1234567890", "Research",
                        startTime, startTime.plusHours(1)));

        assertEquals("该时间段设备可用数量不足", error.getMessage());
        verify(equipmentMapper).lockById(7);
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    private Equipment equipment(int quantity) {
        Equipment equipment = new Equipment();
        equipment.setId(7);
        equipment.setTotalQuantity(quantity);
        equipment.setStatus(1);
        equipment.setFee(new BigDecimal("10.00"));
        return equipment;
    }
}