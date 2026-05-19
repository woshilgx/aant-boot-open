### security 说明

登录授权三件套
1. token(AbstractAuthenticationToken)
2. AbstractAuthenticationProcessingFilter(指定授权url和封装token，filter中还要设置登录成功和失败的处理类)
3. AuthenticationProvider（验证类，需要在 SecurityConfig里面配置假如都验证器的列表，里面定义了会处理哪种类型的token，并且验证用户是否合法，如果失败直接跑出异常，如果登录成功会构建一个token 并设置token的userDetail属性）
4. 登录成功和失败交给security 框架统一处理