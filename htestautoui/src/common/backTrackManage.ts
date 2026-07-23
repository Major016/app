// 回溯任务主任务-执行状态
export const BACK_TRACK_EXECUTION_STASTUS: { [key: string]: string } = {
  TIME_WAIT: '时间等待',
  INIT: '未开始',
  RUNNING: '运行中',
  SUCCESS: '成功',
  FAILED: '失败',
  STOP: '停止',
};
export const BACK_TRACK_EXECUTION_STASTUS_COLOR: { [key: string]: string } = {
  // TIME_WAIT: '时间等待',
  // INIT: '未开始',
  RUNNING: '#4E8CE5',
  SUCCESS: 'green',
  FAILED: 'red',
  STOP: 'orange',
};

// 回溯任务主任务-任务执行方式
export const backTrackExecuMOde: { [key: string]: string } = {
  INSTANT: '立即执行',
  SCHEDULED_TIME: '约定时间',
};
