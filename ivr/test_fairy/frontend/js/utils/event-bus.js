/**
 * 简单的事件总线，用于页面间通信
 */
class EventBus {
    constructor() {
        this.events = {};
    }

    // 监听事件
    on(event, callback) {
        if (!this.events[event]) {
            this.events[event] = [];
        }
        this.events[event].push(callback);
    }

    // 移除事件监听
    off(event, callback) {
        if (!this.events[event]) return;
        
        const index = this.events[event].indexOf(callback);
        if (index > -1) {
            this.events[event].splice(index, 1);
        }
    }

    // 触发事件
    emit(event, data) {
        if (!this.events[event]) return;
        
        this.events[event].forEach(callback => {
            try {
                callback(data);
            } catch (error) {
                console.error('EventBus callback error:', error);
            }
        });
    }

    // 移除所有事件监听
    clear() {
        this.events = {};
    }
}

// 创建全局事件总线实例
window.EventBus = new EventBus();

// 定义事件类型常量
window.EventTypes = {
    EXECUTION_STARTED: 'execution_started',
    EXECUTION_STOPPED: 'execution_stopped',
    EXECUTION_STATUS_CHANGED: 'execution_status_changed'
};
