import mitt from 'mitt'

// 全局单例事件总线
// 禁止在其他模块中调用 mitt() 创建新实例
const eventBus = mitt()

export default eventBus
