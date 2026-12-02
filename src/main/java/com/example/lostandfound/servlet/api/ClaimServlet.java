package com.example.lostandfound.servlet.api;

import com.example.lostandfound.model.ClaimApplication;
import com.example.lostandfound.model.User;
import com.example.lostandfound.service.ClaimService;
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
        "/api/claim/apply", "/api/claim/my", "/api/claim/list", "/api/claim/audit"
})
public class ClaimServlet extends BaseServlet
{
    private final ClaimService claimService = new ClaimService();
    private final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            User loginUser = getLoginUser(request);
            if (loginUser == null) throw new ServiceException(20001, "未登录");

            String path = request.getServletPath();
            int page = getIntParam(request, "page", 1);
            int pageSize = getIntParam(request, "pageSize", 10);
            String status = getStringParam(request, "status", null);

            if ("/api/claim/my".equals(path))
            {
                var list = claimService.findByPage(loginUser.getUserId(), null, status, page, pageSize);
                int total = claimService.countByConditions(loginUser.getUserId(), null, status);
                JsonUtil.sendPage(response, list, total, page, pageSize);
            }
            else if ("/api/claim/list".equals(path))
            {
                // 可能是管理员查所有，也可能是查某条招领的
                Integer foundId = getIntParam(request, "foundId", 0);
                if (foundId == 0) foundId = null;

                var list = claimService.findByPage(null, foundId, status, page, pageSize);
                int total = claimService.countByConditions(null, foundId, status);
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

            if ("/api/claim/apply".equals(path))
            {
                int foundId = jsonNode.get("foundId").asInt();
                String description = jsonNode.get("claimDescription").asText();
                claimService.applyClaim(loginUser, foundId, description);
                JsonUtil.sendSuccess(response, null);
            }
            else if ("/api/claim/audit".equals(path))
            {
                // 只有管理员能审核，PermissionFilter 已经拦截了，但 Service 里也会校验
                int claimId = jsonNode.get("claimId").asInt();
                boolean approved = jsonNode.get("approved").asBoolean();
                String remark = jsonNode.has("remark") ? jsonNode.get("remark").asText() : null;
                claimService.auditClaim(loginUser, claimId, approved, remark);
                JsonUtil.sendSuccess(response, null);
            }
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }
}