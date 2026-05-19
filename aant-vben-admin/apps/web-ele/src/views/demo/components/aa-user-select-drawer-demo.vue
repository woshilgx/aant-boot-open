<template>
  <div class="user-select-drawer-demo">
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
      <h1>UserSelectDrawer 用户选择抽屉组件</h1>
      <p class="description">基于 Element Plus 和 VxeTable 二次封装，支持单选/多选用户，可自定义请求URL和显示字段</p>
    </div>

    <div class="demo-section" id="usage">
      <h2>使用说明</h2>
      <p class="section-description">
        使用 v-model 进行双向绑定，组件支持单选和多选模式，返回用户ID或用户ID数组。
        选中后通过handleRowChange获取选择行数据，可用于异步或者选择的数据填充其他属性，
        如需求希望选择用户后，把用户对应的电话自动填充表单中，一般做法是选中后，
        通过用户id再做一次获取用户对象的请求，来填充数据，这样显然多做了一次请求，
        并且增加了代码量，我们可以通过组件他的通过handleRowChange函数把需要数据带到表单中，完成填充
      </p>
      
      <div class="demo-block">
        <h3>单选用户</h3>
        <div class="demo-content" >
			<div style="width: 50%;">
				<aa-user-select-drawer
				  v-model="singleValue" 
				  placeholder="请选择用户"
				  :multiple="false"
				  check-label="nickName"
				  @row-change="handleRowChange"
				></aa-user-select-drawer>
			</div>

          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ singleValue || '未选择' }}</span>
          </div>
          <div class="value-display" v-if="singleUserData">
            <strong>选中用户数据：</strong> <span class="value-text">{{ JSON.stringify(singleUserData) }}</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code1')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code1"><code>&lt;aa-user-select-drawer 
  v-model="singleValue" 
  placeholder="请选择用户"
  :multiple="false"
  check-label="nickName"
  @row-change="handleRowChange"
&gt;&lt;/aa-user-select-drawer&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>多选用户</h3>
        <div class="demo-content">
			<div style="width: 50%;">
				  <aa-user-select-drawer 
					v-model="multiValue" 
					placeholder="请选择用户"
					:multiple="true"
					:max="3"
					check-label="nickName"
					@row-change="handleMultiRowChange"
				  ></aa-user-select-drawer>
		  </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ multiValue.length > 0 ? multiValue.join(', ') : '未选择' }}</span>
          </div>
          <div class="value-display" v-if="multiUserData.length > 0">
            <strong>选中用户数据：</strong> <span class="value-text">{{ JSON.stringify(multiUserData) }}</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code2')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code2"><code>&lt;aa-user-select-drawer 
  v-model="multiValue" 
  placeholder="请选择用户"
  :multiple="true"
  :max="3"
  check-label="nickName"
  @row-change="handleMultiRowChange"
&gt;&lt;/aa-user-select-drawer&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>不显示部门树</h3>
        <div class="demo-content">
			<div style="width: 50%;">
				  <aa-user-select-drawer 
					v-model="noDeptValue" 
					placeholder="请选择用户"
					:multiple="false"
					:show-dept="false"
					check-label="userName"
				  ></aa-user-select-drawer>
			</div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ noDeptValue || '未选择' }}</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code3')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code3"><code>&lt;aa-user-select-drawer 
  v-model="noDeptValue" 
  placeholder="请选择用户"
  :multiple="false"
  :show-dept="false"
  check-label="userName"
&gt;&lt;/aa-user-select-drawer&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>handleRowChange 使用示例</h3>
        <div class="demo-content">
          <p>通过 row-change 事件可以获取到完整的用户数据，用于填充表单的其他字段。</p>
          <div class="value-display">
            <strong>示例：</strong> 
            <span class="value-text">当选择用户后，可以自动填充电话号码到表单的其他字段</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">使用示例</div>
          <button class="copy-btn" @click="copyCode('code4')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code4"><code>&lt;template&gt;
  &lt;div&gt;
    &lt;aa-user-select-drawer 
      v-model="form.userId" 
      placeholder="选择用户"
      :multiple="false"
      check-label="nickName"
      @row-change="handleRowChange"
    /&gt;
    
    &lt;el-input 
      v-model="form.phone" 
      placeholder="自动填充的电话号码"
    /&gt;
  &lt;/div&gt;
&lt;/template&gt;

&lt;script setup lang="ts"&gt;
import { ref } from 'vue'

const form = ref({
  userId: '',
  phone: ''
})

const handleRowChange = (userData) => {
  console.log('选中的用户数据:', userData)
  if (userData && userData.phonenumber) {
    form.value.phone = userData.phonenumber
  }
}
&lt;/script&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>表单数据传递到后台</h3>
        <div class="demo-content">
          <p>将选中的用户数据通过表单提交到 DemoComponentsController 后台。</p>
          <el-form :model="submitForm" label-width="120px" class="demo-form">
            <el-form-item label="用户选择">
              <aa-user-select-drawer 
                v-model="submitForm.userIds" 
                placeholder="请选择用户"
                :multiple="true"
                :max="5"
                check-label="nickName"
                @row-change="handleSubmitRowChange"
              ></aa-user-select-drawer>
            </el-form-item>
            <el-form-item label="其他字段">
              <el-input v-model="submitForm.otherField" placeholder="其他表单字段"></el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitFormData">提交到后台</el-button>
            </el-form-item>
          </el-form>
          <div class="value-display">
            <strong>提交数据预览：</strong> 
            <span class="value-text">{{ JSON.stringify(submitForm) }}</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">后台接收示例</div>
          <button class="copy-btn" @click="copyCode('code5')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code5"><code>// DemoComponents.java
@Data
@EqualsAndHashCode(callSuper = true)
public class DemoComponents extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    // 接收用户ID数组
    private List&lt;String&gt; userIds;
    
    // 其他表单字段
    private String otherField;
}

// DemoComponentsController.java
@RestController
@RequestMapping("/demo/components")
public class DemoComponentsController extends BaseController {
    
    @PostMapping("/saveUserSelection")
    public AjaxResult saveUserSelection(@RequestBody DemoComponents demoComponents) {
        // 处理用户选择数据
        System.out.println("接收到的用户ID: " + demoComponents.getUserIds());
        System.out.println("其他字段: " + demoComponents.getOtherField());
        
        // 业务处理...
        
        return AjaxResult.success("保存成功");
    }
}</code></pre>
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
            <td>绑定值，单选为用户ID(String)，多选为用户ID数组(Array)</td>
            <td>String | Array</td>
            <td>-</td>
            <td>-</td>
          </tr>
          <tr>
            <td><code>placeholder</code></td>
            <td>占位文本</td>
            <td>String</td>
            <td>-</td>
            <td>'请选择用户'</td>
          </tr>
          <tr>
            <td><code>multiple</code></td>
            <td>是否多选</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>disabled</code></td>
            <td>是否禁用</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>url</code></td>
            <td>支持自定义请求URL满足特定业务场景的用户数据,当前默认请求支持数据权限，全部数据、本人所在部门及以下部门数据，本人所在部门数据，可通过后端角色配置数据权限可支持</td>
            <td>String</td>
            <td>-</td>
            <td>'/system/user/selectUsers'</td>
          </tr>
          <tr>
            <td><code>size</code></td>
            <td>组件大小</td>
            <td>String</td>
            <td>large / default / small</td>
            <td>default</td>
          </tr>
          <tr>
            <td><code>checkLabel</code></td>
            <td>显示在标签上的字段名</td>
            <td>String</td>
            <td>nickName / userName / phonenumber</td>
            <td>'nickName'</td>
          </tr>
          <tr>
            <td><code>max</code></td>
            <td>多选时最大选择数量，0表示不限制</td>
            <td>Number</td>
            <td>-</td>
            <td>0</td>
          </tr>
          <tr>
            <td><code>showDept</code></td>
            <td>是否显示部门树</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>true</td>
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
            <td>新的值 (String | Array)</td>
          </tr>
          <tr>
            <td><code>change</code></td>
            <td>当用户确认选定的值时触发</td>
            <td>组件绑定值 (String | Array)</td>
          </tr>
          <tr>
            <td><code>row-change</code></td>
            <td>当选中行变化时触发，返回选中的用户数据</td>
            <td>单选：用户对象 (Object)<br>多选：用户对象数组 (Array)</td>
          </tr>
          <tr>
            <td><code>max-exceed</code></td>
            <td>当多选超过最大数量时触发</td>
            <td>当前选择数量 (Number), 最大允许数量 (Number)</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { CopyDocument, Menu, Close } from '@element-plus/icons-vue'

// 示例数据
const singleValue = ref('')
const singleUserData = ref(null)

const multiValue = ref([])
const multiUserData = ref([])

const noDeptValue = ref('')

const submitForm = ref({
  userIds: [],
  otherField: ''
})

// ==================== 导航相关 ====================
const navVisible = ref(true)
const activeSection = ref('usage')

const navItems = [
  { id: 'usage', label: '使用说明' },
  { id: 'props', label: '属性说明' },
  { id: 'events', label: '事件说明' }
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

// ==================== 事件处理函数 ====================
// 单选用户数据变化
const handleRowChange = (userData) => {
  console.log('单选用户数据变化:', userData)
  singleUserData.value = userData
}

// 多选用户数据变化
const handleMultiRowChange = (userData) => {
  console.log('多选用户数据变化:', userData)
  multiUserData.value = userData
}

// 提交表单数据变化
const handleSubmitRowChange = (userData) => {
  console.log('提交表单用户数据变化:', userData)
}

// 提交表单数据到后台
const submitFormData = () => {
  console.log('提交表单数据:', submitForm.value)
  // 这里实际应该调用API提交数据到后台
  // 例如：axios.post('/demo/components/saveUserSelection', submitForm.value)
  ElMessage.success('表单数据已提交到后台（控制台查看）')
}

// ==================== 复制代码功能 ====================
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

// ==================== 滚动监听，更新当前活动章节 ====================
const handleScroll = () => {
  const sections = ['usage', 'props', 'events']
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
.user-select-drawer-demo {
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

/* .demo-section:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 25px rgba(0, 0, 0, 0.08);
} */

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

.demo-form {
  margin-top: 20px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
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
</style>