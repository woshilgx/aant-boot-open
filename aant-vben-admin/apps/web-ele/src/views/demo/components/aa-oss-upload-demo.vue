<template>
  <div class="aa-oss-upload-demo">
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
          <!-- 一级导航（可折叠） -->
          <div
            v-for="item in navItems"
            :key="item.id"
            class="nav-group"
          >
            <!-- 一级标题 -->
            <div
              class="nav-item parent-item"
              :class="{
                'active': activeSection === item.id,
                'has-children': item.children && item.children.length > 0
              }"
              @click="toggleNavGroup(item)"
            >
              <div class="nav-item-content">
                <span>{{ item.label }}</span>
                <el-icon
                  v-if="item.children && item.children.length > 0"
                  class="expand-icon"
                  :class="{ 'expanded': item.expanded }"
                >
                  <ArrowRight />
                </el-icon>
              </div>
            </div>

            <!-- 二级导航（子项） -->
            <div v-if="item.children && item.children.length > 0" class="nav-children" v-show="item.expanded">
              <a
                v-for="child in item.children"
                :key="child.id"
                :class="{ 'active': activeSection === child.id }"
                @click.prevent="scrollToSection(child.id)"
                class="nav-item child-item"
              >
                <span>{{ child.label }}</span>
              </a>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 标题区 -->
    <div class="header">
      <h1>AaOssUpload OSS文件上传组件</h1>
      <p class="description">
        基于Element Plus二次封装的纯文件上传组件，支持分片上传、快速上传（秒传）、进度追踪、暂停/继续/重试、
        文件类型限制、文件大小限制、访问级别控制等功能。固定上传到默认文件夹，简化上传流程。
      </p>
    </div>

    <!-- 使用说明 -->
    <div class="demo-section" id="basic">
      <h2>基础使用</h2>
      <p class="section-description">
        组件专注于文件上传功能，不支持从文件库选择已有文件。上传的文件自动保存到当前用户的默认文件夹中。
        支持单文件和多文件上传模式，返回文件ID或文件ID数组。
      </p>

      <!-- 单文件上传 -->
      <div class="demo-block" id="single-upload">
        <h3>单文件上传</h3>
        <p class="section-description">
          <strong>📌 典型场景：</strong>用户头像上传、单个附件上传
        </p>

        <div class="demo-content">
          <aa-oss-upload
            v-model="singleUploadValue"
            allowed-types="image"
            :max-size="5"
            :multiple="false"
            tip-text="支持 jpg、png、gif 格式，文件大小不超过 5MB"
            @success="handleSingleSuccess"
            @error="handleError"
          />
        </div>

        <div class="value-display">
          <strong>当前值：</strong> <span class="value-text">{{ singleUploadValue || '未上传' }}</span>
        </div>
        <div class="value-display" v-if="singleUploadData">
          <strong>上传文件数据：</strong> <span class="value-text">{{ JSON.stringify(singleUploadData) }}</span>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code1')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code1"><code>&lt;aa-oss-upload
  v-model="fileId"
  allowed-types="image"
  :max-size="5"
  :multiple="false"
  tip-text="支持 jpg、png、gif 格式，文件大小不超过 5MB"
  @success="handleSuccess"
  @error="handleError"
/&gt;</code></pre>
        </div>
      </div>

      <!-- 多文件上传 -->
      <div class="demo-block" id="multi-upload">
        <h3>多文件上传</h3>
        <p class="section-description">
          <strong>📌 典型场景：</strong>批量上传相册图片、批量上传附件
        </p>

        <div class="demo-content">
          <aa-oss-upload
            v-model="multiUploadValue"
            allowed-types="image"
            :max-size="10"
            :multiple="true"
            :max-count="9"
            tip-text="支持上传图片，最多9张，每张不超过10MB"
            @complete="handleMultiComplete"
          />
        </div>

        <div class="value-display">
          <strong>当前值：</strong> <span class="value-text">{{ multiUploadValue.length > 0 ? multiUploadValue.join(', ') : '未上传' }}</span>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code2')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code2"><code>&lt;aa-oss-upload
  v-model="fileIds"
  allowed-types="image"
  :max-size="10"
  :multiple="true"
  :max-count="9"
  tip-text="支持上传图片，最多9张，每张不超过10MB"
  @complete="handleComplete"
/&gt;</code></pre>
        </div>
      </div>

      <!-- 自动上传模式 -->
      <div class="demo-block" id="auto-upload">
        <h3>自动上传模式</h3>
        <p class="section-description">
          <strong>📌 典型场景：</strong>快速上传单个附件，选择文件后立即上传
        </p>

        <div class="demo-content">
          <aa-oss-upload
            v-model="autoUploadValue"
            :auto-upload="true"
            allowed-types="document"
            :max-size="20"
            :multiple="false"
            tip-text="选择文件后自动开始上传"
            @success="handleAutoSuccess"
          />
        </div>

        <div class="value-display">
          <strong>当前值：</strong> <span class="value-text">{{ autoUploadValue || '未上传' }}</span>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code3')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code3"><code>&lt;aa-oss-upload
  v-model="fileId"
  :auto-upload="true"
  allowed-types="document"
  :max-size="20"
  :multiple="false"
  tip-text="选择文件后自动开始上传"
  @success="handleSuccess"
/&gt;</code></pre>
        </div>
      </div>
    </div>

    <!-- 文件限制 -->
    <div class="demo-section" id="limits">
      <h2>文件限制</h2>
      <p class="section-description">
        组件支持文件类型限制和文件大小限制，可单独使用或组合使用。
        限制会在上传前校验，不符合条件的文件会被拒绝并提示错误信息。
      </p>

      <!-- 文件类型限制 -->
      <div class="demo-block" id="type-limit">
        <h3>文件类型限制（allowedTypes）</h3>
        <p class="section-description">
          <strong>📌 使用场景：</strong>业务表单中需要限制用户只能上传特定类型的文件
        </p>

        <div class="demo-content">
          <aa-oss-upload
            v-model="typeLimitValue"
            allowed-types="image"
            :multiple="false"
            tip-text="只允许上传图片文件（jpg、png、gif、webp等）"
          />
        </div>

        <div class="value-display">
          <strong>当前值：</strong> <span class="value-text">{{ typeLimitValue || '未上传' }}</span>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code4')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code4"><code>&lt;!-- 方式1：使用大类代码（推荐） --&gt;
&lt;aa-oss-upload
  v-model="fileId"
  allowed-types="image"
  tip-text="只允许上传图片文件"
/&gt;

&lt;!-- 方式2：使用具体扩展名（不带点） --&gt;
&lt;aa-oss-upload
  v-model="fileId"
  allowed-types="jpg,png,pdf"
  tip-text="只允许上传 jpg、png、pdf 文件"
/&gt;

&lt;!-- 方式3：混合使用（大类 + 扩展名） --&gt;
&lt;aa-oss-upload
  v-model="fileId"
  allowed-types="image,pdf"
  tip-text="允许上传所有图片和PDF文件"
/&gt;</code></pre>
        </div>
      </div>

      <!-- 文件大小限制 -->
      <div class="demo-block" id="size-limit">
        <h3>文件大小限制（maxSize）</h3>
        <p class="section-description">
          <strong>📌 使用场景：</strong>防止用户上传过大的文件，节省服务器存储空间
        </p>

        <div class="demo-content">
          <aa-oss-upload
            v-model="sizeLimitValue"
            :max-size="10"
            :multiple="false"
            tip-text="单个文件大小不能超过 10MB"
          />
        </div>

        <div class="value-display">
          <strong>当前值：</strong> <span class="value-text">{{ sizeLimitValue || '未上传' }}</span>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code5')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code5"><code>&lt;aa-oss-upload
  v-model="fileId"
  :max-size="10"
  tip-text="单个文件大小不能超过 10MB"
/&gt;

/*
 * maxSize 参数说明：
 * - 单位：MB（兆字节）
 * - 0 或不传：不限制文件大小
 * - 10：限制单个文件大小 ≤ 10MB
 * - 验证时机：上传前校验，超出时提示"文件大小不能超过 10MB"
 */</code></pre>
        </div>
      </div>

      <!-- 类型+大小双重限制 -->
      <div class="demo-block" id="double-limit">
        <h3>类型+大小双重限制</h3>
        <p class="section-description">
          <strong>📌 使用场景：</strong>同时限制文件类型和大小，提高数据安全性
        </p>

        <div class="demo-content">
          <aa-oss-upload
            v-model="doubleLimitValue"
            allowed-types="document"
            :max-size="5"
            :multiple="false"
            tip-text="只允许上传 pdf、doc、docx 格式，且文件大小不超过 5MB"
          />
        </div>

        <div class="value-display">
          <strong>当前值：</strong> <span class="value-text">{{ doubleLimitValue || '未上传' }}</span>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code6')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code6"><code>&lt;aa-oss-upload
  v-model="fileId"
  allowed-types="document"
  :max-size="5"
  :multiple="false"
  tip-text="只允许上传 pdf、doc、docx 格式，且文件大小不超过 5MB"
/&gt;</code></pre>
        </div>
      </div>
    </div>

    <!-- 高级功能 -->
    <div class="demo-section" id="advanced">
      <h2>高级功能</h2>
      <p class="section-description">
        组件支持大文件分片上传、访问级别控制、快速上传（秒传）等高级功能，
        满足复杂的业务场景需求。
      </p>

      <!-- 分片上传 -->
      <div class="demo-block" id="chunk-upload">
        <h3>大文件分片上传</h3>
        <p class="section-description">
          <strong>📌 典型场景：</strong>上传大视频文件、大压缩包
        </p>

        <div class="feature-list">
          <ul>
            <li>✅ <strong>自动分片</strong>：文件超过阈值（默认20MB）自动启用分片上传</li>
            <li>✅ <strong>暂停/继续</strong>：上传过程中可暂停和继续</li>
            <li>✅ <strong>断点续传</strong>：支持网络中断后继续上传</li>
            <li>✅ <strong>实时进度</strong>：显示上传进度和上传速度</li>
            <li>✅ <strong>失败重试</strong>：上传失败可重试，无需重新上传</li>
          </ul>
        </div>

        <div class="demo-content">
          <aa-oss-upload
            v-model="chunkUploadValue"
            :allowed-types="['.zip', '.rar', '.7z']"
            :max-size="500"
            :chunk-threshold="20"
            :multiple="false"
            tip-text="支持上传压缩包，最大500MB，超过20MB自动分片上传"
            @success="handleChunkSuccess"
          />
        </div>

        <div class="value-display">
          <strong>当前值：</strong> <span class="value-text">{{ chunkUploadValue || '未上传' }}</span>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code7')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code7"><code>&lt;aa-oss-upload
  v-model="fileId"
  :allowed-types="['.zip', '.rar']"
  :max-size="500"
  :chunk-threshold="20"
  tip-text="支持上传压缩包，最大500MB，超过20MB自动分片上传"
  @success="handleSuccess"
/&gt;

/*
 * chunkThreshold 参数说明：
 * - 单位：MB（兆字节）
 * - 默认值：20MB
 * - 作用：文件大小超过此值时启用分片上传
 * - 分片大小：5MB/片（内部固定）
 * - 优势：
 *   1. 大文件分块上传，提高成功率
 *   2. 支持断点续传
 *   3. 实时显示进度和速度
 *   4. 可暂停、继续、重试
 */</code></pre>
        </div>
      </div>

      <!-- 访问级别控制 -->
      <div class="demo-block" id="access-level">
        <h3>访问级别控制</h3>
        <p class="section-description">
          <strong>📌 典型场景：</strong>上传公开文件或私有文件
        </p>

        <div class="feature-list">
          <ul>
            <li>✅ <strong>PUBLIC</strong>：公开文件，可直接访问，无需验证</li>
            <li>✅ <strong>PRIVATE</strong>：私有文件，需要Token验证才能访问</li>
            <li>✅ <strong>灵活控制</strong>：可固定访问级别或让用户选择</li>
          </ul>
        </div>

        <div class="demo-content">
          <h4>固定访问级别（默认PRIVATE）</h4>
          <aa-oss-upload
            v-model="accessLevelFixedValue"
            :default-access-level="'PRIVATE'"
            :show-access-level="false"
            :multiple="false"
            tip-text="上传私有文件"
          />

          <h4 style="margin-top: 20px;">用户选择访问级别</h4>
          <aa-oss-upload
            v-model="accessLevelSelectValue"
            :show-access-level="true"
            :multiple="false"
            tip-text="用户可选择文件的访问级别"
          />
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code8')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code8"><code>&lt;!-- 固定为私有文件 --&gt;
&lt;aa-oss-upload
  v-model="fileId"
  :default-access-level="'PRIVATE'"
  :show-access-level="false"
/&gt;

&lt;!-- 用户选择访问级别 --&gt;
&lt;aa-oss-upload
  v-model="fileId"
  :show-access-level="true"
/&gt;</code></pre>
        </div>
      </div>

      <!-- 快速上传（秒传） -->
      <div class="demo-block" id="fast-upload">
        <h3>快速上传（秒传）</h3>
        <p class="section-description">
          <strong>📌 功能说明：</strong>通过MD5值检测文件是否已存在，存在则秒传
        </p>

        <div class="feature-list">
          <ul>
            <li>⚡ <strong>MD5计算</strong>：选择文件后自动计算文件MD5值</li>
            <li>⚡ <strong>文件检测</strong>：检查服务器是否已存在相同文件</li>
            <li>⚡ <strong>秒传成功</strong>：文件已存在，立即返回成功，无需重新上传</li>
            <li>⚡ <strong>智能标识</strong>：秒传的文件会显示⚡闪电图标</li>
            <li>⚡ <strong>节省带宽</strong>：避免重复上传相同文件</li>
          </ul>
        </div>

        <div class="demo-content">
          <aa-oss-upload
            v-model="fastUploadValue"
            :multiple="false"
            tip-text="上传文件时自动检测，重复文件秒传"
            @success="handleFastSuccess"
          />
        </div>

        <div class="value-display">
          <strong>当前值：</strong> <span class="value-text">{{ fastUploadValue || '未上传' }}</span>
        </div>

        <div class="value-display">
          <strong>上传流程：</strong>
          <span class="value-text">选择文件 → 计算MD5 → 检查文件 → 秒传/普通上传</span>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code9')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code9"><code>&lt;aa-oss-upload
  v-model="fileId"
  tip-text="上传文件时自动检测，重复文件秒传"
  @success="handleSuccess"
/&gt;

/*
 * 快速上传说明：
 * 1. 选择文件后，组件自动计算文件MD5值
 * 2. 调用后端API检查文件是否已存在（checkFileExists）
 * 3. 如果文件已存在，直接关联文件记录，无需上传
 * 4. 如果文件不存在，执行普通上传流程
 * 5. 秒传的文件会在列表中显示⚡闪电图标
 *
 * 优势：
 * - 避免重复上传，节省服务器存储空间
 * - 秒传速度极快，用户体验更好
 * - 减少网络带宽消耗
 */</code></pre>
        </div>
      </div>
    </div>

    <!-- 属性说明 -->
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
            <td>绑定值，单选为文件ID(String)，多选为文件ID数组(Array)</td>
            <td>String | Array</td>
            <td>-</td>
            <td>-</td>
          </tr>
          <tr>
            <td><code>multiple</code></td>
            <td>是否支持多文件上传</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>maxCount</code></td>
            <td>最大上传数量</td>
            <td>Number</td>
            <td>-</td>
            <td>5</td>
          </tr>
          <tr>
            <td><code>allowedTypes</code></td>
            <td>允许的文件类型列表，如 ['image/*', '.pdf']</td>
            <td>Array</td>
            <td>-</td>
            <td>[]</td>
          </tr>
          <tr>
            <td><code>maxSize</code></td>
            <td>单文件最大大小（MB），0表示不限制</td>
            <td>Number</td>
            <td>-</td>
            <td>0</td>
          </tr>
          <tr>
            <td><code>chunkThreshold</code></td>
            <td>分片上传阈值（MB），超过此大小使用分片上传</td>
            <td>Number</td>
            <td>-</td>
            <td>20</td>
          </tr>
          <tr>
            <td><code>defaultAccessLevel</code></td>
            <td>默认访问级别</td>
            <td>String</td>
            <td>'PUBLIC' / 'PRIVATE'</td>
            <td>'PRIVATE'</td>
          </tr>
          <tr>
            <td><code>showAccessLevel</code></td>
            <td>是否显示访问级别选择器</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>drag</code></td>
            <td>是否显示拖拽区域</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>true</td>
          </tr>
          <tr>
            <td><code>uploadButtonText</code></td>
            <td>上传按钮文本</td>
            <td>String</td>
            <td>-</td>
            <td>'将文件拖到此处，或<em>点击上传</em>'</td>
          </tr>
          <tr>
            <td><code>tipText</code></td>
            <td>提示文本</td>
            <td>String</td>
            <td>-</td>
            <td>''</td>
          </tr>
          <tr>
            <td><code>autoUpload</code></td>
            <td>是否自动上传（选择文件后立即上传）</td>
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
        </tbody>
      </table>
    </div>

    <!-- 事件说明 -->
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
            <td><code>success</code></td>
            <td>单个文件上传成功时触发</td>
            <td>文件对象 (OssV2Object)</td>
          </tr>
          <tr>
            <td><code>error</code></td>
            <td>文件上传失败时触发</td>
            <td>错误对象 (Error), 文件对象 (File)</td>
          </tr>
          <tr>
            <td><code>change</code></td>
            <td>文件列表变化时触发</td>
            <td>文件列表 (UploadFileWithProgress[])</td>
          </tr>
          <tr>
            <td><code>complete</code></td>
            <td>所有文件上传完成时触发</td>
            <td>上传成功的文件列表 (OssV2Object[])</td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 暴露的方法 -->
    <div class="demo-section" id="methods">
      <h2>暴露的方法</h2>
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
            <td><code>submitUpload</code></td>
            <td>手动触发上传（autoUpload=false时使用）</td>
            <td>-</td>
            <td>Promise&lt;void&gt;</td>
          </tr>
          <tr>
            <td><code>clearFiles</code></td>
            <td>清空文件列表</td>
            <td>-</td>
            <td>void</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, reactive } from 'vue';
import { ElMessage } from 'element-plus';
import { CopyDocument, Menu, Close, ArrowRight } from '@element-plus/icons-vue';
import AaOssUpload from '#/components/aa/aa-oss-upload/aa-oss-upload.vue';
import type { OssV2ObjectApiModel } from '#/api/ossV2/object';

// ========== 响应式数据 ==========

// 基础使用
const singleUploadValue = ref('');
const singleUploadData = ref<OssV2ObjectApiModel.OssV2Object | null>(null);

const multiUploadValue = ref<string[]>([]);

const autoUploadValue = ref('');

// 文件限制
const typeLimitValue = ref('');
const sizeLimitValue = ref('');
const doubleLimitValue = ref('');

// 高级功能
const chunkUploadValue = ref('');
const accessLevelFixedValue = ref('');
const accessLevelSelectValue = ref('');
const fastUploadValue = ref('');

// ========== 导航相关 ==========
const navVisible = ref(true);
const activeSection = ref('basic');

// 二级导航数据结构
interface NavItem {
  id: string;
  label: string;
  expanded: boolean;
  children?: NavChildItem[];
}

interface NavChildItem {
  id: string;
  label: string;
}

const navItems = reactive<NavItem[]>([
  {
    id: 'basic',
    label: '基础使用',
    expanded: true,
    children: [
      { id: 'single-upload', label: '单文件上传' },
      { id: 'multi-upload', label: '多文件上传' },
      { id: 'auto-upload', label: '自动上传模式' }
    ]
  },
  {
    id: 'limits',
    label: '文件限制',
    expanded: false,
    children: [
      { id: 'type-limit', label: '文件类型限制' },
      { id: 'size-limit', label: '文件大小限制' },
      { id: 'double-limit', label: '类型+大小双重限制' }
    ]
  },
  {
    id: 'advanced',
    label: '高级功能',
    expanded: false,
    children: [
      { id: 'chunk-upload', label: '大文件分片上传' },
      { id: 'access-level', label: '访问级别控制' },
      { id: 'fast-upload', label: '快速上传（秒传）' }
    ]
  },
  {
    id: 'props',
    label: '属性说明',
    expanded: false,
    children: []
  },
  {
    id: 'events',
    label: '事件说明',
    expanded: false,
    children: []
  },
  {
    id: 'methods',
    label: '暴露的方法',
    expanded: false,
    children: []
  }
]);

// ========== 事件处理函数 ==========

// 单文件上传成功
const handleSingleSuccess = (file: OssV2ObjectApiModel.OssV2Object) => {
  console.log('单文件上传成功:', file);
  singleUploadData.value = file;
  ElMessage.success('文件上传成功！');
};

// 多文件上传完成
const handleMultiComplete = (results: OssV2ObjectApiModel.OssV2Object[]) => {
  console.log('多文件上传完成:', results);
  ElMessage.success(`成功上传 ${results.length} 个文件！`);
};

// 自动上传成功
const handleAutoSuccess = (file: OssV2ObjectApiModel.OssV2Object) => {
  console.log('自动上传成功:', file);
  ElMessage.success('文件上传成功！');
};

// 分片上传成功
const handleChunkSuccess = (file: OssV2ObjectApiModel.OssV2Object) => {
  console.log('分片上传成功:', file);
  ElMessage.success('大文件上传成功！');
};

// 快速上传成功
const handleFastSuccess = (file: OssV2ObjectApiModel.OssV2Object) => {
  console.log('快速上传成功:', file);
  ElMessage.success('文件上传成功！');
};

// 上传失败
const handleError = (error: Error, file: File) => {
  console.error('上传失败:', error, file);
  ElMessage.error(`文件 ${file.name} 上传失败: ${error.message}`);
};

// ========== 导航功能 ==========

// 切换导航组展开/折叠
const toggleNavGroup = (item: NavItem) => {
  if (item.children && item.children.length > 0) {
    item.expanded = !item.expanded;
  } else {
    scrollToSection(item.id);
  }
};

// 滚动到指定区块
const scrollToSection = (sectionId: string) => {
  const element = document.getElementById(sectionId);
  if (element) {
    const offsetTop = element.offsetTop - 20;
    window.scrollTo({
      top: offsetTop,
      behavior: 'smooth'
    });
    activeSection.value = sectionId;

    // 移动端点击后自动收起导航
    if (window.innerWidth < 768) {
      navVisible.value = false;
    }
  }
};

// ========== 代码复制功能 ==========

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

// ========== 滚动监听 ==========

const handleScroll = () => {
  const sections = ['basic', 'limits', 'advanced', 'props', 'events', 'methods'];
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

<style scoped lang="scss">
.aa-oss-upload-demo {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', Arial, sans-serif;
  color: #2c3e50;
  line-height: 1.6;
  position: relative;
}

/* ========== 快速导航样式 ========== */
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
  max-height: 500px;
  overflow-y: auto;
}

/* 导航组 */
.nav-group {
  margin-bottom: 4px;
}

/* 导航项基础样式 */
.nav-item {
  cursor: pointer;
  user-select: none;
}

/* 父级项（一级导航） */
.parent-item {
  font-weight: 600;
  padding: 10px 12px;
  border-radius: 6px;
  transition: all 0.3s;
}

.parent-item .nav-item-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 展开图标 */
.expand-icon {
  margin-left: auto;
  transition: transform 0.3s;
  font-size: 12px;
  color: #909399;
}

.expand-icon.expanded {
  transform: rotate(90deg);
}

/* 子级容器 */
.nav-children {
  padding-left: 20px;
  margin-top: 4px;
  border-left: 2px solid #e4e7ed;
  margin-left: 12px;
}

/* 子级项（二级导航） */
.child-item {
  font-size: 13px;
  padding: 8px 12px;
  display: block;
  color: #606266;
  text-decoration: none;
  border-radius: 4px;
  transition: all 0.3s;
}

.child-item:hover {
  background-color: #ecf5ff;
  color: #667eea;
}

.child-item.active {
  background-color: #ecf5ff;
  color: #667eea;
  font-weight: 500;
}

/* 父级项激活状态（当没有子级时） */
.parent-item:not(.has-children).active {
  background-color: #ecf5ff;
  color: #667eea;
}

/* 父级项悬停 */
.parent-item.has-children:hover {
  background-color: #f5f7fa;
}

/* ========== 标题区样式 ========== */
.header {
  text-align: center;
  margin-bottom: 50px;
  padding: 40px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: white;
  position: relative;
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.2);
}

.header h1 {
  font-size: 36px;
  font-weight: 600;
  margin-bottom: 15px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.description {
  font-size: 18px;
  opacity: 0.95;
  max-width: 800px;
  margin: 0 auto;
  line-height: 1.8;
}

/* ========== 演示区块样式 ========== */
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
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.08);
}

.demo-section h2 {
  font-size: 28px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #667eea;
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
  border-color: #c6e2ff;
  background: #f6f8fa;
}

.demo-block h3 {
  margin-top: 0;
  color: #2c3e50;
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px dashed #e1e4e8;
}

.demo-block h4 {
  color: #667eea;
  font-size: 16px;
  font-weight: 600;
  margin-top: 20px;
  margin-bottom: 10px;
}

.demo-content {
  margin-bottom: 20px;
  padding: 20px;
  background: white;
  border-radius: 8px;
  border: 1px solid #eef1f5;
}

.value-display {
  margin-top: 15px;
  padding: 12px 15px;
  background: #edf7ff;
  border-radius: 6px;
  font-size: 14px;
  border-left: 4px solid #667eea;
}

.value-text {
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  color: #667eea;
  background: #ecf5ff;
  padding: 2px 6px;
  border-radius: 4px;
  font-weight: 500;
}

/* ========== 特性列表样式 ========== */
.feature-list {
  margin: 15px 0;
  padding: 0;
}

.feature-list ul {
  margin: 0;
  padding-left: 20px;
}

.feature-list li {
  margin-bottom: 10px;
  color: #2c3e50;
  line-height: 1.6;
}

/* ========== 代码块样式 ========== */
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
  font-size: 13px;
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

/* 复制按钮样式 */
.copy-btn {
  position: absolute;
  top: 10px;
  right: 15px;
  background: #667eea;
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
  background: #764ba2;
}

/* ========== 表格样式 ========== */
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
  background: #ecf5ff;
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
  color: #667eea;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 13px;
}
</style>
