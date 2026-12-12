package com.huace.service;

import com.huace.dto.AssetDTO;
import com.huace.entity.Asset;
import com.huace.repository.AssetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssetServiceTest {

    @Mock
    private AssetRepository assetRepository;

    @InjectMocks
    private AssetService assetService;

    private final LocalDate today = LocalDate.now();

    // ==================== 公共辅助方法 ====================

    // 创建测试物品
    private Asset createTestAsset() {
        Asset asset = new Asset();
        asset.setName("测试手机");
        asset.setCategory("数码产品");
        asset.setPurchasePrice(new BigDecimal("3600.00"));
        asset.setPurchaseDate(today.minusDays(11));
        asset.setDescription("测试备注");
        return asset;
    }

    // 模拟数据库中已经存在的物品
    private Asset mockExistingAsset() {
        Asset asset = createTestAsset();

        ReflectionTestUtils.setField(asset, "id", 1L);

        when(assetRepository.findById(1L))
                .thenReturn(Optional.of(asset));

        return asset;
    }

    // 模拟保存操作，返回传入的实体
    private void mockSave() {
        when(assetRepository.save(any(Asset.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    // 创建预期的分页条件
    private Pageable createTestPageable() {
        return PageRequest.of(0, 10,
                Sort.by(Sort.Direction.DESC, "purchaseDate"));
    }

    // ==================== 一、新增与成本计算 ====================

    // 1. 正常新增物品
    @Test
    void testCreateAssetSuccess() {

        Asset asset = createTestAsset();

        // 模拟数据库自动生成主键
        when(assetRepository.save(asset)).thenAnswer(invocation -> {
            Asset savedAsset = invocation.getArgument(0);
            ReflectionTestUtils.setField(savedAsset, "id", 1L);
            return savedAsset;
        });

        AssetDTO result = assetService.createAsset(asset);

        assertEquals(1L, result.getId());
        assertEquals("测试手机", result.getName());
        assertEquals(12L, result.getHoldingDays());
        assertEquals(new BigDecimal("300.00"), result.getDailyCost());
        assertFalse(result.isRetired());

        verify(assetRepository).save(asset);
    }

    // 2. 购买当天，持有天数为1
    @Test
    void testCreateAssetPurchasedToday() {

        Asset asset = createTestAsset();
        asset.setPurchaseDate(today);

        mockSave();

        AssetDTO result = assetService.createAsset(asset);

        assertEquals(1L, result.getHoldingDays());
        assertEquals(new BigDecimal("3600.00"), result.getDailyCost());
    }

    // 3. 新增已退役物品，验证小数舍入
    @Test
    void testCreateRetiredAsset() {

        Asset asset = createTestAsset();
        asset.setPurchasePrice(new BigDecimal("1000.00"));
        asset.setPurchaseDate(today.minusDays(9));
        asset.setRetirementDate(today.minusDays(7));

        mockSave();

        AssetDTO result = assetService.createAsset(asset);

        assertEquals(3L, result.getHoldingDays());
        assertEquals(new BigDecimal("333.33"), result.getDailyCost());
        assertTrue(result.isRetired());
    }

    // 4. 新增空物品对象
    @Test
    void testCreateNullAsset() {

        assertThrows(IllegalArgumentException.class,
                () -> assetService.createAsset(null));

        verifyNoInteractions(assetRepository);
    }

    // 5. 物品名称为空白
    @Test
    void testCreateAssetWithBlankName() {

        Asset asset = createTestAsset();
        asset.setName("   ");

        assertThrows(IllegalArgumentException.class,
                () -> assetService.createAsset(asset));

        verifyNoInteractions(assetRepository);
    }

    // 6. 购买金额不合法
    @Test
    void testCreateAssetWithInvalidPrice() {

        Asset asset = createTestAsset();
        asset.setPurchasePrice(BigDecimal.ZERO);

        assertThrows(IllegalArgumentException.class,
                () -> assetService.createAsset(asset));

        verifyNoInteractions(assetRepository);
    }

    // 7. 新增时指定主键
    @Test
    void testCreateAssetWithId() {

        Asset asset = createTestAsset();
        ReflectionTestUtils.setField(asset, "id", 1L);

        assertThrows(IllegalArgumentException.class,
                () -> assetService.createAsset(asset));

        verifyNoInteractions(assetRepository);
    }

    // ==================== 二、查询、修改、删除 ====================

    // 8. 根据ID查询物品成功
    @Test
    void testGetAssetByIdSuccess() {

        mockExistingAsset();

        AssetDTO result = assetService.getAssetById(1L);

        assertEquals(1L, result.getId());
        assertEquals("测试手机", result.getName());
        assertEquals(12L, result.getHoldingDays());

        verify(assetRepository).findById(1L);
    }

    // 9. 查询不存在的物品
    @Test
    void testGetAssetByIdNotFound() {

        when(assetRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> assetService.getAssetById(1L));
    }

    // 10. 查询不合法的ID
    @Test
    void testGetAssetByInvalidId() {

        assertThrows(IllegalArgumentException.class,
                () -> assetService.getAssetById(null));

        assertThrows(IllegalArgumentException.class,
                () -> assetService.getAssetById(0L));

        assertThrows(IllegalArgumentException.class,
                () -> assetService.getAssetById(-1L));

        verifyNoInteractions(assetRepository);
    }

    // 11. 修改物品成功
    @Test
    void testUpdateAssetSuccess() {

        Asset existingAsset = mockExistingAsset();

        Asset newAsset = createTestAsset();
        newAsset.setName("修改后的手机");
        newAsset.setCategory("电子产品");
        newAsset.setPurchasePrice(new BigDecimal("6000.00"));
        newAsset.setPurchaseDate(today.minusDays(9));
        newAsset.setDescription("修改后的备注");
        newAsset.setRetirementDate(today.minusDays(4));

        mockSave();

        AssetDTO result = assetService.updateAsset(1L, newAsset);

        assertEquals(1L, result.getId());
        assertEquals("修改后的手机", result.getName());
        assertEquals("电子产品", result.getCategory());
        assertEquals(new BigDecimal("6000.00"), result.getPurchasePrice());
        assertEquals(today.minusDays(9), result.getPurchaseDate());
        assertEquals("修改后的备注", result.getDescription());
        assertEquals(today.minusDays(4), result.getRetirementDate());
        assertEquals(6L, result.getHoldingDays());
        assertEquals(new BigDecimal("1000.00"), result.getDailyCost());
        assertTrue(result.isRetired());

        verify(assetRepository).save(existingAsset);
    }

    // 12. 删除物品成功
    @Test
    void testDeleteAssetSuccess() {

        Asset asset = mockExistingAsset();

        assetService.deleteAsset(1L);

        verify(assetRepository).delete(asset);
    }

    // 13. 删除不存在的物品
    @Test
    void testDeleteAssetNotFound() {

        when(assetRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> assetService.deleteAsset(1L));

        verify(assetRepository, never()).delete(any(Asset.class));
    }

    // ==================== 三、分页查询与筛选 ====================

    // 14. 分页查询全部物品
    @Test
    void testGetAssetsByPage() {

        Asset asset = createTestAsset();
        Pageable pageable = createTestPageable();

        Page<Asset> assetPage =
                new PageImpl<>(List.of(asset), pageable, 1);

        when(assetRepository.findAll(pageable))
                .thenReturn(assetPage);

        Page<AssetDTO> result =
                assetService.getAssetsByPage(0, 10);

        assertEquals(1L, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertEquals(0, result.getNumber());
        assertEquals(10, result.getSize());
        assertEquals("测试手机", result.getContent().get(0).getName());
        assertEquals(new BigDecimal("300.00"),
                result.getContent().get(0).getDailyCost());
    }

    // 15. 按类别分页查询
    @Test
    void testGetAssetsByCategory() {

        Asset asset = createTestAsset();
        Pageable pageable = createTestPageable();

        when(assetRepository.findByCategory("数码产品", pageable))
                .thenReturn(new PageImpl<>(List.of(asset), pageable, 1));

        Page<AssetDTO> result =
                assetService.getAssetsByCategory("数码产品", 0, 10);

        assertEquals(1L, result.getTotalElements());
        assertEquals("数码产品",
                result.getContent().get(0).getCategory());
    }

    // 16. 查询尚未退役的物品
    @Test
    void testGetActiveAssets() {

        Asset asset = createTestAsset();
        Pageable pageable = createTestPageable();

        when(assetRepository.findByRetirementDateIsNull(pageable))
                .thenReturn(new PageImpl<>(List.of(asset), pageable, 1));

        Page<AssetDTO> result =
                assetService.getAssetsByRetired(false, 0, 10);

        assertEquals(1L, result.getTotalElements());
        assertFalse(result.getContent().get(0).isRetired());

        verify(assetRepository)
                .findByRetirementDateIsNull(pageable);
    }

    // 17. 查询已退役的物品
    @Test
    void testGetRetiredAssets() {

        Asset asset = createTestAsset();
        asset.setRetirementDate(today.minusDays(5));

        Pageable pageable = createTestPageable();

        when(assetRepository.findByRetirementDateIsNotNull(pageable))
                .thenReturn(new PageImpl<>(List.of(asset), pageable, 1));

        Page<AssetDTO> result =
                assetService.getAssetsByRetired(true, 0, 10);

        assertEquals(1L, result.getTotalElements());
        assertTrue(result.getContent().get(0).isRetired());

        verify(assetRepository)
                .findByRetirementDateIsNotNull(pageable);
    }

    // 18. 页码不合法
    @Test
    void testInvalidPage() {

        assertThrows(IllegalArgumentException.class,
                () -> assetService.getAssetsByPage(-1, 10));

        verifyNoInteractions(assetRepository);
    }

    // 19. 每页数量不合法
    @Test
    void testInvalidSize() {

        assertThrows(IllegalArgumentException.class,
                () -> assetService.getAssetsByPage(0, 0));

        assertThrows(IllegalArgumentException.class,
                () -> assetService.getAssetsByPage(0, 101));

        verifyNoInteractions(assetRepository);
    }

    // 20. 查询类别不合法
    @Test
    void testInvalidCategory() {

        assertThrows(IllegalArgumentException.class,
                () -> assetService.getAssetsByCategory(null, 0, 10));

        assertThrows(IllegalArgumentException.class,
                () -> assetService.getAssetsByCategory("   ", 0, 10));

        verifyNoInteractions(assetRepository);
    }

    // ==================== 四、退役与解除退役 ====================

    // 21. 标记物品退役成功
    @Test
    void testRetireAssetSuccess() {

        Asset asset = mockExistingAsset();
        mockSave();

        LocalDate retirementDate = today.minusDays(6);

        AssetDTO result =
                assetService.retireAsset(1L, retirementDate);

        assertTrue(result.isRetired());
        assertEquals(retirementDate, result.getRetirementDate());
        assertEquals(6L, result.getHoldingDays());
        assertEquals(new BigDecimal("600.00"), result.getDailyCost());

        verify(assetRepository).save(asset);
    }

    // 22. 重复标记退役
    @Test
    void testRetireAlreadyRetiredAsset() {

        Asset asset = mockExistingAsset();
        asset.setRetirementDate(today.minusDays(5));

        assertThrows(IllegalArgumentException.class,
                () -> assetService.retireAsset(1L, today));

        verify(assetRepository, never()).save(any(Asset.class));
    }

    // 23. 退役日期为空
    @Test
    void testRetireAssetWithNullDate() {

        mockExistingAsset();

        assertThrows(IllegalArgumentException.class,
                () -> assetService.retireAsset(1L, null));

        verify(assetRepository, never()).save(any(Asset.class));
    }

    // 24. 退役日期晚于今天
    @Test
    void testRetireAssetWithFutureDate() {

        mockExistingAsset();

        assertThrows(IllegalArgumentException.class,
                () -> assetService.retireAsset(1L, today.plusDays(1)));

        verify(assetRepository, never()).save(any(Asset.class));
    }

    // 25. 退役日期早于购买日期
    @Test
    void testRetireAssetBeforePurchaseDate() {

        Asset asset = mockExistingAsset();

        LocalDate invalidDate = asset.getPurchaseDate().minusDays(1);

        assertThrows(IllegalArgumentException.class,
                () -> assetService.retireAsset(1L, invalidDate));

        verify(assetRepository, never()).save(any(Asset.class));
    }

    // 26. 解除退役成功
    @Test
    void testRestoreAssetSuccess() {

        Asset asset = mockExistingAsset();
        asset.setRetirementDate(today.minusDays(6));

        mockSave();

        AssetDTO result = assetService.restoreAsset(1L);

        assertNull(result.getRetirementDate());
        assertFalse(result.isRetired());
        assertEquals(12L, result.getHoldingDays());
        assertEquals(new BigDecimal("300.00"), result.getDailyCost());

        verify(assetRepository).save(asset);
    }

    // 27. 解除尚未退役物品的退役状态
    @Test
    void testRestoreActiveAsset() {

        mockExistingAsset();

        assertThrows(IllegalArgumentException.class,
                () -> assetService.restoreAsset(1L));

        verify(assetRepository, never()).save(any(Asset.class));
    }
}