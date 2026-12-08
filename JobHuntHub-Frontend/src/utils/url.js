/**
 * URL处理工具函数
 * 统一处理静态资源URL格式化
 */

// 获取API基础URL
const getApiBaseUrl = () => {
    return import.meta.env.VITE_API_BASE_URL || 'http://localhost:8006/api'
}

// 获取静态资源基础URL（保持/api前缀，因为uploads也需要通过/api代理访问）
const getStaticBaseUrl = () => {
    // 确保返回的URL保持/api前缀
    return import.meta.env.VITE_API_BASE_URL || 'http://localhost:8006/api'
}

/**
 * 格式化静态资源URL
 * @param {string} url - 原始URL
 * @returns {string} - 完整的URL
 */
export const formatStaticUrl = (url) => {
    if (!url) {
        return '/default/avatar.png'
    }

    // 如果已经是完整URL，直接返回
    if (url.startsWith('http://') || url.startsWith('https://')) {
        return url
    }

    // 如果是相对路径，拼接基础URL
    const baseUrl = getStaticBaseUrl()
    return url.startsWith('/') ? `${baseUrl}${url}` : `${baseUrl}/${url}`
}

/**
 * 格式化头像URL
 * @param {string} avatarUrl - 头像URL
 * @returns {string} - 完整的头像URL
 */
export const formatAvatarUrl = (avatarUrl) => {
    if (!avatarUrl) {
        // 如果没有头像，返回默认头像
        return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
    }
    
    // 如果是完整URL，直接返回
    if (avatarUrl.startsWith('http://') || avatarUrl.startsWith('https://')) {
        return avatarUrl
    }
    
    // 如果是相对路径，拼接基础URL
    const baseUrl = getStaticBaseUrl()
    return avatarUrl.startsWith('/') ? `${baseUrl}${avatarUrl}` : `${baseUrl}/${avatarUrl}`
}

/**
 * 格式化文件URL
 * @param {string} fileUrl - 文件URL
 * @returns {string} - 完整的文件URL
 */
export const formatFileUrl = (fileUrl) => {
    return formatStaticUrl(fileUrl)
}

/**
 * 批量处理对象中的URL字段
 * @param {object} obj - 包含URL字段的对象
 * @param {string[]} urlFields - 需要处理的URL字段名数组
 * @returns {object} - 处理后的对象
 */
export const formatObjectUrls = (obj, urlFields = ['avatar', 'fileUrl', 'imageUrl']) => {
    if (!obj || typeof obj !== 'object') {
        return obj
    }

    const result = { ...obj }

    urlFields.forEach(field => {
        if (result[field]) {
            // 对于头像字段使用 formatAvatarUrl，其他使用 formatStaticUrl
            if (field === 'avatar') {
                result[field] = formatAvatarUrl(result[field])
            } else {
                result[field] = formatStaticUrl(result[field])
            }
        }
    })

    return result
}

/**
 * 递归处理数组或对象中的URL字段
 * @param {any} data - 数据
 * @param {string[]} urlFields - URL字段名数组
 * @returns {any} - 处理后的数据
 */
export const formatDataUrls = (data, urlFields = ['avatar', 'fileUrl', 'imageUrl']) => {
    if (Array.isArray(data)) {
        return data.map(item => formatDataUrls(item, urlFields))
    }

    if (data && typeof data === 'object') {
        return formatObjectUrls(data, urlFields)
    }

    return data
}
