import { ref } from 'vue'

/**
 * 视频播放状态机
 * idle → loading → playing → ended → idle
 * idle → loading → error → idle (降级)
 */
export function useVideoPlayer() {
  const state = ref('idle') // 'idle' | 'loading' | 'playing' | 'ended' | 'error'

  function play() {
    state.value = 'loading'
  }

  function onLoaded() {
    if (state.value === 'loading') {
      state.value = 'playing'
    }
  }

  function onEnded() {
    state.value = 'ended'
    // 延迟恢复 idle（展示封面图）
    setTimeout(() => {
      if (state.value === 'ended') {
        state.value = 'idle'
      }
    }, 500)
  }

  function onError() {
    state.value = 'error'
  }

  function reset() {
    state.value = 'idle'
  }

  return {
    state,
    play,
    onLoaded,
    onEnded,
    onError,
    reset,
  }
}
