// common.js
const apiClient = axios.create(
    {
        baseURL: '/LostAndFoundWeb/api',
        timeout: 10000,
        withCredentials: true // 允许携带 Session Cookie
    });

apiClient.interceptors.response.use(
    function(response)
    {

        // 🌟 新增：如果是文件流请求，直接放行，不解析 JSON
        if (response.config.responseType === 'blob')
        {
            return response;
        }

        let res = response.data;

        if (res instanceof Blob)
        {
            return res;
        }

        // 根据你的后端返回格式，code === 0 表示成功
        if (res.code === 0)
        {
            return res;
        }

        // 20001 未登录，20004 会话过期
        if (res.code === 20001 || res.code === 20004)
        {
            window.location.href = '/LostAndFoundWeb/login';
            return Promise.reject(res);
        }

        // 30001 无权限，30002 非管理员
        if (res.code === 30001 || res.code === 30002)
        {
            alert('无权限访问该资源');
            return Promise.reject(res);
        }

        // 其他业务错误，交由页面自行处理或直接弹窗
        return Promise.reject(res);
    },
    function(error)
    {
        // HTTP 层面的错误
        if (error.response)
        {
            if (error.response.status === 401)
            {
                window.location.href = '/LostAndFoundWeb/login';
            }
        }
        return Promise.reject(error);
    }
);