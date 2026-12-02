<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>登录 - 校园失物招领</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <style>
        body { background-color: #f5f7fa; height: 100vh; display: flex; align-items: center; justify-content: center; }
        .card { border-radius: 8px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); border: none; width: 100%; max-width: 400px; }
        .btn-primary { background-color: #1976D2; border-color: #1976D2; }
    </style>
</head>
<body>
    <div class="card p-4">
        <h3 class="text-center mb-4" style="color: #1976D2;">校园失物招领</h3>

        <!-- 后端转发回来的错误提示 -->
        <c:if test="${not empty error}">
            <div class="alert alert-danger p-2 text-center" role="alert">
                ${error}
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/login" method="POST">
            <div class="mb-3">
                <label for="studentid" class="form-label">学号</label>
                <input type="text" class="form-control" id="studentid" name="studentid" required placeholder="请输入学号">
            </div>
            <div class="mb-4">
                <label for="password" class="form-label">密码</label>
                <input type="password" class="form-control" id="password" name="password" required placeholder="请输入密码">
            </div>
            <button type="submit" class="btn btn-primary w-100 mb-3">登录</button>
            <div class="text-center">
                <a href="${pageContext.request.contextPath}/register" class="text-decoration-none">没有账号？去注册</a>
            </div>
        </form>
    </div>
</body>
</html>