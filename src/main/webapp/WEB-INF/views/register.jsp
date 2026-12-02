<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>注册 - 校园失物招领</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <style>
        body { background-color: #f5f7fa; padding: 40px 0; }
        .card { border-radius: 8px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); border: none; max-width: 600px; margin: 0 auto; }
        .btn-primary { background-color: #1976D2; border-color: #1976D2; }
    </style>
</head>
<body>
    <div class="card p-4">
        <h3 class="text-center mb-4" style="color: #1976D2;">用户注册</h3>

        <c:if test="${not empty error}">
            <div class="alert alert-danger p-2 text-center" role="alert">
                ${error}
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/register" method="POST">
            <div class="row">
                <div class="col-md-6 mb-3">
                    <label for="studentid" class="form-label">学号 <span class="text-danger">*</span></label>
                    <input type="text" class="form-control" id="studentid" name="studentid" required placeholder="请输入学号">
                </div>
                <div class="col-md-6 mb-3">
                    <label for="username" class="form-label">用户名 <span class="text-danger">*</span></label>
                    <input type="text" class="form-control" id="username" name="username" required placeholder="请输入用户名">
                </div>
            </div>

            <!-- 新增院系和联系电话（严格对应数据库字段） -->
            <div class="row">
                <div class="col-md-6 mb-3">
                    <label for="department" class="form-label">院系</label>
                    <input type="text" class="form-control" id="department" name="department" placeholder="如：软件工程">
                </div>
                <div class="col-md-6 mb-3">
                    <label for="phone" class="form-label">联系电话 <span class="text-danger">*</span></label>
                    <input type="text" class="form-control" id="phone" name="phone" required placeholder="请输入手机号">
                </div>
            </div>

            <div class="row">
                <div class="col-md-6 mb-3">
                    <label for="password" class="form-label">密码 <span class="text-danger">*</span></label>
                    <input type="password" class="form-control" id="password" name="password" required placeholder="请输入密码">
                </div>
                <div class="col-md-6 mb-3">
                    <label for="confirmPassword" class="form-label">确认密码 <span class="text-danger">*</span></label>
                    <input type="password" class="form-control" id="confirmPassword" name="confirmPassword" required placeholder="请再次输入密码">
                </div>
            </div>

            <div class="row">
                <div class="col-md-6 mb-3">
                    <label class="form-label d-block">性别</label>
                    <div class="form-check form-check-inline">
                        <input class="form-check-input" type="radio" name="gender" id="genderM" value="男" checked>
                        <label class="form-check-label" for="genderM">男</label>
                    </div>
                    <div class="form-check form-check-inline">
                        <input class="form-check-input" type="radio" name="gender" id="genderF" value="女">
                        <label class="form-check-label" for="genderF">女</label>
                    </div>
                </div>
                <div class="col-md-6 mb-3">
                    <label for="birthday" class="form-label">出生日期</label>
                    <input type="date" class="form-control" id="birthday" name="birthday">
                </div>
            </div>

            <div class="mb-3">
                <label class="form-label d-block">个人爱好</label>
                <div class="form-check form-check-inline">
                    <input class="form-check-input" type="checkbox" name="hobbies" id="hobby1" value="阅读">
                    <label class="form-check-label" for="hobby1">阅读</label>
                </div>
                <div class="form-check form-check-inline">
                    <input class="form-check-input" type="checkbox" name="hobbies" id="hobby2" value="运动">
                    <label class="form-check-label" for="hobby2">运动</label>
                </div>
                <div class="form-check form-check-inline">
                    <input class="form-check-input" type="checkbox" name="hobbies" id="hobby3" value="音乐">
                    <label class="form-check-label" for="hobby3">音乐</label>
                </div>
                <div class="form-check form-check-inline">
                    <input class="form-check-input" type="checkbox" name="hobbies" id="hobby4" value="编程">
                    <label class="form-check-label" for="hobby4">编程</label>
                </div>
            </div>

            <div class="mb-3">
                <label for="email" class="form-label">邮箱</label>
                <input type="email" class="form-control" id="email" name="email" placeholder="example@qq.com">
            </div>

            <div class="mb-4">
                <label for="bio" class="form-label">个人简介</label>
                <textarea class="form-control" id="bio" name="bio" rows="3" placeholder="介绍一下自己..."></textarea>
            </div>

            <div class="d-flex justify-content-between">
                <a href="${pageContext.request.contextPath}/login" class="btn btn-secondary">返回登录</a>
                <button type="submit" class="btn btn-primary px-4">注 册</button>
            </div>
        </form>
    </div>
</body>
</html>