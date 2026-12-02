package com.example.lostandfound.servlet.admin;

import com.example.lostandfound.model.FoundItem;
import com.example.lostandfound.model.LostItem;
import com.example.lostandfound.service.ExcelService;
import com.example.lostandfound.service.FoundItemService;
import com.example.lostandfound.service.LostItemService;
import com.example.lostandfound.servlet.BaseServlet;
import com.example.lostandfound.util.ServiceException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

@WebServlet("/api/admin/export/items")
public class AdminExportServlet extends BaseServlet
{
    private final LostItemService lostItemService = new LostItemService();
    private final FoundItemService foundItemService = new FoundItemService();
    private final ExcelService excelService = new ExcelService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            String type = getStringParam(request, "type", "lost");

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + type + "_items.xlsx\"");

            if ("lost".equals(type))
            {
                List<LostItem> list = lostItemService.findByPage(null, null, null, null, null, null, null, 1, 10000);
                excelService.exportLostItems(list, response.getOutputStream());
            }
            else
            {
                List<FoundItem> list = foundItemService.findByPage(null, null, null, null, null, null, null, 1, 10000);
                excelService.exportFoundItems(list, response.getOutputStream());
            }
        }
        catch (Exception e)
        {
            try
            {
                if (!response.isCommitted())
                {
                    handleException(response, e);
                }
            }
            catch (Exception ex)
            {
                ex.printStackTrace();
            }
        }
    }
}