<template>
  <div class="tinymce-editor-demo">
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
      <h1>TinyMCE 富文本编辑器</h1>
      <p class="description">基于 TinyMCE 官方编辑器的 Vue 封装组件<strong>（支持中文界面和丰富功能）</strong>，提供完整的富文本编辑体验</p>
    </div>

    <div class="demo-section" id="usage">
      <h2>使用说明</h2>
      <p class="section-description">
        使用 v-model 进行双向绑定，支持丰富的文本编辑功能，包括格式化、插入图片、表格、链接等。
        组件已配置中文界面和常用插件，开箱即用。
      </p>
      
      <div class="demo-block">
        <h3>基础用法</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <aa-tinymce-editor
              v-model="defaultValue"
              placeholder="请输入内容"
              @change="handleDefaultChange"
            ></aa-tinymce-editor>
          </div>
          <div class="value-display">
            <strong>HTML 内容预览：</strong> 
            <div class="html-preview" v-html="defaultValue || '暂无内容'"></div>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">使用默认配置，包含常用工具栏和中文界面，根元素不可编辑（editableRoot: false）</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code1')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code1"><code>&lt;aa-tinymce-editor
  v-model="content"
  placeholder="请输入内容"
  @change="handleChange"
&gt;&lt;/aa-tinymce-editor&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>自定义高度</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <aa-tinymce-editor
              v-model="heightValue"
              :height="300"
              placeholder="自定义高度编辑器"
              @change="handleHeightChange"
            ></aa-tinymce-editor>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">通过 height 属性设置编辑器高度，支持数字和字符串</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code2')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code2"><code>&lt;aa-tinymce-editor
  v-model="content"
  :height="300"
  placeholder="自定义高度编辑器"
  @change="handleChange"
&gt;&lt;/aa-tinymce-editor&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>隐藏菜单栏</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <aa-tinymce-editor
              v-model="menubarValue"
              :menubar="false"
              placeholder="隐藏菜单栏的简洁编辑器"
              @change="handleMenubarChange"
            ></aa-tinymce-editor>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">设置 menubar="false" 隐藏顶部菜单栏，提供更简洁的界面</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code3')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code3"><code>&lt;aa-tinymce-editor
  v-model="content"
  :menubar="false"
  placeholder="隐藏菜单栏的简洁编辑器"
  @change="handleChange"
&gt;&lt;/aa-tinymce-editor&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>自定义工具栏</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <aa-tinymce-editor
              v-model="toolbarValue"
              :toolbar="'undo redo | bold italic | alignleft aligncenter alignright | bullist numlist | link image'"
              placeholder="自定义工具栏配置"
              @change="handleToolbarChange"
            ></aa-tinymce-editor>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">通过 toolbar 属性自定义工具栏按钮和分组</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code4')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code4"><code>&lt;aa-tinymce-editor
  v-model="content"
  :toolbar="'undo redo | bold italic | alignleft aligncenter alignright | bullist numlist | link image'"
  placeholder="自定义工具栏配置"
  @change="handleChange"
&gt;&lt;/aa-tinymce-editor&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>自定义插件</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <aa-tinymce-editor
              v-model="pluginsValue"
              :plugins="['advlist', 'lists', 'link', 'image', 'charmap', 'preview', 'anchor']"
              placeholder="自定义插件配置"
              @change="handlePluginsChange"
            ></aa-tinymce-editor>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">通过 plugins 属性自定义启用的插件，支持数组或字符串格式</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code5')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code5"><code>&lt;aa-tinymce-editor
  v-model="content"
  :plugins="['advlist', 'lists', 'link', 'image', 'charmap', 'preview', 'anchor']"
  placeholder="自定义插件配置"
  @change="handleChange"
&gt;&lt;/aa-tinymce-editor&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>根元素不可编辑状态</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <aa-tinymce-editor
              v-model="editableRootValue"
              :editable-root="false"
              placeholder="根元素不可编辑的编辑器"
              @change="handleEditableRootChange"
            ></aa-tinymce-editor>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">设置 editable-root="false" 使 TinyMCE 根元素不可编辑。默认值为 true（</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code6')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code6"><code>&lt;aa-tinymce-editor
  v-model="content"
  :editable-root="true"
  placeholder="根元素可编辑的编辑器"
  @change="handleChange"
&gt;&lt;/aa-tinymce-editor&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>表单数据传递到后台</h3>
        <div class="demo-content">
          <p>将富文本内容通过表单提交到后台。</p>
          <el-form :model="submitForm" label-width="120px" class="demo-form">
            <el-form-item label="文章标题">
              <el-input v-model="submitForm.title" placeholder="请输入文章标题"></el-input>
            </el-form-item>
            <el-form-item label="文章内容">
              <aa-tinymce-editor
                v-model="submitForm.content"
                :height="400"
                placeholder="请输入文章内容"
                @change="handleSubmitChange"
              ></aa-tinymce-editor>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitFormData">提交到后台</el-button>
            </el-form-item>
          </el-form>
          <div class="value-display">
            <strong>提交数据预览：</strong> 
            <span class="value-text">{{ JSON.stringify({ title: submitForm.title, content: submitForm.content ? '富文本内容（长度：' + submitForm.content.length + '字符）' : '空内容' }) }}</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">后台接收示例</div>
          <button class="copy-btn" @click="copyCode('code8')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code8"><code>// Article.java
@Data
@EqualsAndHashCode(callSuper = true)
public class Article extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    // 文章标题
    private String title;
    
    // 富文本内容（HTML格式）
    private String content;
}

// ArticleController.java
@RestController
@RequestMapping("/article")
public class ArticleController extends BaseController {
    
    @PostMapping("/save")
    public AjaxResult saveArticle(@RequestBody Article article) {
        // 处理富文本内容
        System.out.println("文章标题: " + article.getTitle());
        System.out.println("文章内容: " + article.getContent());
        
        // 业务处理...
        // 可以在这里进行XSS过滤、内容校验等
        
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
            <td>绑定值，编辑器的 HTML 内容</td>
            <td>String</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>height</code></td>
            <td>编辑器高度</td>
            <td>Number | String</td>
            <td>-</td>
            <td>500</td>
          </tr>
          <tr>
            <td><code>initOptions</code></td>
            <td>自定义初始化配置，会与默认配置深度合并</td>
            <td>Object</td>
            <td>-</td>
            <td>{}</td>
          </tr>
          <tr>
            <td><code>menubar</code></td>
            <td>是否显示菜单栏</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>true</td>
          </tr>
          <tr>
            <td><code>toolbar</code></td>
            <td>工具栏配置</td>
            <td>String | Array</td>
            <td>-</td>
            <td>'undo redo | styles | bold italic underline strikethrough | alignleft aligncenter alignright alignjustify | bullist numlist outdent indent | link image'</td>
          </tr>
          <tr>
            <td><code>plugins</code></td>
            <td>插件配置，支持数组或空格分隔的字符串</td>
            <td>String | Array</td>
            <td>-</td>
            <td>['advlist', 'anchor', 'autolink', 'charmap', 'code', 'fullscreen', 'help', 'image', 'insertdatetime', 'link', 'lists', 'media', 'preview', 'searchreplace', 'table', 'visualblocks', 'wordcount']</td>
          </tr>
          <tr>
            <td><code>editorId</code></td>
            <td>编辑器ID，默认自动生成</td>
            <td>String</td>
            <td>-</td>
            <td>自动生成</td>
          </tr>
          <tr>
            <td><code>licenseKey</code></td>
            <td>TinyMCE 许可证密钥</td>
            <td>String</td>
            <td>-</td>
            <td>'gpl'</td>
          </tr>
          <tr>
            <td><code>language</code></td>
            <td>编辑器语言</td>
            <td>String</td>
            <td>-</td>
            <td>'zh_CN'</td>
          </tr>
          <tr>
            <td><code>skin</code></td>
            <td>编辑器皮肤</td>
            <td>String</td>
            <td>-</td>
            <td>'oxide'</td>
          </tr>
          <tr>
            <td><code>contentCss</code></td>
            <td>内容区域CSS</td>
            <td>String</td>
            <td>-</td>
            <td>'default'</td>
          </tr>
          <tr>
            <td><code>editableRoot</code></td>
            <td>设置 TinyMCE 根元素的可编辑状态。设置为 false 时根元素不可编辑（只读），但设置了 contenteditable="true" 的子元素仍然可编辑</td>
            <td>Boolean</td>
            <td>true / false</td>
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
            <td>新的 HTML 内容 (String)</td>
          </tr>
          <tr>
            <td><code>change</code></td>
            <td>当编辑器内容变化时触发</td>
            <td>编辑器内容 (String)</td>
          </tr>
          <tr>
            <td><code>init</code></td>
            <td>当编辑器初始化完成时触发</td>
            <td>编辑器实例 (Object)</td>
          </tr>
          <tr>
            <td><code>blur</code></td>
            <td>当编辑器失去焦点时触发</td>
            <td>编辑器实例 (Object)</td>
          </tr>
          <tr>
            <td><code>focus</code></td>
            <td>当编辑器获得焦点时触发</td>
            <td>编辑器实例 (Object)</td>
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
const defaultValue = ref('<h2>欢迎使用 TinyMCE 编辑器</h2><p>这是一个基础用法的示例。</p>')
const heightValue = ref('')
const menubarValue = ref('')
const toolbarValue = ref('')
const pluginsValue = ref('')
const editableRootValue = ref('<h2>欢迎使用 TinyMCE 编辑器</h2><p>这是一个不能编辑的示例。</p>')
const advancedValue = ref('')

const submitForm = ref({
  title: '',
  content: ''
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
    activeSection.value = sectionId;
  }
};

// ==================== 事件处理函数 ====================
const handleDefaultChange = (value: string) => {
  console.log('默认配置变化:', value)
}

const handleHeightChange = (value: string) => {
  console.log('高度配置变化:', value)
}

const handleMenubarChange = (value: string) => {
  console.log('菜单栏配置变化:', value)
}

const handleToolbarChange = (value: string) => {
  console.log('工具栏配置变化:', value)
}

const handlePluginsChange = (value: string) => {
  console.log('插件配置变化:', value)
}

const handleEditableRootChange = (value: string) => {
  console.log('根元素可编辑状态变化:', value)
}

const handleAdvancedChange = (value: string) => {
  console.log('高级配置变化:', value)
}

const handleSubmitChange = (value: string) => {
  console.log('提交表单变化:', value)
}

const handleEditorInit = (editor: any) => {
  console.log('编辑器初始化完成:', editor)
}

// ==================== 提交表单数据到后台 ====================
const submitFormData = () => {
  console.log('提交表单数据:', submitForm.value)
  ElMessage.success('表单数据已提交到后台（控制台查看）')
}

// ==================== 通用功能 ====================
const copyCode = async (id: string) => {
  const codeElement = document.getElementById(id);
  if (!codeElement) return;

  const codeText = codeElement.innerText;

  try {
    await navigator.clipboard.writeText(codeText);
    ElMessage.success('代码已复制到剪贴板');
  } catch (err) {
    console.error('复制失败:', err);

    // 降级方案
    const textArea = document.createElement('textarea');
    textArea.value = codeText;
    document.body.appendChild(textArea);
    textArea.select();

    try {
      document.execCommand('copy');
      ElMessage.success('代码已复制到剪贴板');
    } catch (e) {
      console.error('降级复制也失败:', e);
      ElMessage.error('复制失败，请手动复制代码');
    } finally {
      document.body.removeChild(textArea);
    }
  }
};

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
};

onMounted(() => {
  window.addEventListener('scroll', handleScroll);
});

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);
});
</script>

<style scoped>
.tinymce-editor-demo {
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

.html-preview {
  margin-top: 10px;
  padding: 15px;
  background: white;
  border: 1px solid #e1e4e8;
  border-radius: 6px;
  max-height: 200px;
  overflow-y: auto;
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

.copy-btn.copied {
  background: #48bb78;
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