package org.example.mental_health_assistant_server.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.example.mental_health_assistant_server.DTO.command.UserLoginCommandDTO;
import org.example.mental_health_assistant_server.DTO.command.UserRegisterCommandDTO;
import org.example.mental_health_assistant_server.DTO.response.UserResponseDTO;
import org.example.mental_health_assistant_server.common.StatusCode;
import org.example.mental_health_assistant_server.convert.UserConvert;
import org.example.mental_health_assistant_server.entity.User;
import org.example.mental_health_assistant_server.enums.UserType;
import org.example.mental_health_assistant_server.exception.BusinessException;
import org.example.mental_health_assistant_server.mapper.UserMapper;
import org.example.mental_health_assistant_server.util.JwtTokenUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Resource
    private UserMapper userMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    public UserResponseDTO login(UserLoginCommandDTO userLoginCommandDTO) {
        String account = userLoginCommandDTO.getUsername();

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>();
        queryWrapper
                .eq(User::getUsername, account)
                .or()
                .eq(User::getEmail, account);

        User user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            throw new BusinessException(StatusCode.ACCOUNT_NOT_EXIST);
        }

        if (!passwordEncoder.matches(userLoginCommandDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误！");
        }

        if (user.getUserType() != null && user.getStatus() == 0) {
            throw new BusinessException("账户已被禁用，请联系管理员处理！");
        }

        String token = JwtTokenUtil.generateToken(user.getId(), user.getUsername(), user.getUserType());
        UserResponseDTO.UserInfo userInfo = UserConvert.entityToUserInfo(user);
        UserResponseDTO userResponseDTO = UserConvert.userInfoToUserResponseDTO(token, userInfo);

        return userResponseDTO;
    }

    public UserResponseDTO register(UserRegisterCommandDTO userRegisterCommandDTO) {
        if (!userRegisterCommandDTO.getPassword().equals(userRegisterCommandDTO.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致！");
        }

        LambdaQueryWrapper<User> usernameQuery = new LambdaQueryWrapper<User>();
        usernameQuery.eq(User::getUsername, userRegisterCommandDTO.getUsername());

        if (userMapper.selectOne(usernameQuery) != null) {
            throw new BusinessException("用户名已存在！");
        }

        LambdaQueryWrapper<User> emailQuery = new LambdaQueryWrapper<User>();
        emailQuery.eq(User::getEmail, userRegisterCommandDTO.getEmail());

        if (userMapper.selectOne(emailQuery) != null) {
            throw new BusinessException("邮箱已存在！");
        }

        if (!UserType.checkUserType(userRegisterCommandDTO.getUserType())) {
            throw new BusinessException("无效的用户类型！");
        }

        User user = UserConvert.userRegisterCommandDTOToEntity(userRegisterCommandDTO);
        user.setPassword(passwordEncoder.encode(userRegisterCommandDTO.getPassword()));
        userMapper.insert(user);
        UserResponseDTO.UserInfo userInfo = UserConvert.entityToUserInfo(user);
        String token = JwtTokenUtil.generateToken(user.getId(), user.getUsername(), user.getUserType());
        UserResponseDTO userResponseDTO = UserConvert.userInfoToUserResponseDTO(token ,userInfo);

        return userResponseDTO;
    }
}
