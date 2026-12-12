package com.huace.controller;

import com.huace.common.ApiResponse;
import com.huace.dto.AssetDTO;
import com.huace.entity.Asset;
import com.huace.service.AssetService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    // 声明 Service 层依赖
    private final AssetService assetService;

    // 构造器注入
    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    // 新增物品资产
    @PostMapping
    public ResponseEntity<ApiResponse<AssetDTO>> createAsset(
            @Valid @RequestBody Asset asset) {

        // 1. 调用 Service 的 createAsset() 方法
        // 使用 AssetDTO 类型接收返回值
        AssetDTO createdAsset = assetService.createAsset(asset);

        // 2. 使用 ResponseEntity 返回 HTTP 响应
        return ResponseEntity.ok(ApiResponse.success(createdAsset));
    }

    //查询单个物品
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AssetDTO>> getAssetById(@PathVariable Long id) {

        // 1. 调用 Service 的 getAssetById() 方法
        AssetDTO getAsset = assetService.getAssetById(id);

        // 2. 封装并返回响应
        return ResponseEntity.ok(ApiResponse.success(getAsset));
    }

    //修改物品
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AssetDTO>> updateAsset(@PathVariable Long id, @Valid @RequestBody Asset asset) {

        // 1. 调用 Service 的 updateAsset() 方法
        // 注意需要传入两个参数
        AssetDTO updateAsset = assetService.updateAsset(id, asset);

        // 2. 封装并返回响应
        return ResponseEntity.ok(ApiResponse.success(updateAsset));
    }

    //删除物品
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAsset(@PathVariable Long id) {

        // 1. 调用 Service 的 deleteAsset() 方法
        assetService.deleteAsset(id);

        // 2. 封装成功响应
        // 删除操作没有业务返回数据，参考之前的消费记录删除接口
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // 分页查询全部物品资产
    @GetMapping
    public ResponseEntity<ApiResponse<Page<AssetDTO>>> getAssetsByPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        // 1. 调用 Service 的 getAssetsByPage()
        // 使用 Page<AssetDTO> 类型接收返回值
        Page<AssetDTO> assetDTOPage = assetService.getAssetsByPage(page, size);

        // 2. 封装并返回 HTTP 响应
        return ResponseEntity.ok(ApiResponse.success(assetDTOPage));
    }

    // 按物品类别分页查询
    @GetMapping("/category")
    public ResponseEntity<ApiResponse<Page<AssetDTO>>> getAssetsByCategory(
            @RequestParam String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        // 1. 调用 Service 的 getAssetsByCategory()
        // 注意三个参数的顺序
        Page<AssetDTO> assetDTOPage = assetService.getAssetsByCategory(category, page, size);

        // 2. 封装并返回 HTTP 响应
        return ResponseEntity.ok(ApiResponse.success(assetDTOPage));
    }

    // 按物品退役状态分页查询
    @GetMapping("/retired")
    public ResponseEntity<ApiResponse<Page<AssetDTO>>> getAssetsByRetired(
            @RequestParam boolean retired,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        // 1. 调用 Service 的 getAssetsByRetired()
        // 注意三个参数的顺序
        Page<AssetDTO> assetDTOPage = assetService.getAssetsByRetired(retired, page, size);

        // 2. 封装并返回 HTTP 响应
        return ResponseEntity.ok(ApiResponse.success(assetDTOPage));
    }

    // 标记物品退役
    @PatchMapping("/{id}/retire")
    public ResponseEntity<ApiResponse<AssetDTO>> retireAsset(
            @PathVariable Long id,  // @PathVariable :Spring MVC 中用于获取 URL 路径中的变量(路径占位符取值)，并将其绑定到 Controller 方法参数
            @RequestParam  // @RequestParam :Spring MVC 中用于获取 HTTP 请求参数(问号后面的键值对取值)，并将其绑定到 Controller 方法参数
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            /* HTTP 请求中的日期参数本质上是字符串：2026-12-12,但是 Service 需要的是 LocalDate 对象.
            因此，可以使用 @DateTimeFormat 明确指定日期格式，让 Spring MVC 在参数绑定时完成类型转换。
            iso :指定 ISO 标准格式  DateTimeFormat.ISO.DATE :ISO 日期格式，通常为 yyyy-MM-dd   LocalDate :接收转换后的日期对象*/
            LocalDate retirementDate) {

        // 1. 调用 Service 的 retireAsset() 方法
        // 注意传入 ID 和退役日期两个参数
        AssetDTO assetDTO = assetService.retireAsset(id, retirementDate);

        // 2. 封装并返回 HTTP 响应
        return  ResponseEntity.ok(ApiResponse.success(assetDTO));
    }

    // 解除物品退役状态
    @PatchMapping("/{id}/restore")
    public ResponseEntity<ApiResponse<AssetDTO>> restoreAsset(
            @PathVariable Long id) {

        // 1. 调用 Service 的 restoreAsset() 方法
        AssetDTO assetDTO = assetService.restoreAsset(id);

        // 2. 封装并返回 HTTP 响应
        return  ResponseEntity.ok(ApiResponse.success(assetDTO));
    }


}