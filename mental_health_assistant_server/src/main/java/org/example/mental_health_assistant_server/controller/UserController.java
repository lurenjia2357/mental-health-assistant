package org.example.mental_health_assistant_server.controller;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.example.mental_health_assistant_server.DTO.command.UserLoginCommandDTO;
import org.example.mental_health_assistant_server.DTO.command.UserRegisterCommandDTO;
import org.example.mental_health_assistant_server.DTO.response.UserResponseDTO;
import org.example.mental_health_assistant_server.common.ReturnResult;
import org.example.mental_health_assistant_server.service.UserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {
    @Resource
    private UserService userService;

    @PostMapping("/login")
    public ReturnResult<UserResponseDTO> login(@Valid @RequestBody UserLoginCommandDTO userLoginCommandDTO) {
        UserResponseDTO userResponseDTO = userService.login(userLoginCommandDTO);

        return ReturnResult.success(userResponseDTO);
    }

    @PostMapping("/register")
    public ReturnResult<UserResponseDTO> register(@Valid @RequestBody UserRegisterCommandDTO userRegisterCommandDTO) {
        UserResponseDTO userResponseDTO = userService.register(userRegisterCommandDTO);

        return ReturnResult.success(userResponseDTO);
    }
}
