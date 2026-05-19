<template>
  <div class="data-select-demo">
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
      <h1>DataSelect 数据选择器组件</h1>
      <p class="description">基于 Element Plus Select 二次封装，支持从 <strong>API 接口动态获取选项</strong>或使用<strong>本地数据</strong>，内置缓存机制避免重复请求，支持单选/多选/可搜索</p>
    </div>

    <div class="demo-section" id="usage">
      <h2>使用说明</h2>
      <p class="section-description">
        使用 v-model 进行双向绑定。通过 <code>url</code> 属性指定 API 地址从服务端获取选项数据，或设置 <code>:useUrl="false"</code> 使用本地 <code>options</code> 数据。
        通过 <code>labelName</code> 和 <code>valueName</code> 映射显示字段和值字段。支持单选、多选、可搜索等模式。
      </p>

      <div class="demo-block">
        <h3>1. 基础用法 - 本地数据</h3>
        <div class="demo-content">
          <div style="width: 300px;">
            <aa-data-select
              v-model="basicValue"
              :useUrl="false"
              :options="statusOptions"
              labelName="label"
              valueName="value"
              placeholder="请选择状态"
              @change="handleBasicChange"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ basicValue || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">设置 :useUrl="false" 使用本地 options 数据，labelName 指定显示字段，valueName 指定值字段</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code1')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code1"><code>&lt;aa-data-select
  v-model="basicValue"
  :useUrl="false"
  :options="statusOptions"
  labelName="label"
  valueName="value"
  placeholder="请选择状态"
  @change="handleBasicChange"
/&gt;

&lt;script setup&gt;
import { ref } from 'vue'

const basicValue = ref('')

const statusOptions = [
  { value: '0', label: '正常' },
  { value: '1', label: '停用' },
  { value: '2', label: '审核中' }
]
&lt;/script&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>2. 从 API 获取数据（最常用）</h3>
        <div class="demo-content">
          <div style="width: 300px;">
            <aa-data-select
              v-model="apiValue"
              url="/system/dept/list?pageNum=1&pageSize=999"
              labelName="deptName"
              valueName="deptId"
              placeholder="请选择部门"
              @change="handleApiChange"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ apiValue || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">设置 url 属性即可从后端 API 自动获取选项数据。默认 useUrl=true，组件会自动发起 GET 请求并缓存结果</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code2')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code2"><code>&lt;aa-data-select
  v-model="apiValue"
  url="/system/dept/list?pageNum=1&amp;pageSize=999"
  labelName="deptName"
  valueName="deptId"
  placeholder="请选择部门"
  @change="handleApiChange"
/&gt;

&lt;script setup&gt;
import { ref } from 'vue'

const apiValue = ref('')

const handleApiChange = (value) =&gt; {
  console.log('选中的部门ID:', value)
}
&lt;/script&gt;</code></pre>
        </div>

        <div class="code-block">
          <div class="code-title">API 响应数据格式要求</div>
          <pre><code>// 格式1：直接返回数组（使用 data 字段）
{
  "code": 200,
  "data": [
    { "deptId": "1", "deptName": "研发部" },
    { "deptId": "2", "deptName": "市场部" }
  ]
}

// 格式2：分页数据（使用 rows 字段）
{
  "code": 200,
  "rows": [
    { "deptId": "1", "deptName": "研发部" },
    { "deptId": "2", "deptName": "市场部" }
  ],
  "total": 2
}

// 组件内部自动兼容 data 和 rows 两种格式</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>3. 多选模式</h3>
        <div class="demo-content">
          <div style="width: 300px;">
            <aa-data-select
              v-model="multiValue"
              :useUrl="false"
              :options="tagOptions"
              labelName="tagName"
              valueName="id"
              :multiple="true"
              placeholder="请选择标签（可多选）"
              @change="handleMultiChange"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ multiValue.length > 0 ? multiValue : '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">设置 :multiple="true" 开启多选模式，此时 v-model 绑定的值必须是数组</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code3')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code3"><code>&lt;aa-data-select
  v-model="multiValue"
  :useUrl="false"
  :options="tagOptions"
  labelName="tagName"
  valueName="id"
  :multiple="true"
  placeholder="请选择标签（可多选）"
  @change="handleMultiChange"
/&gt;

&lt;script setup&gt;
import { ref } from 'vue'

// 多选时 v-model 必须初始化为数组
const multiValue = ref([])

const tagOptions = [
  { id: '1', tagName: 'Java' },
  { id: '2', tagName: 'Vue' },
  { id: '3', tagName: 'Python' },
  { id: '4', tagName: 'React' }
]
&lt;/script&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>4. 可搜索模式</h3>
        <div class="demo-content">
          <div style="width: 300px;">
            <aa-data-select
              v-model="filterableValue"
              :useUrl="false"
              :options="cityOptions"
              labelName="cityName"
              valueName="id"
              :filterable="true"
              placeholder="请输入城市名称搜索"
              @change="handleFilterableChange"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ filterableValue || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">设置 :filterable="true" 开启搜索过滤功能，可在下拉框中输入关键字快速筛选选项</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code4')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code4"><code>&lt;aa-data-select
  v-model="filterableValue"
  :useUrl="false"
  :options="cityOptions"
  labelName="cityName"
  valueName="id"
  :filterable="true"
  placeholder="请输入城市名称搜索"
  @change="handleFilterableChange"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>5. 禁用状态</h3>
        <div class="demo-content">
          <div style="width: 300px;">
            <aa-data-select
              v-model="disabledValue"
              :useUrl="false"
              :options="statusOptions"
              labelName="label"
              valueName="value"
              :disabled="true"
              placeholder="禁用状态"
            />
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">设置 :disabled="true" 组件处于禁用状态，不可操作</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code5')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code5"><code>&lt;aa-data-select
  v-model="disabledValue"
  :useUrl="false"
  :options="statusOptions"
  labelName="label"
  valueName="value"
  :disabled="true"
  placeholder="禁用状态"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>6. 自定义 labelName / valueName</h3>
        <div class="demo-content">
          <div style="width: 300px;">
            <aa-data-select
              v-model="customFieldValue"
              :useUrl="false"
              :options="customFieldOptions"
              labelName="productName"
              valueName="productCode"
              placeholder="请选择产品"
              @change="handleCustomFieldChange"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ customFieldValue || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">通过 labelName 和 valueName 自定义字段映射。labelName 默认 'label'，valueName 默认 'id'，可根据 API 返回字段名灵活配置</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code6')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code6"><code>&lt;!-- 数据结构：{ productCode: 'P001', productName: '产品A' } --&gt;
&lt;aa-data-select
  v-model="customFieldValue"
  :useUrl="false"
  :options="customFieldOptions"
  labelName="productName"
  valueName="productCode"
  placeholder="请选择产品"
  @change="handleCustomFieldChange"
/&gt;

&lt;script setup&gt;
const customFieldOptions = [
  { productCode: 'P001', productName: '笔记本电脑' },
  { productCode: 'P002', productName: '智能手机' },
  { productCode: 'P003', productName: '平板电脑' }
]
&lt;/script&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>7. 组件方法（refresh / clearCache / getDataList）</h3>
        <div class="demo-content">
          <div style="width: 300px;">
            <aa-data-select
              ref="dataSelectRef"
              v-model="methodValue"
              :useUrl="false"
              :options="statusOptions"
              labelName="label"
              valueName="value"
              placeholder="请选择"
              @change="handleMethodChange"
            />
          </div>
          <div style="margin-top: 15px; display: flex; gap: 10px;">
            <el-button type="primary" @click="handleRefresh">刷新数据</el-button>
            <el-button type="warning" @click="handleClearCache">清除缓存</el-button>
            <el-button type="success" @click="handleGetDataList">获取数据列表</el-button>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ methodValue || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>数据列表：</strong> <span class="value-text">{{ dataListDisplay }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">通过 ref 调用组件暴露的方法：refresh() 重新加载数据，clearCache() 清除请求缓存，getDataList() 获取当前选项列表</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code7')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code7"><code>&lt;aa-data-select
  ref="dataSelectRef"
  v-model="methodValue"
  url="/api/list"
  labelName="name"
  valueName="id"
/&gt;

&lt;el-button @click="handleRefresh"&gt;刷新数据&lt;/el-button&gt;
&lt;el-button @click="handleClearCache"&gt;清除缓存&lt;/el-button&gt;
&lt;el-button @click="handleGetDataList"&gt;获取数据列表&lt;/el-button&gt;

&lt;script setup&gt;
import { ref } from 'vue'

const dataSelectRef = ref()
const methodValue = ref('')

// 刷新数据（重新请求 API）
const handleRefresh = () =&gt; {
  dataSelectRef.value?.refresh()
}

// 清除缓存（下次请求会重新获取数据）
const handleClearCache = () =&gt; {
  dataSelectRef.value?.clearCache()
}

// 获取当前选项数据列表
const handleGetDataList = () =&gt; {
  const list = dataSelectRef.value?.getDataList()
  console.log('数据列表:', list)
}
&lt;/script&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>8. 表单数据传递到后台</h3>
        <div class="demo-content">
          <p>将选中的数据通过表单提交到后台，展示实际业务场景中的用法。</p>
          <el-form :model="submitForm" label-width="120px" class="demo-form">
            <el-form-item label="所属部门">
              <aa-data-select
                v-model="submitForm.deptId"
                url="/system/dept/list?pageNum=1&pageSize=999"
                labelName="deptName"
                valueName="deptId"
                placeholder="请选择部门"
              />
            </el-form-item>
            <el-form-item label="状态">
              <aa-data-select
                v-model="submitForm.status"
                :useUrl="false"
                :options="statusOptions"
                labelName="label"
                valueName="value"
                placeholder="请选择状态"
              />
            </el-form-item>
            <el-form-item label="标签（多选）">
              <aa-data-select
                v-model="submitForm.tagIds"
                :useUrl="false"
                :options="tagOptions"
                labelName="tagName"
                valueName="id"
                :multiple="true"
                placeholder="请选择标签"
              />
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="submitForm.remark" placeholder="请输入备注"></el-input>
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
          <div class="code-title">后台接收示例（Java）</div>
          <button class="copy-btn" @click="copyCode('code8')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code8"><code>// DemoComponents.java
@Data
@EqualsAndHashCode(callSuper = true)
public class DemoComponents extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 部门ID */
    private String deptId;

    /** 状态 */
    private String status;

    /** 标签ID列表（多选） */
    private List&lt;String&gt; tagIds;

    /** 备注 */
    private String remark;
}

// DemoComponentsController.java
@RestController
@RequestMapping("/demo/components")
public class DemoComponentsController extends BaseController {

    @Autowired
    private IDemoComponentsService demoComponentsService;

    @PostMapping("/saveDataSelect")
    public AjaxResult saveDataSelect(@RequestBody DemoComponents demoComponents) {
        // 处理选中的数据
        System.out.println("部门ID: " + demoComponents.getDeptId());
        System.out.println("状态: " + demoComponents.getStatus());
        System.out.println("标签IDs: " + demoComponents.getTagIds());
        System.out.println("备注: " + demoComponents.getRemark());

        // 业务处理...
        return AjaxResult.success("保存成功");
    }
}</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>9. URL 模式 + 多选 + 可搜索（综合示例）</h3>
        <div class="demo-content">
          <div style="width: 400px;">
            <aa-data-select
              v-model="comboValue"
              url="/system/role/list?pageNum=1&pageSize=999"
              labelName="roleName"
              valueName="roleId"
              :multiple="true"
              :filterable="true"
              placeholder="请搜索并选择角色（多选）"
              @change="handleComboChange"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ comboValue.length > 0 ? comboValue : '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">综合使用 url + multiple + filterable，从 API 获取数据，支持多选和搜索过滤。适用于角色分配、权限选择等场景</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code9')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code9"><code>&lt;aa-data-select
  v-model="comboValue"
  url="/system/role/list?pageNum=1&amp;pageSize=999"
  labelName="roleName"
  valueName="roleId"
  :multiple="true"
  :filterable="true"
  placeholder="请搜索并选择角色（多选）"
  @change="handleComboChange"
/&gt;

&lt;script setup&gt;
import { ref } from 'vue'

const comboValue = ref([])  // 多选必须初始化为数组

const handleComboChange = (value) =&gt; {
  console.log('选中的角色IDs:', value)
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
            <td><code>modelValue / v-model</code></td>
            <td>绑定值，单选为 String/Number，多选为 Array</td>
            <td>String | Number | Boolean | Array</td>
            <td>-</td>
            <td>-</td>
          </tr>
          <tr>
            <td><code>url</code></td>
            <td>数据请求接口地址（useUrl=true 时有效）</td>
            <td>String</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>useUrl</code></td>
            <td>是否从 URL 获取数据。false 时使用本地 options</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>true</td>
          </tr>
          <tr>
            <td><code>options</code></td>
            <td>本地选项数据（useUrl=false 时使用）</td>
            <td>Array</td>
            <td>-</td>
            <td>[]</td>
          </tr>
          <tr>
            <td><code>labelName</code></td>
            <td>选项显示文本对应的字段名</td>
            <td>String</td>
            <td>-</td>
            <td>'label'</td>
          </tr>
          <tr>
            <td><code>valueName</code></td>
            <td>选项值对应的字段名</td>
            <td>String</td>
            <td>-</td>
            <td>'id'</td>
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
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>filterable</code></td>
            <td>是否可搜索过滤选项</td>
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
            <td><code>clearable</code></td>
            <td>是否可清除选中值</td>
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
            <td>绑定值变化时触发</td>
            <td>(value: String | Number | Boolean | Array)</td>
          </tr>
          <tr>
            <td><code>change</code></td>
            <td>选中值发生变化时触发</td>
            <td>(value: String | Number | Boolean | Array)</td>
          </tr>
        </tbody>
      </table>

      <h3 style="margin-top: 30px;">暴露的方法（通过 ref 调用）</h3>
      <table class="props-table">
        <thead>
          <tr>
            <th>方法名</th>
            <th>说明</th>
            <th>参数</th>
            <th>返回值</th>
          </tr>
        </thead>
        <tbody>
          <tr>
            <td><code>refresh()</code></td>
            <td>重新加载数据</td>
            <td>-</td>
            <td>Promise</td>
          </tr>
          <tr>
            <td><code>clearCache(url?, params?)</code></td>
            <td>清除请求缓存，不传参则清除当前组件的缓存</td>
            <td>url: string, params: object</td>
            <td>void</td>
          </tr>
          <tr>
            <td><code>getDataList()</code></td>
            <td>获取当前选项数据列表</td>
            <td>-</td>
            <td>Array</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="demo-section" id="notes">
      <h2>注意事项</h2>
      <div class="note-list">
        <div class="note-item">
          <strong>1. 字段名映射：</strong>
          <span>确保 <code>labelName</code> 和 <code>valueName</code> 与 API 返回的数据字段名一致。默认 labelName='label'，valueName='id'</span>
        </div>
        <div class="note-item">
          <strong>2. 多选初始化：</strong>
          <span>使用多选模式时，v-model 绑定的值必须初始化为空数组 <code>[]</code>，而非空字符串</span>
        </div>
        <div class="note-item">
          <strong>3. 数据缓存机制：</strong>
          <span>组件内置缓存，相同 URL 只请求一次。如需刷新数据，调用 <code>ref.clearCache()</code> 后再调用 <code>ref.refresh()</code></span>
        </div>
        <div class="note-item">
          <strong>4. API 响应格式：</strong>
          <span>组件兼容 <code>response.data</code>（数组）和 <code>response.rows</code>（分页）两种响应格式</span>
        </div>
        <div class="note-item">
          <strong>5. 与 aa-dict-select 的区别：</strong>
          <span><code>aa-dict-select</code> 从系统字典获取选项（通过 dictType），<code>aa-data-select</code> 从任意 API 接口或本地数据获取选项（通过 url 或 options）</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { CopyDocument, Menu, Close } from '@element-plus/icons-vue'

// ==================== 本地选项数据 ====================
const statusOptions = [
  { value: '0', label: '正常' },
  { value: '1', label: '停用' },
  { value: '2', label: '审核中' },
  { value: '3', label: '已归档' }
]

const tagOptions = [
  { id: '1', tagName: 'Java' },
  { id: '2', tagName: 'Vue' },
  { id: '3', tagName: 'Python' },
  { id: '4', tagName: 'React' },
  { id: '5', tagName: 'TypeScript' }
]

const cityOptions = [
  { id: '1', cityName: '北京' },
  { id: '2', cityName: '上海' },
  { id: '3', cityName: '广州' },
  { id: '4', cityName: '深圳' },
  { id: '5', cityName: '杭州' },
  { id: '6', cityName: '成都' },
  { id: '7', cityName: '武汉' },
  { id: '8', cityName: '南京' },
  { id: '9', cityName: '重庆' },
  { id: '10', cityName: '西安' }
]

const customFieldOptions = [
  { productCode: 'P001', productName: '笔记本电脑' },
  { productCode: 'P002', productName: '智能手机' },
  { productCode: 'P003', productName: '平板电脑' },
  { productCode: 'P004', productName: '智能手表' }
]

// ==================== 各示例的值 ====================
const basicValue = ref('')
const apiValue = ref('')
const multiValue = ref<string[]>([])
const filterableValue = ref('')
const disabledValue = ref('0')
const customFieldValue = ref('')
const methodValue = ref('')
const comboValue = ref<string[]>([])
const dataListDisplay = ref('')

const submitForm = ref({
  deptId: '',
  status: '',
  tagIds: [] as string[],
  remark: ''
})

// ==================== 组件引用 ====================
const dataSelectRef = ref()

// ==================== 事件处理 ====================
const handleBasicChange = (value: string) => {
  console.log('基础用法变化:', value)
}

const handleApiChange = (value: string) => {
  console.log('API模式变化:', value)
}

const handleMultiChange = (value: string[]) => {
  console.log('多选模式变化:', value)
}

const handleFilterableChange = (value: string) => {
  console.log('可搜索模式变化:', value)
}

const handleCustomFieldChange = (value: string) => {
  console.log('自定义字段变化:', value)
}

const handleMethodChange = (value: string) => {
  console.log('组件方法示例变化:', value)
}

const handleComboChange = (value: string[]) => {
  console.log('综合示例变化:', value)
}

// 刷新数据
const handleRefresh = () => {
  dataSelectRef.value?.refresh()
  ElMessage.success('已刷新数据')
}

// 清除缓存
const handleClearCache = () => {
  dataSelectRef.value?.clearCache()
  ElMessage.success('已清除缓存')
}

// 获取数据列表
const handleGetDataList = () => {
  const list = dataSelectRef.value?.getDataList()
  dataListDisplay.value = JSON.stringify(list)
  console.log('数据列表:', list)
  ElMessage.success('数据列表已输出到控制台')
}

// 提交表单数据
const submitFormData = () => {
  console.log('提交表单数据:', submitForm.value)
  ElMessage.success('表单数据已提交（控制台查看）')
}

// ==================== 导航相关 ====================
const navVisible = ref(true)
const activeSection = ref('usage')

const navItems = [
  { id: 'usage', label: '使用说明' },
  { id: 'props', label: '属性说明' },
  { id: 'events', label: '事件说明' },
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
  const sections = ['usage', 'props', 'events', 'notes']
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
.data-select-demo {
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
