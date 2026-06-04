import { ref, onUnmounted } from 'vue'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client/dist/sockjs'
import { ElNotification } from 'element-plus'

const wsUrl = import.meta.env.VITE_WS_URL || '/api/ws'

export function useWebSocket() {
  const connected = ref(false)
  const notifications = ref([])
  let client = null

  function connect(userId, token) {
    if (!userId) return

    client = new Client({
      webSocketFactory: () => new SockJS(wsUrl),
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 5000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,

      onConnect: () => {
        connected.value = true
        // 订阅个人通知频道
        client.subscribe(`/user/${userId}/topic/notifications`, (message) => {
          const data = JSON.parse(message.body)
          notifications.value.unshift(data)
          ElNotification({
            title: data.title || '新通知',
            message: data.content,
            type: 'info',
            duration: 4000
          })
        })
      },

      onDisconnect: () => {
        connected.value = false
      },

      onStompError: () => {
        connected.value = false
      }
    })

    client.activate()
  }

  function disconnect() {
    if (client) {
      client.deactivate()
      client = null
      connected.value = false
    }
  }

  onUnmounted(() => {
    disconnect()
  })

  return { connected, notifications, connect, disconnect }
}
