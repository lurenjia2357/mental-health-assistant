package org.example.mental_health_assistant_server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.mental_health_assistant_server.entity.User;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
