/**
 * 稳定版用户管理页面组件
 */

Vue.component('stable-users-page', {
    template: `
        <div class="content-card">
            <div style="margin-bottom: 20px; display: flex; justify-content: space-between; align-items: center;">
                <h4 style="margin: 0; color: #374151;">
                    <i class="fas fa-users" style="margin-right: 8px; color: #667eea;"></i>
                    用户管理
                </h4>
                <el-button type="primary" @click="handleAdd">
                    <i class="fas fa-plus"></i>
                    新增用户
                </el-button>
            </div>
            
            <!-- 查询表单 -->
            <div style="background: #f8fafc; padding: 20px; border-radius: 8px; margin-bottom: 20px;">
                <el-form :model="searchForm" inline>
                    <div style="margin-bottom: 10px;">
                        <el-form-item label="用户名">
                            <el-input
                                v-model="searchForm.username"
                                placeholder="请输入用户名"
                                clearable
                                style="width: 180px;">
                            </el-input>
                        </el-form-item>

                        <el-form-item label="组织机构">
                            <el-input
                                v-model="searchForm.organization"
                                placeholder="请输入组织机构"
                                clearable
                                style="width: 200px;">
                            </el-input>
                        </el-form-item>

                        <el-form-item label="状态">
                            <el-select
                                v-model="searchForm.status"
                                placeholder="请选择状态"
                                clearable
                                style="width: 120px;">
                                <el-option label="在职" value="在职"></el-option>
                                <el-option label="离职" value="离职"></el-option>
                            </el-select>
                        </el-form-item>

                        <el-form-item label="角色">
                            <el-select
                                v-model="searchForm.role"
                                placeholder="请选择角色"
                                clearable
                                style="width: 120px;">
                                <el-option label="管理员" value="管理员"></el-option>
                                <el-option label="普通用户" value="普通用户"></el-option>
                            </el-select>
                        </el-form-item>
                    </div>

                    <div>
                        <el-form-item>
                            <el-button type="primary" @click="handleSearch">
                                <i class="fas fa-search"></i>
                                查询
                            </el-button>
                            <el-button @click="handleReset">
                                <i class="fas fa-refresh"></i>
                                重置
                            </el-button>
                        </el-form-item>
                    </div>
                </el-form>
            </div>
            
            <!-- 数据表格 -->
            <el-table
                :data="tableData"
                v-loading="loading"
                border
                stripe
                style="width: 100%;">
                
                <el-table-column prop="username" label="用户名" width="150"></el-table-column>
                <el-table-column prop="organization" label="组织机构" min-width="200"></el-table-column>
                <el-table-column label="状态" width="100" align="center">
                    <template slot-scope="scope">
                        <el-tag :type="getStatusType(scope.row.status)" size="small">
                            {{ scope.row.status }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column label="角色" width="100" align="center">
                    <template slot-scope="scope">
                        <el-tag :type="getRoleType(scope.row.role)" size="small">
                            {{ scope.row.role }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="created_at" label="创建时间" width="160">
                    <template slot-scope="scope">
                        {{ formatDateTime(scope.row.created_at) }}
                    </template>
                </el-table-column>
                <el-table-column prop="updated_at" label="更新时间" width="160">
                    <template slot-scope="scope">
                        {{ formatDateTime(scope.row.updated_at) }}
                    </template>
                </el-table-column>

                <el-table-column label="操作" width="180" fixed="right">
                    <template slot-scope="scope">
                        <el-button type="text" size="small" @click="handleEdit(scope.row)">
                            <i class="fas fa-edit"></i>
                            编辑
                        </el-button>
                        <el-button type="text" size="small" @click="handleResetPassword(scope.row)">
                            <i class="fas fa-key"></i>
                            重置密码
                        </el-button>
                    </template>
                </el-table-column>
            </el-table>
            
            <!-- 分页 -->
            <div style="text-align: center; margin-top: 20px;">
                <el-pagination
                    @size-change="handleSizeChange"
                    @current-change="handleCurrentChange"
                    :current-page="pagination.page"
                    :page-sizes="[10, 20, 50, 100]"
                    :page-size="pagination.pageSize"
                    layout="total, sizes, prev, pager, next, jumper"
                    :total="pagination.total">
                </el-pagination>
            </div>

            <!-- 用户对话框 -->
            <stable-user-dialog
                :visible.sync="dialogVisible"
                :user="currentUser"
                @success="handleDialogSuccess">
            </stable-user-dialog>
        </div>
    `,
    
    data() {
        return {
            loading: false,
            tableData: [],
            
            // 搜索表单
            searchForm: {
                username: '',
                organization: '',
                status: '',
                role: ''
            },
            
            // 分页
            pagination: {
                page: 1,
                pageSize: 20,
                total: 0
            },

            // 对话框
            dialogVisible: false,
            currentUser: null
        };
    },
    
    created() {
        this.loadData();
    },
    
    methods: {
        // 加载数据
        async loadData() {
            try {
                this.loading = true;
                
                const params = {
                    ...this.searchForm,
                    page: this.pagination.page,
                    page_size: this.pagination.pageSize
                };
                
                const response = await API.users.list(params);
                this.tableData = response.items || [];
                this.pagination.total = response.total || 0;
                
            } catch (error) {
                console.error('加载数据失败:', error);
                this.$message.error('加载数据失败: ' + (error.message || '未知错误'));
            } finally {
                this.loading = false;
            }
        },
        
        // 获取状态类型
        getStatusType(status) {
            const typeMap = {
                '在职': 'success',
                '离职': 'danger'
            };
            return typeMap[status] || 'info';
        },
        
        // 获取角色类型
        getRoleType(role) {
            const typeMap = {
                '管理员': 'danger',
                '测试员': 'primary'
            };
            return typeMap[role] || 'info';
        },
        
        // 格式化日期时间
        formatDateTime(dateTime) {
            if (!dateTime) return '-';
            return new Date(dateTime).toLocaleString('zh-CN');
        },
        
        // 处理搜索
        handleSearch() {
            this.pagination.page = 1;
            this.loadData();
        },
        
        // 处理重置
        handleReset() {
            this.searchForm = {
                username: '',
                organization: '',
                status: '',
                role: ''
            };
            this.pagination.page = 1;
            this.loadData();
        },
        
        // 处理页面大小变化
        handleSizeChange(val) {
            this.pagination.pageSize = val;
            this.pagination.page = 1;
            this.loadData();
        },
        
        // 处理当前页变化
        handleCurrentChange(val) {
            this.pagination.page = val;
            this.loadData();
        },
        
        // 处理新增
        handleAdd() {
            this.currentUser = null;
            this.dialogVisible = true;
        },

        // 处理编辑
        handleEdit(row) {
            this.currentUser = { ...row };
            this.dialogVisible = true;
        },
        
        // 处理重置密码
        handleResetPassword(row) {
            this.$confirm('确定将该用户的密码重置为初始密码\'123@qaz\'吗？', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(async () => {
                try {
                    await API.users.resetPassword(row.id);
                    this.$message.success('密码重置成功，新密码为：123@qaz');
                } catch (error) {
                    console.error('重置密码失败:', error);
                    this.$message.error('重置密码失败: ' + (error.message || '未知错误'));
                }
            }).catch(() => {
                // 取消重置
            });
        },

        // 对话框成功回调
        handleDialogSuccess() {
            this.loadData();
        }
    }
});
