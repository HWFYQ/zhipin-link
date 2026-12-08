import request from './request'

/**
 * AI功能相关API
 * 提供AI内容生成、摘要生成、标签生成等功能
 */

/**
 * 通用AI内容生成
 * @param {Object} data - 生成参数
 * @param {string} data.prompt - 用户提示词
 * @param {string} data.type - 生成类型: POST_CONTENT | POST_SUMMARY | POST_TAGS | GENERAL_CONTENT
 * @param {string} [data.context] - 上下文内容（用于摘要和标签生成）
 * @param {number} [data.maxTokens] - 最大token数（可选，覆盖配置）
 * @param {number} [data.temperature] - 创造性参数（0.0-2.0，可选）
 * @returns {Promise} API响应
 */
export const generateContentApi = (data) => {
    return request({
        url: '/ai/generate',
        method: 'POST',
        data,
        timeout: 300000 // AI生成需要更长超时时间：5分钟
    })
}

/**
 * 生成内容摘要
 * @param {string} content - 需要生成摘要的内容
 * @returns {Promise} API响应
 */
export const generateSummaryApi = (content) => {
    return request({
        url: '/ai/generate/summary',
        method: 'POST',
        data: { content },
        timeout: 180000 // 摘要生成超时：3分钟
    })
}

/**
 * 生成内容标签
 * @param {string} content - 需要生成标签的内容
 * @returns {Promise} API响应
 */
export const generateTagsApi = (content) => {
    return request({
        url: '/ai/generate/tags',
        method: 'POST',
        data: { content },
        timeout: 120000 // 标签生成超时：2分钟
    })
}

/**
 * 获取AI服务状态
 * @returns {Promise} 服务状态信息
 */
export const getAiStatusApi = () => {
    return request({
        url: '/ai/status',
        method: 'GET'
    })
}

/**
 * 测试AI服务连接（管理员专用）
 * @returns {Promise} 连接测试结果
 */
export const testAiConnectionApi = () => {
    return request({
        url: '/ai/test',
        method: 'GET',
        timeout: 60000 // 连接测试超时：1分钟
    })
}

/**
 * 获取AI功能使用说明
 * @returns {Promise} 使用说明和示例
 */
export const getAiHelpApi = () => {
    return request({
        url: '/ai/help',
        method: 'GET'
    })
}

/**
 * 生成简历自我评价
 * @param {Object} resumeData - 简历数据
 * @returns {Promise} API响应
 */
export const generateResumeSelfEvaluationApi = (resumeData) => {
    return request({
        url: '/resume/ai/self-evaluation',
        method: 'POST',
        data: resumeData,
        timeout: 180000
    })
}

/**
 * 生成简历优化建议
 * @param {Object} resumeData - 简历数据
 * @returns {Promise} API响应
 */
export const generateResumeOptimizationApi = (resumeData) => {
    return request({
        url: '/resume/ai/optimize',
        method: 'POST',
        data: resumeData,
        timeout: 180000
    })
}

/**
 * AI生成类型枚举
 */
export const AI_GENERATE_TYPES = {
    POST_CONTENT: 'POST_CONTENT',      // 帖子内容
    POST_SUMMARY: 'POST_SUMMARY',      // 帖子摘要
    POST_TAGS: 'POST_TAGS',            // 帖子标签
    GENERAL_CONTENT: 'GENERAL_CONTENT', // 通用内容
    RESUME_SELF_EVALUATION: 'RESUME_SELF_EVALUATION', // 简历自我评价
    RESUME_OPTIMIZATION: 'RESUME_OPTIMIZATION' // 简历优化建议
}

/**
 * AI生成类型描述映射
 */
export const AI_GENERATE_TYPE_LABELS = {
    [AI_GENERATE_TYPES.POST_CONTENT]: '帖子内容',
    [AI_GENERATE_TYPES.POST_SUMMARY]: '帖子摘要',
    [AI_GENERATE_TYPES.POST_TAGS]: '帖子标签',
    [AI_GENERATE_TYPES.GENERAL_CONTENT]: '通用内容'
}

/**
 * 常用提示词模板
 */
export const AI_PROMPT_TEMPLATES = {
    // 技术文章类
    TECH_ARTICLE: {
        name: '技术文章',
        prompt: '请帮我写一篇关于{topic}的技术文章，要求：\n1. 结构清晰，包含引言、主体内容、总结\n2. 内容准确，有实际案例\n3. 适合技术人员阅读\n4. 字数控制在800-1200字'
    },

    // 教程类
    TUTORIAL: {
        name: '教程指南',
        prompt: '请帮我写一个关于{topic}的教程指南，要求：\n1. 步骤详细，易于跟随\n2. 包含实际示例代码\n3. 注意事项和常见问题\n4. 适合初学者理解'
    },

    // 经验分享
    EXPERIENCE: {
        name: '经验分享',
        prompt: '请帮我写一篇关于{topic}的经验分享文章，要求：\n1. 实用性强，有具体案例\n2. 包含个人心得和建议\n3. 语言轻松易懂\n4. 对读者有启发意义'
    },

    // 问题解答
    QA: {
        name: '问题解答',
        prompt: '请帮我详细解答这个问题：{topic}\n要求：\n1. 回答准确全面\n2. 提供多种解决方案\n3. 包含相关背景知识\n4. 举例说明'
    }
}

/**
 * 使用提示词模板生成内容
 * @param {string} templateKey - 模板键名
 * @param {string} topic - 话题内容
 * @param {string} [type] - 生成类型，默认为POST_CONTENT
 * @returns {Promise} API响应
 */
export const generateWithTemplateApi = (templateKey, topic, type = AI_GENERATE_TYPES.POST_CONTENT) => {
    const template = AI_PROMPT_TEMPLATES[templateKey]
    if (!template) {
        throw new Error(`未找到模板: ${templateKey}`)
    }

    const prompt = template.prompt.replace('{topic}', topic)

    return generateContentApi({
        prompt,
        type
    })
}
