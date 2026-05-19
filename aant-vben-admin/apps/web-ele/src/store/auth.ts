import type { Recordable, UserInfo } from '@vben/types';

import { ref } from 'vue';
import { useRouter } from 'vue-router';

import { LOGIN_PATH } from '@vben/constants';
import { preferences } from '@vben/preferences';
import { resetAllStores, useAccessStore, useUserStore } from '@vben/stores';

import { ElNotification } from 'element-plus';
import { defineStore } from 'pinia';

import { getUserInfoApi, loginApi, logoutApi } from '#/api';
import { $t } from '#/locales';

export const useAuthStore = defineStore('auth', () => {
  const accessStore = useAccessStore();
  const userStore = useUserStore();
  const router = useRouter();

  const loginLoading = ref(false);
  /**
   * 异步处理登录操作
   * Asynchronously handle the login process
   * @param params 登录表单数据
   */
  async function authLogin(
    params: Recordable<any>,
    onSuccess?: () => Promise<void> | void,
  ) {
    // 异步处理用户登录操作并获取 accessToken
    let userInfo: null | UserInfo = null;
    try {
      loginLoading.value = true;
      const response = await loginApi(params);
      console.log(response);

	  const accessToken  = response.token;
	  const refreshToken  = response.refreshToken;
      // 如果成功获取到 accessToken
      if (accessToken) {
        // 将 accessToken 存储到 accessStore 中
        accessStore.setAccessToken(accessToken);
		accessStore.setRefreshToken(refreshToken);


        // 获取用户信息并存储到 accessStore 中
        // const [fetchUserInfoResult, accessCodes] = await Promise.all([
        //   fetchUserInfo(),
        //   getAccessCodesApi(),
        // ]);
		const fetchUserInfoResult = await fetchUserInfo();

        // ========== 检查密码过期标记（方案 C） ==========
        if (fetchUserInfoResult?.passwordExpired) {
          // 密码已过期，设置标记，但不清除 Token
          console.warn('用户密码已过期，需要修改密码');
          accessStore.setLoginExpired(true);

          // 设置用户信息（允许用户修改密码）
          userStore.setUserInfo(fetchUserInfoResult);

          return {
            userInfo: fetchUserInfoResult,
            passwordExpired: true
          };
        }

        // userInfo = fetchUserInfoResult?.user;
		// console.log(userInfo);

        userStore.setUserInfo(fetchUserInfoResult);
        console.log("userStore");
		const userInfo = userStore.userInfo;
		console.log(userInfo)

        if (accessStore.loginExpired) {
          accessStore.setLoginExpired(false);
        } else {
          onSuccess
            ? await onSuccess?.()
            : await router.push(
                userInfo?.homePath || preferences.app.defaultHomePath,
              );
        }

        if (userInfo?.nickName) {
          ElNotification({
            message: `${$t('authentication.loginSuccessDesc')}:${userInfo?.nickName}`,
            title: $t('authentication.loginSuccess'),
            type: 'success',
          });
        }
      }
    } finally {
      loginLoading.value = false;
    }

    return {
      userInfo,
    };
  }

  async function logout(redirect: boolean = true) {
    try {
      await logoutApi();
    } catch {
      // 不做任何处理
    }
    resetAllStores();
    accessStore.setLoginExpired(false);

    // 回登录页带上当前路由地址
    await router.replace({
      path: LOGIN_PATH,
      query: redirect
        ? {
            redirect: encodeURIComponent(router.currentRoute.value.fullPath),
          }
        : {},
    });
  }

  async function fetchUserInfo() {
    let userInfo: null ;
    userInfo = await getUserInfoApi();
    userStore.setUserInfo(userInfo);
	
	accessStore.setAccsessRoleKeys(userInfo?.roles);
	accessStore.setAccessCodes(userInfo?.permissions);
    return userInfo;
  }

  function $reset() {
    loginLoading.value = false;
  }

  return {
    $reset,
    authLogin,
    fetchUserInfo,
    loginLoading,
    logout,
  };
});
