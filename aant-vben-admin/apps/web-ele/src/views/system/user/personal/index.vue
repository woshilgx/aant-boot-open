<template>
    <div class="app-container">
      <el-row :gutter="20">
        <el-col :span="8" :xs="24">
          <el-card class="box-card user-info-card">
            <template #header>
              <div class="clearfix">
                <span>个人信息</span>
              </div>
            </template>
            <div>
              <div class="text-center">
                <user-avatar :user="user" @updateSuccess="getUser"/>
              </div>
              <ul class="info-list">
                <li class="info-item">
                  <span class="info-label">用户账号</span>
                  <span class="info-value">{{ user.userName }}</span>
                </li>
				<li class="info-item">
				  <span class="info-label">昵称</span>
				  <span class="info-value">{{ user.nickName }}</span>
				</li>
                <li class="info-item">
                  <span class="info-label">手机号码</span>
                  <span class="info-value">{{ user.phonenumber }}</span>
                </li>
                <li class="info-item">
                  <span class="info-label">用户邮箱</span>
                  <span class="info-value">{{ user.email }}</span>
                </li>
                <li class="info-item">
                  <span class="info-label">所属部门/岗位</span>
                  <span class="info-value" v-if="user.dept">{{ user.dept.deptName }} / {{ postGroup }}</span>
                </li>
                <li class="info-item">
                  <span class="info-label">所属角色</span>
                  <span class="info-value">{{ roleGroup }}</span>
                </li>
                <li class="info-item">
                  <span class="info-label">创建日期</span>
                  <span class="info-value">{{ user.createTime }}</span>
                </li>
              </ul>
            </div>
          </el-card>
        </el-col>
        <el-col :span="16" :xs="24">
          <el-card class="basic-info-card">
            <template #header>
              <div class="clearfix">
                <span>基本资料</span>
              </div>
            </template>
            <el-tabs v-model="activeTab">
              <el-tab-pane label="基本资料" name="userinfo">
                <user-info :user="user" @updateSuccess="getUser" />
              </el-tab-pane>
              <el-tab-pane label="修改密码" name="resetPwd">
                <reset-pwd :user="user" />
              </el-tab-pane>
            </el-tabs>
          </el-card>
        </el-col>
      </el-row>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import UserAvatar from "./userAvatar.vue"
import UserInfo from "./userInfo.vue"
import ResetPwd from "./resetPwd.vue"
import { getUserProfile } from "#/api/system/user"

const user = ref({})
const roleGroup = ref('')
const postGroup = ref('')
const activeTab = ref("userinfo")

onMounted(() => {
  getUser()
})

const getUser = () => {
  getUserProfile().then(response => {
    user.value = response.data
    roleGroup.value = response.roleGroup
    postGroup.value = response.postGroup
  })
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.user-info-card,
.basic-info-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  min-height: 600px; /* 默认最小高度 */
  height: auto;
}

.user-info-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.user-info-card :deep(.el-card__header) {
  background: linear-gradient(135deg, #409eff, #337ecc);
  color: white;
  font-weight: 600;
  font-size: 16px;
  padding: 16px 20px;
  border-bottom: none;
}

.basic-info-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.basic-info-card :deep(.el-card__header) {
  color: #303133;
  font-weight: 600;
  font-size: 16px;
  padding: 16px 20px;
  border-bottom: 1px solid #e6ebf5;
}

.text-center {
  text-align: center;
  padding: 20px 0;
}

.info-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 10px;
  border-bottom: 1px solid #eaeef2;
  transition: background-color 0.2s;
}

.info-item:hover {
  background-color: #f5f7fa;
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  display: flex;
  align-items: center;
  color: #606266;
/*  font-weight: 500; */
}

.info-label .svg-icon {
  margin-right: 8px;
  color: #409eff;
  font-size: 16px;
}

.info-value {
  color: #303133;
  font-weight: 500;
}

:deep(.el-tabs__header) {
  margin: 0 0 20px;
}

:deep(.el-tabs__item) {
  font-weight: 500;
}

:deep(.el-tabs__active-bar) {
  background-color: #409eff;
}

:deep(.el-tabs__item.is-active) {
  color: #409eff;
}

:deep(.el-tabs__item:hover) {
  color: #409eff;
}

@media (max-width: 768px) {
  .el-col-xs-24 {
    margin-bottom: 20px;
  }
  
    .user-info-card,
    .basic-info-card {
      min-height: auto;
    }
}
</style>
