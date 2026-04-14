import { createRouter, createWebHistory } from "vue-router"

import SimpleChat from "../components/Simple-chat.vue"
import ChatView from "../components/Chat.vue"

const routes = [
  {
    path: "/",
    redirect: "/bai1"
  },
  {
    path: "/bai1",
    component: SimpleChat
  },
  {
    path: "/bai2",
    component: ChatView
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router