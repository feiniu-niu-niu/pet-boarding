package com.cg.controller;

import com.cg.utils.R;
import com.cg.utils.UploadAvatarUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 * 
 * @author zeng
 * @since 2025-11-30
 */
@RestController
@RequestMapping("/upload")
@Api(value = "FileUploadController", tags = "File Upload Management")
public class FileUploadController {

    @ApiOperation(value = "上传用户头像")
    @PostMapping("/user/avatar")
    public R uploadUserAvatar(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return R.Failed("文件不能为空");
            }
            String filePath = UploadAvatarUtils.uploadUserAvatar(file);
            return R.Success("上传成功", filePath);
        } catch (IllegalArgumentException e) {
            return R.Failed(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return R.Failed("上传失败: " + e.getMessage());
        }
    }

    @ApiOperation(value = "上传宠物头像")
    @PostMapping("/pet/avatar")
    public R uploadPetAvatar(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return R.Failed("文件不能为空");
            }
            String filePath = UploadAvatarUtils.uploadPetAvatar(file);
            return R.Success("上传成功", filePath);
        } catch (IllegalArgumentException e) {
            return R.Failed(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return R.Failed("上传失败: " + e.getMessage());
        }
    }
}


