package com.lad.labreservation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lad.labreservation.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
