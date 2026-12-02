package com.example.lostandfound.servlet.api;

import com.example.lostandfound.model.LostItem;
import com.example.lostandfound.model.User;
import com.example.lostandfound.service.LostItemService;
import com.example.lostandfound.servlet.BaseServlet;
import com.example.lostandfound.util.JsonUtil;
import com.example.lostandfound.util.ServiceException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.time.LocalDateTime;
import java.util.List;

@WebServlet({
        "/api/lost/list", "/api/lost/detail", "/api/lost/add",
        "/api/lost/update", "/api/lost/delete", "/api/lost/my"
})
public class LostItemServlet extends BaseServlet
{
    private final LostItemService lostItemService = new LostItemService();
    private final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            User loginUser = getLoginUser(request);
            if (loginUser == null) throw new ServiceException(20001, "未登录");

            String path = request.getServletPath();

            if ("/api/lost/list".equals(path))
            {
                int page = getIntParam(request, "page", 1);
                int pageSize = getIntParam(request, "pageSize", 10);
                String keyword = getStringParam(request, "keyword", null);
                String status = getStringParam(request, "status", LostItem.STATUS_APPROVED);

                Integer categoryId = getIntParam(request, "categoryId", 0);
                if (categoryId == 0) categoryId = null;

                List<LostItem> list = lostItemService.findByPage(null, categoryId, null, null, null, keyword, status, page, pageSize);
                int total = lostItemService.countByConditions(null, categoryId, null, null, null, keyword, status);

                // 【核心修改】数据级脱敏：遍历列表处理隐藏联系方式
                for (LostItem item : list)
                {
                    hideSensitiveInfo(item, loginUser);
                }

                JsonUtil.sendPage(response, list, total, page, pageSize);
            }
            else if ("/api/lost/my".equals(path))
            {
                int page = getIntParam(request, "page", 1);
                int pageSize = getIntParam(request, "pageSize", 10);
                String status = getStringParam(request, "status", null);

                // 查自己的不需要脱敏，但是为了统一我们传进去也没事，因为会判断是不是本人
                List<LostItem> list = lostItemService.findByPage(loginUser.getUserId(), null, null, null, null, null, status, page, pageSize);
                int total = lostItemService.countByConditions(loginUser.getUserId(), null, null, null, null, null, status);

                JsonUtil.sendPage(response, list, total, page, pageSize);
            }
            else if ("/api/lost/detail".equals(path))
            {
                int lostId = getIntParamRequired(request, "lostId");
                LostItem item = lostItemService.findById(lostId);
                if (item == null) throw new ServiceException(50001, "寻物不存在");

                // 【核心修改】详情页也脱敏
                hideSensitiveInfo(item, loginUser);

                JsonUtil.sendSuccess(response, item);
            }
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            User loginUser = getLoginUser(request);
            if (loginUser == null) throw new ServiceException(20001, "未登录");

            String path = request.getServletPath();

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = request.getReader())
            {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
            }
            JsonNode jsonNode = MAPPER.readTree(sb.toString());

            if ("/api/lost/add".equals(path))
            {
                LostItem item = new LostItem();
                item.setCategoryId(jsonNode.get("categoryId").asInt());
                item.setItemName(jsonNode.get("itemName").asText());
                item.setLostTime(LocalDateTime.parse(jsonNode.get("lostTime").asText()));
                item.setLostLocation(jsonNode.get("lostLocation").asText());
                item.setDescription(jsonNode.has("description") ? jsonNode.get("description").asText() : null);
                item.setContactVisible(jsonNode.has("contactVisible") && jsonNode.get("contactVisible").asBoolean());
                item.setContactInfo(jsonNode.get("contactInfo").asText());

                lostItemService.publishLost(loginUser, item);
                JsonUtil.sendSuccess(response, null);
            }
            else if ("/api/lost/update".equals(path))
            {
                LostItem item = new LostItem();
                item.setLostId(jsonNode.get("lostId").asInt());
                item.setCategoryId(jsonNode.get("categoryId").asInt());
                item.setItemName(jsonNode.get("itemName").asText());
                item.setLostTime(LocalDateTime.parse(jsonNode.get("lostTime").asText()));
                item.setLostLocation(jsonNode.get("lostLocation").asText());
                item.setDescription(jsonNode.has("description") ? jsonNode.get("description").asText() : null);
                item.setContactVisible(jsonNode.has("contactVisible") && jsonNode.get("contactVisible").asBoolean());
                item.setContactInfo(jsonNode.get("contactInfo").asText());

                lostItemService.updateLost(loginUser, item);
                JsonUtil.sendSuccess(response, null);
            }
            else if ("/api/lost/delete".equals(path))
            {
                int lostId = jsonNode.get("lostId").asInt();
                lostItemService.deleteLost(loginUser, lostId);
                JsonUtil.sendSuccess(response, null);
            }
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }

    /**
     * 寻物隐藏敏感信息逻辑
     */
    private void hideSensitiveInfo(LostItem item, User loginUser)
    {
        // 如果不是管理员，且不是发布者本人
        if (!"admin".equals(loginUser.getRole()) && !loginUser.getUserId().equals(item.getUserId()))
        {
            // 只有 contactVisible == false (或者 null) 时，才隐藏联系方式
            if (item.getContactVisible() == null || !item.getContactVisible())
            {
                item.setContactInfo(null);
            }
        }
    }
}