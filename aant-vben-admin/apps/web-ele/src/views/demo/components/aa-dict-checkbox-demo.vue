<template>
  <div class="dict-checkbox-demo">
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
      <h1>DictCheckbox 字典多选组件</h1>
      <p class="description">基于 Element Plus Checkbox 二次封装，支持从字典数据获取选项<strong>（支持缓存和数据过滤）</strong>，支持多选返回数组或分隔字符串</p>
      
      <div style="margin-top: 20px; display: flex; gap: 15px; justify-content: center; flex-wrap: wrap;">
        <div style="background: rgba(255,255,255,0.15); padding: 15px; border-radius: 8px; flex: 1; min-width: 250px; max-width: 350px;">
          <h3 style="color: #fff; margin-top: 0; font-size: 18px;">✅ 字典数据驱动</h3>
          <p style="color: rgba(255,255,255,0.9); font-size: 14px; line-height: 1.6;">
            从系统字典管理获取选项数据，支持缓存提升性能
          </p>
        </div>
        <div style="background: rgba(255,255,255,0.15); padding: 15px; border-radius: 8px; flex: 1; min-width: 250px; max-width: 350px;">
          <h3 style="color: #fff; margin-top: 0; font-size: 18px;">🔧 灵活数据格式</h3>
          <p style="color: rgba(255,255,255,0.9); font-size: 14px; line-height: 1.6;">
            支持返回数组、逗号分隔字符串或其他自定义分隔符格式
          </p>
        </div>
        <div style="background: rgba(255,255,255,0.15); padding: 15px; border-radius: 8px; flex: 1; min-width: 250px; max-width: 350px;">
          <h3 style="color: #fff; margin-top: 0; font-size: 18px;">🎯 智能数据过滤</h3>
          <p style="color: rgba(255,255,255,0.9); font-size: 14px; line-height: 1.6;">
            支持包含过滤、排除过滤和自定义禁用条件
          </p>
        </div>
      </div>
    </div>

    <div class="demo-section" id="usage">
      <h2>使用说明</h2>
      <p class="section-description">
        使用 v-model 进行双向绑定，通过 dictType 属性配置字典类型获取选项数据。支持多选模式，返回字典值数组或分隔字符串。
        支持自定义字段映射、数据过滤和禁用选项。
      </p>
      
      <div class="demo-block">
        <h3>默认配置用法</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <aa-dict-checkbox
              v-model="defaultValue"
              dictType="sys_dept_type"
              @change="handleDefaultChange"
            ></aa-dict-checkbox>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ defaultValue.length > 0 ? defaultValue : '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">使用默认配置，dictType指向字典类型，默认返回数组</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code1')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code1"><code>&lt;aa-dict-checkbox
  v-model="defaultValue"
  dictType="sys_dept_type"
  @change="handleDefaultChange"
&gt;&lt;/aa-dict-checkbox&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>返回逗号分隔字符串</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <aa-dict-checkbox
              v-model="commaValue"
              dictType="sys_dept_type"
              multipleValueType=","
              @change="handleCommaChange"
            ></aa-dict-checkbox>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ commaValue || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">设置 multipleValueType="," 返回逗号分隔的字符串</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code2')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code2"><code>&lt;aa-dict-checkbox
  v-model="commaValue"
  dictType="sys_dept_type"
  multipleValueType=","
  @change="handleCommaChange"
&gt;&lt;/aa-dict-checkbox&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>返回其他分隔符字符串</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <aa-dict-checkbox
              v-model="pipeValue"
              dictType="sys_dept_type"
              multipleValueType="|"
              @change="handlePipeChange"
            ></aa-dict-checkbox>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ pipeValue || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">设置 multipleValueType="|" 返回竖线分隔的字符串</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code3')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code3"><code>&lt;aa-dict-checkbox
  v-model="pipeValue"
  dictType="sys_dept_type"
  multipleValueType="|"
  @change="handlePipeChange"
&gt;&lt;/aa-dict-checkbox&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>数据包含过滤</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <aa-dict-checkbox
              v-model="includeValue"
              dictType="sys_dept_type"
              include-label="公司|部门"
              @change="handleIncludeChange"
            ></aa-dict-checkbox>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ includeValue.length > 0 ? includeValue : '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">通过 include-label 属性过滤只显示指定标签的选项</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code4')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code4"><code>&lt;aa-dict-checkbox
  v-model="includeValue"
  dictType="sys_dept_type"
  include-label="公司|部门"
  @change="handleIncludeChange"
&gt;&lt;/aa-dict-checkbox&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>数据排除过滤</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <aa-dict-checkbox
              v-model="excludeValue"
              dictType="sys_dept_type"
              exclude-label="小组"
              @change="handleExcludeChange"
            ></aa-dict-checkbox>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ excludeValue.length > 0 ? excludeValue : '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">通过 exclude-label 属性排除指定标签的选项</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code5')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code5"><code>&lt;aa-dict-checkbox
  v-model="excludeValue"
  dictType="sys_dept_type"
  exclude-label="小组"
  @change="handleExcludeChange"
&gt;&lt;/aa-dict-checkbox&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>禁用选项功能</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <aa-dict-checkbox
              v-model="disableValue"
              dictType="sys_dept_type"
              :itemDisabledFun="checkboxDisableFun"
              @change="handleDisableChange"
            ></aa-dict-checkbox>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ disableValue.length > 0 ? disableValue : '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">通过 itemDisabledFun 属性自定义禁用条件函数</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code6')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code6"><code>&lt;aa-dict-checkbox
  v-model="disableValue"
  dictType="sys_dept_type"
  :itemDisabledFun="checkboxDisableFun"
  @change="handleDisableChange"
&gt;&lt;/aa-dict-checkbox&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>禁用状态</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <aa-dict-checkbox
              v-model="disabledValue"
              dictType="sys_dept_type"
              :disabled="true"
            ></aa-dict-checkbox>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">设置 disabled="true" 组件处于禁用状态</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code7')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code7"><code>&lt;aa-dict-checkbox
  v-model="disabledValue"
  dictType="sys_dept_type"
  :disabled="true"
&gt;&lt;/aa-dict-checkbox&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>表单数据传递到后台</h3>
        <div class="demo-content">
          <p>将选中的字典数据通过表单提交到后台。</p>
          <el-form :model="submitForm" label-width="120px" class="demo-form">
            <el-form-item label="字典多选">
              <aa-dict-checkbox
                v-model="submitForm.dictValues"
                dictType="sys_dept_type"
                multipleValueType=","
                @change="handleSubmitChange"
              ></aa-dict-checkbox>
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
          <button class="copy-btn" @click="copyCode('code8')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code8"><code>// DemoComponents.java
@Data
@EqualsAndHashCode(callSuper = true)
public class DemoComponents extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    // 接收字典值字符串（逗号分隔）
    private String dictValues;
    
    // 其他表单字段
    private String otherField;
}

// DemoComponentsController.java
@RestController
@RequestMapping("/demo/components")
public class DemoComponentsController extends BaseController {
    
    @PostMapping("/saveDictSelection")
    public AjaxResult saveDictSelection(@RequestBody DemoComponents demoComponents) {
        // 处理字典选择数据
        String[] dictValueArray = demoComponents.getDictValues().split(",");
        System.out.println("接收到的字典值: " + Arrays.toString(dictValueArray));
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
            <td><code>dictType</code></td>
            <td>字典类型，对应系统管理-字典管理中的字典类型</td>
            <td>String</td>
            <td>-</td>
            <td>-</td>
          </tr>
          <tr>
            <td><code>modelValue</code></td>
            <td>绑定值，支持数组或分隔字符串</td>
            <td>String | Array</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>openCache</code></td>
            <td>是否开启缓存</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>true</td>
          </tr>
          <tr>
            <td><code>multipleValueType</code></td>
            <td>默认返回数组，设置为分隔符(如',')则返回分隔字符串</td>
            <td>String</td>
            <td>-</td>
            <td>','</td>
          </tr>
          <tr>
            <td><code>disabled</code></td>
            <td>是否禁用整个组件</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>includeLabel</code></td>
            <td>包含的标签，多值用'|'分隔，与excludeLabel不能共用</td>
            <td>String</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>excludeLabel</code></td>
            <td>排除的标签，多值用'|'分隔，与includeLabel不能共用</td>
            <td>String</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>filter</code></td>
            <td>选项的过滤器，可以是函数、字符串或数组</td>
            <td>Function | String | Array</td>
            <td>-</td>
            <td>-</td>
          </tr>
          <tr>
            <td><code>itemDisabledFun</code></td>
            <td>选项是否不可选的函数</td>
            <td>Function</td>
            <td>-</td>
            <td>-</td>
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
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { CopyDocument, Menu, Close } from '@element-plus/icons-vue'

// ==================== 示例数据 ====================
const defaultValue = ref('001,002')
const commaValue = ref('')
const pipeValue = ref('')
const includeValue = ref([])
const excludeValue = ref([])
const disableValue = ref([])
const disabledValue = ref([])

const submitForm = ref({
  dictValues: '',
  otherField: ''
})

// ==================== 导航相关 ====================
const navVisible = ref(true);
const activeSection = ref('usage');

const navItems = [
  { id: 'usage', label: '使用说明' },
  { id: 'props', label: '属性说明' },
  { id: 'events', label: '事件说明' }
];

const scrollToSection = (sectionId: string) => {
  const element = document.getElementById(sectionId);
  if (element) {
    const offsetTop = element.offsetTop - 20;
    window.scrollTo({
      top: offsetTop,
      behavior: 'smooth'
    });
  }
};

// ==================== 禁用选项函数示例 ====================
const checkboxDisableFun = (item: any) => {
  // 示例：禁用包含"小组"字样的选项
  return item.dictLabel.includes('小组')
}

// ==================== 事件处理函数 ====================
const handleDefaultChange = (value: any) => {
  console.log('默认配置变化:', value)
}

const handleCommaChange = (value: string) => {
  console.log('逗号分隔变化:', value)
}

const handlePipeChange = (value: string) => {
  console.log('竖线分隔变化:', value)
}

const handleIncludeChange = (value: any[]) => {
  console.log('包含过滤变化:', value)
}

const handleExcludeChange = (value: any[]) => {
  console.log('排除过滤变化:', value)
}

const handleDisableChange = (value: any[]) => {
  console.log('禁用选项变化:', value)
}

const handleSubmitChange = (value: string) => {
  console.log('提交表单变化:', value)
}

// ==================== 提交表单数据到后台 ====================
const submitFormData = () => {
  console.log('提交表单数据:', submitForm.value)
  ElMessage.success('表单数据已提交到后台（控制台查看）')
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
.dict-checkbox-demo {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', Arial,
    sans-serif;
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

.demo-section h2 {
  margin-top: 0;
  color: #2c3e50;
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 2px solid #e1e4e8;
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
  margin-top: 15px;
  padding: 12px;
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

.props-table th,
.props-table td {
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