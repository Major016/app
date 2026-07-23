/**
 * 稳定版执行集管理页面组件
 */

Vue.component('stable-execution-sets-page', {
    template: `
        <div class="content-card">
            <!-- 调试信息 -->
            <div v-if="debugMode" style="background: #f0f0f0; padding: 10px; margin-bottom: 10px; font-size: 12px;">
                <p>组件状态: {{ componentStatus }}</p>
                <p>API对象: {{ apiStatus }}</p>
                <p>数据加载状态: {{ loading ? '加载中' : '已完成' }}</p>
                <p>表格数据数量: {{ tableData.length }}</p>
            </div>

            <div style="margin-bottom: 20px; display: flex; justify-content: space-between; align-items: center;">
                <h4 style="margin: 0; color: #374151;">
                    <i class="fas fa-play-circle" style="margin-right: 8px; color: #667eea;"></i>
                    执行集管理
                </h4>
                <div>
                    <el-button size="mini" @click="toggleDebug" style="margin-right: 10px;">
                        {{ debugMode ? '关闭调试' : '开启调试' }}
                    </el-button>
                    <el-button type="primary" @click="handleAdd">
                        <i class="fas fa-plus"></i>
                        新增执行集
                    </el-button>
                </div>
            </div>
            
            <!-- 查询表单 -->
            <el-form :model="searchForm" inline style="margin-bottom: 20px;">
                <el-form-item label="执行集名称">
                    <el-input
                        v-model="searchForm.set_name"
                        placeholder="请输入执行集名称"
                        clearable
                        style="width: 200px;">
                    </el-input>
                </el-form-item>
                
                <el-form-item label="执行状态">
                    <el-select
                        v-model="searchForm.status"
                        placeholder="请选择执行状态"
                        clearable
                        style="width: 150px;">
                        <el-option label="停止中" value="停止中"></el-option>
                        <el-option label="执行中" value="执行中"></el-option>
                    </el-select>
                </el-form-item>

                <el-form-item label="创建人">
                    <el-input
                        v-model="searchForm.created_by"
                        placeholder="请输入创建人"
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
            </el-form>
            
            <!-- 数据表格 -->
            <el-table
                :data="tableData"
                v-loading="loading"
                border
                stripe
                style="width: 100%;">
                
                <el-table-column prop="set_name" label="执行集名称" min-width="200"></el-table-column>

                <el-table-column label="执行状态" width="120" align="center">
                    <template slot-scope="scope">
                        <div style="display: flex; align-items: center; justify-content: center;">
                            <i :class="getStatusIcon(scope.row.status)" :style="getStatusIconStyle(scope.row.status)"></i>
                            <span style="margin-left: 5px;">{{ scope.row.status }}</span>
                        </div>
                    </template>
                </el-table-column>

                <el-table-column label="执行结果" width="250" align="center">
                    <template slot-scope="scope">
                        <div style="width: 100%; padding: 0 10px;">
                            <!-- 统计信息显示 -->
                            <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 3px;">
                                <span style="font-size: 11px; color: #666;">
                                    总计: {{ scope.row.execution_result ? scope.row.execution_result.total : 0 }}
                                </span>
                                <span style="font-size: 11px; color: #67c23a;">
                                    成功: {{ scope.row.execution_result ? scope.row.execution_result.success : 0 }}
                                </span>
                            </div>
                            <!-- 5状态进度条 -->
                            <div style="width: 100%; height: 10px; background-color: #f0f0f0; border-radius: 5px; overflow: hidden; position: relative;">
                                <div style="height: 100%; display: flex;">
                                    <!-- 未执行 -->
                                    <div
                                        v-if="getProgressWidth('not_executed', scope.row.execution_result) > 0"
                                        :style="{width: getProgressWidth('not_executed', scope.row.execution_result) + '%'}"
                                        style="background-color: #909399;"
                                        :title="'未执行: ' + (scope.row.execution_result ? scope.row.execution_result.not_executed : 0) + ' (' + (scope.row.execution_result ? scope.row.execution_result.not_executed_rate : 0) + '%)'">
                                    </div>
                                    <!-- 排队中 -->
                                    <div
                                        v-if="getProgressWidth('queued', scope.row.execution_result) > 0"
                                        :style="{width: getProgressWidth('queued', scope.row.execution_result) + '%'}"
                                        style="background-color: #E6A23C;"
                                        :title="'排队中: ' + (scope.row.execution_result ? scope.row.execution_result.queued : 0) + ' (' + (scope.row.execution_result ? scope.row.execution_result.queued_rate : 0) + '%)'">
                                    </div>
                                    <!-- 执行中 -->
                                    <div
                                        v-if="getProgressWidth('executing', scope.row.execution_result) > 0"
                                        :style="{width: getProgressWidth('executing', scope.row.execution_result) + '%'}"
                                        style="background-color: #409EFF;"
                                        :title="'执行中: ' + (scope.row.execution_result ? scope.row.execution_result.executing : 0) + ' (' + (scope.row.execution_result ? scope.row.execution_result.executing_rate : 0) + '%)'">
                                    </div>
                                    <!-- 执行成功 -->
                                    <div
                                        v-if="getProgressWidth('success', scope.row.execution_result) > 0"
                                        :style="{width: getProgressWidth('success', scope.row.execution_result) + '%'}"
                                        style="background-color: #67C23A;"
                                        :title="'执行成功: ' + (scope.row.execution_result ? scope.row.execution_result.success : 0) + ' (' + (scope.row.execution_result ? scope.row.execution_result.success_rate : 0) + '%)'">
                                    </div>
                                    <!-- 执行失败 -->
                                    <div
                                        v-if="getProgressWidth('failed', scope.row.execution_result) > 0"
                                        :style="{width: getProgressWidth('failed', scope.row.execution_result) + '%'}"
                                        style="background-color: #F56C6C;"
                                        :title="'执行失败: ' + (scope.row.execution_result ? scope.row.execution_result.failed : 0) + ' (' + (scope.row.execution_result ? scope.row.execution_result.failed_rate : 0) + '%)'">
                                    </div>
                                </div>
                            </div>
                            <!-- 状态图例 -->
                            <div style="display: flex; justify-content: center; margin-top: 2px; font-size: 10px;">
                                <span style="color: #909399;">●</span>
                                <span style="color: #E6A23C;">●</span>
                                <span style="color: #409EFF;">●</span>
                                <span style="color: #67C23A;">●</span>
                                <span style="color: #F56C6C;">●</span>
                            </div>
                        </div>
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

                <el-table-column label="操作" width="200" fixed="right">
                    <template slot-scope="scope">
                        <el-button type="text" size="small" @click="handleExecute(scope.row)">
                            <i class="fas fa-sign-in-alt"></i>
                            进入
                        </el-button>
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

            <!-- 执行集对话框 -->
            <stable-execution-set-dialog
                :visible.sync="dialogVisible"
                :execution-set="currentExecutionSet"
                @success="handleDialogSuccess">
            </stable-execution-set-dialog>
        </div>
    `,
    
    data() {
        return {
            loading: false,
            tableData: [],
            debugMode: false,

            // 搜索表单
            searchForm: {
                set_name: '',
                status: '',
                created_by: ''
            },
            
            // 分页
            pagination: {
                page: 1,
                pageSize: 20,
                total: 0
            },

            // 对话框
            dialogVisible: false,
            currentExecutionSet: null
        };
    },
    
    created() {
        console.log('执行集列表组件创建');
        try {
            this.loadData();
        } catch (error) {
            console.error('组件创建时加载数据失败:', error);
        }
    },

    mounted() {
        console.log('执行集列表组件挂载');
        // 在组件挂载后设置监听器，确保父组件引用正确
        try {
            this.setupVisibilityWatcher();
        } catch (error) {
            console.error('设置监听器失败:', error);
        }
    },

    beforeDestroy() {
        // 组件销毁时的清理工作
        console.log('执行集列表组件销毁');
    },

    computed: {
        componentStatus() {
            return '正常';
        },

        apiStatus() {
            if (typeof API === 'undefined') {
                return 'API未定义';
            }
            if (!API.executionSets) {
                return 'executionSets API未定义';
            }
            if (!API.executionSets.list) {
                return 'executionSets.list方法未定义';
            }
            return 'API正常';
        }
    },

    methods: {
        // 切换调试模式
        toggleDebug() {
            this.debugMode = !this.debugMode;
            console.log('调试模式:', this.debugMode ? '开启' : '关闭');
        },
        // 加载数据
        async loadData() {
            try {
                console.log('开始加载执行集数据...');
                this.loading = true;

                const params = {
                    ...this.searchForm,
                    page: this.pagination.page,
                    page_size: this.pagination.pageSize
                };

                console.log('请求参数:', params);
                console.log('API对象:', API);
                console.log('executionSets API:', API.executionSets);

                if (!API || !API.executionSets || !API.executionSets.list) {
                    throw new Error('API配置错误：executionSets.list方法不存在');
                }

                const response = await API.executionSets.list(params);
                console.log('API响应:', response);

                this.tableData = response.items || [];
                this.pagination.total = response.total || 0;

                console.log('数据加载完成，记录数:', this.tableData.length);

            } catch (error) {
                console.error('加载数据失败:', error);
                console.error('错误详情:', {
                    message: error.message,
                    stack: error.stack,
                    response: error.response
                });

                // 设置默认数据，避免页面白板
                this.tableData = [];
                this.pagination.total = 0;

                this.$message.error('加载数据失败: ' + (error.message || '未知错误'));
            } finally {
                this.loading = false;
                console.log('数据加载流程结束');
            }
        },
        
        // 获取状态类型
        getStatusType(status) {
            const typeMap = {
                '执行中': 'warning',
                '停止中': 'success'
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
                set_name: '',
                status: ''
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
            this.currentExecutionSet = null;
            this.dialogVisible = true;
        },

        // 处理编辑
        handleEdit(row) {
            this.currentExecutionSet = { ...row };
            this.dialogVisible = true;
        },
        
        // 处理进入 - 跳转到执行用例页面
        handleExecute(row) {
            // 跳转到执行用例页面
            // 由于当前是单页应用，我们可以通过事件通知父组件切换页面
            this.$emit('navigate-to-execution', row);
        },
        
        // 处理添加用例
        handleAddCases(row) {
            this.$message.info('添加用例功能开发中...');
        },
        
        // 处理删除
        handleDelete(row) {
            // 校验执行状态
            if (row.status === '执行中' || row.status === '停止中') {
                this.$message.warning('当前执行集正处于执行中或停止中，请稍后操作！');
                return;
            }

            this.$confirm('确定删除该执行集及其关联的所有用例和历史执行结果吗？', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(async () => {
                try {
                    await API.executionSets.delete(row.id);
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

        // 对话框成功回调
        handleDialogSuccess() {
            this.loadData();
        },

        // 获取状态图标
        getStatusIcon(status) {
            const icons = {
                '已停止': 'fas fa-stop-circle',
                '执行中': 'fas fa-play-circle fa-spin',
                '停止中': 'fas fa-pause-circle fa-spin'
            };
            return icons[status] || 'fas fa-question-circle';
        },

        // 获取状态图标样式
        getStatusIconStyle(status) {
            const styles = {
                '已停止': 'color: #909399;',
                '执行中': 'color: #67c23a; animation: spin 2s linear infinite;',
                '停止中': 'color: #e6a23c; animation: spin 2s linear infinite;'
            };
            return styles[status] || 'color: #909399;';
        },

        // 获取进度条宽度百分比
        getProgressWidth(type, executionResult) {
            if (!executionResult || executionResult.total === 0) {
                return 0;
            }

            switch (type) {
                case 'not_executed':
                    return executionResult.not_executed_rate || 0;
                case 'queued':
                    return executionResult.queued_rate || 0;
                case 'executing':
                    return executionResult.executing_rate || 0;
                case 'success':
                    return executionResult.success_rate || 0;
                case 'failed':
                    return executionResult.failed_rate || 0;
                default:
                    return 0;
            }
        },

        // 获取进度条样式（保留兼容性）
        getProgressStyle(type, stats) {
            if (!stats || stats.total === 0) {
                return 'width: 0%;';
            }

            let percentage = 0;
            switch (type) {
                case 'success':
                    percentage = (stats.success / stats.total) * 100;
                    break;
                case 'failed':
                    percentage = (stats.failed / stats.total) * 100;
                    break;
                case 'pending':
                    percentage = (stats.pending / stats.total) * 100;
                    break;
            }

            return `width: ${percentage}%;`;
        },

        // 更新重置方法
        handleReset() {
            this.searchForm = {
                set_name: '',
                status: '',
                created_by: ''
            };
            this.pagination.page = 1;
            this.loadData();
        },

        // 设置页面可见性监听器
        setupVisibilityWatcher() {
            try {
                // 监听父组件的 currentExecutionSet 变化
                if (this.$parent && this.$parent.$watch) {
                    this.$parent.$watch('currentExecutionSet', (newVal, oldVal) => {
                        // 当从执行用例页面返回到执行集列表时刷新数据
                        if (newVal === null && oldVal !== null) {
                            console.log('从执行用例页面返回，刷新执行集列表数据');
                            // 延迟一下再刷新，确保页面切换完成
                            setTimeout(() => {
                                this.loadData();
                            }, 100);
                        }
                    });
                } else {
                    console.warn('无法设置监听器，父组件不存在');
                }
            } catch (error) {
                console.error('设置页面可见性监听器失败:', error);
            }
        },

        // 手动刷新数据（供外部调用）
        refreshData() {
            console.log('手动刷新执行集列表数据');
            this.loadData();
        }
    }
});
