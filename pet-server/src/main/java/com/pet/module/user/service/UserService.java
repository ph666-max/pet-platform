package com.pet.module.user.service;

import com.pet.module.user.vo.UserVO;

public interface UserService {

    /**
     * 获取当前用户信息
     */
    UserVO getCurrentUser(Long userId);

    /**
     * 更新个人信息
     */
    void updateCurrentUser(Long userId, UserVO vo);
}
