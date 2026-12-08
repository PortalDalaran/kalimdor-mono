package io.github.portaldalaran.kalimdor.framework.crypt.sm;

import org.bouncycastle.crypto.digests.SM3Digest;
import org.bouncycastle.util.encoders.Base64;

/**
 * SM3算法
 *
 * @author aohee@163.com
 * @apiNote SM3杂凑算法是我国自主设计的密码杂凑算法，适用于商用密码应用中的数字签名和验证消息认证码的生成与验证以及随机数的生成，
 * 可满足多种密码应用的安全需求。为了保证杂凑算法的安全性，其产生的杂凑值的长度不应太短，
 * 例如MD5输出128比特杂凑值，输出长度太短，影响其安全性SHA-1算法的输出长度为160比特，
 * SM3算法的输出长度为256比特，因此SM3算法的安全性要高于MD5算法和SHA-1算法。
 */
public class SM3Utils {

    public static byte[] digest(byte[] input) {
        SM3Digest sm3Digest = new SM3Digest();
        sm3Digest.update(input, 0, input.length);
        byte[] ret = new byte[sm3Digest.getDigestSize()];
        sm3Digest.doFinal(ret, 0);
        return ret;
    }

    /**
     * @param input 文本
     * @return Base64 encode byte
     */
    public static String sm3(String input) {
        return new String(Base64.encode(digest(input.getBytes())));
    }

}
