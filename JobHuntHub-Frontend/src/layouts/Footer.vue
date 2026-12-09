<template>
  <el-footer class="footer">
    <div class="footer-container">
      <div class="footer-content">
        <div class="footer-left">
          <span class="copyright">© 2025 EchoOfMemories</span>
          <span class="separator">|</span>
          <span class="project-info">智聘Link平台</span>
        </div>

        <div class="footer-right">
          <a href="#" class="footer-link">关于我们</a>
          <span class="separator">|</span>
          <a href="#" class="footer-link">联系我们</a>
          <span class="separator">|</span>
          <a href="#" class="footer-link">隐私政策</a>
        </div>
      </div>
    </div>
  </el-footer>
</template>

<script setup>
</script>

<style scoped>
.footer {
  background: linear-gradient(135deg, #f8fafb 0%, #e8f4f8 100%);
  color: #64748b;
  padding: 0;
  margin-top: auto;
  position: relative;
  overflow: hidden;
  height: 56px;
  border-top: 1px solid rgba(255, 106, 0, 0.1);
}

.footer::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 2px;
  background: linear-gradient(135deg, #ffd2b3 0%, var(--primary-color) 50%, var(--primary-color) 100%);
  opacity: 0.5;
}

.footer-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 4%;
  height: 100%;
}

.footer-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.footer-left,
.footer-right {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
}

.copyright,
.project-info {
  color: #64748b;
  font-weight: 500;
}

.separator {
  color: rgba(100, 116, 139, 0.3);
  margin: 0 4px;
}

.footer-link {
  color: #94a3b8;
  text-decoration: none;
  transition: all 0.3s ease;
  position: relative;
  font-weight: 500;
}

.footer-link::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 100%;
  height: 1px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  transform: scaleX(0);
  transform-origin: right;
  transition: transform 0.3s ease;
}

.footer-link:hover {
  color: var(--primary-color);
}

.footer-link:hover::after {
  transform: scaleX(1);
  transform-origin: left;
}

@media (max-width: 768px) {
  .footer {
    height: auto;
    padding: 16px 0;
  }

  .footer-content {
    flex-direction: column;
    gap: 12px;
    text-align: center;
  }

  .footer-left,
  .footer-right {
    font-size: 13px;
    gap: 8px;
  }
}

@media (max-width: 480px) {
  .footer {
    padding: 12px 0;
  }

  .footer-left,
  .footer-right {
    font-size: 12px;
    flex-wrap: wrap;
    justify-content: center;
  }

  .project-info {
    display: none;
  }
}
</style>
