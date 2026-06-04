package com.pet.module.store.vo;

import com.pet.common.vo.BaseVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "角色响应")
public class RoleVO extends BaseVO {

    @Schema(description = "角色名称")
    private String name;

    @Schema(description = "权限编码列表")
    private List<String> permissions;

    @Schema(description = "状态 1启用 0禁用")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
