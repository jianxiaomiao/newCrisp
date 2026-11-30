<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue';
import { ArrowLeft, ArrowRight, Close, FullScreen } from '@element-plus/icons-vue';
import staffWorkspaceShot from './assets/showcase/staff-workspace.webp';
import widgetEmbedShot from './assets/showcase/widget-embed.webp';
import analyticsDashboardShot from './assets/showcase/analytics-dashboard.webp';
import supportAdminShot from './assets/showcase/support-admin.webp';

interface ShowcaseSlide {
  key: string;
  title: string;
  url: string;
  summary: string;
  highlights: string[];
  image: string;
  alt: string;
}

const slides: ShowcaseSlide[] = [
  {
    key: 'staff-workspace',
    title: '三栏协同工作台 · 实时消息、内部备注与客户画像同屏可见',
    url: 'https://chat.myxiaomiao.com/staff.html',
    summary: '左侧实时会话队列与全库检索，中间 WebSocket 毫秒级对话与客户不可见的团队内部备注，右侧同步客户资料与当前浏览页面。',
    highlights: ['已读回执与附件预览', '团队内部备注（客户不可见）', '客户画像与当前浏览页'],
    image: staffWorkspaceShot,
    alt: 'NewCrisp 实时客服工作台三栏协同界面实拍',
  },
  {
    key: 'widget-embed',
    title: 'Shadow DOM 外部官网悬浮窗 · 点击气泡原地对话',
    url: 'https://docs.qinghe-tech.cn · 外部官网实机嵌入',
    summary: '在任意官网粘贴一行 script 即可挂载右下角气泡，Shadow DOM 彻底隔绝样式冲突，访客支持接续码跨端恢复历史会话。',
    highlights: ['Shadow DOM 零样式冲突', '自动欢迎语与已读状态', '访客跨端历史接续码'],
    image: widgetEmbedShot,
    alt: 'NewCrisp 外部官网一行代码 Shadow DOM 悬浮对话窗实机演示',
  },
  {
    key: 'analytics',
    title: '运营看板与 1–5 星 CSAT 满意度统计',
    url: 'https://chat.myxiaomiao.com/staff.html · 数据看板',
    summary: '按近 7 / 30 / 90 天汇总会话总量、平均首次响应（FRT）、平均解决时长（ART）与客户满意度排行，团队表现一目了然。',
    highlights: ['FRT / ART 响应耗时指标', 'CSAT 好评率实时追踪', '客服个人接待排行'],
    image: analyticsDashboardShot,
    alt: 'NewCrisp 客服数据看板与满意度统计实机界面',
  },
  {
    key: 'guest-sites',
    title: '多官网站点统一管理，一键复制嵌入脚本',
    url: 'https://chat.myxiaomiao.com/staff.html · 访客入口',
    summary: '按来源域名隔离管理多个官网接入站点，自动生成悬浮窗 script 与 iframe 嵌入代码，随时启用或停用单个入口。',
    highlights: ['来源域名白名单校验', '自动生成悬浮窗 / iframe 代码', '多站点独立启停'],
    image: supportAdminShot,
    alt: 'NewCrisp 访客入口与多站点嵌入代码配置实机界面',
  },
];

const activeIndex = ref(0);
const lightboxOpen = ref(false);
let touchStartX = 0;

const currentSlide = computed<ShowcaseSlide>(() => slides[activeIndex.value] ?? slides[0]);

function stepSlide(delta: number) {
  activeIndex.value = (activeIndex.value + delta + slides.length) % slides.length;
}

function onTouchStart(event: TouchEvent) {
  touchStartX = event.touches[0]?.clientX ?? 0;
}

function onTouchEnd(event: TouchEvent) {
  const endX = event.changedTouches[0]?.clientX ?? 0;
  const diff = endX - touchStartX;
  if (Math.abs(diff) > 42) {
    stepSlide(diff < 0 ? 1 : -1);
  }
}

function handleKeydown(event: KeyboardEvent) {
  if (!lightboxOpen.value) return;
  if (event.key === 'Escape') lightboxOpen.value = false;
  else if (event.key === 'ArrowLeft') stepSlide(-1);
  else if (event.key === 'ArrowRight') stepSlide(1);
}

onMounted(() => window.addEventListener('keydown', handleKeydown));
onUnmounted(() => window.removeEventListener('keydown', handleKeydown));
</script>

<template>
  <section id="showcase" class="landing-section landing-section-alt nc-showcase-section" aria-label="NewCrisp 实机界面演示">
    <div class="landing-container">
      <div class="nc-showcase-head">
        <div>
          <span class="nc-showcase-kicker">LIVE PRODUCT SHOWCASE · 实机界面演示</span>
          <h2>真机运行画面，提前体验丝滑接待流程</h2>
          <p>涵盖客服工作台、外部官网 Shadow DOM 悬浮窗、运营看板与多站点配置，点击左右箭头切换，点击画面可全屏放大检视细节。</p>
        </div>
        <div class="nc-showcase-nav" aria-live="polite">
          <span class="nc-showcase-count">
            {{ String(activeIndex + 1).padStart(2, '0') }} / {{ String(slides.length).padStart(2, '0') }}
          </span>
          <button type="button" class="nc-nav-btn" aria-label="上一张实机画面" @click="stepSlide(-1)">
            <el-icon aria-hidden="true"><ArrowLeft /></el-icon>
          </button>
          <button type="button" class="nc-nav-btn" aria-label="下一张实机画面" @click="stepSlide(1)">
            <el-icon aria-hidden="true"><ArrowRight /></el-icon>
          </button>
        </div>
      </div>

      <div class="surface nc-browser-frame">
        <div class="nc-browser-bar">
          <span class="nc-dots" aria-hidden="true"><i></i><i></i><i></i></span>
          <div class="nc-url-pill">
            <span class="nc-live-indicator" aria-hidden="true"></span>
            <code>{{ currentSlide.url }}</code>
          </div>
          <button type="button" class="nc-zoom-btn" @click="lightboxOpen = true">
            <el-icon aria-hidden="true"><FullScreen /></el-icon>
            <span>放大查看</span>
          </button>
        </div>

        <button
          type="button"
          class="nc-viewport"
          :aria-label="`全屏查看：${currentSlide.title}`"
          @click="lightboxOpen = true"
          @touchstart.passive="onTouchStart"
          @touchend.passive="onTouchEnd"
        >
          <Transition name="nc-fade" mode="out-in">
            <img
              :key="currentSlide.key"
              :src="currentSlide.image"
              :alt="currentSlide.alt"
              class="nc-viewport-img"
              width="1360"
              height="840"
              decoding="async"
            >
          </Transition>
          <span class="nc-hover-badge">
            <el-icon aria-hidden="true"><FullScreen /></el-icon>
            点击放大查看高清实机截图
          </span>
        </button>

        <div class="nc-caption-bar">
          <div class="nc-caption-copy">
            <h3>{{ currentSlide.title }}</h3>
            <p>{{ currentSlide.summary }}</p>
          </div>
          <ul class="nc-caption-tags" aria-label="界面亮点">
            <li v-for="tag in currentSlide.highlights" :key="tag">{{ tag }}</li>
          </ul>
        </div>
      </div>
    </div>

    <Teleport to="body">
      <div
        v-if="lightboxOpen"
        class="nc-lightbox"
        role="dialog"
        aria-modal="true"
        :aria-label="currentSlide.title"
        @click.self="lightboxOpen = false"
      >
        <div class="nc-lightbox-dialog">
          <header class="nc-lightbox-head">
            <div>
              <strong>{{ currentSlide.title }}</strong>
              <code>{{ currentSlide.url }}</code>
            </div>
            <div class="nc-lightbox-tools">
              <button type="button" class="nc-lb-btn" aria-label="上一张" @click="stepSlide(-1)">
                <el-icon aria-hidden="true"><ArrowLeft /></el-icon>
              </button>
              <span class="nc-lb-count">
                {{ String(activeIndex + 1).padStart(2, '0') }} / {{ String(slides.length).padStart(2, '0') }}
              </span>
              <button type="button" class="nc-lb-btn" aria-label="下一张" @click="stepSlide(1)">
                <el-icon aria-hidden="true"><ArrowRight /></el-icon>
              </button>
              <button type="button" class="nc-lb-btn close" aria-label="关闭大图" @click="lightboxOpen = false">
                <el-icon aria-hidden="true"><Close /></el-icon>
              </button>
            </div>
          </header>
          <div class="nc-lightbox-stage">
            <img :src="currentSlide.image" :alt="currentSlide.alt">
          </div>
          <footer class="nc-lightbox-foot">
            <p>{{ currentSlide.summary }}</p>
            <div class="nc-lightbox-tags">
              <span v-for="tag in currentSlide.highlights" :key="tag">{{ tag }}</span>
            </div>
          </footer>
        </div>
      </div>
    </Teleport>
  </section>
</template>

<style scoped>
.nc-showcase-section {
  scroll-margin-top: 80px;
}

.nc-showcase-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px 20px;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.nc-showcase-kicker {
  display: inline-block;
  font-size: 0.78rem;
  font-weight: 700;
  letter-spacing: 0.06em;
  color: var(--forest, #1f6f54);
  margin-bottom: 8px;
}

.nc-showcase-head h2 {
  font-size: clamp(1.5rem, 2.8vw, 2rem);
  color: #19342f;
  margin: 0 0 8px;
}

.nc-showcase-head p {
  margin: 0;
  color: var(--muted, #576a63);
  max-width: 650px;
  line-height: 1.65;
}

.nc-showcase-nav {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.nc-showcase-count {
  font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
  font-size: 0.82rem;
  font-weight: 700;
  color: #1f5c47;
  padding: 6px 12px;
  border-radius: 999px;
  background: var(--sage, #dfece4);
}

.nc-nav-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 1px solid var(--line, #d6e0d9);
  background: #fffefa;
  color: #1c3832;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.16s ease;
}

.nc-nav-btn:hover {
  border-color: var(--forest, #1f6f54);
  color: var(--forest, #1f6f54);
}

.nc-browser-frame {
  overflow: hidden;
  border-radius: 20px;
  box-shadow: 0 22px 54px rgba(21, 46, 38, 0.11);
}

.nc-browser-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding: 11px 16px;
  background: linear-gradient(180deg, #f7f5ee, #edf2ec);
  border-bottom: 1px solid var(--line, #d6e0d9);
}

.nc-dots {
  display: inline-flex;
  gap: 6px;
  flex-shrink: 0;
}

.nc-dots i {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  display: block;
}

.nc-dots i:nth-child(1) { background: #e88378; }
.nc-dots i:nth-child(2) { background: #e8be68; }
.nc-dots i:nth-child(3) { background: #6ec287; }

.nc-url-pill {
  flex: 1;
  max-width: 500px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 5px 14px;
  border-radius: 999px;
  background: #ffffffd9;
  border: 1px solid rgba(25, 52, 47, 0.08);
  overflow: hidden;
}

.nc-live-indicator {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #1f6f54;
  flex-shrink: 0;
}

.nc-url-pill code {
  font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
  font-size: 0.78rem;
  color: #3a5249;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.nc-zoom-btn {
  border: 1px solid rgba(31, 111, 84, 0.28);
  background: #ffffffeb;
  color: #1d5d47;
  border-radius: 8px;
  padding: 5px 11px;
  font-size: 0.8rem;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
  flex-shrink: 0;
  transition: all 0.16s ease;
}

.nc-zoom-btn:hover {
  background: var(--forest, #1f6f54);
  border-color: var(--forest, #1f6f54);
  color: #ffffff;
}

.nc-viewport {
  position: relative;
  display: block;
  width: 100%;
  aspect-ratio: 1360 / 840;
  padding: 0;
  border: 0;
  background: #e5ede8;
  cursor: zoom-in;
  overflow: hidden;
}

.nc-viewport-img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: top center;
}

.nc-hover-badge {
  position: absolute;
  right: 16px;
  bottom: 16px;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(19, 41, 35, 0.84);
  color: #ebf7f1;
  font-size: 0.8rem;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  opacity: 0;
  transform: translateY(6px);
  transition: all 0.18s ease;
  backdrop-filter: blur(8px);
}

.nc-viewport:hover .nc-hover-badge,
.nc-viewport:focus-visible .nc-hover-badge {
  opacity: 1;
  transform: translateY(0);
}

.nc-fade-enter-active,
.nc-fade-leave-active {
  transition: opacity 0.2s ease;
}

.nc-fade-enter-from,
.nc-fade-leave-to {
  opacity: 0;
}

.nc-caption-bar {
  padding: 18px 22px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  flex-wrap: wrap;
  background: #fbfaf5;
  border-top: 1px solid var(--line, #d6e0d9);
}

.nc-caption-copy h3 {
  margin: 0 0 5px;
  font-size: 1.06rem;
  color: #19342f;
}

.nc-caption-copy p {
  margin: 0;
  font-size: 0.9rem;
  line-height: 1.6;
  color: var(--muted, #576a63);
  max-width: 620px;
}

.nc-caption-tags {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.nc-caption-tags li {
  font-size: 0.78rem;
  font-weight: 600;
  padding: 5px 11px;
  border-radius: 999px;
  background: var(--sage, #dfece4);
  color: #1f5c47;
}

.nc-lightbox {
  position: fixed;
  inset: 0;
  z-index: 2000;
  background: rgba(15, 29, 25, 0.84);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.nc-lightbox-dialog {
  width: min(1240px, 100%);
  max-height: 92dvh;
  border-radius: 18px;
  overflow: hidden;
  background: #fcfaf4;
  display: flex;
  flex-direction: column;
  box-shadow: 0 32px 80px rgba(0, 0, 0, 0.44);
}

.nc-lightbox-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding: 13px 18px;
  background: #f2f4ee;
  border-bottom: 1px solid #d8e1da;
}

.nc-lightbox-head strong {
  display: block;
  font-size: 0.96rem;
  color: #19342f;
}

.nc-lightbox-head code {
  font-size: 0.76rem;
  color: #4f645c;
  font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
}

.nc-lightbox-tools {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.nc-lb-count {
  font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
  font-size: 0.8rem;
  color: #365047;
  min-width: 44px;
  text-align: center;
}

.nc-lb-btn {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  border: 1px solid #cdd8d1;
  background: #ffffff;
  color: #19342f;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.nc-lb-btn:hover {
  border-color: #1f6f54;
  color: #1f6f54;
}

.nc-lb-btn.close {
  background: #1c3630;
  border-color: #1c3630;
  color: #ffffff;
}

.nc-lb-btn.close:hover {
  background: #1f6f54;
  border-color: #1f6f54;
}

.nc-lightbox-stage {
  overflow: auto;
  background: #e4ebe6;
  display: flex;
  justify-content: center;
}

.nc-lightbox-stage img {
  display: block;
  max-width: 100%;
  max-height: 70dvh;
  width: auto;
  height: auto;
  object-fit: contain;
}

.nc-lightbox-foot {
  padding: 14px 18px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  flex-wrap: wrap;
  border-top: 1px solid #d8e1da;
}

.nc-lightbox-foot p {
  margin: 0;
  font-size: 0.86rem;
  color: #4e635b;
}

.nc-lightbox-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.nc-lightbox-tags span {
  font-size: 0.76rem;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: 999px;
  background: #dfece4;
  color: #1f5c47;
}

@media (max-width: 860px) {
  .nc-zoom-btn span {
    display: none;
  }
}

@media (max-width: 600px) {
  .nc-browser-bar {
    padding: 10px 12px;
  }

  .nc-caption-bar {
    padding: 16px;
  }
}
</style>
