<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>发布寻物 - 校园失物招领</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <style>
        body { background-color: #f5f7fa; padding: 40px 0; }
        .navbar { background-color: #1976D2 !important; }
        .navbar-brand, .nav-link { color: #fff !important; }
        .card { border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,0.05); border: none; max-width: 800px; margin: 0 auto; }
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

    <div class="container" id="app">
        <div class="card p-4 mt-4">
            <h4 class="text-primary border-bottom pb-2 mb-4">发布寻物启事</h4>
            <form @submit.prevent="submitForm">
                <div class="row mb-3">
                    <div class="col-md-6">
                        <label class="form-label">物品分类 <span class="text-danger">*</span></label>
                        <select class="form-select" v-model="form.categoryId" required>
                            <option value="">请选择分类</option>
                            <option v-for="cat in categories" :key="cat.categoryId" :value="cat.categoryId">{{ cat.categoryName }}</option>
                        </select>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label">物品名称 <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" v-model="form.itemName" required placeholder="如：黑色双肩包">
                    </div>
                </div>

                <div class="row mb-3">
                    <div class="col-md-6">
                        <label class="form-label">丢失时间 <span class="text-danger">*</span></label>
                        <input type="datetime-local" class="form-control" v-model="form.lostTime" required>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label">丢失地点 <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" v-model="form.lostLocation" required placeholder="如：图书馆三楼">
                    </div>
                </div>

                <div class="mb-3">
                    <label class="form-label">物品描述</label>
                    <textarea class="form-control" v-model="form.description" rows="3" placeholder="请详细描述物品特征，方便拾到者核对"></textarea>
                </div>

                <div class="row mb-3">
                    <div class="col-md-6">
                        <label class="form-label">联系方式 <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" v-model="form.contactInfo" required placeholder="微信/手机号">
                    </div>
                    <div class="col-md-6 d-flex align-items-center">
                        <div class="form-check mt-4">
                            <input class="form-check-input" type="checkbox" id="contactVisible" v-model="form.contactVisible">
                            <label class="form-check-label" for="contactVisible">
                                公开联系方式（任何人都可见）
                            </label>
                        </div>
                    </div>
                </div>

                <div class="text-end border-top pt-3">
                    <button type="button" class="btn btn-secondary me-2" onclick="history.back()">取消</button>
                    <button type="submit" class="btn btn-primary" :disabled="submitting">
                        {{ submitting ? '提交中...' : '提交发布' }}
                    </button>
                </div>
            </form>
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
                    categories: [],
                    submitting: false,
                    form: {
                        categoryId: '',
                        itemName: '',
                        lostTime: '',
                        lostLocation: '',
                        description: '',
                        contactInfo: '',
                        contactVisible: false
                    }
                };
            },
            mounted()
            {
                this.loadCategories();
            },
            methods:
            {
                loadCategories()
                {
                    apiClient.get('/categories/list')
                        .then(res => { this.categories = res.data; })
                        .catch(err => alert('获取分类失败，请刷新重试'));
                },
                submitForm()
                {
                    this.submitting = true;

                    // 格式化时间，补全秒数，例如 2026-10-25T10:00 -> 2026-10-25T10:00:00
                    let timeStr = this.form.lostTime;
                    if (timeStr && timeStr.length === 16)
                    {
                        timeStr += ':00';
                    }

                    // 构造请求体
                    let payload = {
                        categoryId: parseInt(this.form.categoryId),
                        itemName: this.form.itemName,
                        lostTime: timeStr,
                        lostLocation: this.form.lostLocation,
                        description: this.form.description,
                        contactVisible: this.form.contactVisible ? 1 : 0, // 后端如果是 Boolean 可以去掉三元运算
                        contactInfo: this.form.contactInfo
                    };

                    apiClient.post('/lost/add', payload)
                        .then(res =>
                        {
                            alert('发布成功，等待管理员审核！');
                            window.location.href = '${pageContext.request.contextPath}/lost/list';
                        })
                        .catch(err =>
                        {
                            alert('发布失败：' + (err.message || '请检查输入'));
                            this.submitting = false;
                        });
                }
            }
        }).mount('#app');
    </script>
</body>
</html>