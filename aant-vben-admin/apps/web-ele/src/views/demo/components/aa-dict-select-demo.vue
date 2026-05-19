<template>
  <div class="dict-select-demo">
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
      <h1>DictSelect 字典选择组件</h1>
      <p class="description">基于 Element Plus Select 二次封装，支持从字典数据获取选项<strong>（支持缓存和数据过滤）</strong>，支持单选/多选</p>
    </div>

    <div class="demo-section" id="usage">
      <h2>使用说明</h2>
      <p class="section-description">
        使用 v-model 进行双向绑定，通过 dictType 属性配置字典类型获取选项数据。支持单选和多选模式，返回字典值或字典值数组。
        支持自定义字段映射、数据过滤和禁用选项。
      </p>
      
      <div class="demo-block">
        <h3>默认配置用法</h3>
        <div class="demo-content">
          <div style="width: 300px;">
            <aa-dict-select
              v-model="defaultValue"
              dictType="sys_dept_type"
              placeholder="请选择类型"
              @change="handleDefaultChange"
            ></aa-dict-select>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ defaultValue || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">使用默认配置，dictType指向字典类型</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code1')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code1"><code>&lt;aa-dict-select
  v-model="defaultValue"
  dictType="sys_dept_type"
  placeholder="请选择类型"
  @change="handleDefaultChange"
&gt;&lt;/aa-dict-select&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>多选模式</h3>
        <div class="demo-content">
          <div style="width: 300px;">
            <aa-dict-select
              v-model="multiValue"
              dictType="sys_dept_type"
              :multiple="true"
              placeholder="请选择多个类型"
              @change="handleMultiChange"
			  multipleValueType=","
            ></aa-dict-select>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ multiValue.length > 0 ? multiValue : '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">设置 multiple="true" 开启多选模式，属性multipleValueType为返回类型，不填写值默认返回数组</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code2')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code2"><code>&lt;aa-dict-select
  v-model="multiValue"
  dictType="sys_dept_type"
  :multiple="true"
  placeholder="请选择多个类型"
  @change="handleMultiChange"
  multipleValueType=","
&gt;&lt;/aa-dict-select&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>显示字典值</h3>
        <div class="demo-content">
          <div style="width: 300px;">
            <aa-dict-select
              v-model="showValueValue"
              dictType="sys_dept_type"
              :show-value="true"
              placeholder="选择类型并显示值"
              @change="handleShowValueChange"
            ></aa-dict-select>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ showValueValue || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">设置 show-value="true" 同时显示字典标签和值</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code3')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code3"><code>&lt;aa-dict-select
  v-model="showValueValue"
  dictType="sys_dept_type"
  :show-value="true"
  placeholder="选择类型并显示值"
  @change="handleShowValueChange"
&gt;&lt;/aa-dict-select&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>数据包含过滤</h3>
        <div class="demo-content">
          <div style="width: 300px;">
            <aa-dict-select
              v-model="includeValue"
              dictType="sys_dept_type"
              include-label="公司|部门"
              placeholder="只显示包含的类型"
              @change="handleIncludeChange"
            ></aa-dict-select>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ includeValue || '未选择' }}</span>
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
          <pre id="code4"><code>&lt;aa-dict-select
  v-model="includeValue"
  dictType="sys_dept_type"
  include-label="公司|部门"
  placeholder="只显示包含的类型"
  @change="handleIncludeChange"
&gt;&lt;/aa-dict-select&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>数据排除过滤</h3>
        <div class="demo-content">
          <div style="width: 300px;">
            <aa-dict-select
              v-model="excludeValue"
              dictType="sys_dept_type"
              exclude-label="小组"
              placeholder="排除指定类型"
              @change="handleExcludeChange"
            ></aa-dict-select>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ excludeValue || '未选择' }}</span>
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
          <pre id="code5"><code>&lt;aa-dict-select
  v-model="excludeValue"
  dictType="sys_dept_type"
  exclude-label="类型3|类型4"
  placeholder="排除指定类型"
  @change="handleExcludeChange"
&gt;&lt;/aa-dict-select&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>禁用选项功能</h3>
        <div class="demo-content">
          <div style="width: 300px;">
            <aa-dict-select
              v-model="disableValue"
              dictType="sys_dept_type"
              :disable-fun="selectDisableFun"
              placeholder="部分选项被禁用"
              @change="handleDisableChange"
            ></aa-dict-select>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ disableValue || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">通过 disable-fun 属性自定义禁用条件函数</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code6')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code6"><code>&lt;aa-dict-select
  v-model="disableValue"
  dictType="sys_dept_type"
  :disable-fun="selectDisableFun"
  placeholder="部分选项被禁用"
  @change="handleDisableChange"
&gt;&lt;/aa-dict-select&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>自定义样式</h3>
        <div class="demo-content">
          <div style="width: 400px;">
            <aa-dict-select
              v-model="styleValue"
              dictType="sys_dept_type"
              :select-style="{ width: '200px', border: '2px solid #409EFF' }"
              placeholder="自定义样式"
              @change="handleStyleChange"
            ></aa-dict-select>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ styleValue || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">通过 select-style 属性自定义选择框样式</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code7')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code7"><code>&lt;aa-dict-select
  v-model="styleValue"
  dictType="sys_dept_type"
  :select-style="{ width: '200px', border: '2px solid #409EFF' }"
  placeholder="自定义样式"
  @change="handleStyleChange"
&gt;&lt;/aa-dict-select&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>禁用状态</h3>
        <div class="demo-content">
          <div style="width: 300px;">
            <aa-dict-select
              v-model="disabledValue"
              dictType="sys_dept_type"
              :disabled="true"
              placeholder="禁用状态"
            ></aa-dict-select>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">设置 disabled="true" 组件处于禁用状态</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code8')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code8"><code>&lt;aa-dict-select
  v-model="disabledValue"
  dictType="sys_dept_type"
  :disabled="true"
  placeholder="禁用状态"
&gt;&lt;/aa-dict-select&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>表单数据传递到后台</h3>
        <div class="demo-content">
          <p>将选中的字典数据通过表单提交到后台。</p>
          <el-form :model="submitForm" label-width="120px" class="demo-form">
            <el-form-item label="字典选择">
              <aa-dict-select
                v-model="submitForm.dictValues"
                dictType="sys_dept_type"
                :multiple="true"
                placeholder="请选择字典值"
                @change="handleSubmitChange"
              ></aa-dict-select>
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
          <button class="copy-btn" @click="copyCode('code9')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code9"><code>// DemoComponents.java
@Data
@EqualsAndHashCode(callSuper = true)
public class DemoComponents extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    // 接收字典值数组
    private List&lt;String&gt; dictValues;
    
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
        System.out.println("接收到的字典值: " + demoComponents.getDictValues());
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
            <td>绑定值，单选为字典值(String)，多选为字典值数组(Array)</td>
            <td>String | Array</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>placeholder</code></td>
            <td>占位文本</td>
            <td>String</td>
            <td>-</td>
            <td>'选择类型'</td>
          </tr>
		  <tr>
		    <td><code>multiple</code></td>
		    <td>是否多选</td>
		    <td>String</td>
		    <td>true / false</td>
		    <td>false</td>
		  </tr>
		  <tr>
		    <td><code>multipleValueType</code></td>
		    <td>返回值属性</td>
		    <td>Boolean</td>
		    <td>空字符串</td>
		    <td>返回值类型，当multiple等于true时生效，不设置值默认返回数组，设置为分隔符(如',')则返回分隔字符串</td>
		  </tr>
          <tr>
            <td><code>disabled</code></td>
            <td>是否禁用</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>readonly</code></td>
            <td>是否只读</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>showValue</code></td>
            <td>是否显示字典值</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>label</code></td>
            <td>标签字段名</td>
            <td>String</td>
            <td>-</td>
            <td>'dictLabel'</td>
          </tr>
          <tr>
            <td><code>valueMaxWidth</code></td>
            <td>字典值显示的最大宽度</td>
            <td>String</td>
            <td>-</td>
            <td>'300px'</td>
          </tr>
          <tr>
            <td><code>openCache</code></td>
            <td>是否开启缓存</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>true</td>
          </tr>
          <tr>
            <td><code>includeLabel</code></td>
            <td>包含的标签，多值用'|'分隔</td>
            <td>String</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>excludeLabel</code></td>
            <td>排除的标签，多值用'|'分隔</td>
            <td>String</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>disableFun</code></td>
            <td>禁用选项的函数</td>
            <td>Function</td>
            <td>-</td>
            <td>-</td>
          </tr>
          <tr>
            <td><code>size</code></td>
            <td>组件尺寸</td>
            <td>String</td>
            <td>large / default / small</td>
            <td>-</td>
          </tr>
          <tr>
            <td><code>selectStyle</code></td>
            <td>自定义选择框样式</td>
            <td>Object | String</td>
            <td>-</td>
            <td>{ width: '100%' }</td>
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
            <td><code>visible-change</code></td>
            <td>下拉框出现/隐藏时触发</td>
            <td>是否显示 (Boolean)</td>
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
const defaultValue = ref('')
const multiValue = ref([])
const showValueValue = ref('')
const includeValue = ref('')
const excludeValue = ref('')
const disableValue = ref('')
const styleValue = ref('')
const disabledValue = ref('')

const submitForm = ref({
  dictValues: [],
  otherField: ''
})

// 禁用选项函数示例
const selectDisableFun = (item) => {
  // 示例：禁用包含"禁用"字样的选项
  return item.dictLabel.includes('小组')
}

// ==================== 导航相关 ====================
const navVisible = ref(true);
const activeSection = ref('usage');

const navItems = [
  { id: 'usage', label: '使用说明' },
  { id: 'props', label: '属性说明' },
  { id: 'events', label: '事件说明' }
];

// 事件处理函数
const handleDefaultChange = (value: string) => {
  console.log('默认配置变化:', value)
}

const handleMultiChange = (value: string[]) => {
  console.log('多选模式变化:', value)
}

const handleShowValueChange = (value: string) => {
  console.log('显示值模式变化:', value)
}

const handleIncludeChange = (value: string) => {
  console.log('包含过滤变化:', value)
}

const handleExcludeChange = (value: string) => {
  console.log('排除过滤变化:', value)
}

const handleDisableChange = (value: string) => {
  console.log('禁用选项变化:', value)
}

const handleStyleChange = (value: string) => {
  console.log('样式变化:', value)
}

const handleSubmitChange = (value: string | string[]) => {
  console.log('提交表单变化:', value)
}

// 提交表单数据到后台
const submitFormData = () => {
  console.log('提交表单数据:', submitForm.value)
  ElMessage.success('表单数据已提交到后台（控制台查看）')
}

// ==================== 导航功能 ====================
const scrollToSection = (sectionId: string) => {
  const element = document.getElementById(sectionId);
  if (element) {
    const offsetTop = element.offsetTop - 20;
    window.scrollTo({
      top: offsetTop,
      behavior: 'smooth'
    });
    activeSection.value = sectionId;
  }
};

// 复制代码功能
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

// 监听滚动，更新当前活动章节
const handleScroll = () => {
  const sections = ['usage', 'props', 'events'];
  const scrollPosition = window.scrollY + 100;
  
  for (let i = sections.length - 1; i >= 0; i--) {
    const section = document.getElementById(sections[i]);
    if (section && section.offsetTop <= scrollPosition) {
      activeSection.value = sections[i];
      break;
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
.dict-select-demo {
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
</style>