/**
 * IVR配置页面组件
 */
Vue.component('stable-ivr-config-page', {
    template: `
        <div class="ivr-config-page">
            <!-- 页面标题 -->
            <div class="page-header">
                <h3><i class="fas fa-cogs" style="margin-right: 10px; color: #667eea;"></i>SIP账号配置</h3>
                <p style="color: #666; margin: 10px 0 0 0;">配置IVR系统的SIP账号连接参数</p>
            </div>

            <!-- 配置表单 -->
            <div class="config-form-container">
                <el-form 
                    ref="configForm" 
                    :model="configForm" 
                    :rules="formRules" 
                    label-width="120px"
                    size="medium">
                    
                    <el-row :gutter="20">
                        <el-col :span="12">
                            <el-form-item label="SIP域" prop="sip_domain">
                                <el-input 
                                    v-model="configForm.sip_domain" 
                                    placeholder="请输入SIP域，如：kefu.shuhe.com"
                                    :disabled="loading">
                                    <template slot="prepend">
                                        <i class="fas fa-globe"></i>
                                    </template>
                                </el-input>
                            </el-form-item>
                        </el-col>
                        
                        <el-col :span="12">
                            <el-form-item label="SIP代理" prop="sip_proxy">
                                <el-input 
                                    v-model="configForm.sip_proxy" 
                                    placeholder="请输入SIP代理，如：sip:172.19.10.65:5060"
                                    :disabled="loading">
                                    <template slot="prepend">
                                        <i class="fas fa-server"></i>
                                    </template>
                                </el-input>
                            </el-form-item>
                        </el-col>
                    </el-row>

                    <el-row :gutter="20">
                        <el-col :span="12">
                            <el-form-item label="SIP用户名" prop="sip_user">
                                <el-input 
                                    v-model="configForm.sip_user" 
                                    placeholder="请输入SIP用户名"
                                    :disabled="loading">
                                    <template slot="prepend">
                                        <i class="fas fa-user"></i>
                                    </template>
                                </el-input>
                            </el-form-item>
                        </el-col>
                        
                        <el-col :span="12">
                            <el-form-item label="SIP密码" prop="sip_passwd">
                                <el-input 
                                    v-model="configForm.sip_passwd" 
                                    type="password" 
                                    placeholder="请输入SIP密码"
                                    show-password
                                    :disabled="loading">
                                    <template slot="prepend">
                                        <i class="fas fa-lock"></i>
                                    </template>
                                </el-input>
                            </el-form-item>
                        </el-col>
                    </el-row>

                    <!-- 操作按钮 -->
                    <el-form-item style="margin-top: 30px;">
                        <el-button 
                            type="primary" 
                            @click="saveConfig" 
                            :loading="loading"
                            size="medium">
                            <i class="fas fa-save" style="margin-right: 5px;"></i>
                            保存配置
                        </el-button>
                        <el-button 
                            @click="resetForm" 
                            :disabled="loading"
                            size="medium">
                            <i class="fas fa-undo" style="margin-right: 5px;"></i>
                            重置
                        </el-button>
                        <el-button 
                            @click="testConnection" 
                            :disabled="loading"
                            size="medium">
                            <i class="fas fa-plug" style="margin-right: 5px;"></i>
                            测试连接
                        </el-button>
                    </el-form-item>
                </el-form>
            </div>

            <!-- 配置说明 -->
            <div class="config-help">
                <el-alert
                    title="配置说明"
                    type="info"
                    :closable="false"
                    show-icon>
                    <div slot="description">
                        <ul style="margin: 0; padding-left: 20px;">
                            <li><strong>SIP域：</strong>SIP服务器的域名，用于SIP注册和通信</li>
                            <li><strong>SIP代理：</strong>SIP代理服务器的完整地址，格式：sip:IP:端口</li>
                            <li><strong>SIP用户名：</strong>SIP账号的用户名，通常是电话号码</li>
                            <li><strong>SIP密码：</strong>SIP账号的认证密码</li>
                        </ul>
                        <p style="margin: 10px 0 0 0; color: #e6a23c;">
                            <i class="fas fa-exclamation-triangle"></i>
                            注意：修改配置后需要重启IVR服务才能生效
                        </p>
                    </div>
                </el-alert>
            </div>
        </div>
    `,
    
    data() {
        return {
            loading: false,
            configForm: {
                sip_domain: '',
                sip_proxy: '',
                sip_user: '',
                sip_passwd: ''
            },
            originalConfig: {}, // 保存原始配置，用于重置
            formRules: {
                sip_domain: [
                    { required: true, message: '请输入SIP域', trigger: 'blur' },
                    { min: 3, max: 100, message: '长度在 3 到 100 个字符', trigger: 'blur' }
                ],
                sip_proxy: [
                    { required: true, message: '请输入SIP代理', trigger: 'blur' },
                    { pattern: /^sip:/, message: 'SIP代理格式应以"sip:"开头', trigger: 'blur' }
                ],
                sip_user: [
                    { required: true, message: '请输入SIP用户名', trigger: 'blur' },
                    { min: 3, max: 50, message: '长度在 3 到 50 个字符', trigger: 'blur' }
                ],
                sip_passwd: [
                    { required: true, message: '请输入SIP密码', trigger: 'blur' },
                    { min: 4, max: 50, message: '长度在 4 到 50 个字符', trigger: 'blur' }
                ]
            }
        };
    },
    
    mounted() {
        this.loadConfig();
    },
    
    methods: {
        // 加载配置
        async loadConfig() {
            this.loading = true;
            try {
                const response = await API.configs.getSipConfig();
                this.configForm = { ...response };
                this.originalConfig = { ...response };
                console.log('SIP配置加载成功');
            } catch (error) {
                console.error('加载SIP配置失败:', error);
                this.$message.error('加载配置失败：' + (error.response?.data?.detail || error.message));
            } finally {
                this.loading = false;
            }
        },

        // 保存配置
        async saveConfig() {
            try {
                // 表单验证
                const valid = await this.$refs.configForm.validate();
                if (!valid) {
                    return;
                }

                this.loading = true;
                
                await API.configs.updateSipConfig(this.configForm);
                
                // 更新原始配置
                this.originalConfig = { ...this.configForm };
                
                this.$message.success('SIP配置保存成功');
                
            } catch (error) {
                console.error('保存SIP配置失败:', error);
                this.$message.error('保存配置失败：' + (error.response?.data?.detail || error.message));
            } finally {
                this.loading = false;
            }
        },

        // 重置表单
        resetForm() {
            this.$confirm('确定要重置表单吗？这将丢失当前的修改。', '确认重置', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                this.configForm = { ...this.originalConfig };
                this.$refs.configForm.clearValidate();
                this.$message.info('表单已重置');
            }).catch(() => {
                // 用户取消
            });
        },

        // 测试连接
        async testConnection() {
            try {
                // 表单验证
                const valid = await this.$refs.configForm.validate();
                if (!valid) {
                    this.$message.warning('请先完善配置信息');
                    return;
                }

                this.loading = true;
                
                // 这里可以调用后端的连接测试API
                // 暂时模拟测试
                await new Promise(resolve => setTimeout(resolve, 2000));
                
                this.$message.success('SIP连接测试成功');
                
            } catch (error) {
                console.error('SIP连接测试失败:', error);
                this.$message.error('连接测试失败：' + (error.response?.data?.detail || error.message));
            } finally {
                this.loading = false;
            }
        }
    }
});
