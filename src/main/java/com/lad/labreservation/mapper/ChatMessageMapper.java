package com.lad.labreservation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lad.labreservation.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
}