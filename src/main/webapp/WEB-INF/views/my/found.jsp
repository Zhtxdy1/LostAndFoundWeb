<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>我的招领 - 校园失物招领</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <style>
        body { background-color: #f5f7fa; }
        .navbar { background-color: #1976D2 !important; }
        .navbar-brand, .nav-link { color: #fff !important; }
        .card { border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,0.05); border: none; }
        .sidebar-menu a { display: block; padding: 10px 15px; color: #333; text-decoration: none; border-radius: 4px; margin-bottom: 5px; }
        .sidebar-menu a:hover, .sidebar-menu a.active { background-color: #e3f2fd; color: #1976D2; }
        .item-img { width: 50px; height: 50px; object-fit: cover; border-radius: 4px; }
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
                        <a href="${pageContext.request.contextPath}/my/found" class="active">我的招领</a>
                        <a href="${pageContext.request.contextPath}/my/claims">我的认领</a>
                    </div>
                </div>
            </div>

            <!-- 右侧内容 -->
            <div class="col-md-9">
                <div class="card p-4">
                    <div class="d-flex justify-content-between align-items-center border-bottom pb-2 mb-3">
                        <h5 class="text-success mb-0">我发布的招领启事</h5>
                        <button class="btn btn-sm btn-success" onclick="window.location.href='${pageContext.request.contextPath}/found/publish'">去发布</button>
                    </div>

                    <div class="table-responsive">
                        <table class="table table-hover align-middle">
                            <thead class="table-light">
                                <tr>
                                    <th>物品信息</th>
                                    <th>拾获地点</th>
                                    <th>状态</th>
                                    <th>发布时间</th>
                                    <th>操作</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr v-if="loading"><td colspan="5" class="text-center">加载中...</td></tr>
                                <tr v-else-if="list.length === 0"><td colspan="5" class="text-center text-muted">您还没有发布过招领启事</td></tr>
                                <tr v-for="item in list" :key="item.foundId">
                                    <td>
                                        <div class="d-flex align-items-center">
                                            <img v-if="item.imagePath" :src="contextPath + '/api/file/download?foundId=' + item.foundId" class="item-img me-2" alt="物品图片">
                                            <span>{{ item.itemName }}</span>
                                        </div>
                                    </td>
                                    <td>{{ item.foundLocation }}</td>
                                    <td>
                                        <span class="badge" :class="getStatusClass(item.status)">{{ getStatusText(item.status) }}</span>
                                    </td>
                                    <td>{{ item.createdAt }}</td>
                                    <td>
                                        <!-- 操作按钮 -->
                                        <button class="btn btn-sm btn-outline-primary me-1" @click="openEditModal(item)">编辑</button>
                                        <button class="btn btn-sm btn-outline-danger me-1" @click="deleteItem(item.foundId)">删除</button>

                                        <!-- 只有被认领(claimed)状态下，才允许标记已归还 -->
                                        <button class="btn btn-sm btn-outline-success"
                                                v-if="item.status === 'claimed'"
                                                @click="markReturned(item)">
                                            标记已归还
                                        </button>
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

        <!-- 编辑弹窗 -->
        <div class="modal fade" id="editModal" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">修改招领启事</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <form @submit.prevent="submitUpdate">
                            <div class="row mb-3">
                                <div class="col-md-6">
                                    <label class="form-label">物品名称</label>
                                    <input type="text" class="form-control" v-model="editForm.itemName" required>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label">拾获地点</label>
                                    <input type="text" class="form-control" v-model="editForm.foundLocation" required>
                                </div>
                            </div>
                            <div class="row mb-3">
                                <div class="col-md-6">
                                    <label class="form-label">拾获时间</label>
                                    <input type="datetime-local" class="form-control" v-model="editForm.foundTime" required>
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label">暂存位置</label>
                                    <input type="text" class="form-control" v-model="editForm.storageLocation">
                                </div>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">物品描述</label>
                                <textarea class="form-control" v-model="editForm.description" rows="3"></textarea>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">联系方式</label>
                                <input type="text" class="form-control" v-model="editForm.contactInfo" required>
                            </div>
                        </form>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">取消</button>
                        <button type="button" class="btn btn-primary" @click="submitUpdate" :disabled="updating">
                            {{ updating ? '保存中...' : '保存修改' }}
                        </button>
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
                    updating: false,
                    page: 1,
                    pageSize: 10,
                    totalPages: 0,
                    editForm: {},
                    editModalInstance: null
                };
            },
            mounted()
            {
                this.editModalInstance = new bootstrap.Modal(document.getElementById('editModal'));
                this.fetchList();
            },
            methods:
            {
                fetchList()
                {
                    this.loading = true;
                    apiClient.get('/found/my', { params: { page: this.page, pageSize: this.pageSize } })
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
                    if (status === 'approved') return 'bg-primary';
                    if (status === 'claimed') return 'bg-info text-dark';
                    if (status === 'returned') return 'bg-success';
                    if (status === 'expired') return 'bg-secondary';
                    if (status === 'rejected') return 'bg-danger';
                    return 'bg-secondary';
                },
                getStatusText(status)
                {
                    if (status === 'pending') return '待审核';
                    if (status === 'approved') return '待认领';
                    if (status === 'claimed') return '已认领(待归还)';
                    if (status === 'returned') return '已归还';
                    if (status === 'expired') return '已过期';
                    if (status === 'rejected') return '已驳回';
                    return status;
                },
                openEditModal(item)
                {
                    this.editForm = JSON.parse(JSON.stringify(item));
                    if (this.editForm.foundTime)
                    {
                        this.editForm.foundTime = this.editForm.foundTime.replace(' ', 'T').substring(0, 16);
                    }
                    this.editModalInstance.show();
                },
                submitUpdate()
                {
                    this.updating = true;
                    let timeStr = this.editForm.foundTime;
                    if (timeStr && timeStr.length === 16)
                    {
                        timeStr += ':00';
                    }

                    let payload = {
                        foundId: this.editForm.foundId,
                        categoryId: this.editForm.categoryId,
                        itemName: this.editForm.itemName,
                        foundTime: timeStr,
                        foundLocation: this.editForm.foundLocation,
                        storageLocation: this.editForm.storageLocation,
                        description: this.editForm.description,
                        contactInfo: this.editForm.contactInfo
                    };

                    apiClient.post('/found/update', payload)
                        .then(res =>
                        {
                            alert('修改成功');
                            this.editModalInstance.hide();
                            this.fetchList();
                        })
                        .catch(err =>
                        {
                            alert('修改失败：' + (err.message || '未知错误'));
                            this.updating = false;
                        });
                },
                deleteItem(foundId)
                {
                    if (!confirm('确定要删除这条招领启事吗？删除后不可恢复。'))
                    {
                        return;
                    }
                    apiClient.post('/found/delete', { foundId: foundId })
                        .then(res =>
                        {
                            alert('删除成功');
                            this.fetchList();
                        })
                        .catch(err =>
                        {
                            alert('删除失败：' + (err.message || '未知错误'));
                        });
                },
                markReturned(item)
                {
                    if (!confirm('确认物品已经归还给失主了吗？该操作不可逆。'))
                    {
                        return;
                    }
                    // 假设后端支持在 update 中直接传状态流转
                    let payload = {
                        foundId: item.foundId,
                        status: 'returned'
                    };
                    apiClient.post('/found/update', payload)
                        .then(res =>
                        {
                            alert('已标记为归还');
                            this.fetchList();
                        })
                        .catch(err =>
                        {
                            alert('操作失败：' + (err.message || '未知错误'));
                        });
                }
            }
        }).mount('#app');
    </script>
</body>
</html>