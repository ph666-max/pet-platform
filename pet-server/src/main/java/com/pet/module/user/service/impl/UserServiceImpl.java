package com.pet.module.user.service.impl;

import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.module.user.entity.User;
import com.pet.module.user.mapper.UserMapper;
import com.pet.module.user.service.UserService;
import com.pet.module.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    public UserVO getCurrentUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getIsDeleted() == 1) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    @Override
    public void updateCurrentUser(Long userId, UserVO vo) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getIsDeleted() == 1) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        if (vo.getNickname() != null) user.setNickname(vo.getNickname());
        if (vo.getAvatar() != null) user.setAvatar(vo.getAvatar());
        if (vo.getPhone() != null) user.setPhone(vo.getPhone());
        if (vo.getGender() != null) user.setGender(vo.getGender());
        userMapper.updateById(user);
    }
}
