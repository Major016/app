/**
 * 稳定版执行用例页面组件
 */

Vue.component('stable-execution-cases-page', {
    template: `
        <div class="execution-cases-page">
            <!-- 页面标题 -->
            <div style="margin-bottom: 20px; padding: 15px; background: #f8fafc; border-radius: 8px;">
                <div style="display: flex; align-items: center;">
                    <el-button 
                        type="text" 
                        @click="handleBack"
                        style="padding: 0; margin-right: 15px; font-size: 18px;">
                        <i class="fas fa-arrow-left"></i>
                    </el-button>
                    
                    <h3 style="margin: 0; margin-right: 15px;">{{ executionSet ? executionSet.set_name : '加载中...' }}</h3>

                    <div v-if="executionSet" style="display: flex; align-items: center; margin-right: 15px;">
                        <i :class="getStatusIcon(executionSet.status)" :style="getStatusIconStyle(executionSet.status)"></i>
                        <span style="margin-left: 5px;">{{ executionSet.status }}</span>
                    </div>

                    <div v-if="executionSet" style="width: 250px;">
                        <!-- 统计信息显示 -->
                        <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 3px;">
                            <span style="font-size: 11px; color: #666;">
                                总计: {{ executionSet.execution_result ? executionSet.execution_result.total : 0 }}
                            </span>
                            <span style="font-size: 11px; color: #67c23a;">
                                成功: {{ executionSet.execution_result ? executionSet.execution_result.success : 0 }}
                            </span>
                        </div>
                        <!-- 5状态进度条 -->
                        <div style="width: 100%; height: 10px; background-color: #f0f0f0; border-radius: 5px; overflow: hidden; position: relative;">
                            <div style="height: 100%; display: flex;">
                                <!-- 未执行 -->
                                <div
                                    v-if="getProgressWidth('not_executed', executionSet.execution_result) > 0"
                                    :style="{width: getProgressWidth('not_executed', executionSet.execution_result) + '%'}"
                                    style="background-color: #909399;"
                                    :title="'未执行: ' + (executionSet.execution_result ? executionSet.execution_result.not_executed : 0) + ' (' + (executionSet.execution_result ? executionSet.execution_result.not_executed_rate : 0) + '%)'">
                                </div>
                                <!-- 排队中 -->
                                <div
                                    v-if="getProgressWidth('queued', executionSet.execution_result) > 0"
                                    :style="{width: getProgressWidth('queued', executionSet.execution_result) + '%'}"
                                    style="background-color: #E6A23C;"
                                    :title="'排队中: ' + (executionSet.execution_result ? executionSet.execution_result.queued : 0) + ' (' + (executionSet.execution_result ? executionSet.execution_result.queued_rate : 0) + '%)'">
                                </div>
                                <!-- 执行中 -->
                                <div
                                    v-if="getProgressWidth('executing', executionSet.execution_result) > 0"
                                    :style="{width: getProgressWidth('executing', executionSet.execution_result) + '%'}"
                                    style="background-color: #409EFF;"
                                    :title="'执行中: ' + (executionSet.execution_result ? executionSet.execution_result.executing : 0) + ' (' + (executionSet.execution_result ? executionSet.execution_result.executing_rate : 0) + '%)'">
                                </div>
                                <!-- 执行成功 -->
                                <div
                                    v-if="getProgressWidth('success', executionSet.execution_result) > 0"
                                    :style="{width: getProgressWidth('success', executionSet.execution_result) + '%'}"
                                    style="background-color: #67C23A;"
                                    :title="'执行成功: ' + (executionSet.execution_result ? executionSet.execution_result.success : 0) + ' (' + (executionSet.execution_result ? executionSet.execution_result.success_rate : 0) + '%)'">
                                </div>
                                <!-- 执行失败 -->
                                <div
                                    v-if="getProgressWidth('failed', executionSet.execution_result) > 0"
                                    :style="{width: getProgressWidth('failed', executionSet.execution_result) + '%'}"
                                    style="background-color: #F56C6C;"
                                    :title="'执行失败: ' + (executionSet.execution_result ? executionSet.execution_result.failed : 0) + ' (' + (executionSet.execution_result ? executionSet.execution_result.failed_rate : 0) + '%)'">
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
                </div>
            </div>
            
            <!-- 操作按钮 -->
            <div style="margin-bottom: 20px;">
                <el-button type="primary" @click="handleAddCases">
                    <i class="fas fa-plus"></i>
                    添加用例
                </el-button>
                <el-button 
                    type="danger" 
                    @click="handleDeleteCases"
                    :disabled="selectedCases.length === 0">
                    <i class="fas fa-trash"></i>
                    删除用例
                </el-button>
                <el-button 
                    type="success" 
                    @click="handleBatchExecute"
                    :disabled="selectedCases.length === 0">
                    <i class="fas fa-play"></i>
                    批量执行
                </el-button>
                <el-button 
                    type="success" 
                    @click="handleExecuteAll">
                    <i class="fas fa-play-circle"></i>
                    全量执行
                </el-button>
                <el-button
                    type="warning"
                    @click="handleStopExecution">
                    <i class="fas fa-stop"></i>
                    停止执行
                </el-button>
            </div>
            
            <!-- 查询表单 -->
            <div style="background: #f8fafc; padding: 20px; border-radius: 8px; margin-bottom: 20px;">
                <el-form :model="searchForm" inline>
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
                    
                    <el-form-item label="执行结果">
                        <el-select
                            v-model="searchForm.execution_result"
                            placeholder="请选择执行结果"
                            clearable
                            style="width: 120px;">
                            <el-option label="未执行" value="未执行"></el-option>
                            <el-option label="排队中" value="排队中"></el-option>
                            <el-option label="执行中" value="执行中"></el-option>
                            <el-option label="执行成功" value="执行成功"></el-option>
                            <el-option label="执行失败" value="执行失败"></el-option>
                        </el-select>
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
            </div>
            
            <!-- 数据表格 -->
            <el-table
                :data="tableData"
                v-loading="loading"
                border
                stripe
                style="width: 100%;"
                @selection-change="handleSelectionChange">
                
                <el-table-column type="selection" width="55"></el-table-column>
                <el-table-column prop="case_code" label="用例编号" width="150">
                    <template slot-scope="scope">
                        <el-button
                            type="text"
                            @click="handleEditTestCase(scope.row)"
                            style="color: #409eff; font-weight: normal; padding: 0;">
                            {{ scope.row.case_code }}
                        </el-button>
                    </template>
                </el-table-column>
                <el-table-column prop="case_name" label="用例名称" min-width="200"></el-table-column>
                <el-table-column prop="priority" label="优先级" width="80" align="center">
                    <template slot-scope="scope">
                        <el-tag :type="getPriorityType(convertPriorityValue(scope.row.priority))" size="small">
                            {{ convertPriorityValue(scope.row.priority) }}
                        </el-tag>
                    </template>
                </el-table-column>
                
                <el-table-column label="执行结果" width="120" align="center">
                    <template slot-scope="scope">
                        <div style="display: flex; align-items: center; justify-content: center;">
                            <i :class="getExecutionResultIcon(scope.row.execution_result)" 
                               :style="getExecutionResultIconStyle(scope.row.execution_result)"></i>
                            <span style="margin-left: 5px; font-size: 12px;">{{ scope.row.execution_result || '未执行' }}</span>
                        </div>
                    </template>
                </el-table-column>
                
                <el-table-column prop="executed_by" label="执行人" width="100"></el-table-column>
                <el-table-column prop="execution_duration" label="执行耗时" width="100" align="center">
                    <template slot-scope="scope">
                        {{ formatDuration(scope.row.execution_duration) }}
                    </template>
                </el-table-column>
                <el-table-column prop="execution_start_time" label="执行开始时间" width="160">
                    <template slot-scope="scope">
                        {{ formatDateTime(scope.row.execution_start_time) }}
                    </template>
                </el-table-column>
                <el-table-column prop="execution_end_time" label="执行结束时间" width="160">
                    <template slot-scope="scope">
                        {{ formatDateTime(scope.row.execution_end_time) }}
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="180" fixed="right">
                    <template slot-scope="scope">
                        <div style="white-space: nowrap;">
                            <el-button type="text" size="small" @click="handleExecuteCase(scope.row)" style="margin-right: 5px;">
                                <i class="fas fa-play"></i>
                                执行
                            </el-button>
                            <el-button type="text" size="small" @click="handleViewDetails(scope.row)" style="margin-right: 5px;">
                                <i class="fas fa-eye"></i>
                                详情
                            </el-button>
                            <el-button type="text" size="small" style="color: #f56c6c;" @click="handleDeleteCase(scope.row)">
                                <i class="fas fa-trash"></i>
                                删除
                            </el-button>
                        </div>
                    </template>
                </el-table-column>
            </el-table>
            
            <!-- 分页 -->
            <div style="margin-top: 20px; text-align: right;">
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

            <!-- 添加用例对话框 -->
            <stable-add-cases-dialog
                v-if="executionSet && executionSet.id"
                :visible.sync="addCasesDialogVisible"
                :execution-set-id="executionSet.id"
                @success="handleAddCasesSuccess">
            </stable-add-cases-dialog>

            <!-- 测试用例编辑对话框 -->
            <stable-test-case-dialog
                :visible.sync="testCaseDialogVisible"
                :data="currentTestCase"
                @success="handleTestCaseDialogSuccess">
            </stable-test-case-dialog>

            <!-- 执行详情对话框 -->
            <el-dialog
                :title="getDialogTitle()"
                :visible.sync="detailsDialogVisible"
                width="90%"
                :close-on-click-modal="false">
                <div v-if="caseExecutionHistory" style="height: 600px;">
                    <el-row :gutter="20" style="height: 100%;">
                        <!-- 左侧：历史执行次数栏 -->
                        <el-col :span="6" style="height: 100%; border-right: 1px solid #e6e6e6;">
                            <div style="padding-right: 15px; height: 100%; overflow-y: auto;">
                                <h4 style="margin-top: 0; margin-bottom: 15px; color: #303133;">历史执行记录</h4>
                                <div v-if="caseExecutionHistory.execution_histories.length === 0"
                                     style="text-align: center; color: #909399; margin-top: 50px;">
                                    暂无执行历史
                                </div>
                                <div v-else>
                                    <div
                                        v-for="(history, index) in caseExecutionHistory.execution_histories"
                                        :key="history.id"
                                        class="history-item"
                                        :class="{ 'active': selectedHistoryId === history.id }"
                                        @click="handleSelectHistory(history.id)"
                                        style="padding: 12px; margin-bottom: 8px; border: 1px solid #e6e6e6; border-radius: 4px; cursor: pointer; transition: all 0.3s;">
                                        <div style="display: flex; align-items: center; flex-wrap: wrap;">
                                            <i :class="getHistoryIcon(history.execution_result)"
                                               :style="getHistoryIconStyle(history.execution_result)"
                                               style="margin-right: 8px; font-size: 16px;"></i>
                                            <span style="font-weight: bold; margin-right: 8px;">第{{ caseExecutionHistory.execution_histories.length - index }}次</span>
                                            <span style="font-size: 12px; color: #909399;">{{ formatDateTime(history.created_at) }}</span>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </el-col>

                        <!-- 右侧：用例执行详情栏 -->
                        <el-col :span="18" style="height: 100%;">
                            <div style="padding-left: 15px; height: 100%; overflow-y: auto;">
                                <div v-if="executionDetails">
                                    <!-- 用例快照信息 -->
                                    <el-card class="box-card" style="margin-bottom: 20px;">
                                        <div slot="header" class="clearfix">
                                            <span style="font-weight: bold;">用例快照信息</span>
                                        </div>
                                        <el-row :gutter="20">
                                            <el-col :span="8">
                                                <div class="detail-item">
                                                    <span class="detail-label">用例编号：</span>
                                                    <span>{{ caseExecutionHistory.case_info.case_code }}</span>
                                                </div>
                                            </el-col>
                                            <el-col :span="8">
                                                <div class="detail-item">
                                                    <span class="detail-label">用例名称：</span>
                                                    <span>{{ caseExecutionHistory.case_info.case_name }}</span>
                                                </div>
                                            </el-col>
                                            <el-col :span="8">
                                                <div class="detail-item">
                                                    <span class="detail-label">优先级：</span>
                                                    <el-tag :type="getPriorityTagType(getSnapshotValue('priority'))" size="small">
                                                        {{ getSnapshotValue('priority') }}
                                                    </el-tag>
                                                </div>
                                            </el-col>
                                        </el-row>
                                        <el-row :gutter="20" style="margin-top: 15px;">
                                            <el-col :span="8">
                                                <div class="detail-item">
                                                    <span class="detail-label">状态：</span>
                                                    <el-tag :type="getStatusTagType(getSnapshotValue('status'))" size="small">
                                                        {{ getSnapshotValue('status') }}
                                                    </el-tag>
                                                </div>
                                            </el-col>
                                            <el-col :span="8">
                                                <div class="detail-item">
                                                    <span class="detail-label">创建人：</span>
                                                    <span>{{ caseExecutionHistory.case_info.created_by }}</span>
                                                </div>
                                            </el-col>
                                            <el-col :span="8">
                                                <div class="detail-item">
                                                    <span class="detail-label">更新人：</span>
                                                    <span>{{ caseExecutionHistory.case_info.updated_by }}</span>
                                                </div>
                                            </el-col>
                                        </el-row>
                                        <el-row :gutter="20" style="margin-top: 15px;">
                                            <el-col :span="12">
                                                <div class="detail-item">
                                                    <span class="detail-label">创建时间：</span>
                                                    <span>{{ formatDateTime(caseExecutionHistory.case_info.created_at) }}</span>
                                                </div>
                                            </el-col>
                                            <el-col :span="12">
                                                <div class="detail-item">
                                                    <span class="detail-label">更新时间：</span>
                                                    <span>{{ formatDateTime(caseExecutionHistory.case_info.updated_at) }}</span>
                                                </div>
                                            </el-col>
                                        </el-row>
                                        <div v-if="caseExecutionHistory.case_info.precondition" style="margin-top: 15px;">
                                            <div class="detail-item">
                                                <span class="detail-label">用例描述：</span>
                                                <span>{{ caseExecutionHistory.case_info.precondition }}</span>
                                            </div>
                                        </div>
                                    </el-card>

                                    <!-- 用例执行信息 -->
                                    <el-card class="box-card" style="margin-bottom: 20px;">
                                        <div slot="header" class="clearfix">
                                            <span style="font-weight: bold;">用例执行信息</span>
                                        </div>
                        <el-row :gutter="20">
                            <el-col :span="8">
                                <div class="detail-item">
                                    <span class="detail-label">执行结果：</span>
                                    <el-tag :type="getResultTagType(executionDetails.history.execution_result)">
                                        {{ executionDetails.history.execution_result_name }}
                                    </el-tag>
                                </div>
                            </el-col>
                            <el-col :span="8">
                                <div class="detail-item">
                                    <span class="detail-label">执行人：</span>
                                    <span>{{ executionDetails.history.executor || '-' }}</span>
                                </div>
                            </el-col>
                            <el-col :span="8">
                                <div class="detail-item">
                                    <span class="detail-label">执行耗时：</span>
                                    <span>{{ executionDetails.history.execution_duration || 0 }}秒</span>
                                </div>
                            </el-col>
                        </el-row>
                        <el-row :gutter="20" style="margin-top: 15px;">
                            <el-col :span="12">
                                <div class="detail-item">
                                    <span class="detail-label">开始时间：</span>
                                    <span>{{ formatDateTime(executionDetails.history.start_time) }}</span>
                                </div>
                            </el-col>
                            <el-col :span="12">
                                <div class="detail-item">
                                    <span class="detail-label">结束时间：</span>
                                    <span>{{ formatDateTime(executionDetails.history.end_time) }}</span>
                                </div>
                            </el-col>
                        </el-row>
                        <div v-if="executionDetails.history.failure_reason" style="margin-top: 15px;">
                            <div class="detail-item">
                                <span class="detail-label">失败原因：</span>
                                <span style="color: #f56c6c;">{{ executionDetails.history.failure_reason }}</span>
                            </div>
                        </div>
                    </el-card>

                    <!-- 步骤执行结果 -->
                    <el-card class="box-card">
                        <div slot="header" class="clearfix">
                            <span style="font-weight: bold;">步骤执行结果</span>
                        </div>
                        <el-table :data="executionDetails.steps" border style="width: 100%">
                            <el-table-column prop="step_order" label="步骤序号" width="100" align="center"></el-table-column>
                            <el-table-column label="执行结果" width="120" align="center">
                                <template slot-scope="scope">
                                    <el-tag :type="scope.row.step_result === 1 ? 'success' : 'danger'">
                                        {{ scope.row.step_result_name }}
                                    </el-tag>
                                </template>
                            </el-table-column>
                            <el-table-column prop="actual_result" label="实际结果" min-width="300"></el-table-column>
                            <el-table-column label="录音" width="120" align="center">
                                <template slot-scope="scope">
                                    <el-button
                                        v-if="scope.row.oss_file_path"
                                        type="text"
                                        size="small"
                                        :loading="getAudioLoadingState(scope.row.oss_file_path)"
                                        @click="toggleAudioPlay(scope.row.oss_file_path)"
                                    >
                                        <i v-if="!getAudioLoadingState(scope.row.oss_file_path)" :class="getPlayButtonIcon(scope.row.oss_file_path)"></i>
                                        {{ getPlayButtonText(scope.row.oss_file_path) }}
                                    </el-button>
                                    <span v-else>-</span>
                                </template>
                            </el-table-column>
                            <el-table-column label="执行时间" width="180" align="center">
                                <template slot-scope="scope">
                                    {{ formatDateTime(scope.row.created_at) }}
                                </template>
                            </el-table-column>
                                        </el-table>
                                    </el-card>
                                </div>
                                <div v-else style="text-align: center; color: #909399; margin-top: 50px;">
                                    请选择左侧的历史执行记录查看详情
                                </div>
                            </div>
                        </el-col>
                    </el-row>
                </div>
                <div v-else style="text-align: center; color: #909399; margin-top: 50px;">
                    暂无执行历史数据
                </div>
                <div slot="footer" class="dialog-footer">
                    <el-button @click="handleCloseDetailsDialog">关闭</el-button>
                </div>
            </el-dialog>
        </div>
    `,
    
    props: {
        executionSet: {
            type: Object,
            required: true
        }
    },
    
    data() {
        return {
            loading: false,
            tableData: [],
            selectedCases: [],
            
            // 搜索表单
            searchForm: {
                case_code: '',
                case_name: '',
                priority: '',
                execution_result: ''
            },
            
            // 分页
            pagination: {
                page: 1,
                pageSize: 20,
                total: 0
            },

            // 添加用例对话框
            addCasesDialogVisible: false,

            // 测试用例编辑对话框
            testCaseDialogVisible: false,
            currentTestCase: null,

            // 执行详情对话框
            detailsDialogVisible: false,
            caseExecutionHistory: null,
            selectedHistoryId: null,
            executionDetails: null,

            // 轮询相关
            pollingTimer: null,
            isPolling: false,

            // 音频播放相关
            audioLoadingStates: {}, // 音频加载状态
            currentPlayingAudio: null, // 当前播放的音频元素
            currentPlayingPath: null, // 当前播放的文件路径
            audioPlayStates: {} // 音频播放状态
        };
    },
    
    mounted() {
        console.log('stable-execution-cases-page mounted, executionSet:', this.executionSet);
        // 组件挂载时，如果 executionSet 已经存在，则加载数据
        if (this.executionSet && this.executionSet.id) {
            this.loadData();
        }
    },

    beforeDestroy() {
        console.log('stable-execution-cases-page beforeDestroy');
        // 组件销毁前停止轮询
        this.stopPolling();

        // 清理所有音频资源
        this.cleanupAllAudioStates();
    },

    watch: {
        // 监听 executionSet 的变化
        executionSet: {
            handler(newVal, oldVal) {
                console.log('executionSet changed:', { newVal, oldVal });
                // 只有当executionSet真正发生变化时才重新加载数据
                if (newVal && newVal.id && (!oldVal || newVal.id !== oldVal.id)) {
                    console.log('executionSet ID changed, loading data');
                    this.loadData();
                } else if (newVal && oldVal && newVal.id === oldVal.id) {
                    // 同一个执行集的状态更新，只更新本地状态，不重新加载数据
                    console.log('executionSet status updated, checking polling');
                    this.checkNeedPolling();
                }
            },
            immediate: false // 移除immediate，避免重复加载
        }
    },
    
    methods: {
        // 加载数据
        async loadData() {
            // 安全检查：确保 executionSet 存在
            if (!this.executionSet || !this.executionSet.id) {
                console.warn('执行集信息不存在，跳过数据加载');
                return;
            }

            // 防止重复加载
            if (this.loading) {
                console.log('数据正在加载中，跳过重复请求');
                return;
            }

            try {
                this.loading = true;
                console.log('开始加载执行集数据:', this.executionSet.id);

                // 1. 更新执行集状态信息
                const executionSetResponse = await API.executionSets.get(this.executionSet.id);
                // 更新本地执行集信息（重要：用于轮询条件判断）
                this.executionSet = executionSetResponse;
                // 通知父组件更新执行集信息
                this.$emit('execution-set-updated', executionSetResponse);

                // 2. 加载用例列表数据
                const params = {
                    ...this.searchForm,
                    page: this.pagination.page,
                    page_size: this.pagination.pageSize
                };

                const response = await API.executionSets.getCases(this.executionSet.id, params);
                this.tableData = response.items || [];
                this.pagination.total = response.total || 0;

                // 检查是否需要轮询
                this.checkNeedPolling();

                console.log('数据加载完成');

            } catch (error) {
                console.error('加载数据失败:', error);
                this.$message.error('加载数据失败');
            } finally {
                this.loading = false;
            }
        },

        // 刷新数据（轮询使用）
        async refreshData() {
            // 安全检查：确保 executionSet 存在
            if (!this.executionSet || !this.executionSet.id) {
                console.warn('执行集信息不存在，跳过数据刷新');
                return;
            }

            try {
                console.log('轮询刷新数据:', this.executionSet.id);

                // 1. 刷新执行集信息（包括状态和执行结果）
                const executionSetResponse = await API.executionSets.get(this.executionSet.id);

                // 更新本地执行集信息（重要：用于轮询条件判断）
                this.executionSet = executionSetResponse;
                // 更新执行集信息，触发父组件更新
                this.$emit('execution-set-updated', executionSetResponse);

                // 2. 刷新用例列表数据
                const params = {
                    ...this.searchForm,
                    page: this.pagination.page,
                    page_size: this.pagination.pageSize
                };

                const casesResponse = await API.executionSets.getCases(this.executionSet.id, params);
                this.tableData = casesResponse.items || [];
                this.pagination.total = casesResponse.total || 0;

                // 检查是否需要继续轮询
                this.checkNeedPolling();

                console.log('轮询数据刷新完成，状态:', this.executionSet.status);

            } catch (error) {
                console.error('刷新数据失败:', error);
                // 刷新失败时不显示错误消息，避免干扰用户
            }
        },

        // 返回执行集列表
        handleBack() {
            console.log('点击返回按钮');
            // 停止轮询
            this.stopPolling();
            // 发射返回事件
            this.$emit('back-to-list');
        },
        
        // 选择变化
        handleSelectionChange(selection) {
            this.selectedCases = selection;
        },
        
        // 添加用例
        handleAddCases() {
            this.addCasesDialogVisible = true;
        },
        
        // 删除用例
        async handleDeleteCases() {
            if (this.executionSet.status === '执行中' || this.executionSet.status === '停止中') {
                this.$message.warning('当前执行集正处于执行中或停止中，请稍后操作！');
                return;
            }

            if (this.selectedCases.length === 0) {
                this.$message.warning('请先选择要删除的用例');
                return;
            }

            try {
                await this.$confirm(`确定要删除选中的 ${this.selectedCases.length} 个用例吗？`, '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                });

                // 批量删除用例
                const deletePromises = this.selectedCases.map(caseItem =>
                    API.executionSets.removeCaseFromSet(this.executionSet.id, caseItem.case_id)
                );

                await Promise.all(deletePromises);
                this.$message.success(`成功删除 ${this.selectedCases.length} 个用例`);
                this.selectedCases = [];
                this.loadData();
            } catch (error) {
                if (error !== 'cancel') {
                    console.error('批量删除用例失败:', error);
                    this.$message.error(error.message || '删除失败');
                }
            }
        },
        
        // 批量执行
        async handleBatchExecute() {
            if (this.executionSet.status === '执行中' || this.executionSet.status === '停止中') {
                this.$message.warning('当前执行集正处于执行中或停止中，请稍后操作！');
                return;
            }

            if (this.selectedCases.length === 0) {
                this.$message.warning('请选择要执行的用例');
                return;
            }

            try {
                const caseIds = this.selectedCases.map(c => c.case_id);
                await API.executionSets.execute(this.executionSet.id, { case_ids: caseIds });
                this.$message.success('执行请求已发送，请等待执行完成！');
                // 执行后立即加载数据，loadData中会自动检查是否需要轮询
                this.loadData();
            } catch (error) {
                console.error('批量执行失败:', error);
                this.$message.error(error.message || '批量执行失败');
            }
        },
        
        // 全量执行
        async handleExecuteAll() {
            if (this.executionSet.status === '执行中' || this.executionSet.status === '停止中') {
                this.$message.warning('当前执行集正处于执行中或停止中，请稍后操作！');
                return;
            }

            if (this.tableData.length === 0) {
                this.$message.warning('当前执行集中没有用例');
                return;
            }

            try {
                const caseIds = this.tableData.map(c => c.case_id);
                await API.executionSets.execute(this.executionSet.id, { case_ids: caseIds });
                this.$message.success('执行请求已发送，请等待执行完成！');
                // 执行后立即加载数据，loadData中会自动检查是否需要轮询
                this.loadData();
            } catch (error) {
                console.error('全量执行失败:', error);
                this.$message.error(error.message || '全量执行失败');
            }
        },
        
        // 停止执行
        async handleStopExecution() {
            if (!this.executionSet) {
                this.$message.warning('请先选择执行集');
                return;
            }

            const status = this.executionSet.status;

            if (status === '已停止') {
                this.$message.info('执行集当前已停止，无需操作');
                return;
            }

            if (status === '停止中') {
                this.$message.info('执行集正在停止中，请稍等...');
                return;
            }

            if (status === '执行中') {
                try {
                    await this.$confirm('确定停止执行吗？正在执行的用例将被中断，排队中的用例将被取消。', '提示', {
                        confirmButtonText: '确定',
                        cancelButtonText: '取消',
                        type: 'warning'
                    });

                    await API.executionSets.stop(this.executionSet.id);
                    this.$message.success('停止请求已发送，请等待停止完成！');
                    this.loadData();
                } catch (error) {
                    if (error !== 'cancel') {
                        console.error('停止执行失败:', error);
                        this.$message.error(error.message || '停止执行失败');
                    }
                }
            } else {
                this.$message.warning(`当前执行集状态为'${status}'，无法执行停止操作`);
            }
        },
        
        // 执行单个用例
        async handleExecuteCase(row) {
            if (this.executionSet.status === '执行中' || this.executionSet.status === '停止中') {
                this.$message.warning('当前执行集正处于执行中或停止中，请稍后操作！');
                return;
            }

            try {
                await API.executionSets.execute(this.executionSet.id, { case_ids: [row.case_id] });
                this.$message.success('执行请求已发送，请等待执行完成！');
                // 执行后立即加载数据，loadData中会自动检查是否需要轮询
                this.loadData();
            } catch (error) {
                console.error('执行用例失败:', error);
                this.$message.error(error.message || '执行用例失败');
            }
        },
        
        // 查看详情
        async handleViewDetails(row) {
            try {
                // 获取用例的所有执行历史
                const response = await API.executionSets.getCaseExecutionHistory(
                    this.executionSet.id,
                    row.case_id
                );

                this.caseExecutionHistory = response;

                // 如果有执行历史，默认选中第一个（最新的）
                if (response.execution_histories && response.execution_histories.length > 0) {
                    this.selectedHistoryId = response.execution_histories[0].id;
                    await this.loadExecutionDetails(row.case_id, this.selectedHistoryId);
                } else {
                    this.executionDetails = null;
                }

                this.detailsDialogVisible = true;
            } catch (error) {
                console.error('获取执行历史失败:', error);
                this.$message.error('获取执行历史失败');
            }
        },

        // 加载执行详情
        async loadExecutionDetails(caseId, historyId) {
            try {
                // 清理之前的音频播放状态
                this.cleanupAllAudioStates();

                const response = await API.executionSets.getExecutionDetails(
                    this.executionSet.id,
                    caseId,
                    historyId
                );
                this.executionDetails = response;
            } catch (error) {
                console.error('获取执行详情失败:', error);
                this.$message.error('获取执行详情失败');
            }
        },

        // 选择历史记录
        async handleSelectHistory(historyId) {
            // 如果选择的是同一个历史记录，不需要重新加载
            if (this.selectedHistoryId === historyId) {
                return;
            }

            // 清理之前的音频播放状态
            this.cleanupAllAudioStates();

            this.selectedHistoryId = historyId;
            const caseId = this.caseExecutionHistory.case_info.id;
            await this.loadExecutionDetails(caseId, historyId);
        },
        
        // 删除单个用例
        async handleDeleteCase(row) {
            if (this.executionSet.status === '执行中' || this.executionSet.status === '停止中') {
                this.$message.warning('当前执行集正处于执行中或停止中，请稍后操作！');
                return;
            }

            try {
                await this.$confirm('确定要从执行集中删除这个用例吗？', '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                });

                console.log('删除用例参数:', this.executionSet.id, row.case_id);
                console.log('API方法:', API.executionSets.removeCaseFromSet);

                await API.executionSets.removeCaseFromSet(this.executionSet.id, row.case_id);
                this.$message.success('删除成功');
                this.loadData();
            } catch (error) {
                if (error !== 'cancel') {
                    console.error('删除用例失败:', error);
                    console.error('错误详情:', error.response || error);
                    this.$message.error(error.message || error.response?.data?.detail || '删除失败');
                }
            }
        },
        
        // 搜索
        handleSearch() {
            this.pagination.page = 1;
            this.loadData();
        },
        
        // 重置
        handleReset() {
            this.searchForm = {
                case_code: '',
                case_name: '',
                priority: '',
                execution_result: ''
            };
            this.pagination.page = 1;
            this.loadData();
        },
        
        // 分页
        handleSizeChange(val) {
            this.pagination.pageSize = val;
            this.pagination.page = 1;
            this.loadData();
        },
        
        handleCurrentChange(val) {
            this.pagination.page = val;
            this.loadData();
        },
        
        // 轮询相关方法
        startPolling() {
            if (this.isPolling) {
                console.log('轮询已在进行中，跳过重复启动');
                return;
            }

            this.isPolling = true;
            this.pollingTimer = setInterval(() => {
                this.refreshData();
            }, 3000); // 每3秒轮询一次，提高响应速度

            console.log('开始轮询执行状态，间隔3秒');
        },

        stopPolling() {
            if (this.pollingTimer) {
                clearInterval(this.pollingTimer);
                this.pollingTimer = null;
            }
            this.isPolling = false;
            console.log('停止轮询执行状态');
        },

        checkNeedPolling() {
            // 检查是否需要轮询：执行集状态为执行中或停止中
            const needPolling = this.executionSet &&
                               (this.executionSet.status === '执行中' || this.executionSet.status === '停止中');

            console.log('checkNeedPolling:', {
                executionSetStatus: this.executionSet ? this.executionSet.status : 'null',
                needPolling,
                isPolling: this.isPolling
            });

            if (needPolling && !this.isPolling) {
                console.log('开始轮询 - 执行集状态需要轮询');
                this.startPolling();
            } else if (!needPolling && this.isPolling) {
                console.log('停止轮询 - 执行集状态不需要轮询');
                this.stopPolling();
            }
        },

        // 工具方法
        getStatusIcon(status) {
            const icons = {
                '已停止': 'fas fa-stop-circle',
                '执行中': 'fas fa-play-circle fa-spin',
                '停止中': 'fas fa-pause-circle fa-spin'
            };
            return icons[status] || 'fas fa-question-circle';
        },

        getStatusIconStyle(status) {
            const styles = {
                '已停止': 'color: #909399;',
                '执行中': 'color: #67c23a;',
                '停止中': 'color: #e6a23c;'
            };
            return styles[status] || 'color: #909399;';
        },

        // 获取执行结果标签类型
        getResultTagType(result) {
            const types = {
                0: 'info',     // 未执行
                1: 'warning',  // 排队中
                2: 'primary',  // 执行中
                3: 'success',  // 执行成功
                4: 'danger'    // 执行失败
            };
            return types[result] || 'info';
        },

        // 格式化日期时间
        formatDateTime(dateTimeStr) {
            if (!dateTimeStr) return '-';
            try {
                const date = new Date(dateTimeStr);
                return date.toLocaleString('zh-CN', {
                    year: 'numeric',
                    month: '2-digit',
                    day: '2-digit',
                    hour: '2-digit',
                    minute: '2-digit',
                    second: '2-digit'
                });
            } catch (e) {
                return dateTimeStr;
            }
        },

        // 获取对话框标题
        getDialogTitle() {
            if (this.caseExecutionHistory && this.caseExecutionHistory.case_info) {
                const caseInfo = this.caseExecutionHistory.case_info;
                return `${caseInfo.case_code} - ${caseInfo.case_name}`;
            }
            return '执行详情';
        },

        // 获取历史记录图标
        getHistoryIcon(result) {
            const icons = {
                0: 'fas fa-circle',     // 未执行
                1: 'fas fa-clock',      // 排队中
                2: 'fas fa-spinner',    // 执行中
                3: 'fas fa-check-circle', // 执行成功
                4: 'fas fa-times-circle'  // 执行失败
            };
            return icons[result] || 'fas fa-question-circle';
        },

        // 获取历史记录图标样式
        getHistoryIconStyle(result) {
            const styles = {
                0: 'color: #909399;',   // 未执行 - 灰色
                1: 'color: #e6a23c;',   // 排队中 - 橙色
                2: 'color: #409eff;',   // 执行中 - 蓝色
                3: 'color: #67c23a;',   // 执行成功 - 绿色
                4: 'color: #f56c6c;'    // 执行失败 - 红色
            };
            return styles[result] || 'color: #909399;';
        },

        // 获取优先级标签类型
        getPriorityTagType(priority) {
            const types = {
                'P0': 'danger',
                'P1': 'warning',
                'P2': 'info'
            };
            return types[priority] || 'info';
        },

        // 获取用例快照值
        getSnapshotValue(field) {
            if (!this.executionDetails || !this.executionDetails.history || !this.executionDetails.history.case_snapshot) {
                return '-';
            }

            try {
                const snapshot = typeof this.executionDetails.history.case_snapshot === 'string'
                    ? JSON.parse(this.executionDetails.history.case_snapshot)
                    : this.executionDetails.history.case_snapshot;

                const value = snapshot[field];
                if (value === undefined || value === null) {
                    return '-';
                }

                // 根据字段类型进行转换
                if (field === 'priority') {
                    return this.convertPriorityValue(value);
                } else if (field === 'status') {
                    return this.convertStatusValue(value);
                }

                return value;
            } catch (e) {
                console.error('解析用例快照失败:', e);
                return '-';
            }
        },

        // 转换优先级值
        convertPriorityValue(value) {
            const priorityMap = {
                0: 'P0',
                1: 'P1',
                2: 'P2',
                '0': 'P0',
                '1': 'P1',
                '2': 'P2'
            };
            return priorityMap[value] || value;
        },

        // 转换状态值
        convertStatusValue(value) {
            const statusMap = {
                0: '禁用',
                1: '启用',
                '0': '禁用',
                '1': '启用'
            };
            return statusMap[value] || value;
        },

        // 获取状态标签类型
        getStatusTagType(status) {
            const types = {
                '启用': 'success',
                '禁用': 'danger'
            };
            return types[status] || 'info';
        },
        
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
        
        getPriorityType(priority) {
            const types = {
                'P0': 'danger',
                'P1': 'warning',
                'P2': 'info'
            };
            return types[priority] || 'info';
        },
        
        getExecutionResultIcon(result) {
            const icons = {
                '未执行': 'fas fa-circle',
                '排队中': 'fas fa-clock fa-spin',
                '执行中': 'fas fa-spinner fa-spin',
                '执行成功': 'fas fa-check-circle',
                '执行失败': 'fas fa-times-circle'
            };
            return icons[result] || 'fas fa-circle';
        },
        
        getExecutionResultIconStyle(result) {
            const styles = {
                '未执行': 'color: #c0c4cc;',
                '排队中': 'color: #e6a23c;',
                '执行中': 'color: #409eff;',
                '执行成功': 'color: #67c23a;',
                '执行失败': 'color: #f56c6c;'
            };
            return styles[result] || 'color: #c0c4cc;';
        },
        
        formatDateTime(dateTime) {
            if (!dateTime) return '';
            return new Date(dateTime).toLocaleString('zh-CN');
        },
        
        formatDuration(duration) {
            if (!duration) return '';
            if (duration < 60) {
                return `${duration}秒`;
            } else if (duration < 3600) {
                return `${Math.floor(duration / 60)}分${duration % 60}秒`;
            } else {
                const hours = Math.floor(duration / 3600);
                const minutes = Math.floor((duration % 3600) / 60);
                const seconds = duration % 60;
                return `${hours}时${minutes}分${seconds}秒`;
            }
        },

        // 添加用例成功回调
        handleAddCasesSuccess() {
            this.loadData();
        },

        // 编辑测试用例
        async handleEditTestCase(row) {
            try {
                // 获取完整的测试用例数据，包括步骤信息
                const response = await API.testCases.get(row.case_id);
                this.currentTestCase = response;
                this.testCaseDialogVisible = true;
            } catch (error) {
                console.error('获取测试用例详情失败:', error);
                this.$message.error('获取测试用例详情失败: ' + (error.message || '未知错误'));
            }
        },

        // 测试用例编辑成功回调
        handleTestCaseDialogSuccess() {
            this.testCaseDialogVisible = false;
            this.currentTestCase = null;
            // 刷新当前页面的数据
            this.loadData();
        },

        // 音频播放相关方法

        // 生成音频状态的唯一键 - ossFilePath已包含uuid，足够唯一
        getAudioStateKey(ossFilePath) {
            return `${this.selectedHistoryId}_${ossFilePath}`;
        },

        // 获取音频加载状态
        getAudioLoadingState(ossFilePath) {
            const audioKey = this.getAudioStateKey(ossFilePath);
            return this.audioLoadingStates[audioKey] || false;
        },

        // 切换音频播放状态 - 严格按照状态转换图实现
        async toggleAudioPlay(ossFilePath) {
            if (!ossFilePath) return;

            const audioKey = this.getAudioStateKey(ossFilePath);
            const currentState = this.audioPlayStates[audioKey] || 'idle';

            console.log(`[音频控制] 点击音频: ${audioKey}, 当前状态: ${currentState}, 全局播放: ${this.currentPlayingPath}`);

            // 状态转换逻辑
            switch (currentState) {
                case 'idle':
                    // IDLE -> LOADING -> PLAYING
                    await this.startPlayAudio(ossFilePath, audioKey);
                    break;

                case 'playing':
                    // PLAYING -> PAUSED
                    this.pauseAudio(audioKey);
                    break;

                case 'paused':
                    // PAUSED -> LOADING -> PLAYING
                    await this.resumeAudio(audioKey);
                    break;

                case 'loading':
                    // 加载中，忽略点击
                    console.log(`[音频控制] 音频正在加载中，忽略点击: ${audioKey}`);
                    break;

                default:
                    console.warn(`[音频控制] 未知状态: ${currentState}`);
                    break;
            }
        },

        // 开始播放音频 - 新的状态控制方法
        async startPlayAudio(ossFilePath, audioKey) {
            console.log(`[音频控制] 开始播放: ${audioKey}`);

            // 停止任何正在播放的音频（确保全局只有一个音频播放）
            this.stopAllAudio();

            // 设置为加载状态
            this.$set(this.audioPlayStates, audioKey, 'loading');

            try {
                // 开始播放
                await this.playAudio(ossFilePath, audioKey);
            } catch (error) {
                console.error(`[音频控制] 播放失败: ${audioKey}`, error);
                // 加载失败 -> IDLE
                this.$set(this.audioPlayStates, audioKey, 'idle');
            }
        },

        // 暂停音频
        pauseAudio(audioKey) {
            console.log(`[音频控制] 暂停播放: ${audioKey}`);

            if (this.currentPlayingAudio && this.currentPlayingPath === audioKey) {
                this.currentPlayingAudio.pause();
                // PLAYING -> PAUSED
                this.$set(this.audioPlayStates, audioKey, 'paused');
            }
        },

        // 继续播放音频
        async resumeAudio(audioKey) {
            console.log(`[音频控制] 继续播放: ${audioKey}`);

            // 停止其他音频（确保全局只有一个音频播放）
            this.stopAllAudio();

            // 设置为加载状态
            this.$set(this.audioPlayStates, audioKey, 'loading');

            if (this.currentPlayingAudio && this.currentPlayingPath === audioKey) {
                // 继续播放同一个音频
                this.currentPlayingAudio.play();
                // LOADING -> PLAYING
                this.$set(this.audioPlayStates, audioKey, 'playing');
            } else {
                // 重新加载音频（可能之前的音频已被清理）
                const ossFilePath = audioKey.split('_').slice(1).join('_');
                try {
                    await this.playAudio(ossFilePath, audioKey);
                } catch (error) {
                    console.error(`[音频控制] 继续播放失败: ${audioKey}`, error);
                    // 加载失败 -> IDLE
                    this.$set(this.audioPlayStates, audioKey, 'idle');
                }
            }
        },

        // 停止所有音频播放
        stopAllAudio() {
            console.log(`[音频控制] 停止所有音频播放`);

            // 将所有非idle状态的音频设置为idle
            Object.keys(this.audioPlayStates).forEach(key => {
                const state = this.audioPlayStates[key];
                if (state !== 'idle') {
                    console.log(`[音频控制] 重置音频状态: ${key} ${state} -> idle`);
                    this.$set(this.audioPlayStates, key, 'idle');
                }
            });

            // 停止当前播放的音频
            if (this.currentPlayingAudio) {
                try {
                    this.currentPlayingAudio.pause();
                    this.currentPlayingAudio.currentTime = 0;
                } catch (error) {
                    console.warn(`[音频控制] 停止音频时出错:`, error);
                }

                // 清理资源
                const audioUrl = this.currentPlayingAudio.src;
                this.cleanupAudio(this.currentPlayingPath, audioUrl);

                this.currentPlayingAudio = null;
                this.currentPlayingPath = null;
            }
        },

        // 播放音频
        async playAudio(ossFilePath, audioKey = null) {
            try {
                // 如果没有提供audioKey，则生成一个
                if (!audioKey) {
                    audioKey = this.getAudioStateKey(ossFilePath);
                }

                // 设置加载状态
                this.$set(this.audioLoadingStates, audioKey, true);

                // 解析OSS文件路径
                const { bucketName, filePath } = this.parseOssPath(ossFilePath);

                if (!bucketName || !filePath) {
                    throw new Error('无效的OSS文件路径');
                }

                // 获取音频流
                const response = await API.ossFiles.streamAudio(bucketName, filePath);

                if (!response.ok) {
                    throw new Error(`获取音频失败: ${response.status} ${response.statusText}`);
                }

                // 创建音频URL
                const audioBlob = await response.blob();
                const audioUrl = URL.createObjectURL(audioBlob);

                // 创建音频元素
                const audio = new Audio(audioUrl);

                // 设置音频事件监听器 - 按照状态转换图
                audio.addEventListener('loadstart', () => {
                    console.log(`[音频事件] loadstart: ${audioKey}`);
                    this.$set(this.audioLoadingStates, audioKey, true);
                });

                audio.addEventListener('canplay', () => {
                    console.log(`[音频事件] canplay: ${audioKey}`);
                    this.$set(this.audioLoadingStates, audioKey, false);
                });

                audio.addEventListener('play', () => {
                    console.log(`[音频事件] play: ${audioKey}`);
                    // LOADING -> PLAYING
                    this.$set(this.audioPlayStates, audioKey, 'playing');
                });

                audio.addEventListener('pause', () => {
                    console.log(`[音频事件] pause: ${audioKey}`);
                    // 只有在当前播放的音频暂停时才设置为paused状态
                    if (this.currentPlayingPath === audioKey) {
                        this.$set(this.audioPlayStates, audioKey, 'paused');
                    }
                });

                audio.addEventListener('ended', () => {
                    console.log(`[音频事件] ended: ${audioKey}`);
                    // PLAYING -> IDLE (播放完成)
                    this.$set(this.audioPlayStates, audioKey, 'idle');
                    this.cleanupAudio(audioKey, audioUrl);
                });

                audio.addEventListener('error', (e) => {
                    console.error(`[音频事件] error: ${audioKey}`, e);
                    this.$message.error('音频播放失败');
                    this.$set(this.audioLoadingStates, audioKey, false);
                    // LOADING -> IDLE (加载失败)
                    this.$set(this.audioPlayStates, audioKey, 'idle');
                    this.cleanupAudio(audioKey, audioUrl);
                });

                // 开始播放
                this.currentPlayingAudio = audio;
                this.currentPlayingPath = audioKey;

                await audio.play();

            } catch (error) {
                console.error('播放音频失败:', error);
                this.$message.error(error.message || '播放音频失败');
                this.$set(this.audioLoadingStates, audioKey, false);
                this.$set(this.audioPlayStates, ossFilePath, 'error');
            }
        },

        // 停止当前播放的音频 - 按照状态转换图重置为idle
        stopCurrentAudio() {
            if (this.currentPlayingAudio) {
                console.log(`[音频控制] 停止当前音频播放: ${this.currentPlayingPath}`);

                try {
                    this.currentPlayingAudio.pause();
                    this.currentPlayingAudio.currentTime = 0;
                } catch (error) {
                    console.warn(`[音频控制] 停止音频播放时出错:`, error);
                }

                // 清理状态 - 重置为idle
                if (this.currentPlayingPath) {
                    this.$set(this.audioPlayStates, this.currentPlayingPath, 'idle');
                }

                // 清理音频资源
                const audioUrl = this.currentPlayingAudio.src;
                this.cleanupAudio(this.currentPlayingPath, audioUrl);

                // 重置当前播放状态
                this.currentPlayingAudio = null;
                this.currentPlayingPath = null;
            }
        },

        // 清理所有音频状态 - 确保完全重置
        cleanupAllAudioStates() {
            console.log(`[音频控制] 清理所有音频状态`);

            // 停止所有音频播放
            this.stopAllAudio();

            // 重置所有状态为空对象
            this.audioPlayStates = {};
            this.audioLoadingStates = {};
            this.currentPlayingAudio = null;
            this.currentPlayingPath = null;

            console.log(`[音频控制] 已清理所有音频播放状态`);
        },

        // 处理详情对话框关闭
        handleCloseDetailsDialog() {
            // 清理音频播放状态
            this.cleanupAllAudioStates();

            // 关闭对话框
            this.detailsDialogVisible = false;

            // 清理相关数据
            this.caseExecutionHistory = null;
            this.selectedHistoryId = null;
            this.executionDetails = null;

            console.log('详情对话框已关闭，状态已清理');
        },

        // 清理音频资源 - 修正：确保正确清理blob URL和状态
        cleanupAudio(audioKey, audioUrl) {
            console.log('清理音频资源:', audioKey, audioUrl);

            // 清理blob URL
            if (audioUrl && audioUrl.startsWith('blob:')) {
                try {
                    URL.revokeObjectURL(audioUrl);
                    console.log('已释放blob URL:', audioUrl);
                } catch (error) {
                    console.warn('释放blob URL失败:', error);
                }
            }

            // 清理当前播放状态
            if (this.currentPlayingPath === audioKey) {
                this.currentPlayingAudio = null;
                this.currentPlayingPath = null;
                console.log('已清理当前播放状态');
            }
        },

        // 解析OSS文件路径
        parseOssPath(ossFilePath) {
            try {
                // 支持多种格式的OSS路径
                // 格式1: bucket/path/to/file.wav
                // 格式2: oss://bucket/path/to/file.wav
                // 格式3: path/to/file.wav (使用默认bucket)

                let bucketName, filePath;

                if (ossFilePath.startsWith('oss://')) {
                    // 格式2: oss://bucket/path/to/file.wav
                    const pathWithoutProtocol = ossFilePath.substring(6);
                    const firstSlashIndex = pathWithoutProtocol.indexOf('/');
                    if (firstSlashIndex > 0) {
                        bucketName = pathWithoutProtocol.substring(0, firstSlashIndex);
                        filePath = pathWithoutProtocol.substring(firstSlashIndex + 1);
                    }
                } else if (ossFilePath.includes('/') && !ossFilePath.startsWith('/')) {
                    // 可能是格式1或格式3
                    const parts = ossFilePath.split('/');
                    if (parts.length >= 2) {
                        // 检查第一部分是否像bucket名称
                        if (parts[0].includes('-') || parts[0].length > 10) {
                            // 格式1: bucket/path/to/file.wav
                            bucketName = parts[0];
                            filePath = parts.slice(1).join('/');
                        } else {
                            // 格式3: path/to/file.wav (使用默认bucket)
                            bucketName = 'lattebank-htestauto-sit'; // 默认bucket
                            filePath = ossFilePath;
                        }
                    }
                } else {
                    // 单个文件名，使用默认bucket和路径
                    bucketName = 'lattebank-htestauto-sit';
                    filePath = `test_fairy/${ossFilePath}`;
                }

                return { bucketName, filePath };
            } catch (error) {
                console.error('解析OSS路径失败:', error);
                return { bucketName: null, filePath: null };
            }
        },

        // 获取播放按钮图标
        getPlayButtonIcon(ossFilePath) {
            const audioKey = this.getAudioStateKey(ossFilePath);
            const state = this.audioPlayStates[audioKey];

            switch (state) {
                case 'playing':
                    return 'fas fa-pause';
                case 'paused':
                    return 'fas fa-play';
                case 'error':
                    return 'fas fa-exclamation-triangle';
                default:
                    return 'fas fa-play';
            }
        },

        // 获取播放按钮文本
        getPlayButtonText(ossFilePath) {
            const audioKey = this.getAudioStateKey(ossFilePath);
            const state = this.audioPlayStates[audioKey];
            const isLoading = this.audioLoadingStates[audioKey];

            if (isLoading) {
                return '加载中';
            }

            switch (state) {
                case 'playing':
                    return '暂停';
                case 'paused':
                    return '继续';
                case 'error':
                    return '错误';
                default:
                    return '播放';
            }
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
        }
    }
});

// 添加CSS样式
const executionCasesStyle = document.createElement('style');
executionCasesStyle.textContent = `
.history-item {
    transition: all 0.3s;
}

.history-item:hover {
    background-color: #f5f7fa;
    border-color: #c6e2ff;
}

.history-item.active {
    background-color: #ecf5ff;
    border-color: #409eff;
}

.detail-item {
    margin-bottom: 10px;
}

.detail-label {
    font-weight: bold;
    color: #606266;
    margin-right: 8px;
}

.box-card {
    margin-bottom: 20px;
}

.dialog-footer {
    text-align: right;
}
`;
document.head.appendChild(executionCasesStyle);
