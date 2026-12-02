package com.example.lostandfound.servlet.api;

import com.example.lostandfound.model.FoundItem;
import com.example.lostandfound.model.LostItem;
import com.example.lostandfound.model.User;
import com.example.lostandfound.service.FoundItemService;
import com.example.lostandfound.service.LostItemService;
import com.example.lostandfound.service.MatchService;
import com.example.lostandfound.servlet.BaseServlet;
import com.example.lostandfound.util.JsonUtil;
import com.example.lostandfound.util.ServiceException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet({"/api/match/for-lost", "/api/match/for-found"})
public class MatchServlet extends BaseServlet
{
    private final MatchService matchService = new MatchService();
    private final LostItemService lostItemService = new LostItemService();
    private final FoundItemService foundItemService = new FoundItemService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    {
        try
        {
            User loginUser = getLoginUser(request);
            if (loginUser == null) throw new ServiceException(20001, "未登录");

            String path = request.getServletPath();

            if ("/api/match/for-lost".equals(path))
            {
                int lostId = getIntParamRequired(request, "lostId");
                LostItem lostItem = lostItemService.findById(lostId);
                if (lostItem == null) throw new ServiceException(50001, "寻物不存在");

                JsonUtil.sendSuccess(response, matchService.matchLostWithFound(lostItem));
            }
            else if ("/api/match/for-found".equals(path))
            {
                int foundId = getIntParamRequired(request, "foundId");
                FoundItem foundItem = foundItemService.findById(foundId);
                if (foundItem == null) throw new ServiceException(50001, "招领不存在");

                JsonUtil.sendSuccess(response, matchService.matchFoundWithLost(foundItem));
            }
        }
        catch (Exception e)
        {
            handleException(response, e);
        }
    }
}