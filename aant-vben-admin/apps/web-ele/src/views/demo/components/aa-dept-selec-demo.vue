<template>
  <div class="dept-select-demo">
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
      <h1>DeptSelect 部门选择器</h1>
      <p class="description">基于 Element Plus TreeSelect 组件二次封装，提供部门树形选择功能，支持单选、多选、懒加载等多种模式</p>
      
      <div style="margin-top: 20px; display: flex; gap: 15px; justify-content: center; flex-wrap: wrap;">
        <div style="background: rgba(255,255,255,0.15); padding: 15px; border-radius: 8px; flex: 1; min-width: 250px; max-width: 350px;">
          <h3 style="color: #fff; margin-top: 0; font-size: 18px;">🏢 部门单选</h3>
          <p style="color: rgba(255,255,255,0.9); font-size: 14px; line-height: 1.6;">
            适用于选择单个部门场景，如员工所属部门、项目负责部门等
          </p>
        </div>
        <div style="background: rgba(255,255,255,0.15); padding: 15px; border-radius: 8px; flex: 1; min-width: 250px; max-width: 350px;">
          <h3 style="color: #fff; margin-top: 0; font-size: 18px;">🏢 部门多选</h3>
          <p style="color: rgba(255,255,255,0.9); font-size: 14px; line-height: 1.6;">
            适用于选择多个部门场景，如数据权限配置、通知发送范围等
          </p>
        </div>
        <div style="background: rgba(255,255,255,0.15); padding: 15px; border-radius: 8px; flex: 1; min-width: 250px; max-width: 350px;">
          <h3 style="color: #fff; margin-top: 0; font-size: 18px;">🌳 懒加载模式</h3>
          <p style="color: rgba(255,255,255,0.9); font-size: 14px; line-height: 1.6;">
            适用于大数据量部门树，按需加载子节点，提升性能
          </p>
        </div>
      </div>
    </div>

    <div class="demo-section" id="basic-usage">
      <h2>基础用法</h2>
      <p class="section-description">
        使用 v-model 进行双向绑定，支持单选和多选模式
      </p>

      <div class="demo-block">
        <h3>单选模式</h3>
        <div class="demo-content">
          <div style="width: 400px">
            <aa-dept-select
              v-model="selectedDept1"
              placeholder="请选择部门"
              @change="handleDeptChange1"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ selectedDept1 || '未选择' }}</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code1')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code1"><code>&lt;aa-dept-select
  v-model="selectedDept"
  placeholder="请选择部门"
  @change="handleDeptChange"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>多选模式</h3>
        <div class="demo-content">
          <div style="width: 400px">
            <aa-dept-select
              v-model="selectedDepts2"
              :multiple="true"
              placeholder="请选择部门（可多选）"
              @change="handleDeptChange2"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ selectedDepts2.length > 0 ? selectedDepts2.join(', ') : '未选择' }}</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code2')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code2"><code>&lt;aa-dept-select
  v-model="selectedDepts"
  :multiple="true"
  placeholder="请选择部门（可多选）"
  @change="handleDeptChange"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>懒加载模式</h3>
        <div class="demo-content">
          <div style="width: 400px">
            <aa-dept-select
              v-model="selectedDept3"
              :lazy="true"
              :load="loadNode"
              placeholder="请选择部门（懒加载）"
              @change="handleDeptChange3"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ selectedDept3 || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong>
            <span class="value-text">懒加载模式适用于部门数据量大的场景，首次只加载根节点，点击展开时加载子节点</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code3')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code3"><code>&lt;aa-dept-select
  v-model="selectedDept"
  :lazy="true"
  :load="loadNode"
  placeholder="请选择部门（懒加载）"
/&gt;

&lt;script setup&gt;
const loadNode = async (node, resolve) => {
  if (node.level === 0) {
    // 加载根节点
    const roots = await fetchRootDepts()
    resolve(roots)
  } else {
    // 加载子节点
    const children = await fetchChildrenDepts(node.data.id)
    resolve(children)
  }
}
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
            <td><code>v-model / modelValue</code></td>
            <td>绑定值，单选时为部门ID，多选时为部门ID数组</td>
            <td>String / Array</td>
            <td>-</td>
            <td>'' / []</td>
          </tr>
          <tr>
            <td><code>multiple</code></td>
            <td>是否支持多选</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>placeholder</code></td>
            <td>占位文本</td>
            <td>String</td>
            <td>-</td>
            <td>'请选择'</td>
          </tr>
          <tr>
            <td><code>disabled</code></td>
            <td>是否禁用</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>clearable</code></td>
            <td>是否显示清除按钮</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>true</td>
          </tr>
          <tr>
            <td><code>filterable</code></td>
            <td>是否可搜索</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>true</td>
          </tr>
          <tr>
            <td><code>size</code></td>
            <td>组件大小</td>
            <td>String</td>
            <td>large / default / small</td>
            <td>default</td>
          </tr>
          <tr>
            <td><code>lazy</code></td>
            <td>是否懒加载子节点</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>load</code></td>
            <td>加载子树数据的方法，仅当 lazy 为 true 时生效</td>
            <td>Function</td>
            <td>-</td>
            <td>-</td>
          </tr>
          <tr>
            <td><code>props</code></td>
            <td>配置选项，具体见下表</td>
            <td>Object</td>
            <td>-</td>
            <td>{ value: 'id', label: 'name', children: 'children' }</td>
          </tr>
        </tbody>
      </table>

      <h3 style="margin-top: 30px;">props 配置项</h3>
      <table class="props-table">
        <thead>
          <tr>
            <th>属性名</th>
            <th>说明</th>
            <th>类型</th>
            <th>默认值</th>
          </tr>
        </thead>
        <tbody>
          <tr>
            <td><code>value</code></td>
            <td>指定节点值的字段名</td>
            <td>String</td>
            <td>'id'</td>
          </tr>
          <tr>
            <td><code>label</code></td>
            <td>指定节点标签的字段名</td>
            <td>String</td>
            <td>'name'</td>
          </tr>
          <tr>
            <td><code>children</code></td>
            <td>指定子树为节点对象的某个字段名</td>
            <td>String</td>
            <td>'children'</td>
          </tr>
          <tr>
            <td><code>isLeaf</code></td>
            <td>指定节点是否为叶子节点的字段名</td>
            <td>String</td>
            <td>'isLeaf'</td>
          </tr>
          <tr>
            <td><code>disabled</code></td>
            <td>指定节点选择框是否禁用的字段名</td>
            <td>String</td>
            <td>'disabled'</td>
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
            <td>新的值 (String/Array)</td>
          </tr>
          <tr>
            <td><code>change</code></td>
            <td>当用户确认选定的值时触发</td>
            <td>组件绑定值 (String/Array)</td>
          </tr>
          <tr>
            <td><code>visible-change</code></td>
            <td>当下拉框出现/消失时触发</td>
            <td>出现则为 true，隐藏则为 false</td>
          </tr>
          <tr>
            <td><code>remove-tag</code></td>
            <td>多选模式下移除tag时触发</td>
            <td>被移除的tag对应的节点值</td>
          </tr>
          <tr>
            <td><code>clear</code></td>
            <td>可清空的单选模式下用户点击清空按钮时触发</td>
            <td>-</td>
          </tr>
          <tr>
            <td><code>blur</code></td>
            <td>当组件失去焦点时触发</td>
            <td>(event: Event)</td>
          </tr>
          <tr>
            <td><code>focus</code></td>
            <td>当组件获得焦点时触发</td>
            <td>(event: Event)</td>
          </tr>
          <tr>
            <td><code>node-click</code></td>
            <td>节点被点击时触发</td>
            <td>共三个参数，依次为：传递给 data 属性的数组中该节点所对应的对象、节点对应的 Node、节点组件本身</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="demo-section" id="usage-notes">
      <h2>使用注意事项</h2>
      <div class="notes-content">
        <div class="note-item">
          <h4>1. 数据格式要求</h4>
          <ul>
            <li>部门数据需要是树形结构，每个节点需要包含 id、name、children 字段</li>
            <li>如果字段名不同，可以通过 props 配置项进行映射</li>
            <li>示例数据格式：
              <pre style="background: #f5f5f5; padding: 10px; border-radius: 4px; margin-top: 5px;">
[
  {
    id: '1',
    name: '总公司',
    children: [
      {
        id: '11',
        name: '技术部',
        children: [
          { id: '111', name: '前端组' },
          { id: '112', name: '后端组' }
        ]
      }
    ]
  }
]</pre>
            </li>
          </ul>
        </div>

        <div class="note-item">
          <h4>2. 懒加载注意事项</h4>
          <ul>
            <li>懒加载模式下，需要提供 load 方法加载子节点数据</li>
            <li>load 方法需要返回 Promise 或使用 resolve 回调</li>
            <li>首次加载时只会调用一次 load 方法加载根节点</li>
            <li>点击展开节点时，才会加载该节点的子节点</li>
          </ul>
        </div>

        <div class="note-item">
          <h4>3. 性能优化建议</h4>
          <ul>
            <li>部门数据量较大时，建议使用懒加载模式</li>
            <li>可以通过设置默认展开层级或默认选中节点来优化体验</li>
            <li>多选模式下，选中大量节点时注意性能影响</li>
          </ul>
        </div>

        <div class="note-item">
          <h4>4. 常见问题</h4>
          <ul>
            <li><strong>Q: 数据更新后组件没有刷新？</strong><br>
              A: 确保部门数据是响应式的，使用 ref 或 reactive 包装</li>
            <li><strong>Q: 懒加载模式下节点重复加载？</strong><br>
              A: 检查 load 方法是否正确返回，避免重复调用</li>
            <li><strong>Q: 多选模式下选中值格式错误？</strong><br>
              A: 确保 v-model 绑定的是数组类型，单选是字符串类型</li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue';
import { ElMessage } from 'element-plus';
import { CopyDocument, Menu, Close } from '@element-plus/icons-vue';

// ==================== 示例数据 ====================
const selectedDept1 = ref('');
const selectedDepts2 = ref<string[]>([]);
const selectedDept3 = ref('');

// ==================== 导航相关 ====================
const navVisible = ref(true);
const activeSection = ref('basic-usage');

const navItems = [
  { id: 'basic-usage', label: '基础用法' },
  { id: 'props', label: '属性说明' },
  { id: 'events', label: '事件说明' },
  { id: 'usage-notes', label: '使用注意事项' }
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

// ==================== 事件处理函数 ====================
const handleDeptChange1 = (value: string) => {
  console.log('部门选择1变化:', value);
  ElMessage.success(`选择了部门: ${value}`);
};

const handleDeptChange2 = (value: string[]) => {
  console.log('部门选择2变化:', value);
  ElMessage.success(`选择了 ${value.length} 个部门`);
};

const handleDeptChange3 = (value: string) => {
  console.log('部门选择3变化:', value);
  ElMessage.success(`懒加载模式选择了部门: ${value}`);
};

// 模拟懒加载函数
const loadNode = async (node: any, resolve: Function) => {
  if (node.level === 0) {
    // 加载根节点
    setTimeout(() => {
      resolve([
        { id: '1', name: '总公司', isLeaf: false },
        { id: '2', name: '分公司', isLeaf: false }
      ]);
    }, 500);
  } else {
    // 根据节点ID加载子节点
    setTimeout(() => {
      if (node.data.id === '1') {
        resolve([
          { id: '11', name: '技术部', isLeaf: false },
          { id: '12', name: '市场部', isLeaf: true },
          { id: '13', name: '人事部', isLeaf: true }
        ]);
      } else if (node.data.id === '2') {
        resolve([
          { id: '21', name: '华南分部', isLeaf: true },
          { id: '22', name: '华北分部', isLeaf: true }
        ]);
      } else if (node.data.id === '11') {
        resolve([
          { id: '111', name: '前端组', isLeaf: true },
          { id: '112', name: '后端组', isLeaf: true },
          { id: '113', name: '测试组', isLeaf: true }
        ]);
      } else {
        resolve([]);
      }
    }, 500);
  }
};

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
  const sections = ['basic-usage', 'props', 'events', 'usage-notes'];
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
.dept-select-demo {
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

.notes-content {
  margin-top: 20px;
}

.note-item {
  margin-bottom: 30px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  border-left: 4px solid #667eea;
}

.note-item h4 {
  margin-top: 0;
  margin-bottom: 15px;
  color: #2c3e50;
  font-size: 16px;
  font-weight: 600;
}

.note-item ul {
  margin: 0;
  padding-left: 20px;
}

.note-item li {
  margin-bottom: 8px;
  color: #5e6d82;
  line-height: 1.7;
}
</style>