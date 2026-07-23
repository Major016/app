/**
 * 稳定版添加用例对话框组件
 */

Vue.component('stable-add-cases-dialog', {
    template: `
        <el-dialog
            title="添加用例"
            :visible.sync="visible"
            width="80%"
            :close-on-click-modal="false"
            class="stable-dialog"
            @close="handleClose">
            
            <!-- 查询表单 -->
            <div style="background: #f8fafc; padding: 20px; border-radius: 8px; margin-bottom: 20px;">
                <el-form :model="searchForm" inline>
                    <div style="margin-bottom: 10px;">
                        <el-form-item label="用例编号">
                            <el-input
                                v-model="searchForm.case_code"
                                placeholder="请输入用例编号"
                                clearable
                                style="width: 150px;">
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
                                style="width: 100px;">
                                <el-option label="P0" value="P0"></el-option>
                                <el-option label="P1" value="P1"></el-option>
                                <el-option label="P2" value="P2"></el-option>
                            </el-select>
                        </el-form-item>
                    </div>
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
            
            <!-- 用例列表 -->
            <el-table
                :data="availableCases"
                @selection-change="handleSelectionChange"
                v-loading="loading"
                border
                stripe
                style="width: 100%"
                max-height="400">
                <el-table-column type="selection" width="55"></el-table-column>
                <el-table-column prop="case_code" label="用例编号" width="150"></el-table-column>
                <el-table-column prop="case_name" label="用例名称" min-width="200"></el-table-column>
                <el-table-column prop="priority" label="优先级" width="80" align="center">
                    <template slot-scope="scope">
                        <el-tag :type="getPriorityType(scope.row.priority)" size="small">
                            {{ scope.row.priority }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="created_by" label="创建人" width="120"></el-table-column>
                <el-table-column prop="updated_by" label="更新人" width="120"></el-table-column>
            </el-table>
            
            <!-- 分页 -->
            <div style="margin-top: 15px; text-align: right;">
                <el-pagination
                    @size-change="handleSizeChange"
                    @current-change="handleCurrentChange"
                    :current-page="pagination.page"
                    :page-sizes="[10, 20, 50, 100]"
                    :page-size="pagination.page_size"
                    layout="total, sizes, prev, pager, next, jumper"
                    :total="pagination.total">
                </el-pagination>
            </div>
            
            <!-- 已选用例 -->
            <div style="margin-top: 20px;" v-if="selectedCases.length > 0">
                <h5>已选用例 ({{ selectedCases.length }})</h5>
                <el-tag
                    v-for="testCase in selectedCases"
                    :key="testCase.id"
                    closable
                    @close="removeSelectedCase(testCase)"
                    style="margin-right: 10px; margin-bottom: 10px;">
                    {{ testCase.case_code }} - {{ testCase.case_name }}
                </el-tag>
            </div>
            
            <div slot="footer" class="dialog-footer">
                <el-button @click="handleClose">取消</el-button>
                <el-button 
                    type="primary" 
                    @click="handleConfirm"
                    :disabled="selectedCases.length === 0"
                    :loading="confirmLoading">
                    确定添加 ({{ selectedCases.length }})
                </el-button>
            </div>
        </el-dialog>
    `,
    
    props: {
        visible: {
            type: Boolean,
            default: false
        },
        executionSetId: {
            type: Number,
            required: true
        }
    },
    
    data() {
        return {
            loading: false,
            confirmLoading: false,
            
            // 搜索表单
            searchForm: {
                case_code: '',
                case_name: '',
                priority: '',
                created_by: '',
                updated_by: ''
            },
            
            // 可选用例列表
            availableCases: [],
            
            // 已选用例
            selectedCases: [],
            
            // 分页
            pagination: {
                page: 1,
                page_size: 20,
                total: 0
            }
        };
    },
    
    watch: {
        visible(newVal) {
            if (newVal) {
                this.loadAvailableCases();
                this.selectedCases = [];
            }
        }
    },
    
    methods: {
        // 加载可选用例
        async loadAvailableCases() {
            try {
                this.loading = true;
                const params = {
                    ...this.searchForm,
                    status: '启用', // 只显示启用的用例
                    page: this.pagination.page,
                    page_size: this.pagination.page_size
                };
                
                const response = await API.testCases.list(params);
                this.availableCases = response.items || [];
                this.pagination.total = response.total || 0;
                
            } catch (error) {
                console.error('加载用例失败:', error);
                this.$message.error('加载用例失败');
            } finally {
                this.loading = false;
            }
        },
        
        // 搜索用例
        handleSearch() {
            this.pagination.page = 1;
            this.loadAvailableCases();
        },
        
        // 重置搜索
        handleReset() {
            this.searchForm = {
                case_code: '',
                case_name: '',
                priority: '',
                created_by: '',
                updated_by: ''
            };
            this.pagination.page = 1;
            this.loadAvailableCases();
        },
        
        // 选择变化
        handleSelectionChange(selection) {
            this.selectedCases = selection;
        },
        
        // 移除已选用例
        removeSelectedCase(testCase) {
            const index = this.selectedCases.findIndex(c => c.id === testCase.id);
            if (index > -1) {
                this.selectedCases.splice(index, 1);
            }
        },
        
        // 分页
        handleSizeChange(val) {
            this.pagination.page_size = val;
            this.pagination.page = 1;
            this.loadAvailableCases();
        },
        
        handleCurrentChange(val) {
            this.pagination.page = val;
            this.loadAvailableCases();
        },
        
        // 确定添加
        async handleConfirm() {
            if (this.selectedCases.length === 0) {
                this.$message.warning('请至少选择一个用例');
                return;
            }
            
            try {
                this.confirmLoading = true;
                
                const caseIds = this.selectedCases.map(c => c.id);
                await API.executionSets.addCases(this.executionSetId, { case_ids: caseIds });
                
                this.$message.success(`成功添加 ${this.selectedCases.length} 个用例`);
                this.$emit('success');
                this.handleClose();
                
            } catch (error) {
                console.error('添加用例失败:', error);
                this.$message.error(error.message || '添加用例失败');
            } finally {
                this.confirmLoading = false;
            }
        },
        
        // 关闭对话框
        handleClose() {
            this.$emit('update:visible', false);
        },
        
        // 获取优先级类型
        getPriorityType(priority) {
            const types = {
                'P0': 'danger',
                'P1': 'warning',
                'P2': 'info'
            };
            return types[priority] || 'info';
        }
    }
});
