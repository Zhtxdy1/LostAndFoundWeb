<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>发布招领 - 校园失物招领</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <style>
        body { background-color: #f5f7fa; padding: 40px 0; }
        .card { border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,0.05); border: none; max-width: 800px; margin: 0 auto; }
        .btn-primary { background-color: #1976D2; border-color: #1976D2; }
    </style>
</head>
<body>
    <div class="container" id="app">
        <div class="card">
            <div class="card-header bg-white p-3">
                <h4 class="mb-0" style="color: #1976D2;">发布招领启事</h4>
            </div>
            <div class="card-body p-4">
                <!-- 后端转发的错误提示 -->
                <c:if test="${not empty error}">
                    <div class="alert alert-danger">
                        ${error}
                    </div>
                </c:if>

                <!-- 注意：enctype 必须是 multipart/form-data，这是文件上传的基础 -->
                <form action="${pageContext.request.contextPath}/found/publish" method="POST" enctype="multipart/form-data">
                    <div class="row mb-3">
                        <div class="col-md-6">
                            <label for="categoryId" class="form-label">物品分类 <span class="text-danger">*</span></label>
                            <select class="form-select" id="categoryId" name="categoryId" required v-model="selectedCategory">
                                <option value="">请选择分类</option>
                                <!-- 动态渲染数据库中的分类 -->
                                <option v-for="cat in categories" :key="cat.categoryId" :value="cat.categoryId">
                                    {{ cat.categoryName }}
                                </option>
                            </select>
                        </div>
                        <div class="col-md-6">
                            <label for="itemName" class="form-label">物品名称 <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="itemName" name="itemName" required placeholder="如：黑色雨伞、校园卡">
                        </div>
                    </div>

                    <div class="row mb-3">
                        <div class="col-md-6">
                            <label for="foundTime" class="form-label">拾获时间 <span class="text-danger">*</span></label>
                            <!-- 注意：name 对应数据库的 found_time -->
                            <input type="datetime-local" class="form-control" id="foundTime" name="foundTime" required>
                        </div>
                        <div class="col-md-6">
                            <label for="foundLocation" class="form-label">拾获地点 <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="foundLocation" name="foundLocation" required placeholder="如：图书馆三楼阅览室">
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="storageLocation" class="form-label">暂存位置</label>
                        <input type="text" class="form-control" id="storageLocation" name="storageLocation" placeholder="如：二食堂值班室（方便失主去认领）">
                    </div>

                    <div class="mb-3">
                        <label for="description" class="form-label">物品描述</label>
                        <textarea class="form-control" id="description" name="description" rows="3" placeholder="请描述物品外部特征，但请勿全盘托出核心隐私（用于认领审核防冒领）"></textarea>
                    </div>

                    <div class="mb-3">
                        <label for="contactInfo" class="form-label">联系方式 <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="contactInfo" name="contactInfo" required placeholder="微信/手机号/QQ（强制隐藏，仅审核通过后对申请人可见）">
                    </div>

                    <div class="mb-4">
                        <label for="image" class="form-label">物品图片 <span class="text-danger">*</span></label>
                        <input class="form-control" type="file" id="image" name="image" accept="image/jpeg,image/png" required>
                        <div class="form-text">必须上传，支持 JPG/PNG，最大 5MB。</div>
                    </div>

                    <div class="text-end border-top pt-3">
                        <button type="button" class="btn btn-secondary me-2" onclick="history.back()">取消</button>
                        <button type="submit" class="btn btn-primary">提交审核</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <!-- 引入 Vue 和 Axios -->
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
                    categories: [], // 存放分类数据
                    selectedCategory: ''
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
                    // 调用你即将在第三批写的 CategoryServlet
                    apiClient.get('/categories/list')
                        .then(res =>
                        {
                            this.categories = res.data;
                        })
                        .catch(err =>
                        {
                            // 如果第三批分类接口还没写，先补充 Mock 数据以免页面报错
                            console.warn('分类接口未就绪，使用 Mock 数据。', err);
                            this.categories = [
                                { categoryId: 1, categoryName: '证件' },
                                { categoryId: 2, categoryName: '电子产品' },
                                { categoryId: 3, categoryName: '校园卡' },
                                { categoryId: 4, categoryName: '钥匙' }
                            ];
                        });
                }
            }
        }).mount('#app');
    </script>
</body>
</html>