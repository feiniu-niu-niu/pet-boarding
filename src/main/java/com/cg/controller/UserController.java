package com.cg.controller;


import com.cg.domain.dto.UpdateUserDto;
import com.cg.service.IUserService;
import com.cg.utils.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.cg.entity.User;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author zeng
 * @since 2025-11-24
 */
@RestController
@RequestMapping("/user")
@Api(value = "UserController",tags = "User Management")
public class UserController {

    @Autowired
    private IUserService userService;

    @ApiOperation(value = "登录")
    @PostMapping("/login")
    public R login(@RequestParam String username, @RequestParam String password) {
        return userService.login(username, password);
    }

    @ApiOperation(value = "注册")
    @PostMapping("/register")
    public R register(@RequestBody User user) {
        return userService.register(user);
    }

    @ApiOperation(value = "获取用户详情")
    @PostMapping("/getUserDetail/{userId}")
    public R getUserDetail(@PathVariable Long userId) {
        return userService.getUserDetail(userId);
    }

    @ApiOperation(value = "修改用户")
    @PostMapping("/updateUser")
    public R updateUser(@RequestBody UpdateUserDto updateUserDto) {
        return userService.updateUser(updateUserDto);
    }

    @ApiOperation(value = "关联门店")
    @PostMapping("/associateStore")
    public R associateStore(@RequestParam Long userId,@RequestParam Long storeId){
        return userService.associateStore(userId,storeId);
    }
}
