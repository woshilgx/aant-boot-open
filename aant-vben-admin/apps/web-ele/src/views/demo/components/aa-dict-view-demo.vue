<template>
  <div class="dict-view-demo">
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
      <h1>aa-dict-view 字典展示组件</h1>
      <p class="description">用于在列表中展示字典值，支持标签和文本两种展示方式，支持多值显示（数组和分隔符字符串）和自定义颜色方案</p>
    </div>

    <div class="demo-section" id="usage">
      <h2>使用说明</h2>
      <p class="section-description">
        aa-dict-view 组件用于将字典值转换为对应的字典标签进行展示，支持标签和文本两种展示方式，
        支持多值显示（支持数组格式和分隔符字符串），支持自定义颜色方案和标签效果。
      </p>
      
      <div class="demo-block">
        <h3>基本用法</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <table class="demo-table">
              <thead>
                <tr>
                  <th>字典值</th>
                  <th>展示效果</th>
                  <th>说明</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td>1</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="success" effect="light">男</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>基本用法，将字典值"1"转换为标签"男"</td>
                </tr>
                <tr>
                  <td>2</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="info" effect="light">女</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>将字典值"2"转换为标签"女"</td>
                </tr>
                <tr>
                  <td>0</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="warning" effect="light">未知</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>将字典值"0"转换为标签"未知"</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="value-display">
            <strong>说明：</strong> 
            <span class="value-text">使用默认配置，dictType指向字典类型编码，value为需要转换的字典值</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code1')">
            <el-icon><DocumentCopy /></el-icon> 复制代码
          </button>
          <pre id="code1"><code>&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="1" 
/&gt;

&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="2" 
/&gt;

&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="0" 
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>多值显示 - 数组支持</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <table class="demo-table">
              <thead>
                <tr>
                  <th>字典值</th>
                  <th>展示效果</th>
                  <th>说明</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td>[1, 2]</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="success" effect="light">男</el-tag>
                        <el-tag class="dict-tag" type="info" effect="light">女</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>使用数组格式显示多个字典值</td>
                </tr>
                <tr>
                  <td>[0, 1, 2]</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="warning" effect="light">未知</el-tag>
                        <el-tag class="dict-tag" type="success" effect="light">男</el-tag>
                        <el-tag class="dict-tag" type="info" effect="light">女</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>使用数组格式显示三个字典值</td>
                </tr>
                <tr>
                  <td>[]</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="no-data-placeholder">-</span>
                    </div>
                  </td>
                  <td>空数组显示占位符</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="value-display">
            <strong>说明：</strong> 
            <span class="value-text">value属性现在支持数组格式，直接传入数组即可显示多个字典标签</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code2')">
            <el-icon><DocumentCopy /></el-icon> 复制代码
          </button>
          <pre id="code2"><code>&lt;!-- 数组格式多值显示 --&gt;
&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="[1, 2]" 
/&gt;

&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="[0, 1, 2]" 
/&gt;

&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="[]" 
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>多值显示 - 分隔符字符串</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <table class="demo-table">
              <thead>
                <tr>
                  <th>字典值</th>
                  <th>分隔符</th>
                  <th>展示效果</th>
                  <th>说明</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td>"1,2"</td>
                  <td>,</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="success" effect="light">男</el-tag>
                        <el-tag class="dict-tag" type="info" effect="light">女</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>使用逗号分隔的字符串</td>
                </tr>
                <tr>
                  <td>"1|2|0"</td>
                  <td>|</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="success" effect="light">男</el-tag>
                        <el-tag class="dict-tag" type="info" effect="light">女</el-tag>
                        <el-tag class="dict-tag" type="warning" effect="light">未知</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>使用竖线分隔的字符串</td>
                </tr>
                <tr>
                  <td>"1;2"</td>
                  <td>;</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="success" effect="light">男</el-tag>
                        <el-tag class="dict-tag" type="info" effect="light">女</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>使用分号分隔的字符串</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="value-display">
            <strong>说明：</strong> 
            <span class="value-text">value属性支持分隔符字符串，通过separator属性指定分隔符（默认逗号）</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code3')">
            <el-icon><DocumentCopy /></el-icon> 复制代码
          </button>
          <pre id="code3"><code>&lt;!-- 分隔符字符串多值显示 --&gt;
&lt;aa-dict-view 
  dictType="sys_user_sex" 
  value="1,2" 
  separator=","
/&gt;

&lt;aa-dict-view 
  dictType="sys_user_sex" 
  value="1|2|0" 
  separator="|"
/&gt;

&lt;aa-dict-view 
  dictType="sys_user_sex" 
  value="1;2" 
  separator=";"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>文本展示方式</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <table class="demo-table">
              <thead>
                <tr>
                  <th>字典值</th>
                  <th>展示效果</th>
                  <th>说明</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td>1</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="text-group">
                        <span class="dict-text">男</span>
                      </span>
                    </div>
                  </td>
                  <td>文本方式展示，将字典值"1"转换为文本"男"</td>
                </tr>
                <tr>
                  <td>[1,2]</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="text-group">
                        <span class="dict-text">男, 女</span>
                      </span>
                    </div>
                  </td>
                  <td>数组多值文本展示，使用默认分隔符</td>
                </tr>
                <tr>
                  <td>"1|2"</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="text-group">
                        <span class="dict-text">男 | 女</span>
                      </span>
                    </div>
                  </td>
                  <td>分隔符字符串文本展示，自定义分隔符</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="value-display">
            <strong>说明：</strong> 
            <span class="value-text">设置 type="text" 使用文本方式展示字典值，支持数组和分隔符字符串</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code4')">
            <el-icon><DocumentCopy /></el-icon> 复制代码
          </button>
          <pre id="code4"><code>&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="1" 
  type="text"
/&gt;

&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="[1,2]" 
  type="text"
/&gt;

&lt;aa-dict-view 
  dictType="sys_user_sex" 
  value="1|2" 
  type="text"
  separator="|"
  text-separator=" | "
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>自定义标签类型</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <table class="demo-table">
              <thead>
                <tr>
                  <th>标签类型</th>
                  <th>展示效果</th>
                  <th>说明</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td>success</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="success" effect="light">男</el-tag>
                        <el-tag class="dict-tag" type="success" effect="light">女</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>使用 success 类型标签（多值）</td>
                </tr>
                <tr>
                  <td>warning</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="warning" effect="light">男</el-tag>
                        <el-tag class="dict-tag" type="warning" effect="light">女</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>使用 warning 类型标签（多值）</td>
                </tr>
                <tr>
                  <td>danger</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="danger" effect="light">男</el-tag>
                        <el-tag class="dict-tag" type="danger" effect="light">女</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>使用 danger 类型标签（多值）</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="value-display">
            <strong>说明：</strong> 
            <span class="value-text">通过 tagType 属性指定标签类型，支持多值显示</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code5')">
            <el-icon><DocumentCopy /></el-icon> 复制代码
          </button>
          <pre id="code5"><code>&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="[1,2]" 
  tag-type="success"
/&gt;

&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="[1,2]" 
  tag-type="warning"
/&gt;

&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="[1,2]" 
  tag-type="danger"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>颜色方案</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <table class="demo-table">
              <thead>
                <tr>
                  <th>颜色方案</th>
                  <th>展示效果</th>
                  <th>说明</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td>fixed（固定）</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="success" effect="light">男</el-tag>
                        <el-tag class="dict-tag" type="success" effect="light">女</el-tag>
                        <el-tag class="dict-tag" type="success" effect="light">未知</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>所有标签使用相同的颜色</td>
                </tr>
                <tr>
                  <td>sequential（顺序）</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="success" effect="light">男</el-tag>
                        <el-tag class="dict-tag" type="warning" effect="light">女</el-tag>
                        <el-tag class="dict-tag" type="danger" effect="light">未知</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>标签按顺序使用不同颜色</td>
                </tr>
                <tr>
                  <td>random（随机）</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="info" effect="light">男</el-tag>
                        <el-tag class="dict-tag" type="danger" effect="light">女</el-tag>
                        <el-tag class="dict-tag" type="success" effect="light">未知</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>标签随机使用不同颜色</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="value-display">
            <strong>说明：</strong> 
            <span class="value-text">通过 colorScheme 属性设置颜色方案，支持 fixed、sequential、random，特别适用于多值显示</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code6')">
            <el-icon><DocumentCopy /></el-icon> 复制代码
          </button>
          <pre id="code6"><code>&lt;!-- 固定类型 --&gt;
&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="[1,2,0]" 
  color-scheme="fixed"
/&gt;

&lt;!-- 顺序类型（默认） --&gt;
&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="[1,2,0]" 
  color-scheme="sequential"
/&gt;

&lt;!-- 随机类型 --&gt;
&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="[1,2,0]" 
  color-scheme="random"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>自定义标签效果</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <table class="demo-table">
              <thead>
                <tr>
                  <th>效果类型</th>
                  <th>展示效果</th>
                  <th>说明</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td>light（浅色）</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="success" effect="light">男</el-tag>
                        <el-tag class="dict-tag" type="info" effect="light">女</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>浅色背景效果（默认）</td>
                </tr>
                <tr>
                  <td>dark（深色）</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="success" effect="dark">男</el-tag>
                        <el-tag class="dict-tag" type="info" effect="dark">女</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>深色背景效果</td>
                </tr>
                <tr>
                  <td>plain（朴素）</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="success" effect="plain">男</el-tag>
                        <el-tag class="dict-tag" type="info" effect="plain">女</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>朴素边框效果</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="value-display">
            <strong>说明：</strong> 
            <span class="value-text">通过 effect 属性设置标签效果，支持 light、dark、plain，适用于多值显示场景</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code7')">
            <el-icon><DocumentCopy /></el-icon> 复制代码
          </button>
          <pre id="code7"><code>&lt;!-- 浅色效果 --&gt;
&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="[1,2]" 
  effect="light"
/&gt;

&lt;!-- 深色效果 --&gt;
&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="[1,2]" 
  effect="dark"
/&gt;

&lt;!-- 朴素效果 --&gt;
&lt;aa-dict-view 
  dictType="sys_user_sex" 
  :value="[1,2]" 
  effect="plain"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block">
        <h3>在数据表格中的应用（支持多值）</h3>
        <div class="demo-content">
          <div style="width: 100%;">
            <table class="demo-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>姓名</th>
                  <th>角色</th>
                  <th>状态</th>
                  <th>权限</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td>1001</td>
                  <td>张三</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="success" effect="light">管理员</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="success" effect="light">正常</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="primary" effect="light">查询</el-tag>
                        <el-tag class="dict-tag" type="warning" effect="light">编辑</el-tag>
                      </span>
                    </div>
                  </td>
                </tr>
                <tr>
                  <td>1002</td>
                  <td>李四</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="info" effect="light">编辑</el-tag>
                        <el-tag class="dict-tag" type="warning" effect="light">审核</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="warning" effect="light">停用</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="primary" effect="light">查询</el-tag>
                      </span>
                    </div>
                  </td>
                </tr>
                <tr>
                  <td>1003</td>
                  <td>王五</td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="danger" effect="light">超级管理员</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="success" effect="light">正常</el-tag>
                      </span>
                    </div>
                  </td>
                  <td>
                    <div class="dict-view-container">
                      <span class="tag-group">
                        <el-tag class="dict-tag" type="primary" effect="light">查询</el-tag>
                        <el-tag class="dict-tag" type="warning" effect="light">编辑</el-tag>
                        <el-tag class="dict-tag" type="success" effect="light">删除</el-tag>
                        <el-tag class="dict-tag" type="danger" effect="light">管理</el-tag>
                      </span>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="value-display">
            <strong>说明：</strong> 
            <span class="value-text">在数据表格中使用 aa-dict-view 组件展示字典值对应的标签，支持多值显示（数组和分隔符字符串）</span>
          </div>
        </div>
        
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code8')">
            <el-icon><DocumentCopy /></el-icon> 复制代码
          </button>
          <pre id="code8"><code>&lt;el-table :data="userList"&gt;
  &lt;el-table-column prop="id" label="ID" width="80" /&gt;
  &lt;el-table-column prop="name" label="姓名" /&gt;
  &lt;el-table-column prop="roles" label="角色"&gt;
    &lt;template #default="scope"&gt;
      &lt;aa-dict-view 
        dictType="sys_user_role" 
        :value="scope.row.roles"  &lt;!-- 支持数组格式 --&gt;
        color-scheme="sequential"
      /&gt;
    &lt;/template&gt;
  &lt;/el-table-column&gt;
  &lt;el-table-column prop="status" label="状态"&gt;
    &lt;template #default="scope"&gt;
      &lt;aa-dict-view 
        dictType="sys_common_status" 
        :value="scope.row.status" 
      /&gt;
    &lt;/template&gt;
  &lt;/el-table-column&gt;
  &lt;el-table-column prop="permissions" label="权限"&gt;
    &lt;template #default="scope"&gt;
      &lt;aa-dict-view 
        dictType="sys_user_permission" 
        :value="scope.row.permissions"  &lt;!-- 支持数组格式 --&gt;
        color-scheme="random"
      /&gt;
    &lt;/template&gt;
  &lt;/el-table-column&gt;
&lt;/el-table&gt;</code></pre>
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
            <td>字典类型编码</td>
            <td>String</td>
            <td>-</td>
            <td>-</td>
          </tr>
          <tr>
            <td><code>value</code></td>
            <td>需要转换的字典值，支持字符串、数字或数组</td>
            <td>String | Number | Array</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>type</code></td>
            <td>显示方式</td>
            <td>String</td>
            <td>tag / text</td>
            <td>tag</td>
          </tr>
          <tr>
            <td><code>tagType</code></td>
            <td>标签类型（当 type="tag" 时生效）</td>
            <td>String</td>
            <td>success / info / warning / danger</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>effect</code></td>
            <td>标签效果（当 type="tag" 时生效）</td>
            <td>String</td>
            <td>dark / light / plain</td>
            <td>light</td>
          </tr>
          <tr>
            <td><code>colorScheme</code></td>
            <td>颜色方案（当 type="tag" 且多值时生效）</td>
            <td>String</td>
            <td>fixed / sequential / random</td>
            <td>sequential</td>
          </tr>
          <tr>
            <td><code>separator</code></td>
            <td>多值分隔符（当 value 为字符串时）</td>
            <td>String</td>
            <td>-</td>
            <td>','</td>
          </tr>
          <tr>
            <td><code>textSeparator</code></td>
            <td>文本显示时的分隔符（当 type="text" 时）</td>
            <td>String</td>
            <td>-</td>
            <td>', '</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElIcon } from 'element-plus'
import { DocumentCopy, Menu, Close } from '@element-plus/icons-vue'

// ==================== 导航相关 ====================
const navVisible = ref(true);
const activeSection = ref('usage');

const navItems = [
  { id: 'usage', label: '使用说明' },
  { id: 'props', label: '属性说明' }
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
  const sections = ['usage', 'props'];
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
.dict-view-demo {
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

.demo-table {
  margin-top: 20px;
  border-collapse: collapse;
  width: 100%;
  background: #f8f9fa;
  border-radius: 8px;
  overflow: hidden;
}

.demo-table th, .demo-table td {
  border: 1px solid #e1e4e8;
  padding: 12px 15px;
  text-align: left;
}

.demo-table th {
  background: #e9ecef;
  color: #2c3e50;
  font-weight: 600;
}

.demo-table tr:nth-child(even) {
  background-color: #f8f9fa;
}

.demo-table tr:hover {
  background-color: #edf2f7;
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

.tag-group {
  display: inline-flex;
  flex-wrap: wrap;
  gap: 6px;
}

.dict-tag {
  transition: all 0.2s ease;
  cursor: default;
}

.dict-tag:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.text-group {
  display: inline-flex;
  flex-wrap: wrap;
  gap: 4px;
}

.dict-text {
  white-space: nowrap;
}

.no-data-placeholder {
  color: #c0c4cc;
  font-style: italic;
}
</style>