package com.example.lostandfound.servlet.api;

import com.example.lostandfound.dao.ClaimApplicationDao;
import com.example.lostandfound.model.ClaimApplication;
import com.example.lostandfound.model.FoundItem;
import com.example.lostandfound.model.User;
import com.example.lostandfound.service.FoundItemService;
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
        "/api/found/list", "/api/found/detail",
        "/api/found/update", "/api/found/delete", "/api/found/my"
})
public class FoundItemServlet extends BaseServlet
{
    private final FoundItemService foundItemService = new FoundItemService();
    private final ClaimApplicationDao claimDao = new ClaimApplicationDao();
    private final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            User loginUser = getLoginUser(request);
            if (loginUser == null) throw new ServiceException(20001, "未登录");

            String path = request.getServletPath();

            if ("/api/found/list".equals(path))
            {
                int page = getIntParam(request, "page", 1);
                int pageSize = getIntParam(request, "pageSize", 10);
                String keyword = getStringParam(request, "keyword", null);
                String status = getStringParam(request, "status", FoundItem.STATUS_APPROVED);

                Integer categoryId = getIntParam(request, "categoryId", 0);
                if (categoryId == 0) categoryId = null;

                List<FoundItem> list = foundItemService.findByPage(null, categoryId, null, null, null, keyword, status, page, pageSize);
                int total = foundItemService.countByConditions(null, categoryId, null, null, null, keyword, status);

                // 【核心修改】数据级脱敏
                for (FoundItem item : list)
                {
                    hideSensitiveInfo(item, loginUser);
                }

                JsonUtil.sendPage(response, list, total, page, pageSize);
            }
            else if ("/api/found/my".equals(path))
            {
                int page = getIntParam(request, "page", 1);
                int pageSize = getIntParam(request, "pageSize", 10);
                String status = getStringParam(request, "status", null);

                List<FoundItem> list = foundItemService.findByPage(loginUser.getUserId(), null, null, null, null, null, status, page, pageSize);
                int total = foundItemService.countByConditions(loginUser.getUserId(), null, null, null, null, null, status);

                // 自己看自己的不需要脱敏，因为都是自己发布的
                JsonUtil.sendPage(response, list, total, page, pageSize);
            }
            else if ("/api/found/detail".equals(path))
            {
                int foundId = getIntParamRequired(request, "foundId");
                FoundItem item = foundItemService.findById(foundId);
                if (item == null) throw new ServiceException(50001, "招领不存在");

                // 【核心修改】详情页脱敏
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

            if ("/api/found/update".equals(path))
            {
                int foundId = jsonNode.get("foundId").asInt();

                if (jsonNode.has("status") && "returned".equals(jsonNode.get("status").asText()))
                {
                    foundItemService.markAsReturned(loginUser, foundId);
                    JsonUtil.sendSuccess(response, null);
                    return;
                }

                FoundItem item = new FoundItem();
                item.setFoundId(foundId);
                item.setCategoryId(jsonNode.get("categoryId").asInt());
                item.setItemName(jsonNode.get("itemName").asText());
                item.setFoundTime(LocalDateTime.parse(jsonNode.get("foundTime").asText()));
                item.setFoundLocation(jsonNode.get("foundLocation").asText());
                item.setStorageLocation(jsonNode.has("storageLocation") ? jsonNode.get("storageLocation").asText() : null);
                item.setDescription(jsonNode.has("description") ? jsonNode.get("description").asText() : null);
                item.setContactInfo(jsonNode.get("contactInfo").asText());

                foundItemService.updateFound(loginUser, item);
                JsonUtil.sendSuccess(response, null);
            }
            else if ("/api/found/delete".equals(path))
            {
                int foundId = jsonNode.get("foundId").asInt();
                foundItemService.deleteFound(loginUser, foundId);
                JsonUtil.sendSuccess(response, null);
            }
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }

    /**
     * 招领隐藏敏感信息逻辑 (图片与联系方式)
     */
    private void hideSensitiveInfo(FoundItem item, User loginUser)
    {
        boolean isAdmin = "admin".equals(loginUser.getRole());
        boolean isOwner = loginUser.getUserId().equals(item.getUserId());

        // 如果不是管理员，也不是发布者本人
        if (!isAdmin && !isOwner)
        {
            // 1. 图片隐私：强制置空，连前端网络请求都不返回
            item.setImagePath(null);

            // 2. 联系方式保护：检查该用户是否有 approved 的认领记录
            ClaimApplication claim = claimDao.findByUserAndFound(loginUser.getUserId(), item.getFoundId());

            // 如果没有认领记录，或者状态不是“已通过”，强制清空联系方式
            if (claim == null || !ClaimApplication.STATUS_APPROVED.equals(claim.getStatus()))
            {
                item.setContactInfo(null);
            }
            // 如果 claim 存在且已通过，保留 contactInfo 供失主查看
        }
    }
}