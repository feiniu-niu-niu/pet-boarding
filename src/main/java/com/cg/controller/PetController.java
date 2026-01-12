package com.cg.controller;


import com.cg.entity.Pet;
import com.cg.service.IPetService;
import com.cg.utils.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author zeng
 * @since 2025-11-24
 */
@RestController
@RequestMapping("/pet")
@Api(value = "PetController",tags = "Pet Management")
public class PetController {
    @Autowired
    private IPetService petService;
    @ApiOperation(value = "新增/修改宠物")
    @PostMapping("/savePet")
    public R savePet(@RequestBody Pet pet) {
        return petService.savePet(pet);
    }

    @ApiOperation(value = "删除宠物")
    @DeleteMapping("/deletePet")
    public R deletePet(@RequestParam Long petId) {
        return petService.deletePet(petId);
    }
}
