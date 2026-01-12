package com.cg.domain.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * ClassNome: UpdateUserDto
 * Description:
 *
 * @Author zeng
 * @Create 2025/11/30 30
 */
@Data
public class UpdateUserDto {
    @ApiModelProperty(value = "用户唯一id")
    private Long userId;

    @ApiModelProperty(value = "用户名/登录账号")
    private String username;

    @ApiModelProperty(value = "原密码")
    private String oldPassword;

    @ApiModelProperty(value = "新密码")
    private String newPassword;

    @ApiModelProperty(value = "手机号")
    private String phone;

    @ApiModelProperty(value = "邮箱")
    private String email;

    @ApiModelProperty(value = "头像地址")
    private String avatarUrl;

}
