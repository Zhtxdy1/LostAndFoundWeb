<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>个人信息 - 校园失物招领</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <style>
        body { background-color: #f5f7fa; }
        .navbar { background-color: #1976D2 !important; }
        .navbar-brand, .nav-link { color: #fff !important; }
        .card { border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,0.05); border: none; }
        .sidebar-menu a { display: block; padding: 10px 15px; color: #333; text-decoration: none; border-radius: 4px; margin-bottom: 5px; }
        .sidebar-menu a:hover, .sidebar-menu a.active { background-color: #e3f2fd; color: #1976D2; }
    </style>
</head>
<body>
    <nav class="navbar navbar-expand-lg">
        <div class="container">
            <a class="navbar-brand" href="${pageContext.request.contextPath}/home">校园失物招领系统</a>
            <div class="ms-auto">
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-light btn-sm">退出</a>
            </div>
        </div>
    </nav>

    <div class="container mt-4" id="app">
        <div class="row">
            <!-- 左侧菜单 -->
            <div class="col-md-3">
                <div class="card p-3">
                    <div class="sidebar-menu">
                        <a href="${pageContext.request.contextPath}/home">返回主页</a>
                        <a href="${pageContext.request.contextPath}/profile" class="active">个人信息</a>
                        <a href="${pageContext.request.contextPath}/messages">我的消息</a>
                        <a href="${pageContext.request.contextPath}/feedback">留言反馈</a>
                    </div>
                </div>
            </div>

            <!-- 右侧内容 -->
            <div class="col-md-9">
                <!-- 基本资料 -->
                <div class="card p-4 mb-4">
                    <h5 class="text-primary border-bottom pb-2 mb-3">修改基本资料</h5>
                    <form @submit.prevent="updateProfile">
                        <div class="row mb-3">
                            <div class="col-md-6">
                                <label class="form-label">用户名 (姓名)</label>
                                <input type="text" class="form-control" v-model="profile.username" required>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label">学号/工号 (不可修改)</label>
                                <input type="text" class="form-control" :value="profile.studentId" disabled readonly>
                            </div>
                        </div>
                        <div class="row mb-3">
                            <div class="col-md-6">
                                <label class="form-label">院系</label>
                                <input type="text" class="form-control" v-model="profile.department">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label">联系电话 <span class="text-danger">*</span></label>
                                <input type="text" class="form-control" v-model="profile.phone" required>
                            </div>
                        </div>
                        <div class="row mb-3">
                            <div class="col-md-6">
                                <label class="form-label">邮箱</label>
                                <input type="email" class="form-control" v-model="profile.email">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label">性别</label>
                                <select class="form-select" v-model="profile.gender">
                                    <option value="男">男</option>
                                    <option value="女">女</option>
                                    <option value="保密">保密</option>
                                </select>
                            </div>
                        </div>
                        <div class="row mb-3">
                            <div class="col-md-6">
                                <label class="form-label">出生日期</label>
                                <input type="date" class="form-control" v-model="profile.birthday">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label">个人爱好</label>
                                <input type="text" class="form-control" v-model="profile.hobbies" placeholder="多个爱好用逗号隔开">
                            </div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">个人简介</label>
                            <textarea class="form-control" v-model="profile.bio" rows="3"></textarea>
                        </div>
                        <div class="text-end">
                            <button type="submit" class="btn btn-primary">保存修改</button>
                        </div>
                    </form>
                </div>

                <!-- 修改密码 -->
                <div class="card p-4">
                    <h5 class="text-danger border-bottom pb-2 mb-3">修改密码</h5>
                    <form @submit.prevent="changePassword">
                        <div class="mb-3">
                            <label class="form-label">旧密码</label>
                            <input type="password" class="form-control" v-model="pwdForm.oldPassword" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">新密码</label>
                            <input type="password" class="form-control" v-model="pwdForm.newPassword" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">确认新密码</label>
                            <input type="password" class="form-control" v-model="pwdForm.confirmPassword" required>
                        </div>
                        <div class="text-end">
                            <button type="submit" class="btn btn-danger">修改密码</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/vue.global.prod.js"></script>
    <script src="${pageContext.request.contextPath}/js/axios.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/common.js"></script>
    <script>
        const { createApp } = Vue;

        createApp(
        {
            data()
            {
                return {
                    profile: {},
                    pwdForm: { oldPassword: '', newPassword: '', confirmPassword: '' }
                };
            },
            mounted()
            {
                this.loadProfile();
            },
            methods:
            {
                loadProfile()
                {
                    apiClient.get('/profile').then(res =>
                    {
                        this.profile = res.data;
                        // 日期格式调整适配 input type="date"
                        if (this.profile.birthday)
                        {
                            this.profile.birthday = this.profile.birthday.split(' ')[0];
                        }
                    });
                },
                updateProfile()
                {
                    // 构建 POST 请求体
                    apiClient.post('/profile/update', this.profile)
                        .then(res =>
                        {
                            alert('保存成功');
                            this.loadProfile(); // 刷新数据
                        })
                        .catch(err =>
                        {
                            alert('保存失败: ' + (err.message || '未知错误'));
                        });
                },
                changePassword()
                {
                    if (this.pwdForm.newPassword !== this.pwdForm.confirmPassword)
                    {
                        alert('两次输入的新密码不一致');
                        return;
                    }
                    apiClient.post('/profile/changePassword', this.pwdForm)
                        .then(res =>
                        {
                            alert('密码修改成功，请重新登录');
                            window.location.href = '${pageContext.request.contextPath}/logout';
                        })
                        .catch(err =>
                        {
                            alert('修改失败: ' + (err.message || '未知错误'));
                        });
                }
            }
        }).mount('#app');
    </script>
</body>
</html>