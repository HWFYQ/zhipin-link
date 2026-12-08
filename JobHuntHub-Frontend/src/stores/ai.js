import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
    generateContentApi,
    generateSummaryApi,
    generateTagsApi,
    getAiStatusApi,
    testAiConnectionApi,
    getAiHelpApi,
    AI_GENERATE_TYPES,
    AI_PROMPT_TEMPLATES
} from '@/api/ai'

export const useAiStore = defineStore('ai', () => {
    // 状态
    const aiAvailable = ref(true)
    const aiStatus = ref(null)
    const generating = ref(false)
    const currentRequest = ref(null)
    const generateHistory = ref(JSON.parse(localStorage.getItem('ai_generate_history') || '[]'))
    const userPreferences = ref(JSON.parse(localStorage.getItem('ai_user_preferences') || '{}'))
    const favoritePrompts = ref(JSON.parse(localStorage.getItem('ai_favorite_prompts') || '[]'))

    // 计算属性
    const isGenerating = computed(() => generating.value)
    const isAvailable = computed(() => aiAvailable.value && aiStatus.value?.available !== false)
    const historyCount = computed(() => generateHistory.value.length)
    const recentHistory = computed(() => generateHistory.value.slice(-10).reverse())

    // 获取用户偏好设置
    const getPreference = (key, defaultValue) => {
        return userPreferences.value[key] ?? defaultValue
    }

    // 设置用户偏好
    const setPreference = (key, value) => {
        userPreferences.value[key] = value
        localStorage.setItem('ai_user_preferences', JSON.stringify(userPreferences.value))
    }

    // 获取AI服务状态
    const fetchAiStatus = async () => {
        try {
            const response = await getAiStatusApi()
            if (response.success) {
                aiStatus.value = response.data
                aiAvailable.value = response.data.available
                return response.data
            } else {
                aiAvailable.value = false
                return null
            }
        } catch (error) {
            console.error('获取AI状态失败:', error)
            aiAvailable.value = false
            return null
        }
    }

    // 测试AI连接
    const testConnection = async () => {
        try {
            const response = await testAiConnectionApi()
            if (response.success) {
                ElMessage.success('AI服务连接正常')
                await fetchAiStatus()
                return true
            } else {
                ElMessage.error('AI服务连接失败: ' + response.message)
                return false
            }
        } catch (error) {
            console.error('测试AI连接失败:', error)
            ElMessage.error('AI服务连接测试失败')
            return false
        }
    }

    // 通用AI内容生成
    const generateContent = async (request) => {
        if (generating.value) {
            ElMessage.warning('正在生成中，请稍候...')
            return null
        }

        if (!isAvailable.value) {
            ElMessage.error('AI服务当前不可用')
            return null
        }

        try {
            generating.value = true
            currentRequest.value = { ...request, startTime: Date.now() }

            // 应用用户偏好设置
            const finalRequest = {
                ...request,
                maxTokens: request.maxTokens ?? getPreference('defaultMaxTokens', 1000),
                temperature: request.temperature ?? getPreference('defaultTemperature', 0.7)
            }

            const response = await generateContentApi(finalRequest)

            if (response.success && response.data) {
                const result = {
                    ...response.data,
                    id: Date.now(),
                    timestamp: new Date().toISOString(),
                    request: finalRequest
                }

                // 保存到历史记录
                addToHistory(result)

                ElMessage.success('AI生成完成')
                return result
            } else {
                ElMessage.error(response.message || 'AI生成失败')
                return null
            }
        } catch (error) {
            console.error('AI生成失败:', error)
            ElMessage.error('AI生成失败: ' + (error.message || '未知错误'))
            return null
        } finally {
            generating.value = false
            currentRequest.value = null
        }
    }

    // 生成摘要
    const generateSummary = async (content) => {
        try {
            generating.value = true

            const response = await generateSummaryApi(content)

            if (response.success && response.data) {
                const result = {
                    ...response.data,
                    id: Date.now(),
                    timestamp: new Date().toISOString(),
                    request: { content, type: 'POST_SUMMARY' }
                }

                addToHistory(result)
                ElMessage.success('摘要生成完成')
                return result
            } else {
                ElMessage.error(response.message || '摘要生成失败')
                return null
            }
        } catch (error) {
            console.error('摘要生成失败:', error)
            ElMessage.error('摘要生成失败: ' + error.message)
            return null
        } finally {
            generating.value = false
        }
    }

    // 生成标签
    const generateTags = async (content) => {
        try {
            generating.value = true

            const response = await generateTagsApi(content)

            if (response.success && response.data) {
                const result = {
                    ...response.data,
                    id: Date.now(),
                    timestamp: new Date().toISOString(),
                    request: { content, type: 'POST_TAGS' }
                }

                addToHistory(result)
                ElMessage.success('标签生成完成')
                return result
            } else {
                ElMessage.error(response.message || '标签生成失败')
                return null
            }
        } catch (error) {
            console.error('标签生成失败:', error)
            ElMessage.error('标签生成失败: ' + error.message)
            return null
        } finally {
            generating.value = false
        }
    }

    // 添加到历史记录
    const addToHistory = (result) => {
        generateHistory.value.push(result)

        // 限制历史记录数量（保持最近100条）
        if (generateHistory.value.length > 100) {
            generateHistory.value = generateHistory.value.slice(-100)
        }

        // 保存到本地存储
        localStorage.setItem('ai_generate_history', JSON.stringify(generateHistory.value))
    }

    // 清空历史记录
    const clearHistory = () => {
        generateHistory.value = []
        localStorage.removeItem('ai_generate_history')
        ElMessage.success('历史记录已清空')
    }

    // 从历史记录中删除项目
    const removeFromHistory = (id) => {
        const index = generateHistory.value.findIndex(item => item.id === id)
        if (index > -1) {
            generateHistory.value.splice(index, 1)
            localStorage.setItem('ai_generate_history', JSON.stringify(generateHistory.value))
            ElMessage.success('已从历史记录中删除')
        }
    }

    // 添加收藏的提示词
    const addFavoritePrompt = (prompt, name = '') => {
        const favoritePrompt = {
            id: Date.now(),
            name: name || prompt.substring(0, 50) + '...',
            prompt: prompt,
            timestamp: new Date().toISOString()
        }

        favoritePrompts.value.push(favoritePrompt)
        localStorage.setItem('ai_favorite_prompts', JSON.stringify(favoritePrompts.value))
        ElMessage.success('提示词已收藏')
    }

    // 移除收藏的提示词
    const removeFavoritePrompt = (id) => {
        const index = favoritePrompts.value.findIndex(item => item.id === id)
        if (index > -1) {
            favoritePrompts.value.splice(index, 1)
            localStorage.setItem('ai_favorite_prompts', JSON.stringify(favoritePrompts.value))
            ElMessage.success('已取消收藏')
        }
    }

    // 获取使用统计
    const getUsageStats = () => {
        const stats = generateHistory.value.reduce((acc, item) => {
            const type = item.type || 'UNKNOWN'
            acc[type] = (acc[type] || 0) + 1
            return acc
        }, {})

        const totalTokens = generateHistory.value.reduce((total, item) => {
            return total + (item.usage?.totalTokens || 0)
        }, 0)

        return {
            totalGenerations: generateHistory.value.length,
            typeStats: stats,
            totalTokens: totalTokens,
            avgDuration: generateHistory.value.length > 0
                ? generateHistory.value.reduce((sum, item) => sum + (item.duration || 0), 0) / generateHistory.value.length
                : 0
        }
    }

    // 取消当前生成
    const cancelGeneration = () => {
        if (generating.value) {
            generating.value = false
            currentRequest.value = null
            console.log('AI生成已取消') // 改为console.log避免过多提示
        }
    }

    // 重试最后一次请求
    const retryLastRequest = async () => {
        const lastHistory = generateHistory.value[generateHistory.value.length - 1]
        if (lastHistory && lastHistory.request) {
            return await generateContent(lastHistory.request)
        } else {
            ElMessage.warning('没有可重试的请求')
            return null
        }
    }

    // 初始化
    const initialize = async () => {
        await fetchAiStatus()
    }

    // 重置状态
    const reset = () => {
        aiAvailable.value = true
        aiStatus.value = null
        generating.value = false
        currentRequest.value = null
    }

    return {
        // 状态
        aiAvailable,
        aiStatus,
        generating,
        currentRequest,
        generateHistory,
        userPreferences,
        favoritePrompts,

        // 计算属性
        isGenerating,
        isAvailable,
        historyCount,
        recentHistory,

        // 方法
        getPreference,
        setPreference,
        fetchAiStatus,
        testConnection,
        generateContent,
        generateSummary,
        generateTags,
        addToHistory,
        clearHistory,
        removeFromHistory,
        addFavoritePrompt,
        removeFavoritePrompt,
        getUsageStats,
        cancelGeneration,
        retryLastRequest,
        initialize,
        reset,

        // 常量
        AI_GENERATE_TYPES,
        AI_PROMPT_TEMPLATES
    }
})
