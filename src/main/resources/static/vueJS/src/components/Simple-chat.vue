<template>
  <div style="width:400px;margin:auto">
    <h2>Simple Chat</h2>

    <!-- NHẬP TÊN -->
    <input v-model="username" placeholder="Nhập tên của bạn" />
    <hr>
    <!-- NHẬP TIN NHẮN -->
    <input v-model="message" placeholder="Nhập tin nhắn" />
    <button @click="send">Gửi</button>

    <!-- BOX CHAT -->
    <div
      style="border:1px solid #ccc;height:300px;overflow:auto;padding:10px;margin-top:10px"
    >
      <div v-for="(m, i) in messages" :key="i">
        <b>{{ m.from }}:</b> {{ m.content }}
      </div>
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
    }
  },

  mounted() {
    this.connect()
  },

  methods: {
    connect() {
      const socket = new SockJS("http://localhost:8080/poly")

      this.stompClient = new Client({
        webSocketFactory: () => socket,
        reconnectDelay: 5000,
      })

      this.stompClient.onConnect = () => {
        console.log("Connected")

        this.stompClient.subscribe("/topic/simple-chat", (msg) => {
          this.messages.push(JSON.parse(msg.body))
        })
      }

      this.stompClient.activate()
    },

    send() {
      if (!this.username) {
        alert("Vui lòng nhập tên!")
        return
      }

      if (!this.message) return

      const chat = {
        from: this.username,
        content: this.message,
      }

      this.stompClient.publish({
        destination: "/app/simple-chat",
        body: JSON.stringify(chat),
      })

      this.message = ""
    },
  },
}
</script>