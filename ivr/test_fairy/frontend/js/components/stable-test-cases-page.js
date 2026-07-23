/**
 * 稳定版测试用例管理页面组件
 */

Vue.component('stable-test-cases-page', {
    template: `
        <div class="content-card">
            <div style="margin-bottom: 20px; display: flex; justify-content: space-between; align-items: center;">
                <h4 style="margin: 0; color: #374151;">
                    <i class="fas fa-file-alt" style="margin-right: 8px; color: #667eea;"></i>
                    测试用例管理
                </h4>
                <div style="display: flex; gap: 10px;">
                    <el-button type="primary" @click="handleAdd">
                        <i class="fas fa-plus"></i>
                        新增用例
                    </el-button>
                    <el-button type="success" @click="handleGen">
                        <i class="fas fa-magic"></i>
                        生成用例
                    </el-button>
                </div>
            </div>
            
            <!-- 查询表单 -->
            <div style="background: #f8fafc; padding: 20px; border-radius: 8px; margin-bottom: 20px;">
                <el-form :model="searchForm" inline>
                    <!-- 第一行：基本查询条件 -->
                    <div style="margin-bottom: 15px;">
                        <el-form-item label="用例编号">
                            <el-input
                                v-model="searchForm.case_code"
                                placeholder="请输入用例编号"
                                clearable
                                style="width: 180px;">
                            </el-input>
                        </el-form-item>

                        <el-form-item label="用例名称">
                            <el-input
                                v-model="searchForm.case_name"
                                placeholder="请输入用例名称"
                                clearable
                                style="width: 200px;">
                            </el-input>
                        </el-form-item>

                        <el-form-item label="优先级">
                            <el-select
                                v-model="searchForm.priority"
                                placeholder="请选择优先级"
                                clearable
                                style="width: 120px;">
                                <el-option label="P0" value="P0"></el-option>
                                <el-option label="P1" value="P1"></el-option>
                                <el-option label="P2" value="P2"></el-option>
                            </el-select>
                        </el-form-item>

                        <el-form-item label="状态">
                            <el-select
                                v-model="searchForm.status"
                                placeholder="请选择状态"
                                clearable
                                style="width: 120px;">
                                <el-option label="启用" value="启用"></el-option>
                                <el-option label="禁用" value="禁用"></el-option>
                            </el-select>
                        </el-form-item>
                    </div>

                    <!-- 第二行：人员查询和操作按钮 -->
                    <div>
                        <el-form-item label="创建人">
                            <el-input
                                v-model="searchForm.created_by"
                                placeholder="请输入创建人"
                                clearable
                                style="width: 150px;">
                            </el-input>
                        </el-form-item>

                        <el-form-item label="更新人">
                            <el-input
                                v-model="searchForm.updated_by"
                                placeholder="请输入更新人"
                                clearable
                                style="width: 150px;">
                            </el-input>
                        </el-form-item>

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
                
                <el-table-column prop="case_code" label="用例编号" width="180"></el-table-column>
                <el-table-column prop="case_name" label="用例名称" min-width="200"></el-table-column>
                <el-table-column prop="priority" label="优先级" width="100" align="center">
                    <template slot-scope="scope">
                        <el-tag :type="getPriorityType(scope.row.priority)" size="small">
                            {{ scope.row.priority }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100" align="center">
                    <template slot-scope="scope">
                        <el-tag :type="getStatusType(scope.row.status)" size="small">
                            {{ scope.row.status }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column label="步骤数" width="100" align="center">
                    <template slot-scope="scope">
                        <el-tag type="info" size="small">
                            {{ scope.row.steps ? scope.row.steps.length : 0 }} 步
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="created_by" label="创建人" width="120"></el-table-column>
                <el-table-column prop="created_at" label="创建时间" width="160">
                    <template slot-scope="scope">
                        {{ formatDateTime(scope.row.created_at) }}
                    </template>
                </el-table-column>
                <el-table-column prop="updated_by" label="更新人" width="120"></el-table-column>
                <el-table-column prop="updated_at" label="更新时间" width="160">
                    <template slot-scope="scope">
                        {{ formatDateTime(scope.row.updated_at) }}
                    </template>
                </el-table-column>

                <el-table-column label="操作" width="150" fixed="right">
                    <template slot-scope="scope">
                        <el-button type="text" size="small" @click="handleEdit(scope.row)">
                            <i class="fas fa-edit"></i>
                            编辑
                        </el-button>
                        <el-button type="text" size="small" style="color: #f56c6c;" @click="handleDelete(scope.row)">
                            <i class="fas fa-trash"></i>
                            删除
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
            
            <!-- 编辑对话框 -->
            <stable-test-case-dialog
                :visible.sync="dialogVisible"
                :data="currentRow"
                @success="handleDialogSuccess">
            </stable-test-case-dialog>

            <!-- 生成测试用例对话框 -->
            <generate-test-cases-dialog
                :visible.sync="generateDialogVisible"
                @success="handleGenerateSuccess">
            </generate-test-cases-dialog>
        </div>
    `,
    
    data() {
        return {
            loading: false,
            tableData: [],
            
            // 搜索表单
            searchForm: {
                case_code: '',
                case_name: '',
                priority: '',
                status: '',
                created_by: '',
                updated_by: ''
            },
            
            // 分页
            pagination: {
                page: 1,
                pageSize: 20,
                total: 0
            },
            
            // 对话框
            dialogVisible: false,
            generateDialogVisible: false,
            currentRow: null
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
                
                const response = await API.testCases.list(params);
                this.tableData = response.items || [];
                this.pagination.total = response.total || 0;
                
            } catch (error) {
                console.error('加载数据失败:', error);
                this.$message.error('加载数据失败: ' + (error.message || '未知错误'));
            } finally {
                this.loading = false;
            }
        },
        
        // 获取优先级类型
        getPriorityType(priority) {
            const typeMap = {
                'P0': 'danger',
                'P1': 'warning',
                'P2': 'info'
            };
            return typeMap[priority] || 'info';
        },
        
        // 获取状态类型
        getStatusType(status) {
            const typeMap = {
                '启用': 'success',
                '禁用': 'danger'
            };
            return typeMap[status] || 'info';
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
                case_code: '',
                case_name: '',
                priority: '',
                status: '',
                created_by: '',
                updated_by: ''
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
            this.currentRow = null;
            this.dialogVisible = true;
        },

        // 处理生成
        handleGen() {
            this.generateDialogVisible = true;
        },
        
        // 处理编辑
        handleEdit(row) {
            this.currentRow = row;
            this.dialogVisible = true;
        },
        

        
        // 处理删除
        handleDelete(row) {
            this.$confirm('确定要删除这个测试用例吗？', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(async () => {
                try {
                    await API.testCases.delete(row.id);
                    this.$message.success('删除成功');
                    this.loadData();
                } catch (error) {
                    console.error('删除失败:', error);
                    this.$message.error('删除失败: ' + (error.message || '未知错误'));
                }
            }).catch(() => {
                // 取消删除
            });
        },
        
        // 处理对话框成功
        handleDialogSuccess() {
            this.dialogVisible = false;
            this.loadData();
        },

        // 处理生成对话框成功
        handleGenerateSuccess() {
            this.generateDialogVisible = false;
            this.loadData();
        }
    }
});
