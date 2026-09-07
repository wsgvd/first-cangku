package com.lad.labreservation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lad.labreservation.entity.CommentVote;
import com.lad.labreservation.entity.EquipmentComment;
import com.lad.labreservation.mapper.CommentVoteMapper;
import com.lad.labreservation.mapper.EquipmentCommentMapper;
import com.lad.labreservation.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {
    @Autowired
    private EquipmentCommentMapper commentMapper;
    @Autowired
    private CommentVoteMapper voteMapper;

    @Override
    public List<EquipmentComment> findByEquipment(Integer equipmentId) {
        LambdaQueryWrapper<EquipmentComment> query = new LambdaQueryWrapper<>();
        query.eq(EquipmentComment::getEquipmentId, equipmentId)
                .orderByAsc(EquipmentComment::getCreateTime);
        return commentMapper.selectList(query);
    }

    @Override
    public EquipmentComment add(Integer equipmentId, Integer userId, Integer parentId, String content) {
        if (equipmentId == null || userId == null || content == null || content.trim().isEmpty()) {
            throw new RuntimeException("评论内容不能为空");
        }
        if (content.length() > 1000) throw new RuntimeException("评论不能超过1000个字符");
        EquipmentComment comment = new EquipmentComment();
        comment.setEquipmentId(equipmentId);
        comment.setUserId(userId);
        comment.setParentId(parentId);
        comment.setContent(content.trim());
        comment.setLikeCount(0);
        comment.setDislikeCount(0);
        comment.setCreateTime(LocalDateTime.now());
        commentMapper.insert(comment);
        return comment;
    }

    @Override
    @Transactional
    public boolean vote(Integer commentId, Integer userId, String voteType) {
        if (!"LIKE".equals(voteType) && !"DISLIKE".equals(voteType)) {
            throw new RuntimeException("无效的互动类型");
        }
        EquipmentComment comment = commentMapper.selectById(commentId);
        if (comment == null || userId == null) return false;
        LambdaQueryWrapper<CommentVote> query = new LambdaQueryWrapper<>();
        query.eq(CommentVote::getCommentId, commentId).eq(CommentVote::getUserId, userId);
        CommentVote existing = voteMapper.selectOne(query);
        if (existing != null) {
            if (voteType.equals(existing.getVoteType())) return true;
            String previousVoteType = existing.getVoteType();
            existing.setVoteType(voteType);
            voteMapper.updateById(existing);
            adjustCount(comment, previousVoteType, -1);
        } else {
            CommentVote vote = new CommentVote();
            vote.setCommentId(commentId);
            vote.setUserId(userId);
            vote.setVoteType(voteType);
            vote.setCreateTime(LocalDateTime.now());
            voteMapper.insert(vote);
        }
        adjustCount(comment, voteType, 1);
        return commentMapper.updateById(comment) > 0;
    }

    private void adjustCount(EquipmentComment comment, String voteType, int delta) {
        if ("LIKE".equals(voteType)) {
            int count = comment.getLikeCount() == null ? 0 : comment.getLikeCount();
            comment.setLikeCount(Math.max(0, count + delta));
        }
        if ("DISLIKE".equals(voteType)) {
            int count = comment.getDislikeCount() == null ? 0 : comment.getDislikeCount();
            comment.setDislikeCount(Math.max(0, count + delta));
        }
    }
}