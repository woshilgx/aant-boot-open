package vip.angryant.common.filter;

import org.springframework.mock.web.DelegatingServletInputStream;

import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

// 新增解密处理器
public class DecryptHttpServletRequestWrapper extends HttpServletRequestWrapper {
    private final byte[] decryptBody;

    public DecryptHttpServletRequestWrapper(HttpServletRequest request, String decryptBody) {
        super(request);
        this.decryptBody  = decryptBody.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public ServletInputStream getInputStream() {
        return new DelegatingServletInputStream(new ByteArrayInputStream(decryptBody));
    }

    @Override
    public BufferedReader getReader() {
        return new BufferedReader(new InputStreamReader(getInputStream()));
    }
}
