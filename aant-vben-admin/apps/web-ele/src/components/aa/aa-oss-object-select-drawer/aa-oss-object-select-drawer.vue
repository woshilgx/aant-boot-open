<!--
作者：lgx
时间：2026-02-23
说明：OSS文件对象选择抽屉组件，支持单选/多选和上传功能

## 功能特性
1. 单选/多选模式
2. 左侧文件夹树筛选
3. 文件搜索（文件名、类型）
4. 文件上传（内联展开）
5. 访问级别控制（PUBLIC/PRIVATE）
6. 跨页选中
7. 最大数量限制（多选）
8. 实时返回文件对象数据（row-change事件）

## 引入方式
import AaOssObjectSelectDrawer from "#/components/aa/aa-oss-object-select-drawer/aa-oss-object-select-drawer.vue";

## 注册组件
components: { AaOssObjectSelectDrawer }

## 使用示例

### 1. 单选模式
<aa-oss-object-select-drawer
  v-model="form.fileId"
  placeholder="选择文件"
  :multiple="false"
  :access-level="'PRIVATE'"
  @row-change="handleRowChange"
/>

### 2. 多选模式
<aa-oss-object-select-drawer
  v-model="form.fileIds"
  placeholder="选择文件"
  :multiple="true"
  :max="5"
  :access-level="'PRIVATE'"
  @row-change="handleRowChange"
/>

### 3. 不显示文件夹树
<aa-oss-object-select-drawer
  v-model="form.fileId"
  :show-folder="false"
  :show-upload="false"
/>
-->
<template>
  <div class="oss-object-select-drawer">
    <!-- ========== ✅ 只读展示模式 ========== -->
    <div v-if="readonly" class="readonly-display">

      <!-- 场景1：image 模式 - 全部显示为预览图网格 -->
      <div v-if="currentDisplayType === 'image'" class="image-grid-display">
        <div
          v-for="(file, index) in selectedFiles"
          :key="file.id"
          class="preview-item"
        >
          <vxe-image
            v-if="isImage(file.fileType)"
            :src="displayFileUrl(file)"
            width="100"
            height="100"
            fit="cover"
            :show-preview="false"
            class="preview-image cursor-pointer"
            @click="handleImageClick(file, selectedFiles, index)"
          ></vxe-image>
          <div v-else class="image-slot">
            <el-icon><Document /></el-icon>
            <span>{{ file.fileName }}</span>
          </div>
          <div class="file-name">{{ file.fileName }}</div>
        </div>
      </div>

      <!-- 场景2：mixed 模式 - 图片预览 + 文件列表（自动） -->
      <div v-else-if="currentDisplayType === 'mixed'" class="mixed-display">
        <!-- 图片区域 -->
        <div v-if="imageFiles.length > 0" class="image-section">
          <div class="section-title">📷 图片 ({{ imageFiles.length }})</div>
          <div class="image-grid">
            <div
              v-for="(file, index) in imageFiles"
              :key="file.id"
              class="preview-item"
            >
              <vxe-image
                :src="displayFileUrl(file)"
                width="100"
                height="100"
                fit="cover"
                :show-preview="false"
                class="preview-image cursor-pointer"
                @click="handleImageClick(file, imageFiles, index)"
              ></vxe-image>
              <div class="file-name">{{ file.fileName }}</div>
            </div>
          </div>
        </div>

        <!-- 文件列表区域 -->
        <div v-if="otherFiles.length > 0" class="file-section">
          <div class="section-title">📄 文件 ({{ otherFiles.length }})</div>
          <div class="file-list">
            <div v-for="file in otherFiles" :key="file.id" class="file-item">
              <el-icon><Document /></el-icon>
              <span class="file-name-text">{{ file.fileName }}</span>
              <span class="file-size">({{ formatFileSize(file.fileSize) }})</span>
              <el-button
                size="small"
                type="primary"
                @click="handleDownload(file)"
              >
                下载
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 场景3：list 模式 - 全部显示为列表 -->
      <div v-else class="list-display">
        <div class="file-list">
          <div v-for="file in selectedFiles" :key="file.id" class="file-item">
            <el-icon>
              <Picture v-if="isImage(file.fileType)" />
              <Document v-else />
            </el-icon>
            <span class="file-name-text">{{ file.fileName }}</span>
            <span class="file-size">({{ formatFileSize(file.fileSize) }})</span>
            <el-button
              size="small"
              type="primary"
              @click="handleDownload(file)"
            >
              下载
            </el-button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <el-empty v-if="selectedFiles.length === 0" description="暂无附件" />
    </div>

    <!-- ========== 选择模式（非只读） ========== -->

    <!-- 单选模式：输入框显示 -->
    <div v-if="!readonly && !multiple" class="single-select">
      <el-input
        v-model="displayValue"
        :placeholder="placeholder"
        readonly
        @click="openDrawer"
      >
        <template #prefix>
          <div v-if="selectedFiles.length > 0" class="input-thumb" @click.stop="handlePreview(selectedFiles[0])">
            <img v-if="isImage(selectedFiles[0].fileType) && displayFileUrl(selectedFiles[0])"
                 :src="displayFileUrl(selectedFiles[0])" class="thumb-image" />
            <div v-else class="thumb-type-block"
                 :style="{ backgroundColor: getFileTypeInfo(selectedFiles[0].fileType).bgColor }">
              <el-icon v-if="getFileTypeInfo(selectedFiles[0].fileType).icon" :size="16" color="#fff">
                <component :is="getFileTypeInfo(selectedFiles[0].fileType).icon" />
              </el-icon>
              <span v-else class="thumb-type-label">{{ getFileTypeInfo(selectedFiles[0].fileType).label }}</span>
            </div>
          </div>
        </template>
        <template #append>
          <el-button :disabled="disabled" @click="openDrawer">
            选择
          </el-button>
        </template>
        <template #suffix>
          <el-icon v-if="modelValue && !disabled" @click="clearSelection">
            <CircleClose />
          </el-icon>
        </template>
      </el-input>
    </div>

    <!-- ========== 多选模式：标签显示 ========== -->
    <div v-if="!readonly && multiple" class="multiple-select">
      <div class="tags-container" :class="{ 'is-disabled': disabled }">
        <div class="tags-content">
          <el-tag
            v-for="(file, index) in selectedFiles"
            :key="getFileKey(file)"
            closable
            :disable-transitions="false"
            @close="removeFile(index)"
            class="file-tag file-tag-with-thumb"
          >
            <div class="tag-thumb" @click.stop="handlePreview(file)">
              <img v-if="isImage(file.fileType) && displayFileUrl(file)"
                   :src="displayFileUrl(file)" class="tag-thumb-image" />
              <div v-else class="tag-type-block"
                   :style="{ backgroundColor: getFileTypeInfo(file.fileType).bgColor }">
                <el-icon v-if="getFileTypeInfo(file.fileType).icon" :size="12" color="#fff">
                  <component :is="getFileTypeInfo(file.fileType).icon" />
                </el-icon>
                <span v-else class="tag-type-label">{{ getFileTypeInfo(file.fileType).label }}</span>
              </div>
            </div>
            {{ getDisplayLabel(file) }}
          </el-tag>
          <div v-if="selectedFiles.length === 0" class="placeholder-text">
            {{ placeholder }}
          </div>
        </div>
        <div class="buttons-container">
          <el-button
            type="primary"
            text
            :disabled="disabled"
            @click="openDrawer"
            class="add-button"
          >
            <el-icon><Plus /></el-icon>
            添加
          </el-button>
          <el-button
            v-if="selectedFiles.length > 0"
            type="danger"
            text
            :disabled="disabled"
            @click="clearAll"
            class="clear-button"
          >
            清空
          </el-button>
        </div>
      </div>
    </div>

    <!-- ========== 文件选择抽屉 ========== -->
    <vxe-drawer
      title="选择文件"
      v-model="drawerVisible"
      :width="drawerWidth"
      resize
      show-footer
      esc-closable
    >
      <template #default>
        <div class="file-select-content">
          <el-row :gutter="16">
            <!-- 左侧文件夹树 -->
            <el-col :span="showFolder ? 6 : 0">
              <div v-if="showFolder" class="folder-tree-panel">
                <aa-folder-tree
                  v-model="selectedFolderId"
                  :title="'文件目录'"
                  :top="0"
                  :showRefresh="true"
                  :defaultExpandAll="true"
                  :expandOnClickNode="false"
                  @select="handleFolderSelected"
                  @change="handleFolderChange"
                />
              </div>
            </el-col>

            <!-- 右侧文件列表 -->
            <el-col :span="showFolder ? 18 : 24">
              <div class="file-list-panel">
                <!-- 搜索区域 -->
                <el-form :model="queryParams" :inline="true" class="search-form">
                  <el-form-item label="文件名称">
                    <el-input
                      v-model="queryParams.fileName"
                      placeholder="请输入文件名称"
                      clearable
                      @keyup.enter="handleQuery"
                    />
                  </el-form-item>
                  <el-form-item>
                    <template #label>
                      <div style="display: flex; align-items: center">
                        <span>文件类型</span>
                        <el-tooltip placement="top" :show-after="200">
                          <template #content>
                            <div style="max-width: 400px; line-height: 1.8">
                              <div><b>📷 图片：</b>jpg, jpeg, png, gif, bmp, webp, svg, ico, tif, tiff, psd, raw</div>
                              <div><b>📄 文档：</b>pdf, doc, docx, xls, xlsx, ppt, pptx, txt, rtf, odt, ods</div>
                              <div><b>🎬 视频：</b>mp4, avi, mov, wmv, flv, mkv, webm, m4v, 3gp, rmvb</div>
                              <div><b>🎵 音频：</b>mp3, wav, flac, aac, ogg, wma, m4a, opus</div>
                              <div><b>📦 压缩包：</b>zip, rar, 7z, tar, gz, bz2, xz, cab, iso</div>
                              <div style="color: #409eff; font-size: 12px; margin-top: 6px">
                                💡 可选择大类，也可直接输入单个类型，如：zip、pdf、mp3
                              </div>
                            </div>
                          </template>
                          <el-icon style="margin-left: 4px; cursor: help; color: #909399">
                            <QuestionFilled />
                          </el-icon>
                        </el-tooltip>
                      </div>
                    </template>

                    <el-select
                      v-model="fileTypeSelectValue"
                      placeholder="支持手动输入单个类型"
                      filterable
                      allow-create
                      clearable
                      style="width: 100%"
                      @change="handleFileTypeChange"
                    >
                      <el-option
                        v-for="group in fileTypeGroups"
                        :key="group.value"
                        :label="group.label"
                        :value="group.value"
                      >
                        <span style="float: left">{{ group.icon }} {{ group.label }}</span>
                        <span style="float: right; color: #8492a6; font-size: 12px">
                          {{ group.count }} 种
                        </span>
                      </el-option>
                    </el-select>
                  </el-form-item>
                  <el-form-item class="button-group">
                    <!-- 左侧：上传按钮（打开Drawer） -->
                    <el-button
                      v-if="showUpload"
                      type="primary"
                      :icon="Upload"
                      plain
                      @click="handleAdd"
                    >
                      上传
                    </el-button>
                    <!-- 占位元素，将右侧按钮推到最右边 -->
                    <span style="flex: 1"></span>
                    <!-- 右侧：查询和重置按钮 -->
                    <el-button type="primary" @click="handleQuery" style="margin-right: 8px">
                      <el-icon><Search /></el-icon>
                      搜索
                    </el-button>
                    <el-button @click="resetQuery">
                      <el-icon><Refresh /></el-icon>
                      重置
                    </el-button>
                  </el-form-item>
                </el-form>

                <!-- ✅ 文件限制提示区域（类型 + 大小） -->
                <div v-if="hasTypeRestriction || hasSizeRestriction" class="file-restrictions-hint">
                  <!-- 类型限制提示 -->
                  <div v-if="hasTypeRestriction" class="hint-item">
                    <el-icon><InfoFilled /></el-icon>
                    <span class="hint-text">
                      仅支持
                      <el-tag
                        v-for="(type, index) in displayAllowedTypes"
                        :key="index"
                        size="small"
                        type="info"
                        style="margin: 0 2px"
                      >
                        .{{ type }}
                      </el-tag>
                      格式
                    </span>
                  </div>

                  <!-- 大小限制提示 -->
                  <div v-if="hasSizeRestriction" class="hint-item">
                    <el-icon><InfoFilled /></el-icon>
                    <span class="hint-text">
                      文件大小不能超过
                      <el-tag size="small" type="warning">{{ maxSize }}MB</el-tag>
                    </span>
                  </div>
                </div>

                <!-- 文件表格 -->
                <div class="table-container">
                  <vxe-table
                    ref="fileTableRef"
                    border
                    round
                    show-overflow
                    size="medium"
                    auto-resize
                    :min-height="`${tableHeight}px`"
                    :max-height="`${tableHeight}px`"
                    :loading="loading"
                    :data="fileList"
                    :row-config="{ keyField: 'id' }"
                    :radio-config="!multiple ? {
                      highlight: true,
                      trigger: 'row',
                      checkRowKey: currentSelectedFile ? currentSelectedFile.id : null
                    } : {}"
                    :checkbox-config="multiple ? {
                      checkField: 'checked',
                      trigger: 'row',
                      checkRowKeys: currentSelectedFileKeys
                    } : {}"
                    @radio-change="handleRadioChange"
                    @checkbox-all="handleCheckboxAll"
                    @checkbox-change="handleCheckboxChange"
                  >
                    <!-- 单选列 -->
                    <vxe-column
                      v-if="!multiple"
                      type="radio"
                      width="50"
                    >
                      <template #header>
                        <vxe-button
                          mode="text"
                          @click="clearRadioSelection"
                          :disabled="!currentSelectedFile"
                          size="mini"
                        >
                          取消
                        </vxe-button>
                      </template>
                    </vxe-column>

                    <!-- 多选列 -->
                    <vxe-column
                      v-if="multiple"
                      type="checkbox"
                      width="50"
                    />

                    <vxe-column type="seq" title="序号" width="50" />
                    <vxe-column title="" width="60" align="center">
                      <template #default="{ row }">
                        <div class="table-thumb" @click.stop="handlePreview(row)">
                          <img v-if="isImage(row.fileType) && displayFileUrl(row)"
                               :src="displayFileUrl(row)" class="table-thumb-image" />
                          <div v-else class="table-type-block"
                               :style="{ backgroundColor: getFileTypeInfo(row.fileType).bgColor }">
                            <el-icon v-if="getFileTypeInfo(row.fileType).icon" :size="16" color="#fff">
                              <component :is="getFileTypeInfo(row.fileType).icon" />
                            </el-icon>
                            <span v-else class="table-type-label">{{ getFileTypeInfo(row.fileType).label }}</span>
                          </div>
                        </div>
                      </template>
                    </vxe-column>
                    <vxe-column field="fileName" title="文件名称" min-width="200" />
                    <vxe-column field="fileType" title="文件类型" width="100">
                      <template #default="{ row }">
                        <div style="display: flex; align-items: center; gap: 4px">
                          <span>{{ row.fileType || '-' }}</span>
                          <!-- ✅ 类型不匹配时显示警告图标（仅视觉提示） -->
                          <el-tooltip
                            v-if="hasTypeRestriction && !isFileTypeAllowed(row.fileType)"
                            content="此类型不在允许列表中，选择时将被拦截"
                            placement="top"
                          >
                            <el-icon style="color: #e6a23c; cursor: help; font-size: 14px">
                              <Warning />
                            </el-icon>
                          </el-tooltip>
                        </div>
                      </template>
                    </vxe-column>
                    <vxe-column field="fileSize" title="文件大小" width="120">
                      <template #default="{ row }">
                        <div style="display: flex; align-items: center; gap: 4px">
                          <span>{{ formatFileSize(row.fileSize) }}</span>

                          <!-- ✅ 大小超出警告图标 -->
                          <el-tooltip
                            v-if="hasSizeRestriction && !isFileSizeValid(row.fileSize)"
                            :content="`文件大小超出限制（${formatFileSize(row.fileSize)} > ${maxSize}MB）`"
                            placement="top"
                          >
                            <el-icon style="color: #e6a23c; cursor: help; font-size: 14px">
                              <Warning />
                            </el-icon>
                          </el-tooltip>
                        </div>
                      </template>
                    </vxe-column>
                    <vxe-column field="accessLevel" title="访问级别" width="100">
                      <template #default="{ row }">
                        <el-tag :type="row.accessLevel === 'PUBLIC' ? 'success' : 'info'" size="small">
                          {{ row.accessLevel === 'PUBLIC' ? '公开' : '私有' }}
                        </el-tag>
                      </template>
                    </vxe-column>
                    <vxe-column title="操作" align="center" width="150" fixed="right">
                      <template #default="{ row }">
						<!-- 查看 -->
                        <el-button
                          size="small"
                          circle 
						  plain
                          :icon="View"
                          @click="handlePreview(row)"
                        >
                        </el-button>
						<!-- 下载 -->
                        <el-button
                          size="small"
                          type="success"
                          circle 
						  plain
                          :icon="Download"
                          @click="handleDownload(row)"
                        >
                        </el-button>
						<el-tooltip
						  :content="row.deletedOwner === 1 ? '文件已在个人文件库中删除' : '从个人文件库删除'"
						  placement="top"
						>
						  <el-button
						    size="small"
						    type="danger"
						    circle
						    plain
						    :icon="Delete"
						    @click="handleDelete(row)"
						    :disabled="row.deletedOwner === 1"
						  >
						  </el-button>
						</el-tooltip>
                      </template>
                    </vxe-column>
                  </vxe-table>

                  <!-- 分页 -->
                  <vxe-pager
                    border
                    size="medium"
                    :loading="loading"
                    :current-page="queryParams.pageNum"
                    :page-size="queryParams.pageSize"
                    :total="total"
                    :layouts="['PrevPage', 'JumpNumber', 'NextPage', 'FullJump', 'Sizes', 'Total']"
                    @page-change="handlePageChange"
                  />
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </template>

      <template #footer>
        <!-- 已选文件记录面板 -->
        <div
          v-if="(multiple && currentSelectedFiles.length > 0) || (!multiple && currentSelectedFile)"
          class="selected-files-panel"
        >
          <div class="selected-tags-container">
            <!-- 多选模式显示多个标签 -->
            <el-tag
              v-if="multiple"
              v-for="(file, index) in currentSelectedFiles"
              :key="getFileKey(file)"
              closable
              @close="removeSelectedFile(file)"
              class="selected-file-tag selected-file-tag-with-thumb"
            >
              <div class="tag-thumb" @click.stop="handlePreview(file)">
                <img v-if="isImage(file.fileType) && displayFileUrl(file)"
                     :src="displayFileUrl(file)" class="tag-thumb-image" />
                <div v-else class="tag-type-block"
                     :style="{ backgroundColor: getFileTypeInfo(file.fileType).bgColor }">
                  <el-icon v-if="getFileTypeInfo(file.fileType).icon" :size="12" color="#fff">
                    <component :is="getFileTypeInfo(file.fileType).icon" />
                  </el-icon>
                  <span v-else class="tag-type-label">{{ getFileTypeInfo(file.fileType).label }}</span>
                </div>
              </div>
              {{ getDisplayLabel(file) }}
            </el-tag>

            <!-- 单选模式显示单个标签 -->
            <el-tag
              v-if="!multiple && currentSelectedFile"
              :key="getFileKey(currentSelectedFile)"
              closable
              @close="clearRadioSelection"
              class="selected-file-tag selected-file-tag-with-thumb"
            >
              <div class="tag-thumb" @click.stop="handlePreview(currentSelectedFile)">
                <img v-if="isImage(currentSelectedFile.fileType) && displayFileUrl(currentSelectedFile)"
                     :src="displayFileUrl(currentSelectedFile)" class="tag-thumb-image" />
                <div v-else class="tag-type-block"
                     :style="{ backgroundColor: getFileTypeInfo(currentSelectedFile.fileType).bgColor }">
                  <el-icon v-if="getFileTypeInfo(currentSelectedFile.fileType).icon" :size="12" color="#fff">
                    <component :is="getFileTypeInfo(currentSelectedFile.fileType).icon" />
                  </el-icon>
                  <span v-else class="tag-type-label">{{ getFileTypeInfo(currentSelectedFile.fileType).label }}</span>
                </div>
              </div>
              {{ getDisplayLabel(currentSelectedFile) }}
            </el-tag>
          </div>
        </div>

        <div class="drawer-footer">
          <el-button type="primary" @click="confirmSelection" :loading="confirmLoading">
            确定 ({{ multiple ? currentSelectedFiles.length : (currentSelectedFile ? 1 : 0) }})
            <span v-if="multiple && max > 0">/{{ max }}</span>
          </el-button>
          <el-button @click="drawerVisible = false">取消</el-button>
          <el-button
            v-if="(multiple && currentSelectedFiles.length > 0) || (!multiple && currentSelectedFile)"
            type="danger"
            @click="multiple ? clearAllSelected() : clearRadioSelection()"
          >
            清空已选择
          </el-button>
        </div>
      </template>
    </vxe-drawer>

    <!-- ========== 文件预览对话框 ========== -->
    <vxe-drawer
      :title="previewTitle"
      v-model="openPreview"
      :width="'80%'"
      resize
      show-footer
      esc-closable
    >
      <template #default>
        <div class="preview-container">
          <!-- 图片预览 -->
          <el-image
            v-if="previewType === 'image'"
            :src="previewUrl"
            fit="contain"
            style="width: 100%; height: 100%"
          />
          <!-- PDF预览 -->
          <iframe v-else-if="previewType === 'pdf'" :src="previewUrl" style="width: 100%; height: 100%; border: none"></iframe>
          <!-- 视频预览 -->
          <video
            v-else-if="previewType === 'video'"
            :src="previewUrl"
            controls
            style="width: 100%; height: 100%"
          />
          <!-- 音频预览 -->
          <audio
            v-else-if="previewType === 'audio'"
            :src="previewUrl"
            controls
            style="width: 100%; margin-top: 20%"
          />
          <!-- 其他文件类型 -->
          <div v-else class="preview-placeholder">
            <el-icon style="font-size: 64px; color: #909399"><Document /></el-icon>
            <p>该文件类型不支持在线预览</p>
            <el-button type="primary" @click="handleDownload(previewRow)">下载文件</el-button>
          </div>
        </div>
      </template>
      <template #footer>
        <div class="drawer-footer">
          <el-button @click="openPreview = false">关 闭</el-button>
        </div>
      </template>
    </vxe-drawer>

    <!-- ========== ⭐ 新增：文件上传抽屉 ========== -->
    <vxe-drawer
      title="上传文件"
      v-model="openUpload"
      :width="'700px'"
      @close="handleCloseClick"
      @cancel="handleCancelClick"
      resize
      show-footer
      esc-closable
    >
      <template #default>
        <el-form ref="uploadFormRef" :model="uploadForm" label-width="120px">
          <el-row justify="start">
            <el-col :span="24">
              <el-form-item label="访问级别">
                <el-radio-group v-model="uploadForm.accessLevel">
                  <el-radio label="PUBLIC">公开</el-radio>
                  <el-radio label="PRIVATE">私有</el-radio>
                </el-radio-group>
                <div class="form-tip">
                  公开文件可直接访问，私有文件需要通过Token验证
                </div>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="选择文件夹">
                <el-tree-select
                  v-model="uploadForm.folderId"
                  :data="folderTreeOptions"
                  :props="{ value: 'id', label: 'folderName', children: 'children' }"
                  :default-expand-all="true"
                  placeholder="默认文件夹"
                  clearable
                  check-strictly
                  style="width: 100%"
                />
                <div class="form-tip">不选择则上传到默认文件夹</div>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="上传文件">
                <el-upload
                  ref="uploadDialogRef"
                  class="upload-demo hide-file-list"
                  drag
                  multiple
                  :limit="maxUploadCount"
                  :accept="uploadAccept"
                  :on-exceed="handleExceed"
                  :before-upload="beforeUpload"
                  :auto-upload="false"
                  :on-change="handleFileChange"
                  :on-remove="handleFileRemove"
                  :on-progress="handleProgress"
                  :on-success="handleUploadSuccess"
                  :on-error="handleUploadError"
                >
                  <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                  <div class="el-upload__text">
                    将文件拖到此处，或<em>点击上传</em>
                  </div>
                  <template #tip>
                    <div class="el-upload__tip">
                      {{ uploadTipText }}
                    </div>
                  </template>
                </el-upload>

                <!-- 文件列表（两行紧凑布局） -->
                <div v-if="uploadingFileList.length > 0" class="upload-file-list">
                  <div
                    v-for="(file, index) in uploadingFileList"
                    :key="file.uid"
                    class="upload-file-item-compact"
                  >
                    <!-- 第一行：文件名 + 进度条 + 状态图标 + 删除按钮 -->
                    <div class="file-row-main">
                      <!-- 文件图标和名称 -->
                      <div class="file-name-section">
                        <el-icon v-if="isImageFile(file.name)" class="file-type-icon image-icon">
                          <Picture />
                        </el-icon>
                        <el-icon v-else-if="isVideoFile(file.name)" class="file-type-icon video-icon">
                          <VideoCamera />
                        </el-icon>
                        <el-icon v-else class="file-type-icon default-icon">
                          <Document />
                        </el-icon>
                        <span class="file-name-text" :title="file.name">{{ file.name }}</span>
                      </div>

                      <!-- 进度条 -->
                      <div class="progress-section">
                        <el-progress
                          :percentage="getChunkProgress(file)"
                          :color="getProgressColor(getChunkProgress(file), file.status)"
                          :stroke-width="8"
                          :text-inside="false"
                          :show-text="true"
                          class="compact-progress"
                        />
                      </div>

                      <!-- 状态图标 + 分片上传操作按钮 -->
                      <div class="status-icon-section">
                        <!-- 分片上传操作按钮 -->
                        <template v-if="file.isChunkUpload">
                          <el-button
                            v-if="file.status === 'uploading'"
                            type="warning"
                            size="small"
                            link
                            @click="pauseChunkUpload(file)"
                          >
                            暂停
                          </el-button>
                          <el-button
                            v-else-if="file.status === 'paused'"
                            type="primary"
                            size="small"
                            link
                            @click="resumeChunkUpload(file)"
                          >
                            继续
                          </el-button>
                          <el-button
                            v-else-if="file.status === 'exception'"
                            type="danger"
                            size="small"
                            link
                            @click="retryChunkUpload(file)"
                          >
                            重试
                          </el-button>
                        </template>

                        <!-- 状态图标 -->
                        <el-icon v-if="file.status === 'success'" class="status-icon success-icon">
                          <CircleCheck />
                        </el-icon>
                        <el-icon v-else-if="file.status === 'error'" class="status-icon error-icon">
                          <CircleClose />
                        </el-icon>
                        <el-icon v-else-if="file.progress && file.progress > 0 && file.progress < 100" class="status-icon uploading-icon is-spin">
                          <Loading />
                        </el-icon>
                        <el-icon v-else-if="file.progress === 100 && file.statusText && file.statusText.includes('合并')" class="status-icon uploading-icon is-spin">
                          <Loading />
                        </el-icon>
                      </div>

                      <!-- 删除按钮 -->
                      <div class="delete-section">
                        <el-icon
                          class="delete-btn"
                          @click="removeUploadingFile(file.uid)"
                        >
                          <Close />
                        </el-icon>
                      </div>
                    </div>

                    <!-- 第二行：文件详情 -->
                    <div class="file-row-details">
                      <span class="file-size-text">{{ formatFileSize(file.size) }}</span>
                      <span v-if="file.speed && file.progress && file.progress < 100" class="upload-speed-text">
                        <el-icon><Lightning /></el-icon>
                        {{ file.speed }}
                      </span>
                      <span v-if="file.statusText" class="status-text-small">
                        {{ file.statusText }}
                      </span>
                    </div>
                  </div>
                </div>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </template>
      <template #footer>
        <div class="footer-buttons-center">
          <el-button type="primary" @click="submitUpload" :loading="uploadLoading">
            开始上传
          </el-button>
          <el-button @click="handleCancelClick">取 消</el-button>
        </div>
      </template>
    </vxe-drawer>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, watch, nextTick, onMounted } from 'vue';
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus';
import type { UploadInstance, UploadUserFile, UploadFile, UploadProps, UploadStatus } from 'element-plus';
import {
  CircleClose,
  Plus,
  Search,
  Refresh,
  Upload,
  UploadFilled,
  View,
  Download,
  Document,
  Picture,
  VideoCamera,
  Delete,
  CircleClose as CircleCloseIcon,
  QuestionFilled,
  InfoFilled,
  Warning,
  Lightning,
  Close,
  CircleCheck,
  Loading,
  Headset
} from '@element-plus/icons-vue';
import type { VxeTableInstance, VxeTableEvents } from 'vxe-table';

// 导入 aa-folder-tree 组件
import AaFolderTree from '#/components/aa/aa-folder-tree/aa-folder-tree.vue';

// 导入下载工具
import { DownloadUtil } from '#/utils/downloadUtil';

// 导入 OSS V2 对象 API
import { getAccessUrl } from '#/api/ossV2/object';

// 导入 OSS V2 文件夹 API
import { getMyTree, getOssV2FolderTree } from '#/api/ossV2/folder';

// 导入分片上传工具
import {
  chunkUploadManager,
  calculateFileMD5,
  type ChunkUploadStatus,
  type ChunkUploadOptions
} from '#/utils/chunkUploadUtil';

// 导入分片上传 API
import * as OssV2ChunkUploadApi from '#/api/ossV2/chunk';

// 导入秒传API
import { checkFileExists, fastUpload } from '#/api/ossV2/object';

// 导入配置API
import { getAllConfig } from '#/api/ossV2/config';
import type { OssV2ConfigApiModel } from '#/api/ossV2/config';

// 使用动态高度 Hook
import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
const tableHeight = dynamicTableHeight();

// 使用响应式 drawer 宽度
import { useResponsiveDrawer } from '#/utils/drawerResponsive';
const { drawerWidth } = useResponsiveDrawer('900px');

// ========== 接口定义 ==========

interface OssV2Object {
  id?: string;
  objectKey?: string;
  fileName?: string;
  fileType?: string;
  fileSize?: number;
  fileSizeFormat?: string;
  contentType?: string;
  bucketName?: string;
  storeType?: string;
  accessLevel?: string;
  folderId?: string;
  folderName?: string;
  userId?: string;
  deletedOwner?: number;      // ✅ 新增：是否被所有者删除
  deletedOwnerTime?: string;  // ✅ 新增：所有者删除时间
  [key: string]: any;
}

interface QueryParams {
  pageNum: number;
  pageSize: number;
  fileName?: string;
  fileType?: string;
  fileTypeGroup?: string;
  accessLevel?: string;
  folderId?: string;
}

interface UploadForm {
  files: File[];
  folderId: string;
  accessLevel: string;
}

// ========== ⭐ 新增：扩展文件类型定义 ==========
/**
 * 扩展的上传文件类型（添加进度追踪）
 */
interface UploadFileWithProgress extends UploadUserFile {
  /** 进度百分比 (0-100) */
  progress?: number;
  /** 上传速度 (如 "2.5 MB/s") */
  speed?: string;
  /** 状态文本 */
  statusText?: string;
  /** 上传开始时间（用于计算速度） */
  startTime?: number;
  /** 是否分片上传 */
  isChunkUpload?: boolean;
  /** 是否秒传 */
  isFastUpload?: boolean;
  /** 分片上传状态 */
  chunkStatus?: ChunkUploadStatus;
}

// ========== Props 定义 ==========

const props = withDefaults(defineProps<{
  modelValue: string | string[];
  multiple?: boolean;
  accessLevel?: string;
  disabled?: boolean;
  placeholder?: string;
  max?: number;
  showFolder?: boolean;
  showUpload?: boolean;
  checkLabel?: string;
  readonly?: boolean;                                    // ✅ 新增：只读模式
  readonlyDisplayType?: 'auto' | 'image' | 'list';       // ✅ 新增：只读展示类型
  allowedTypes?: string[];                               // ✅ 新增：允许的文件类型列表
  maxSize?: number;                                      // ✅ 新增：文件大小限制（MB）
}>(), {
  placeholder: '请选择文件',
  multiple: false,
  disabled: false,
  accessLevel: undefined,
  max: 0,
  showFolder: true,
  showUpload: true,
  checkLabel: 'fileName',
  readonly: false,                                       // ✅ 默认可选择
  readonlyDisplayType: 'auto',                           // ✅ 默认自动判断
  allowedTypes: () => [],                                // ✅ 默认不限制
  maxSize: 0                                             // ✅ 默认不限制
});

// ========== Emits 定义 ==========

const emit = defineEmits<{
  'update:modelValue': [value: string | string[]];
  'change': [value: string | string[]];
  'row-change': [data: OssV2Object | OssV2Object[] | null];
  'max-exceed': [currentCount: number, maxCount: number];
}>();

// ========== 响应式数据 ==========

const drawerVisible = ref(false);
const loading = ref(false);
const confirmLoading = ref(false);
const fileTableRef = ref<VxeTableInstance>();
const fileList = ref<OssV2Object[]>([]);
const total = ref(0);
const selectedFiles = ref<OssV2Object[]>([]);
const currentSelectedFiles = ref<OssV2Object[]>([]);
const currentSelectedFile = ref<OssV2Object | null>(null);
const selectedFolderId = ref('');
const initialized = ref(false);
const internalUpdate = ref(false);
const hasShownMaxWarning = ref(false);

// ✅ 预览相关
const openPreview = ref(false);
const previewTitle = ref('');
const previewUrl = ref('');
const previewType = ref<'image' | 'pdf' | 'video' | 'audio' | 'other'>('other');
const previewRow = ref<OssV2Object>({} as OssV2Object);

// 上传相关
const openUpload = ref(false);                    // ⭐ 新增：上传对话框显示状态
const uploadLoading = ref(false);                 // ⭐ 新增：上传按钮loading状态
const uploadDialogRef = ref<UploadInstance>();    // ⭐ 新增：上传对话框el-upload组件引用
const uploadFormRef = ref<InstanceType<typeof ElForm>>();  // ⭐ 新增：上传表单引用

// ⭐ 新增：扩展的文件列表（包含进度、速度、状态等）
const uploadingFileList = ref<UploadFileWithProgress[]>([]);

// ⭐ 新增：OSS配置（从后端获取）
const ossConfig = ref<OssV2ConfigApiModel.OssV2ConfigVO | null>(null);
const allowedFileTypes = ref<string[]>([]);        // ⭐ 新增：允许的文件类型列表
const maxFileSize = ref<number>(100);              // ⭐ 新增：单文件最大大小（MB）
const maxUploadCount = ref<number>(5);             // ⭐ 新增：批量上传最大数量
const chunkThreshold = ref<number>(20);            // ⭐ 新增：分片阈值（MB），默认20MB
const defaultAccessLevel = ref<'PUBLIC' | 'PRIVATE'>('PRIVATE');  // ⭐ 新增：默认访问级别

const folderTreeOptions = ref([]);

const uploadForm = ref<UploadForm>({
  files: [],
  folderId: '',
  accessLevel: props.accessLevel
});

const queryParams = ref<QueryParams>({
  pageNum: 1,
  pageSize: 10,
  fileName: '',
  fileType: '',
  fileTypeGroup: '',
  accessLevel: props.accessLevel,
  folderId: ''
});

// ========== 文件类型选择 ==========
const fileTypeSelectValue = ref('');

const fileTypeGroups = [
  { value: 'image', label: '图片', icon: '📷', count: 15 },
  { value: 'document', label: '文档', icon: '📄', count: 12 },
  { value: 'video', label: '视频', icon: '🎬', count: 12 },
  { value: 'audio', label: '音频', icon: '🎵', count: 8 },
  { value: 'archive', label: '压缩包', icon: '📦', count: 9 }
];

// ========== 计算属性 ==========

const displayValue = computed(() => {
  if (!props.multiple) {
    const file = selectedFiles.value[0];
    return file ? getDisplayLabel(file) : '';
  }
  return '';
});

const currentSelectedFileKeys = computed(() => {
  return currentSelectedFiles.value.map(file => file.id);
});

// ========== ✅ 新增：只读模式相关计算属性 ==========

/**
 * 判断当前展示模式
 * - 非只读模式：返回 null
 * - image: 强制图片预览模式
 * - list: 强制列表模式
 * - mixed: 混合模式（图片预览 + 文件列表）
 */
const currentDisplayType = computed(() => {
  if (!props.readonly) return null;  // 非只读模式，不需要展示类型

  // 只读模式
  if (props.readonlyDisplayType === 'image') return 'image';
  if (props.readonlyDisplayType === 'list') return 'list';

  // auto 模式：自动判断
  const hasImage = selectedFiles.value.some(f => isImage(f.fileType));
  return hasImage ? 'mixed' : 'list';
});

/**
 * 图片文件列表
 */
const imageFiles = computed(() => {
  return selectedFiles.value.filter(file => isImage(file.fileType));
});

/**
 * 其他文件列表（非图片）
 */
const otherFiles = computed(() => {
  return selectedFiles.value.filter(file => !isImage(file.fileType));
});

/**
 * 图片URL列表（用于 el-image 预览）
 */
const imageUrls = ref<string[]>([]);

/**
 * ✅ 文件URL缓存映射（fileId -> url）
 */
const fileUrlMap = ref<Map<string, string>>(new Map());

// ========== ⭐ 新增：上传相关计算属性 ==========

/**
 * 计算属性：生成 el-upload 的 accept 字符串
 * 格式：.jpg,.png,.gif
 */
const uploadAccept = computed(() => {
  if (allowedFileTypes.value.length === 0) {
    return '';  // 空字符串表示不限制
  }
  return allowedFileTypes.value.map(ext => `.${ext}`).join(',');
});

/**
 * 计算属性：生成文件类型提示文本
 */
const fileTypeTipText = computed(() => {
  if (allowedFileTypes.value.length === 0) {
    return '可上传任意格式文件';
  }
  const types = allowedFileTypes.value.join('、');
  return `仅支持 ${types} 格式`;
});

/**
 * 计算属性：生成上传提示文本
 */
const uploadTipText = computed(() => {
  const typeTip = fileTypeTipText.value;
  const sizeTip = `每个不超过${maxFileSize.value}MB`;
  const countTip = `最多上传${maxUploadCount.value}个`;
  return `${typeTip}，${countTip}，${sizeTip}`;
});

// ========== 工具方法 ==========

const getDisplayLabel = (file: OssV2Object): string => {
  if (!file) return '';
  return file[props.checkLabel] || file.fileName || '';
};

const getFileKey = (file: OssV2Object): string => {
  return file.id || '';
};

const getFileValue = (file: OssV2Object): string => {
  return file.id || '';
};

const checkMaxSelection = (): boolean => {
  if (props.max > 0 && currentSelectedFiles.value.length >= props.max) {
    if (!hasShownMaxWarning.value) {
      ElMessage.warning(`最多只能选择 ${props.max} 个文件`);
      emit('max-exceed', currentSelectedFiles.value.length, props.max);
      hasShownMaxWarning.value = true;

      setTimeout(() => {
        hasShownMaxWarning.value = false;
      }, 3000);
    }
    return false;
  }
  return true;
};

// ========== 文件类型判断 ==========

const FILE_TYPES = {
  IMAGE: ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg', 'ico', 'tif', 'tiff', 'psd', 'raw'],
  VIDEO: ['mp4', 'avi', 'mov', 'wmv', 'flv', 'mkv', 'webm', 'm4v', '3gp', 'rmvb', 'rm'],
  AUDIO: ['mp3', 'wav', 'flac', 'aac', 'ogg', 'wma', 'm4a'],
  DOCUMENT: ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'txt', 'rtf']
} as const;

const isImage = (fileType?: string): boolean => {
  if (!fileType) return false;
  return FILE_TYPES.IMAGE.includes(fileType.toLowerCase() as any);
};

const isVideo = (fileType?: string): boolean => {
  if (!fileType) return false;
  return FILE_TYPES.VIDEO.includes(fileType.toLowerCase() as any);
};

const isAudio = (fileType?: string): boolean => {
  if (!fileType) return false;
  return FILE_TYPES.AUDIO.includes(fileType.toLowerCase() as any);
};

const isPDF = (fileType?: string): boolean => {
  return fileType?.toLowerCase() === 'pdf';
};

const isOfficeDocument = (fileType?: string): boolean => {
  if (!fileType) return false;
  const officeTypes = ['doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx'];
  return officeTypes.includes(fileType.toLowerCase());
};

const isExcelType = (ft?: string): boolean => ['xls', 'xlsx'].includes(ft?.toLowerCase() || '');
const isWordType = (ft?: string): boolean => ['doc', 'docx'].includes(ft?.toLowerCase() || '');
const isPptType = (ft?: string): boolean => ['ppt', 'pptx'].includes(ft?.toLowerCase() || '');

/**
 * 根据文件类型返回图标和颜色信息
 */
const getFileTypeInfo = (fileType?: string): {
  icon: any;
  bgColor: string;
  label: string;
} => {
  if (isImage(fileType))      return { icon: Picture,     bgColor: '',              label: '' };
  if (isVideo(fileType))      return { icon: VideoCamera,  bgColor: '#7c4dff',      label: '.video' };
  if (isAudio(fileType))      return { icon: Headset,      bgColor: '#ff9800',      label: '.audio' };
  if (isPDF(fileType))        return { icon: null,          bgColor: '#f44336',      label: 'PDF' };
  if (isExcelType(fileType))  return { icon: null,          bgColor: '#4caf50',      label: 'XLS' };
  if (isWordType(fileType))   return { icon: null,          bgColor: '#2196f3',      label: 'DOC' };
  if (isPptType(fileType))    return { icon: null,          bgColor: '#ff5722',      label: 'PPT' };
  return { icon: Document, bgColor: '#909399', label: '' };
};

// ========== ✅ 新增：allowedTypes 类型限制逻辑 ==========

/**
 * 解析 allowedTypes，将大类代码展开为具体扩展名
 * @example
 * ['image'] → ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', ...]
 * ['jpg', 'png'] → ['jpg', 'png']
 */
const resolvedAllowedTypes = computed(() => {
  if (!props.allowedTypes || props.allowedTypes.length === 0) {
    return []; // 不限制
  }

  const result: string[] = [];

  props.allowedTypes.forEach(type => {
    const groupKey = type.toUpperCase();

    // 判断是否为大类代码（如 'image', 'document'）
    if (FILE_TYPES[groupKey as keyof typeof FILE_TYPES]) {
      // 是大类：展开所有扩展名
      result.push(...FILE_TYPES[groupKey as keyof typeof FILE_TYPES]);
    } else {
      // 是具体扩展名：直接添加
      result.push(type.toLowerCase());
    }
  });

  // 去重
  return [...new Set(result)];
});

/**
 * 是否启用了类型限制
 */
const hasTypeRestriction = computed(() => {
  return resolvedAllowedTypes.value.length > 0;
});

/**
 * 生成类型错误提示
 */
const generateTypeErrorMessage = (fileType: string, allowed: string[]): string => {
  // 情况1：只允许1种类型
  if (allowed.length === 1) {
    return `不支持 .${fileType} 格式，此组件只能选择 .${allowed[0]} 格式`;
  }

  // 情况2：允许少量类型（2-3个）
  if (allowed.length <= 3) {
    return `不支持 .${fileType} 格式，仅支持 .${allowed.join('、.')} 格式`;
  }

  // 情况3：允许多种类型（>3个）
  return `不支持 .${fileType} 格式（仅支持 ${allowed.length} 种文件格式）`;
};

/**
 * 验证文件类型是否允许
 * @param file 文件对象
 * @returns { valid: boolean, message?: string }
 */
const validateFileType = (file: OssV2Object): { valid: boolean; message?: string } => {
  // 1. 如果没有限制，直接通过
  if (!hasTypeRestriction.value) {
    return { valid: true };
  }

  // 2. 获取文件扩展名
  const fileType = file.fileType?.toLowerCase();
  if (!fileType) {
    return { valid: false, message: '无法识别文件类型' };
  }

  // 3. 检查是否在允许列表中
  const allowed = resolvedAllowedTypes.value;
  if (!allowed.includes(fileType)) {
    // 生成友好的错误提示
    const message = generateTypeErrorMessage(fileType, allowed);
    return { valid: false, message };
  }

  return { valid: true };
};

/**
 * 检查文件类型是否允许（用于UI显示）
 */
const isFileTypeAllowed = (fileType?: string): boolean => {
  if (!hasTypeRestriction.value) return true;
  if (!fileType) return false;

  return resolvedAllowedTypes.value.includes(fileType.toLowerCase());
};

/**
 * 显示的允许类型（简化显示）
 */
const displayAllowedTypes = computed(() => {
  const types = resolvedAllowedTypes.value;

  // 超过5个类型，显示前4个 + "等X种"
  if (types.length > 5) {
    return [...types.slice(0, 4), `等${types.length}种`];
  }

  return types;
});

// ========== 文件大小格式化 ==========

const formatFileSize = (size?: number): string => {
  if (!size || size === 0) return '-';
  const units = ['B', 'KB', 'MB', 'GB', 'TB'];
  let index = 0;
  let fileSize = size;
  while (fileSize >= 1024 && index < units.length - 1) {
    fileSize /= 1024;
    index++;
  }
  return `${fileSize.toFixed(2)} ${units[index]}`;
};

// ========== ✅ 新增：文件大小验证 ==========

/**
 * 是否启用了大小限制
 */
const hasSizeRestriction = computed(() => {
  return props.maxSize && props.maxSize > 0;
});

/**
 * 验证文件大小是否符合要求
 * @param file 文件对象
 * @returns { valid: boolean, message?: string }
 */
const validateFileSize = (file: OssV2Object): { valid: boolean; message?: string } => {
  // 1. 如果没有限制，直接通过
  if (!hasSizeRestriction.value) {
    return { valid: true };
  }

  // 2. 获取文件大小
  const fileSizeBytes = file.fileSize || 0;
  if (fileSizeBytes === 0) {
    return { valid: true };  // 没有大小信息，默认通过
  }

  // 3. 转换为MB并比较
  const fileSizeMB = fileSizeBytes / 1024 / 1024;
  if (fileSizeMB > props.maxSize) {
    return {
      valid: false,
      message: `文件大小超出限制（${formatFileSize(fileSizeBytes)} > ${props.maxSize}MB）`
    };
  }

  return { valid: true };
};

/**
 * 检查文件大小是否符合要求（用于UI显示）
 */
const isFileSizeValid = (fileSize?: number): boolean => {
  if (!hasSizeRestriction.value) return true;
  if (!fileSize || fileSize === 0) return true;

  const fileSizeMB = fileSize / 1024 / 1024;
  return fileSizeMB <= props.maxSize;
};

/**
 * ✅ 综合验证（类型 + 大小）
 * 验证优先级：类型 → 大小
 * @param file 文件对象
 * @returns { valid: boolean, message?: string }
 */
const validateFile = (file: OssV2Object): { valid: boolean; message?: string } => {
  // 1. 类型验证
  const typeValidation = validateFileType(file);
  if (!typeValidation.valid) {
    return typeValidation;
  }

  // 2. 大小验证
  const sizeValidation = validateFileSize(file);
  if (!sizeValidation.valid) {
    return sizeValidation;
  }

  return { valid: true };
};

// ========== ✅ 新增：获取文件URL ==========

/**
 * 获取文件访问URL（带缓存）
 * - 公开文件：优先使用 fileUrl（如果有），否则调用API
 * - 私有文件：调用 getAccessUrl API 获取临时访问URL
 * - 支持缓存：避免重复请求
 */
const getFileUrl = async (file: OssV2Object): Promise<string> => {
  if (!file || !file.id) return '';

  // ✅ 先从缓存获取
  if (fileUrlMap.value.has(file.id)) {
    return fileUrlMap.value.get(file.id) || '';
  }

  let url = '';

  // 公开文件：优先使用 fileUrl
  if (file.accessLevel === 'PUBLIC') {
    url = file.fileUrl || '';
  }

  // 如果没有URL（公开文件没有fileUrl，或私有文件），调用API获取
  if (!url) {
    try {
      const response = await getAccessUrl(file.id);
      url = response.data?.url || '';
    } catch (error) {
      console.error('获取文件URL失败:', error);
      url = '';
    }
  }

  // ✅ 存入缓存
  fileUrlMap.value.set(file.id, url);

  return url;
};

/**
 * ✅ 同步获取文件URL（用于模板绑定）
 * 从缓存中获取，如果没有则返回空字符串
 */
const displayFileUrl = (file: OssV2Object): string => {
  if (!file || !file.id) return '';
  return fileUrlMap.value.get(file.id) || '';
};

/**
 * 批量初始化文件URL（用于预览和展示）
 */
const initFileUrls = async () => {
  if (selectedFiles.value.length === 0) {
    // 清空缓存
    fileUrlMap.value.clear();
    imageUrls.value = [];
    return;
  }

  try {
    // 并发获取所有文件的URL
    await Promise.all(
      selectedFiles.value.map(file => getFileUrl(file))
    );

    // 更新图片URL列表（用于预览）
    if (imageFiles.value.length > 0) {
      imageUrls.value = imageFiles.value
        .map(file => fileUrlMap.value.get(file.id) || '')
        .filter(url => url !== '');
    } else {
      imageUrls.value = [];
    }

    console.log('文件URL初始化完成，缓存数量:', fileUrlMap.value.size);
  } catch (error) {
    console.error('初始化文件URL失败:', error);
  }
};

/**
 * 图片点击处理
 * - PUBLIC：从缓存获取URL，直接多图预览
 * - PRIVATE：重新获取临时URL后多图预览
 * ✅ 统一支持多图预览（左右切换）
 */
const handleImageClick = async (file: OssV2Object, allFiles: OssV2Object[] = [], startIndex: number = 0) => {
  const files = allFiles.length > 0 ? allFiles : [file];
  const imageFileList = files.filter(f => isImage(f.fileType));

  if (imageFileList.length === 0) return;

  // 计算点击图片在图片列表中的实际索引
  const actualIndex = imageFileList.findIndex(f => f.id === file.id);
  const activeIndex = actualIndex >= 0 ? actualIndex : 0;

  if (file.accessLevel === 'PUBLIC') {
    await handlePublicImagePreview(imageFileList, activeIndex);
  } else {
    await handlePrivateImagePreview(file, imageFileList, activeIndex);
  }
};

/**
 * 公开图片多图预览（从缓存获取URL）
 */
const handlePublicImagePreview = async (imageFileList: OssV2Object[], startIndex: number) => {
  try {
    const validUrls = imageFileList
      .map(f => fileUrlMap.value.get(f.id) || '')
      .filter(url => url !== '')
      .map(url => ({ url }));

    if (validUrls.length === 0) {
      ElMessage.warning('图片加载中，请稍后再试');
      return;
    }

    const { VxeUI } = await import('vxe-pc-ui');
    if (VxeUI) {
      await VxeUI.previewImage({
        activeIndex: startIndex,
        urlList: validUrls,
        toolbarConfig: {
          zoomIn: true,
          zoomOut: true,
          rotate: true,
          print: true,
          download: true,
        }
      });
    }
  } catch (error) {
    console.error('预览公开图片失败:', error);
    ElMessage.error('预览图片失败');
  }
};

/**
 * 私有图片多图预览（需要重新获取临时URL）
 */
const handlePrivateImagePreview = async (file: OssV2Object, allFiles: OssV2Object[], startIndex: number) => {
  try {
    // 1️⃣ 显示加载提示
    const loading = ElLoading.service({
      lock: true,
      text: `正在加载图片 (0/${allFiles.length})`,
      background: 'rgba(0, 0, 0, 0.7)',
    });

    // 2️⃣ 批量并发获取所有图片的访问URL
    let loadedCount = 0;
    const urlPromises = allFiles.map(async (f) => {
      try {
        const response = await getAccessUrl(f.id!);
        loadedCount++;
        loading.text = `正在加载图片 (${loadedCount}/${allFiles.length})`;
        return response.data?.url || '';
      } catch (error) {
        console.error('获取图片URL失败:', f.id, error);
        loadedCount++;
        loading.text = `正在加载图片 (${loadedCount}/${allFiles.length})`;
        return '';
      }
    });

    const urls = await Promise.all(urlPromises);
    loading.close();

    // 3️⃣ 过滤有效的URL
    const validUrls = urls
      .filter(url => url)
      .map(url => ({ url }));

    if (validUrls.length === 0) {
      ElMessage.warning('无法获取预览URL');
      return;
    }

    // 4️⃣ 提示加载结果
    const failedCount = allFiles.length - validUrls.length;
    if (failedCount > 0) {
      ElMessage.warning(`成功加载 ${validUrls.length} 张图片，${failedCount} 张图片加载失败`);
    } else {
      ElMessage.success(`成功加载 ${validUrls.length} 张图片`);
    }

    // 5️⃣ 调用 VxeUI 预览API（支持多图切换）
    const { VxeUI } = await import('vxe-pc-ui');
    if (VxeUI) {
      await VxeUI.previewImage({
        activeIndex: startIndex,  // ✅ 从点击的图片开始
        urlList: validUrls,
        // 可选：自定义工具栏
        toolbarConfig: {
          zoomIn: true,
          zoomOut: true,
          rotate: true,
          print: true,
          download: true,
        }
      });
    } else {
      ElMessage.error('预览组件未初始化');
    }
  } catch (error) {
    console.error('预览私有图片失败:', error);
    ElMessage.error('预览图片失败');
  }
};

// ========== 组件初始化 ==========

onMounted(async () => {
  // ⭐ 新增：获取OSS配置
  await fetchOssConfig();

  await updateSelectedFiles(props.modelValue);
  // ✅ 初始化文件URL（只读模式需要）
  if (props.readonly) {
    await initFileUrls();
  }
  initialized.value = true;
});

// ========== 文件列表相关方法 ==========

/**
 * 获取文件列表（仅当前登录用户的文件）
 */
const getList = async () => {
  loading.value = true;
  try {

    // 使用专用API：只获取当前登录用户的文件（即使用户是管理员也只能看到自己的文件）
    const { pageMyOssV2Objects } = await import('#/api/ossV2/object');
    const response = await pageMyOssV2Objects(queryParams.value);
    fileList.value = response.rows || [];
    total.value = response.total || 0;

    // 为表格中的图片文件批量获取URL（用于缩略图显示）
    await initFileListUrls();
  } catch (error) {
    console.error('获取文件列表失败:', error);
    ElMessage.error('获取文件列表失败');
    fileList.value = [];
    total.value = 0;
  } finally {
    loading.value = false;
  }
};

/**
 * 为表格中的图片文件批量获取URL（用于缩略图列显示）
 */
const initFileListUrls = async () => {
  const imgs = fileList.value.filter(f => isImage(f.fileType));
  if (imgs.length === 0) return;
  await Promise.all(imgs.map(file => getFileUrl(file)));
};

const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
};

const resetQuery = () => {
  queryParams.value = {
    pageNum: 1,
    pageSize: 10,
    fileName: '',
    fileType: '',
    fileTypeGroup: '',
    accessLevel: props.accessLevel,
    folderId: queryParams.value.folderId
  };
  fileTypeSelectValue.value = '';
  handleQuery();
};

/**
 * 文件类型变化事件
 * 支持大类查询（image/document/video/audio/archive）和单个类型查询（jpg/zip/mp3等）
 */
const handleFileTypeChange = (value: string) => {
  if (!value) {
    // 清空选择
    queryParams.value.fileType = '';
    queryParams.value.fileTypeGroup = '';
    handleQuery();
    return;
  }

  // 判断是大类还是单个类型
  const groups = ['image', 'document', 'video', 'audio', 'archive'];

  if (groups.includes(value)) {
    // ✅ 大类查询（如：audio、image）
    queryParams.value.fileTypeGroup = value;
    queryParams.value.fileType = '';
  } else {
    // ✅ 单个类型查询（如：mp3、zip、pdf）
    queryParams.value.fileType = value;
    queryParams.value.fileTypeGroup = '';
  }

  handleQuery();
};

const handlePageChange = ({ currentPage, pageSize }) => {
  queryParams.value.pageNum = currentPage;
  queryParams.value.pageSize = pageSize;
  getList();
};

/**
 * 文件夹选中事件（从 aa-folder-tree 的 @select 事件触发）
 * 注意：select 事件传递的是整个 TreeNode 对象，需要提取 id 字段
 */
const handleFolderSelected = (folderData: any) => {
  // ✅ 判断是否为根节点（folderId 为空）
  if (!folderData.folderId || folderData.folderId === '') {
    // 根节点：查询所有文件夹的文件
    queryParams.value.folderId = '';
    console.log('点击了根节点，查询所有文件');
  } else {
    // 实际文件夹：查询该文件夹下的文件
    queryParams.value.folderId = folderData.id || '';
    console.log('点击了文件夹:', folderData.label, 'folderId:', folderData.id);
  }

  handleQuery();
};

/**
 * 文件夹变化事件（从 aa-folder-tree 的 @change 事件触发）
 * 注意：change 事件传递的也是整个 TreeNode 对象，需要提取 id 字段
 */
const handleFolderChange = (folderData: any) => {
  // ✅ 判断是否为根节点（folderId 为空）
  if (!folderData.folderId || folderData.folderId === '') {
    // 根节点：查询所有文件夹的文件
    queryParams.value.folderId = '';
    console.log('文件夹变化：根节点，查询所有文件');
  } else {
    // 实际文件夹：查询该文件夹下的文件
    queryParams.value.folderId = folderData.id || '';
    console.log('文件夹变化:', folderData.label, 'folderId:', folderData.id);
  }

  handleQuery();
};

// ========== 单选/多选相关方法 ==========

const handleRadioChange: VxeTableEvents.RadioChange<OssV2Object> = ({ row }) => {
  // ✅ 综合验证（类型 + 大小）
  const validation = validateFile(row);

  if (!validation.valid) {
    // ❌ 验证失败：提示用户 + 阻止选择
    ElMessage.warning(validation.message || '文件不符合要求');

    // 取消选中状态
    nextTick(() => {
      if (fileTableRef.value) {
        fileTableRef.value.clearRadioRow();
      }
    });
    return; // 阻止后续逻辑
  }

  // ✅ 验证通过：继续原有逻辑
  currentSelectedFile.value = row;
  console.log('单选事件', row);
  emit('row-change', row);
};

const handleCheckboxChange: VxeTableEvents.CheckboxChange<OssV2Object> = ({ row, checked }) => {
  if (checked) {
    // ✅ 选中时综合验证（类型 + 大小）
    const validation = validateFile(row);

    if (!validation.valid) {
      // ❌ 验证失败：提示用户 + 阻止选择
      ElMessage.warning(validation.message || '文件不符合要求');

      // 取消选中
      nextTick(() => {
        if (fileTableRef.value) {
          fileTableRef.value.setCheckboxRow([row], false);
        }
      });
      return; // 阻止后续逻辑
    }

    // ✅ 验证通过：继续原有逻辑
    if (props.multiple && props.max > 0) {
      if (!checkMaxSelection()) {
        nextTick(() => {
          if (fileTableRef.value) {
            fileTableRef.value.setCheckboxRow([row], false);
          }
        });
        return;
      }
    }

    if (!currentSelectedFiles.value.some(file => file.id === row.id)) {
      currentSelectedFiles.value = [...currentSelectedFiles.value, row];
    }
  } else {
    currentSelectedFiles.value = currentSelectedFiles.value.filter(file => file.id !== row.id);
  }

  emit('row-change', currentSelectedFiles.value);
};

const handleCheckboxAll: VxeTableEvents.CheckboxAll<OssV2Object> = ({ checked }) => {
  if (checked) {
    const allRecords = fileTableRef.value?.getCheckboxRecords() || [];

    // ✅ 综合验证每一条记录（类型 + 大小）
    const validRecords = allRecords.filter(record => {
      const validation = validateFile(record);
      return validation.valid;
    });

    // 如果有过滤的记录，提示用户
    if (validRecords.length < allRecords.length) {
      const filteredCount = allRecords.length - validRecords.length;
      ElMessage.warning(`已自动过滤 ${filteredCount} 个不符合要求的文件`);
    }

    // 数量限制检查
    if (props.max > 0) {
      const currentCount = currentSelectedFiles.value.length;
      const newSelectionsCount = validRecords.filter(record =>
        !currentSelectedFiles.value.some(existing => existing.id === record.id)
      ).length;

      if (currentCount + newSelectionsCount > props.max) {
        ElMessage.warning(`最多只能选择 ${props.max} 个文件`);
        fileTableRef.value?.clearCheckboxRow();
        return;
      }
    }

    const newSelections = validRecords.filter(record =>
      !currentSelectedFiles.value.some(existing => existing.id === record.id)
    );

    currentSelectedFiles.value = [...currentSelectedFiles.value, ...newSelections];
    emit('row-change', currentSelectedFiles.value);
  } else {
    const currentPageFileIds = fileList.value.map(file => file.id);
    currentSelectedFiles.value = currentSelectedFiles.value.filter(file =>
      !currentPageFileIds.includes(file.id)
    );
    emit('row-change', currentSelectedFiles.value);
  }
};

const clearRadioSelection = () => {
  if (!fileTableRef.value || props.multiple) return;
  currentSelectedFile.value = null;
  fileTableRef.value.clearRadioRow();
  emit('row-change', null);
};

const removeSelectedFile = (file: OssV2Object) => {
  const index = currentSelectedFiles.value.findIndex(f => f.id === file.id);
  if (index !== -1) {
    currentSelectedFiles.value.splice(index, 1);
    if (fileTableRef.value) {
      fileTableRef.value.setCheckboxRow([file], false);
    }
    emit('row-change', currentSelectedFiles.value);
  }
};

const clearAllSelected = () => {
  currentSelectedFiles.value = [];
  if (fileTableRef.value) {
    fileTableRef.value.clearCheckboxRow();
  }
  emit('row-change', []);
};

// ========== 抽屉操作 ==========

const openDrawer = async () => {
  if (props.disabled) return;

  drawerVisible.value = true;
  hasShownMaxWarning.value = false;

  if (props.multiple) {
    currentSelectedFiles.value = [...selectedFiles.value];
  } else {
    currentSelectedFile.value = selectedFiles.value[0] || null;
  }

  await getList();

  nextTick(() => {
    if (props.multiple && fileTableRef.value) {
      const filesToSelect = fileList.value.filter(file =>
        currentSelectedFiles.value.some(selected => selected.id === file.id)
      );
      if (filesToSelect.length > 0) {
        fileTableRef.value.setCheckboxRow(filesToSelect, true);
      }
    } else if (!props.multiple && fileTableRef.value && currentSelectedFile.value) {
      fileTableRef.value.setRadioRow(currentSelectedFile.value);
    }
  });
};

const confirmSelection = () => {
  internalUpdate.value = true;

  if (props.multiple) {
    const values = currentSelectedFiles.value.map(file => getFileValue(file));
    emit('update:modelValue', values);
    emit('change', values);
    selectedFiles.value = [...currentSelectedFiles.value];
    emit('row-change', currentSelectedFiles.value);
  } else {
    if (currentSelectedFile.value) {
      const file = currentSelectedFile.value;
      const value = getFileValue(file);
      emit('update:modelValue', value);
      emit('change', value);
      selectedFiles.value = [file];
      emit('row-change', file);
    } else {
      emit('update:modelValue', '');
      emit('change', '');
      selectedFiles.value = [];
      emit('row-change', null);
    }
  }

  nextTick(() => {
    internalUpdate.value = false;
  });

  drawerVisible.value = false;
  ElMessage.success('选择成功');
};

const updateSelectedFiles = async (value: string | string[]) => {
  if (!value || (Array.isArray(value) && value.length === 0)) {
    selectedFiles.value = [];
    return;
  }

  try {
    const fileIds = props.multiple
      ? (Array.isArray(value) ? value : value.split(','))
      : [value as string];

    if (fileIds.length === 0) {
      selectedFiles.value = [];
      return;
    }

    // 调用后端API获取文件信息
    const { requestClient } = await import('#/api/request');
    const response = await requestClient.get('/ossV2/object/listByIds', {
      params: {
        objectIds: fileIds.join(','),
        pageNum: 1,
        pageSize: fileIds.length
      }
    });

    // ✅ 修复：后端返回的数据结构是 { data: { total, rows } }
    const files = response.data?.rows || [];
    selectedFiles.value = files;

    if (!props.multiple && files.length > 0) {
      currentSelectedFile.value = files[0];
    }
  } catch (error) {
    console.error('更新选中文件失败:', error);
    selectedFiles.value = [];
    if (!props.multiple) {
      currentSelectedFile.value = null;
    }
  }
};

const clearSelection = () => {
  if (props.disabled) return;
  internalUpdate.value = true;
  selectedFiles.value = [];
  emit('update:modelValue', '');
  emit('change', '');
  emit('row-change', null);
  nextTick(() => {
    internalUpdate.value = false;
  });
};

const removeFile = (index: number) => {
  if (props.disabled) return;
  internalUpdate.value = true;
  selectedFiles.value.splice(index, 1);
  const values = selectedFiles.value.map(file => getFileValue(file));
  emit('update:modelValue', values);
  emit('change', values);
  emit('row-change', selectedFiles.value);
  nextTick(() => {
    internalUpdate.value = false;
  });
};

const clearAll = () => {
  if (props.disabled) return;
  internalUpdate.value = true;
  selectedFiles.value = [];
  emit('update:modelValue', []);
  emit('change', []);
  emit('row-change', []);
  nextTick(() => {
    internalUpdate.value = false;
  });
};

// ========== 上传功能 ==========

// ========== ⭐ 新增：OSS配置获取 ==========

/**
 * 获取 OSS 配置
 */
const fetchOssConfig = async () => {
  try {
    const response = await getAllConfig();
    if (response.data) {
      ossConfig.value = response.data;

      // 处理允许的文件类型（支持字符串或数组格式）
      if (typeof response.data.allowedTypes === 'string') {
        // 字符串格式: "jpg,png,gif" 或 ".jpg,.png,.gif"
        allowedFileTypes.value = response.data.allowedTypes
          .split(',')
          .map(type => type.trim().replace(/^\./, ''))  // 移除开头的点
          .filter(type => type.length > 0);
      } else if (Array.isArray(response.data.allowedTypes)) {
        // 数组格式: ["jpg", "png", "gif"]
        allowedFileTypes.value = response.data.allowedTypes;
      } else {
        // 默认允许所有类型
        allowedFileTypes.value = [];
      }

      // 单文件最大大小（MB）
      maxFileSize.value = response.data.maxFileSize || 100;

      // 批量上传最大数量
      maxUploadCount.value = response.data.maxUploadCount || 5;

      // ✅ 默认访问级别（从配置中读取）
      defaultAccessLevel.value = (response.data.defaultAccessLevel as 'PUBLIC' | 'PRIVATE') || 'PRIVATE';

      // 分片阈值（MB）- 从本地存储配置中读取（强制转换为数字）
      const threshold = response.data.localConfig?.chunkThreshold;
      chunkThreshold.value = Number(threshold) || 20;

      // 验证配置值是否有效
      if (chunkThreshold.value <= 0 || chunkThreshold.value > 10240) {
        console.warn(`⚠️ 分片阈值配置异常: ${threshold}MB，使用默认值20MB`);
        chunkThreshold.value = 20;
      }

      console.log(`✅ 配置加载成功: defaultAccessLevel=${defaultAccessLevel.value}, chunkThreshold=${chunkThreshold.value}MB, maxFileSize=${maxFileSize.value}MB`);
    }
  } catch (error) {
    console.error('获取 OSS 配置失败:', error);
    // 使用默认值
    allowedFileTypes.value = [];
    maxFileSize.value = 100;
    maxUploadCount.value = 5;
    defaultAccessLevel.value = 'PRIVATE';
    chunkThreshold.value = 20;
  }
};

// ========== ⭐ 新增：文件验证 ==========

/**
 * 上传前验证
 */
const beforeUpload = (file: File): boolean => {
  const isAllowedSize = file.size / 1024 / 1024 < maxFileSize.value;
  if (!isAllowedSize) {
    ElMessage.error(`上传文件大小不能超过 ${maxFileSize.value}MB!`);
    return false;
  }

  // 检查文件类型
  if (allowedFileTypes.value.length > 0) {
    const fileExt = file.name.split('.').pop()?.toLowerCase() || '';
    if (!allowedFileTypes.value.includes(fileExt)) {
      ElMessage.error(`不支持的文件类型: .${fileExt}`);
      return false;
    }
  }

  return true;
};

/**
 * 超出文件数量限制
 */
const handleExceed = () => {
  ElMessage.warning(`最多只能同时上传${maxUploadCount.value}个文件`);
};

/**
 * 文件变化事件
 */
const handleFileChange = (file: UploadFile, newFileList: UploadUserFile[]) => {
  // 限制文件数量
  if (newFileList.length > maxUploadCount.value) {
    ElMessage.warning(`最多只能同时上传${maxUploadCount.value}个文件`);
    newFileList.splice(maxUploadCount.value);
  }

  // 同步到组件的 uploadingFileList
  uploadingFileList.value = newFileList as UploadFileWithProgress[];

  // 初始化新文件的进度数据
  const fileIndex = uploadingFileList.value.findIndex(f => f.uid === file.uid);
  if (fileIndex !== -1) {
    // ✅ 创建新对象替换，触发 Vue 响应式更新
    uploadingFileList.value[fileIndex] = {
      ...uploadingFileList.value[fileIndex],
      progress: 0,
      startTime: undefined, // 尚未开始上传
      speed: undefined,
      statusText: '等待上传...'
    };
  }
};

// 旧的内联展开相关方法已删除，将在后续步骤中实现新的Drawer对话框上传功能

// ========== ⭐ 新增：对话框操作 ==========

/**
 * 打开上传对话框
 */
const handleAdd = async () => {
  // ✅ 使用配置的默认访问级别
  uploadForm.value.accessLevel = defaultAccessLevel.value;
  uploadForm.value.folderId = '';
  uploadingFileList.value = []; // 清空文件列表
  openUpload.value = true;

  // ⭐ 加载文件夹树数据（纯文件夹树，不含用户节点）
  try {
    const response = await getOssV2FolderTree();
    folderTreeOptions.value = response.data || [];
    console.log('✅ 文件夹树加载成功，节点数量:', folderTreeOptions.value.length);
  } catch (error) {
    console.error('❌ 加载文件夹树失败:', error);
    ElMessage.error('加载文件夹树失败');
    folderTreeOptions.value = [];
  }

  // ✅ 清空 el-upload 组件内部状态（避免上次上传的文件残留）
  nextTick(() => {
    uploadDialogRef.value?.clearFiles();
    console.log('🧹 打开上传对话框时，已清空 el-upload 内部状态');
  });
};

/**
 * 处理点击关闭按钮（右上角X按钮）
 * ✅ 先暂停正在上传的文件，再询问用户是否确认关闭
 */
const handleCloseClick = async () => {
  console.log('🖱️ 用户点击关闭按钮');

  // ✅ 检查是否有正在处理中的文件
  const processingFile = uploadingFileList.value.find(f => {
    const statusProcessing = f.status === 'uploading' || f.status === 'calculating';
    const isMerging = f.progress === 100 &&
                     f.statusText &&
                     (f.statusText.includes('合并') || f.statusText.includes('保存'));
    return statusProcessing || isMerging;
  });

  if (!processingFile) {
    // ✅ 没有正在处理的文件，直接关闭
    console.log('✅ 没有正在处理的文件，允许关闭');
    uploadingFileList.value = [];
    uploadForm.value.folderId = '';
    openUpload.value = false;
    return;
  }

  // ✅ 有文件正在处理，先暂停
  console.log(`⏸️ 检测到文件正在上传，立即暂停: ${processingFile.name}`);

  if (processingFile.isChunkUpload && processingFile.name) {
    try {
      await chunkUploadManager.pauseUpload(processingFile.name);

      const idx = uploadingFileList.value.findIndex(f => f.uid === processingFile.uid);
      if (idx !== -1) {
        uploadingFileList.value[idx] = {
          ...uploadingFileList.value[idx],
          status: 'paused',
          statusText: '已暂停'
        };
      }

      console.log(`✅ 文件已暂停: ${processingFile.name}`);
    } catch (error) {
      console.error(`❌ 暂停失败: ${processingFile.name}`, error);
    }
  }

  // ✅ 暂停完成后，弹出确认对话框
  try {
    await ElMessageBox.confirm(
      `文件"${processingFile.name}"已暂停，是否取消上传？`,
      '提示',
      {
        confirmButtonText: '取消上传',
        cancelButtonText: '继续上传',
        type: 'warning',
        distinguishCancelAndClose: true
      }
    );

    // ✅ 用户确认取消上传，取消任务
    console.log(`🚫 用户确认取消上传: ${processingFile.name}`);

    if (processingFile.isChunkUpload && processingFile.name) {
      try {
        await chunkUploadManager.cancelUpload(processingFile.name);
        console.log(`✅ 已取消分片上传: ${processingFile.name}`);
      } catch (error) {
        console.error(`❌ 取消分片上传失败: ${processingFile.name}`, error);
      }
    }

    // 清空文件列表和表单
    uploadingFileList.value = [];
    uploadForm.value.folderId = '';

    if (uploadDialogRef.value) {
      uploadDialogRef.value.clearFiles();
      console.log('🧹 已清空 el-upload 内部状态');
    }

    ElMessage.info('已取消上传');

    openUpload.value = false;
  } catch (action) {
    // 用户点击"继续上传"或关闭确认框
    if (action === 'cancel') {
      console.log('▶️ 用户选择继续上传，恢复上传...');

      if (processingFile.isChunkUpload && processingFile.raw && processingFile.name) {
        await resumeUploadWithCallbacks(processingFile);
      }

      ElMessage.info('继续上传中...');
    } else {
      console.log('▶️ 用户取消确认，恢复上传...');

      if (processingFile.isChunkUpload && processingFile.raw && processingFile.name) {
        await resumeUploadWithCallbacks(processingFile);
      }
    }
  }
};

/**
 * 处理点击取消按钮（底部取消按钮）
 */
const handleCancelClick = async () => {
  console.log('🖱️ 用户点击取消按钮');
  await handleCloseClick();
};

// ========== ⭐ 新增：上传进度事件处理 ==========

/**
 * 上传进度事件
 */
const handleProgress: UploadProps['onProgress'] = (event, file) => {
  const fileIndex = uploadingFileList.value.findIndex(f => f.uid === file.uid);
  if (fileIndex === -1) return;

  const currentFile = uploadingFileList.value[fileIndex];

  // 1. 记录开始时间（第一次进度更新时）
  if (!currentFile.startTime) {
    currentFile.startTime = Date.now();
  }

  // 2. 更新进度百分比
  currentFile.progress = event.percent;

  // 3. 计算上传速度
  if (currentFile.startTime && event.loaded > 0) {
    const elapsed = (Date.now() - currentFile.startTime) / 1000; // 秒
    if (elapsed > 0) {
      const bytesPerSecond = event.loaded / elapsed;
      currentFile.speed = formatUploadSpeed(bytesPerSecond);
    }
  }

  // 4. 更新状态文本
  if (event.percent === 100) {
    currentFile.statusText = '上传完成，正在处理...';
  } else {
    currentFile.statusText = '正在上传...';
  }

  // ✅ 创建新对象替换，触发 Vue 响应式更新
  uploadingFileList.value[fileIndex] = { ...currentFile };
};

/**
 * 上传成功事件
 */
const handleUploadSuccess: UploadProps['onSuccess'] = (response, file) => {
  const fileIndex = uploadingFileList.value.findIndex(f => f.uid === file.uid);
  if (fileIndex !== -1) {
    uploadingFileList.value[fileIndex] = {
      ...uploadingFileList.value[fileIndex],
      progress: 100,
      statusText: '✅ 上传成功'
    };
  }
};

/**
 * 上传失败事件
 */
const handleUploadError: UploadProps['onError'] = (error, file) => {
  const fileIndex = uploadingFileList.value.findIndex(f => f.uid === file.uid);
  if (fileIndex !== -1) {
    uploadingFileList.value[fileIndex] = {
      ...uploadingFileList.value[fileIndex],
      progress: 0,
      statusText: '❌ 上传失败'
    };
    console.error('文件上传失败:', file.name, error);
  }
};

/**
 * el-upload 组件的文件移除事件
 */
const handleFileRemove: UploadProps['onRemove'] = async (file, uploadFiles) => {
  const uploadFile = file as UploadFileWithProgress;

  const statusProcessing = uploadFile.status === 'uploading' ||
                          uploadFile.status === 'calculating';

  const isMerging = uploadFile.progress === 100 &&
                   uploadFile.statusText &&
                   (uploadFile.statusText.includes('合并') || uploadFile.statusText.includes('保存'));

  if (statusProcessing || isMerging) {
    console.log(`⏸️ 删除文件，先暂停上传: ${uploadFile.name}`);

    if (uploadFile.isChunkUpload && uploadFile.name) {
      try {
        await chunkUploadManager.pauseUpload(uploadFile.name);

        const idx = uploadingFileList.value.findIndex(f => f.uid === uploadFile.uid);
        if (idx !== -1) {
          uploadingFileList.value[idx] = {
            ...uploadingFileList.value[idx],
            status: 'paused',
            statusText: '已暂停'
          };
        }

        console.log(`✅ 文件已暂停: ${uploadFile.name}`);
      } catch (error) {
        console.error(`❌ 暂停失败: ${uploadFile.name}`, error);
      }
    }

    try {
      await ElMessageBox.confirm(
        `文件"${uploadFile.name}"已暂停（${uploadFile.statusText || '上传中'}），是否移除？`,
        '提示',
        {
          confirmButtonText: '移除文件',
          cancelButtonText: '保留文件',
          type: 'warning'
        }
      );

      console.log(`🗑️ 用户确认移除文件: ${uploadFile.name}`);

      if (uploadFile.isChunkUpload && uploadFile.name) {
        try {
          await chunkUploadManager.cancelUpload(uploadFile.name);
          console.log(`✅ 已取消分片上传: ${uploadFile.name}`);
        } catch (error) {
          console.error(`❌ 取消分片上传失败: ${uploadFile.name}`, error);
        }
      }

      uploadingFileList.value = uploadFiles as UploadFileWithProgress[];
      ElMessage.info(`已移除文件：${uploadFile.name}`);
    } catch {
      console.log('▶️ 用户选择保留文件，恢复上传...');

      if (uploadFile.isChunkUpload && uploadFile.raw && uploadFile.name) {
        await resumeUploadWithCallbacks(uploadFile);
      }

      ElMessage.info('已恢复上传');

      throw new Error('用户取消删除');
    }
  } else if (uploadFile.status === 'paused') {
    try {
      await ElMessageBox.confirm(
        `文件"${uploadFile.name}"处于暂停状态，是否移除？`,
        '提示',
        {
          confirmButtonText: '移除文件',
          cancelButtonText: '保留文件',
          type: 'warning'
        }
      );

      if (uploadFile.isChunkUpload && uploadFile.name) {
        try {
          await chunkUploadManager.cancelUpload(uploadFile.name);
          console.log(`✅ 已取消分片上传: ${uploadFile.name}`);
        } catch (error) {
          console.error(`❌ 取消分片上传失败: ${uploadFile.name}`, error);
        }
      }

      uploadingFileList.value = uploadFiles as UploadFileWithProgress[];
      ElMessage.info(`已移除文件：${uploadFile.name}`);
    } catch {
      console.log('✅ 用户选择保留文件');
      throw new Error('用户取消删除');
    }
  } else {
    uploadingFileList.value = uploadFiles as UploadFileWithProgress[];
  }
};

/**
 * 从列表中移除文件（自定义删除按钮）
 */
const removeUploadingFile = async (fileUid: number | string) => {
  const index = uploadingFileList.value.findIndex(f => f.uid === fileUid);
  if (index === -1) return;

  const file = uploadingFileList.value[index];

  const statusProcessing = file.status === 'uploading' || file.status === 'calculating';

  const isMerging = file.progress === 100 &&
                   file.statusText &&
                   (file.statusText.includes('合并') || file.statusText.includes('保存'));

  if (statusProcessing || isMerging) {
    console.log(`⏸️ 删除文件，先暂停上传: ${file.name}`);

    if (file.isChunkUpload && file.name) {
      try {
        await chunkUploadManager.pauseUpload(file.name);

        uploadingFileList.value[index] = {
          ...uploadingFileList.value[index],
          status: 'paused',
          statusText: '已暂停'
        };

        console.log(`✅ 文件已暂停: ${file.name}`);
      } catch (error) {
        console.error(`❌ 暂停失败: ${file.name}`, error);
      }
    }

    try {
      await ElMessageBox.confirm(
        `文件"${file.name}"已暂停（${file.statusText || '上传中'}），是否移除？`,
        '提示',
        {
          confirmButtonText: '移除文件',
          cancelButtonText: '保留文件',
          type: 'warning'
        }
      );

      console.log(`🗑️ 用户确认移除文件: ${file.name}`);

      if (file.isChunkUpload && file.name) {
        try {
          await chunkUploadManager.cancelUpload(file.name);
          console.log(`✅ 已取消分片上传: ${file.name}`);
        } catch (error) {
          console.error(`❌ 取消分片上传失败: ${file.name}`, error);
        }
      }

      uploadingFileList.value.splice(index, 1);
      ElMessage.info(`已移除文件：${file.name}`);
    } catch {
      console.log('▶️ 用户选择保留文件，恢复上传...');

      if (file.isChunkUpload && file.raw && file.name) {
        await resumeUploadWithCallbacks(file);
      }

      ElMessage.info('已恢复上传');
    }
  } else if (file.status === 'paused') {
    try {
      await ElMessageBox.confirm(
        `文件"${file.name}"处于暂停状态，是否移除？`,
        '提示',
        {
          confirmButtonText: '移除文件',
          cancelButtonText: '保留文件',
          type: 'warning'
        }
      );

      if (file.isChunkUpload && file.name) {
        try {
          await chunkUploadManager.cancelUpload(file.name);
          console.log(`✅ 已取消分片上传: ${file.name}`);
        } catch (error) {
          console.error(`❌ 取消分片上传失败: ${file.name}`, error);
        }
      }

      uploadingFileList.value.splice(index, 1);
      ElMessage.info(`已移除文件：${file.name}`);
    } catch {
      console.log('✅ 用户选择保留文件');
    }
  } else {
    uploadingFileList.value.splice(index, 1);
  }
};

// ========== ⭐ 新增：提交上传 ==========

/**
 * 提交上传
 */
const submitUpload = async () => {
  // 1. 检查文件列表
  if (uploadingFileList.value.length === 0) {
    ElMessage.warning('请选择要上传的文件');
    return;
  }

  // 2. 清理无效状态的文件
  const invalidFiles = uploadingFileList.value.filter(f =>
    f.status === 'paused' || f.status === 'exception'
  );

  if (invalidFiles.length > 0) {
    console.warn(`⚠️ 检测到 ${invalidFiles.length} 个无效状态的文件（暂停/失败），清理后重新上传`);
    uploadingFileList.value = uploadingFileList.value.filter(f =>
      f.status !== 'paused' && f.status !== 'exception'
    );
  }

  // 3. 强制清空 el-upload 内部状态
  if (uploadDialogRef.value) {
    try {
      uploadDialogRef.value.clearFiles();
      console.log('🧹 开始上传前，已清空 el-upload 内部状态');
    } catch (error) {
      console.warn('⚠️ 清空 el-upload 状态失败（可能已清空）:', error);
    }
  }

  uploadLoading.value = true;
  const successFiles: string[] = [];
  const failedFiles: string[] = [];

  try {
    // 4. 逐个上传文件
    for (const fileItem of uploadingFileList.value) {
      try {
        // ✅ 先检查文件大小
        const fileSizeMB = fileItem.size / 1024 / 1024;
        if (fileSizeMB > maxFileSize.value) {
          const errorIdx = uploadingFileList.value.findIndex(f => f.uid === fileItem.uid);
          if (errorIdx !== -1) {
            uploadingFileList.value[errorIdx] = {
              ...uploadingFileList.value[errorIdx],
              status: 'exception',
              statusText: `文件超过${maxFileSize.value}MB限制`
            };
          }
          failedFiles.push(fileItem.name);
          console.warn(`文件 ${fileItem.name} 大小 ${fileSizeMB.toFixed(2)}MB 超过限制 ${maxFileSize.value}MB`);
          continue;
        }

        // ✅ 秒传检查：计算MD5并检查文件是否已存在
        try {
          const checkIdx = uploadingFileList.value.findIndex(f => f.uid === fileItem.uid);
          if (checkIdx !== -1) {
            uploadingFileList.value[checkIdx] = {
              ...uploadingFileList.value[checkIdx],
              statusText: '检查文件...'
            };
          }

          const md5Hash = await calculateFileMD5(fileItem.raw!);

          const checkResult = await checkFileExists(
            md5Hash,
            fileItem.name,
            uploadForm.value.folderId || undefined
          );

          if (checkResult.data.exists && checkResult.data.canFastUpload) {
            // ✅ 文件已存在，执行秒传
            try {
              const targetFileName = checkResult.data.suggestedFileName || fileItem.name;
              console.log(`⚡ 秒传文件: ${fileItem.name} -> ${targetFileName}`);

              const fastUploadResult = await fastUpload(
                checkResult.data.objectId!,
                targetFileName,
                uploadForm.value.folderId || undefined,
                uploadForm.value.accessLevel
              );

              const successIdx = uploadingFileList.value.findIndex(f => f.uid === fileItem.uid);
              if (successIdx !== -1) {
                uploadingFileList.value[successIdx] = {
                  ...uploadingFileList.value[successIdx],
                  name: targetFileName,
                  progress: 100,
                  status: 'success',
                  statusText: '秒传成功',
                  isFastUpload: true
                };
              }
              successFiles.push(targetFileName);

              console.log(`✅ 秒传成功: ${targetFileName} -> ${fastUploadResult.data.objectId}`);
              continue;
            } catch (fastUploadError: any) {
              console.error(`秒传执行失败: ${fileItem.name}`, fastUploadError);
              const errorIdx = uploadingFileList.value.findIndex(f => f.uid === fileItem.uid);
              if (errorIdx !== -1) {
                uploadingFileList.value[errorIdx] = {
                  ...uploadingFileList.value[errorIdx],
                  status: 'exception',
                  statusText: '秒传失败: ' + (fastUploadError.message || '未知错误')
                };
              }
              failedFiles.push(fileItem.name);
              continue;
            }
          }
        } catch (checkError: any) {
          console.error(`秒传检查失败: ${fileItem.name}`, checkError);
          const errorIdx = uploadingFileList.value.findIndex(f => f.uid === fileItem.uid);
          if (errorIdx !== -1) {
            uploadingFileList.value[errorIdx] = {
              ...uploadingFileList.value[errorIdx],
              status: 'exception',
              statusText: '检查失败: ' + (checkError.message || '未知错误')
            };
          }
          failedFiles.push(fileItem.name);
          continue;
        }

        // 判断是否需要分片上传
        const NEED_CHUNK_SIZE = chunkThreshold.value * 1024 * 1024;

        console.log(`📊 分片阈值: ${chunkThreshold.value}MB = ${NEED_CHUNK_SIZE}字节`);
        console.log(`📊 文件大小: ${fileItem.size}字节 (${formatFileSize(fileItem.size)})`);
        console.log(`📊 判断结果: ${fileItem.size} > ${NEED_CHUNK_SIZE} = ${fileItem.size > NEED_CHUNK_SIZE}`);

        if (fileItem.size && fileItem.size > NEED_CHUNK_SIZE) {
          // 分片上传
          console.log(`✅ 启用分片上传: ${fileItem.name}`);

          const index = uploadingFileList.value.findIndex(f => f.uid === fileItem.uid);
          if (index !== -1) {
            uploadingFileList.value[index] = {
              ...fileItem,
              isChunkUpload: true,
              status: 'uploading',
              statusText: '计算MD5...'
            };
          }

          await chunkUploadManager.uploadFile(
            fileItem.raw!,
            uploadForm.value.folderId || undefined,
            uploadForm.value.accessLevel,
            {
              onProgress: (fileName, uploaded, total) => {
                const idx = uploadingFileList.value.findIndex(f => f.uid === fileItem.uid);
                if (idx !== -1) {
                  const isMerging = uploaded > total;
                  let progress = isMerging ? 100 : Math.min(100, Math.floor((uploaded / total) * 100));

                  uploadingFileList.value[idx] = {
                    ...uploadingFileList.value[idx],
                    progress: progress,
                    statusText: isMerging ? '✅ 上传完成，正在保存中...' : '正在上传...'
                  };
                }
              },
              onChunkProgress: (fileName, chunkIndex, percent) => {
                console.log(`分片 ${chunkIndex}: ${percent}%`);
              },
              onSuccess: (fileName, result) => {
                const idx = uploadingFileList.value.findIndex(f => f.uid === fileItem.uid);
                if (idx !== -1) {
                  uploadingFileList.value[idx] = {
                    ...uploadingFileList.value[idx],
                    progress: 100,
                    statusText: '上传成功',
                    status: 'success'
                  };
                }
                successFiles.push(fileName);

                const totalFiles = uploadingFileList.value.length;
                const completedFiles = uploadingFileList.value.filter(
                  f => f.status === 'success'
                ).length;

                console.log(`📊 上传进度: ${completedFiles}/${totalFiles}`);

                if (completedFiles === totalFiles) {
                  console.log('✅ 所有文件上传完成，关闭对话框');
                  ElMessage.success(`全部上传成功！共 ${totalFiles} 个文件`);
                  openUpload.value = false;
                  setTimeout(async () => {
                    await getList();
                  }, 100);
                }
              },
              onError: (fileName, error) => {
                const idx = uploadingFileList.value.findIndex(f => f.uid === fileItem.uid);
                if (idx !== -1) {
                  uploadingFileList.value[idx] = {
                    ...uploadingFileList.value[idx],
                    status: 'exception',
                    statusText: '上传失败'
                  };
                }
                failedFiles.push(fileName);
              }
            }
          );
        } else {
          // 普通上传
          console.log(`❌ 普通上传: ${fileItem.name} (未超过分片阈值)`);

          const index = uploadingFileList.value.findIndex(f => f.uid === fileItem.uid);
          if (index !== -1) {
            uploadingFileList.value[index] = {
              ...fileItem,
              isChunkUpload: false
            };
          }

          // 动态导入API
          const { uploadToFolder, uploadToDefaultFolder } = await import('#/api/ossV2/object');

          if (uploadForm.value.folderId) {
            await uploadToFolder(
              {
                file: fileItem.raw!,
                folderId: uploadForm.value.folderId,
                accessLevel: uploadForm.value.accessLevel
              },
              (percent) => {
                const idx = uploadingFileList.value.findIndex(f => f.uid === fileItem.uid);
                if (idx !== -1) {
                  uploadingFileList.value[idx] = {
                    ...uploadingFileList.value[idx],
                    progress: percent,
                    statusText: percent === 100
                      ? '上传完成，正在处理...'
                      : '正在上传...'
                  };
                }
              }
            );
          } else {
            await uploadToDefaultFolder(
              {
                file: fileItem.raw!,
                accessLevel: uploadForm.value.accessLevel
              },
              (percent) => {
                const idx = uploadingFileList.value.findIndex(f => f.uid === fileItem.uid);
                if (idx !== -1) {
                  uploadingFileList.value[idx] = {
                    ...uploadingFileList.value[idx],
                    progress: percent,
                    statusText: percent === 100
                      ? '上传完成，正在处理...'
                      : '正在上传...'
                  };
                }
              }
            );
          }

          const finalIdx = uploadingFileList.value.findIndex(f => f.uid === fileItem.uid);
          if (finalIdx !== -1) {
            uploadingFileList.value[finalIdx] = {
              ...uploadingFileList.value[finalIdx],
              progress: 100,
              status: 'success',
              statusText: '上传成功'
            };
          }
          successFiles.push(fileItem.name);
        }
      } catch (error: any) {
        const errorIdx = uploadingFileList.value.findIndex(f => f.uid === fileItem.uid);
        if (errorIdx !== -1) {
          uploadingFileList.value[errorIdx] = {
            ...uploadingFileList.value[errorIdx],
            status: 'exception',
            statusText: '上传失败'
          };
        }
        failedFiles.push(fileItem.name);
        console.error(`文件 ${fileItem.name} 上传失败:`, error);
      }
    }

    // 5. 显示结果提示
    if (successFiles.length > 0 && failedFiles.length === 0) {
      ElMessage.success(`全部上传成功！共 ${successFiles.length} 个文件`);
      openUpload.value = false;
      await getList();
    } else if (successFiles.length > 0 && failedFiles.length > 0) {
      ElMessage.warning(`上传完成：成功 ${successFiles.length} 个，失败 ${failedFiles.length} 个`);
    } else if (failedFiles.length > 0) {
      ElMessage.error(`全部上传失败！共 ${failedFiles.length} 个文件`);
    }
  } finally {
    uploadLoading.value = false;
  }
};

// ========== ⭐ 新增：暂停/继续/重试 ==========

/**
 * 暂停分片上传
 */
const pauseChunkUpload = (file: UploadFileWithProgress) => {
  if (file.isChunkUpload && file.name) {
    const idx = uploadingFileList.value.findIndex(f => f.uid === file.uid);
    if (idx !== -1 && uploadingFileList.value[idx].status === 'paused') {
      console.warn('⚠️ 已暂停，请勿重复点击暂停按钮');
      return;
    }

    chunkUploadManager.pauseUpload(file.name);

    if (idx !== -1) {
      uploadingFileList.value[idx] = {
        ...uploadingFileList.value[idx],
        statusText: '已暂停',
        status: 'paused'
      };
    }
  }
};

/**
 * 恢复分片上传
 */
const resumeChunkUpload = async (file: UploadFileWithProgress) => {
  if (file.isChunkUpload && file.raw && file.name) {
    const idx = uploadingFileList.value.findIndex(f => f.uid === file.uid);
    if (idx !== -1 && uploadingFileList.value[idx].status === 'uploading') {
      console.warn('⚠️ 正在上传中，请勿重复点击继续按钮');
      return;
    }

    try {
      if (idx !== -1) {
        uploadingFileList.value[idx] = {
          ...uploadingFileList.value[idx],
          status: 'uploading',
          statusText: '恢复中...'
        };
      }

      await chunkUploadManager.resumeUpload(
        file.name,
        file.raw,
        uploadForm.value.folderId || undefined,
        uploadForm.value.accessLevel,
        {
          onProgress: (fileName, uploaded, total) => {
            const progressIdx = uploadingFileList.value.findIndex(f => f.uid === file.uid);
            if (progressIdx !== -1) {
              const isMerging = uploaded > total;
              let progress = isMerging ? 100 : Math.min(100, Math.floor((uploaded / total) * 100));

              uploadingFileList.value[progressIdx] = {
                ...uploadingFileList.value[progressIdx],
                progress: progress,
                statusText: isMerging ? '✅ 上传完成，正在保存中...' : '正在上传...'
              };
            }
          },
          onChunkProgress: (fileName, chunkIndex, percent) => {
            console.log(`分片 ${chunkIndex}: ${percent}%`);
          },
          onSuccess: async (fileName, result) => {
            const successIdx = uploadingFileList.value.findIndex(f => f.uid === file.uid);
            if (successIdx !== -1) {
              uploadingFileList.value[successIdx] = {
                ...uploadingFileList.value[successIdx],
                status: 'success',
                progress: 100,
                statusText: '上传成功'
              };
            }
            ElMessage.success(`${fileName} 上传成功`);

            const totalFiles = uploadingFileList.value.length;
            const completedFiles = uploadingFileList.value.filter(
              f => f.status === 'success'
            ).length;

            console.log(`📊 上传进度: ${completedFiles}/${totalFiles}`);

            if (completedFiles === totalFiles) {
              console.log('✅ 所有文件上传完成，关闭对话框');
              ElMessage.success(`全部上传成功！共 ${totalFiles} 个文件`);
              openUpload.value = false;
              setTimeout(async () => {
                await getList();
              }, 100);
            }
          },
          onError: (fileName, error) => {
            const errorIdx = uploadingFileList.value.findIndex(f => f.uid === file.uid);
            if (errorIdx !== -1) {
              uploadingFileList.value[errorIdx] = {
                ...uploadingFileList.value[errorIdx],
                status: 'exception',
                statusText: '上传失败: ' + (error as Error).message
              };
            }
            ElMessage.error(`${fileName} 上传失败: ${(error as Error).message}`);
          }
        }
      );
    } catch (error) {
      const errorIdx = uploadingFileList.value.findIndex(f => f.uid === file.uid);
      if (errorIdx !== -1) {
        uploadingFileList.value[errorIdx] = {
          ...uploadingFileList.value[errorIdx],
          status: 'exception',
          statusText: '恢复失败'
        };
      }
      ElMessage.error('恢复上传失败');
    }
  }
};

/**
 * 重试分片上传
 */
const retryChunkUpload = async (file: UploadFileWithProgress) => {
  if (file.isChunkUpload && file.raw && file.name) {
    const idx = uploadingFileList.value.findIndex(f => f.uid === file.uid);
    if (idx !== -1 && uploadingFileList.value[idx].status === 'uploading') {
      console.warn('⚠️ 正在上传中，请勿重复点击重试按钮');
      return;
    }

    try {
      if (idx !== -1) {
        uploadingFileList.value[idx] = {
          ...uploadingFileList.value[idx],
          statusText: '重试中...',
          status: 'uploading'
        };
      }

      await chunkUploadManager.uploadFile(
        file.raw,
        uploadForm.value.folderId || undefined,
        uploadForm.value.accessLevel,
        {
          onProgress: (fileName, uploaded, total) => {
            const progressIdx = uploadingFileList.value.findIndex(f => f.uid === file.uid);
            if (progressIdx !== -1) {
              const isMerging = uploaded > total;
              let progress = isMerging ? 100 : Math.min(100, Math.floor((uploaded / total) * 100));

              uploadingFileList.value[progressIdx] = {
                ...uploadingFileList.value[progressIdx],
                progress: progress,
                statusText: isMerging ? '✅ 上传完成，正在保存中...' : '正在上传...'
              };
            }
          },
          onSuccess: (fileName, result) => {
            const successIdx = uploadingFileList.value.findIndex(f => f.uid === file.uid);
            if (successIdx !== -1) {
              uploadingFileList.value[successIdx] = {
                ...uploadingFileList.value[successIdx],
                progress: 100,
                statusText: '上传成功',
                status: 'success'
              };
            }
          },
          onError: (fileName, error) => {
            const errorIdx = uploadingFileList.value.findIndex(f => f.uid === file.uid);
            if (errorIdx !== -1) {
              uploadingFileList.value[errorIdx] = {
                ...uploadingFileList.value[errorIdx],
                status: 'exception',
                statusText: '上传失败'
              };
            }
          }
        }
      );
    } catch (error) {
      const errorIdx = uploadingFileList.value.findIndex(f => f.uid === file.uid);
      if (errorIdx !== -1) {
        uploadingFileList.value[errorIdx] = {
          ...uploadingFileList.value[errorIdx],
          status: 'exception',
          statusText: '重试失败'
        };
      }
    }
  }
};

/**
 * 辅助函数：恢复上传时传入完整的回调函数
 */
const resumeUploadWithCallbacks = async (file: UploadFileWithProgress) => {
  try {
    await chunkUploadManager.resumeUpload(
      file.name,
      file.raw,
      uploadForm.value.folderId || undefined,
      uploadForm.value.accessLevel,
      {
        onProgress: (fileName, uploaded, total) => {
          const progressIdx = uploadingFileList.value.findIndex(f => f.uid === file.uid);
          if (progressIdx !== -1) {
            const isMerging = uploaded > total;
            let progress = isMerging ? 100 : Math.min(100, Math.floor((uploaded / total) * 100));

            uploadingFileList.value[progressIdx] = {
              ...uploadingFileList.value[progressIdx],
              progress: progress,
              statusText: isMerging ? '✅ 上传完成，正在保存中...' : '正在上传...'
            };
          }
        },
        onChunkProgress: (fileName, chunkIndex, percent) => {
          console.log(`分片 ${chunkIndex}: ${percent}%`);
        },
        onSuccess: async (fileName, result) => {
          const successIdx = uploadingFileList.value.findIndex(f => f.uid === file.uid);
          if (successIdx !== -1) {
            uploadingFileList.value[successIdx] = {
              ...uploadingFileList.value[successIdx],
              status: 'success',
              progress: 100,
              statusText: '上传成功'
            };
          }
          ElMessage.success(`${fileName} 上传成功`);

          const totalFiles = uploadingFileList.value.length;
          const completedFiles = uploadingFileList.value.filter(f => f.status === 'success').length;

          if (completedFiles === totalFiles) {
            console.log('✅ 所有文件上传完成，关闭对话框');
            ElMessage.success(`全部上传成功！共 ${totalFiles} 个文件`);
            openUpload.value = false;
            setTimeout(async () => {
              await getList();
            }, 100);
          }
        },
        onError: (fileName, error) => {
          const errorIdx = uploadingFileList.value.findIndex(f => f.uid === file.uid);
          if (errorIdx !== -1) {
            uploadingFileList.value[errorIdx] = {
              ...uploadingFileList.value[errorIdx],
              status: 'exception',
              statusText: '上传失败: ' + (error as Error).message
            };
          }
          ElMessage.error(`${fileName} 上传失败: ${(error as Error).message}`);
        }
      }
    );
  } catch (error) {
    console.error(`❌ 恢复上传失败: ${file.name}`, error);
    const errorIdx = uploadingFileList.value.findIndex(f => f.uid === file.uid);
    if (errorIdx !== -1) {
      uploadingFileList.value[errorIdx] = {
        ...uploadingFileList.value[errorIdx],
        status: 'exception',
        statusText: '恢复失败'
      };
    }
    ElMessage.error('恢复上传失败');
  }
};

// ========== ⭐ 新增：辅助函数 ==========

/**
 * 判断是否为图片文件
 */
const isImageFile = (fileName: string): boolean => {
  const ext = getFileExtension(fileName);
  const imageExts = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg', 'ico'];
  return imageExts.includes(ext.toLowerCase());
};

/**
 * 判断是否为视频文件
 */
const isVideoFile = (fileName: string): boolean => {
  const ext = getFileExtension(fileName);
  const videoExts = ['mp4', 'avi', 'mov', 'wmv', 'flv', 'mkv', 'webm'];
  return videoExts.includes(ext.toLowerCase());
};

/**
 * 获取文件扩展名
 */
const getFileExtension = (fileName: string): string => {
  if (!fileName) return '';
  const lastDotIndex = fileName.lastIndexOf('.');
  if (lastDotIndex === -1) return '';
  return fileName.substring(lastDotIndex + 1);
};

/**
 * 获取进度条颜色
 */
const getProgressColor = (percent?: number, status?: UploadStatus) => {
  if (status === 'success') return '#67c23a';
  if (status === 'error') return '#f56c6c';
  if (!percent) return '#409eff';
  if (percent < 30) return '#f56c6c';
  if (percent < 70) return '#e6a23c';
  if (percent < 100) return '#409eff';
  return '#67c23a';
};

/**
 * 获取分片进度
 */
const getChunkProgress = (file: UploadFileWithProgress): number => {
  return file.progress || 0;
};

/**
 * 格式化上传速度
 */
const formatUploadSpeed = (bytesPerSecond: number): string => {
  const units = ['B/s', 'KB/s', 'MB/s', 'GB/s'];
  let index = 0;
  let speed = bytesPerSecond;

  while (speed >= 1024 && index < units.length - 1) {
    speed /= 1024;
    index++;
  }

  return `${speed.toFixed(2)} ${units[index]}`;
};


// ========== 预览和下载功能 ==========

/**
 * 预览文件
 */
const handlePreview = async (row: OssV2Object) => {
  previewRow.value = row;
  previewTitle.value = row.fileName || '文件预览';

  // 获取访问URL
  try {
    const { getAccessUrl } = await import('#/api/ossV2/object');
    const response = await getAccessUrl(row.id!);
    previewUrl.value = response.data?.url || '';

    // 判断文件类型
    if (isPDF(row.fileType)) {
      previewType.value = 'pdf';
    } else if (isImage(row.fileType)) {
      previewType.value = 'image';
    } else if (isVideo(row.fileType)) {
      previewType.value = 'video';
    } else if (isAudio(row.fileType)) {
      previewType.value = 'audio';
    } else {
      previewType.value = 'other';
    }

    openPreview.value = true;
  } catch (error) {
    console.error('获取预览URL失败:', error);
    ElMessage.error('获取预览URL失败');
  }
};

/**
 * 下载文件
 */
const handleDownload = async (row: OssV2Object) => {
  try {
    const { downloadOssV2Object } = await import('#/api/ossV2/object');
    await DownloadUtil.downloadFromApi(
      () => downloadOssV2Object(row.id!),
      {
        filename: row.fileName || 'download',
        successMessage: '下载开始'
      }
    );
  } catch (error) {
    console.error('下载失败:', error);
    ElMessage.error('下载失败');
  }
};

/**
 * 删除文件（个人文件库）
 */
const handleDelete = async (row: OssV2Object) => {
  // 1. 检查是否已删除
  if (row.deletedOwner === 1) {
    ElMessage.warning('该文件已被删除');
    return;
  }

  // 2. 确认删除
  try {
    await ElMessageBox.confirm(
      `确定要删除文件"${row.fileName}"吗？`,
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    );

    // 3. 调用后端API删除
    loading.value = true;
    const { deleteByOwner } = await import('#/api/ossV2/object');
    await deleteByOwner(row.id!);

    ElMessage.success('删除成功');

    // 4. 刷新文件列表
    await getList();

  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除文件失败:', error);
      ElMessage.error('删除失败');
    }
  } finally {
    loading.value = false;
  }
};

// ========== 监听 fileList 变化，保持选中状态 ==========

watch(fileList, (newFileList) => {
  if (!fileTableRef.value) return;

  nextTick(() => {
    if (props.multiple) {
      const filesToSelect = newFileList.filter(file =>
        currentSelectedFiles.value.some(selected => selected.id === file.id)
      );
      if (filesToSelect.length > 0) {
        fileTableRef.value.setCheckboxRow(filesToSelect, true);
      }
    } else {
      if (currentSelectedFile.value && fileTableRef.value) {
        const fileInCurrentPage = newFileList.find(file =>
          file.id === currentSelectedFile.value?.id
        );
        if (fileInCurrentPage) {
          fileTableRef.value.setRadioRow(fileInCurrentPage);
        }
      }
    }
  });
}, { deep: true });

// ========== ✅ 新增：监听 selectedFiles 变化，更新图片URL ==========

watch(selectedFiles, async () => {
  await initFileUrls();
}, { deep: true });
</script>

<style scoped>
.oss-object-select-drawer {
  width: 100%;
}

.single-select {
  width: 100%;
}

.multiple-select {
  width: 100%;
}

.tags-container {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 8px;
  padding: 1px 11px;
  border: 1.5px solid var(--el-border-color);
  border-radius: var(--el-border-radius-base);
  min-height: 40px;
  background-color: var(--el-fill-color-blank);
  transition: border-color 0.2s cubic-bezier(0.645, 0.045, 0.355, 1);
}

.tags-container:hover {
  border-color: var(--el-border-color-hover);
}

.tags-container.is-disabled {
  background-color: var(--el-disabled-bg-color);
  border-color: var(--el-disabled-border-color);
  cursor: not-allowed;
}

.tags-container.is-disabled .placeholder-text {
  color: var(--el-text-color-placeholder);
}

.tags-content {
  flex: 1;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px;
  min-height: 32px;
  padding: 3px 0;
}

.placeholder-text {
  color: var(--el-text-color-placeholder);
  font-size: 14px;
  line-height: 1;
}

.buttons-container {
  display: flex;
  align-items: center;
  gap: 5px;
  flex-shrink: 0;
  padding: 4px 0;
}

.file-tag {
  margin: 0;
}

.add-button,
.clear-button {
  margin: 0;
}

.file-select-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow-x: hidden;
}

.folder-tree-panel {
  height: 100%;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.file-list-panel {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow-x: hidden;
}

.search-form {
  display: flex;
  justify-content:space-between;
  align-items:flex-start;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
  flex-shrink: 0;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e4e7ed;

  .el-form-item {
    margin-bottom: 0;
    margin-right: 0;

    &:has(.el-input) {
      min-width: 200px;
    }
  }

  /*  按钮组（所有按钮在一行） */
  .button-group {
    display: flex;
    align-items: center;
    gap: 8px;
    width: 100%;

    .el-button {
      margin: 0;
    }
  }
}

.table-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow-x: hidden;
  overflow-y: hidden;
}

.drawer-footer {
  display: flex;
  justify-content: center;
  gap: 12px;
  padding-bottom: 15px;
  padding-top: 5px;
}

.selected-files-panel {
  margin: 8px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 8px;
  max-height: 120px;
  overflow-y: auto;
}

.selected-tags-container {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.selected-file-tag {
  margin: 0;
}

/* ========== ✅ 新增：文件限制提示样式（类型 + 大小） ========== */
.file-restrictions-hint {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 12px 16px;
  background-color: #ecf5ff;
  border: 1px solid #d9ecff;
  border-radius: 4px;
  margin-bottom: 16px;
  font-size: 13px;
  color: #409eff;
}

.file-restrictions-hint .hint-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.file-restrictions-hint .el-icon {
  font-size: 16px;
  flex-shrink: 0;
}

.file-restrictions-hint .hint-text {
  flex: 1;
  line-height: 1.6;
}

/* 兼容旧的样式名 */
.allowed-types-hint {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background-color: #ecf5ff;
  border: 1px solid #d9ecff;
  border-radius: 4px;
  margin-bottom: 16px;
  font-size: 13px;
  color: #409eff;
}

.allowed-types-hint .el-icon {
  font-size: 16px;
  flex-shrink: 0;
}

.allowed-types-hint .hint-text {
  flex: 1;
  line-height: 1.6;
}

/* 上传区域样式 */
.upload-panel {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 16px;
  flex-shrink: 0;
}

.upload-area {
  border: 2px dashed #d9d9d9;
  border-radius: 6px;
  padding: 40px;
  text-align: center;
  background: #fff;
}

.upload-icon {
  font-size: 67px;
  color: #c0c4cc;
}

.upload-text {
  font-size: 14px;
  color: #606266;
  margin-top: 16px;
}

.upload-text em {
  color: #409eff;
  font-style: normal;
}

/* 调整 vxe-table 样式 */
:deep(.vxe-table) {
  flex: 1;
  overflow: hidden;
}

/* 防止表格产生水平滚动条 */
:deep(.vxe-table--render-wrapper) {
  overflow-x: hidden !important;
}

:deep(.vxe-table--body-wrapper) {
  overflow-x: hidden !important;
}

/* 确保抽屉内容不会产生水平滚动 */
:deep(.vxe-drawer--wrapper) {
  overflow-x: hidden;
}

:deep(.vxe-drawer--body) {
  overflow-x: hidden;
}

/* 调整搜索表单的响应式布局 */
@media (max-width: 1200px) {
  .search-form {
    flex-direction: column;
    align-items: stretch;
  }

  .search-form .el-form-item {
    margin-bottom: 8px;
  }
}

/* ========== 预览对话框样式 ========== */
.preview-container {
  height: 600px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f5f5;
}

.preview-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

/* ========== ✅ 新增：只读展示模式样式 ========== */

.readonly-display {
  width: 100%;
}

/* 图片预览网格 */
.image-grid-display,
.mixed-display .image-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 12px;
  padding: 12px;
}

.image-grid-display .preview-item,
.mixed-display .preview-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.cursor-pointer {
  cursor: pointer;
}

.preview-image {
  width: 120px;
  height: 120px;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
  cursor: pointer;
  transition: transform 0.2s;
}

.preview-image:hover {
  transform: scale(1.05);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.image-slot {
  width: 120px;
  height: 120px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background-color: #f5f7fa;
  color: #909399;
  font-size: 12px;
}

.file-name {
  font-size: 12px;
  color: #606266;
  text-align: center;
  word-break: break-all;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 混合展示模式 */
.mixed-display {
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 16px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.image-section,
.file-section {
  display: flex;
  flex-direction: column;
}

/* 文件列表 */
.list-display,
.file-section .file-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.file-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.file-item:hover {
  background-color: #ecf5ff;
}

.file-item .el-icon {
  font-size: 20px;
  color: #409eff;
}

.file-name-text {
  flex: 1;
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-size {
  font-size: 12px;
  color: #909399;
}

/* ========== ⭐ 新增：上传文件列表样式 ========== */
.upload-file-list {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.upload-file-item-compact {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 8px 12px;
  background-color: #f5f7fa;
  transition: all 0.2s;
}

.upload-file-item-compact:hover {
  background-color: #ecf5ff;
  border-color: #d9ecff;
}

.file-row-main {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 6px;
}

.file-name-section {
  flex-shrink: 0;
  width: 200px;
  display: flex;
  align-items: center;
  gap: 8px;
  overflow: hidden;
}

.file-type-icon {
  font-size: 18px;
  flex-shrink: 0;
}

.image-icon {
  color: #409eff;
}

.video-icon {
  color: #67c23a;
}

.default-icon {
  color: #909399;
}

.file-name-text {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 14px;
  color: #303133;
}

.progress-section {
  flex: 1;
  min-width: 0;
}

.compact-progress {
  width: 100%;
}

.status-icon-section {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 4px;
  min-width: 80px;
  justify-content: center;
}

.status-icon {
  font-size: 18px;
}

.success-icon {
  color: #67c23a;
}

.error-icon {
  color: #f56c6c;
}

.uploading-icon {
  color: #409eff;
}

.is-spin {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.delete-section {
  flex-shrink: 0;
}

.delete-btn {
  font-size: 16px;
  color: #909399;
  cursor: pointer;
  transition: color 0.2s;
}

.delete-btn:hover {
  color: #f56c6c;
}

.file-row-details {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-left: 26px;
  font-size: 12px;
  color: #909399;
}

.file-size-text {
  flex-shrink: 0;
}

.upload-speed-text {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #409eff;
}

.status-text-small {
  flex: 1;
  color: #606266;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  line-height: 1.5;
}

.footer-buttons-center {
  display: flex;
  justify-content: center;
  gap: 12px;
}

.hide-file-list :deep(.el-upload-list) {
  display: none;
}

/* === 单选输入框缩略图 === */
.input-thumb {
  display: flex;
  align-items: center;
  height: 100%;
  cursor: pointer;
}
.thumb-image {
  width: 28px;
  height: 28px;
  object-fit: cover;
  border-radius: 4px;
}
.thumb-type-block {
  width: 28px;
  height: 28px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.thumb-type-label {
  font-size: 9px;
  color: #fff;
  font-weight: bold;
  line-height: 1;
}

/* === 多选标签缩略图 === */
.tag-thumb {
  display: inline-flex;
  align-items: center;
  margin-right: 4px;
  cursor: pointer;
  flex-shrink: 0;
}
.tag-thumb-image {
  width: 20px;
  height: 20px;
  object-fit: cover;
  border-radius: 3px;
}
.tag-type-block {
  width: 20px;
  height: 20px;
  border-radius: 3px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.tag-type-label {
  font-size: 7px;
  color: #fff;
  font-weight: bold;
  line-height: 1;
}
.file-tag-with-thumb {
  display: inline-flex;
  align-items: center;
  gap: 0;
}
.file-tag-with-thumb :deep(.el-tag__content) {
  display: inline-flex;
  align-items: center;
}

/* === 表格缩略图列 === */
.table-thumb {
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}
.table-thumb-image {
  width: 36px;
  height: 36px;
  object-fit: cover;
  border-radius: 4px;
}
.table-type-block {
  width: 36px;
  height: 36px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.table-type-label {
  font-size: 10px;
  color: #fff;
  font-weight: bold;
  line-height: 1;
}

/* === 底部已选面板标签 === */
.selected-file-tag-with-thumb {
  display: inline-flex;
  align-items: center;
  gap: 0;
}
.selected-file-tag-with-thumb :deep(.el-tag__content) {
  display: inline-flex;
  align-items: center;
}
</style>
