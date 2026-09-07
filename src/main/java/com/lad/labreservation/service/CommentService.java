package com.lad.labreservation.service;

import com.lad.labreservation.entity.EquipmentComment;

import java.util.List;

public interface CommentService {
    List<EquipmentComment> findByEquipment(Integer equipmentId);
    EquipmentComment add(Integer equipmentId, Integer userId, Integer parentId, String content);
    boolean vote(Integer commentId, Integer userId, String voteType);
}