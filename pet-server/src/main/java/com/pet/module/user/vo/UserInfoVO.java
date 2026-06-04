package com.pet.module.user.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserInfoVO {
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long userId;
    private String username;
    private String nickname;
    private String phone;
    private String avatar;
    private String role;
    private String[] permissions;
}