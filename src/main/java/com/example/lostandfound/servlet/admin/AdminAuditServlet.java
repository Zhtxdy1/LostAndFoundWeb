package com.example.lostandfound.servlet.admin;

import com.example.lostandfound.model.FoundItem;
import com.example.lostandfound.model.LostItem;
import com.example.lostandfound.model.User;
import com.example.lostandfound.service.ClaimService;
import com.example.lostandfound.service.FoundItemService;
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

@WebServlet({
        "/api/admin/audit/lost/list", "/api/admin/audit/lost",
        "/api/admin/audit/found/list", "/api/admin/audit/found",
        "/api/admin/audit/claims/list", "/api/admin/audit/claims"
})
public class AdminAuditServlet extends BaseServlet
{
    private final LostItemService lostItemService = new LostItemService();
    private final FoundItemService foundItemService = new FoundItemService();
    private final ClaimService claimService = new ClaimService();
    private final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            User admin = getLoginUser(request);
            if (admin == null) throw new ServiceException(20001, "未登录");

            String path = request.getServletPath();
            int page = getIntParam(request, "page", 1);
            int pageSize = getIntParam(request, "pageSize", 10);
            // 后台通常默认查待审核状态 pending
            String status = getStringParam(request, "status", "pending");

            if ("/api/admin/audit/lost/list".equals(path))
            {
                var list = lostItemService.findByPage(null, null, null, null, null, null, status, page, pageSize);
                int total = lostItemService.countByConditions(null, null, null, null, null, null, status);
                JsonUtil.sendPage(response, list, total, page, pageSize);
            }
            else if ("/api/admin/audit/found/list".equals(path))
            {
                var list = foundItemService.findByPage(null, null, null, null, null, null, status, page, pageSize);
                int total = foundItemService.countByConditions(null, null, null, null, null, null, status);
                JsonUtil.sendPage(response, list, total, page, pageSize);
            }
            else if ("/api/admin/audit/claims/list".equals(path))
            {
                var list = claimService.findByPage(null, null, status, page, pageSize);
                int total = claimService.countByConditions(null, null, status);
                JsonUtil.sendPage(response, list, total, page, pageSize);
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
            User admin = getLoginUser(request);
            if (admin == null) throw new ServiceException(20001, "未登录");

            String path = request.getServletPath();

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = request.getReader())
            {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
            }
            JsonNode jsonNode = MAPPER.readTree(sb.toString());

            if ("/api/admin/audit/lost".equals(path))
            {
                int lostId = jsonNode.get("lostId").asInt();
                boolean approved = jsonNode.get("approved").asBoolean();
                String remark = jsonNode.has("remark") ? jsonNode.get("remark").asText() : null;

                lostItemService.auditLost(admin, lostId, approved, remark);
                JsonUtil.sendSuccess(response, null);
            }
            else if ("/api/admin/audit/found".equals(path))
            {
                int foundId = jsonNode.get("foundId").asInt();
                boolean approved = jsonNode.get("approved").asBoolean();
                String remark = jsonNode.has("remark") ? jsonNode.get("remark").asText() : null;

                foundItemService.auditFound(admin, foundId, approved, remark);
                JsonUtil.sendSuccess(response, null);
            }
            else if ("/api/admin/audit/claims".equals(path))
            {
                int claimId = jsonNode.get("claimId").asInt();
                boolean approved = jsonNode.get("approved").asBoolean();
                String remark = jsonNode.has("remark") ? jsonNode.get("remark").asText() : null;

                claimService.auditClaim(admin, claimId, approved, remark);
                JsonUtil.sendSuccess(response, null);
            }
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }
}