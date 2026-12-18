package com.huace.tools;

import com.huace.dto.AssetDTO;
import com.huace.service.AssetService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AssetQueryTools {

    // ==================== 一、依赖注入 ====================
    private final AssetService assetService;
    public AssetQueryTools(AssetService assetService) {
        this.assetService = assetService;
    }

    // ==================== 二、物品分类查询 ====================

    @Tool(description = """
        根据物品分类查询花策中已记录的真实物品资产。
        返回物品名称、购买价格、购买日期、
        持有天数、日均成本及退役状态。
        当用户询问某类物品的拥有情况、
        使用成本或更换必要性时使用此工具。
        单次最多返回20条记录，包含已退役和未退役物品。
        不得将查询结果直接视为全部物品。
        """)
    public List<AssetDTO> getAssetsByCategory(
            @ToolParam(description = "物品分类，例如手机、电脑、耳机")//@ToolParam ：告诉AI参数的作用
            String category) {

        // 第一步：打印临时调试日志 日志中同时输出本次查询的 category
        System.out.println("AI 工具调用：查询物品分类，category=" + category);

        // 第二步：校验 category
        if(category == null || category.isBlank()) {
            /* - isEmpty()：判断字符串长度是否为0。"" :true   "   " :false   "\t" :false
               - isBlank()：判断字符串是否为空或者仅包含空白字符。"" :true   "   " :true   "\t" :true  */
            throw new IllegalArgumentException("物品分类不能为空");
        }

        // 第三步：调用 assetService 中已有的分类查询方法
        Page<AssetDTO> assetPage  = assetService.getAssetsByCategory(category,0,20);

        // 第四步：通过 getContent() 提取并返回物品列表
        return assetPage.getContent();//返回类型为 List<AssetDTO>
        /* getContent()：提取当前页的数据列表。  需要注意，getContent() 不会获取数据库中的全部数据。
                如果匹配的物品超过20条，AI 就只能获得其中一部分，后续需要明确处理这一限制。*/
    }

    // ==================== 三、物品退役状态查询 ====================

    @Tool(description = """
        根据退役状态查询花策中已记录的真实物品资产。
        支持查询尚未退役或已经退役的物品。
        返回物品名称、购买价格、购买日期、
        持有天数、日均成本及退役状态等信息。
        当用户询问正在使用或已经退役的物品时使用此工具。
        单次最多返回20条记录，不代表全部物品。
        """)
    public List<AssetDTO> getAssetsByRetired(
            @ToolParam(description = "是否退役，true表示已退役，false表示未退役")
            boolean retired) {

        // 第一步：打印工具调用日志
        System.out.println("AI 工具调用：查询物品退役状态，retired=" + retired);

        // 第二步：根据退役状态分页查询物品
        Page<AssetDTO> assetPage = assetService.getAssetsByRetired(retired, 0, 20);

        // 第三步：提取当前页数据并返回
        return assetPage.getContent();
    }





}