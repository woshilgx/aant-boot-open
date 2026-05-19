import JSEncrypt from 'jsencrypt'

// 密钥对生成 http://web.chacuo.net/netrsakeypair
const publicKey = `MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBANL378k3RiZHWx5AfJqdH9xRNBmD9wGD
2iRe41HdTNF8RUhNnHit5NpMNtGL0NPTSSpPjjI1kJfVorRvaQerUgkCAwEAAQ==`

const privateKey = `MIIBUwIBADANBgkqhkiG9w0BAQEFAASCAT0wggE5AgEAAkEA0vfvyTdGJkdbHkB8
mp0f3FE0GYP3AYPaJF7jUd1M0XxFSE2ceK3k2kw20YvQ09NJKk+OMjWQl9WitG9p
B6tSCQIDAQABAkA2SimBrWC2/wvauBuYqjCFwLvYiRYqZKThUS3MZlebXJiLB+Ue
/gUifAAKIg1avttUZsHBHrop4qfJCwAI0+YRAiEA+W3NK/RaXtnRqmoUUkb59zsZ
UBLpvZgQPfj1MhyHDz0CIQDYhsAhPJ3mgS64NbUZmGWuuNKp5coY2GIj/zYDMJp6
vQIgUueLFXv/eZ1ekgz2Oi67MNCk5jeTF2BurZqNLR3MSmUCIFT3Q6uHMtsB9Eha
4u7hS31tj1UWE+D+ADzp59MGnoftAiBeHT7gDMuqeJHPL4b+kC+gzV4FGTfhR9q3
tTbklZkD2A==`

// 创建加密器实例
const createEncryptor = () => {
  return new JSEncrypt()
}

// 加密函数
export const encrypt = (txt, key = publicKey) => {
  try {
    const encryptor = createEncryptor()
    encryptor.setPublicKey(key)
    return encryptor.encrypt(txt)
  } catch (error) {
    console.error('加密失败:', error)
    throw new Error(`加密失败: ${error.message}`)
  }
}

// 解密函数
export const decrypt = (txt) => {
  try {
    const encryptor = createEncryptor()
    encryptor.setPrivateKey(privateKey)
    return encryptor.decrypt(txt)
  } catch (error) {
    console.error('解密失败:', error)
    throw new Error(`解密失败: ${error.message}`)
  }
}

// 批量加密
export const encryptBatch = (dataArray, key = publicKey) => {
  return dataArray.map(item => ({
    original: item,
    encrypted: encrypt(item, key)
  }))
}

// 验证加密结果
export const verifyEncryption = (original, encrypted) => {
  try {
    const decrypted = decrypt(encrypted)
    return decrypted === original
  } catch {
    return false
  }
}

// 默认导出
export default {
  encrypt,
  decrypt,
  encryptBatch,
  verifyEncryption
}