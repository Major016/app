/**
 * 稳定版用户对话框组件
 */

Vue.component('stable-user-dialog', {
    template: `
        <el-dialog
            :title="dialogTitle"
            :visible.sync="visible"
            width="600px"
            :close-on-click-modal="false"
            class="stable-dialog"
            @close="handleClose">
            
            <el-form 
                :model="form" 
                :rules="rules" 
                ref="userForm"
                label-width="120px">
                
                <!-- 基本信息 -->
                <div class="form-section">
                    <div class="section-title">
                        <div class="section-icon">
                            <i class="fas fa-user"></i>
                        </div>
                        基本信息
                    </div>
                    
                    <el-row :gutter="20">
                        <el-col :span="12">
                            <el-form-item label="用户名" prop="username">
                                <el-input
                                    v-model="form.username"
                                    placeholder="请输入用户名"
                                    :disabled="isEdit"
                                    maxlength="60">
                                </el-input>
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="组织机构" prop="organization">
                                <el-input
                                    v-model="form.organization"
                                    placeholder="请输入组织机构"
                                    maxlength="200">
                                </el-input>
                            </el-form-item>
                        </el-col>
                    </el-row>
                    
                    <el-row :gutter="20">
                        <el-col :span="12">
                            <el-form-item label="角色" prop="role">
                                <el-select
                                    v-model="form.role"
                                    placeholder="请选择角色"
                                    style="width: 100%;">
                                    <el-option label="管理员" value="管理员"></el-option>
                                    <el-option label="普通用户" value="普通用户"></el-option>
                                </el-select>
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="状态" prop="status">
                                <el-select
                                    v-model="form.status"
                                    placeholder="请选择状态"
                                    style="width: 100%;">
                                    <el-option label="在职" value="在职"></el-option>
                                    <el-option label="离职" value="离职"></el-option>
                                </el-select>
                            </el-form-item>
                        </el-col>
                    </el-row>
                </div>
                
                <!-- 初始密码说明 -->
                <div class="form-section" v-if="!isEdit">
                    <div class="section-title">
                        <div class="section-icon">
                            <i class="fas fa-key"></i>
                        </div>
                        初始密码
                    </div>

                    <el-alert
                        title="系统将自动为新用户设置初始密码：123@qaz"
                        type="info"
                        :closable="false"
                        show-icon>
                    </el-alert>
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
        user: {
            type: Object,
            default: null
        }
    },
    
    data() {
        return {
            loading: false,
            
            // 表单数据
            form: {
                username: '',
                organization: '',
                role: '普通用户',
                status: '在职'
            },
            
            // 表单验证规则
            rules: {
                username: [
                    { required: true, message: '请输入用户名', trigger: 'blur' },
                    { min: 1, max: 60, message: '长度在 1 到 60 个字符', trigger: 'blur' },
                    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
                ],
                organization: [
                    { required: true, message: '请输入组织机构', trigger: 'blur' },
                    { min: 1, max: 200, message: '长度在 1 到 200 个字符', trigger: 'blur' }
                ],
                role: [
                    { required: true, message: '请选择角色', trigger: 'change' }
                ],
                status: [
                    { required: true, message: '请选择状态', trigger: 'change' }
                ]
            }
        };
    },
    
    computed: {
        isEdit() {
            return this.user && this.user.id;
        },
        
        dialogTitle() {
            return this.isEdit ? '编辑用户' : '新增用户';
        }
    },
    
    watch: {
        visible(newVal) {
            if (newVal) {
                this.initForm();
            }
        }
    },
    
    methods: {
        // 初始化表单
        initForm() {
            if (this.isEdit && this.user) {
                this.form = {
                    username: this.user.username,
                    organization: this.user.organization || '',
                    role: this.user.role || '普通用户',
                    status: this.user.status || '在职'
                };
            } else {
                this.form = {
                    username: '',
                    organization: '',
                    role: '普通用户',
                    status: '在职'
                };
            }
            
            // 清除表单验证
            this.$nextTick(() => {
                if (this.$refs.userForm) {
                    this.$refs.userForm.clearValidate();
                }
            });
        },
        
        // 提交表单
        async handleSubmit() {
            try {
                await this.$refs.userForm.validate();
                
                this.loading = true;
                
                if (this.isEdit) {
                    // 更新用户
                    const updateData = {
                        organization: this.form.organization,
                        role: this.form.role,
                        status: this.form.status
                    };
                    await API.users.update(this.user.id, updateData);
                    this.$message.success('用户更新成功');
                } else {
                    // 创建用户
                    const createData = {
                        username: this.form.username,
                        organization: this.form.organization,
                        role: this.form.role,
                        status: this.form.status,
                        password: '123@qaz'  // 系统默认初始密码
                    };
                    await API.users.create(createData);
                    this.$message.success('用户创建成功！初始密码为：123@qaz');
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
