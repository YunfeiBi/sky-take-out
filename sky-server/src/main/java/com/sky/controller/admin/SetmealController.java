package com.sky.controller.admin;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.SetmealService;
import com.sky.vo.SetmealVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 套餐管理
 */
@Api(tags = "套餐管理")
@RestController
@RequestMapping("/admin/setmeal")
@Slf4j
public class SetmealController {
    @Autowired
    private SetmealService setmealService;

    /**
     * 新增套餐以及套餐菜品关系
     * @param setmealDTO
     * @return
     */
    @PostMapping
    @ApiOperation("新增套餐以及套餐菜品关系")
    @CacheEvict(cacheNames = "setmealCache",key = "#setmealDTO.categoryId") //清理缓存
    public Result save(@RequestBody SetmealDTO setmealDTO){
        log.info("新增套餐以及套餐菜品关系:{}",setmealDTO);
        setmealService.save(setmealDTO);
        return Result.success();
    }

    /**
     * 套餐分页查询
     * @param setmealPageQueryDTO
     * @return
     */
    @GetMapping("/page")
    @ApiOperation("套餐分页查询")
    public Result<PageResult> page(SetmealPageQueryDTO setmealPageQueryDTO){
        log.info("套餐分页查询; {}", setmealPageQueryDTO);
        PageResult pages = setmealService.pageQuery(setmealPageQueryDTO);
        return  Result.success(pages);
    }

    /**
     * 批量删除套餐
     * @param ids
     * @return
     */
    @DeleteMapping
    @ApiOperation("批量删除套餐")
    @CacheEvict(cacheNames = "setmealCache",allEntries = true) //清理setmealCache下的所有缓存数据
    public Result deleteBatch(@RequestParam List<Long> ids){
        log.info("批量删除套餐; {}", ids);
        setmealService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 起售或停售套餐
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    @ApiOperation("起售或停售套餐")
    @CacheEvict(cacheNames = "setmealCache",allEntries = true) //清理setmealCache下的所有缓存数据
    public Result startOrStop(@PathVariable Integer status,Long id){
        log.info("起售或停售套餐: {},{}",status,id);
        setmealService.startOrStop(status,id);
        return Result.success();
    }

    /**
     * 修改套餐信息
     * @param setmealDTO
     * @return
     */
    @PutMapping
    @ApiOperation("修改套餐信息")
    @CacheEvict(cacheNames = "setmealCache",allEntries = true) //清理setmealCache下的所有缓存数据
    public Result update(@RequestBody SetmealDTO setmealDTO){
        log.info("修改套餐信息: {}",setmealDTO);
        setmealService.update(setmealDTO);
        return Result.success();
    }

    /**
     * id查询套餐
     * @param id
     * @return
     */
    @GetMapping("{id}")
    @ApiOperation("id查询套餐")
    public Result<SetmealVO> getById(@PathVariable Long id){
        log.info("id查询套餐: {}",id);
        SetmealVO setmealVO = setmealService.getById(id);
        return Result.success(setmealVO);
    }
}
