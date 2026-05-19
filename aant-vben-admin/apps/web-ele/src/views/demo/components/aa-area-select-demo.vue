<template>
  <div class="area-demo">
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
      <h1>Area 行政区划组件</h1>
      <p class="description">
        基于 Element Plus Cascader 和 Tree 二次封装的行政区划选择组件，支持省市区三级联动、自定义根节点、显示层级等功能
      </p>
    </div>

    <div class="demo-section" id="area-select">
      <h2>aa-area-select 行政区划级联选择</h2>
      <p class="section-description">
        使用 v-model 进行双向绑定，返回行政区划编码（逗号分隔的字符串）。支持设置根节点、显示层级、搜索等功能。
      </p>

      <div class="demo-block">
        <h3>基础用法 - 全国省市区</h3>
        <div class="demo-content">
          <div style="width: 300px">
            <aa-area-select
              v-model="selectNationwide"
              placeholder="请选择省市区"
              @change="handleSelectNationwideChange"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ selectNationwide || '未选择' }}</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code1')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code1"><code>&lt;aa-area-select
  v-model="selectNationwide"
  placeholder="请选择省市区"
  @change="handleSelectNationwideChange"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>指定根节点 - 佛山市</h3>
        <div class="demo-content">
          <div style="width: 300px">
            <aa-area-select
              v-model="selectFoshan"
              root-code="440600"
              :show-root="true"
              :level="2"
              placeholder="请选择佛山市区域"
              @change="handleSelectFoshanChange"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ selectFoshan || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong>
            <span class="value-text">root-code="440600" 为佛山市编码，show-root="true" 显示根节点，level="2" 显示到区、街道二级</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code2')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code2"><code>&lt;aa-area-select
  v-model="selectFoshan"
  root-code="440600"
  :show-root="true"
  :level="2"
  placeholder="请选择佛山市区域"
  @change="handleSelectFoshanChange"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>不显示根节点</h3>
        <div class="demo-content">
          <div style="width: 300px">
            <aa-area-select
              v-model="selectNoRoot"
              root-code="440600"
              :show-root="false"
              :level="2"
              placeholder="请选择区域（不显示佛山市）"
              @change="handleSelectNoRootChange"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ selectNoRoot || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">show-root="false" 不显示根节点，但返回值仍包含 rootCode</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code3')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code3"><code>&lt;aa-area-select
  v-model="selectNoRoot"
  root-code="440600"
  :show-root="false"
  :level="2"
  placeholder="请选择区域"
  @change="handleSelectNoRootChange"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>可搜索模式</h3>
        <div class="demo-content">
          <div style="width: 300px">
            <aa-area-select
              v-model="selectFilterable"
              :filterable="true"
              placeholder="请输入关键词搜索"
              @change="handleSelectFilterableChange"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ selectFilterable || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">filterable="true" 开启搜索功能</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code4')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code4"><code>&lt;aa-area-select
  v-model="selectFilterable"
  :filterable="true"
  placeholder="请输入关键词搜索"
  @change="handleSelectFilterableChange"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>可选择任意节点</h3>
        <div class="demo-content">
          <div style="width: 300px">
            <aa-area-select
              v-model="selectOnlyLeaf"
              :only-leaf="false"
              placeholder="可选择任意层级"
              @change="handleSelectOnlyLeafChange"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ selectOnlyLeaf || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">only-leaf="false" 可选择任意节点，否则只能选择叶子节点</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code5')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code5"><code>&lt;aa-area-select
  v-model="selectOnlyLeaf"
  :only-leaf="false"
  placeholder="可选择任意层级"
  @change="handleSelectOnlyLeafChange"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>数据缓存功能</h3>
        <div class="demo-content">
          <div style="display: flex; gap: 20px; flex-wrap: wrap">
            <div style="width: 300px">
              <div style="margin-bottom: 8px; font-weight: 500">开启缓存（默认）</div>
              <aa-area-select
                v-model="selectCacheOn"
                root-code="440600"
                :open-cache="true"
                placeholder="开启缓存"
                @change="handleSelectCacheOnChange"
              />
            </div>
            <div style="width: 300px">
              <div style="margin-bottom: 8px; font-weight: 500">关闭缓存</div>
              <aa-area-select
                v-model="selectCacheOff"
                root-code="440600"
                :open-cache="false"
                placeholder="关闭缓存"
                @change="handleSelectCacheOffChange"
              />
            </div>
          </div>
          <div class="value-display">
            <strong>缓存开启值：</strong> <span class="value-text">{{ selectCacheOn || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>缓存关闭值：</strong> <span class="value-text">{{ selectCacheOff || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong>
            <span class="value-text">开启缓存后，相同 rootCode 的组件共享数据，减少网络请求，提升性能</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code8')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code8"><code>&lt;!-- 开启缓存（默认） --&gt;
&lt;aa-area-select
  v-model="value"
  root-code="440600"
  :open-cache="true"
/&gt;

&lt;!-- 关闭缓存 --&gt;
&lt;aa-area-select
  v-model="value"
  root-code="440600"
  :open-cache="false"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>禁用状态</h3>
        <div class="demo-content">
          <div style="width: 300px">
            <aa-area-select
              v-model="selectDisabled"
              :readonly="true"
              placeholder="禁用状态"
            />
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">readonly="true" 组件处于禁用状态</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code6')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code6"><code>&lt;aa-area-select
  v-model="selectDisabled"
  :readonly="true"
  placeholder="禁用状态"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>自定义下拉面板高度</h3>
        <div class="demo-content">
          <div style="width: 300px">
            <aa-area-select
              v-model="selectHeight"
              :height="200"
              placeholder="面板高度 200px"
              @change="handleSelectHeightChange"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ selectHeight || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong> <span class="value-text">height="200" 设置下拉面板高度（可选：100/200/300/400）</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code7')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code7"><code>&lt;aa-area-select
  v-model="selectHeight"
  :height="200"
  placeholder="面板高度 200px"
  @change="handleSelectHeightChange"
/&gt;</code></pre>
        </div>
      </div>
    </div>

    <div class="demo-section" id="area-tree">
      <h2>aa-area-tree 行政区划树形选择</h2>
      <p class="section-description">
        以树形结构展示行政区划，支持搜索过滤、默认展开、节点点击事件等功能。
      </p>

      <div class="demo-block">
        <h3>基础用法</h3>
        <div class="demo-content">
          <div style="width: 400px">
            <aa-area-tree
              v-model="treeBasic"
              root-code="440600"
              :show-root="true"
              :level="2"
              height="300px"
              @node-click="handleTreeBasicClick"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ treeBasic || '未选择' }}</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code8')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code8"><code>&lt;aa-area-tree
  v-model="treeBasic"
  root-code="440600"
  :show-root="true"
  :level="2"
  height="300px"
  @node-click="handleTreeBasicClick"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>默认展开所有节点</h3>
        <div class="demo-content">
          <div style="width: 400px">
            <aa-area-tree
              v-model="treeExpand"
              root-code="440600"
              :show-root="true"
              :default-expand-all="true"
              height="300px"
              @node-click="handleTreeExpandClick"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ treeExpand || '未选择' }}</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code9')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code9"><code>&lt;aa-area-tree
  v-model="treeExpand"
  root-code="440600"
  :show-root="true"
  :default-expand-all="true"
  height="300px"
  @node-click="handleTreeExpandClick"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>搜索过滤</h3>
        <div class="demo-content">
          <div style="width: 400px">
            <aa-area-tree
              v-model="treeFilter"
              root-code="440600"
              :show-root="true"
              height="300px"
              @node-click="handleTreeFilterClick"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ treeFilter || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>说明：</strong>
            <span class="value-text">在上方输入框输入关键词可过滤树节点</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code10')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code10"><code>&lt;aa-area-tree
  v-model="treeFilter"
  root-code="440600"
  :show-root="true"
  height="300px"
  @node-click="handleTreeFilterClick"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>通过 ref 调用方法</h3>
        <div class="demo-content">
          <div style="width: 400px">
            <aa-area-tree
              ref="areaTreeRef"
              v-model="treeMethod"
              root-code="440600"
              :show-root="true"
              height="300px"
              @node-click="handleTreeMethodClick"
            />
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ treeMethod || '未选择' }}</span>
          </div>
          <el-button type="primary" @click="filterTree" style="margin-top: 10px">过滤"禅城"</el-button>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code11')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code11"><code>&lt;template&gt;
  &lt;aa-area-tree
    ref="areaTreeRef"
    v-model="treeMethod"
    root-code="440600"
    :show-root="true"
    height="300px"
  /&gt;
  &lt;el-button @click="filterTree"&gt;过滤&lt;/el-button&gt;
&lt;/template&gt;

&lt;script setup&gt;
import { ref } from 'vue'

const areaTreeRef = ref()

const filterTree = () =&gt; {
  areaTreeRef.value.filter('禅城')
}
&lt;/script&gt;</code></pre>
        </div>
      </div>
    </div>

    <div class="demo-section" id="area-view">
      <h2>aa-area-view 行政区划展示</h2>
      <p class="section-description">
        用于在列表中展示行政区划名称，将编码转换为可读的名称并用分隔符连接。
      </p>

      <div class="demo-block">
        <h3>基础用法</h3>
        <div class="demo-content">
          <div>展示结果：<aa-area-view :value="viewBasic" /></div>
          <div class="value-display">
            <strong>编码值：</strong> <span class="value-text">{{ viewBasic }}</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code12')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code12"><code>&lt;aa-area-view :value="'440600,440605,440605001'" /&gt;
&lt;!-- 输出: 佛山市/禅城区/祖庙街道 --&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>自定义分隔符</h3>
        <div class="demo-content">
          <div>默认分隔符(/)：<aa-area-view :value="viewSplit1" /></div>
          <div style="margin-top: 10px">自定义分隔符(>)：<aa-area-view :value="viewSplit2" split=" > " /></div>
          <div style="margin-top: 10px">自定义分隔符(|)：<aa-area-view :value="viewSplit3" split=" | " /></div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code13')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code13"><code>&lt;aa-area-view :value="areaCode" split=" | " /&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>在表格中使用</h3>
        <div class="demo-content">
          <el-table :data="tableData" border style="width: 100%">
            <el-table-column prop="name" label="姓名" width="120" />
            <el-table-column prop="areaCode" label="区域编码" width="200" />
            <el-table-column label="区域名称" width="300">
              <template #default="scope">
                <aa-area-view :value="scope.row.areaCode" />
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code14')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code14"><code>&lt;el-table :data="tableData" border&gt;
  &lt;el-table-column prop="name" label="姓名" /&gt;
  &lt;el-table-column prop="areaCode" label="区域编码" /&gt;
  &lt;el-table-column label="区域名称"&gt;
    &lt;template #default="scope"&gt;
      &lt;aa-area-view :value="scope.row.areaCode" /&gt;
    &lt;/template&gt;
  &lt;/el-table-column&gt;
&lt;/el-table&gt;</code></pre>
        </div>
      </div>
    </div>

    <div class="demo-section" id="select-props">
      <h2>aa-area-select 属性说明</h2>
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
            <td>绑定值，逗号分隔的行政区划编码</td>
            <td>String</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>rootCode</code></td>
            <td>根区域编码，如 "440600" 表示佛山市，空字符串表示全国</td>
            <td>String</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>showRoot</code></td>
            <td>是否显示根节点</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>level</code></td>
            <td>显示层级深度</td>
            <td>Number</td>
            <td>-</td>
            <td>10</td>
          </tr>
          <tr>
            <td><code>includeRoot</code></td>
            <td>选择结果是否包含 rootCode</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>true</td>
          </tr>
          <tr>
            <td><code>onlyLeaf</code></td>
            <td>是否只能选择叶子节点</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>true</td>
          </tr>
          <tr>
            <td><code>filterable</code></td>
            <td>是否可搜索</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>clearable</code></td>
            <td>是否可清空</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>true</td>
          </tr>
          <tr>
            <td><code>readonly</code></td>
            <td>是否禁用</td>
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
            <td><code>size</code></td>
            <td>尺寸</td>
            <td>String</td>
            <td>'large' / 'default' / 'small'</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>height</code></td>
            <td>下拉面板高度</td>
            <td>Number</td>
            <td>100 / 200 / 300 / 400</td>
            <td>300</td>
          </tr>
          <tr>
            <td><code>openCache</code></td>
            <td>是否开启缓存，相同 rootCode 的组件共享数据</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>true</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="demo-section" id="tree-props">
      <h2>aa-area-tree 属性说明</h2>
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
            <td>绑定值，选中的区域编码</td>
            <td>String</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>rootCode</code></td>
            <td>根区域编码</td>
            <td>String</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>showRoot</code></td>
            <td>是否显示根节点</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>true</td>
          </tr>
          <tr>
            <td><code>level</code></td>
            <td>显示层级深度</td>
            <td>Number</td>
            <td>-</td>
            <td>10</td>
          </tr>
          <tr>
            <td><code>height</code></td>
            <td>树形组件高度</td>
            <td>String</td>
            <td>-</td>
            <td>'calc(100vh - 160px)'</td>
          </tr>
          <tr>
            <td><code>defaultExpandAll</code></td>
            <td>是否默认展开所有节点</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>expandOnClickNode</code></td>
            <td>点击节点是否展开</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>readonly</code></td>
            <td>是否禁用</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>openCache</code></td>
            <td>是否开启缓存，相同 rootCode 的组件共享数据</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>true</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="demo-section" id="view-props">
      <h2>aa-area-view 属性说明</h2>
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
            <td><code>value</code></td>
            <td>行政区划编码，逗号分隔</td>
            <td>String</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>split</code></td>
            <td>分隔符</td>
            <td>String</td>
            <td>-</td>
            <td>'/'</td>
          </tr>
          <tr>
            <td><code>openCache</code></td>
            <td>是否开启缓存</td>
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
            <th>组件</th>
            <th>事件名</th>
            <th>说明</th>
            <th>回调参数</th>
          </tr>
        </thead>
        <tbody>
          <tr>
            <td rowspan="2">aa-area-select</td>
            <td><code>update:modelValue</code></td>
            <td>当绑定值变化时触发</td>
            <td>新的值 (String)</td>
          </tr>
          <tr>
            <td><code>change</code></td>
            <td>当用户确认选定时触发</td>
            <td>组件绑定值 (String)</td>
          </tr>
          <tr>
            <td rowspan="3">aa-area-tree</td>
            <td><code>update:modelValue</code></td>
            <td>当绑定值变化时触发</td>
            <td>新的值 (String)</td>
          </tr>
          <tr>
            <td><code>change</code></td>
            <td>当节点点击时触发</td>
            <td>区域编码 (String)</td>
          </tr>
          <tr>
            <td><code>node-click</code></td>
            <td>当节点点击时触发</td>
            <td>(data: SysArea, node: Node)</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue';
import { ElMessage } from 'element-plus';
import { CopyDocument, Menu, Close } from '@element-plus/icons-vue';

// ==================== aa-area-select 示例数据 ====================
const selectNationwide = ref('');
const selectFoshan = ref('');
const selectNoRoot = ref('');
const selectFilterable = ref('');
const selectOnlyLeaf = ref('');
const selectCacheOn = ref('');
const selectCacheOff = ref('');
const selectDisabled = ref('440600,440605');
const selectHeight = ref('');

// ==================== aa-area-tree 示例数据 ====================
const treeBasic = ref('');
const treeExpand = ref('');
const treeFilter = ref('');
const treeMethod = ref('');
const areaTreeRef = ref();

// ==================== aa-area-view 示例数据 ====================
const viewBasic = ref('440600,440605,440605001');
const viewSplit1 = ref('440600,440605,440605001');
const viewSplit2 = ref('440600,440605,440605001');
const viewSplit3 = ref('440600,440605,440605001');

// 表格数据
const tableData = ref([
  { name: '张三', areaCode: '440600,440605,440605001' },
  { name: '李四', areaCode: '440600,440604,440604001' },
  { name: '王五', areaCode: '440600,440603,440603001' },
]);

// ==================== 导航相关 ====================
const navVisible = ref(true);
const activeSection = ref('area-select');

const navItems = [
  { id: 'area-select', label: '级联选择' },
  { id: 'area-tree', label: '树形选择' },
  { id: 'area-view', label: '展示组件' },
  { id: 'select-props', label: '级联选择属性' },
  { id: 'tree-props', label: '树形选择属性' },
  { id: 'view-props', label: '展示组件属性' },
  { id: 'events', label: '事件说明' }
];

// ==================== aa-area-select 事件处理 ====================
const handleSelectNationwideChange = (value: string) => {
  console.log('全国选择变化:', value);
};

const handleSelectFoshanChange = (value: string) => {
  console.log('佛山市选择变化:', value);
};

const handleSelectNoRootChange = (value: string) => {
  console.log('不显示根节点选择变化:', value);
};

const handleSelectFilterableChange = (value: string) => {
  console.log('可搜索选择变化:', value);
};

const handleSelectOnlyLeafChange = (value: string) => {
  console.log('任意节点选择变化:', value);
};

const handleSelectCacheOnChange = (value: string) => {
  console.log('缓存开启选择变化:', value);
};

const handleSelectCacheOffChange = (value: string) => {
  console.log('缓存关闭选择变化:', value);
};

const handleSelectHeightChange = (value: string) => {
  console.log('自定义高度选择变化:', value);
};

// ==================== aa-area-tree 事件处理 ====================
const handleTreeBasicClick = (data: any, node: any) => {
  console.log('基础树点击:', data, node);
};

const handleTreeExpandClick = (data: any, node: any) => {
  console.log('展开树点击:', data, node);
};

const handleTreeFilterClick = (data: any, node: any) => {
  console.log('过滤树点击:', data, node);
};

const handleTreeMethodClick = (data: any, node: any) => {
  console.log('方法树点击:', data, node);
};

// 通过 ref 调用方法
const filterTree = () => {
  areaTreeRef.value?.filter('禅城');
  ElMessage.success('已过滤包含"禅城"的节点');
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

const handleScroll = () => {
  const sections = [
    'area-select',
    'area-tree',
    'area-view',
    'select-props',
    'tree-props',
    'view-props',
    'events',
  ];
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
.area-demo {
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
</style>