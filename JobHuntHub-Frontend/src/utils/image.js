const getStaticBaseUrl = () => {
    return import.meta.env.VITE_API_BASE_URL || 'http://localhost:8006/api'
}

export const formatImageUrl = (url) => {
    if (!url) return ''

    if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('data:image')) {
        return url
    }

    if (url.startsWith('/uploads')) {
        return getStaticBaseUrl() + url
    }

    return url
}

export const formatAvatarUrl = (avatar) => {
    if (!avatar) {
        return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
    }
    return formatImageUrl(avatar)
}
