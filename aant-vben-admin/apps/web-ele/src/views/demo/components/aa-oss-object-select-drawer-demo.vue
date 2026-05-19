<template>
  <div class="oss-object-select-drawer-demo">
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

    <div class="header">
      <h1>OssObjectSelectDrawer OSS文件对象选择抽屉组件</h1>
      <p class="description">基于 Element Plus 和 VxeTable 二次封装，支持单选/多选文件对象，支持文件夹过滤、文件上传、访问级别控制等功能</p>
    </div>

    <div class="demo-section" id="usage">
      <h2>使用说明</h2>
      <p class="section-description">
        使用 v-model 进行双向绑定，组件支持单选和多选模式，返回文件对象ID或文件对象ID数组。
        选中后通过 handleRowChange 获取选择行数据，可用于异步或者选择的数据填充其他属性，
        如需求希望选择文件后，把文件对应的URL自动填充表单中，一般做法是选中后，
        通过文件ID再做一次获取文件对象的请求，来填充数据，这样显然多做了一次请求，
        并且增加了代码量，我们可以通过组件的 handleRowChange 函数把需要数据带到表单中，完成填充。
      </p>

      <div class="demo-block" id="readonly-scenario">
        <h3>只读模式使用场景</h3>
        <div class="demo-content">
          <p class="section-description">
            <strong>📌 典型场景：</strong>A用户上传简历附件 → B用户（HR）查看简历
          </p>
          <div class="scenario-steps">
            <div class="step-item">
              <div class="step-number">1</div>
              <div class="step-content">
                <strong>A用户上传附件</strong>
                <p>通过编辑模式上传简历文件（resume.pdf、id_card.jpg等）</p>
              </div>
            </div>
            <div class="step-item">
              <div class="step-number">2</div>
              <div class="step-content">
                <strong>保存到业务表</strong>
                <p>将文件ID保存到业务表（如 resume.attachment_ids = "id1,id2,id3"）</p>
              </div>
            </div>
            <div class="step-item">
              <div class="step-number">3</div>
              <div class="step-content">
                <strong>B用户查看简历</strong>
                <p>通过只读模式展示附件，支持图片预览和文件下载</p>
              </div>
            </div>
          </div>

          <div class="value-display">
            <strong>核心优势：</strong>
            <ul class="feature-list">
              <li>✅ <strong>自动适配</strong>：根据文件类型自动选择最佳展示方式（图片预览/文件列表）</li>
              <li>✅ <strong>访问控制</strong>：私有文件自动获取临时访问URL，安全可靠</li>
              <li>✅ <strong>一键集成</strong>：只需设置 <code>readonly="true"</code> 即可</li>
              <li>✅ <strong>灵活配置</strong>：支持 auto/image/list 三种展示类型</li>
            </ul>
          </div>
        </div>
      </div>

      <div class="demo-block" id="single-select">
        <h3>单选文件</h3>
        <div class="demo-content" >
			<div style="width: 50%;">
				<aa-oss-object-select-drawer
				  v-model="singleValue"
				  placeholder="请选择文件"
				  :multiple="false"
				  @row-change="handleRowChange"
				></aa-oss-object-select-drawer>
			</div>

          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ singleValue || '未选择' }}</span>
          </div>
          <div class="value-display" v-if="singleFileData">
            <strong>选中文件数据：</strong> <span class="value-text">{{ JSON.stringify(singleFileData) }}</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code1')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code1"><code>&lt;aa-oss-object-select-drawer
  v-model="singleValue"
  placeholder="请选择文件"
  :multiple="false"
  @row-change="handleRowChange"
&gt;&lt;/aa-oss-object-select-drawer&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block" id="multi-select">
        <h3>多选文件</h3>
        <div class="demo-content">
			<div style="width: 50%;">
				  <aa-oss-object-select-drawer
					v-model="multiValue"
					placeholder="请选择文件"
					:multiple="true"
					:max="5"
					access-level="PRIVATE"
					@row-change="handleMultiRowChange"
					@max-exceed="handleMaxExceed"
				  ></aa-oss-object-select-drawer>
		  </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ multiValue.length > 0 ? multiValue.join(', ') : '未选择' }}</span>
          </div>
          <div class="value-display" v-if="multiFileData.length > 0">
            <strong>选中文件数据：</strong> <span class="value-text">{{ JSON.stringify(multiFileData) }}</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code2')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code2"><code>&lt;aa-oss-object-select-drawer
  v-model="multiValue"
  placeholder="请选择文件"
  :multiple="true"
  :max="5"
  access-level="PRIVATE"
  @row-change="handleMultiRowChange"
  @max-exceed="handleMaxExceed"
&gt;&lt;/aa-oss-object-select-drawer&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block" id="no-folder">
        <h3>不显示文件夹树</h3>
        <div class="demo-content">
			<div style="width: 50%;">
				  <aa-oss-object-select-drawer
					v-model="noFolderValue"
					placeholder="请选择文件"
					:multiple="false"
					:show-folder="false"
					:show-upload="false"
					access-level="PUBLIC"
				  ></aa-oss-object-select-drawer>
			</div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ noFolderValue || '未选择' }}</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code3')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code3"><code>&lt;aa-oss-object-select-drawer
  v-model="noFolderValue"
  placeholder="请选择文件"
  :multiple="false"
  :show-folder="false"
  :show-upload="false"
  access-level="PUBLIC"
&gt;&lt;/aa-oss-object-select-drawer&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block" id="readonly-auto">
        <h3>只读模式 - 自动展示类型（auto）</h3>
        <div class="demo-content">
          <p>
            <strong>场景：</strong>B用户查看A用户上传的简历附件。<br>
            <strong>说明：</strong>组件自动判断文件类型，有图片显示图片预览+文件列表，全是文件显示列表。
          </p>
          <div style="width: 100%; padding: 20px; background: #f5f7fa; border-radius: 8px;">
            <aa-oss-object-select-drawer
              v-model="readonlyAutoValue"
              :readonly="true"
              :multiple="true"
              readonly-display-type="auto"
              access-level="PRIVATE"
            ></aa-oss-object-select-drawer>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ readonlyAutoValue || '未选择' }}</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code4')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code4"><code>&lt;!-- 自动模式：智能判断展示类型 --&gt;
&lt;aa-oss-object-select-drawer
  v-model="attachmentIds"
  :readonly="true"
  :multiple="true"
  readonly-display-type="auto"  &lt;!-- 可省略，默认值 --&gt;
  access-level="PRIVATE"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block" id="readonly-image">
        <h3>只读模式 - 图片预览模式（image）</h3>
        <div class="demo-content">
          <p>
            <strong>场景：</strong>产品图片展示。<br>
            <strong>说明：</strong>强制显示为图片网格预览，非图片文件显示默认图标。
          </p>
          <div style="width: 100%; padding: 20px; background: #f5f7fa; border-radius: 8px;">
            <aa-oss-object-select-drawer
              v-model="readonlyImageValue"
              :readonly="true"
              :multiple="true"
              readonly-display-type="image"
              access-level="PRIVATE"
            ></aa-oss-object-select-drawer>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ readonlyImageValue || '未选择' }}</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code4b')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code4b"><code>&lt;!-- 图片模式：强制显示图片网格预览 --&gt;
&lt;aa-oss-object-select-drawer
  v-model="imageIds"
  :readonly="true"
  :multiple="true"
  readonly-display-type="image"
  access-level="PRIVATE"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block" id="readonly-list">
        <h3>只读模式 - 文件列表模式（list）</h3>
        <div class="demo-content">
          <p>
            <strong>场景：</strong>合同附件列表展示。<br>
            <strong>说明：</strong>全部显示为文件列表，每行显示文件图标、名称、大小和下载按钮。
          </p>
          <div style="width: 100%; padding: 20px; background: #f5f7fa; border-radius: 8px;">
            <aa-oss-object-select-drawer
              v-model="readonlyListValue"
              :readonly="true"
              :multiple="true"
              readonly-display-type="list"
              access-level="PRIVATE"
            ></aa-oss-object-select-drawer>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ readonlyListValue || '未选择' }}</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code4c')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code4c"><code>&lt;!-- 列表模式：强制显示文件列表 --&gt;
&lt;aa-oss-object-select-drawer
  v-model="fileIds"
  :readonly="true"
  :multiple="true"
  readonly-display-type="list"
  access-level="PRIVATE"
/&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block" id="row-change">
        <h3>handleRowChange 使用示例</h3>
        <div class="demo-content">
          <p>通过 row-change 事件可以获取到完整的文件对象数据，用于填充表单的其他字段。</p>
          <div class="value-display">
            <strong>示例：</strong>
            <span class="value-text">当选择文件后，可以自动获取文件URL显示预览图</span>
          </div>
          <div style="margin-top: 15px;" v-if="previewUrl">
            <el-image
              :src="previewUrl"
              style="width: 100px; height: 100px;"
              fit="cover"
              :preview-src-list="[previewUrl]"
            />
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">使用示例</div>
          <button class="copy-btn" @click="copyCode('code5')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code5"><code>&lt;template&gt;
  &lt;div&gt;
    &lt;aa-oss-object-select-drawer
      v-model="form.fileId"
      placeholder="选择文件"
      :multiple="false"
      access-level="PUBLIC"
      @row-change="handleRowChange"
    /&gt;

    &lt;el-image
      v-if="previewUrl"
      :src="previewUrl"
      style="width: 100px; height: 100px;"
      :preview-src-list="[previewUrl]"
    /&gt;
  &lt;/div&gt;
&lt;/template&gt;

&lt;script setup lang="ts"&gt;
import { ref } from 'vue'
import { getAccessUrl } from '#/api/ossV2/object'

const form = ref({
  fileId: ''
})

const previewUrl = ref('')

const handleRowChange = async (fileData) => {
  console.log('选中的文件数据:', fileData)
  if (fileData && fileData.id) {
    // 获取文件访问URL
    const response = await getAccessUrl(fileData.id)
    previewUrl.value = response.data?.url || ''
  }
}
&lt;/script&gt;</code></pre>
        </div>
      </div>

      <div class="demo-block" id="form-submit">
        <h3>表单数据传递到后台</h3>
        <div class="demo-content">
          <p>将选中的文件数据通过表单提交到 DemoComponentsController 后台。</p>
          <el-form :model="submitForm" label-width="120px" class="demo-form">
            <el-form-item label="文件选择">
              <aa-oss-object-select-drawer
                v-model="submitForm.fileIds"
                placeholder="请选择文件"
                :multiple="true"
                :max="5"
                access-level="PRIVATE"
                @row-change="handleSubmitRowChange"
              ></aa-oss-object-select-drawer>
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
          <button class="copy-btn" @click="copyCode('code6')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code6"><code>// DemoComponents.java
@Data
@EqualsAndHashCode(callSuper = true)
public class DemoComponents extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 接收文件ID数组
    private List&lt;String&gt; fileIds;

    // 其他表单字段
    private String otherField;
}

// DemoComponentsController.java
@RestController
@RequestMapping("/demo/components")
public class DemoComponentsController extends BaseController {

    @PostMapping("/saveFileSelection")
    public AjaxResult saveFileSelection(@RequestBody DemoComponents demoComponents) {
        // 处理文件选择数据
        System.out.println("接收到的文件ID: " + demoComponents.getFileIds());
        System.out.println("其他字段: " + demoComponents.getOtherField());

        // 业务处理...

        return AjaxResult.success("保存成功");
    }
}</code></pre>
        </div>
      </div>

      <div class="demo-block" id="upload-new">
        <h3>上传新文件</h3>
        <div class="demo-content">
          <p>组件支持内置上传功能，可以直接上传文件到OSS。</p>
          <div class="value-display">
            <strong>功能：</strong>
            <span class="value-text">点击"上传文件"按钮，可以选择文件夹、设置访问级别，支持拖拽上传</span>
          </div>
        </div>

        <div class="code-block">
          <div class="code-title">开启上传功能</div>
          <button class="copy-btn" @click="copyCode('code7')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code7"><code>&lt;aa-oss-object-select-drawer
  v-model="fileIds"
  placeholder="请选择或上传文件"
  :multiple="true"
  :show-upload="true"
  :show-folder="true"
  access-level="PRIVATE"
&gt;&lt;/aa-oss-object-select-drawer&gt;

/*
 * 上传功能说明：
 * - show-upload: 控制是否显示上传按钮（默认true）
 * - show-folder: 控制是否显示文件夹树，用于选择上传目录
 * - 上传后自动刷新文件列表
 * - 支持 jpg, jpeg, png, gif, pdf, doc, docx, xls, xlsx, zip, rar 等格式
 * - 单文件最大100MB，批量最多5个文件
 */</code></pre>
        </div>
      </div>

      <div class="demo-block" id="file-type-limit">
        <h3>文件类型限制（allowedTypes）</h3>
        <div class="demo-content">
          <p class="section-description">
            <strong>📌 使用场景：</strong>业务表单中需要限制用户只能选择特定类型的文件。<br>
            <strong>💡 典型应用：</strong>
          </p>
          <ul class="feature-list">
            <li>🖼️ <strong>首页 Banner：</strong>只能选择图片格式（jpg, png, gif等）</li>
            <li>📄 <strong>文档附件：</strong>只能选择文档格式（pdf, doc, docx等）</li>
            <li>👤 <strong>头像上传：</strong>严格限制为几种常见图片格式</li>
          </ul>
        </div>

        <!-- 示例1：单选 - 只允许图片 + 大小限制 -->
        <div style="margin-bottom: 30px; padding: 20px; background: #f8f9fa; border-radius: 8px;">
          <h4 style="margin-top: 0; color: #2c3e50;">示例1：单选 - 首页 Banner（类型 + 大小双重限制）</h4>
          <div style="margin-bottom: 15px;">
            <aa-oss-object-select-drawer
              v-model="bannerImageValue"
              :allowed-types="['jpg', 'jpeg', 'png', 'gif', 'webp']"
              :max-size="5"
              :multiple="false"
              placeholder="请选择 Banner 图（图片格式，≤5MB）"
              access-level="PUBLIC"
            ></aa-oss-object-select-drawer>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ bannerImageValue || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>限制说明：</strong> <span class="value-text">只能选择 jpg, jpeg, png, gif, webp 格式，且文件大小 ≤ 5MB</span>
          </div>
        </div>

        <!-- 示例2：多选 - 只允许文档 + 大小限制 -->
        <div style="margin-bottom: 30px; padding: 20px; background: #f8f9fa; border-radius: 8px;">
          <h4 style="margin-top: 0; color: #2c3e50;">示例2：多选 - 文档附件（类型 + 大小双重限制）</h4>
          <div style="margin-bottom: 15px;">
            <aa-oss-object-select-drawer
              v-model="documentFilesValue"
              :allowed-types="['pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx']"
              :max-size="10"
              :multiple="true"
              :max="5"
              placeholder="请选择文档（文档格式，≤10MB）"
              access-level="PRIVATE"
            ></aa-oss-object-select-drawer>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ documentFilesValue.length > 0 ? documentFilesValue.join(', ') : '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>限制说明：</strong> <span class="value-text">只能选择 pdf, doc, docx, xls, xlsx, ppt, pptx 格式，且每个文件大小 ≤ 10MB</span>
          </div>
        </div>

        <!-- 示例3：使用大类代码 -->
        <div style="margin-bottom: 15px; padding: 20px; background: #f8f9fa; border-radius: 8px;">
          <h4 style="margin-top: 0; color: #2c3e50;">示例3：使用大类代码（允许所有图片类型）</h4>
          <div style="margin-bottom: 15px;">
            <aa-oss-object-select-drawer
              v-model="galleryImagesValue"
              :allowed-types="['image']"
              :multiple="true"
              :max="10"
              placeholder="请选择图片（使用大类代码）"
              access-level="PUBLIC"
            ></aa-oss-object-select-drawer>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ galleryImagesValue.length > 0 ? galleryImagesValue.join(', ') : '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>限制说明：</strong> <span class="value-text">使用 'image' 大类代码，自动展开为所有图片类型（jpg, jpeg, png, gif, bmp, webp, svg等）</span>
          </div>
        </div>

        <!-- 示例4：省略 access-level -->
        <div style="margin-bottom: 15px; padding: 20px; background: #f0f9ff; border-radius: 8px; border: 1px solid #bae6fd;">
          <h4 style="margin-top: 0; color: #0369a1;">示例4：省略 access-level（查询所有文件）</h4>
          <div style="margin-bottom: 15px;">
            <aa-oss-object-select-drawer
              v-model="allFilesValue"
              :allowed-types="['pdf']"
              :multiple="false"
              placeholder="请选择文件（查询 PUBLIC + PRIVATE 所有文件）"
            ></aa-oss-object-select-drawer>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ allFilesValue || '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>限制说明：</strong> <span class="value-text">省略 access-level 属性，默认查询所有文件（公开+私有），只限制文件类型为 PDF</span>
          </div>
        </div>

        <!-- 示例5：文件大小限制（单独展示） -->
        <div style="margin-bottom: 15px; padding: 20px; background: #fff7e6; border-radius: 8px; border: 1px solid #ffd591;">
          <h4 style="margin-top: 0; color: #d46b08;">示例5：文件大小限制（ maxSize ）</h4>
          <div style="margin-bottom: 15px;">
            <aa-oss-object-select-drawer
              v-model="sizeLimitedFileValue"
              :max-size="20"
              :multiple="true"
              :max="3"
              placeholder="请选择文件（每个文件≤20MB）"
            ></aa-oss-object-select-drawer>
          </div>
          <div class="value-display">
            <strong>当前值：</strong> <span class="value-text">{{ sizeLimitedFileValue.length > 0 ? sizeLimitedFileValue.join(', ') : '未选择' }}</span>
          </div>
          <div class="value-display">
            <strong>限制说明：</strong> <span class="value-text">不限制文件类型，但限制每个文件大小 ≤ 20MB</span>
          </div>
        </div>

        <!-- 代码示例 -->
        <div class="code-block">
          <div class="code-title">代码示例</div>
          <button class="copy-btn" @click="copyCode('code10')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code10"><code>&lt;!-- 示例1：单选 - 首页 Banner（类型 + 大小双重限制） --&gt;
&lt;aa-oss-object-select-drawer
  v-model="form.bannerImage"
  :allowed-types="['jpg', 'jpeg', 'png', 'gif', 'webp']"
  :max-size="5"
  :multiple="false"
  placeholder="请选择 Banner 图（图片格式，≤5MB）"
  access-level="PUBLIC"
/&gt;

&lt;!-- 示例2：多选 - 文档附件（类型 + 大小双重限制） --&gt;
&lt;aa-oss-object-select-drawer
  v-model="form.attachments"
  :allowed-types="['pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx']"
  :max-size="10"
  :multiple="true"
  :max="5"
  placeholder="请选择文档（文档格式，≤10MB）"
  access-level="PRIVATE"
/&gt;

&lt;!-- 示例3：使用大类代码（允许所有图片类型） --&gt;
&lt;aa-oss-object-select-drawer
  v-model="form.galleryImages"
  :allowed-types="['image']"
  :multiple="true"
  :max="10"
  placeholder="请选择图片（使用大类代码）"
  access-level="PUBLIC"
/&gt;

&lt;!-- 示例4：省略 access-level（查询所有文件） --&gt;
&lt;aa-oss-object-select-drawer
  v-model="form.file"
  :allowed-types="['pdf']"
  :multiple="false"
  placeholder="请选择文件（查询 PUBLIC + PRIVATE 所有文件）"
/&gt;

&lt;!-- 示例5：文件大小限制（单独展示） --&gt;
&lt;aa-oss-object-select-drawer
  v-model="form.files"
  :max-size="20"
  :multiple="true"
  :max="3"
  placeholder="请选择文件（每个文件≤20MB）"
/&gt;

/*
 * 文件限制参数说明：
 *
 * 【allowedTypes】文件类型限制
 *
 * 1. 不传或传空数组：
 *    :allowed-types="[]" 或不传此属性
 *    → 允许所有类型文件
 *
 * 2. 具体扩展名：
 *    :allowed-types="['jpg', 'png', 'pdf']"
 *    → 只允许这3种类型
 *
 * 3. 大类代码：
 *    :allowed-types="['image']"
 *    → 允许所有图片类型（自动展开为：jpg, jpeg, png, gif, bmp, webp, svg等）
 *    :allowed-types="['document']"
 *    → 允许所有文档类型（自动展开为：pdf, doc, docx, xls, xlsx等）
 *
 * 4. 混合使用：
 *    :allowed-types="['image', 'pdf']"
 *    → 允许所有图片 + PDF文件
 *
 * 5. 行为说明：
 *    - ✅ 查询时：显示所有文件（不做过滤）
 *    - ✅ 选择时：验证文件类型，不匹配时弹出提示
 *    - ✅ 友好提示：明确告知支持的文件类型
 *
 * 6. access-level 参数说明：
 *    - 省略 access-level（推荐）：
 *      → 查询所有文件（PUBLIC + PRIVATE）
 *    - :access-level="'PUBLIC'"
 *      → 只查询公开文件
 *    - :access-level="'PRIVATE'"
 *      → 只查询私有文件
 *
 * 【maxSize】文件大小限制
 *
 * 1. 不传或传 0：
 *    :max-size="0" 或不传此属性
 *    → 不限制文件大小
 *
 * 2. 限制大小（单位：MB）：
 *    :max-size="5"
 *    → 限制单个文件大小 ≤ 5MB
 *    :max-size="10"
 *    → 限制单个文件大小 ≤ 10MB
 *
 * 3. 验证时机：
 *    - ✅ 查询时：显示所有文件（不做过滤）
 *    - ✅ 选择时：验证文件大小，超出时弹出提示
 *    - ✅ 友好提示：显示"文件大小超出限制（8.5MB > 5MB）"
 *
 * 4. 与 allowedTypes 配合使用：
 *    - 验证优先级：类型 → 大小 → 数量（max）
 *    - 类型不匹配时优先提示类型错误
 *    - 大小超出时提示具体超出量
 *
 * 5. 典型应用场景：
 *    - 首页 Banner：:max-size="5"（限制5MB）
 *    - 头像上传：:max-size="2"（限制2MB）
 *    - 文档附件：:max-size="10"（限制10MB）
 *    - 视频文件：:max-size="100"（限制100MB）
 */</code></pre>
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
            <td>绑定值，单选为文件ID(String)，多选为文件ID数组(Array)</td>
            <td>String | Array</td>
            <td>-</td>
            <td>-</td>
          </tr>
          <tr>
            <td><code>placeholder</code></td>
            <td>占位文本</td>
            <td>String</td>
            <td>-</td>
            <td>'请选择文件'</td>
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
            <td><code>readonly</code></td>
            <td>是否只读模式（只能查看，不能修改）</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>false</td>
          </tr>
          <tr>
            <td><code>readonlyDisplayType</code></td>
            <td>只读模式展示类型（auto=自动判断，image=图片预览，list=文件列表）</td>
            <td>String</td>
            <td>'auto' / 'image' / 'list'</td>
            <td>'auto'</td>
          </tr>
          <tr>
            <td><code>max</code></td>
            <td>多选时最大选择数量，0表示不限制</td>
            <td>Number</td>
            <td>-</td>
            <td>0</td>
          </tr>
          <tr>
            <td><code>accessLevel</code></td>
            <td>访问级别过滤，不传则不限制</td>
            <td>String</td>
            <td>'PUBLIC' / 'PRIVATE'</td>
            <td>'PRIVATE'</td>
          </tr>
          <tr>
            <td><code>showFolder</code></td>
            <td>是否显示文件夹树</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>true</td>
          </tr>
          <tr>
            <td><code>showUpload</code></td>
            <td>是否显示上传功能</td>
            <td>Boolean</td>
            <td>true / false</td>
            <td>true</td>
          </tr>
          <tr>
            <td><code>checkLabel</code></td>
            <td>显示在标签上的字段名</td>
            <td>String</td>
            <td>fileName / objectKey</td>
            <td>'fileName'</td>
          </tr>
          <tr>
            <td><code>allowedTypes</code></td>
            <td>允许的文件类型列表，不传或空数组表示允许所有类型。支持具体扩展名（如 ['jpg', 'png']）或大类代码（如 ['image']）</td>
            <td>Array</td>
            <td>见代码示例中的详细说明</td>
            <td>[]</td>
          </tr>
          <tr>
            <td><code>maxSize</code></td>
            <td>文件大小限制（单位：MB），0 或不传表示不限制大小。选择时验证，超出时提示"文件大小超出限制（8.5MB > 5MB）"</td>
            <td>Number</td>
            <td>如 5、10、20</td>
            <td>0</td>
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
            <td>当选中行变化时触发，返回选中的文件对象数据</td>
            <td>单选：文件对象 (Object)<br>多选：文件对象数组 (Array)</td>
          </tr>
          <tr>
            <td><code>max-exceed</code></td>
            <td>当多选超过最大数量时触发</td>
            <td>当前选择数量 (Number), 最大允许数量 (Number)</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="demo-section" id="data-structure">
      <h2>文件对象数据结构</h2>
      <div class="demo-block" id="object-structure">
        <div class="code-block">
          <div class="code-title">OssV2Object 对象结构</div>
          <button class="copy-btn" @click="copyCode('code8')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code8"><code>interface OssV2Object {
  id: string;                   // 文件ID
  fileName: string;             // 文件名
  originalFileName?: string;    // 原始文件名
  fileSize: number;             // 文件大小（字节）
  fileType: string;             // 文件类型（扩展名）
  folderId: string;             // 所属文件夹ID
  folderName?: string;          // 所属文件夹名称
  userId: string;               // 上传用户ID
  accessLevel: 'PUBLIC' | 'PRIVATE';  // 访问级别
  objectKey: string;            // 对象存储Key
  storeType: string;            // 存储类型
  bucketName: string;           // 存储桶名称
  md5Hash?: string;             // MD5哈希值
  refCount: number;             // 引用计数
  remark?: string;              // 备注
  createTime: string;           // 创建时间
  updateTime: string;           // 更新时间
}</code></pre>
        </div>
      </div>
    </div>

    <div class="demo-section" id="api-reference">
      <h2>相关API</h2>
      <p class="section-description">
        组件内部使用以下API与后端交互，您也可以在业务代码中直接调用这些API。
      </p>
      <div class="demo-block" id="basic-api">
        <h3>基础API（查询、访问、下载）</h3>
        <div class="code-block">
          <div class="code-title">API 调用示例</div>
          <button class="copy-btn" @click="copyCode('code9')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code9"><code>import {
  pageOssV2Object,
  getAccessUrl,
  batchGetAccessUrl,
  downloadOssV2Object
} from '#/api/ossV2/object'

// ========== 文件查询 ==========

// 1. 根据ID列表查询文件（使用requestClient）
const { data } = await requestClient.get('/ossV2/object/listByIds', {
  params: {
    objectIds: 'id1,id2,id3',
    pageNum: 1,
    pageSize: 10
  }
})

// 2. 分页查询文件列表
const { data } = await pageOssV2Object({
  pageNum: 1,
  pageSize: 10,
  fileName: 'test',
  fileType: 'jpg',
  accessLevel: 'PRIVATE'
})

// ========== 文件访问 ==========

// 3. 获取文件访问URL
const response = await getAccessUrl('file-id-123')
console.log('文件URL:', response.data.url)

// 4. 批量获取文件URL
const urlMap = await batchGetAccessUrl(['id1', 'id2', 'id3'])
console.log('URL映射:', urlMap.data)

// ========== 文件下载 ==========

// 5. 下载文件
const blob = await downloadOssV2Object('file-id-123')
// 使用 blob 下载文件...</code></pre>
        </div>
      </div>

      <div class="demo-block" id="upload-api">
        <h3>上传API</h3>
        <div class="code-block">
          <div class="code-title">上传API 调用示例</div>
          <button class="copy-btn" @click="copyCode('code10')">
            <el-icon><CopyDocument /></el-icon> 复制代码
          </button>
          <pre id="code10"><code>import {
  uploadToFolder,
  uploadToDefaultFolder
} from '#/api/ossV2/object'

// ========== 文件上传 ==========

// 1. 上传到默认文件夹
await uploadToDefaultFolder({
  file: fileObject,
  accessLevel: 'PRIVATE'
}, (percent) => {
  console.log('上传进度:', percent)
})

// 2. 上传到指定文件夹
await uploadToFolder({
  file: fileObject,
  folderId: 'folder-id-123',
  accessLevel: 'PUBLIC'
}, (percent) => {
  console.log('上传进度:', percent)
})</code></pre>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { CopyDocument, Menu, Close, ArrowRight } from '@element-plus/icons-vue'
import { getAccessUrl } from '#/api/ossV2/object'

// 示例数据
const singleValue = ref('')
const singleFileData = ref(null)
const previewUrl = ref('')

const multiValue = ref([])
const multiFileData = ref([])

const noFolderValue = ref('')

// ========== ✅ 文件类型限制示例数据 ==========
// 示例1：单选 - Banner图（只允许图片）
const bannerImageValue = ref('')

// 示例2：多选 - 文档附件（只允许文档）
const documentFilesValue = ref([])

// 示例3：使用大类代码（所有图片）
const galleryImagesValue = ref([])

// 示例4：省略 access-level（查询所有文件）
const allFilesValue = ref('')

// 示例5：文件大小限制（单独展示）
const sizeLimitedFileValue = ref([])

// ========== ✅ 只读模式示例数据 ==========
// 三个附件ID（从后端业务表获取）
const attachmentIds = '49e48f3c-1e7d-43b0-b398-eccb2b1d4340,0a0f6a66-0fc2-464b-b577-2f09ac0e758e,0cd1d47d-2690-45b6-8e62-8fdeeb36e975,27ba9e5f-d7d5-4d0e-af95-769d40dd6631'

// 自动展示类型（auto）
const readonlyAutoValue = ref(attachmentIds)

// 图片预览模式（image）
const readonlyImageValue = ref(attachmentIds)

// 文件列表模式（list）
const readonlyListValue = ref(attachmentIds)

const submitForm = ref({
  fileIds: [],
  otherField: ''
})

// ==================== 导航相关 ====================
const navVisible = ref(true)
const activeSection = ref('usage')

// 二级导航数据结构
interface NavItem {
  id: string
  label: string
  expanded: boolean
  children?: NavChildItem[]
}

interface NavChildItem {
  id: string
  label: string
}

const navItems = reactive<NavItem[]>([
  {
    id: 'usage',
    label: '使用说明',
    expanded: true,
    children: [
      { id: 'readonly-scenario', label: '只读模式场景' },
      { id: 'single-select', label: '单选文件' },
      { id: 'multi-select', label: '多选文件' },
      { id: 'no-folder', label: '不显示文件夹树' },
      { id: 'readonly-auto', label: '只读-自动展示' },
      { id: 'readonly-image', label: '只读-图片预览' },
      { id: 'readonly-list', label: '只读-文件列表' },
      { id: 'row-change', label: 'row-change事件' },
      { id: 'form-submit', label: '表单提交' },
      { id: 'upload-new', label: '上传新文件' },
      { id: 'file-type-limit', label: '文件类型限制' }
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
    id: 'data-structure',
    label: '数据结构',
    expanded: true,
    children: [
      { id: 'object-structure', label: 'OssV2Object对象' }
    ]
  },
  {
    id: 'api-reference',
    label: '相关API',
    expanded: true,
    children: [
      { id: 'basic-api', label: '基础API' },
      { id: 'upload-api', label: '上传API' }
    ]
  }
])

// 切换导航组展开/折叠
const toggleNavGroup = (item: any) => {
  // 如果有子级，切换展开状态
  if (item.children && item.children.length > 0) {
    item.expanded = !item.expanded
  } else {
    // 如果没有子级，直接滚动到该区域
    scrollToSection(item.id)
  }
}

const scrollToSection = (sectionId: string) => {
  const element = document.getElementById(sectionId)
  if (element) {
    const offsetTop = element.offsetTop - 20
    window.scrollTo({
      top: offsetTop,
      behavior: 'smooth'
    })
    activeSection.value = sectionId

    // 移动端点击后自动收起导航
    if (window.innerWidth < 768) {
      navVisible.value = false
    }
  }
}

// ==================== 事件处理函数 ====================
// 单选文件数据变化
const handleRowChange = async (fileData) => {
  console.log('单选文件数据变化:', fileData)
  singleFileData.value = fileData

  // 获取预览URL
  if (fileData && fileData.id) {
    try {
      const response = await getAccessUrl(fileData.id)
      if (response.data?.url) {
        previewUrl.value = response.data.url
      }
    } catch (error) {
      console.error('获取文件URL失败:', error)
    }
  }
}

// 多选文件数据变化
const handleMultiRowChange = (fileData) => {
  console.log('多选文件数据变化:', fileData)
  multiFileData.value = fileData
}

// 超过最大数量
const handleMaxExceed = (currentCount, maxCount) => {
  ElMessage.warning(`最多只能选择 ${maxCount} 个文件，当前已选择 ${currentCount} 个`)
}

// 提交表单数据变化
const handleSubmitRowChange = (fileData) => {
  console.log('提交表单文件数据变化:', fileData)
}

// 提交表单数据到后台
const submitFormData = () => {
  console.log('提交表单数据:', submitForm.value)
  // 这里实际应该调用API提交数据到后台
  // 例如：axios.post('/demo/components/saveFileSelection', submitForm.value)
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
  const sections = ['usage', 'props', 'events', 'data-structure', 'api-reference']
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
.oss-object-select-drawer-demo {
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
  background-color: #f5f7fa;
  color: #409eff;
}

.child-item.active {
  background-color: #ecf5ff;
  color: #409eff;
  font-weight: 500;
}

/* 父级项激活状态（当没有子级时） */
.parent-item:not(.has-children).active {
  background-color: #ecf5ff;
  color: #409eff;
}

/* 父级项悬停 */
.parent-item.has-children:hover {
  background-color: #f5f7fa;
}

/* 兼容旧版本的 a 标签样式 */
.nav-items a {
  text-decoration: none;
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

/* ========== ✅ 新增：场景步骤样式 ========== */
.scenario-steps {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin: 20px 0;
}

.step-item {
  display: flex;
  align-items: flex-start;
  gap: 15px;
  padding: 15px;
  background: white;
  border-radius: 8px;
  border-left: 4px solid #667eea;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.step-number {
  flex-shrink: 0;
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 18px;
}

.step-content {
  flex: 1;
}

.step-content strong {
  display: block;
  margin-bottom: 8px;
  color: #2c3e50;
  font-size: 16px;
}

.step-content p {
  margin: 0;
  color: #5e6d82;
  font-size: 14px;
  line-height: 1.6;
}

/* ========== 特性列表样式 ========== */
.feature-list {
  margin: 0;
  padding-left: 20px;
  list-style: none;
}

.feature-list li {
  margin-bottom: 12px;
  padding-left: 8px;
  color: #2c3e50;
  line-height: 1.8;
}

.feature-list li code {
  background: #edf2f7;
  padding: 2px 6px;
  border-radius: 4px;
  color: #667eea;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 13px;
}
</style>