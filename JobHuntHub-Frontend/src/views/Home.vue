<template>
  <div class="home-page">
    <!-- 顶部导航 -->
    <Header />

    <!-- 主要内容 -->
    <main class="main-content">
      <section class="hero-section">
        <div class="hero-bg-pattern"></div>
        <div class="hero-container">
          <div class="hero-content">
            <div class="hero-text">
              <div class="hero-badge">
                <el-icon><TrophyBase /></el-icon>
                <span>智能招聘平台</span>
              </div>
              <h1 class="hero-title">
                智聘Link
                <span class="title-highlight">招聘平台</span>
              </h1>
              <p class="hero-description">
                连接优秀人才与卓越企业的智能招聘平台，提供精准职位匹配和AI简历优化服务
                <br>
                让招聘更高效，让求职更简单
              </p>
              <div class="hero-actions">
                <template v-if="!userStore.isLoggedIn">
                  <el-button
                    type="primary"
                    size="large"
                    @click="$router.push('/register')"
                    class="action-btn primary-btn"
                  >
                    <el-icon><UserFilled /></el-icon>
                    立即注册
                  </el-button>
                  <el-button
                    size="large"
                    @click="$router.push('/login')"
                    class="action-btn secondary-btn"
                  >
                    <el-icon><User /></el-icon>
                    登录账户
                  </el-button>
                </template>
                <template v-else>
                  <el-button
                    type="primary"
                    size="large"
                    @click="goToDashboard"
                    class="action-btn primary-btn"
                  >
                    <el-icon><Promotion /></el-icon>
                    进入系统
                  </el-button>
                </template>
              </div>
              <div class="hero-stats">
                <div class="stat-item">
                  <div class="stat-number">10000+</div>
                  <div class="stat-label">注册用户</div>
                </div>
                <div class="stat-item">
                  <div class="stat-number">5000+</div>
                  <div class="stat-label">优质职位</div>
                </div>
                <div class="stat-item">
                  <div class="stat-number">95%</div>
                  <div class="stat-label">匹配成功率</div>
                </div>
              </div>
            </div>
            <div class="hero-image">
              <div class="image-wrapper">
                <img src="https://images.unsplash.com/photo-1521737711867-e3b97375f902?w=800&q=80" alt="招聘场景" class="hero-img" />
                <div class="image-decoration decoration-1"></div>
                <div class="image-decoration decoration-2"></div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 特性介绍 -->
      <section class="features-section">
        <div class="container">
          <div class="section-header">
            <h2 class="section-title">为什么选择我们</h2>
            <p class="section-subtitle">打造高效的智能招聘体验</p>
          </div>
          <div class="features-grid">
            <div class="feature-card">
              <div class="feature-icon-wrapper primary">
                <el-icon size="32"><Reading /></el-icon>
              </div>
              <h3 class="feature-title">海量优质职位</h3>
              <p class="feature-description">
                汇聚各行业知名企业，涵盖技术、运营、设计等多个岗位
              </p>
              <div class="feature-image">
                <img src="https://images.unsplash.com/photo-1486312338219-ce68d2c6f44d?w=400&q=80" alt="职位资源" />
              </div>
            </div>

            <div class="feature-card">
              <div class="feature-icon-wrapper success">
                <el-icon size="32"><User /></el-icon>
              </div>
              <h3 class="feature-title">智能职位匹配</h3>
              <p class="feature-description">
                AI算法精准推荐，根据简历和期望，匹配最适合的工作机会
              </p>
              <div class="feature-image">
                <img src="https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=400&q=80" alt="智能匹配" />
              </div>
            </div>

            <div class="feature-card">
              <div class="feature-icon-wrapper warning">
                <el-icon size="32"><ChatDotRound /></el-icon>
              </div>
              <h3 class="feature-title">在线面试安排</h3>
              <p class="feature-description">
                便捷的在线面试系统，实时沟通，高效对接优秀人才
              </p>
              <div class="feature-image">
                <img src="https://images.unsplash.com/photo-1600880292203-757bb62b4baf?w=400&q=80" alt="在线面试" />
              </div>
            </div>

            <div class="feature-card">
              <div class="feature-icon-wrapper danger">
                <el-icon size="32"><Trophy /></el-icon>
              </div>
              <h3 class="feature-title">AI简历优化</h3>
              <p class="feature-description">
                智能简历分析和优化建议，提升求职竞争力，获得更多面试机会
              </p>
              <div class="feature-image">
                <img src="https://images.unsplash.com/photo-1586281380349-632531db7ed4?w=400&q=80" alt="简历优化" />
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 快速开始 -->
      <section class="quickstart-section">
        <div class="quickstart-bg">
          <img src="https://images.unsplash.com/photo-1552664730-d307ca884978?w=1600&q=80" alt="开始求职" />
          <div class="quickstart-overlay"></div>
        </div>
        <div class="container quickstart-container">
          <div class="quickstart-content">
            <h2 class="quickstart-title">开启您的职业之旅</h2>
            <p class="quickstart-description">只需三步，即可找到理想的工作或人才</p>
            <div class="quickstart-steps">
              <div class="step-card">
                <div class="step-icon">
                  <el-icon size="32"><UserFilled /></el-icon>
                </div>
                <div class="step-number">01</div>
                <h4 class="step-title">注册账号</h4>
                <p class="step-text">选择求职者或招聘者身份</p>
              </div>

              <div class="step-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>

              <div class="step-card">
                <div class="step-icon">
                  <el-icon size="32"><Search /></el-icon>
                </div>
                <div class="step-number">02</div>
                <h4 class="step-title">搜索匹配</h4>
                <p class="step-text">浏览职位或简历，找到合适人选</p>
              </div>

              <div class="step-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>

              <div class="step-card">
                <div class="step-icon">
                  <el-icon size="32"><Reading /></el-icon>
                </div>
                <div class="step-number">03</div>
                <h4 class="step-title">在线沟通</h4>
                <p class="step-text">投递简历，安排面试，达成合作</p>
              </div>
            </div>
            <div class="quickstart-action">
              <el-button type="primary" size="large" @click="$router.push('/register')" class="start-btn">
                <el-icon><Promotion /></el-icon>
                立即开始
              </el-button>
            </div>
          </div>
        </div>
      </section>
    </main>

    <!-- 底部 -->
    <Footer />
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import Header from '@/layouts/Header.vue'
import Footer from '@/layouts/Footer.vue'
import {
  ArrowRight,
  User,
  UserFilled,
  Reading,
  ChatDotRound,
  Trophy,
  TrophyBase,
  Promotion,
  Search
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const goToDashboard = () => {
  if (userStore.isAdmin) {
    router.push('/admin')
  } else {
    router.push('/user')
  }
}
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.main-content {
  flex: 1;
}

/* 英雄区域 */
.hero-section {
  background: linear-gradient(135deg, #e8f4f8 0%, #f0e8f5 50%, #fce8f3 100%);
  color: #2c3e50;
  padding: 120px 0 100px;
  min-height: 720px;
  display: flex;
  align-items: center;
  position: relative;
  overflow: hidden;
}

.hero-bg-pattern {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0.4;
  background-image:
    url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%239C92AC' fill-opacity='0.15'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E"),
    radial-gradient(circle at 20% 50%, rgba(147,197,253,0.2) 0%, transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(196,181,253,0.15) 0%, transparent 50%);
  z-index: 0;
}

.hero-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 4%;
  position: relative;
  z-index: 1;
}

.hero-content {
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 80px;
  align-items: center;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 20px;
  background: rgba(147,197,253,0.2);
  backdrop-filter: blur(10px);
  border-radius: 30px;
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 24px;
  animation: fadeIn 0.6s ease-out forwards;
  border: 1px solid rgba(147,197,253,0.3);
  color: #3b82f6;
}

.hero-title {
  font-size: 58px;
  font-weight: 800;
  line-height: 1.15;
  margin-bottom: 28px;
  position: relative;
  z-index: 1;
  letter-spacing: -1px;
  animation: slideUp 0.8s ease-out 0.1s forwards;
  opacity: 0;
}

.title-highlight {
  display: block;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 50%, #ec4899 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  position: relative;
}

.hero-description {
  font-size: 18px;
  line-height: 1.75;
  margin-bottom: 40px;
  opacity: 0;
  max-width: 580px;
  animation: slideUp 0.8s ease-out 0.25s forwards;
  font-weight: 300;
  letter-spacing: 0.2px;
  color: #64748b;
}

.hero-actions {
  display: flex;
  gap: 16px;
  margin-bottom: 48px;
  animation: slideUp 0.8s ease-out 0.4s forwards;
  opacity: 0;
}

.action-btn {
  padding: 14px 32px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 50px;
  transition: var(--transition-normal);
  border: none;
  display: flex;
  align-items: center;
  gap: 8px;
}

.primary-btn {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.2);
}

.primary-btn:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(99, 102, 241, 0.3);
  background: linear-gradient(135deg, #5558e3 0%, #7c4ee8 100%);
}

.secondary-btn {
  background: rgba(147,197,253,0.15);
  backdrop-filter: blur(10px);
  color: #3b82f6;
  border: 1px solid rgba(147,197,253,0.3);
}

.secondary-btn:hover {
  background: rgba(147,197,253,0.25);
  transform: translateY(-4px);
  border-color: rgba(147,197,253,0.4);
}

.hero-stats {
  display: flex;
  gap: 48px;
  animation: fadeIn 1s ease-out 0.6s forwards;
  opacity: 0;
}

.stat-item {
  text-align: left;
}

.stat-number {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 4px;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  opacity: 0.85;
  font-weight: 400;
}

.hero-image {
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  animation: fadeIn 1s ease-out 0.5s forwards;
  opacity: 0;
}

.image-wrapper {
  position: relative;
  width: 100%;
  max-width: 500px;
  border-radius: var(--border-radius-xl);
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(99, 102, 241, 0.15);
  transform: perspective(1000px) rotateY(-5deg);
  transition: var(--transition-slow);
}

.image-wrapper:hover {
  transform: perspective(1000px) rotateY(0deg) scale(1.02);
}

.hero-img {
  width: 100%;
  height: auto;
  display: block;
  object-fit: cover;
}

.image-decoration {
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(147,197,253,0.3), rgba(196,181,253,0.3));
  backdrop-filter: blur(10px);
}

.decoration-1 {
  width: 100px;
  height: 100px;
  top: -30px;
  right: -30px;
  animation: float 6s ease-in-out infinite;
}

.decoration-2 {
  width: 150px;
  height: 150px;
  bottom: -50px;
  left: -50px;
  animation: float 8s ease-in-out infinite reverse;
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(180deg); }
}

/* 特性区域 */
.features-section {
  padding: 100px 0;
  background:
    linear-gradient(to bottom, #fafbfd 0%, #ffffff 100%),
    url("data:image/svg+xml,%3Csvg width='100' height='100' viewBox='0 0 100 100' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M11 18c3.866 0 7-3.134 7-7s-3.134-7-7-7-7 3.134-7 7 3.134 7 7 7zm48 25c3.866 0 7-3.134 7-7s-3.134-7-7-7-7 3.134-7 7 3.134 7 7 7zm-43-7c1.657 0 3-1.343 3-3s-1.343-3-3-3-3 1.343-3 3 1.343 3 3 3zm63 31c1.657 0 3-1.343 3-3s-1.343-3-3-3-3 1.343-3 3 1.343 3 3 3zM34 90c1.657 0 3-1.343 3-3s-1.343-3-3-3-3 1.343-3 3 1.343 3 3 3zm56-76c1.657 0 3-1.343 3-3s-1.343-3-3-3-3 1.343-3 3 1.343 3 3 3zM12 86c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm28-65c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm23-11c2.76 0 5-2.24 5-5s-2.24-5-5-5-5 2.24-5 5 2.24 5 5 5zm-6 60c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm29 22c2.76 0 5-2.24 5-5s-2.24-5-5-5-5 2.24-5 5 2.24 5 5 5zM32 63c2.76 0 5-2.24 5-5s-2.24-5-5-5-5 2.24-5 5 2.24 5 5 5zm57-13c2.76 0 5-2.24 5-5s-2.24-5-5-5-5 2.24-5 5 2.24 5 5 5zm-9-21c1.105 0 2-.895 2-2s-.895-2-2-2-2 .895-2 2 .895 2 2 2zM60 91c1.105 0 2-.895 2-2s-.895-2-2-2-2 .895-2 2 .895 2 2 2zM35 41c1.105 0 2-.895 2-2s-.895-2-2-2-2 .895-2 2 .895 2 2 2z' fill='%23e0e7ff' fill-opacity='0.3' fill-rule='evenodd'/%3E%3C/svg%3E");
  background-blend-mode: normal;
}

.section-header {
  text-align: center;
  margin-bottom: 70px;
}

.section-title {
  font-size: 42px;
  font-weight: 800;
  color: var(--text-primary);
  margin-bottom: 16px;
  position: relative;
  display: inline-block;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: -12px;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 4px;
  background: linear-gradient(135deg, #93c5fd 0%, #c4b5fd 100%);
  border-radius: 2px;
}

.section-subtitle {
  font-size: 18px;
  color: var(--text-secondary);
  margin-top: 20px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 32px;
}

.feature-card {
  background: white;
  padding: 0;
  border-radius: var(--border-radius-xl);
  box-shadow: 0 2px 8px rgba(99, 102, 241, 0.08);
  transition: var(--transition-normal);
  border: 1px solid rgba(147, 197, 253, 0.2);
  overflow: hidden;
  position: relative;
}

.feature-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 100%;
  background: linear-gradient(135deg, rgba(147,197,253,0.05), rgba(196,181,253,0.05));
  opacity: 0;
  transition: opacity 0.3s ease;
  z-index: 0;
}

.feature-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 8px 24px rgba(99, 102, 241, 0.12);
}

.feature-card:hover::before {
  opacity: 1;
}

.feature-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
  position: relative;
}

.feature-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.feature-card:hover .feature-image img {
  transform: scale(1.1);
}

.feature-icon-wrapper {
  width: 64px;
  height: 64px;
  border-radius: var(--border-radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: -32px auto 20px;
  position: relative;
  z-index: 1;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.15);
  transition: var(--transition-normal);
}

.feature-icon-wrapper.primary {
  background: linear-gradient(135deg, #93c5fd 0%, #a5b4fc 100%);
  color: white;
}

.feature-icon-wrapper.success {
  background: linear-gradient(135deg, #86efac, #a7f3d0);
  color: white;
}

.feature-icon-wrapper.warning {
  background: linear-gradient(135deg, #fde68a, #fcd34d);
  color: white;
}

.feature-icon-wrapper.danger {
  background: linear-gradient(135deg, #fca5a5, #fbb6ce);
  color: white;
}

.feature-card:hover .feature-icon-wrapper {
  transform: scale(1.1) rotate(5deg);
}

.feature-title {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 24px 12px;
  text-align: center;
}

.feature-description {
  color: var(--text-secondary);
  line-height: 1.6;
  font-size: 15px;
  margin: 0 24px 24px;
  text-align: center;
}

/* 快速开始区域 */
.quickstart-section {
  position: relative;
  padding: 120px 0;
  overflow: hidden;
}

.quickstart-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.quickstart-bg img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.quickstart-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, rgba(147,197,253,0.85), rgba(196,181,253,0.8));
  backdrop-filter: blur(2px);
}

.quickstart-container {
  position: relative;
  z-index: 1;
}

.quickstart-content {
  text-align: center;
  color: white;
}

.quickstart-title {
  font-size: 44px;
  font-weight: 800;
  margin-bottom: 16px;
  color: white;
}

.quickstart-description {
  font-size: 18px;
  margin-bottom: 60px;
  opacity: 0.95;
}

.quickstart-steps {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 40px;
  margin-bottom: 60px;
  flex-wrap: wrap;
}

.step-card {
  background: rgba(255,255,255,0.2);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255,255,255,0.4);
  border-radius: var(--border-radius-xl);
  padding: 40px 32px;
  width: 240px;
  text-align: center;
  transition: var(--transition-normal);
  position: relative;
  overflow: hidden;
}

.step-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background:
    linear-gradient(135deg, rgba(255,255,255,0.2), transparent),
    url("data:image/svg+xml,%3Csvg width='20' height='20' viewBox='0 0 20 20' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='%23ffffff' fill-opacity='0.1' fill-rule='evenodd'%3E%3Ccircle cx='3' cy='3' r='3'/%3E%3Ccircle cx='13' cy='13' r='3'/%3E%3C/g%3E%3C/svg%3E");
  opacity: 0;
  transition: opacity 0.3s ease;
}

.step-card:hover {
  transform: translateY(-10px);
  background: rgba(255,255,255,0.3);
}

.step-card:hover::before {
  opacity: 1;
}

.step-icon {
  width: 72px;
  height: 72px;
  background: linear-gradient(135deg, #ffffff 0%, #f0f9ff 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  color: #6366f1;
  box-shadow: 0 4px 12px rgba(99,102,241,0.15);
  transition: var(--transition-normal);
}

.step-card:hover .step-icon {
  transform: scale(1.1) rotate(5deg);
}

.step-number {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 16px;
  opacity: 0.9;
}

.step-title {
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 12px;
  color: white;
}

.step-text {
  font-size: 14px;
  opacity: 0.9;
  line-height: 1.6;
}

.step-arrow {
  font-size: 32px;
  color: rgba(255,255,255,0.6);
  animation: bounce 2s infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateX(0); }
  50% { transform: translateX(10px); }
}

.quickstart-action {
  margin-top: 20px;
}

.start-btn {
  padding: 16px 48px;
  font-size: 18px;
  font-weight: 600;
  border-radius: 50px;
  background: white;
  color: #6366f1;
  border: none;
  box-shadow: 0 6px 20px rgba(255,255,255,0.3);
  transition: var(--transition-normal);
}

.start-btn:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 30px rgba(255,255,255,0.4);
  background: linear-gradient(135deg, #ffffff 0%, #f0f9ff 100%);
}

/* 通用样式 */
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.ml-5 {
  margin-left: 5px;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .hero-content {
    grid-template-columns: 1fr;
    gap: 60px;
  }

  .hero-text {
    text-align: center;
    max-width: 100%;
  }

  .hero-description {
    max-width: 100%;
  }

  .hero-actions {
    justify-content: center;
  }

  .hero-stats {
    justify-content: center;
  }
}

@media (max-width: 768px) {
  .hero-section {
    padding: 80px 0 60px;
    min-height: auto;
  }

  .hero-title {
    font-size: 42px;
  }

  .hero-description {
    font-size: 16px;
  }

  .hero-actions {
    flex-direction: column;
    gap: 12px;
  }

  .action-btn {
    width: 100%;
    max-width: 300px;
  }

  .hero-stats {
    flex-wrap: wrap;
    gap: 32px;
  }

  .stat-number {
    font-size: 28px;
  }

  .features-grid {
    grid-template-columns: 1fr;
    gap: 24px;
  }

  .quickstart-steps {
    flex-direction: column;
    gap: 24px;
  }

  .step-arrow {
    transform: rotate(90deg);
  }

  .step-card {
    width: 100%;
    max-width: 320px;
  }

  .section-title {
    font-size: 32px;
  }

  .quickstart-title {
    font-size: 32px;
  }
}

@media (max-width: 480px) {
  .hero-section {
    padding: 60px 0 40px;
  }

  .hero-title {
    font-size: 32px;
  }

  .hero-description {
    font-size: 15px;
  }

  .hero-badge {
    font-size: 12px;
    padding: 6px 16px;
  }

  .hero-stats {
    gap: 24px;
  }

  .stat-number {
    font-size: 24px;
  }

  .stat-label {
    font-size: 12px;
  }

  .features-section,
  .quickstart-section {
    padding: 60px 0;
  }

  .section-title {
    font-size: 28px;
  }

  .section-subtitle {
    font-size: 16px;
  }

  .quickstart-title {
    font-size: 28px;
  }

  .quickstart-description {
    font-size: 16px;
  }
}
</style>
