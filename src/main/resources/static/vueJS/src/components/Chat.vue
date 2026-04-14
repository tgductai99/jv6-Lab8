<template>
  <div style="display:flex;gap:20px;width:800px;margin:auto">

    <!-- ONLINE USERS -->
    <div style="width:200px;border:1px solid #ccc;padding:10px">
      <h3>Online</h3>
      <ul>
        <li v-for="(u,i) in users" :key="i">{{ u }}</li>
      </ul>
    </div>

    <!-- CHAT -->
    <div style="flex:1">
      <h2>Bài 2 - Chat Online</h2>

      <input v-model="username" placeholder="Nhập tên" />

      <!-- CONNECT / DISCONNECT -->
      <div style="margin:10px 0">
        <button @click="connect" :disabled="connected">Connect</button>
        <button @click="disconnect" :disabled="!connected">Disconnect</button>
      </div>

      <div style="border:1px solid #ccc;height:300px;overflow:auto;padding:10px">
        <div v-for="(m,i) in messages" :key="i">
          <b>{{ m.from }}:</b> {{ m.content }}
        </div>
      </div>

      <input v-model="message" placeholder="Tin nhắn" />
      <button @click="send">Send</button>
    </div>

  </div>
</template>

<script>
import SockJS from "sockjs-client"
import { Client } from "@stomp/stompjs"

export default {
  data() {
    return {
      stompClient: null,
      username: "",
      message: "",
      messages: [],
      users: [],
      connected: false
    }
  },

  methods: {

    // CONNECT
    connect() {
      if (!this.username) {
        alert("Nhập tên trước!")
        return
      }

      const socket = new SockJS("http://localhost:8080/poly")

      this.stompClient = new Client({
        webSocketFactory: () => socket,
        reconnectDelay: 0
      })

      this.stompClient.onConnect = () => {

        this.connected = true

        // CHAT
        this.stompClient.subscribe("/topic/simple-chat", (msg) => {
          this.messages.push(JSON.parse(msg.body))
        })

        // USERS ONLINE
        this.stompClient.subscribe("/topic/users", (msg) => {
          const data = JSON.parse(msg.body)
          this.users = data.content ? data.content.split(",") : []
        })

        // JOIN USER
        this.stompClient.publish({
          destination: "/app/username",
          body: JSON.stringify({
            from: this.username
          })
        })
      }

      this.stompClient.activate()
    },

    // SEND MESSAGE
    send() {
      if (!this.connected) return

      this.stompClient.publish({
        destination: "/app/simple-chat",
        body: JSON.stringify({
          from: this.username,
          content: this.message
        })
      })

      this.message = ""
    },

    // ❌ DISCONNECT
    disconnect() {
      if (this.stompClient) {

        // gửi LEAVE lên server
        this.stompClient.publish({
          destination: "/app/leave",
          body: JSON.stringify({
            from: this.username
          })
        })

        this.stompClient.deactivate()

        this.connected = false
        this.users = []
      }
    }
  }
}
</script>