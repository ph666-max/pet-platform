package com.pet.module.user.service;

import com.pet.module.user.dto.AuthDTO;
import com.pet.module.user.dto.RegisterDTO;
import com.pet.module.user.vo.AuthVO;

public interface AuthService {

    /**
     * 用户注册
     */
    AuthVO register(RegisterDTO dto);

    /**
     * 用户登录
     */
    AuthVO login(AuthDTO dto);
}
