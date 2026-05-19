<template>
  <div class="datetime-range-demo">
    <!-- 快速导航 -->
    <div class="quick-nav" :class="{ 'nav-visible': navVisible }">
      <div class="nav-toggle" @click="navVisible = !navVisible">
        <el-icon><Menu /></el-icon>
      </div>
      <div class="nav-content" v-show="navVisible">
        <div class="nav-header">
          <span>快速导航</span>
          <el-icon @click="navVisible = false" style="cursor: pointer;"><Close /></el-icon>
        </div>
        <div class="nav-items">
          <a
            v-for="item in navItems"
            :key="item.id"
            :class="{ 'active': activeSection === item.id }"
            @click.prevent="scrollToSection(item.id)"
            style="cursor: pointer;"
          >
            {{ item.label }}
          </a>
        </div>
      </div>
    </div>

    <div class="header">
      <h1>DateTimeRange 日期时间范围选择器</h1>
      <p class="description">基于 Element Plus DateTimeRange组件二次封装，简化代码，返回格式化的字符串 "yyyy-MM-dd HH:mm:ss,yyyy-MM-dd HH:mm:ss"</p>
    </div>

    <div class="demo-section" id="basic-usage">
      <h2>基础用法</h2>
      <p class="section-description">
        使用 v-model 进行双向绑定，组件返回格式为 "yyyy-MM-dd HH:mm:ss,yyyy-MM-dd HH:mm:ss" 的字符串。
      </p>
      
      <div class="demo-block">
        <h3>基本示例</h3>
        <div class="demo-content">
          <aa-datetimerange v-model="value1"></aa-datetimerange>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ value1 || '未选择' }}</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code1')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code1"><code>&lt;aa-datetimerange v-model="value1"&gt;&lt;/aa-datetimerange&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>带默认值</h3>
        <div class="demo-content">
          <aa-datetimerange v-model="value2"></aa-datetimerange>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ value2 || '未选择' }}</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code2')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code2"><code>&lt;aa-datetimerange v-model="value2"&gt;&lt;/aa-datetimerange&gt;</code></pre>
        </div>
      </div>
    </div>

    <div class="demo-section" id="props">
      <h2>属性说明</h2>
      <table class="props-table">
        <thead>
          <tr>
            <th>属性名</th>
            <th>说明</th>
            <th>类型</th>
            <th>可选值</th>
            <th>默认值</th>
          </tr>
        </thead>
        <tbody>
          <tr>
            <td><code>modelValue</code></td>
            <td>绑定值，格式为 "yyyy-MM-dd HH:mm:ss,yyyy-MM-dd HH:mm:ss"</td>
            <td>String</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>size</code></td>
            <td>组件大小</td>
            <td>String</td>
            <td>large / default / small</td>
            <td>default</td>
          </tr>
          <tr>
            <td><code>placeholder</code></td>
            <td>占位文本</td>
            <td>String</td>
            <td>-</td>
            <td>'请选择日期时间范围'</td>
          </tr>
          <tr>
            <td><code>disabled</code></td>
            <td>是否禁用</td>
            <td>Boolean</td>
            <td>-</td>
            <td>false</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="demo-section" id="events">
      <h2>事件说明</h2>
      <table class="props-table">
        <thead>
          <tr>
            <th>事件名</th>
            <th>说明</th>
            <th>回调参数</th>
          </tr>
        </thead>
        <tbody>
          <tr>
            <td><code>update:modelValue</code></td>
            <td>当绑定值变化时触发</td>
            <td>新的值 (String)</td>
          </tr>
          <tr>
            <td><code>change</code></td>
            <td>当用户确认选定的值时触发</td>
            <td>组件绑定值 (String)</td>
          </tr>
          <tr>
            <td><code>focus</code></td>
            <td>当组件获得焦点时触发</td>
            <td>-</td>
          </tr>
          <tr>
            <td><code>blur</code></td>
            <td>当组件失去焦点时触发</td>
            <td>-</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="demo-section" id="usage">
      <h2>使用说明</h2>

      <div class="tip">
        <i class="icon-tip"></i>
        <span>
          注意：该组件已经全局注册，无需在组件中单独引入和注册。<br/>
          完整前后端交付使用例子，请查看【应用案例】-【个人简历管理】-【离职时间】
        </span>
      </div>
      
      <div class="code-block">
        <div class="code-title">使用示例</div>
        <button class="copy-btn" @click="copyCode('code3')">
          <el-icon><CopyDocument /></el-icon> 复制代码
        </button>
        <pre id="code3"><code>&lt;template&gt;
  &lt;div&gt;
    &lt;aa-datetimerange 
      v-model="queryParams.daterank" 
      size="default"
      @change="handleDateChange"
    &gt;&lt;/aa-datetimerange&gt;
  &lt;/div&gt;
&lt;/template&gt;

&lt;script setup lang="ts"&gt;
import { ref } from 'vue'

const queryParams = ref({
  daterank: ''
})

const handleDateChange = (value: string) => {
  console.log('日期范围变化:', value)
}
&lt;/script&gt;</code></pre>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { CopyDocument, Menu, Close } from '@element-plus/icons-vue'

// 示例数据
const value1 = ref('')
const value2 = ref('2025-01-01 10:00:00,2025-01-02 15:30:00')

// ==================== 导航相关 ====================
const navVisible = ref(true)
const activeSection = ref('basic-usage')

const navItems = [
  { id: 'basic-usage', label: '基础用法' },
  { id: 'props', label: '属性说明' },
  { id: 'events', label: '事件说明' },
  { id: 'usage', label: '使用说明' }
]

const scrollToSection = (sectionId: string) => {
  const element = document.getElementById(sectionId)
  if (element) {
    const offsetTop = element.offsetTop - 20
    window.scrollTo({
      top: offsetTop,
      behavior: 'smooth'
    })
  }
}

// ==================== 通用功能 ====================
const copyCode = async (id: string) => {
  const codeElement = document.getElementById(id)
  if (!codeElement) return
  
  const codeText = codeElement.innerText
  
  try {
    await navigator.clipboard.writeText(codeText)
    ElMessage.success('代码已复制到剪贴板')
  } catch (err) {
    console.error('复制失败:', err)
    
    // 降级方案
    const textArea = document.createElement('textarea')
    textArea.value = codeText
    document.body.appendChild(textArea)
    textArea.select()
    
    try {
      document.execCommand('copy')
      ElMessage.success('代码已复制到剪贴板')
    } catch (e) {
      console.error('降级复制也失败:', e)
      ElMessage.error('复制失败，请手动复制代码')
    } finally {
      document.body.removeChild(textArea)
    }
  }
}

const handleScroll = () => {
  const sections = ['basic-usage', 'props', 'events', 'usage']
  const scrollPosition = window.scrollY + 100
  
  for (let i = sections.length - 1; i >= 0; i--) {
    const section = document.getElementById(sections[i])
    if (section && section.offsetTop <= scrollPosition) {
      activeSection.value = sections[i]
      break
    }
  }
}

onMounted(() => {
  window.addEventListener('scroll', handleScroll)
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style scoped>
.datetime-range-demo {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', Arial, sans-serif;
  color: #2c3e50;
  line-height: 1.6;
  position: relative;
}

/* 快速导航样式 */
.quick-nav {
  position: fixed;
  top: 50%;
  right: 20px;
  transform: translateY(-50%);
  z-index: 1000;
}

.nav-toggle {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
  transition: all 0.3s;
  color: white;
  font-size: 24px;
}

.nav-toggle:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.6);
}

.nav-content {
  position: absolute;
  right: 0;
  top: 0;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  min-width: 200px;
  overflow: hidden;
  animation: slideIn 0.3s ease-out;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateX(20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.nav-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.nav-items {
  padding: 10px 0;
  max-height: 400px;
  overflow-y: auto;
}

.nav-items a {
  display: block;
  padding: 12px 20px;
  color: #2c3e50;
  text-decoration: none;
  transition: all 0.2s;
  border-left: 3px solid transparent;
}

.nav-items a:hover {
  background: #f0f9ff;
  color: #667eea;
  border-left-color: #667eea;
}

.nav-items a.active {
  background: #edf2ff;
  color: #667eea;
  font-weight: 600;
  border-left-color: #667eea;
}

.header {
  text-align: center;
  margin-bottom: 50px;
  padding: 40px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: white;
  position: relative;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.header h1 {
  font-size: 36px;
  font-weight: 600;
  margin-bottom: 15px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.description {
  font-size: 18px;
  opacity: 0.9;
  max-width: 700px;
  margin: 0 auto;
}

.demo-section {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  margin-bottom: 30px;
  padding: 30px;
  border: 1px solid #eef1f5;
  transition: transform 0.2s, box-shadow 0.2s;
  scroll-margin-top: 20px;
}

.demo-section:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 25px rgba(0, 0, 0, 0.08);
}

.demo-section h2 {
  color: #2c3e50;
  margin-top: 0;
  padding-bottom: 15px;
  border-bottom: 1px solid #eef1f5;
  font-size: 24px;
  font-weight: 600;
  display: flex;
  align-items: center;
}

.section-description {
  margin-bottom: 25px;
  color: #5e6d82;
  font-size: 16px;
  line-height: 1.7;
}

.demo-block {
  margin: 25px 0;
  padding: 25px;
  border: 1px solid #eef1f5;
  border-radius: 10px;
  background: #fafbfc;
  transition: all 0.2s;
}

.demo-block:hover {
  border-color: #d1d9e6;
  background: #f6f8fa;
}

.demo-block h3 {
  margin-top: 0;
  color: #2c3e50;
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px dashed #e1e4e8;
}

.demo-content {
  margin-bottom: 20px;
}

.value-display {
  margin-top: 20px;
  padding: 15px;
  background: #edf7ff;
  border-radius: 8px;
  font-size: 14px;
  border-left: 4px solid #3498db;
}

.value-text {
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  color: #e74c3c;
  background: #fff5f5;
  padding: 2px 6px;
  border-radius: 4px;
}

.code-block {
  background: #2d3748;
  border-radius: 10px;
  padding: 40px 20px 20px;
  position: relative;
  overflow-x: auto;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  margin-top: 20px;
}

.code-block pre {
  margin: 0;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 14px;
  line-height: 1.5;
  color: #e2e8f0;
  transition: all 0.3s ease;
}

.code-block code {
  display: block;
  padding: 0;
  background: none;
  color: #cbd5e0;
}

.code-title {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  background: #4a5568;
  padding: 10px 15px;
  font-size: 14px;
  color: #e2e8f0;
  font-weight: 500;
  letter-spacing: 0.5px;
}

/* 复制按钮样式 */
.copy-btn {
  position: absolute;
  top: 10px;
  right: 15px;
  background: #4a5568;
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 5px;
  z-index: 10;
}

.copy-btn:hover {
  background: #2d3748;
}

.copy-btn.copied {
  background: #48bb78;
}

/* 修复表格样式 - 扁平化 */
.props-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 20px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.props-table th, .props-table td {
  border: 1px solid #e1e4e8;
  padding: 14px 16px;
  text-align: left;
}

.props-table th {
  background: #f8f9fa;
  color: #2c3e50;
  font-weight: 600;
  position: sticky;
  top: 0;
}

.props-table tr:nth-child(even) {
  background-color: #f8f9fa;
}

.props-table tr:hover {
  background-color: #edf2f7;
}

.props-table code {
  background: #edf2f7;
  padding: 3px 6px;
  border-radius: 4px;
  color: #2d3748;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 13px;
}

.tip {
  padding: 16px 20px;
  background: linear-gradient(to right, #e3f2fd, #e8f5e9);
  border-radius: 8px;
  border-left: 5px solid #4caf50;
  margin: 20px 0;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.icon-tip {
  margin-right: 10px;
  width: 20px;
  height: 20px;
  background: #4caf50;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 12px;
  font-weight: bold;
}

.icon-tip::before {
  content: "!";
}

@media (max-width: 768px) {
  .datetime-range-demo {
    padding: 15px;
  }
  
  .header h1 {
    font-size: 28px;
  }
  
  .demo-section {
    padding: 20px;
  }
  
  .demo-block {
    padding: 20px;
  }
  
  .props-table {
    font-size: 14px;
  }
  
  .props-table th, .props-table td {
    padding: 10px 12px;
  }
  
  .copy-btn {
    top: 5px;
    right: 10px;
    padding: 4px 8px;
    font-size: 11px;
  }
}
</style>