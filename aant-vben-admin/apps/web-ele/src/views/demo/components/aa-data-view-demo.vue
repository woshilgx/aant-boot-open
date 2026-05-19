<template>
  <div class="data-view-demo">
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
      <h1>DataView 数据值显示组件</h1>
      <p class="description">用于<strong>列表页、详情页</strong>等场景，将值（如 ID）自动转换为对应的<strong>标签文本</strong>回显。支持从 API 接口或本地数据匹配，支持多值逗号分隔</p>
    </div>

    <div class="demo-section" id="usage">
      <h2>使用说明</h2>
      <p class="section-description">
        使用 v-model 传入需要回显的值（如 ID），组件自动从数据源中查找匹配项并显示对应的标签文本。
        数据源可通过 <code>url</code> 从 API 获取，或设置 <code>:useUrl="false"</code> 使用本地 <code>options</code>。
        通过 <code>labelName</code> 和 <code>valueName</code> 映射显示字段和值字段。
      </p>

      <div class="demo-block">
        <h3>1. 基础用法 - 本地数据回显</h3>
        <div class="demo-content">
          <div class="demo-row">
            <div class="demo-label">状态值：<span class="value-text">{{ basicValue }}</span></div>
            <div class="demo-label">回显结果：<aa-data-view
              v-model="basicValue"
              :useUrl="false"
              :options="statusOptions"
              labelName="label"
              valueName="value"
            /></div>
          </div>
          <div class="demo-row" style="margin-top: 15px;">
            <span class="demo-label">切换状态值：</span>
            <el-radio-group v-model="basicValue">
              <el-radio v-for="item in statusOptions" :key="item.value" :value="item.value">
                {{ item.label }}
              </el-radio>
            </el-radio-group>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">v-model 传入值 '0'，组件自动从 options 中匹配并显示对应的 label 文本</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code1')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code1"><code>&lt;!-- 在表格或详情页中回显状态 --&gt;
&lt;aa-data-view
  v-model="row.status"
  :useUrl="false"
  :options="statusOptions"
  labelName="label"
  valueName="value"
/&gt;

&lt;script setup&gt;
import { ref } from 'vue'

const statusOptions = [
  { value: '0', label: '正常' },
  { value: '1', label: '停用' },
  { value: '2', label: '审核中' }
]
&lt;/script&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>2. 从 API 获取数据回显</h3>
        <div class="demo-content">
          <div class="demo-row">
            <div class="demo-label">部门ID：<span class="value-text">{{ apiValue }}</span></div>
            <div class="demo-label">回显结果：<aa-data-view
              v-model="apiValue"
              url="/system/dept/list?pageNum=1&pageSize=999"
              labelName="deptName"
              valueName="deptId"
            /></div>
          </div>
          <div class="demo-row" style="margin-top: 15px;">
            <span class="demo-label">输入部门ID：</span>
            <el-input v-model="apiValue" placeholder="输入部门ID查看回显" style="width: 250px;" clearable />
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">设置 url 属性，组件自动从 API 获取数据并匹配回显。适用于列表页中回显部门名称、用户名称等</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例 - 在表格中使用</div>
          <button class="copy-btn" @click="copyCode('code2')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code2"><code>&lt;!-- 列表页表格中回显部门名称 --&gt;
&lt;el-table :data="tableData"&gt;
  &lt;el-table-column prop="userName" label="用户名" /&gt;
  &lt;el-table-column prop="deptId" label="所属部门"&gt;
    &lt;template #default="{ row }"&gt;
      &lt;aa-data-view
        v-model="row.deptId"
        url="/system/dept/list?pageNum=1&amp;pageSize=999"
        labelName="deptName"
        valueName="deptId"
      /&gt;
    &lt;/template&gt;
  &lt;/el-table-column&gt;
&lt;/el-table&gt;</code></pre>
        </div>

        <div class="code-block">
          <div class="code-title">API 响应数据格式要求（与 aa-data-select 一致）</div>
          <pre><code>// 格式1：data 字段
{ "code": 200, "data": [{ "deptId": "1", "deptName": "研发部" }] }

// 格式2：rows 字段（分页）
{ "code": 200, "rows": [{ "deptId": "1", "deptName": "研发部" }] }

// 组件自动兼容 data 和 rows 两种格式</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>3. 多值回显（逗号分隔）</h3>
        <div class="demo-content">
          <div class="demo-row">
            <div class="demo-label">标签IDs：<span class="value-text">{{ multiValue }}</span></div>
            <div class="demo-label">回显结果：<aa-data-view
              v-model="multiValue"
              :useUrl="false"
              :options="tagOptions"
              labelName="tagName"
              valueName="id"
            /></div>
          </div>
          <div class="demo-row" style="margin-top: 15px;">
            <span class="demo-label">选择标签（Ctrl多选）：</span>
            <el-select v-model="multiValueArray" multiple placeholder="选择标签" style="width: 300px;" @change="handleMultiChange">
              <el-option v-for="item in tagOptions" :key="item.id" :label="item.tagName" :value="item.id" />
            </el-select>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">v-model 传入逗号分隔的值（如 "1,2,3"），组件自动拆分并逐个匹配显示，默认用逗号连接。常用于多选字段回显</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code3')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code3"><code>&lt;!-- v-model 传入逗号分隔的字符串即可 --&gt;
&lt;aa-data-view
  v-model="row.tagIds"
  :useUrl="false"
  :options="tagOptions"
  labelName="tagName"
  valueName="id"
/&gt;

&lt;!-- 数据示例 --&gt;
&lt;!-- row.tagIds = "1,2,3" --&gt;
&lt;!-- 回显结果: "Java,Vue,Python" --&gt;

&lt;script setup&gt;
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
        <h3>4. 自定义分隔符</h3>
        <div class="demo-content">
          <div class="demo-row">
            <div class="demo-label">值：<span class="value-text">{{ separatorValue }}</span></div>
            <div class="demo-label">默认(逗号)：<aa-data-view
              v-model="separatorValue"
              :useUrl="false"
              :options="tagOptions"
              labelName="tagName"
              valueName="id"
            /></div>
          </div>
          <div class="demo-row" style="margin-top: 10px;">
            <div class="demo-label">值：<span class="value-text">{{ separatorValue }}</span></div>
            <div class="demo-label">竖线分隔：<aa-data-view
              v-model="separatorValue"
              :useUrl="false"
              :options="tagOptions"
              labelName="tagName"
              valueName="id"
              separator=" | "
            /></div>
          </div>
          <div class="demo-row" style="margin-top: 10px;">
            <div class="demo-label">值：<span class="value-text">{{ separatorValue }}</span></div>
            <div class="demo-label">顿号分隔：<aa-data-view
              v-model="separatorValue"
              :useUrl="false"
              :options="tagOptions"
              labelName="tagName"
              valueName="id"
              separator="、"
            /></div>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">通过 separator 属性自定义多值之间的分隔符，默认为逗号 ","</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code4')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code4"><code>&lt;!-- 默认逗号分隔 --&gt;
&lt;aa-data-view v-model="tagIds" :options="tags" labelName="name" valueName="id" /&gt;
&lt;!-- 输出: Java,Vue,Python --&gt;

&lt;!-- 竖线分隔 --&gt;
&lt;aa-data-view v-model="tagIds" :options="tags" labelName="name" valueName="id" separator=" | " /&gt;
&lt;!-- 输出: Java | Vue | Python --&gt;

&lt;!-- 顿号分隔 --&gt;
&lt;aa-data-view v-model="tagIds" :options="tags" labelName="name" valueName="id" separator="、" /&gt;
&lt;!-- 输出: Java、Vue、Python --&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>5. 自定义字段映射（labelName / valueName）</h3>
        <div class="demo-content">
          <div class="demo-row">
            <div class="demo-label">产品编码：<span class="value-text">{{ customFieldValue }}</span></div>
            <div class="demo-label">回显结果：<aa-data-view
              v-model="customFieldValue"
              :useUrl="false"
              :options="productOptions"
              labelName="productName"
              valueName="productCode"
            /></div>
          </div>
          <div class="demo-row" style="margin-top: 15px;">
            <span class="demo-label">选择产品：</span>
            <el-select v-model="customFieldValue" placeholder="选择产品" style="width: 250px;" clearable>
              <el-option v-for="item in productOptions" :key="item.productCode" :label="item.productName" :value="item.productCode" />
            </el-select>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">通过 labelName 和 valueName 映射自定义字段名。labelName 默认 'label'，valueName 默认 'id'，可根据 API 返回灵活配置</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code5')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code5"><code>&lt;!-- 数据结构: { productCode: 'P001', productName: '笔记本电脑' } --&gt;
&lt;aa-data-view
  v-model="row.productCode"
  :useUrl="false"
  :options="productOptions"
  labelName="productName"
  valueName="productCode"
/&gt;

&lt;script setup&gt;
const productOptions = [
  { productCode: 'P001', productName: '笔记本电脑' },
  { productCode: 'P002', productName: '智能手机' },
  { productCode: 'P003', productName: '平板电脑' }
]
&lt;/script&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>6. 加载状态文本</h3>
        <div class="demo-content">
          <div class="demo-row">
            <div class="demo-label">默认加载（旋转图标）：<aa-data-view
              v-model="loadingValue"
              :useUrl="false"
              :options="statusOptions"
              labelName="label"
              valueName="value"
            /></div>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">数据加载中时，默认显示旋转加载图标。可通过 loadingText 属性设置加载时的提示文本，如 "加载中..."</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code6')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code6"><code>&lt;!-- 默认加载状态：显示旋转图标 --&gt;
&lt;aa-data-view
  v-model="row.status"
  url="/api/status/list"
  labelName="statusName"
/&gt;

&lt;!-- 自定义加载文本 --&gt;
&lt;aa-data-view
  v-model="row.status"
  url="/api/status/list"
  labelName="statusName"
  loadingText="加载中..."
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>7. 组件方法（refresh / getDataList）</h3>
        <div class="demo-content">
          <div class="demo-row">
            <div class="demo-label">值：<span class="value-text">{{ methodValue }}</span></div>
            <div class="demo-label">回显：<aa-data-view
              ref="dataViewRef"
              v-model="methodValue"
              :useUrl="false"
              :options="statusOptions"
              labelName="label"
              valueName="value"
            /></div>
          </div>
          <div style="margin-top: 15px; display: flex; gap: 10px;">
            <el-button type="primary" @click="handleRefresh">刷新数据</el-button>
            <el-button type="success" @click="handleGetDataList">获取数据列表</el-button>
            <el-button @click="methodValue = '0'">设为"正常"</el-button>
            <el-button @click="methodValue = '1'">设为"停用"</el-button>
            <el-button @click="methodValue = ''">清空</el-button>
          </div>
          <div class="value-display">
            <strong>数据列表：</strong> <span class="value-text">{{ getDataListResult }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">通过 ref 调用组件暴露的方法：refresh() 重新加载数据，getDataList() 获取当前数据源列表</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code7')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code7"><code>&lt;aa-data-view
  ref="dataViewRef"
  v-model="row.status"
  url="/api/status/list"
  labelName="statusName"
/&gt;

&lt;script setup&gt;
import { ref } from 'vue'

const dataViewRef = ref()

// 刷新数据（重新请求 API）
const handleRefresh = () =&gt; {
  dataViewRef.value?.refresh()
}

// 获取当前数据源列表
const handleGetDataList = () =&gt; {
  const list = dataViewRef.value?.getDataList()
  console.log('数据列表:', list)
}
&lt;/script&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>8. 在表格中的实际使用（完整示例）</h3>
        <div class="demo-content">
          <p>最常见的使用场景：在表格列中回显状态、类型等字段。</p>
          <el-table :data="demoTableData" border style="width: 100%">
            <el-table-column prop="userName" label="用户名" width="120" />
            <el-table-column prop="status" label="状态" width="120">
              <template #default="{ row }">
                <aa-data-view
                  v-model="row.status"
                  :useUrl="false"
                  :options="statusOptions"
                  labelName="label"
                  valueName="value"
                />
              </template>
            </el-table-column>
            <el-table-column prop="tagIds" label="标签">
              <template #default="{ row }">
                <aa-data-view
                  v-model="row.tagIds"
                  :useUrl="false"
                  :options="tagOptions"
                  labelName="tagName"
                  valueName="id"
                  separator="、"
                />
              </template>
            </el-table-column>
          </el-table>
          <div class="value-display">
            <strong>原始数据：</strong> <span class="value-text">{{ JSON.stringify(demoTableData) }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">在 el-table 的列中使用 #default 插槽，通过 aa-data-view 将 status 和 tagIds 的值自动转换为对应的文本回显</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code8')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code8"><code>&lt;el-table :data="tableData"&gt;
  &lt;el-table-column prop="userName" label="用户名" /&gt;

  &lt;!-- 单值回显 --&gt;
  &lt;el-table-column prop="status" label="状态"&gt;
    &lt;template #default="{ row }"&gt;
      &lt;aa-data-view
        v-model="row.status"
        :useUrl="false"
        :options="statusOptions"
        labelName="label"
        valueName="value"
      /&gt;
    &lt;/template&gt;
  &lt;/el-table-column&gt;

  &lt;!-- 多值回显（逗号分隔 + 自定义分隔符） --&gt;
  &lt;el-table-column prop="tagIds" label="标签"&gt;
    &lt;template #default="{ row }"&gt;
      &lt;aa-data-view
        v-model="row.tagIds"
        :useUrl="false"
        :options="tagOptions"
        labelName="tagName"
        valueName="id"
        separator="、"
      /&gt;
    &lt;/template&gt;
  &lt;/el-table-column&gt;
&lt;/el-table&gt;

&lt;script setup&gt;
const statusOptions = [
  { value: '0', label: '正常' },
  { value: '1', label: '停用' }
]

const tagOptions = [
  { id: '1', tagName: 'Java' },
  { id: '2', tagName: 'Vue' },
  { id: '3', tagName: 'Python' }
]

const tableData = [
  { userName: '张三', status: '0', tagIds: '1,2' },
  { userName: '李四', status: '1', tagIds: '3' }
]
&lt;/script&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>9. 详情页中使用</h3>
        <div class="demo-content">
          <p>在详情页中回显表单字段值。</p>
          <el-descriptions title="用户详情" :column="2" border>
            <el-descriptions-item label="用户名">{{ detailData.userName }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <aa-data-view
                v-model="detailData.status"
                :useUrl="false"
                :options="statusOptions"
                labelName="label"
                valueName="value"
              />
            </el-descriptions-item>
            <el-descriptions-item label="部门">
              <aa-data-view
                v-model="detailData.deptId"
                url="/system/dept/list?pageNum=1&pageSize=999"
                labelName="deptName"
                valueName="deptId"
              />
            </el-descriptions-item>
            <el-descriptions-item label="标签">
              <aa-data-view
                v-model="detailData.tagIds"
                :useUrl="false"
                :options="tagOptions"
                labelName="tagName"
                valueName="id"
                separator="、"
              />
            </el-descriptions-item>
          </el-descriptions>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">在 el-descriptions 详情展示组件中，使用 aa-data-view 自动将 ID 值转换为可读文本</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code9')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code9"><code>&lt;el-descriptions title="用户详情" :column="2" border&gt;
  &lt;el-descriptions-item label="用户名"&gt;{{ detailData.userName }}&lt;/el-descriptions-item&gt;
  &lt;el-descriptions-item label="状态"&gt;
    &lt;aa-data-view
      v-model="detailData.status"
      :useUrl="false"
      :options="statusOptions"
      labelName="label"
      valueName="value"
    /&gt;
  &lt;/el-descriptions-item&gt;
  &lt;el-descriptions-item label="部门"&gt;
    &lt;aa-data-view
      v-model="detailData.deptId"
      url="/system/dept/list?pageNum=1&amp;pageSize=999"
      labelName="deptName"
      valueName="deptId"
    /&gt;
  &lt;/el-descriptions-item&gt;
  &lt;el-descriptions-item label="标签"&gt;
    &lt;aa-data-view
      v-model="detailData.tagIds"
      :useUrl="false"
      :options="tagOptions"
      labelName="tagName"
      valueName="id"
      separator="、"
    /&gt;
  &lt;/el-descriptions-item&gt;
&lt;/el-descriptions&gt;</code></pre>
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
            <td>需要回显的值（支持逗号分隔的多值）</td>
            <td>String | Number | Boolean</td>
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
            <td>显示文本对应的字段名</td>
            <td>String</td>
            <td>-</td>
            <td>'label'</td>
          </tr>
          <tr>
            <td><code>valueName</code></td>
            <td>值对应的字段名</td>
            <td>String</td>
            <td>-</td>
            <td>'id'</td>
          </tr>
          <tr>
            <td><code>separator</code></td>
            <td>多值回显时的分隔符</td>
            <td>String</td>
            <td>-</td>
            <td>','</td>
          </tr>
          <tr>
            <td><code>loadingText</code></td>
            <td>数据加载中显示的文本。为空则显示旋转图标</td>
            <td>String</td>
            <td>-</td>
            <td>''</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="demo-section" id="events">
      <h2>暴露的方法（通过 ref 调用）</h2>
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
            <td><code>getDataList()</code></td>
            <td>获取当前数据源列表</td>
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
          <strong>1. 与 aa-data-select 的关系：</strong>
          <span><code>aa-data-select</code> 是下拉<strong>选择器</strong>（用于表单输入），<code>aa-data-view</code> 是<strong>文本回显</strong>（用于列表/详情展示）。两者共享相同的数据源配置方式（url / options + labelName / valueName）</span>
        </div>
        <div class="note-item">
          <strong>2. 多值回显：</strong>
          <span>v-model 传入逗号分隔的字符串（如 <code>"1,2,3"</code>），组件自动拆分并逐个匹配显示。空值不显示</span>
        </div>
        <div class="note-item">
          <strong>3. 字段名映射：</strong>
          <span>确保 <code>labelName</code> 和 <code>valueName</code> 与数据源的字段名一致。默认 labelName='label'，valueName='id'</span>
        </div>
        <div class="note-item">
          <strong>4. 数据缓存机制：</strong>
          <span>组件内置缓存，相同 URL 只请求一次。如需刷新，通过 ref 调用 <code>refresh()</code></span>
        </div>
        <div class="note-item">
          <strong>5. 空值处理：</strong>
          <span>v-model 为 <code>null</code>、<code>undefined</code> 或空字符串 <code>''</code> 时，组件不会加载数据，显示为空文本</span>
        </div>
        <div class="note-item">
          <strong>6. 匹配不到的情况：</strong>
          <span>如果 v-model 的值在数据源中找不到匹配项，该值对应的显示为空（不显示任何文本）</span>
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

const productOptions = [
  { productCode: 'P001', productName: '笔记本电脑' },
  { productCode: 'P002', productName: '智能手机' },
  { productCode: 'P003', productName: '平板电脑' },
  { productCode: 'P004', productName: '智能手表' }
]

// ==================== 各示例的值 ====================
const basicValue = ref('0')
const apiValue = ref('')
const multiValue = ref('1,2,3')
const multiValueArray = ref(['1', '2', '3'])
const separatorValue = ref('1,3')
const customFieldValue = ref('P001')
const loadingValue = ref('0')
const methodValue = ref('0')
const getDataListResult = ref('')

// 多选变化时同步到逗号分隔字符串
const handleMultiChange = (val: string[]) => {
  multiValue.value = val.join(',')
}

// ==================== 表格示例数据 ====================
const demoTableData = ref([
  { userName: '张三', status: '0', tagIds: '1,2' },
  { userName: '李四', status: '1', tagIds: '3,4' },
  { userName: '王五', status: '2', tagIds: '2' },
  { userName: '赵六', status: '0', tagIds: '1,3,5' }
])

// ==================== 详情页示例数据 ====================
const detailData = ref({
  userName: '张三',
  status: '0',
  deptId: '',
  tagIds: '1,2'
})

// ==================== 组件引用 ====================
const dataViewRef = ref()

// 刷新数据
const handleRefresh = () => {
  dataViewRef.value?.refresh()
  ElMessage.success('已刷新数据')
}

// 获取数据列表
const handleGetDataList = () => {
  const list = dataViewRef.value?.getDataList()
  getDataListResult.value = JSON.stringify(list)
  console.log('数据列表:', list)
  ElMessage.success('数据列表已输出到控制台')
}

// ==================== 导航相关 ====================
const navVisible = ref(true)
const activeSection = ref('usage')

const navItems = [
  { id: 'usage', label: '使用说明' },
  { id: 'props', label: '属性说明' },
  { id: 'events', label: '方法说明' },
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
.data-view-demo {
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
  gap: 15px;
  flex-wrap: wrap;
}

.demo-label {
  font-size: 14px;
  color: #606266;
  min-width: fit-content;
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
