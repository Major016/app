/**
 * 稳定版执行集对话框组件
 */

Vue.component('stable-execution-set-dialog', {
    template: `
        <el-dialog
            :title="dialogTitle"
            :visible.sync="visible"
            width="80%"
            :close-on-click-modal="false"
            class="stable-dialog"
            @close="handleClose">
            
            <el-form 
                :model="form" 
                :rules="rules" 
                ref="executionSetForm"
                label-width="120px">
                
                <!-- 基本信息 -->
                <div class="form-section">
                    <div class="section-title">
                        <div class="section-icon">
                            <i class="fas fa-info-circle"></i>
                        </div>
                        基本信息
                    </div>
                    
                    <el-form-item label="执行集名称" prop="set_name">
                        <el-input
                            v-model="form.set_name"
                            placeholder="请输入执行集名称"
                            maxlength="200">
                        </el-input>
                    </el-form-item>
                    
                    <el-form-item label="备注" prop="remark">
                        <el-input
                            v-model="form.remark"
                            type="textarea"
                            :rows="3"
                            placeholder="请输入备注信息"
                            maxlength="500">
                        </el-input>
                    </el-form-item>
                </div>
                
                <!-- 用例选择 -->
                <div class="form-section" v-if="!isEdit">
                    <div class="section-title">
                        <div class="section-icon">
                            <i class="fas fa-list"></i>
                        </div>
                        选择用例
                    </div>
                    
                    <!-- 用例查询 -->
                    <div style="margin-bottom: 15px;">
                        <el-form :model="caseSearchForm" inline>
                            <div style="margin-bottom: 10px;">
                                <el-form-item label="用例编号">
                                    <el-input
                                        v-model="caseSearchForm.case_code"
                                        placeholder="请输入用例编号"
                                        clearable
                                        style="width: 150px;">
                                    </el-input>
                                </el-form-item>
                                <el-form-item label="用例名称">
                                    <el-input
                                        v-model="caseSearchForm.case_name"
                                        placeholder="请输入用例名称"
                                        clearable
                                        style="width: 200px;">
                                    </el-input>
                                </el-form-item>
                                <el-form-item label="优先级">
                                    <el-select
                                        v-model="caseSearchForm.priority"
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
                                        v-model="caseSearchForm.created_by"
                                        placeholder="请输入创建人"
                                        clearable
                                        style="width: 150px;">
                                    </el-input>
                                </el-form-item>
                                <el-form-item label="更新人">
                                    <el-input
                                        v-model="caseSearchForm.updated_by"
                                        placeholder="请输入更新人"
                                        clearable
                                        style="width: 150px;">
                                    </el-input>
                                </el-form-item>
                                <el-form-item>
                                    <el-button type="primary" size="small" @click="searchCases">
                                        <i class="fas fa-search"></i>
                                        查询
                                    </el-button>
                                    <el-button size="small" @click="resetCaseSearch">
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
                        @selection-change="handleCaseSelectionChange"
                        style="width: 100%"
                        max-height="300">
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
                        <el-table-column prop="status" label="状态" width="80" align="center">
                            <template slot-scope="scope">
                                <el-tag :type="scope.row.status === '启用' ? 'success' : 'danger'" size="small">
                                    {{ scope.row.status }}
                                </el-tag>
                            </template>
                        </el-table-column>
                        <el-table-column label="步骤数" width="80" align="center">
                            <template slot-scope="scope">
                                {{ scope.row.steps ? scope.row.steps.length : 0 }}
                            </template>
                        </el-table-column>
                    </el-table>
                    
                    <!-- 分页 -->
                    <div style="margin-top: 15px; text-align: right;">
                        <el-pagination
                            @size-change="handleCaseSizeChange"
                            @current-change="handleCaseCurrentChange"
                            :current-page="casePagination.page"
                            :page-sizes="[10, 20, 50]"
                            :page-size="casePagination.page_size"
                            layout="total, sizes, prev, pager, next, jumper"
                            :total="casePagination.total">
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
                </div>
            </el-form>
            
            <div slot="footer" class="dialog-footer">
                <el-button @click="handleClose">取消</el-button>
                <el-button 
                    type="primary" 
                    @click="handleSubmit"
                    :loading="loading">
                    {{ isEdit ? '更新' : '创建' }}
                </el-button>
            </div>
        </el-dialog>
    `,
    
    props: {
        visible: {
            type: Boolean,
            default: false
        },
        executionSet: {
            type: Object,
            default: null
        }
    },
    
    data() {
        return {
            loading: false,
            
            // 表单数据
            form: {
                set_name: '',
                remark: ''
            },
            
            // 表单验证规则
            rules: {
                set_name: [
                    { required: true, message: '请输入执行集名称', trigger: 'blur' },
                    { min: 1, max: 200, message: '长度在 1 到 200 个字符', trigger: 'blur' }
                ]
            },
            
            // 用例搜索
            caseSearchForm: {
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
            
            // 用例分页
            casePagination: {
                page: 1,
                page_size: 10,
                total: 0
            }
        };
    },
    
    computed: {
        isEdit() {
            return this.executionSet && this.executionSet.id;
        },
        
        dialogTitle() {
            return this.isEdit ? '编辑执行集' : '新增执行集';
        }
    },
    
    watch: {
        visible(newVal) {
            if (newVal) {
                this.initForm();
                if (!this.isEdit) {
                    this.loadAvailableCases();
                }
            }
        }
    },
    
    methods: {
        // 初始化表单
        initForm() {
            if (this.isEdit && this.executionSet) {
                this.form = {
                    set_name: this.executionSet.set_name,
                    remark: this.executionSet.remark || ''
                };
            } else {
                this.form = {
                    set_name: '',
                    remark: ''
                };
                this.selectedCases = [];
            }
            
            // 清除表单验证
            this.$nextTick(() => {
                if (this.$refs.executionSetForm) {
                    this.$refs.executionSetForm.clearValidate();
                }
            });
        },
        
        // 加载可选用例
        async loadAvailableCases() {
            try {
                const params = {
                    ...this.caseSearchForm,
                    status: '启用', // 只显示启用的用例
                    page: this.casePagination.page,
                    page_size: this.casePagination.page_size
                };
                
                const response = await API.testCases.list(params);
                this.availableCases = response.items || [];
                this.casePagination.total = response.total || 0;
                
            } catch (error) {
                console.error('加载用例失败:', error);
                this.$message.error('加载用例失败');
            }
        },
        
        // 搜索用例
        searchCases() {
            this.casePagination.page = 1;
            this.loadAvailableCases();
        },
        
        // 重置用例搜索
        resetCaseSearch() {
            this.caseSearchForm = {
                case_code: '',
                case_name: '',
                priority: '',
                created_by: '',
                updated_by: ''
            };
            this.casePagination.page = 1;
            this.loadAvailableCases();
        },
        
        // 用例选择变化
        handleCaseSelectionChange(selection) {
            // 合并已选用例，避免重复
            const existingIds = this.selectedCases.map(c => c.id);
            const newCases = selection.filter(c => !existingIds.includes(c.id));
            this.selectedCases = [...this.selectedCases, ...newCases];
        },
        
        // 移除已选用例
        removeSelectedCase(testCase) {
            const index = this.selectedCases.findIndex(c => c.id === testCase.id);
            if (index > -1) {
                this.selectedCases.splice(index, 1);
            }
        },
        
        // 用例分页
        handleCaseSizeChange(val) {
            this.casePagination.page_size = val;
            this.casePagination.page = 1;
            this.loadAvailableCases();
        },
        
        handleCaseCurrentChange(val) {
            this.casePagination.page = val;
            this.loadAvailableCases();
        },
        
        // 获取优先级类型
        getPriorityType(priority) {
            const types = {
                'P0': 'danger',
                'P1': 'warning',
                'P2': 'info'
            };
            return types[priority] || 'info';
        },
        
        // 提交表单
        async handleSubmit() {
            try {
                await this.$refs.executionSetForm.validate();
                
                if (!this.isEdit && this.selectedCases.length === 0) {
                    this.$message.warning('请至少选择一个用例');
                    return;
                }
                
                this.loading = true;
                
                if (this.isEdit) {
                    // 更新执行集
                    await API.executionSets.update(this.executionSet.id, this.form);
                    this.$message.success('执行集更新成功');
                } else {
                    // 创建执行集
                    const createData = {
                        ...this.form,
                        status: '停止中', // 默认状态为停止中
                        case_ids: this.selectedCases.map(c => c.id)
                    };
                    await API.executionSets.create(createData);
                    this.$message.success('执行集创建成功');
                }
                
                this.$emit('success');
                this.handleClose();
                
            } catch (error) {
                console.error('操作失败:', error);
                this.$message.error(error.message || '操作失败');
            } finally {
                this.loading = false;
            }
        },
        
        // 关闭对话框
        handleClose() {
            this.$emit('update:visible', false);
        }
    }
});
