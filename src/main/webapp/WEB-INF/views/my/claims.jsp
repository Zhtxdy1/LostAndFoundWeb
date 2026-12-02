<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>我的认领 - 校园失物招领</title>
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
                        <a href="${pageContext.request.contextPath}/my/lost">我的寻物</a>
                        <a href="${pageContext.request.contextPath}/my/found">我的招领</a>
                        <a href="${pageContext.request.contextPath}/my/claims" class="active">我的认领</a>
                    </div>
                </div>
            </div>

            <!-- 右侧内容 -->
            <div class="col-md-9">
                <div class="card p-4">
                    <div class="border-bottom pb-2 mb-3">
                        <h5 class="text-primary mb-0">我的认领申请</h5>
                    </div>

                    <div class="table-responsive">
                        <table class="table table-hover align-middle">
                            <thead class="table-light">
                                <tr>
                                    <th>关联招领物品</th>
                                    <th>防冒领描述</th>
                                    <th>申请状态</th>
                                    <th>申请时间</th>
                                    <th>操作</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr v-if="loading"><td colspan="5" class="text-center">加载中...</td></tr>
                                <tr v-else-if="list.length === 0"><td colspan="5" class="text-center text-muted">您还没有发起过认领申请</td></tr>
                                <tr v-for="item in list" :key="item.claimId">
                                    <!-- 假设后端联表返回了 foundItemName，如果没有请用 item.foundId -->
                                    <td class="fw-bold text-primary">{{ item.foundItemName || ('物品ID: ' + item.foundId) }}</td>
                                    <td class="text-truncate" style="max-width: 200px;" :title="item.claimDescription">
                                        {{ item.claimDescription }}
                                    </td>
                                    <td>
                                        <span class="badge" :class="getStatusClass(item.status)">{{ getStatusText(item.status) }}</span>
                                    </td>
                                    <td>{{ item.createdAt }}</td>
                                    <td>
                                        <!-- 只有审核通过才给看联系方式 -->
                                        <button class="btn btn-sm btn-outline-success"
                                                v-if="item.status === 'approved'"
                                                @click="viewContactInfo(item)">
                                            查看联系方式
                                        </button>
                                        <span v-else class="text-muted text-sm">暂无操作</span>
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>

                    <!-- 分页 -->
                    <nav class="mt-3">
                        <ul class="pagination justify-content-center">
                            <li class="page-item" :class="{ disabled: page === 1 }">
                                <a class="page-link" href="#" @click.prevent="changePage(page - 1)">上一页</a>
                            </li>
                            <li class="page-item disabled"><span class="page-link">第 {{ page }} / {{ totalPages }} 页</span></li>
                            <li class="page-item" :class="{ disabled: page >= totalPages }">
                                <a class="page-link" href="#" @click.prevent="changePage(page + 1)">下一页</a>
                            </li>
                        </ul>
                    </nav>
                </div>
            </div>
        </div>

        <!-- 联系方式弹窗 -->
        <div class="modal fade" id="contactModal" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content">
                    <div class="modal-header bg-success text-white">
                        <h5 class="modal-title">交接联系方式</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <div class="alert alert-info py-2" style="font-size: 14px;">
                            您的认领申请已通过管理员的审核。请通过以下方式联系招领发布者进行线下交接：
                        </div>

                        <!-- 展示物品信息与图片（新增） -->
                        <div class="card mb-3 border-0 bg-light p-3">
                            <div class="d-flex align-items-center">
                                <div class="flex-shrink-0">
                                    <!-- 如果有图片则展示，没有则展示一个占位图标 -->
                                    <img v-if="currentItem.foundImagePath"
                                         :src="contextPath + '/api/file/download?foundId=' + currentItem.foundId"
                                         class="rounded"
                                         style="width: 80px; height: 80px; object-fit: cover;"
                                         alt="物品图片">
                                    <div v-else class="bg-secondary text-white rounded d-flex align-items-center justify-content-center" style="width: 80px; height: 80px;">
                                        无图
                                    </div>
                                </div>
                                <div class="flex-grow-1 ms-3">
                                    <h6 class="mb-1 text-primary">{{ currentItem.itemName }}</h6>
                                    <p class="mb-0 text-muted small">存放位置：{{ currentItem.storageLocation || '未填写' }}</p>
                                </div>
                            </div>
                        </div>

                        <div class="text-center py-2 border-top">
                            <p class="text-muted small mb-1">发布者联系方式</p>
                            <h4 class="text-success fw-bold mb-0" v-if="currentItem.foundContactInfo">
                                {{ currentItem.foundContactInfo }}
                            </h4>
                            <p class="text-muted mt-2" v-else>对方暂未提供联系方式，请等待系统通知。</p>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">关闭</button>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/vue.global.prod.js"></script>
    <script src="${pageContext.request.contextPath}/js/axios.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/common.js"></script>
    <script>
        const { createApp } = Vue;

        createApp(
        {
            data()
            {
                return {
                    contextPath: '${pageContext.request.contextPath}',
                    list: [],
                    loading: false,
                    page: 1,
                    pageSize: 10,
                    totalPages: 0,
                    currentContact: '',
                    currentItem: {},
                    contactModalInstance: null
                };
            },
            mounted()
            {
                this.contactModalInstance = new bootstrap.Modal(document.getElementById('contactModal'));
                this.fetchList();
            },
            methods:
            {
                fetchList()
                {
                    this.loading = true;
                    apiClient.get('/claim/my', { params: { page: this.page, pageSize: this.pageSize } })
                        .then(res =>
                        {
                            this.list = res.data.list;
                            this.totalPages = res.data.totalPages;
                            this.loading = false;
                        })
                        .catch(() =>
                        {
                            this.loading = false;
                            alert('加载失败');
                        });
                },
                changePage(newPage)
                {
                    if (newPage >= 1 && newPage <= this.totalPages)
                    {
                        this.page = newPage;
                        this.fetchList();
                    }
                },
                getStatusClass(status)
                {
                    if (status === 'pending') return 'bg-warning text-dark';
                    if (status === 'approved') return 'bg-success';
                    if (status === 'rejected') return 'bg-danger';
                    return 'bg-secondary';
                },
                getStatusText(status)
                {
                    if (status === 'pending') return '等待审核';
                    if (status === 'approved') return '审核通过';
                    if (status === 'rejected') return '已驳回';
                    return status;
                },
                viewContactInfo(item)
                {
                    // 将当前点击的整条认领记录赋值给 currentItem
                    this.currentItem = item;

                    // 这里如果后端直接返回了 foundContactInfo，其实不赋给 currentContact 也可以直接用 currentItem 渲染，
                    // 为了兼容之前的代码，保留该赋值。
                    this.currentContact = item.foundContactInfo || '未提供';

                    this.contactModalInstance.show();
                }
            }
        }).mount('#app');
    </script>
</body>
</html>