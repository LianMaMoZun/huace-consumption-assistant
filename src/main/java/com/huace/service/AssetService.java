package com.huace.service;

import com.huace.dto.AssetDTO;
import com.huace.entity.Asset;
import com.huace.repository.AssetRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class AssetService {

    private final AssetRepository assetRepository;

    public AssetService(AssetRepository assetRepository) {
        this.assetRepository = assetRepository;
    }

    // 校验物品购买日期与退役日期
    private void validateDates(LocalDate purchaseDate, LocalDate retirementDate) {

        LocalDate today = LocalDate.now();

        // 1. 判断购买日期是否为空
        if(purchaseDate == null) {throw new IllegalArgumentException("购买日期不可为空");}

        // 2. 判断购买日期是否晚于今天
        if(purchaseDate.isAfter(today)) {throw new IllegalArgumentException("购买日期不可晚于今天");}

        // 3. 如果退役日期不为空
        if(retirementDate != null) {
            // 判断退役日期是否晚于今天
            if(retirementDate.isAfter(today)) {throw new IllegalArgumentException("退役日期不可晚于今天");}
            // 判断退役日期是否早于购买日期
            if(retirementDate.isBefore(purchaseDate)) {throw new IllegalArgumentException("退役日期不可早于购买日期");}
        }
    }

    // 计算物品持有天数
    private long calculateHoldingDays(LocalDate purchaseDate, LocalDate retirementDate) {

        // 1. 声明截止日期变量
        LocalDate endDate;

        // 2. 根据退役日期是否为空，确定截止日期
        if(retirementDate == null) {
            endDate = LocalDate.now();
        }
        else {
            endDate = retirementDate;
        }

        // 3. 计算持有天数并返回
        return ChronoUnit.DAYS.between(purchaseDate, endDate) + 1;
        /* 基本语法：long days = ChronoUnit.DAYS.between(startDate, endDate);
                ChronoUnit :Java 提供的时间单位枚举  DAYS :以天为计算单位  between() :计算两个时间之间相差多少个指定单位
                startDate :起始日期  endDate :结束日期  long :返回值类型*/
    }

    // 计算日均持有成本
    private BigDecimal calculateDailyCost(BigDecimal purchasePrice, long holdingDays) {

        // 计算日均成本，保留两位小数，四舍五入
        return purchasePrice.divide(BigDecimal.valueOf(holdingDays),2, RoundingMode.HALF_UP);
    }

    // 将 Asset 实体对象转换为 AssetDTO
    private AssetDTO convertToDTO(Asset asset) {

        // 获取后续业务计算需要的原始数据
        BigDecimal purchasePrice = asset.getPurchasePrice();
        LocalDate purchaseDate = asset.getPurchaseDate();
        LocalDate retirementDate = asset.getRetirementDate();

        // 1. 校验购买日期与退役日期
        validateDates(purchaseDate, retirementDate);

        // 2. 计算持有天数
        long holdingDays = calculateHoldingDays(purchaseDate, retirementDate);

        // 3. 计算日均持有成本
        BigDecimal dailyCost = calculateDailyCost(purchasePrice, holdingDays);

        // 4. 判断物品是否退役
        boolean retired = retirementDate != null;

        // 5. 封装并返回 AssetDTO
        return new AssetDTO(
                asset.getId(),
                asset.getName(),
                asset.getCategory(),
                purchasePrice,
                purchaseDate,
                asset.getDescription(),
                retirementDate,
                holdingDays,
                dailyCost,
                retired
        );
    }

    // 统一校验物品资产的基本业务数据
    private void validateAsset(Asset asset) {

        // 1. 校验物品对象
        if (asset == null) {
            throw new IllegalArgumentException("物品对象不能为空");
        }

        // 2. 校验物品名称
        String name = asset.getName();

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("物品名称不能为空");
        }

        // 3. 校验购买金额
        BigDecimal purchasePrice = asset.getPurchasePrice();

        if (purchasePrice == null) {
            throw new IllegalArgumentException("购买金额不能为空");
        }

        if (purchasePrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("购买金额必须大于0");
        }

        // 4. 复用日期校验方法
        validateDates(asset.getPurchaseDate(), asset.getRetirementDate());
    }

    // 新增物品资产
    public AssetDTO createAsset(Asset asset) {

        // 1. 校验物品数据
        validateAsset(asset);

        // 2. 禁止用户在新增时指定主键
        if (asset.getId() != null) {
            throw new IllegalArgumentException("新增物品时不能指定主键ID");
        }

        // 3. 保存物品
        Asset savedAsset = assetRepository.save(asset);

        // 4. 转换为 DTO 并返回
        return convertToDTO(savedAsset);
    }

    // 公共辅助方法：根据 ID 获取物品实体
    private Asset findAssetById(Long id) {

        // 1. 校验 ID 不能为空且必须大于0
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("物品ID不能为空且必须大于0");
        }

        // 2. 查询物品，不存在则抛出异常
        Asset asset = assetRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("物品不存在"));

        // 3. 返回 Asset 实体对象
        return asset;
    }

    // 根据 ID 查询单个物品
    public AssetDTO getAssetById(Long id) {

        // 1. 调用 findAssetById() 获取实体对象
        Asset asset = findAssetById(id);

        // 2. 转换为 DTO 并返回
        return convertToDTO(asset);
    }

    // 修改物品资产
    public AssetDTO updateAsset(Long id, Asset asset) {

        // 1. 校验用户提交的物品数据
        validateAsset(asset);

        // 2. 查询并接收数据库中的原有物品
        Asset existingAsset = findAssetById(id);

        // 3. 修改原有物品的成员变量
        // 修改名称
        existingAsset.setName(asset.getName());
        // 修改类别
        existingAsset.setCategory(asset.getCategory());
        // 修改购买金额
        existingAsset.setPurchasePrice(asset.getPurchasePrice());
        // 修改购买日期
        existingAsset.setPurchaseDate(asset.getPurchaseDate());
        // 修改备注
        existingAsset.setDescription(asset.getDescription());
        // 修改退役日期
        existingAsset.setRetirementDate(asset.getRetirementDate());

        return convertToDTO(assetRepository.save(existingAsset));
    }

    // 根据 ID 删除物品资产
    public void deleteAsset(Long id) {

        // 1. 调用 findAssetById()
        // 完成 ID 校验、存在性校验，并接收实体对象
        Asset existingAsset = findAssetById(id);

        // 2. 调用 Repository 的 delete() 方法
        // 删除查询得到的实体对象
        assetRepository.delete(existingAsset);
    }

    // 公共方法：校验分页参数并创建分页查询条件
    private Pageable createPageable(int page, int size) {

        // 1. 校验页码，不能小于0
        if(page < 0) {throw new IllegalArgumentException("页码必须大于等于0");}

        // 2. 校验每页数量，必须在1～100之间
        if(size < 1 || size > 100) {throw new IllegalArgumentException("每页数量必须在1-100之间");}

        // 3. 创建并返回 Pageable 对象
        // 按照 purchaseDate 降序排序
         return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "purchaseDate"));
    }

    // 分页查询全部物品资产
    public Page<AssetDTO> getAssetsByPage(int page, int size) {

        // 1. 调用 createPageable() 获取分页条件
        Pageable pageable = createPageable(page, size);

        // 2. 调用 Repository 查询全部物品
        Page<Asset> assetPage = assetRepository.findAll(pageable);

        // 3. 使用 Page.map() 转换 DTO 并返回
        return assetPage.map(asset -> convertToDTO(asset));
    }

    // 按物品类别分页查询
    public Page<AssetDTO> getAssetsByCategory(String category, int page, int size) {

        // 1. 校验类别不能为 null 或空白字符串
        if (category == null || category.isBlank()) {throw new IllegalArgumentException("物品分类不能为空");}

        // 2. 调用 createPageable() 创建分页条件
        Pageable pageable = createPageable(page, size);

        // 3. 调用 Repository 的 findByCategory()
        // 接收返回的 Page<Asset> 对象
        Page<Asset> assetPage = assetRepository.findByCategory(category, pageable);

        // 4. 使用 Page.map() 转换为 DTO 并返回
        return assetPage.map(asset -> convertToDTO(asset));
    }

    // 按物品退役状态分页查询
    public Page<AssetDTO> getAssetsByRetired(boolean retired, int page, int size) {

        // 1. 调用 createPageable() 创建分页条件
        Pageable pageable = createPageable(page, size);

        // 2. 声明 Page<Asset> 类型的变量 assetPage
        // 暂时不赋值
        Page<Asset> assetPage;

        // 3. 使用 if-else 判断 retired
        // 如果为 true，查询已经退役的物品
        // 如果为 false，查询尚未退役的物品
        // 将查询结果赋值给 assetPage
        if (retired) {
            assetPage = assetRepository.findByRetirementDateIsNotNull(pageable);
        }
        else {
            assetPage = assetRepository.findByRetirementDateIsNull(pageable);
        }
        // 4. 使用 Page.map() 转换为 DTO 并返回
        return assetPage.map(asset -> convertToDTO(asset));
    }

    // 标记物品退役
    public AssetDTO retireAsset(Long id, LocalDate retirementDate) {

        // 1. 查询原有物品
        Asset existingAsset = findAssetById(id);

        // 2. 判断物品是否已经退役
        if (existingAsset.getRetirementDate() != null) {
            throw new IllegalArgumentException("该物品已经退役");
        }

        // 3. 校验用户提交的退役日期
        if (retirementDate == null) {
            throw new IllegalArgumentException("退役日期不能为空");
        }

        // 4. 校验日期合法性
        validateDates(existingAsset.getPurchaseDate(), retirementDate);

        // 5. 设置退役日期
        existingAsset.setRetirementDate(retirementDate);

        // 6. 保存并转换为 DTO
        return convertToDTO(assetRepository.save(existingAsset));
    }

    // 解除物品退役状态
    public AssetDTO restoreAsset(Long id) {

        // 1. 查询数据库中的原有物品
        // 复用 findAssetById()
        Asset existingAsset = findAssetById(id);

        // 2. 判断物品是否已经退役
        // 如果原有物品的退役日期为空，则抛出异常
        if(existingAsset.getRetirementDate() == null) {throw new IllegalArgumentException("该物品仍在使用");}

        // 3. 使用 Setter 将退役日期设置为 null
        existingAsset.setRetirementDate(null);

        // 4. 保存修改后的实体，转换为 DTO 并返回
        return convertToDTO(assetRepository.save(existingAsset));
    }


}