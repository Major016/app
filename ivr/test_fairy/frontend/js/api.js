/**
 * API配置和请求封装
 */

// API基础配置 - 动态获取后端地址
function getApiBaseUrl() {
    // 如果是开发环境（localhost），使用localhost
    if (window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1') {
        return 'http://localhost:8000/api';
    }

    // 生产环境使用当前主机的8000端口
    const protocol = window.location.protocol;
    const hostname = window.location.hostname;
    return `${protocol}//${hostname}:8000/api`;
}

// const API_BASE_URL = getApiBaseUrl();
const API_BASE_URL = '/api';

// 输出API配置信息，便于调试
console.log('API配置信息:');
console.log('  当前页面地址:', window.location.href);
console.log('  后端API地址:', API_BASE_URL);

// 创建axios实例
const api = axios.create({
    baseURL: API_BASE_URL,
    timeout: 30000,
    headers: {
        'Content-Type': 'application/json'
    }
});

// 请求拦截器 - 添加token
api.interceptors.request.use(
    config => {
        const token = localStorage.getItem('access_token');
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    error => {
        return Promise.reject(error);
    }
);

// 响应拦截器 - 处理错误
api.interceptors.response.use(
    response => {
        return response.data;
    },
    error => {
        if (error.response) {
            const { status, data } = error.response;
            
            // 401未授权 - 处理登录错误
            if (status === 401) {
                // 如果是登录接口的401错误，返回具体错误信息
                const requestUrl = error.config?.url || '';
                if (requestUrl.includes('/api/auth/login') || requestUrl.endsWith('/auth/login')) {
                    const message = data?.detail || '用户名或密码错误';
                    return Promise.reject(new Error(message));
                }

                // 其他接口的401错误，清除登录状态
                localStorage.removeItem('access_token');
                localStorage.removeItem('user_info');
                window.location.reload();
                return Promise.reject(new Error('登录已过期，请重新登录'));
            }
            
            // 403权限不足
            if (status === 403) {
                return Promise.reject(new Error('权限不足'));
            }
            
            // 其他错误
            const message = data?.detail || data?.message || '请求失败';
            return Promise.reject(new Error(message));
        }
        
        return Promise.reject(new Error('网络错误'));
    }
);

// API方法定义
const API = {
    // 认证相关
    auth: {
        login: (data) => api.post('/auth/login', data),
        logout: () => api.post('/auth/logout'),
        changePassword: (data) => api.post('/auth/change-password', data),
        getUserInfo: () => api.get('/auth/user/info')
    },
    
    // 用户管理
    users: {
        list: (params) => api.get('/users', { params }),
        create: (data) => api.post('/users', data),
        update: (id, data) => api.put(`/users/${id}`, data),
        delete: (id) => api.delete(`/users/${id}`),
        resetPassword: (id) => api.post(`/users/${id}/reset-password`)
    },
    
    // 测试用例管理
    testCases: {
        list: (params) => api.get('/v1/test-cases', { params }),
        get: (id) => api.get(`/v1/test-cases/${id}`),
        create: (data) => api.post('/v1/test-cases', data),
        update: (id, data) => api.put(`/v1/test-cases/${id}`, data),
        delete: (id) => api.delete(`/v1/test-cases/${id}`),
        getEnabled: (params) => api.get('/v1/test-cases/enabled/list', { params }),
        batch: (data) => api.post('/v1/test-cases/batch', data)
    },

    // IVR流程管理
    ivrFlows: {
        getRunning: () => api.get('/v1/ivr-flows/running'),
        getRawInfo: (flowKey, version) => api.get(`/v1/ivr-flows/${flowKey}/${version}/raw-info`),
        generateFromFlow: (data) => api.post('/v1/ivr-flows/generate-from-flow', data)
    },
    
    // 执行集管理
    executionSets: {
        list: (params) => api.get('/execution-sets', { params }),
        get: (id) => api.get(`/execution-sets/${id}`),
        create: (data) => api.post('/execution-sets', data),
        update: (id, data) => api.put(`/execution-sets/${id}`, data),
        delete: (id) => api.delete(`/execution-sets/${id}`),
        addCases: (id, data) => api.post(`/execution-sets/${id}/cases`, data),
        removeCases: (id, data) => api.delete(`/execution-sets/${id}/cases`, { data }),
        getCases: (id, params) => api.get(`/execution-sets/${id}/cases`, { params }),
        execute: (id, data) => api.post(`/execution-sets/${id}/execute`, data),
        stop: (id) => api.post(`/execution-sets/${id}/stop`),
        getHistory: (id, caseId, params) => api.get(`/execution-sets/${id}/cases/${caseId}/history`, { params }),
        getCaseExecutionHistory: (setId, caseId) => api.get(`/execution-sets/${setId}/cases/${caseId}/execution-history`),
        getExecutionDetails: (setId, caseId, historyId) => api.get(`/execution-sets/${setId}/cases/${caseId}/execution-details/${historyId}`),
        removeCaseFromSet: (setId, caseId) => api.delete(`/execution-sets/${setId}/cases/${caseId}`)
    },

    // 执行历史管理
    executionHistory: {
        list: (params) => api.get('/execution-history', { params }),
        get: (id) => api.get(`/execution-history/${id}`),
        getStepResults: (historyId) => api.get(`/execution-history/${historyId}/steps`)
    },

    // OSS文件管理
    ossFiles: {
        // 下载文件
        download: (bucketName, filePath) => {
            const token = localStorage.getItem('access_token');
            const url = `${API_BASE_URL}/oss/download/${bucketName}/${filePath}`;
            return fetch(url, {
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            });
        },

        // 流式播放音频文件
        streamAudio: (bucketName, filePath) => {
            const token = localStorage.getItem('access_token');
            const url = `${API_BASE_URL}/oss/stream/${bucketName}/${filePath}`;
            return fetch(url, {
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            });
        },

        // 检查文件是否存在
        checkExists: (bucketName, filePath) => {
            return api.head(`/oss/exists/${bucketName}/${filePath}`);
        },

        // 获取音频播放URL
        getAudioUrl: (bucketName, filePath) => {
            const token = localStorage.getItem('access_token');
            return `${API_BASE_URL}/oss/stream/${bucketName}/${filePath}?token=${token}`;
        }
    },

    // 配置管理
    configs: {
        // 获取SIP配置
        getSipConfig: () => api.get('/configs/sip'),

        // 更新SIP配置
        updateSipConfig: (data) => api.put('/configs/sip', data),

        // 获取所有配置
        getAll: () => api.get('/configs/'),

        // 获取单个配置
        get: (confCode) => api.get(`/configs/${confCode}`),

        // 更新单个配置
        update: (confCode, data) => api.put(`/configs/${confCode}`, data)
    },

    // 主叫号码管理
    callerNumbers: {
        list: (params) => api.get('/caller-numbers', { params }),
        get: (id) => api.get(`/caller-numbers/${id}`),
        create: (data) => api.post('/caller-numbers', data),
        update: (id, data) => api.put(`/caller-numbers/${id}`, data),
        delete: (id) => api.delete(`/caller-numbers/${id}`)
    }
};

// 工具函数
const utils = {
    // 格式化日期时间
    formatDateTime: (dateStr) => {
        if (!dateStr) return '-';
        const date = new Date(dateStr);
        return date.toLocaleString('zh-CN', {
            year: 'numeric',
            month: '2-digit',
            day: '2-digit',
            hour: '2-digit',
            minute: '2-digit',
            second: '2-digit'
        });
    },
    
    // 格式化时长
    formatDuration: (seconds) => {
        if (!seconds) return '-';
        const hours = Math.floor(seconds / 3600);
        const minutes = Math.floor((seconds % 3600) / 60);
        const secs = seconds % 60;
        
        if (hours > 0) {
            return `${hours}时${minutes}分${secs}秒`;
        } else if (minutes > 0) {
            return `${minutes}分${secs}秒`;
        } else {
            return `${secs}秒`;
        }
    },
    
    // 获取优先级标签类型
    getPriorityTagType: (priority) => {
        const types = {
            'P0': 'danger',
            'P1': 'warning',
            'P2': 'info'
        };
        return types[priority] || 'info';
    },
    
    // 获取状态标签类型
    getStatusTagType: (status) => {
        const types = {
            '启用': 'success',
            '禁用': 'info',
            '在职': 'success',
            '离职': 'info',
            '停止中': 'info',
            '执行中': 'success',
            '未执行': 'info',
            '排队中': 'warning',
            '执行成功': 'success',
            '执行失败': 'danger'
        };
        return types[status] || 'info';
    },
    
    // 获取执行结果图标
    getExecutionResultIcon: (result) => {
        const icons = {
            '未执行': 'el-icon-minus',
            '排队中': 'el-icon-loading',
            '执行中': 'el-icon-loading',
            '执行成功': 'el-icon-success',
            '执行失败': 'el-icon-error'
        };
        return icons[result] || 'el-icon-minus';
    },
    
    // 获取执行结果颜色
    getExecutionResultColor: (result) => {
        const colors = {
            '未执行': '#d9d9d9',
            '排队中': '#faad14',
            '执行中': '#1890ff',
            '执行成功': '#52c41a',
            '执行失败': '#ff4d4f'
        };
        return colors[result] || '#d9d9d9';
    },
    
    // 计算执行进度
    calculateProgress: (stats) => {
        const total = stats.total || 0;
        if (total === 0) return { success: 0, failed: 0, pending: 100 };
        
        return {
            success: Math.round((stats.success || 0) / total * 100),
            failed: Math.round((stats.failed || 0) / total * 100),
            pending: Math.round((stats.pending || 0) / total * 100)
        };
    },
    
    // 验证密码复杂度
    validatePassword: (password) => {
        if (password.length < 8) {
            return '密码长度至少8位';
        }
        
        const hasUpper = /[A-Z]/.test(password);
        const hasLower = /[a-z]/.test(password);
        const hasDigit = /\d/.test(password);
        const hasSpecial = /[!@#$%^&*()_+\-=\[\]{}|;:,.<>?]/.test(password);
        
        const complexityCount = [hasUpper, hasLower, hasDigit, hasSpecial].filter(Boolean).length;
        
        if (complexityCount < 3) {
            return '密码必须包含大小写字母、数字和特殊字符中的至少三类';
        }
        
        return null;
    },
    
    // 深拷贝
    deepClone: (obj) => {
        return JSON.parse(JSON.stringify(obj));
    },
    
    // 防抖函数
    debounce: (func, wait) => {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    }
};
