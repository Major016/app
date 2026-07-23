/**
 * 生成测试用例对话框组件
 */

Vue.component('generate-test-cases-dialog', {
    template: `
        <el-dialog
            title="生成测试用例"
            :visible.sync="dialogVisible"
            width="1400px"
            :close-on-click-modal="false"
            custom-class="generate-dialog-v2"
            @close="handleClose">

            <!-- 步骤指示器 -->
            <div class="step-indicator">
                <div class="step-item" :class="{ active: currentStep >= 1, completed: currentStep > 1 }">
                    <div class="step-number">1</div>
                    <div class="step-title">选择流程</div>
                </div>
                <div class="step-line" :class="{ active: currentStep > 1 }"></div>
                <div class="step-item" :class="{ active: currentStep >= 2, completed: currentStep > 2 }">
                    <div class="step-number">2</div>
                    <div class="step-title">生成用例</div>
                </div>
                <div class="step-line" :class="{ active: currentStep > 2 }"></div>
                <div class="step-item" :class="{ active: currentStep >= 3, completed: currentStep > 3 }">
                    <div class="step-number">3</div>
                    <div class="step-title">选择保存</div>
                </div>
            </div>

            <!-- 步骤内容区 -->
            <div class="step-content">
                <!-- 步骤1: 选择流程 -->
                <div v-show="currentStep === 1" class="step-panel">
                    <div class="panel-header">
                        <h3><i class="fas fa-sitemap"></i> 选择IVR主流程</h3>
                        <p class="panel-desc">请从下方列表中选择一个正在运行的IVR主流程</p>
                    </div>

                    <div class="panel-body">
                        <el-form :model="form" :rules="rules" ref="form">
                            <el-form-item prop="selectedFlow">
                                <el-select
                                    v-model="form.selectedFlowKey"
                                    placeholder="请选择IVR主流程"
                                    style="width: 100%"
                                    size="large"
                                    @change="handleFlowChange"
                                    :loading="flowsLoading">
                                    <el-option
                                        v-for="flow in flows"
                                        :key="flow.flow_key"
                                        :label="formatFlowLabel(flow)"
                                        :value="flow.flow_key">
                                    </el-option>
                                </el-select>
                            </el-form-item>
                        </el-form>

                        <!-- 子流程信息卡片 -->
                        <div v-if="form.selectedFlowKey" class="sub-flows-card">
                            <div class="card-header">
                                <i class="fas fa-code-branch"></i>
                                <span v-if="!subFlowsLoading">涉及子流程 ({{ subFlows.length }}个)</span>
                                <span v-else>正在加载子流程...</span>
                                <el-button
                                    v-if="!subFlowsLoading && subFlows.length > 0"
                                    type="text"
                                    size="mini"
                                    @click="showSubFlowsDetail = !showSubFlowsDetail">
                                    {{ showSubFlowsDetail ? '收起' : '展开' }}
                                    <i :class="showSubFlowsDetail ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"></i>
                                </el-button>
                                <i v-if="subFlowsLoading" class="el-icon-loading" style="margin-left: 10px;"></i>
                            </div>
                            <div v-show="showSubFlowsDetail && !subFlowsLoading" class="card-body">
                                <el-tag
                                    v-for="subFlow in subFlows"
                                    :key="subFlow.key"
                                    type="warning"
                                    size="small"
                                    style="margin: 4px;">
                                    {{ subFlow.key }} - {{ subFlow.name }}
                                </el-tag>
                                <div v-if="subFlows.length === 0" class="no-sub-flows">
                                    <i class="el-icon-info"></i>
                                    <span>该流程不包含子流程</span>
                                </div>
                            </div>
                        </div>

                        <!-- 涉及被叫号码卡片 -->
                        <div v-if="form.selectedFlowKey" class="called-numbers-card">
                            <div class="card-header">
                                <i class="fas fa-phone"></i>
                                <span v-if="!calledNumbersLoading">涉及被叫号码 ({{ calledNumbers.length }}个)</span>
                                <span v-else>正在加载被叫号码...</span>
                                <el-button
                                    v-if="!calledNumbersLoading && calledNumbers.length > 0"
                                    type="text"
                                    size="mini"
                                    @click="showCalledNumbersDetail = !showCalledNumbersDetail">
                                    {{ showCalledNumbersDetail ? '收起' : '展开' }}
                                    <i :class="showCalledNumbersDetail ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"></i>
                                </el-button>
                                <i v-if="calledNumbersLoading" class="el-icon-loading" style="margin-left: 10px;"></i>
                            </div>
                            <div v-show="showCalledNumbersDetail && !calledNumbersLoading" class="card-body">
                                <el-tag
                                    v-for="number in calledNumbers"
                                    :key="number"
                                    type="success"
                                    size="small"
                                    style="margin: 4px;">
                                    {{ number }}
                                </el-tag>
                                <div v-if="calledNumbers.length === 0" class="no-called-numbers">
                                    <i class="el-icon-info"></i>
                                    <span>该流程不包含被叫号码</span>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="panel-footer">
                        <el-button
                            type="primary"
                            size="large"
                            @click="nextStep"
                            :disabled="!form.selectedFlow">
                            下一步：生成用例
                            <i class="el-icon-arrow-right"></i>
                        </el-button>
                    </div>
                </div>

                <!-- 步骤2: 生成用例 -->
                <div v-show="currentStep === 2" class="step-panel">
                    <div class="panel-header">
                        <h3><i class="fas fa-magic"></i> 生成测试用例</h3>
                        <p class="panel-desc">系统将分析选定的流程，自动生成所有可能的测试路径</p>
                    </div>

                    <div class="panel-body">
                        <div class="generate-info">
                            <div class="info-item">
                                <label>选择的流程：</label>
                                <span class="info-value">{{ form.selectedFlow ? form.selectedFlow.flow_name : '' }}</span>
                            </div>
                            <div class="info-item" v-if="subFlows.length > 0">
                                <label>涉及子流程：</label>
                                <span class="info-value">{{ subFlows.length }}个</span>
                            </div>
                        </div>

                        <!-- 号码配置表单 -->
                        <div class="number-config-form">
                            <el-form :model="numberForm" :rules="numberRules" ref="numberForm" label-width="100px">
                                <el-row :gutter="20">
                                    <el-col :span="12">
                                        <el-form-item label="主叫号码" prop="callerNumber" required>
                                            <el-select
                                                v-model="numberForm.callerNumber"
                                                placeholder="请选择主叫号码"
                                                style="width: 100%"
                                                clearable
                                                filterable>
                                                <el-option
                                                    v-for="caller in callerNumbers"
                                                    :key="caller.number"
                                                    :label="formatCallerNumberLabel(caller)"
                                                    :value="caller.number">
                                                </el-option>
                                            </el-select>
                                        </el-form-item>
                                    </el-col>
                                    <el-col :span="12">
                                        <el-form-item label="被叫号码" prop="calleeNumber" required>
                                            <el-select
                                                v-model="numberForm.calleeNumber"
                                                placeholder="请选择被叫号码"
                                                style="width: 100%"
                                                clearable>
                                                <el-option
                                                    v-for="number in calledNumbers"
                                                    :key="number"
                                                    :label="number"
                                                    :value="number">
                                                </el-option>
                                            </el-select>
                                        </el-form-item>
                                    </el-col>
                                </el-row>
                            </el-form>
                        </div>

                        <div class="generate-action">
                            <el-button
                                type="primary"
                                size="large"
                                @click="handleGenerate"
                                :loading="generating"
                                :disabled="!canGenerate"
                                icon="el-icon-magic-stick">
                                {{ generating ? '正在生成中...' : '开始生成用例' }}
                            </el-button>
                        </div>

                        <!-- 生成结果 -->
                        <div v-if="generatedCases.length > 0" class="generate-result">
                            <div class="result-header">
                                <i class="fas fa-check-circle" style="color: #67C23A;"></i>
                                <span>成功生成 {{ generatedCases.length }} 个测试用例</span>
                            </div>
                        </div>
                    </div>

                    <div class="panel-footer">
                        <el-button size="large" @click="prevStep">
                            <i class="el-icon-arrow-left"></i>
                            上一步
                        </el-button>
                        <el-button
                            type="primary"
                            size="large"
                            @click="nextStep"
                            :disabled="generatedCases.length === 0">
                            下一步：选择用例
                            <i class="el-icon-arrow-right"></i>
                        </el-button>
                    </div>
                </div>

                <!-- 步骤3: 选择保存 -->
                <div v-show="currentStep === 3" class="step-panel">
                    <div class="panel-header">
                        <h3><i class="fas fa-list-check"></i> 选择要保存的用例</h3>
                        <p class="panel-desc">请勾选需要保存到数据库的测试用例</p>
                    </div>

                    <div class="panel-body">
                        <div class="selection-toolbar">
                            <div class="selection-info">
                                <span>共 {{ generatedCases.length }} 个用例，已选择 {{ selectedCases.length }} 个</span>
                            </div>
                            <div class="selection-actions">
                                <el-button size="mini" @click="selectAll">全选</el-button>
                                <el-button size="mini" @click="selectNone">清空</el-button>
                            </div>
                        </div>

                        <el-table
                            :data="generatedCases"
                            style="width: 100%"
                            @selection-change="handleSelectionChange"
                            max-height="350"
                            ref="caseTable">
                            <el-table-column type="selection" width="50"></el-table-column>
                            <el-table-column type="index" label="#" width="50"></el-table-column>
                            <el-table-column prop="name" label="用例名称" min-width="200">
                                <template slot-scope="scope">
                                    <el-tooltip
                                        :content="scope.row.name"
                                        placement="top"
                                        :open-delay="500"
                                        popper-class="custom-tooltip">
                                        <div class="text-overflow">{{ scope.row.name }}</div>
                                    </el-tooltip>
                                </template>
                            </el-table-column>
                            <el-table-column prop="description" label="用例描述" min-width="250">
                                <template slot-scope="scope">
                                    <el-tooltip
                                        :content="scope.row.description"
                                        placement="top"
                                        :open-delay="500"
                                        popper-class="custom-tooltip">
                                        <div class="text-overflow">{{ scope.row.description }}</div>
                                    </el-tooltip>
                                </template>
                            </el-table-column>
                            <el-table-column label="步骤数" width="80" align="center">
                                <template slot-scope="scope">
                                    <el-tag size="mini">{{ scope.row.steps.length }}</el-tag>
                                </template>
                            </el-table-column>
                            <el-table-column label="操作" width="80" align="center">
                                <template slot-scope="scope">
                                    <el-button
                                        type="text"
                                        size="mini"
                                        @click="showStepDetail(scope.row)">
                                        详情
                                    </el-button>
                                </template>
                            </el-table-column>
                        </el-table>
                    </div>

                    <div class="panel-footer">
                        <el-button size="large" @click="prevStep">
                            <i class="el-icon-arrow-left"></i>
                            上一步
                        </el-button>
                        <el-button
                            type="primary"
                            size="large"
                            @click="handleConfirm"
                            :loading="creating"
                            :disabled="selectedCases.length === 0">
                            <i class="fas fa-save"></i>
                            保存选中用例 ({{ selectedCases.length }})
                        </el-button>
                    </div>
                </div>
            </div>

            <!-- 步骤详情对话框 -->
            <el-dialog
                title="测试步骤详情"
                :visible.sync="stepDetailVisible"
                width="1000px"
                append-to-body>

                <!-- 副标题：用例名称 -->
                <div class="step-detail-subtitle">
                    <i class="fas fa-file-alt"></i>
                    <span>{{ currentCaseName }}</span>
                </div>

                <div class="step-detail-header">
                    <div class="step-count-info">
                        <span>共 {{ currentCaseSteps.length }} 个步骤</span>
                    </div>
                    <div class="step-actions">
                        <el-button
                            type="primary"
                            size="small"
                            @click="addStepToDetail">
                            <i class="fas fa-plus"></i>
                            添加步骤
                        </el-button>
                    </div>
                </div>

                <el-table :data="currentCaseSteps" size="small" style="margin-top: 15px;">
                    <el-table-column prop="step_order" label="序号" width="60" align="center"></el-table-column>
                    <el-table-column prop="action" label="动作" width="100">
                        <template slot-scope="scope">
                            <el-select
                                v-model="scope.row.action"
                                size="mini"
                                style="width: 100%"
                                @change="updateStepOrder">
                                <el-option label="拨号" :value="0"></el-option>
                                <el-option label="按键" :value="1"></el-option>
                                <el-option label="挂断" :value="2"></el-option>
                            </el-select>
                        </template>
                    </el-table-column>
                    <el-table-column label="值" width="300">
                        <template slot-scope="scope">
                            <!-- 拨号动作：显示两个输入框 -->
                            <div v-if="scope.row.action === 0" style="display: flex; gap: 5px;">
                                <el-input
                                    :value="getCallerNumber(scope.row.value)"
                                    @input="updateCallerNumber(scope.row, $event)"
                                    placeholder="请输入主叫号码"
                                    size="mini"
                                    style="flex: 1;">
                                </el-input>
                                <el-input
                                    :value="getCalleeNumber(scope.row.value)"
                                    @input="updateCalleeNumber(scope.row, $event)"
                                    placeholder="请输入被叫号码"
                                    size="mini"
                                    style="flex: 1;">
                                </el-input>
                            </div>
                            <!-- 其他动作：显示单个输入框 -->
                            <el-input
                                v-else
                                v-model="scope.row.value"
                                size="mini"
                                :disabled="scope.row.action === 2"
                                placeholder="请输入值">
                            </el-input>
                        </template>
                    </el-table-column>
                    <el-table-column prop="wait_duration" label="等待时间(秒)" width="120">
                        <template slot-scope="scope">
                            <el-input-number
                                v-model="scope.row.wait_duration"
                                size="mini"
                                :min="0"
                                :max="300"
                                :disabled="scope.row.action === 2"
                                style="width: 100%">
                            </el-input-number>
                        </template>
                    </el-table-column>
                    <el-table-column prop="expected_value" label="预期值" min-width="150">
                        <template slot-scope="scope">
                            <el-input
                                v-model="scope.row.expected_value"
                                size="mini"
                                :disabled="scope.row.action === 2"
                                placeholder="请输入预期值">
                            </el-input>
                        </template>
                    </el-table-column>
                    <el-table-column label="操作" width="180" align="center">
                        <template slot-scope="scope">
                            <el-button
                                type="text"
                                size="mini"
                                @click="moveStepUpInDetail(scope.$index)"
                                :disabled="scope.$index === 0"
                                title="上移">
                                <i class="fas fa-arrow-up"></i>
                            </el-button>
                            <el-button
                                type="text"
                                size="mini"
                                @click="moveStepDownInDetail(scope.$index)"
                                :disabled="scope.$index === currentCaseSteps.length - 1"
                                title="下移">
                                <i class="fas fa-arrow-down"></i>
                            </el-button>
                            <el-button
                                type="text"
                                size="mini"
                                @click="duplicateStepInDetail(scope.$index)"
                                title="复制"
                                style="color: #409eff;">
                                <i class="fas fa-copy"></i>
                            </el-button>
                            <el-button
                                type="text"
                                size="mini"
                                style="color: #f56c6c;"
                                @click="removeStepFromDetail(scope.$index)"
                                title="删除">
                                <i class="fas fa-trash"></i>
                            </el-button>
                        </template>
                    </el-table-column>
                </el-table>

                <div slot="footer" class="dialog-footer">
                    <el-button @click="stepDetailVisible = false">关闭</el-button>
                    <el-button type="primary" @click="saveStepChanges">保存修改</el-button>
                </div>
            </el-dialog>
        </el-dialog>
    `,
    
    props: {
        visible: {
            type: Boolean,
            default: false
        }
    },
    
    data() {
        return {
            // 步骤控制
            currentStep: 1,

            // 加载状态
            flowsLoading: false,
            subFlowsLoading: false,
            calledNumbersLoading: false,
            generating: false,
            creating: false,

            // 表单数据
            form: {
                selectedFlowKey: null,
                selectedFlow: null
            },

            // 号码表单数据
            numberForm: {
                callerNumber: '',
                calleeNumber: ''
            },

            // 验证规则
            rules: {
                selectedFlowKey: [
                    { required: true, message: '请选择IVR主流程', trigger: 'change' }
                ]
            },

            // 号码验证规则
            numberRules: {
                callerNumber: [
                    { required: true, message: '请选择主叫号码', trigger: 'change' }
                ],
                calleeNumber: [
                    { required: true, message: '请选择被叫号码', trigger: 'change' }
                ]
            },

            // 数据
            flows: [],
            subFlows: [],
            calledNumbers: [],
            callerNumbers: [],
            generatedCases: [],
            selectedCases: [],
            rawInfo: null,

            // UI控制
            showSubFlowsDetail: true,  // 默认展开子流程
            showCalledNumbersDetail: true,  // 默认展开被叫号码
            stepDetailVisible: false,
            currentCaseSteps: [],
            currentCaseIndex: -1,
            currentCaseName: ''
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

        // 是否可以生成用例
        canGenerate() {
            return this.form.selectedFlow &&
                   this.numberForm.callerNumber &&
                   this.numberForm.calleeNumber;
        }
    },
    
    watch: {
        visible(newVal) {
            if (newVal) {
                this.loadFlows();
                this.loadCallerNumbers();
                this.resetForm();
            }
        }
    },
    
    methods: {
        // 加载流程列表
        async loadFlows() {
            try {
                this.flowsLoading = true;
                const response = await API.ivrFlows.getRunning();
                this.flows = response || [];
            } catch (error) {
                console.error('加载流程列表失败:', error);
                this.$message.error('加载流程列表失败: ' + (error.message || '未知错误'));
            } finally {
                this.flowsLoading = false;
            }
        },

        // 加载主叫号码列表
        async loadCallerNumbers() {
            try {
                console.log('开始加载主叫号码...');

                // 分页获取所有启用的号码
                let allCallerNumbers = [];
                let page = 1;
                const pageSize = 100; // 使用最大允许的页面大小

                while (true) {
                    const params = {
                        status: 1, // 只获取启用状态的号码
                        page: page,
                        page_size: pageSize
                    };

                    console.log(`加载第${page}页主叫号码...`);
                    const response = await API.callerNumbers.list(params);

                    if (!response.items || response.items.length === 0) {
                        break; // 没有更多数据了
                    }

                    allCallerNumbers = allCallerNumbers.concat(response.items);

                    // 如果当前页数据少于页面大小，说明是最后一页
                    if (response.items.length < pageSize) {
                        break;
                    }

                    page++;

                    // 安全检查，避免无限循环
                    if (page > 50) {
                        console.warn('主叫号码分页加载超过50页，停止加载');
                        break;
                    }
                }

                this.callerNumbers = allCallerNumbers;
                console.log('主叫号码加载完成，总数量:', this.callerNumbers.length);

            } catch (error) {
                console.error('加载主叫号码失败:', error);
                this.$message.error('加载主叫号码失败: ' + (error.message || '未知错误'));
                this.callerNumbers = [];
            }
        },

        // 格式化主叫号码标签
        formatCallerNumberLabel(caller) {
            return `${caller.number} (${caller.domain})${caller.remark ? ' - ' + caller.remark : ''}`;
        },

        // 格式化流程标签
        formatFlowLabel(flow) {
            return `${flow.flow_key} - ${flow.flow_name} - (版本: v${flow.version})`;
        },
        
        // 处理流程变化
        async handleFlowChange(selectedFlowKey) {
            if (!selectedFlowKey) {
                this.form.selectedFlow = null;
                this.subFlows = [];
                this.rawInfo = null;
                this.subFlowsLoading = false;
                return;
            }

            try {
                this.subFlowsLoading = true;
                this.calledNumbersLoading = true;

                // 查找选中的流程对象
                const selectedFlow = this.flows.find(flow => flow.flow_key === selectedFlowKey);
                if (!selectedFlow) {
                    throw new Error('未找到选中的流程');
                }

                // 保存选中的流程对象
                this.form.selectedFlow = selectedFlow;

                // 获取流程的raw_info和被叫号码列表
                const response = await API.ivrFlows.getRawInfo(selectedFlow.flow_key, selectedFlow.version);
                this.rawInfo = JSON.parse(response.raw_info);
                this.calledNumbers = response.called_number_list || [];

                // 解析子流程
                this.parseSubFlows(this.rawInfo);

            } catch (error) {
                console.error('获取流程信息失败:', error);
                this.$message.error('获取流程信息失败: ' + (error.message || '未知错误'));
                this.subFlows = [];
                this.calledNumbers = [];
            } finally {
                this.subFlowsLoading = false;
                this.calledNumbersLoading = false;
            }
        },
        
        // 解析子流程
        parseSubFlows(rawInfo) {
            const subFlows = [];
            const subFlowKeys = new Set();
            
            if (rawInfo && rawInfo.nodes) {
                rawInfo.nodes.forEach(node => {
                    const nodeData = node.data || {};
                    if (nodeData.moduleType === 'sub_flow') {
                        const functionObj = nodeData.functionObj;
                        const moduleName = nodeData.moduleName;
                        if (functionObj && !subFlowKeys.has(functionObj)) {
                            subFlowKeys.add(functionObj);
                            subFlows.push({
                                key: functionObj,
                                name: moduleName || '未知子流程'
                            });
                        }
                    }
                });
            }
            
            this.subFlows = subFlows;
        },
        
        // 生成用例
        async handleGenerate() {
            if (!this.form.selectedFlow || !this.rawInfo) {
                this.$message.warning('请先选择IVR流程');
                return;
            }

            // 验证号码表单
            try {
                await this.$refs.numberForm.validate();
            } catch (error) {
                this.$message.warning('请完善号码配置信息');
                return;
            }

            try {
                this.generating = true;

                const requestData = {
                    flow_key: this.form.selectedFlow.flow_key,
                    raw_info: this.rawInfo,
                    sub_flow_list: this.subFlows.map(sf => sf.key),
                    caller_number: this.numberForm.callerNumber,
                    callee_number: this.numberForm.calleeNumber
                };

                const response = await API.ivrFlows.generateFromFlow(requestData);
                this.generatedCases = response || [];

                if (this.generatedCases.length > 0) {
                    this.$message.success(`成功生成 ${this.generatedCases.length} 个测试用例`);
                    // 自动跳转到下一步
                    setTimeout(() => {
                        this.nextStep();
                    }, 1000);
                } else {
                    this.$message.warning('未生成任何测试用例，请检查流程配置');
                }

            } catch (error) {
                console.error('生成测试用例失败:', error);
                this.$message.error('生成测试用例失败: ' + (error.message || '未知错误'));
            } finally {
                this.generating = false;
            }
        },
        
        // 处理选择变化
        handleSelectionChange(selection) {
            this.selectedCases = selection;
        },
        
        // 获取动作类型
        getActionType(action) {
            const typeMap = {
                '0': 'primary',  // 拨号
                '1': 'warning',  // 按键
                '2': 'danger'    // 挂断
            };
            return typeMap[action] || 'info';
        },
        
        // 获取动作文本
        getActionText(action) {
            const textMap = {
                '0': '拨号',
                '1': '按键',
                '2': '挂断'
            };
            return textMap[action] || '未知';
        },
        
        // 确认创建
        async handleConfirm() {
            if (this.selectedCases.length === 0) {
                this.$message.warning('请至少选择一个测试用例');
                return;
            }
            
            try {
                this.creating = true;
                
                // 转换数据格式
                const casesData = this.selectedCases.map(caseItem => ({
                    case_name: caseItem.name,
                    priority: 'P0',
                    status: '启用',
                    precondition: caseItem.description,
                    steps: caseItem.steps.map(step => ({
                        step_order: step.step_order,
                        action: step.action,
                        value: step.value,
                        wait_duration: step.wait_duration,
                        expected_value: step.expected_value
                    }))
                }));
                
                const response = await API.testCases.batch(casesData);
                this.$message.success(response.message || '批量创建成功');
                
                this.$emit('success');
                this.handleClose();
                
            } catch (error) {
                console.error('批量创建失败:', error);
                this.$message.error('批量创建失败: ' + (error.message || '未知错误'));
            } finally {
                this.creating = false;
            }
        },
        
        // 步骤控制
        nextStep() {
            if (this.currentStep < 3) {
                this.currentStep++;
            }
        },

        prevStep() {
            if (this.currentStep > 1) {
                this.currentStep--;
            }
        },

        // 全选/清空
        selectAll() {
            this.$refs.caseTable.toggleAllSelection();
        },

        selectNone() {
            this.$refs.caseTable.clearSelection();
        },

        // 显示步骤详情
        showStepDetail(caseItem) {
            // 深拷贝步骤数据，避免直接修改原数据
            this.currentCaseSteps = JSON.parse(JSON.stringify(caseItem.steps));
            this.currentCaseIndex = this.generatedCases.findIndex(c => c === caseItem);
            this.currentCaseName = caseItem.name;
            this.stepDetailVisible = true;
        },

        // 添加步骤到详情
        addStepToDetail() {
            const newStep = {
                step_order: this.currentCaseSteps.length + 1,
                action: 0,
                value: '',
                expected_value: '',
                wait_duration: 5
            };
            this.currentCaseSteps.push(newStep);
            this.updateStepOrder();
        },

        // 从详情中删除步骤
        removeStepFromDetail(index) {
            this.$confirm('确定要删除这个步骤吗？', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                this.currentCaseSteps.splice(index, 1);
                this.updateStepOrder();
                this.$message.success('步骤删除成功');
            }).catch(() => {});
        },

        // 复制步骤到详情
        duplicateStepInDetail(index) {
            const originalStep = this.currentCaseSteps[index];
            const newStep = {
                step_order: this.currentCaseSteps.length + 1,
                action: originalStep.action,
                value: originalStep.value,
                expected_value: originalStep.expected_value,
                wait_duration: originalStep.wait_duration
            };
            this.currentCaseSteps.push(newStep);
            this.updateStepOrder();
            this.$message.success('步骤复制成功');
        },

        // 上移步骤
        moveStepUpInDetail(index) {
            if (index > 0) {
                const temp = this.currentCaseSteps[index];
                this.$set(this.currentCaseSteps, index, this.currentCaseSteps[index - 1]);
                this.$set(this.currentCaseSteps, index - 1, temp);
                this.updateStepOrder();
            }
        },

        // 下移步骤
        moveStepDownInDetail(index) {
            if (index < this.currentCaseSteps.length - 1) {
                const temp = this.currentCaseSteps[index];
                this.$set(this.currentCaseSteps, index, this.currentCaseSteps[index + 1]);
                this.$set(this.currentCaseSteps, index + 1, temp);
                this.updateStepOrder();
            }
        },

        // 更新步骤序号
        updateStepOrder() {
            this.currentCaseSteps.forEach((step, index) => {
                step.step_order = index + 1;
            });
        },

        // 保存步骤修改
        saveStepChanges() {
            if (this.currentCaseIndex >= 0) {
                // 更新原始数据
                this.$set(this.generatedCases[this.currentCaseIndex], 'steps',
                    JSON.parse(JSON.stringify(this.currentCaseSteps)));
                this.$message.success('步骤修改已保存');
                this.stepDetailVisible = false;
            }
        },

        // 获取主叫号码（从逗号分隔的值中提取第一部分）
        getCallerNumber(value) {
            if (!value) return '';
            const parts = value.split(',');
            return parts[0] || '';
        },

        // 获取被叫号码（从逗号分隔的值中提取第二部分）
        getCalleeNumber(value) {
            if (!value) return '';
            const parts = value.split(',');
            return parts[1] || '';
        },

        // 更新主叫号码
        updateCallerNumber(step, newCallerNumber) {
            const calleeNumber = this.getCalleeNumber(step.value);
            step.value = `${newCallerNumber || ''},${calleeNumber || ''}`;
        },

        // 更新被叫号码
        updateCalleeNumber(step, newCalleeNumber) {
            const callerNumber = this.getCallerNumber(step.value);
            step.value = `${callerNumber || ''},${newCalleeNumber || ''}`;
        },

        // 重置表单
        resetForm() {
            this.currentStep = 1;
            this.form = {
                selectedFlowKey: null,
                selectedFlow: null
            };
            this.numberForm = {
                callerNumber: '',
                calleeNumber: ''
            };
            this.subFlows = [];
            this.calledNumbers = [];
            // 注意：不重置callerNumbers，因为它是全局数据，不需要每次重置
            this.generatedCases = [];
            this.selectedCases = [];
            this.rawInfo = null;
            this.showSubFlowsDetail = true;
            this.showCalledNumbersDetail = true;
            this.subFlowsLoading = false;
            this.calledNumbersLoading = false;
            this.stepDetailVisible = false;
            this.currentCaseSteps = [];
            this.currentCaseIndex = -1;
            this.currentCaseName = '';

            if (this.$refs.form) {
                this.$refs.form.clearValidate();
            }
        },

        // 关闭对话框
        handleClose() {
            this.dialogVisible = false;
            this.resetForm();
        }
    }
});

// 添加样式
const generateDialogStyle = document.createElement('style');
generateDialogStyle.textContent = `
/* 分步式对话框样式 */
.generate-dialog-v2 .el-dialog__body {
    padding: 20px 30px 30px;
}

/* 步骤指示器 */
.step-indicator {
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 20px;
    padding: 15px 0;
}

.step-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    position: relative;
}

.step-number {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    background: #e4e7ed;
    color: #909399;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: 600;
    font-size: 14px;
    margin-bottom: 6px;
    transition: all 0.3s ease;
}

.step-item.active .step-number {
    background: #409eff;
    color: white;
}

.step-item.completed .step-number {
    background: #67c23a;
    color: white;
}

.step-title {
    font-size: 14px;
    color: #606266;
    font-weight: 500;
}

.step-item.active .step-title {
    color: #409eff;
}

.step-item.completed .step-title {
    color: #67c23a;
}

.step-line {
    width: 80px;
    height: 2px;
    background: #e4e7ed;
    margin: 0 15px;
    margin-bottom: 24px;
    transition: all 0.3s ease;
}

.step-line.active {
    background: #67c23a;
}

/* 步骤面板 */
.step-content {
    min-height: 400px;
}

.step-panel {
    animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
    from { opacity: 0; transform: translateY(10px); }
    to { opacity: 1; transform: translateY(0); }
}

.panel-header {
    text-align: center;
    margin-bottom: 20px;
}

.panel-header h3 {
    margin: 0 0 6px 0;
    color: #303133;
    font-size: 18px;
    font-weight: 600;
}

.panel-header h3 i {
    margin-right: 8px;
    color: #409eff;
}

.panel-desc {
    margin: 0;
    color: #606266;
    font-size: 13px;
}

.panel-body {
    margin-bottom: 40px;
}

.panel-footer {
    text-align: center;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;
}

/* 子流程卡片 */
.sub-flows-card {
    margin-top: 20px;
    border: 1px solid #e4e7ed;
    border-radius: 8px;
    background: #fafbfc;
}

.sub-flows-card .card-header {
    padding: 12px 16px;
    border-bottom: 1px solid #e4e7ed;
    display: flex;
    align-items: center;
    justify-content: space-between;
    background: #f5f7fa;
    border-radius: 8px 8px 0 0;
}

.sub-flows-card .card-header i {
    color: #409eff;
    margin-right: 8px;
}

.sub-flows-card .card-body {
    padding: 16px;
}

/* 生成信息 */
.generate-info {
    background: #f8f9fa;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 30px;
}

.info-item {
    display: flex;
    align-items: center;
    margin-bottom: 10px;
}

.info-item:last-child {
    margin-bottom: 0;
}

.info-item label {
    font-weight: 600;
    color: #606266;
    margin-right: 10px;
    min-width: 100px;
}

.info-value {
    color: #303133;
}

.generate-action {
    text-align: center;
    margin-bottom: 30px;
}

.generate-result {
    text-align: center;
    padding: 20px;
    background: #f0f9ff;
    border: 1px solid #b3d8ff;
    border-radius: 8px;
}

.result-header {
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 16px;
    font-weight: 600;
    color: #67c23a;
}

.result-header i {
    margin-right: 8px;
    font-size: 18px;
}

/* 选择工具栏 */
.selection-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    padding: 10px 0;
}

.selection-info {
    color: #606266;
    font-size: 14px;
}

.selection-actions .el-button {
    margin-left: 8px;
}

/* 步骤详情页面样式 */
.step-detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px 0;
    border-bottom: 1px solid #ebeef5;
}

.step-count-info {
    color: #606266;
    font-size: 14px;
}

.step-actions {
    display: flex;
    gap: 10px;
}

/* 无子流程提示样式 */
.no-sub-flows {
    text-align: center;
    color: #909399;
    font-size: 13px;
    padding: 20px;
}

.no-sub-flows i {
    margin-right: 5px;
}

/* 被叫号码卡片样式 */
.called-numbers-card {
    margin-top: 20px;
    border: 1px solid #e4e7ed;
    border-radius: 8px;
    background: #fafbfc;
}

.called-numbers-card .card-header {
    padding: 12px 16px;
    border-bottom: 1px solid #e4e7ed;
    display: flex;
    align-items: center;
    justify-content: space-between;
    background: #f5f7fa;
    border-radius: 8px 8px 0 0;
}

.called-numbers-card .card-header i {
    color: #67c23a;
    margin-right: 8px;
}

.called-numbers-card .card-body {
    padding: 16px;
}

/* 无被叫号码提示样式 */
.no-called-numbers {
    text-align: center;
    color: #909399;
    font-size: 13px;
    padding: 20px;
}

.no-called-numbers i {
    margin-right: 5px;
}

/* 号码配置表单样式 */
.number-config-form {
    margin-top: 20px;
    padding: 20px;
    background: #f8f9fa;
    border-radius: 8px;
    border: 1px solid #e4e7ed;
}

/* 步骤详情副标题样式 */
.step-detail-subtitle {
    padding: 10px 0 15px 0;
    margin-bottom: 15px;
    border-bottom: 1px solid #ebeef5;
    color: #606266;
    font-size: 14px;
    font-weight: 500;
}

.step-detail-subtitle i {
    margin-right: 8px;
    color: #409eff;
}

/* 文本溢出样式 */
.text-overflow {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    cursor: pointer;
}

/* 自定义气泡提示样式 */
.custom-tooltip {
    max-width: 400px !important;
    word-wrap: break-word;
    word-break: break-all;
    white-space: normal !important;
}

.custom-tooltip .el-tooltip__popper {
    max-width: 400px !important;
}

.custom-tooltip[x-placement^="top"] .el-popper__arrow::after {
    border-top-color: #303133;
}

.custom-tooltip[x-placement^="bottom"] .el-popper__arrow::after {
    border-bottom-color: #303133;
}

/* 响应式调整 */
@media (max-width: 1200px) {
    .step-line {
        width: 80px;
    }

    .custom-tooltip {
        max-width: 300px !important;
    }
}

@media (max-width: 768px) {
    .custom-tooltip {
        max-width: 250px !important;
    }
}
`;
document.head.appendChild(generateDialogStyle);
