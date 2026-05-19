<template>
  <div class="aa-tinymce-editor">
    <Editor
      :id="editorId"
      :license-key="licenseKey"
      :init="mergedInitOptions"
      :model-value="modelValue"
      @update:model-value="handleInput"
    />
  </div>
</template>

<script>
import Editor from '@tinymce/tinymce-vue'

export default {
  name: 'AaTinymceEditor',
  components: {
    Editor
  },
  props: {
    // 双向绑定的内容
    modelValue: {
      type: String,
      default: ''
    },
    // 编辑器高度
    height: {
      type: [Number, String],
      default: 500
    },
    // 自定义初始化配置
    initOptions: {
      type: Object,
      default: () => ({})
    },
    // 是否显示菜单栏
    menubar: {
      type: Boolean,
      default: true
    },
    // 工具栏配置
    toolbar: {
      type: [String, Array],
      default: 'undo redo | styles | bold italic underline strikethrough | alignleft aligncenter alignright alignjustify | bullist numlist outdent indent | link image'
    },
    // 插件配置
    plugins: {
      type: [String, Array],
      default: () => [
        'advlist', 'anchor', 'autolink', 'charmap', 'code', 'fullscreen', 
        'help', 'image', 'insertdatetime', 'link', 'lists', 'media', 
        'preview', 'searchreplace', 'table', 'visualblocks', 'wordcount'
      ]
    },
    // 编辑器ID
    editorId: {
      type: String,
      default: () => `tinymce-editor-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`
    },
    // 许可证密钥
    licenseKey: {
      type: String,
      default: 'gpl'
    },
    // 语言设置
    language: {
      type: String,
      default: 'zh_CN'
    },
    // 皮肤配置
    skin: {
      type: String,
      default: 'oxide'
    },
    // 内容CSS
    contentCss: {
      type: String,
      default: 'default'
    },
    // 根元素可编辑状态
    editableRoot: {
      type: Boolean,
      default: true
    }
  },
   emits: ['update:modelValue', 'init', 'change', 'blur', 'focus'],
   computed: {
     mergedInitOptions() {
       const defaultOptions = {
         language: this.language,
         plugins: this.plugins,
         toolbar: this.toolbar,
         height: this.height,
         menubar: this.menubar,
         skin: this.skin,
         content_css: this.contentCss,
         branding: false,
         promotion: false,
         // 设置根元素可编辑状态
         editable_root: this.editableRoot,
         content_style: `
           body { 
             font-family: -apple-system, BlinkMacSystemFont, Segoe UI, Roboto, sans-serif; 
             font-size: 14px; 
             line-height: 1.6;
             margin: 8px;
           }
           img { max-width: 100%; height: auto; }
           table { width: 100%; border-collapse: collapse; }
           table, th, td { border: 1px solid #ccc; }
           th, td { padding: 8px; text-align: left; }
           h1, h2, h3, h4, h5, h6 { margin-top: 1em; margin-bottom: 0.5em; }
           p { margin-bottom: 1em; }
         `,
         init_instance_callback: (editor) => {
           this.$emit('init', editor)
         },
         setup: (editor) => {
           editor.on('change keyup', () => {
             this.$emit('change', editor.getContent())
           })
           
           editor.on('blur', () => {
             this.$emit('blur', editor)
           })
           
           editor.on('focus', () => {
             this.$emit('focus', editor)
           })
         }
       }
 
       // 深度合并
       const merged = this.deepMerge(defaultOptions, this.initOptions)
 
       // 确保 plugins 是字符串
       if (Array.isArray(merged.plugins)) {
         merged.plugins = merged.plugins.join(' ')
       }
 
       return merged
     }
   },
   methods: {
     handleInput(value) {
       this.$emit('update:modelValue', value)
     },
     
     deepMerge(target, source) {
       const result = { ...target }
       
       for (const key in source) {
         if (source[key] instanceof Object && key in target) {
           result[key] = this.deepMerge(target[key], source[key])
         } else {
           result[key] = source[key]
         }
       }
       
       return result
     }
   }
 }
 </script>

<style scoped>
.aa-tinymce-editor {
  width: 100%;
  position: relative;
}

/* 确保编辑器在容器内正确显示 */
.aa-tinymce-editor :deep(.tox-tinymce) {
  border-radius: 4px;
  border: 1px solid #dcdfe6;
}

.aa-tinymce-editor :deep(.tox-tinymce:hover) {
  border-color: #c0c4cc;
}

.aa-tinymce-editor :deep(.tox-tinymce:focus-within) {
  border-color: #409eff;
  outline: none;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}
</style>