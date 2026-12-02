<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // 直接使用 JSP 内置对象重定向到 home 页面
    // 如果你的 LoginFilter 配置了拦截 home 且未登录，它会自动把用户重定向到 login.jsp
    response.sendRedirect(request.getContextPath() + "/home");
%>