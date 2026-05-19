import { ref, onMounted, onBeforeUnmount } from 'vue'

// 响应式 drawer 宽度管理
export const useResponsiveDrawer = (defaultWidth = '800px') => {
  const drawerWidth = ref(defaultWidth)
  
  const updateDrawerWidth = () => {
    const windowWidth = window.innerWidth
    if (windowWidth < 768) {
      drawerWidth.value = '90%'
    } else if (windowWidth < 992) {
      drawerWidth.value = '80%'
    } else {
      drawerWidth.value = defaultWidth
    }
  }
  
  onMounted(() => {
    updateDrawerWidth()
    window.addEventListener('resize', updateDrawerWidth)
  })
  
  onBeforeUnmount(() => {
    window.removeEventListener('resize', updateDrawerWidth)
  })
  
  return {
    drawerWidth,
    updateDrawerWidth
  }
}

// 响应式布局断点检测
export const useBreakpoints = () => {
  const isMobile = ref(false)
  const isTablet = ref(false)
  const isDesktop = ref(true)
  
  const updateBreakpoints = () => {
    const windowWidth = window.innerWidth
    isMobile.value = windowWidth < 768
    isTablet.value = windowWidth >= 768 && windowWidth < 992
    isDesktop.value = windowWidth >= 992
  }
  
  onMounted(() => {
    updateBreakpoints()
    window.addEventListener('resize', updateBreakpoints)
  })
  
  onBeforeUnmount(() => {
    window.removeEventListener('resize', updateBreakpoints)
  })
  
  return {
    isMobile,
    isTablet,
    isDesktop
  }
}