/**
 *  验证工具类
 */
export class ValidateUtil {
	
  // 手机号码验证
  static validatePhone = (rule: any, value: string, callback: any) => {
    if (!value) {
      callback();
      return;
    }
    
    const phoneRegex = /^1[3-9]\d{9}$/;
    if (!phoneRegex.test(value)) {
      callback(new Error('请输入正确的手机号码'));
    } else {
      callback();
    }
  };

  // 密码复杂度验证
  static validatePassword = (rule: any, value: string, callback: any) => {
    if (!value) {
      callback(new Error('密码不能为空'));
      return;
    }
    
    // 密码至少8位，包含数字、大写字母、小写字母、特殊字符中的3种及以上
    const hasNumber = /[0-9]/.test(value);
    const hasUpper = /[A-Z]/.test(value);
    const hasLower = /[a-z]/.test(value);
    const hasSpecial = /[^A-Za-z0-9]/.test(value);
    
    const typeCount = [hasNumber, hasUpper, hasLower, hasSpecial].filter(Boolean).length;
    
    if (value.length < 8) {
      callback(new Error('密码长度不能少于8位'));
    } else if (typeCount < 3) {
      callback(new Error('密码必须包含数字、大写字母、小写字母、特殊字符中的3种及以上'));
    } else {
      callback();
    }
  };

  // 确认密码验证
  static validateConfirmPassword = (getCompareValue: () => string, errorMsg: string = '两次输入密码不一致') => {
    return (rule: any, value: string, callback: any) => {
      if (!value) {
        callback(new Error('请确认密码'));
      } else if (value !== getCompareValue()) {
        callback(new Error(errorMsg));
      } else {
        callback();
      }
    };
  };

  // 邮箱验证
  static validateEmail = (rule: any, value: string, callback: any) => {
    if (!value) {
      callback();
      return;
    }
    
    const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
    if (!emailRegex.test(value)) {
      callback(new Error('请输入正确的邮箱地址'));
    } else {
      callback();
    }
  };
}