<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { Singularity } from '@bg-effects/singularity'
import { Icon } from '@iconify/vue'

const scrolled = ref(false)
const mobileOpen = ref(false)
const currentSection = ref('home')

const navItems = [
  { id: 'home', label: '首页', href: '#home' },
  { id: 'docs', label: '在线文档', href: '/guide/introduction/aant', external: true },
  { id: 'demo', label: '在线演示', href: '/guide/vip/demo', external: true },
  { id: 'source', label: '源代码', href: 'https://gitee.com/woshilgx/aant-boot-open', external: true },
  { id: 'vip', label: '加入会员', href: '/guide/vip/vip' },
  { id: 'product', label: '框架生态', href: '/product/aant-product', external: true },
  { id: 'contact', label: '联系我们', href: '/commercial/customized', external: true }
]

const features = [
  {
    icon: 'solar:cpu-bolt-linear',
    title: '高性能框架',
    description: '基于 Rust 重构的底层核心，毫秒级响应，支持千万级并发请求。',
    color: 'blue'
  },
  {
    icon: 'solar:graph-up-linear',
    title: '分布式架构',
    description: '去中心化节点部署，如同蚁穴般坚固，单点故障不影响整体运行。',
    color: 'red'
  },
  {
    icon: 'solar:shield-keyhole-linear',
    title: '群体免疫安全',
    description: '自适应威胁感知系统，一旦发现攻击，全网节点同步更新防御策略。',
    color: 'blue'
  },
  {
    icon: 'solar:layers-minimalistic-linear',
    title: '神经元同步',
    description: '实时状态同步机制，确保海量数据在复杂网络环境下的强一致性。',
    color: 'red'
  }
]

const projects = [
  {
    image: 'https://hoirqrkdgbmvpwutwuwj.supabase.co/storage/v1/object/public/assets/assets/917d6f93-fb36-439a-8c48-884b67b35381_1600w.jpg',
    tags: ['React', 'WebGL'],
    title: 'CyberMap Vis',
    description: '全球威胁实时可视化大屏系统。'
  },
  {
    image: 'https://images.unsplash.com/photo-1635070041078-e363dbe005cb?q=80&w=1000&auto=format&fit=crop',
    tags: ['Python', 'AI/ML'],
    title: 'Ant Colony AI',
    description: '基于仿生学的物流路径智能规划引擎。'
  },
  {
    image: 'https://images.unsplash.com/photo-1518770660439-4636190af475?q=80&w=1000&auto=format&fit=crop',
    tags: ['IoT', 'Rust'],
    title: 'Nexus Node',
    description: '工业级物联网边缘计算节点固件。'
  },
  {
    image: 'https://images.unsplash.com/photo-1550751827-4bd374c3f58b?q=80&w=1000&auto=format&fit=crop',
    tags: ['Web3', 'Solidity'],
    title: 'Hive Chain',
    description: '专为DAO组织设计的轻量级治理链。'
  }
]

const contactForm = ref({
  name: '',
  email: '',
  message: ''
})

const handleScroll = () => {
  scrolled.value = window.pageYOffset > 50
  
  const sections = ['home', 'features', 'portfolio', 'contact', 'docs', 'demo', 'vip', 'product']
  const scrollPos = window.pageYOffset + 100
  
  for (const section of sections) {
    const el = document.getElementById(section)
    if (el) {
      const offsetTop = el.offsetTop
      const offsetHeight = el.offsetHeight
      if (scrollPos >= offsetTop && scrollPos < offsetTop + offsetHeight) {
        currentSection.value = section
        break
      }
    }
  }
}

const handleNavClick = (item) => {
  currentSection.value = item.id
  mobileOpen.value = false
}

onMounted(() => {
  window.addEventListener('scroll', handleScroll)
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})

const submitForm = () => {
  console.log('提交表单:', contactForm.value)
}
</script>

<template>
  <div class="aa-home">

    <header
      class="fixed top-0 w-full z-50 transition-all duration-300"
      :class="scrolled ? 'bg-[#0A0F1A]/90 backdrop-blur-md border-b border-white/5 py-4' : 'bg-transparent py-6'"
    >
      <div class="max-w-7xl mx-auto px-6 flex items-center justify-between">
        <a href="#" class="flex items-center gap-3 group">
          <img src="/logos/slogan-image.png" alt="Logo" class="h-8 w-auto" />
          <div class="font-tech tracking-tight font-semibold" style="font-size: 2.25rem;">
            <span class="text-ant-blue group-hover:text-white transition-colors">ANGRY</span><span class="text-ant-red">ANT</span>
          </div>
        </a>

        <nav class="desktop-nav">
          <a 
            v-for="item in navItems" 
            :key="item.id"
            :href="item.href"
            :target="item.external ? '_blank' : '_self'"
            class="nav-link"
            :class="{ 
              'nav-link-active': currentSection === item.id,
              'nav-link-primary': item.primary 
            }"
            @click="handleNavClick(item)"
          >
            {{ item.label }}
          </a>
        </nav>

        <button @click="mobileOpen = !mobileOpen" class="mobile-nav-btn z-50 text-white focus:outline-none">
          <Icon :icon="mobileOpen ? 'solar:close-square-linear' : 'solar:hamburger-menu-linear'" width="32" />
        </button>

        <div
          v-show="mobileOpen"
          class="fixed inset-0 bg-ant-bg z-40 flex flex-col items-center justify-center space-y-8 md:hidden"
        >
          <a @click="mobileOpen = false" href="#home" class="font-tech text-white" style="font-size: 1.5rem;">首页</a>
          <a @click="mobileOpen = false" href="#docs" class="font-tech text-white" style="font-size: 1.5rem;">在线文档</a>
          <a @click="mobileOpen = false" href="https://admin.angryant.vip/" target="_blank" class="font-tech text-white" style="font-size: 1.5rem;">在线演示</a>
          <a href="https://github.com/vbenjs/vue-vben-admin" target="_blank" class="font-tech text-white" style="font-size: 1.5rem;">源代码</a>
          <a href="#" class="font-tech text-white" style="font-size: 1.5rem;">加入会员</a>
          <a href="#" class="font-tech text-white" style="font-size: 1.5rem;">官方产品</a>
          <a @click="mobileOpen = false" href="#contact" class="font-tech text-ant-red" style="font-size: 1.5rem;">联系我们</a>
        </div>
      </div>
    </header>

    <section id="home" class="relative h-screen flex flex-col justify-center items-center overflow-hidden z-content">
      <div class="absolute inset-0 z-0">
        <Singularity :speed="0.3" class="fullscreen-bg" />
      </div>
      
      <div class="relative z-10 text-center px-4 max-w-5xl mx-auto mt-[-5vh]">
        <div class="inline-flex items-center gap-2 px-3 py-1 mb-8 border border-ant-blue/30 rounded-full bg-ant-blue/5 backdrop-blur-sm">
          <span class="w-1.5 h-1.5 rounded-full bg-ant-red animate-pulse"></span>
          <span class="text-xs font-mono text-ant-blue uppercase tracking-widest">ANGRY ANT 愤怒的蚂蚁-技术框架</span>
        </div>
        
        <!-- 品牌副标题 -->
        <div class="flex items-center justify-center gap-3 mb-4">
          <span class="h-px w-10 bg-gradient-to-r from-transparent to-ant-blue-60"></span>
          <span class="text-sm md:text-base text-slate-400 tracking-widest uppercase font-light">代码如蚁 · 力量不息</span>
          <span class="h-px w-10 bg-gradient-to-l from-transparent to-ant-red-60"></span>
        </div>

        <h1 class="font-tech text-5xl md:text-7xl lg:text-8xl font-bold tracking-tight mb-6 leading-tight select-none">
          <span class="block text-transparent bg-clip-text bg-gradient-to-r from-white to-slate-400">面向<span class="text-ant-blue text-glow-blue">AI</span>时代</span>
          <span class="block text-transparent bg-clip-text bg-gradient-to-r from-slate-400 to-white">企业级基础<span class="text-ant-red text-glow-red">框架</span></span>
        </h1>

        <!-- 核心能力列表 -->
        <div class="flex flex-col gap-1.5 mb-8 max-w-2xl mx-auto text-center">
		  <p class="text-sm md:text-base text-slate-400 tracking-wide">50+项目实战沉淀、开箱即用</p>
          <p class="text-sm md:text-base text-slate-400 tracking-wide">减少 AI Token 浪费，杜绝重复建设</p>
		  <p class="text-sm md:text-base text-slate-400 tracking-wide">提供丰富的"标准件"，让您和您的AI组合出业务的"无限可能"</p>
		  <p class="text-sm md:text-base text-slate-400 tracking-wide">基于框架的实战skills、驱动 AI 规范化交付，让屎山代码止于源头</p> 
        </div>

        <div class="flex flex-col sm:flex-row gap-4 justify-center">
          <a href="/guide/introduction/quick-start" target="_blank" class="btn-primary">
            开始探索
            <Icon icon="solar:arrow-right-linear" width="16" />
          </a>
          <a href="https://admin.angryant.vip/" target="_blank" class="btn-outline-red">
            查看演示
            <Icon icon="solar:play-linear" width="16" />
          </a>
        </div>
      </div>

      <div class="absolute bottom-10 left-1/2 -translate-x-1/2 z-10 text-slate-500 text-xs">
        Copyright © 2021~2026 广州好掌信息科技有限公司 版权所有. 粤ICP备20020781号-1
      </div>
    </section>

  <!--  <section id="features" class="relative py-24 z-content bg-gradient-to-b from-transparent to-ant-bg/90">
      <div class="max-w-7xl mx-auto px-6">
        <div class="mb-16">
          <h2 class="font-tech text-3xl md:text-4xl font-semibold tracking-tight text-white mb-3">
            <span class="text-ant-blue">///</span> 核心技术特点
          </h2>
          <p class="text-slate-400 max-w-xl text-sm">模拟蚁群算法的分布式节点，实现数据的高效搬运与重组。</p>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          <div
            v-for="(feature, index) in features"
            :key="index"
            class="group glass-panel p-6 rounded hover:border-ant-blue/50 transition-all duration-300 hover:-translate-y-1"
            :class="feature.color === 'red' ? 'hover:border-ant-red/50' : ''"
          >
            <div
              class="w-12 h-12 rounded flex items-center justify-center mb-5 group-hover:scale-110 transition-transform"
              :class="feature.color === 'red' ? 'bg-ant-red/10 text-ant-red' : 'bg-ant-blue/10 text-ant-blue'"
            >
              <Icon :icon="feature.icon" width="28" />
            </div>
            <h3 class="font-tech text-lg font-medium text-white mb-2">{{ feature.title }}</h3>
            <p class="text-slate-400 text-xs leading-relaxed mb-4">
              {{ feature.description }}
            </p>
            <div
              class="h-px w-0 group-hover:w-full transition-all duration-500"
              :class="feature.color === 'red' ? 'bg-ant-red' : 'bg-ant-blue'"
            ></div>
          </div>
        </div>
      </div>
    </section>

    <section id="portfolio" class="py-24 z-content bg-ant-bg border-t border-slate-800/50">
      <div class="max-w-7xl mx-auto px-6">
        <div class="flex justify-between items-end mb-16">
          <div>
            <h2 class="font-tech text-3xl md:text-4xl font-semibold tracking-tight text-white mb-2">
              <span class="text-ant-red">///</span> 蚁阵项目库
            </h2>
            <p class="text-slate-400 text-sm">探索我们构建的数字生态系统。</p>
          </div>
          <button class="hidden md:flex items-center gap-2 text-sm text-ant-blue hover:text-white transition-colors">
            查看更多项目 <Icon icon="solar:arrow-right-linear" />
          </button>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          <div
            v-for="(project, index) in projects"
            :key="index"
            class="group relative overflow-hidden rounded border border-slate-800 bg-ant-panel"
          >
            <div class="aspect-[4/3] overflow-hidden">
              <div class="absolute inset-0 bg-ant-blue/20 z-10 opacity-0 group-hover:opacity-100 transition-opacity duration-300 mix-blend-overlay"></div>
              <img :src="project.image" class="w-full h-full object-cover transition-transform duration-700 group-hover:scale-110 grayscale group-hover:grayscale-0" :alt="project.title">
            </div>
            <div class="p-5">
              <div class="flex gap-2 mb-3">
                <span
                  v-for="(tag, tagIndex) in project.tags"
                  :key="tagIndex"
                  class="px-2 py-0.5 text-[10px] font-bold uppercase tracking-wider rounded-sm"
                  :class="tagIndex === 0 ? 'bg-ant-blue/10 text-ant-blue' : 'bg-slate-800 text-slate-400'"
                >
                  {{ tag }}
                </span>
              </div>
              <h3 class="font-tech text-white text-lg font-medium mb-1">{{ project.title }}</h3>
              <p class="text-slate-500 text-xs line-clamp-2">{{ project.description }}</p>
            </div>
          </div>
        </div>
        
        <button class="md:hidden mt-8 w-full py-3 border border-slate-700 text-sm text-white rounded hover:bg-slate-800">查看更多项目</button>
      </div>
    </section>

    <section id="contact" class="py-24 z-content bg-[#05080e] relative overflow-hidden">
      <div class="absolute top-0 right-0 w-1/3 h-full bg-gradient-to-l from-ant-blue/5 to-transparent pointer-events-none"></div>

      <div class="max-w-7xl mx-auto px-6 grid md:grid-cols-2 gap-16 relative z-10">
        <div>
          <h2 class="font-tech text-3xl font-semibold text-white mb-6">联系我们</h2>
          <p class="text-slate-400 mb-8 max-w-md">无论您是想建立分布式系统，还是对人工智能有新的构想，愤怒的蚂蚁团队都准备好为您赋能。</p>
          
          <div class="space-y-6">
            <div class="flex items-center gap-4 group">
              <div class="w-10 h-10 rounded bg-slate-900 border border-slate-800 flex items-center justify-center text-ant-blue group-hover:border-ant-blue transition-colors">
                <Icon icon="solar:letter-linear" width="20" />
              </div>
              <div>
                <div class="text-xs text-slate-500">Email</div>
                <div class="text-white">hello@angryants.tech</div>
              </div>
            </div>
            <div class="flex items-center gap-4 group">
              <div class="w-10 h-10 rounded bg-slate-900 border border-slate-800 flex items-center justify-center text-ant-red group-hover:border-ant-red transition-colors">
                <Icon icon="solar:phone-linear" width="20" />
              </div>
              <div>
                <div class="text-xs text-slate-500">Phone</div>
                <div class="text-white">+86 400-ANGRY-ANT</div>
              </div>
            </div>
          </div>

          <div class="mt-10 flex gap-4">
            <a href="#" class="text-slate-400 hover:text-ant-blue transition-colors"><Icon icon="solar:brand-github-bold" width="24" /></a>
            <a href="#" class="text-slate-400 hover:text-ant-blue transition-colors"><Icon icon="solar:brand-twitter-bold" width="24" /></a>
            <a href="#" class="text-slate-400 hover:text-ant-blue transition-colors"><Icon icon="solar:brand-dribbble-bold" width="24" /></a>
          </div>
        </div>

        <div class="glass-panel p-8 rounded-lg border border-slate-800">
          <form class="space-y-6" @submit.prevent="submitForm">
            <div>
              <label class="block text-xs font-medium text-slate-400 mb-2">姓名</label>
              <input
                v-model="contactForm.name"
                type="text"
                class="w-full bg-[#0A0F1A] border border-slate-700 rounded px-4 py-3 text-white focus:outline-none focus:border-ant-blue transition-colors"
              >
            </div>
            <div>
              <label class="block text-xs font-medium text-slate-400 mb-2">邮箱</label>
              <input
                v-model="contactForm.email"
                type="email"
                class="w-full bg-[#0A0F1A] border border-slate-700 rounded px-4 py-3 text-white focus:outline-none focus:border-ant-blue transition-colors"
              >
            </div>
            <div>
              <label class="block text-xs font-medium text-slate-400 mb-2">消息</label>
              <textarea
                v-model="contactForm.message"
                rows="4"
                class="w-full bg-[#0A0F1A] border border-slate-700 rounded px-4 py-3 text-white focus:outline-none focus:border-ant-blue transition-colors"
              ></textarea>
            </div>
            <button type="submit" class="w-full bg-ant-blue text-white font-medium py-3 rounded hover:bg-blue-600 transition-colors">发送消息</button>
          </form>
        </div>
      </div>
    </section>

    <footer class="bg-ant-bg border-t border-slate-900 py-10 z-content relative">
      <div class="max-w-7xl mx-auto px-6 flex flex-col md:flex-row justify-between items-center gap-6">
        <div class="flex items-center gap-2">
          <Icon icon="solar:bug-linear" class="text-ant-blue" />
          <span class="font-tech text-white font-semibold">ANGRY ANTS</span>
        </div>
        
        <div class="flex gap-6 text-sm text-slate-500">
          <a href="#" class="hover:text-white transition-colors">隐私政策</a>
          <a href="#" class="hover:text-white transition-colors">服务条款</a>
          <a href="#" class="hover:text-white transition-colors">网站地图</a>
        </div>

        <div class="text-xs text-slate-600">
          © 2023 Angry Ants Tech. All rights reserved.
        </div>
      </div>
    </footer> -->
  </div>
</template>

<style>
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600&family=Orbitron:wght@400;500;600;700&display=swap');

.fullscreen-bg {
  background-color: #0A0F1A;
}

.morph-enter-active,
.morph-leave-active {
  transition: opacity 1.5s ease-in-out, transform 1.5s ease-in-out, filter 1.5s ease-in-out;
  filter: blur(0);
}

.morph-enter-from {
  opacity: 0;
  filter: blur(12px);
  transform: scale(0.9) translateY(10px);
}

.morph-enter-to {
  opacity: 1;
  filter: blur(0);
  transform: scale(1) translateY(0);
}

.morph-leave-from {
  opacity: 1;
  filter: blur(0);
  transform: scale(1) translateY(0);
}

.morph-leave-to {
  opacity: 0;
  filter: blur(12px);
  transform: scale(0.9) translateY(-10px);
}

.z-content {
  position: relative;
  z-index: 10;
}

:root {
  --color-blue: #0066FF;
  --color-red: #FF3366;
  --color-bg: #0A0F1A;
}

.aa-home {
  font-family: 'Inter', sans-serif;
  background-color: var(--color-bg);
  color: #E0E0E0;
}

.font-tech {
  font-family: 'Orbitron', sans-serif;
}

/* Desktop Navigation */
.desktop-nav {
  display: flex;
  align-items: center;
  gap: 1.5rem;
}

.nav-link {
  font-size: 0.875rem;
  font-weight: 500;
  color: #94a3b8;
  text-decoration: none;
  transition: color 0.15s;
  position: relative;
  padding: 0.5rem 0;
}

.nav-link::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 0;
  height: 2px;
  background-color: #0066FF;
  transition: width 0.3s ease;
}

.nav-link:hover {
  color: #0066FF;
}

.nav-link:hover::after {
  width: 100%;
}

.nav-link-active {
  color: #0066FF !important;
}

.nav-link-active::after {
  width: 100%;
}

.nav-link-primary {
  padding: 0.5rem 1.25rem;
  background-color: rgba(0, 102, 255, 0.1);
  color: #0066FF;
  border: 1px solid rgba(0, 102, 255, 0.5);
  border-radius: 0.25rem;
}

.nav-link-primary::after {
  display: none;
}

.nav-link-primary:hover {
  background-color: #0066FF;
  color: white;
}

/* Hide mobile nav button on desktop */
@media (min-width: 768px) {
  .mobile-nav-btn {
    display: none;
  }
}

@media (max-width: 767px) {
  .desktop-nav {
    display: none;
  }
  .mobile-nav-btn {
    display: block;
  }
}

/* Tailwind-like utilities */
.fixed { position: fixed; }
.absolute { position: absolute; }
.relative { position: relative; }
.top-0 { top: 0; }
.left-0 { left: 0; }
.right-0 { right: 0; }
.bottom-10 { bottom: 2.5rem; }
.inset-0 { inset: 0; }

.z-50 { z-index: 50; }
.z-40 { z-index: 40; }
.z-10 { z-index: 10; }

.flex { display: flex; }
.hidden { display: none; }
.block { display: block; }

.h-screen { height: 100vh; }
.h-full { height: 100%; }
.h-12 { height: 3rem; }
.h-10 { height: 2.5rem; }
.h-8 { height: 2rem; }
.h-1\.5 { height: 0.375rem; }
.h-px { height: 1px; }

.w-full { width: 100%; }
.w-12 { width: 3rem; }
.w-10 { width: 2.5rem; }
.w-8 { width: 2rem; }
.w-1\.5 { width: 0.375rem; }

.max-w-7xl { max-width: 80rem; }
.max-w-5xl { max-width: 64rem; }
.max-w-2xl { max-width: 42rem; }
.max-w-md { max-width: 28rem; }

.mx-auto { margin-left: auto; margin-right: auto; }
.mb-2 { margin-bottom: 0.5rem; }
.mb-3 { margin-bottom: 0.75rem; }
.mb-4 { margin-bottom: 1rem; }
.mb-6 { margin-bottom: 1.5rem; }
.mb-8 { margin-bottom: 2rem; }
.mb-10 { margin-bottom: 2.5rem; }
.mb-16 { margin-bottom: 4rem; }
.mt-8 { margin-top: 2rem; }
.mt-10 { margin-top: 2.5rem; }

.gap-2 { gap: 0.5rem; }
.gap-4 { gap: 1rem; }
.gap-5 { gap: 1.25rem; }
.gap-6 { gap: 1.5rem; }
.gap-8 { gap: 2rem; }
.gap-16 { gap: 4rem; }

.space-y-6 > * + * { margin-top: 1.5rem; }
.space-y-8 > * + * { margin-top: 2rem; }

.grid { display: grid; }
.grid-cols-1 { grid-template-columns: repeat(1, minmax(0, 1fr)); }

.justify-center { justify-content: center; }
.justify-between { justify-content: space-between; }
.items-center { align-items: center; }

.text-center { text-align: center; }
.text-right { text-align: right; }

.text-xs { font-size: 0.75rem; line-height: 1rem; }
.text-sm { font-size: 0.875rem; line-height: 1.25rem; }
.text-lg { font-size: 1.125rem; line-height: 1.75rem; }
.text-xl { font-size: 1.25rem; line-height: 1.75rem; }

.font-medium { font-weight: 500; }
.font-semibold { font-weight: 600; }
.font-bold { font-weight: 700; }

.tracking-tight { letter-spacing: -0.025em; }
.tracking-widest { letter-spacing: 0.1em; }
.uppercase { text-transform: uppercase; }

.leading-tight { line-height: 1.25; }

.p-6 { padding: 1.5rem; }
.p-8 { padding: 2rem; }
.px-3 { padding-left: 0.75rem; padding-right: 0.75rem; }
.px-4 { padding-left: 1rem; padding-right: 1rem; }
.px-5 { padding-left: 1.25rem; padding-right: 1.25rem; }
.px-6 { padding-left: 1.5rem; padding-right: 1.5rem; }
.px-8 { padding-left: 2rem; padding-right: 2rem; }
.py-2 { padding-top: 0.5rem; padding-bottom: 0.5rem; }
.py-3 { padding-top: 0.75rem; padding-bottom: 0.75rem; }
.py-3\.5 { padding-top: 0.875rem; padding-bottom: 0.875rem; }
.py-4 { padding-top: 1rem; padding-bottom: 1rem; }
.py-6 { padding-top: 1.5rem; padding-bottom: 1.5rem; }
.py-10 { padding-top: 2.5rem; padding-bottom: 2.5rem; }
.py-24 { padding-top: 6rem; padding-bottom: 6rem; }
.px-2 { padding-left: 0.5rem; padding-right: 0.5rem; }
.py-0\.5 { padding-top: 0.125rem; padding-bottom: 0.125rem; }

.mt-\[-5vh\] { margin-top: -5vh; }

.border { border-width: 1px; }
.border-b { border-bottom-width: 1px; }
.border-t { border-top-width: 1px; }
.border-white\/5 { border-color: rgba(255, 255, 255, 0.05); }
.border-slate-700 { border-color: #334155; }
.border-slate-800 { border-color: #1e293b; }
.border-slate-900 { border-color: #0f172a; }
.border-ant-blue\/30 { border-color: rgba(0, 102, 255, 0.3); }
.border-ant-blue\/50 { border-color: rgba(0, 102, 255, 0.5); }
.border-ant-red\/50 { border-color: rgba(255, 51, 102, 0.5); }

.bg-transparent { background-color: transparent; }
.bg-\\[\\#0A0F1A\\] { background-color: #0A0F1A; }
.bg-\\[\\#05080e\\] { background-color: #05080e; }
.bg-ant-bg { background-color: #0A0F1A; }
.bg-ant-panel { background-color: #111827; }
.bg-ant-blue { background-color: #0066FF; }
.bg-ant-blue\\/10 { background-color: rgba(0, 102, 255, 0.1); }
.bg-ant-blue\\/5 { background-color: rgba(0, 102, 255, 0.05); }
.bg-ant-red\\/10 { background-color: rgba(255, 51, 102, 0.1); }
.bg-slate-900 { background-color: #0f172a; }
.bg-slate-800 { background-color: #1e293b; }
.bg-gradient-to-r { background-image: linear-gradient(to right, var(--tw-gradient-stops)); }
.bg-gradient-to-b { background-image: linear-gradient(to bottom, var(--tw-gradient-stops)); }
.from-transparent { --tw-gradient-from: transparent; --tw-gradient-stops: var(--tw-gradient-from), var(--tw-gradient-to, rgba(0, 0, 0, 0)); }
.to-ant-bg\\/90 { --tw-gradient-to: rgba(10, 15, 26, 0.9); }

.text-white { color: white; }
.text-slate-400 { color: #94a3b8; }
.text-slate-500 { color: #64748b; }
.text-slate-600 { color: #475569; }
.text-ant-blue { color: #0066FF; }
.text-ant-red { color: #FF3366; }
.text-transparent { color: transparent; }

.backdrop-blur-sm { backdrop-filter: blur(4px); }
.backdrop-blur-md { backdrop-filter: blur(12px); }

.rounded { border-radius: 0.25rem; }
.rounded-sm { border-radius: 0.125rem; }
.rounded-full { border-radius: 9999px; }
.rounded-lg { border-radius: 0.5rem; }

.transition-all { transition-property: all; transition-timing-function: cubic-bezier(0.4, 0, 0.2, 1); transition-duration: 150ms; }
.transition-colors { transition-property: color, background-color, border-color, text-decoration-color, fill, stroke; transition-timing-function: cubic-bezier(0.4, 0, 0.2, 1); transition-duration: 150ms; }
.transition-transform { transition-property: transform; transition-timing-function: cubic-bezier(0.4, 0, 0.2, 1); transition-duration: 150ms; }
.transition-opacity { transition-property: opacity; transition-timing-function: cubic-bezier(0.4, 0, 0.2, 1); transition-duration: 150ms; }

.duration-300 { transition-duration: 300ms; }
.duration-500 { transition-duration: 500ms; }

.overflow-hidden { overflow: hidden; }
.overflow-x-hidden { overflow-x: hidden; }

.cursor-pointer { cursor: pointer; }
.select-none { user-select: none; }

.pointer-events-auto { pointer-events: auto; }
.pointer-events-none { pointer-events: none; }

.opacity-0 { opacity: 0; }
.opacity-60 { opacity: 0.6; }

.duration-200 { transition-duration: 200ms; }
.duration-300 { transition-duration: 300ms; }

.ease-out { transition-timing-function: cubic-bezier(0, 0, 0.2, 1); }
.ease-in { transition-timing-function: cubic-bezier(0.4, 0, 1, 1); }

.translate-x-full { transform: translateX(100%); }
.-translate-x-1\/2 { transform: translateX(-50%); }

.animate-pulse { animation: pulse 2s cubic-bezier(0.4, 0, 0.6, 1) infinite; }
.animate-bounce { animation: bounce 1s infinite; }

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: .5; }
}

@keyframes bounce {
  0%, 100% { transform: translateX(-50%) translateY(-25%); animation-timing-function: cubic-bezier(0.8, 0, 1, 1); }
  50% { transform: translateX(-50%) translateY(-25%) translateY(-50%); animation-timing-function: cubic-bezier(0, 0, 0.2, 1); }
}

.hover\\:scale-110:hover { transform: scale(1.1); }
.hover\\:translate-x-1:hover { transform: translateX(0.25rem); }
.hover\\:-translate-y-1:hover { transform: translateY(-0.25rem); }
.hover\\:border-ant-blue:hover { border-color: #0066FF; }
.hover\\:border-ant-red:hover { border-color: #FF3366; }
.hover\\:bg-ant-blue:hover { background-color: #0066FF; }
.hover\\:bg-ant-red:hover { background-color: #FF3366; }
.hover\\:bg-slate-800:hover { background-color: #1e293b; }
.hover\\:text-white:hover { color: white; }
.hover\\:text-ant-blue:hover { color: #0066FF; }

.hover\\:opacity-100:hover { opacity: 1; }
.hover\\:shadow-\\[0_0_20px_rgba\\(0\\,102\\,255\\,0\\.4\\)\\]:hover { box-shadow: 0 0 20px rgba(0, 102, 255, 0.4); }
.hover\\:shadow-\\[0_0_20px_rgba\\(255\\,51\\,102\\,0\\.4\\)\\]:hover { box-shadow: 0 0 20px rgba(255, 51, 102, 0.4); }

.group:hover .group-hover\\:scale-110 { transform: scale(1.1); }
.group:hover .group-hover\\:text-white { color: white; }
.group:hover .group-hover\\:text-ant-red { color: #FF3366; }
.group:hover .group-hover\\:w-full { width: 100%; }
.group:hover .group-hover\\:grayscale-0 { filter: grayscale(0); }
.group:hover .group-hover\\:opacity-100 { opacity: 1; }

.focus\\:outline-none:focus { outline: 2px solid transparent; outline-offset: 2px; }
.focus\\:border-ant-blue:focus { border-color: #0066FF; }

.text-glow-blue { text-shadow: 0 0 20px rgba(0, 102, 255, 0.6); }
.text-glow-red { text-shadow: 0 0 20px rgba(255, 51, 102, 0.6); }

.glass-panel {
  background: rgba(17, 24, 39, 0.7);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.05);
}

/* CTA Buttons */
.btn-primary {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.875rem 2rem;
  font-size: 0.9375rem;
  font-weight: 600;
  color: white;
  background-color: #0066FF;
  border-radius: 0.5rem;
  text-decoration: none;
  transition: all 0.3s ease;
  letter-spacing: 0.02em;
}

.btn-primary:hover {
  background-color: #3d8bfd;
  box-shadow: 0 0 24px rgba(0, 102, 255, 0.4);
  transform: translateY(-1px);
}

.btn-outline {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.875rem 2rem;
  font-size: 0.9375rem;
  font-weight: 600;
  color: #E0E0E0;
  background-color: transparent;
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 0.5rem;
  text-decoration: none;
  transition: all 0.3s ease;
  letter-spacing: 0.02em;
}

.btn-outline:hover {
  border-color: rgba(255, 255, 255, 0.4);
  background-color: rgba(255, 255, 255, 0.05);
  transform: translateY(-1px);
}

.btn-outline-red {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.875rem 2rem;
  font-size: 0.9375rem;
  font-weight: 600;
  color: #FF3366;
  background-color: transparent;
  border: 1px solid rgba(255, 51, 102, 0.4);
  border-radius: 0.5rem;
  text-decoration: none;
  transition: all 0.3s ease;
  letter-spacing: 0.02em;
}

.btn-outline-red:hover {
  color: #FF3366;
  border-color: #FF3366;
  background-color: rgba(255, 51, 102, 0.08);
  box-shadow: 0 0 24px rgba(255, 51, 102, 0.35);
  transform: translateY(-1px);
}

.bg-clip-text { -webkit-background-clip: text; background-clip: text; }

.grayscale { filter: grayscale(100%); }
.grayscale-0 { filter: grayscale(0); }

.mix-blend-overlay { mix-blend-mode: overlay; }

.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.antialiased { -webkit-font-smoothing: antialiased; -moz-osx-font-smoothing: grayscale; }

.selection\\:bg-ant-red::selection { background-color: #FF3366; }
.selection\\:text-white::selection { color: white; }

.font-light { font-weight: 300; }

.bg-gradient-to-l { background-image: linear-gradient(to left, var(--tw-gradient-stops)); }

.to-ant-blue-60 { --tw-gradient-to: rgba(0, 102, 255, 0.6); --tw-gradient-stops: var(--tw-gradient-from), var(--tw-gradient-to); }
.to-ant-red-60 { --tw-gradient-to: rgba(255, 51, 102, 0.6); --tw-gradient-stops: var(--tw-gradient-from), var(--tw-gradient-to); }

/* Responsive */
@media (min-width: 768px) {
  .md\:flex { display: flex !important; }
  .md\:hidden { display: none !important; }
  .hidden { display: none; }
  .md\:grid-cols-2 { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .md\:flex-row { flex-direction: row; }
  .md\:justify-between { justify-content: space-between; }
}

@media (min-width: 1024px) {
  .lg\:text-8xl { font-size: 6rem; line-height: 1; }
  .lg\:grid-cols-4 { grid-template-columns: repeat(4, minmax(0, 1fr)); }
}

@media (min-width: 768px) and (max-width: 1023px) {
  .md\:text-7xl { font-size: 4.5rem; }
}

@media (max-width: 767px) {
  .text-5xl { font-size: 3rem; }
}
</style>
