package com.example.lostandfound.service;

import com.example.lostandfound.model.FoundItem;
import com.example.lostandfound.model.LostItem;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Excel 导出服务
 * 负责将数据以流的形式输出为 Excel 文件
 */
public class ExcelService
{
    /**
     * 将数据写入 OutputStream (核心方法)
     * @param headers 表头
     * @param data 数据行
     * @param out 输出流 (由 Servlet 传入 response.getOutputStream())
     */
    public void exportToStream(List<String> headers, List<List<Object>> data, OutputStream out)
    {
        if (headers == null || headers.isEmpty() || data == null || out == null)
        {
            return;
        }

        try (Workbook workbook = new XSSFWorkbook())
        {
            Sheet sheet = workbook.createSheet("数据");

            // 1. 创建标题行
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++)
            {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
            }

            // 2. 填充数据行
            int rowNum = 1;
            for (List<Object> rowData : data)
            {
                Row row = sheet.createRow(rowNum++);
                for (int i = 0; i < rowData.size(); i++)
                {
                    Object value = rowData.get(i);
                    Cell cell = row.createCell(i);
                    if (value == null)
                    {
                        cell.setCellValue("");
                    }
                    else if (value instanceof Number)
                    {
                        cell.setCellValue(((Number) value).doubleValue());
                    }
                    else if (value instanceof Boolean)
                    {
                        cell.setCellValue((Boolean) value);
                    }
                    else
                    {
                        cell.setCellValue(value.toString());
                    }
                }
            }

            // 3. 自动列宽（限制最大宽度避免过宽）
            for (int i = 0; i < headers.size(); i++)
            {
                sheet.autoSizeColumn(i);
                if (sheet.getColumnWidth(i) > 18000)
                {
                    sheet.setColumnWidth(i, 18000);
                }
            }

            // 4. 直接写入输出流
            workbook.write(out);
            out.flush();
        }
        catch (IOException e)
        {
            e.printStackTrace();
            throw new RuntimeException("导出Excel流失败", e);
        }
    }

    /**
     * 导出寻物列表到输出流
     */
    public void exportLostItems(List<LostItem> lostItems, OutputStream out)
    {
        List<String> headers = Arrays.asList("ID", "物品名称", "分类", "丢失地点", "丢失时间", "发布者", "状态");
        List<List<Object>> data = new ArrayList<>();
        for (LostItem item : lostItems)
        {
            data.add(Arrays.asList(
                    item.getLostId(),
                    item.getItemName(),
                    item.getCategoryName() != null ? item.getCategoryName() : "未知",
                    item.getLostLocation(),
                    item.getLostTime() != null ? item.getLostTime().toString() : "",
                    item.getUsername() != null ? item.getUsername() : "匿名",
                    item.getStatusText()
            ));
        }
        exportToStream(headers, data, out);
    }

    /**
     * 导出招领列表到输出流
     */
    public void exportFoundItems(List<FoundItem> foundItems, OutputStream out)
    {
        List<String> headers = Arrays.asList("ID", "物品名称", "分类", "捡拾地点", "暂存位置", "捡拾时间", "发布者", "状态");
        List<List<Object>> data = new ArrayList<>();
        for (FoundItem item : foundItems)
        {
            data.add(Arrays.asList(
                    item.getFoundId(),
                    item.getItemName(),
                    item.getCategoryName() != null ? item.getCategoryName() : "未知",
                    item.getFoundLocation(),
                    item.getStorageLocation() != null ? item.getStorageLocation() : "",
                    item.getFoundTime() != null ? item.getFoundTime().toString() : "",
                    item.getUsername() != null ? item.getUsername() : "匿名",
                    item.getStatusText()
            ));
        }
        exportToStream(headers, data, out);
    }

    // ========== 测试方法 ==========
    public static void main(String[] args)
    {
        ExcelService service = new ExcelService();

        // 构造测试数据
        List<List<Object>> data = new ArrayList<>();
        data.add(Arrays.asList(1, "黑色双肩包", "包", "图书馆二楼", "2026-10-25 10:00:00", "张三", "待审核"));
        data.add(Arrays.asList(2, "蓝色校园卡", "校园卡", "二食堂", "2026-10-26 12:30:00", "李四", "已通过"));

        List<String> headers = Arrays.asList("ID", "物品名称", "分类", "地点", "时间", "发布者", "状态");

        // 使用 ByteArrayOutputStream 模拟 Servlet 的 OutputStream，验证流是否正常生成
        try (java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream())
        {
            service.exportToStream(headers, data, out);
            byte[] bytes = out.toByteArray();

            if (bytes.length > 0)
            {
                System.out.println("✅ 导出成功！生成的Excel流大小: " + bytes.length + " 字节");
            }
            else
            {
                System.out.println("❌ 导出失败：流为空");
            }
        }
        catch (Exception e)
        {
            System.out.println("❌ 测试异常: " + e.getMessage());
            e.printStackTrace();
        }
    }
}