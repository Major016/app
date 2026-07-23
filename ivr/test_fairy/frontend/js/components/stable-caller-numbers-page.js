// 主叫号码管理页面组件
Vue.component('stable-caller-numbers-page', {
    template: `
        <div class="content-card">
            <div style="margin-bottom: 20px; display: flex; justify-content: space-between; align-items: center;">
                <h4 style="margin: 0; color: #374151;">
                    <i class="fas fa-phone" style="margin-right: 8px; color: #667eea;"></i>
                    主叫号码管理
                </h4>
                <el-button type="primary" @click="handleAdd">
                    <i class="fas fa-plus"></i>
                    新增号码
                </el-button>
            </div>

            <!-- 查询表单 -->
            <div style="background: #f8fafc; padding: 20px; border-radius: 8px; margin-bottom: 20px;">
                <el-form :model="queryForm" inline>
                    <!-- 第一行：基本查询条件 -->
                    <div style="margin-bottom: 15px;">
                        <el-form-item label="号码">
                            <el-input
                                v-model="queryForm.number"
                                placeholder="请输入号码"
                                clearable
                                style="width: 180px;">
                            </el-input>
                        </el-form-item>

                        <el-form-item label="SIP域">
                            <el-input
                                v-model="queryForm.domain"
                                placeholder="请输入SIP域"
                                clearable
                                style="width: 200px;">
                            </el-input>
                        </el-form-item>

                        <el-form-item label="SIP代理">
                            <el-input
                                v-model="queryForm.proxy"
                                placeholder="请输入SIP代理"
                                clearable
                                style="width: 200px;">
                            </el-input>
                        </el-form-item>

                        <el-form-item label="状态">
                            <el-select
                                v-model="queryForm.status"
                                placeholder="请选择状态"
                                clearable
                                style="width: 120px;">
                                <el-option label="启用" :value="1"></el-option>
                                <el-option label="禁用" :value="0"></el-option>
                            </el-select>
                        </el-form-item>
                    </div>

                    <!-- 第二行：操作按钮 -->
                    <div>
                        <el-form-item>
                            <el-button type="primary" @click="handleQuery" :loading="loading">
                                <i class="fas fa-search"></i>
                                查询
                            </el-button>
                            <el-button @click="handleReset">
                                <i class="fas fa-redo"></i>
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
                style="width: 100%">
                    
                    <el-table-column prop="number" label="号码" width="150" show-overflow-tooltip></el-table-column>
                    <el-table-column prop="domain" label="SIP域" width="200" show-overflow-tooltip></el-table-column>
                    <el-table-column prop="proxy" label="SIP代理" width="200" show-overflow-tooltip>
                        <template slot-scope="scope">
                            {{ scope.row.proxy || '-' }}
                        </template>
                    </el-table-column>
                    <el-table-column prop="status" label="状态" width="100" align="center">
                        <template slot-scope="scope">
                            <el-tag :type="scope.row.status_value === 1 ? 'success' : 'danger'" size="small">
                                {{ scope.row.status }}
                            </el-tag>
                        </template>
                    </el-table-column>
                    <el-table-column prop="remark" label="描述" min-width="200" show-overflow-tooltip>
                        <template slot-scope="scope">
                            {{ scope.row.remark || '-' }}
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

            <!-- 新增/编辑对话框 -->
            <el-dialog 
                :title="dialogTitle" 
                :visible.sync="dialogVisible" 
                width="600px"
                :close-on-click-modal="false"
                @close="handleDialogClose">
                
                <el-form 
                    :model="formData" 
                    :rules="formRules" 
                    ref="callerNumberForm" 
                    label-width="100px">
                    
                    <el-form-item label="号码" prop="number">
                        <el-input 
                            v-model="formData.number" 
                            placeholder="请输入号码"
                            maxlength="20"
                            show-word-limit>
                        </el-input>
                    </el-form-item>
                    
                    <el-form-item label="密码" prop="passwd">
                        <el-input
                            v-model="formData.passwd"
                            type="password"
                            placeholder="请输入SIP认证密码"
                            show-password>
                        </el-input>
                        <div class="form-tip">SIP服务器认证密码，支持明文显示和编辑</div>
                    </el-form-item>
                    
                    <el-form-item label="SIP域" prop="domain">
                        <el-input 
                            v-model="formData.domain" 
                            placeholder="请输入SIP域"
                            maxlength="255"
                            show-word-limit>
                        </el-input>
                    </el-form-item>
                    
                    <el-form-item label="SIP代理" prop="proxy">
                        <el-input 
                            v-model="formData.proxy" 
                            placeholder="请输入SIP代理（可选）"
                            maxlength="255"
                            show-word-limit>
                        </el-input>
                    </el-form-item>
                    
                    <el-form-item label="状态" prop="status">
                        <el-radio-group v-model="formData.status">
                            <el-radio :label="1">启用</el-radio>
                            <el-radio :label="0">禁用</el-radio>
                        </el-radio-group>
                    </el-form-item>
                    
                    <el-form-item label="描述" prop="remark">
                        <el-input 
                            v-model="formData.remark" 
                            type="textarea" 
                            :rows="3"
                            placeholder="请输入描述（可选）"
                            maxlength="255"
                            show-word-limit>
                        </el-input>
                    </el-form-item>
                </el-form>

                <div slot="footer" class="dialog-footer">
                    <el-button @click="dialogVisible = false">取消</el-button>
                    <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
                        {{ isEdit ? '更新' : '创建' }}
                    </el-button>
                </div>
            </el-dialog>
        </div>
    `,
    data() {
        return {
            loading: false,
            submitLoading: false,
            dialogVisible: false,
            isEdit: false,
            dialogTitle: '新增主叫号码',
            
            // 查询表单
            queryForm: {
                number: '',
                domain: '',
                proxy: '',
                status: null
            },
            
            // 表格数据
            tableData: [],
            
            // 分页
            pagination: {
                page: 1,
                pageSize: 10,
                total: 0
            },
            
            // 表单数据
            formData: {
                id: null,
                number: '',
                passwd: '',
                domain: '',
                proxy: '',
                status: 1,
                remark: ''
            },
            
            // 表单验证规则
            formRules: {
                number: [
                    { required: true, message: '请输入号码', trigger: 'blur' },
                    { max: 20, message: '号码长度不能超过20位', trigger: 'blur' }
                ],
                passwd: [
                    { required: true, message: '请输入密码', trigger: 'blur' }
                ],
                domain: [
                    { required: true, message: '请输入SIP域', trigger: 'blur' },
                    { max: 255, message: 'SIP域长度不能超过255位', trigger: 'blur' }
                ],
                proxy: [
                    { max: 255, message: 'SIP代理长度不能超过255位', trigger: 'blur' }
                ],
                remark: [
                    { max: 255, message: '描述长度不能超过255位', trigger: 'blur' }
                ]
            }
        };
    },
    
    mounted() {
        this.loadData();
    },
    
    methods: {
        // 加载数据
        async loadData() {
            this.loading = true;
            try {
                const params = {
                    page: this.pagination.page,
                    page_size: this.pagination.pageSize,
                    ...this.queryForm
                };
                
                // 过滤空值
                Object.keys(params).forEach(key => {
                    if (params[key] === '' || params[key] === null) {
                        delete params[key];
                    }
                });
                
                const response = await API.callerNumbers.list(params);

                this.tableData = response.items || [];
                this.pagination.total = response.total || 0;

            } catch (error) {
                console.error('加载数据失败:', error);
                this.$message.error('获取数据失败: ' + (error.message || '未知错误'));
            } finally {
                this.loading = false;
            }
        },
        
        // 查询
        handleQuery() {
            this.pagination.page = 1;
            this.loadData();
        },
        
        // 重置
        handleReset() {
            this.queryForm = {
                number: '',
                domain: '',
                proxy: '',
                status: null
            };
            this.pagination.page = 1;
            this.loadData();
        },
        
        // 新增
        handleAdd() {
            this.isEdit = false;
            this.dialogTitle = '新增主叫号码';
            this.formData = {
                id: null,
                number: '',
                passwd: '',
                domain: '',
                proxy: '',
                status: 1,
                remark: ''
            };
            this.dialogVisible = true;
            this.$nextTick(() => {
                this.$refs.callerNumberForm && this.$refs.callerNumberForm.clearValidate();
            });
        },
        
        // 编辑
        async handleEdit(row) {
            this.isEdit = true;
            this.dialogTitle = '编辑主叫号码';
            this.formData = {
                id: row.id,
                number: row.number,
                passwd: row.passwd || '', // 显示实际密码
                domain: row.domain,
                proxy: row.proxy || '',
                status: row.status_value,
                remark: row.remark || ''
            };
            this.dialogVisible = true;
            this.$nextTick(() => {
                this.$refs.callerNumberForm && this.$refs.callerNumberForm.clearValidate();
            });
        },
        
        // 删除
        handleDelete(row) {
            this.$confirm(`确定要删除号码"${row.number}"吗？`, '确认删除', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(async () => {
                try {
                    await API.callerNumbers.delete(row.id);
                    this.$message.success('删除成功');
                    this.loadData();
                } catch (error) {
                    console.error('删除失败:', error);
                    this.$message.error('删除失败: ' + (error.message || '未知错误'));
                }
            }).catch(() => {
                // 用户取消删除
            });
        },
        
        // 提交表单
        handleSubmit() {
            this.$refs.callerNumberForm.validate(async (valid) => {
                if (!valid) return;
                
                this.submitLoading = true;
                try {
                    if (this.isEdit) {
                        await API.callerNumbers.update(this.formData.id, this.formData);
                    } else {
                        await API.callerNumbers.create(this.formData);
                    }

                    this.$message.success(this.isEdit ? '更新成功' : '创建成功');
                    this.dialogVisible = false;
                    this.loadData();
                } catch (error) {
                    console.error('提交失败:', error);
                    this.$message.error((this.isEdit ? '更新失败' : '创建失败') + ': ' + (error.message || '未知错误'));
                } finally {
                    this.submitLoading = false;
                }
            });
        },
        
        // 对话框关闭
        handleDialogClose() {
            this.$refs.callerNumberForm && this.$refs.callerNumberForm.resetFields();
        },
        
        // 分页大小改变
        handleSizeChange(val) {
            this.pagination.pageSize = val;
            this.pagination.page = 1;
            this.loadData();
        },
        
        // 当前页改变
        handleCurrentChange(val) {
            this.pagination.page = val;
            this.loadData();
        }
    }
});
