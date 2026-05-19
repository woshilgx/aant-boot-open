<template>
  <div>
    <!-- 头像展示 -->
    <div class="avatar-container" @click="editCropper">
      <!-- 有头像时显示图片 -->
      <img v-if="hasAvatar" :src="displayImg" class="img-circle img-lg" />
      <!-- 无头像时显示上传提示 -->
      <div v-else class="avatar-placeholder">
        <el-icon class="placeholder-icon"><Camera /></el-icon>
        <span class="placeholder-text">点击上传头像</span>
      </div>
      <div class="avatar-overlay">
        <el-icon><Camera /></el-icon>
      </div>
    </div>

    <!-- 裁剪对话框 -->
    <el-dialog :title="title" v-model="open" width="800px" :before-close="handleClose" draggable>
      <el-row>
        <el-col :xs="24" :md="12" :style="{ width: '350px', height: '350px' }">
          <cropper
            ref="cropperRef"
            class="cropper"
            :src="options.img"
            :stencil-props="{
                aspectRatio: 1,
                movable: true,
                resizable: true,
                scalable: true,
                size: { width: 200, height: 200 }
              }"
            image-restriction="fit-area"
            :resize-image="{ adjustStencil: false }"
            :transitions="true"
            @change="handleChange"
          />
        </el-col>

        <el-col :xs="24" :md="12" :style="{ height: '350px' }">
          <div class="preview-title">预览效果</div>
          <div class="avatar-upload-preview">
            <img :src="previews.url" />
          </div>
          <div class="preview-info" v-if="previews.coordinates">
            <p>尺寸: {{ Math.round(previews.coordinates.width) }} × {{ Math.round(previews.coordinates.height) }} 像素</p>
            <p>格式: {{ currentFileType }}</p>
          </div>
        </el-col>
      </el-row>

      <br />

      <!-- 操作按钮 - 优化后的紧凑布局 -->
      <div class="button-group">
        <el-upload
          action="#"
          :http-request="requestUpload"
          :show-file-list="false"
          :before-upload="beforeUpload"
        >
          <el-tooltip content="选择图片" placement="top">
            <el-button size="small">
              <el-icon><Upload /></el-icon>
            </el-button>
          </el-tooltip>
        </el-upload>

        <el-tooltip content="放大" placement="top">
          <el-button :icon="ZoomIn" size="small" @click="zoom(2)"></el-button>
        </el-tooltip>

        <el-tooltip content="缩小" placement="top">
          <el-button :icon="ZoomOut" size="small" @click="zoom(0.5)"></el-button>
        </el-tooltip>

        <el-tooltip content="向左旋转" placement="top">
          <el-button :icon="RefreshLeft" size="small" @click="rotate(-45)"></el-button>
        </el-tooltip>

        <el-tooltip content="向右旋转" placement="top">
          <el-button :icon="RefreshRight" size="small" @click="rotate(45)"></el-button>
        </el-tooltip>
        
        <el-tooltip content="水平翻转" placement="top">
          <el-button :icon="Switch" size="small" @click="flip(true, false)"></el-button>
        </el-tooltip>
        
        <el-tooltip content="垂直翻转" placement="top">
          <el-button :icon="Sort" size="small" @click="flip(false, true)"></el-button>
        </el-tooltip>

        <el-tooltip content="重置" placement="top">
          <el-button :icon="Refresh" size="small" @click="reset"></el-button>
        </el-tooltip>
		
        <div style="padding-left: 240px;">
			<el-button  type="primary" size="small" @click="uploadImg" :loading="uploading">提交</el-button>
		</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, nextTick, watch, computed } from 'vue'
import { ElMessage, ElLoading } from 'element-plus'
import { Upload, ZoomIn, ZoomOut, RefreshLeft, RefreshRight, Camera, Refresh, Sort, Switch} from '@element-plus/icons-vue'
import { Cropper } from 'vue-advanced-cropper'
import 'vue-advanced-cropper/dist/style.css'
import { uploadAvatar } from '#/api/system/user'
import { useUserStore } from '@vben/stores' 

const props = defineProps({
  user: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['updateSuccess']) 

const cropperRef = ref(null)
const open = ref(false)
const title = ref('修改头像')
const uploading = ref(false)
const currentFileType = ref('image/jpeg') // 默认格式

// 默认头像（可以是本地图片或在线图片）
const defaultAvatar = '/src/assets/images/default-avatar.png' // 你可以替换为你的默认头像路径

// 计算属性：判断是否有头像
const hasAvatar = computed(() => {
  return props.user?.avatar && props.user.avatar !== '' && props.user.avatar !== null
})

// 计算属性，用于显示头像
const displayImg = computed(() => {
  if (hasAvatar.value) {
    // 如果头像路径已经是完整URL，直接返回；否则拼接基础URL
    if (props.user.avatar.startsWith('http') || props.user.avatar.startsWith('data:')) {
      return props.user.avatar
    }
    return import.meta.env.VITE_GLOB_API_URL + props.user.avatar
  }
  return defaultAvatar
})

const options = reactive({
  img: hasAvatar.value ? displayImg.value : defaultAvatar
})

const previews = reactive({
  url: '',
  coordinates: null
})

// 监听用户数据变化，更新头像
watch(() => props.user, (newUser) => {
  if (newUser?.avatar) {
    // 更新裁剪器中的图片源
    if (newUser.avatar.startsWith('http') || newUser.avatar.startsWith('data:')) {
      options.img = newUser.avatar
    } else {
      options.img = import.meta.env.VITE_GLOB_API_URL + newUser.avatar
    }
  } else {
    options.img = defaultAvatar
  }
  
  // 重置预览
  previews.url = ''
  previews.coordinates = null
}, { immediate: true, deep: true })

const editCropper = () => {
  open.value = true
  nextTick(() => {
    if (cropperRef.value) {
      cropperRef.value.refresh()
    }
  })
}

const handleClose = (done) => {
  if (uploading.value) {
    ElMessage.warning('正在上传中，请稍候')
    return false
  }
  done()
}

const requestUpload = () => {}

const beforeUpload = (file) => {
  if (!file.type.startsWith('image/')) {
    ElMessage.error('请上传图片类型的文件！')
    return false
  }

  if (file.size / 1024 / 1024 > 5) {
    ElMessage.error('上传图片不能超过 5MB！')
    return false
  }

  // 记录文件类型
  currentFileType.value = file.type

  const reader = new FileReader()
  reader.onload = () => {
    options.img = reader.result
    nextTick(() => {
      cropperRef.value?.refresh()
    })
  }
  reader.readAsDataURL(file)

  return false
}

const handleChange = (data) => {
  if (data.canvas) {
    previews.url = data.canvas.toDataURL()
  }

  previews.coordinates = data.coordinates
}

// 图片缩放
const zoom = (factor) => {
  if (cropperRef.value) {
    cropperRef.value.zoom(factor)
  }
}

//图片旋转
const rotate = (angle) => {
  cropperRef.value?.rotate(angle)
}

//图片翻转
const flip = (x, y) => {
  const { image } = cropperRef.value?.getResult();
  if (image.transforms.rotate % 180 !== 0) {
    cropperRef.value?.flip(!x, !y);
  } else {
    cropperRef.value?.flip(x, y);
  }
}

const reset = () => {
  cropperRef.value?.reset()
}

const uploadImg = async () => {
  const result = cropperRef.value?.getResult()

  if (!result?.canvas) {
    ElMessage.error('请裁剪后再提交')
    return
  }

  uploading.value = true
  const loading = ElLoading.service({
    lock: true,
    text: '头像上传中...',
    background: 'rgba(0, 0, 0, 0.5)'
  })

  try {
    // 根据原始文件类型确定输出格式和质量
    let mimeType = currentFileType.value
    let quality = 0.9
    
    if (mimeType === 'image/jpeg' || mimeType === 'image/jpg') {
      mimeType = 'image/jpeg'
    } else if (mimeType === 'image/png') {
      mimeType = 'image/png'
    } else if (mimeType === 'image/gif') {
      mimeType = 'image/png'
    } else {
      mimeType = 'image/png'
    }

    result.canvas.toBlob(async (blob) => {
      if (!blob) {
        result.canvas.toBlob(async (fallbackBlob) => {
          if (!fallbackBlob) {
            loading.close()
            uploading.value = false
            return ElMessage.error('生成图片失败')
          }
          await uploadBlob(fallbackBlob, loading)
        }, 'image/png', 0.9)
        return
      }
      
      await uploadBlob(blob, loading)
    }, mimeType, quality)
  } catch (error) {
    loading.close()
    uploading.value = false
    ElMessage.error('处理图片时发生错误: ' + error.message)
  }
}

// 提取上传逻辑为单独函数
const uploadBlob = async (blob, loading) => {
  const formData = new FormData()
  formData.append('avatarfile', blob)

  try {
    const res = await uploadAvatar(formData)
    if (res.code === 200) {
      const newAvatarUrl = res.imgUrl // 服务器返回的可能是相对路径
	  const userStore = useUserStore()
	  userStore.updateUserAvatar(newAvatarUrl)
      emit('updateSuccess', newAvatarUrl) // 传递新头像URL给父组件
      open.value = false
	  ElMessage.success('头像上传成功')
    } else {
      ElMessage.error(res.msg || '上传失败')
    }
  } catch (err) {
    ElMessage.error('上传失败: ' + err.message)
  } finally {
    uploading.value = false
    loading.close()
  }
}
</script>

<style scoped>
.avatar-container {
  position: relative;
  display: inline-block;
  cursor: pointer;
  border-radius: 50%;
  overflow: hidden;
  width: 120px;
  height: 120px;
  background: #f5f7fa;
/*  border: 2px dashed #dcdfe6; */
  transition: all 0.3s ease;
}

.avatar-container:hover {
  transform: scale(1.05);
  box-shadow: 0 0 15px rgba(64, 158, 255, 0.5);
  border-color: #409eff;
}

.avatar-container:hover .avatar-overlay {
  opacity: 1;
}

.img-circle {
  border-radius: 50%;
  object-fit: cover;
  display: block;
  border: 3px solid #fff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.15);
  width: 100%;
  height: 100%;
}

.img-lg {
  width: 120px;
  height: 120px;
}

/* 头像占位符样式 */
.avatar-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: #909399;
  transition: color 0.3s ease;
}

.avatar-container:hover .avatar-placeholder {
  color: #409eff;
}

.placeholder-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.placeholder-text {
  font-size: 12px;
  text-align: center;
  line-height: 1.2;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: 0.3s ease;
  color: white;
  font-size: 24px;
}

.avatar-upload-preview {
  width: 200px;
  height: 200px;
  border-radius: 50%;
  overflow: hidden;
  border: 2px solid #e6ebf5;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  margin: 0 auto;
}

.avatar-upload-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-title {
  text-align: center;
  margin-bottom: 10px;
  font-weight: 600;
  color: #303133;
}

.preview-info {
  text-align: center;
  margin-top: 15px;
  font-size: 12px;
  color: #606266;
}

.preview-info p {
  margin: 5px 0;
}

.cropper {
  width: 100%;
  height: 100%;
  border-radius: 8px;
  overflow: hidden;
}

/* 按钮组样式 - 紧凑布局 */
.button-group {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  justify-content: left;
  align-items: center;
}

.button-group .el-button {
  margin: 0;
}

.button-group .el-upload {
  margin: 0;
}
</style>