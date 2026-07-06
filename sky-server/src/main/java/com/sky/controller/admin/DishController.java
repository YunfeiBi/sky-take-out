package com.sky.controller.admin;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * 菜品相关接口
 */
@RestController
@RequestMapping("/admin/dish")
@Api(tags = "菜品相关接口")
@Slf4j
public class DishController {
    //替换Autowired注入
    private final DishService dishService;           // ★ final，不可变
    private final RedisTemplate redisTemplate;

    // ★ 构造器：Spring 自动调用，注入参数
    public DishController(DishService dishService, RedisTemplate redisTemplate) {
        this.dishService = dishService;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 新增菜品
     * @param dishDTO
     * @return
     */
    @PostMapping
    @ApiOperation("新增菜品")
    public Result save(@RequestBody DishDTO dishDTO) {
        log.info("新增菜品: {}", dishDTO);
        dishService.saveWithFlavor(dishDTO);
        //清理缓存数据
        cleanCache("dish_" + dishDTO.getId());
        return Result.success();
    }

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    @GetMapping("/page")
    @ApiOperation("菜品分页查询")
    public Result<PageResult> page(DishPageQueryDTO dishPageQueryDTO){
        log.info("菜品分页查询; {}", dishPageQueryDTO);

        PageResult pageResult = dishService.pageQuery(dishPageQueryDTO);

        return  Result.success(pageResult);
    }

    /**
     * 菜品批量删除
     * @param ids
     * @return
     */
    @DeleteMapping
    @ApiOperation("菜品批量删除")
    public Result delete(@RequestParam List<Long> ids) {
        log.info("菜品批量删除: {}",ids);
        dishService.deleteBatch(ids);
        //清理所有菜品缓存数据
        cleanCache("dish_*");
        return Result.success();
    }

    /**
     * 根据Id查询菜品
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @ApiOperation("根据Id查询菜品")
    public Result<DishVO> getById(@PathVariable Long id) {
        log.info("根据Id查询菜品: {}",id);
        DishVO dishVO = dishService.getByIdWithFlavor(id);
        return Result.success(dishVO);
    }

    /**
     * 修改菜品信息
     * @param dishDTO
     * @return
     */
    @PutMapping
    @ApiOperation("修改菜品信息")
    public Result update(@RequestBody DishDTO dishDTO) {
        log.info("修改菜品信息: {}",dishDTO);
        dishService.updateWithFlavor(dishDTO);
        //清理所有菜品缓存数据
        cleanCache("dish_*");
        return Result.success();
    }

    /**
     * 起售或停售菜品
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    @ApiOperation("起售或停售菜品")
    public Result startOrStop(@PathVariable Integer status,Long id){
        log.info("起售或停售菜品: {},{}",status,id);
        dishService.startOrStop(status,id);
        //清理所有菜品缓存数据
        cleanCache("dish_*");
        return Result.success();
    }

    /**
     * 根据分类id查菜品
     * @param categoryId
     * @param name
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查菜品")
    public Result<List<Dish>> getByCategoryId(Long categoryId,String name){
        log.info("根据分类id或name查菜品:{},{}",categoryId,name);
        List<Dish> dishs = dishService.list(categoryId,name);
        return Result.success(dishs);
    }

    private void cleanCache(String pattern){
        //清理所有菜品缓存数据
        Set keys = redisTemplate.keys(pattern);
        redisTemplate.delete(keys);
    }
}
