<template>
  <div class="qr-code-demo">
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
      <h1>QrCode 二维码组件</h1>
      <p class="description">基于 <strong>qrcode.vue</strong> 封装的二维码生成组件，支持<strong>自定义颜色、渐变色、Logo、SVG 渲染</strong>，用于分享链接、支付码、活动签到等场景</p>
    </div>

    <div class="demo-section" id="usage">
      <h2>使用说明</h2>
      <p class="section-description">
        通过 <code>text</code> 属性设置二维码内容（URL、文本等），<code>size</code> 控制尺寸。
        支持 13 个可配置属性，覆盖颜色、渐变、Logo、容错级别、渲染方式等。
      </p>

      <div class="demo-block">
        <h3>1. 基础用法</h3>
        <div class="demo-content">
          <div class="demo-row">
            <div class="qr-item">
              <aa-qr-code text="https://example.com" />
              <div class="qr-label">默认 size=120</div>
            </div>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">只传 text 属性即可生成二维码，默认尺寸 120px，canvas 渲染，M 级容错</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code1')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code1"><code>&lt;aa-qr-code text="https://example.com" /&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>2. 自定义大小</h3>
        <div class="demo-content">
          <div class="demo-row">
            <div class="qr-item">
              <aa-qr-code text="https://example.com" :size="80" />
              <div class="qr-label">80px</div>
            </div>
            <div class="qr-item">
              <aa-qr-code text="https://example.com" :size="120" />
              <div class="qr-label">120px（默认）</div>
            </div>
            <div class="qr-item">
              <aa-qr-code text="https://example.com" :size="180" />
              <div class="qr-label">180px</div>
            </div>
            <div class="qr-item">
              <aa-qr-code text="https://example.com" :size="240" />
              <div class="qr-label">240px</div>
            </div>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">通过 :size 属性控制二维码像素尺寸，根据实际展示场景选择合适大小</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code2')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code2"><code>&lt;aa-qr-code text="https://example.com" :size="80" /&gt;
&lt;aa-qr-code text="https://example.com" :size="120" /&gt;
&lt;aa-qr-code text="https://example.com" :size="180" /&gt;
&lt;aa-qr-code text="https://example.com" :size="240" /&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>3. 自定义颜色</h3>
        <div class="demo-content">
          <div class="demo-row">
            <div class="qr-item">
              <aa-qr-code text="https://example.com" :size="140" foreground="#000000" background="#ffffff" />
              <div class="qr-label">黑白（默认）</div>
            </div>
            <div class="qr-item">
              <aa-qr-code text="https://example.com" :size="140" foreground="#1a56db" background="#e8f0fe" />
              <div class="qr-label">蓝色系</div>
            </div>
            <div class="qr-item">
              <aa-qr-code text="https://example.com" :size="140" foreground="#b45309" background="#fef3c7" />
              <div class="qr-label">橙色系</div>
            </div>
            <div class="qr-item">
              <aa-qr-code text="https://example.com" :size="140" foreground="#15803d" background="#dcfce7" />
              <div class="qr-label">绿色系</div>
            </div>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">foreground 控制二维码颜色，background 控制背景色。注意保持足够对比度以确保可扫描</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code3')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code3"><code>&lt;!-- 黑白（默认） --&gt;
&lt;aa-qr-code text="https://example.com" :size="140" foreground="#000000" background="#ffffff" /&gt;

&lt;!-- 蓝色系 --&gt;
&lt;aa-qr-code text="https://example.com" :size="140" foreground="#1a56db" background="#e8f0fe" /&gt;

&lt;!-- 橙色系 --&gt;
&lt;aa-qr-code text="https://example.com" :size="140" foreground="#b45309" background="#fef3c7" /&gt;

&lt;!-- 绿色系 --&gt;
&lt;aa-qr-code text="https://example.com" :size="140" foreground="#15803d" background="#dcfce7" /&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>4. 渐变色二维码</h3>
        <div class="demo-content">
          <div class="demo-row">
            <div class="qr-item">
              <aa-qr-code
                text="https://example.com"
                :size="140"
                :gradient="true"
                gradientType="linear"
                gradientStartColor="#667eea"
                gradientEndColor="#764ba2"
              />
              <div class="qr-label">线性渐变（紫）</div>
            </div>
            <div class="qr-item">
              <aa-qr-code
                text="https://example.com"
                :size="140"
                :gradient="true"
                gradientType="linear"
                gradientStartColor="#f093fb"
                gradientEndColor="#f5576c"
              />
              <div class="qr-label">线性渐变（粉）</div>
            </div>
            <div class="qr-item">
              <aa-qr-code
                text="https://example.com"
                :size="140"
                :gradient="true"
                gradientType="radial"
                gradientStartColor="#4facfe"
                gradientEndColor="#00f2fe"
              />
              <div class="qr-label">径向渐变（蓝）</div>
            </div>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">设置 :gradient="true" 启用渐变色，gradientType 选择 linear（线性）或 radial（径向），通过 gradientStartColor 和 gradientEndColor 配置渐变颜色</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code4')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code4"><code>&lt;!-- 线性渐变 --&gt;
&lt;aa-qr-code
  text="https://example.com"
  :size="140"
  :gradient="true"
  gradientType="linear"
  gradientStartColor="#667eea"
  gradientEndColor="#764ba2"
/&gt;

&lt;!-- 径向渐变 --&gt;
&lt;aa-qr-code
  text="https://example.com"
  :size="140"
  :gradient="true"
  gradientType="radial"
  gradientStartColor="#4facfe"
  gradientEndColor="#00f2fe"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>5. 容错级别</h3>
        <div class="demo-content">
          <div class="demo-row">
            <div class="qr-item">
              <aa-qr-code text="https://example.com" :size="140" level="L" />
              <div class="qr-label">L - 低（7%）</div>
            </div>
            <div class="qr-item">
              <aa-qr-code text="https://example.com" :size="140" level="M" />
              <div class="qr-label">M - 中（15%）</div>
            </div>
            <div class="qr-item">
              <aa-qr-code text="https://example.com" :size="140" level="Q" />
              <div class="qr-label">Q - 较高（25%）</div>
            </div>
            <div class="qr-item">
              <aa-qr-code text="https://example.com" :size="140" level="H" />
              <div class="qr-label">H - 高（30%）</div>
            </div>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">容错级别越高，二维码允许被遮挡的比例越大，但密度也越高。L 级最简单，H 级适合叠加 Logo。默认 M 级</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code5')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code5"><code>&lt;aa-qr-code text="https://example.com" :size="140" level="L" /&gt;
&lt;aa-qr-code text="https://example.com" :size="140" level="M" /&gt;
&lt;aa-qr-code text="https://example.com" :size="140" level="Q" /&gt;
&lt;aa-qr-code text="https://example.com" :size="140" level="H" /&gt;

&lt;!--
  L = Low（7% 容错）
  M = Medium（15% 容错）-- 默认
  Q = Quartile（25% 容错）
  H = High（30% 容错）-- 带 Logo 时建议使用
--&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>6. SVG 渲染模式</h3>
        <div class="demo-content">
          <div class="demo-row">
            <div class="qr-item">
              <aa-qr-code text="https://example.com" :size="140" render-as="canvas" />
              <div class="qr-label">Canvas 渲染（默认）</div>
            </div>
            <div class="qr-item">
              <aa-qr-code text="https://example.com" :size="140" render-as="svg" />
              <div class="qr-label">SVG 渲染</div>
            </div>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">默认使用 canvas 渲染。设置 render-as="svg" 使用 SVG 渲染，SVG 矢量图无限放大不失真，且支持 SSR 服务端渲染</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code6')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code6"><code>&lt;!-- Canvas 渲染（默认，性能好） --&gt;
&lt;aa-qr-code text="https://example.com" :size="140" render-as="canvas" /&gt;

&lt;!-- SVG 渲染（矢量不失真，支持 SSR） --&gt;
&lt;aa-qr-code text="https://example.com" :size="140" render-as="svg" /&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>7. 带 Logo</h3>
        <div class="demo-content">
          <div class="demo-row">
            <div class="qr-item">
              <aa-qr-code
                text="https://example.com"
                :size="160"
                level="H"
                logo-src="https://github.com/scopewu.png"
                :logo-size="36"
              />
              <div class="qr-label">带 Logo（H 级容错）</div>
            </div>
            <div class="qr-item">
              <aa-qr-code
                text="https://example.com"
                :size="160"
                level="H"
                logo-src="https://github.com/scopewu.png"
                :logo-size="36"
                :logo-radius="8"
              />
              <div class="qr-label">带圆角 Logo</div>
            </div>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">通过 logoSrc 设置中心 Logo 图片地址，logoSize 设置尺寸。使用 Logo 时务必将 level 设为 "H"（高容错），确保被遮挡部分不影响扫描</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code7')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code7"><code>&lt;!-- 带 Logo（必须使用 H 级容错） --&gt;
&lt;aa-qr-code
  text="https://example.com"
  :size="160"
  level="H"
  logo-src="/logo.png"
  :logo-size="36"
/&gt;

&lt;!-- 带圆角 Logo --&gt;
&lt;aa-qr-code
  text="https://example.com"
  :size="160"
  level="H"
  logo-src="/logo.png"
  :logo-size="36"
  :logo-radius="8"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>8. 动态生成（实时预览）</h3>
        <div class="demo-content">
          <div class="demo-row" style="align-items: flex-start;">
            <div style="flex: 1; max-width: 400px;">
              <el-form label-width="90px" label-position="top">
                <el-form-item label="二维码内容">
                  <el-input
                    v-model="dynamicText"
                    placeholder="输入 URL 或文本"
                    clearable
                  />
                </el-form-item>
                <el-form-item label="尺寸">
                  <el-slider v-model="dynamicSize" :min="60" :max="300" :step="10" show-input />
                </el-form-item>
                <el-form-item label="前景色">
                  <el-color-picker v-model="dynamicForeground" />
                </el-form-item>
                <el-form-item label="背景色">
                  <el-color-picker v-model="dynamicBackground" />
                </el-form-item>
                <el-form-item label="容错级别">
                  <el-radio-group v-model="dynamicLevel">
                    <el-radio value="L">L</el-radio>
                    <el-radio value="M">M</el-radio>
                    <el-radio value="Q">Q</el-radio>
                    <el-radio value="H">H</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item label="渲染方式">
                  <el-radio-group v-model="dynamicRenderAs">
                    <el-radio value="canvas">Canvas</el-radio>
                    <el-radio value="svg">SVG</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-form>
            </div>
            <div style="margin-left: 40px; text-align: center;">
              <aa-qr-code
                :text="dynamicText"
                :size="dynamicSize"
                :level="dynamicLevel"
                :render-as="dynamicRenderAs"
                :foreground="dynamicForeground"
                :background="dynamicBackground"
              />
              <div class="qr-label" style="margin-top: 12px;">实时预览</div>
            </div>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">text 属性支持动态绑定，内容变化时二维码实时更新。适用于分享链接、支付码等动态生成场景</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code8')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code8"><code>&lt;template&gt;
  &lt;el-input v-model="url" placeholder="输入URL" /&gt;

  &lt;aa-qr-code
    :text="url"
    :size="180"
    level="M"
    foreground="#000000"
    background="#ffffff"
  /&gt;
&lt;/template&gt;

&lt;script setup lang="ts"&gt;
import { ref } from 'vue'

const url = ref('https://example.com')
&lt;/script&gt;</code></pre>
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
            <td><code>text</code></td>
            <td>二维码内容（URL、文本等）</td>
            <td>String</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>size</code></td>
            <td>二维码尺寸（像素）</td>
            <td>Number</td>
            <td>-</td>
            <td>120</td>
          </tr>
          <tr>
            <td><code>level</code></td>
            <td>容错级别</td>
            <td>String</td>
            <td>L / M / Q / H</td>
            <td>'M'</td>
          </tr>
          <tr>
            <td><code>renderAs</code></td>
            <td>渲染方式。svg 支持矢量不失真和 SSR</td>
            <td>String</td>
            <td>'canvas' / 'svg'</td>
            <td>'canvas'</td>
          </tr>
          <tr>
            <td><code>background</code></td>
            <td>背景色</td>
            <td>String</td>
            <td>-</td>
            <td>'#ffffff'</td>
          </tr>
          <tr>
            <td><code>foreground</code></td>
            <td>前景色（二维码图案颜色）</td>
            <td>String</td>
            <td>-</td>
            <td>'#000000'</td>
          </tr>
          <tr>
            <td><code>margin</code></td>
            <td>外边距（quiet zone 宽度）</td>
            <td>Number</td>
            <td>-</td>
            <td>0</td>
          </tr>
          <tr>
            <td><code>gradient</code></td>
            <td>是否启用渐变色</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>gradientType</code></td>
            <td>渐变类型</td>
            <td>String</td>
            <td>'linear' / 'radial'</td>
            <td>'linear'</td>
          </tr>
          <tr>
            <td><code>gradientStartColor</code></td>
            <td>渐变起始颜色</td>
            <td>String</td>
            <td>-</td>
            <td>'#000000'</td>
          </tr>
          <tr>
            <td><code>gradientEndColor</code></td>
            <td>渐变结束颜色</td>
            <td>String</td>
            <td>-</td>
            <td>'#38bdf8'</td>
          </tr>
          <tr>
            <td><code>logoSrc</code></td>
            <td>中心 Logo 图片地址</td>
            <td>String</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>logoSize</code></td>
            <td>Logo 尺寸（像素）。默认为 size 的 20%</td>
            <td>Number</td>
            <td>-</td>
            <td>0</td>
          </tr>
          <tr>
            <td><code>logoRadius</code></td>
            <td>Logo 圆角</td>
            <td>Number</td>
            <td>-</td>
            <td>0</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="demo-section" id="notes">
      <h2>注意事项</h2>
      <div class="note-list">
        <div class="note-item">
          <strong>1. 容错级别选择：</strong>
          <span>普通场景用 M 级（默认）即可。需要叠加 Logo 时务必使用 H 级，否则 Logo 遮挡区域可能导致无法扫描</span>
        </div>
        <div class="note-item">
          <strong>2. 颜色对比度：</strong>
          <span>自定义颜色时务必保持前景色和背景色有足够对比度。推荐使用浅色背景 + 深色前景，避免使用浅色前景导致扫描失败</span>
        </div>
        <div class="note-item">
          <strong>3. Logo 大小：</strong>
          <span>Logo 尺寸建议不超过二维码总尺寸的 30%，过大的 Logo 会遮挡过多二维码区域影响扫描。使用 logoSize=0 时默认取 size 的 20%</span>
        </div>
        <div class="note-item">
          <strong>4. Canvas vs SVG：</strong>
          <span>Canvas 渲染性能更好（默认）。SVG 渲染矢量图无限放大不失真，且支持 SSR 服务端渲染。常规场景推荐 Canvas</span>
        </div>
        <div class="note-item">
          <strong>5. 二维码内容：</strong>
          <span>text 内容越长，二维码密度越高，越难扫描。建议 URL 使用短链接，中文内容会增大密度</span>
        </div>
        <div class="note-item">
          <strong>6. 外边距 margin：</strong>
          <span>部分扫码器需要二维码周围有留白区域才能识别。如果发现扫码困难，可尝试设置 :margin="2" 增加留白</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { CopyDocument, Menu, Close } from '@element-plus/icons-vue'

// ==================== 动态生成示例 ====================
const dynamicText = ref('https://example.com')
const dynamicSize = ref(180)
const dynamicForeground = ref('#000000')
const dynamicBackground = ref('#ffffff')
const dynamicLevel = ref('M')
const dynamicRenderAs = ref('canvas')

// ==================== 导航相关 ====================
const navVisible = ref(true)
const activeSection = ref('usage')

const navItems = [
  { id: 'usage', label: '使用说明' },
  { id: 'props', label: '属性说明' },
  { id: 'notes', label: '注意事项' }
]

const scrollToSection = (sectionId: string) => {
  const element = document.getElementById(sectionId)
  if (element) {
    const offsetTop = element.offsetTop - 20
    window.scrollTo({
      top: offsetTop,
      behavior: 'smooth'
    })
    activeSection.value = sectionId
  }
}

// 复制代码
const copyCode = async (id: string) => {
  const codeElement = document.getElementById(id)
  if (!codeElement) return

  const codeText = codeElement.innerText

  try {
    await navigator.clipboard.writeText(codeText)
    ElMessage.success('代码已复制到剪贴板')
  } catch (err) {
    console.error('复制失败:', err)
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

// 监听滚动
const handleScroll = () => {
  const sections = ['usage', 'props', 'notes']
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
.qr-code-demo {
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

.demo-row {
  display: flex;
  align-items: center;
  gap: 30px;
  flex-wrap: wrap;
}

.qr-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.qr-label {
  font-size: 13px;
  color: #909399;
  text-align: center;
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

/* 注意事项样式 */
.note-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.note-item {
  padding: 15px 20px;
  background: #fff8e1;
  border-left: 4px solid #ff9800;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.7;
}

.note-item strong {
  color: #e65100;
  margin-right: 8px;
}

.note-item code {
  background: #fff3e0;
  padding: 2px 6px;
  border-radius: 4px;
  color: #d84315;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 13px;
}
</style>
