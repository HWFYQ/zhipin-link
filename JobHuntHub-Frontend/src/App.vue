<template>
  <div id="app">
    <router-view />
    <RecruiterAssistant
      v-if="showAssistant"
      :title="assistantTitle"
      :subtitle="assistantSubtitle"
      :endpoint="assistantEndpoint"
      :chat-id-prefix="assistantChatIdPrefix"
    />
  </div>
</template>

<script>
import { useUserStore } from '@/stores/user'
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import RecruiterAssistant from '@/components/ai/RecruiterAssistant.vue'

export default {
  name: 'App',
  components: { RecruiterAssistant },
  setup() {
    const userStore = useUserStore()
    const route = useRoute()
    
    // 应用初始化
    const initApp = () => {
      // 可以在这里进行一些全局初始化工作
      console.log('VueSpringBase 应用初始化完成')
    }
    
    initApp()

    const showAssistant = computed(() => {
      const path = route.path || ''
      if (path.startsWith('/login') || path.startsWith('/register')) return false
      return true
    })

    const assistantTitle = computed(() => {
      if (userStore.isRecruiter) return 'AI招聘助手'
      return 'AI助手'
    })

    const assistantSubtitle = computed(() => {
      if (userStore.isRecruiter) return '随时为您服务'
      return '随时为您服务'
    })

    const assistantEndpoint = computed(() => {
      if (userStore.isRecruiter) return '/api/ai/recruiter-assistant-stream'
      return '/api/ai/chat-stream'
    })

    const assistantChatIdPrefix = computed(() => {
      if (userStore.isRecruiter) return 'recruiter'
      return 'chat'
    })
    
    return {
      userStore,
      showAssistant,
      assistantTitle,
      assistantSubtitle,
      assistantEndpoint,
      assistantChatIdPrefix
    }
  }
}
</script>

<style scoped>
#app {
  height: 100%;
  width: 100%;
}
</style>