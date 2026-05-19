import { baseRequestClient, requestClient } from '#/api/request';

export namespace AuthApi {
  /** 登录接口参数 */
  export interface LoginParams {
    password?: string;
    username?: string;
	phone?: string,
	loginType: 'PASSWORD' | 'SMS' // 扩展为联合类型
	rememberMe: boolean
	validCode: string
	code: string // 验证码
	uuid: string // 密匙
  }

  /** 登录接口返回值 */
  export interface LoginResult {
    accessToken: string;
	expirationTime: number;
	refreshToken: string;
	timeOut: number;
  }

  export interface RefreshTokenResult {
    data: string;
    status: number;
  }
  
   /** 公钥接口返回值 */
  export interface PublicKeyResult {
      data?: string;
      openEncrytion: boolean;
      openValidCode: boolean;
  }
}

/**
 * 登录
 */
export async function loginApi(data: AuthApi.LoginParams) {
  return requestClient.post<AuthApi.LoginResult>('/login', data);
}

/**
 * 刷新accessToken
 */
export async function refreshTokenApi() {
  return baseRequestClient.post<AuthApi.RefreshTokenResult>('/auth/refresh', {
    withCredentials: true,
  });
}

/**
 * 退出登录
 */
export async function logoutApi() {
  return requestClient.post('/logout', {
    withCredentials: true,
  });
}

/**
 * 获取用户权限码
 */
export async function getAccessCodesApi() {
  return requestClient.get<string[]>('/auth/codes');
}

/**
 * 获取验证码
 */
export async function getCaptchaImage() {
  return baseRequestClient.get('/captchaImage');
}

/**
 * 获取RSA公钥
 */
export async function getPublicKeyApi() {
  return baseRequestClient.get<AuthApi.PublicKeyResult>('/getPublicKey');
}
