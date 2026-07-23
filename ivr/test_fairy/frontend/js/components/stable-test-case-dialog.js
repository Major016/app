/**
 * 稳定版测试用例编辑对话框组件
 */

Vue.component('stable-test-case-dialog', {
    template: `
        <el-dialog
            :title="isEdit ? '编辑测试用例' : '新增测试用例'"
            :visible.sync="dialogVisible"
            width="1400px"
            :close-on-click-modal="false"
            custom-class="stable-dialog"
            @close="handleClose">
            
            <el-form 
                :model="form" 
                :rules="rules" 
                ref="form" 
                label-width="120px">
                
                <!-- 基本信息 -->
                <div class="form-section">
                    <div class="section-title">
                        <div class="section-icon">
                            <i class="fas fa-info-circle"></i>
                        </div>
                        基本信息
                    </div>
                    
                    <el-row :gutter="20">
                        <el-col :span="12" v-if="isEdit">
                            <el-form-item label="用例编号">
                                <el-input
                                    v-model="form.case_code"
                                    placeholder="系统自动生成"
                                    disabled>
                                </el-input>
                            </el-form-item>
                        </el-col>
                        <el-col :span="isEdit ? 24 : 24">
                            <el-form-item label="用例名称" prop="case_name">
                                <el-input
                                    v-model="form.case_name"
                                    placeholder="请输入用例名称">
                                </el-input>
                            </el-form-item>
                        </el-col>
                    </el-row>
                    
                    <el-row :gutter="20">
                        <el-col :span="8">
                            <el-form-item label="优先级" prop="priority">
                                <el-select v-model="form.priority" placeholder="请选择优先级" style="width: 100%;">
                                    <el-option label="P0" value="P0"></el-option>
                                    <el-option label="P1" value="P1"></el-option>
                                    <el-option label="P2" value="P2"></el-option>
                                </el-select>
                            </el-form-item>
                        </el-col>
                        <el-col :span="8">
                            <el-form-item label="状态" prop="status">
                                <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%;">
                                    <el-option label="启用" value="启用"></el-option>
                                    <el-option label="禁用" value="禁用"></el-option>
                                </el-select>
                            </el-form-item>
                        </el-col>

                    </el-row>
                    
                    <el-form-item label="用例描述">
                        <el-input
                            v-model="form.precondition"
                            type="textarea"
                            :rows="3"
                            placeholder="请输入用例描述">
                        </el-input>
                    </el-form-item>
                </div>
                
                <!-- 测试步骤 -->
                <div class="form-section">
                    <div class="section-title">
                        <div class="section-icon">
                            <i class="fas fa-list-ol"></i>
                        </div>
                        测试步骤
                        <div style="margin-left: auto; display: flex; gap: 10px;">
                            <el-button 
                                type="primary" 
                                size="small" 
                                @click="addStep">
                                <i class="fas fa-plus"></i>
                                添加步骤
                            </el-button>
                            <el-button 
                                type="success" 
                                size="small" 
                                @click="addTemplateSteps">
                                <i class="fas fa-magic"></i>
                                快速模板
                            </el-button>
                        </div>
                    </div>
                    
                    <!-- 空状态 -->
                    <div v-if="form.steps.length === 0" style="text-align: center; padding: 40px; color: #999;">
                        <i class="fas fa-clipboard-list" style="font-size: 48px; margin-bottom: 20px; color: #ddd;"></i>
                        <p>还没有测试步骤，点击"添加步骤"开始创建</p>
                    </div>
                    
                    <!-- 步骤表格 -->
                    <div v-else>
                        <el-table :data="form.steps" border style="width: 100%;">
                            <el-table-column label="序号" width="80" align="center">
                                <template slot-scope="scope">
                                    {{ scope.$index + 1 }}
                                </template>
                            </el-table-column>

                            <el-table-column label="动作" width="120">
                                <template slot-scope="scope">
                                    <el-select
                                        v-model="scope.row.action"
                                        placeholder="选择动作"
                                        @change="onActionChange(scope.row)"
                                        style="width: 100%;">
                                        <el-option label="拨号" value="拨号"></el-option>
                                        <el-option label="按键" value="按键"></el-option>
                                        <el-option label="挂断" value="挂断"></el-option>
                                    </el-select>
                                </template>
                            </el-table-column>

                            <el-table-column label="值" width="300">
                                <template slot-scope="scope">
                                    <!-- 拨号动作：显示两个输入框 -->
                                    <div v-if="scope.row.action === '拨号'" style="display: flex; gap: 5px;">
                                        <el-input
                                            :value="getCallerNumber(scope.row.value)"
                                            @input="updateCallerNumber(scope.row, $event)"
                                            placeholder="请输入主叫号码"
                                            style="flex: 1;">
                                        </el-input>
                                        <el-input
                                            :value="getCalleeNumber(scope.row.value)"
                                            @input="updateCalleeNumber(scope.row, $event)"
                                            placeholder="请输入被叫号码"
                                            style="flex: 1;">
                                        </el-input>
                                    </div>
                                    <!-- 其他动作：显示单个输入框 -->
                                    <el-input
                                        v-else
                                        v-model="scope.row.value"
                                        placeholder="请输入值"
                                        :disabled="scope.row.action === '挂断'">
                                    </el-input>
                                </template>
                            </el-table-column>

                            <el-table-column label="等待时间" width="150">
                                <template slot-scope="scope">
                                    <el-input-number
                                        v-model="scope.row.wait_duration"
                                        :min="0"
                                        :max="60"
                                        :disabled="scope.row.action === '挂断'"
                                        style="width: 100%;">
                                    </el-input-number>
                                </template>
                            </el-table-column>
                            
                            <el-table-column label="预期值" min-width="200">
                                <template slot-scope="scope">
                                    <el-input
                                        v-model="scope.row.expected_value"
                                        placeholder="当预期值需要输入多个时，请用逗号分隔"
                                        :disabled="scope.row.action === '挂断'">
                                    </el-input>
                                </template>
                            </el-table-column>

                            <el-table-column label="操作" width="180" align="center">
                                <template slot-scope="scope">
                                    <el-button
                                        type="text"
                                        size="mini"
                                        @click="moveStepUp(scope.$index)"
                                        :disabled="scope.$index === 0"
                                        title="上移">
                                        <i class="fas fa-arrow-up"></i>
                                    </el-button>
                                    <el-button
                                        type="text"
                                        size="mini"
                                        @click="moveStepDown(scope.$index)"
                                        :disabled="scope.$index === form.steps.length - 1"
                                        title="下移">
                                        <i class="fas fa-arrow-down"></i>
                                    </el-button>
                                    <el-button
                                        type="text"
                                        size="mini"
                                        @click="duplicateStep(scope.$index)"
                                        title="复制"
                                        style="color: #409eff;">
                                        <i class="fas fa-copy"></i>
                                    </el-button>
                                    <el-button
                                        type="text"
                                        size="mini"
                                        style="color: #f56c6c;"
                                        @click="removeStep(scope.$index)"
                                        title="删除">
                                        <i class="fas fa-trash"></i>
                                    </el-button>
                                </template>
                            </el-table-column>
                        </el-table>
                    </div>
                </div>
            </el-form>
            
            <div slot="footer" class="dialog-footer">
                <el-button @click="handleClose">取消</el-button>
                <el-button type="primary" :loading="saving" @click="handleSave">
                    {{ isEdit ? '更新' : '保存' }}
                </el-button>
            </div>
            

        </el-dialog>
    `,
    
    props: {
        visible: {
            type: Boolean,
            default: false
        },
        data: {
            type: Object,
            default: null
        }
    },
    
    data() {
        return {
            saving: false,

            // 表单数据
            form: {
                case_code: '',
                case_name: '',
                precondition: '',
                priority: 'P0',
                status: '启用',
                steps: []
            },

            // 验证规则
            rules: {
                case_name: [
                    { required: true, message: '请输入用例名称', trigger: 'blur' }
                ]
            }
        };
    },
    
    computed: {
        dialogVisible: {
            get() {
                return this.visible;
            },
            set(value) {
                this.$emit('update:visible', value);
            }
        },
        
        isEdit() {
            return this.data && this.data.id;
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
            if (this.data) {
                this.form = {
                    ...this.data,
                    steps: this.data.steps ? [...this.data.steps] : []
                };
            } else {
                this.form = {
                    case_code: '',
                    case_name: '',
                    precondition: '',
                    priority: 'P0',
                    status: '启用',
                    steps: []
                };
            }
        },
        
        // 添加步骤
        addStep() {
            const newStep = {
                step_order: this.form.steps.length + 1,
                action: '',
                value: '',
                expected_value: '',
                wait_duration: 5
            };
            this.form.steps.push(newStep);
        },
        
        // 添加模板步骤
        addTemplateSteps() {
            this.$confirm('选择要添加的模板步骤', '快速模板', {
                confirmButtonText: 'IVR基础流程',
                cancelButtonText: '简单验证流程',
                distinguishCancelAndClose: true,
                type: 'info'
            }).then(() => {
                // IVR基础流程模板
                const templateSteps = [
                    { action: '拨号', value: '10086', expected_value: '拨号成功', wait_duration: 5 },
                    { action: '按键', value: '1', expected_value: '进入主菜单', wait_duration: 3 },
                    { action: '按键', value: '0', expected_value: '转人工服务', wait_duration: 10 },
                    { action: '挂断', value: '', expected_value: '', wait_duration: 0 }
                ];
                this.addTemplateStepsToForm(templateSteps);
            }).catch((action) => {
                if (action === 'cancel') {
                    // 简单验证流程模板
                    const templateSteps = [
                        { action: '拨号', value: '400-xxx-xxxx', expected_value: '拨号成功', wait_duration: 5 },
                        { action: '按键', value: '#', expected_value: '听到提示音', wait_duration: 2 },
                        { action: '挂断', value: '', expected_value: '', wait_duration: 0 }
                    ];
                    this.addTemplateStepsToForm(templateSteps);
                }
            });
        },

        // 添加模板步骤到表单
        addTemplateStepsToForm(templateSteps) {
            templateSteps.forEach((template, index) => {
                this.form.steps.push({
                    step_order: this.form.steps.length + 1,
                    ...template
                });
            });
            this.$message.success('模板步骤添加成功！');
        },
        
        // 移除步骤
        removeStep(index) {
            this.$confirm('确定要删除这个步骤吗？', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                this.form.steps.splice(index, 1);
                this.reorderSteps();
                this.$message.success('步骤删除成功');
            }).catch(() => {});
        },
        
        // 动作变化处理
        onActionChange(step) {
            if (step.action === '挂断') {
                step.value = '';
                step.expected_value = '';
                step.wait_duration = 0;
            } else if (step.action === '拨号') {
                // 拨号动作：如果值为空或不包含逗号，初始化为逗号分隔格式
                if (!step.value || !step.value.includes(',')) {
                    step.value = ',';
                }
                if (!step.wait_duration || step.wait_duration === 0) {
                    step.wait_duration = 5;
                }
            } else {
                if (!step.wait_duration || step.wait_duration === 0) {
                    step.wait_duration = 5;
                }
            }
        },

        // 获取主叫号码
        getCallerNumber(value) {
            if (!value) return '';
            const parts = value.split(',');
            return parts[0] || '';
        },

        // 获取被叫号码
        getCalleeNumber(value) {
            if (!value) return '';
            const parts = value.split(',');
            return parts[1] || '';
        },

        // 更新主叫号码
        updateCallerNumber(step, callerNumber) {
            const calleeNumber = this.getCalleeNumber(step.value);
            step.value = `${callerNumber},${calleeNumber}`;
        },

        // 更新被叫号码
        updateCalleeNumber(step, calleeNumber) {
            const callerNumber = this.getCallerNumber(step.value);
            step.value = `${callerNumber},${calleeNumber}`;
        },

        // 复制步骤
        duplicateStep(index) {
            const originalStep = this.form.steps[index];
            const newStep = {
                step_order: this.form.steps.length + 1,
                action: originalStep.action,
                value: originalStep.value,
                expected_value: originalStep.expected_value,
                wait_duration: originalStep.wait_duration
            };
            this.form.steps.splice(index + 1, 0, newStep);
            this.reorderSteps();
            this.$message.success('步骤复制成功');
        },
        
        // 上移步骤
        moveStepUp(index) {
            if (index > 0) {
                const temp = this.form.steps[index];
                this.$set(this.form.steps, index, this.form.steps[index - 1]);
                this.$set(this.form.steps, index - 1, temp);
                this.reorderSteps();
            }
        },
        
        // 下移步骤
        moveStepDown(index) {
            if (index < this.form.steps.length - 1) {
                const temp = this.form.steps[index];
                this.$set(this.form.steps, index, this.form.steps[index + 1]);
                this.$set(this.form.steps, index + 1, temp);
                this.reorderSteps();
            }
        },
        
        // 重新排序步骤
        reorderSteps() {
            this.form.steps.forEach((step, index) => {
                step.step_order = index + 1;
            });
        },
        

        
        // 处理保存
        async handleSave() {
            try {
                await this.$refs.form.validate();

                if (this.form.steps.length === 0) {
                    this.$message.warning('请至少添加一个测试步骤');
                    return;
                }

                // 验证步骤字段
                for (let i = 0; i < this.form.steps.length; i++) {
                    const step = this.form.steps[i];
                    if (!step.action) {
                        this.$message.warning(`第${i + 1}个步骤的动作不能为空`);
                        return;
                    }
                    if (step.action !== '挂断') {
                        if (!step.value || step.value.trim() === '') {
                            this.$message.warning(`第${i + 1}个步骤的值不能为空`);
                            return;
                        }
                        if (step.wait_duration === null || step.wait_duration === undefined) {
                            step.wait_duration = 5; // 设置默认值
                        }
                    } else {
                        // 挂断动作清空相关字段
                        step.value = '';
                        step.expected_value = '';
                        step.wait_duration = 0;
                    }
                }

                this.saving = true;

                const formData = {
                    ...this.form,
                    steps: this.form.steps.map((step, index) => ({
                        ...step,
                        step_order: index + 1
                    }))
                };

                // 新增时不传递case_code，由后端生成
                if (!this.isEdit) {
                    delete formData.case_code;
                }

                if (this.isEdit) {
                    await API.testCases.update(this.data.id, formData);
                    this.$message.success('用例更新成功！');
                } else {
                    await API.testCases.create(formData);
                    this.$message.success('用例创建成功！');
                }

                this.$emit('success');
                this.handleClose();

            } catch (error) {
                console.error('保存失败:', error);
                this.$message.error('保存失败: ' + (error.message || '未知错误'));
            } finally {
                this.saving = false;
            }
        },
        
        // 处理关闭
        handleClose() {
            this.dialogVisible = false;
        }
    }
});
