<template>
  <div>
    <div
      ref="context"
      class="box"
      :style="{
        height: init ? (open ? maxH : minH) : 'xvisible',
        overflow: open ? 'visible' : 'hidden',
      }"
    >
      <slot></slot>
    </div>

    <div class="bar">
      <slot name="btn"></slot>
      <el-button
        v-if="showButton"
        @click="open = !open"
        link
        text
        :size="buttonSize"
        :icon="open ? ArrowUp : ArrowDown"
      >
        {{ open ? "收起" : "展开" }}
      </el-button>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, watch, nextTick, onUnmounted } from "vue";
import { ArrowUp, ArrowDown } from '@element-plus/icons-vue';

export default {
  name: "aa-panel",

  props: {
    maxHeight: {
      type: String,
      default: "220px",
    },
    minHeight: {
      type: String,
      default: "116px",
    },
    buttonSize: {
      type: String,
      default: "small",
      validator: (value) => ['', 'default', 'small', 'large'].includes(value)
    }
  },

  setup(props) {
    const context = ref(null);
    const init = ref(false);
    const realHeight = ref(0);
    const open = ref(false);
    const maxH = ref(props.maxHeight);
    const minH = ref(props.minHeight);
    const min = ref(0);
    const resizeObserver = ref(null);
    const showButton = ref(false);

    // 更新实际高度和按钮显示状态
    const updateRealHeight = () => {
      if (context.value) {
        realHeight.value = context.value.scrollHeight;
        min.value = Number(props.minHeight.replace("px", "") || 0);
        showButton.value = min.value < realHeight.value;
        setHeight();
      }
    };

    const setHeight = () => {
      if (open.value) {
        maxH.value = realHeight.value > min.value 
          ? `${Math.min(realHeight.value, Number(props.maxHeight.replace("px", "") || 0))}px`
          : props.maxHeight;
      } else {
        if (min.value >= realHeight.value) {
          minH.value = `${realHeight.value}px`;
        }
        if (context.value) {
          context.value.scrollTop = 0;
        }
      }
    };

    onMounted(() => {
      nextTick(() => {
        updateRealHeight();
        init.value = true;
        
        // 创建ResizeObserver监听内容变化
        resizeObserver.value = new ResizeObserver(() => {
          updateRealHeight();
        });
        
        if (context.value) {
          resizeObserver.value.observe(context.value);
        }
      });
    });

    // 组件卸载时停止监听
    onUnmounted(() => {
      if (resizeObserver.value && context.value) {
        resizeObserver.value.unobserve(context.value);
      }
    });

    watch(open, () => {
      setHeight();
    });

    return {
      context,
      init,
      realHeight,
      open,
      maxH,
      minH,
      showButton,
      ArrowUp,
      ArrowDown,
    };
  },
};
</script>

<style scoped>
.bar {
  text-align: center;
  padding: 5px;
}
</style>