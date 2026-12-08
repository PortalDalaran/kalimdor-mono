package io.github.portaldalaran.kalimdor.framework.web.encrypt.core.filter;

import io.github.portaldalaran.kalimdor.framework.crypt.CryptEnums;
import io.github.portaldalaran.kalimdor.framework.crypt.constant.ErrorCodeCryptConstants;
import io.github.portaldalaran.kalimdor.framework.crypt.exception.CryptException;
import io.github.portaldalaran.kalimdor.framework.crypt.sm.SM2Coder;
import io.github.portaldalaran.kalimdor.framework.crypt.sm.SM4Coder;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.AESCoder;
import io.github.portaldalaran.kalimdor.framework.crypt.utils.RSACoder;
import io.github.portaldalaran.kalimdor.framework.web.encrypt.config.ApiEncryptProperties;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.crypto.engines.SM2Engine;
import org.bouncycastle.util.encoders.Base64;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

import static io.github.portaldalaran.kalimdor.framework.crypt.sm.SM4Coder.resolveSm4Iv;

/**
 * 加密响应 {@link HttpServletResponseWrapper} 实现类
 * <p>
 * 先缓存业务响应内容，再在过滤器尾部统一决定是否加密输出。
 *
 * @author 芋道源码
 */
@Slf4j
public class ApiEncryptResponseWrapper extends HttpServletResponseWrapper {

    /**
     * 响应体缓存。
     */
    private final ByteArrayOutputStream byteArrayOutputStream;

    /**
     * 写入缓存的输出流。
     */
    private final ServletOutputStream servletOutputStream;

    /**
     * 写入缓存的字符输出器。
     */
    private final PrintWriter printWriter;

    public ApiEncryptResponseWrapper(HttpServletResponse response) {
        super(response);
        this.byteArrayOutputStream = new ByteArrayOutputStream();
        this.servletOutputStream = this.getOutputStream();
        this.printWriter = new PrintWriter(new OutputStreamWriter(byteArrayOutputStream, StandardCharsets.UTF_8));
    }

    /**
     * 加密缓存中的响应体并写回真实响应。
     */
    public void encrypt(ApiEncryptProperties apiEncryptProperties) throws IOException {
        HttpServletResponse response = (HttpServletResponse) this.getResponse();
        byte[] body = extractBody(response);
        String algorithm = apiEncryptProperties.getAlgorithm();
        if (log.isDebugEnabled()) {
            log.debug("开始加密响应体: algorithm={}, bodyLength={}, contentType={}",
                    algorithm, body.length, response.getContentType());
        }
        byte[] encryptedBody = encryptBody(body, apiEncryptProperties);
        String base64Body = Base64.toBase64String(encryptedBody);
        response.getWriter().write(base64Body);
        response.getWriter().flush();
        if (log.isDebugEnabled()) {
            log.debug("响应体加密完成: algorithm={}, encryptedLength={}", algorithm, base64Body.length());
        }

        // 添加加密标识头，便于前端判断响应是否需要解密。
        this.addHeader(apiEncryptProperties.getHeader(), "true");
        // 允许前端读取自定义响应头。
        this.addHeader("Access-Control-Expose-Headers", apiEncryptProperties.getHeader());
    }

    /**
     * 保持原始响应内容直接输出。
     */
    public void writeOriginalBody() throws IOException {
        HttpServletResponse response = (HttpServletResponse) this.getResponse();
        byte[] body = extractBody(response);
        log.debug("响应无需加密，直接回写原始内容: bodyLength={}, contentType={}", body.length, response.getContentType());
        response.getOutputStream().write(body);
        response.getOutputStream().flush();
    }

    /**
     * 提取当前缓存的响应体，并清空底层响应缓冲区。
     */
    private byte[] extractBody(HttpServletResponse response) throws IOException {
        this.flushBuffer();
        response.resetBuffer();
        return byteArrayOutputStream.toByteArray();
    }

    /**
     * 按配置算法执行响应加密。
     */
    private byte[] encryptBody(byte[] body, ApiEncryptProperties apiEncryptProperties) {
        String algorithm = apiEncryptProperties.getAlgorithm();
        switch (CryptEnums.getByDesc(algorithm)) {
            case AES:
                try {
                    return AESCoder.encrypt(new String(body, StandardCharsets.UTF_8), apiEncryptProperties.getResponseKey())
                            .getBytes(StandardCharsets.UTF_8);
                } catch (Exception e) {
                    log.error("AES加密出错", e);
                    throw new CryptException(ErrorCodeCryptConstants.AES_ENCRYPT_ERROR);
                }
            case SM4:
                try {
                    return SM4Coder.encrypt(body,
                            Base64.decode(apiEncryptProperties.getSm4Key()),
                            apiEncryptProperties.getSm4Mode(),
                            resolveSm4Iv(apiEncryptProperties.getSm4Iv()));
                } catch (Exception e) {
                    log.error("SM4加密出错", e);
                    throw new CryptException(ErrorCodeCryptConstants.SM4_ENCRYPT_ERROR);
                }
            case RSA:
                try {
                    return RSACoder.encryptByPublicKey(body, apiEncryptProperties.getResponseKey())
                            .getBytes(StandardCharsets.UTF_8);
                } catch (Exception e) {
                    log.error("RSA加密出错", e);
                    throw new CryptException(ErrorCodeCryptConstants.RSA_ENCRYPT_ERROR);
                }
            case SM2:
                try {
                    return SM2Coder.encrypt(body,
                            apiEncryptProperties.getSm2PublicKeyX(),
                            apiEncryptProperties.getSm2PublicKeyY(),
                            SM2Engine.Mode.C1C2C3);
                } catch (Exception e) {
                    log.error("SM2加密出错", e);
                    throw new CryptException(ErrorCodeCryptConstants.SM2_ENCRYPT_ERROR);
                }
            default:
                throw new IllegalArgumentException("不支持的加密算法：" + algorithm);
        }
    }

    @Override
    public PrintWriter getWriter() {
        return printWriter;
    }

    @Override
    public void flushBuffer() throws IOException {
        if (servletOutputStream != null) {
            servletOutputStream.flush();
        }
        if (printWriter != null) {
            printWriter.flush();
        }
    }

    @Override
    public void reset() {
        byteArrayOutputStream.reset();
    }

    @Override
    public ServletOutputStream getOutputStream() {
        return new ServletOutputStream() {

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setWriteListener(WriteListener writeListener) {
            }

            @Override
            public void write(int b) {
                byteArrayOutputStream.write(b);
            }

            @Override
            @SuppressWarnings("NullableProblems")
            public void write(byte[] b) throws IOException {
                byteArrayOutputStream.write(b);
            }

            @Override
            @SuppressWarnings("NullableProblems")
            public void write(byte[] b, int off, int len) {
                byteArrayOutputStream.write(b, off, len);
            }

        };
    }

}
