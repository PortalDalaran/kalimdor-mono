package io.github.portaldalaran.kalimdor.framework.crypt.sm;

import org.bouncycastle.crypto.CipherParameters;
import org.bouncycastle.crypto.engines.SM2Engine;
import org.bouncycastle.crypto.params.ECPrivateKeyParameters;
import org.bouncycastle.crypto.params.ECPublicKeyParameters;
import org.bouncycastle.crypto.params.ParametersWithID;
import org.bouncycastle.crypto.params.ParametersWithRandom;
import org.bouncycastle.crypto.signers.SM2Signer;
import org.bouncycastle.util.encoders.Base64;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/**
 * 国密2加密工具方法
 *
 * @author wangxiaoli
 * @apiNote SM2为非对称加密，基于ECC。该算法已公开。由于该算法基于ECC，故其签名速度与秘钥生成速度都快于RSA。
 * ECC 256位（SM2采用的就是ECC 256位的一种）安全强度比RSA 2048位高，但运算速度快于RSA。
 */
public class SM2Coder {

    /**
     * 私钥解密
     *
     * @param input      待解密数据
     * @param privateKey 私钥(Base64 encode过的)
     * @param mode       加密方式
     * @return
     * @throws Exception
     */
    public static byte[] decrypt(byte[] input, String privateKey, SM2Engine.Mode mode) throws Exception {
        SM2Engine engine = new SM2Engine(mode);
        SM2 sm2 = SM2.Instance();
        ECPrivateKeyParameters ecPrivateKeyParameters = sm2.buildECPrivateKeyParameters(Base64.decode(privateKey));
        engine.init(false, ecPrivateKeyParameters);
        return engine.processBlock(input, 0, input.length);
    }

    /**
     * 私钥解密
     *
     * @param input 待解密数据
     * @return
     * @throws Exception
     */
    public static String decrypt(String input, String privateKey) throws Exception {
        return new String(decrypt(Base64.decode(input), privateKey, SM2Engine.Mode.C1C2C3));
    }


    /**
     * 公钥加密
     *
     * @param input      待加密数据
     * @param publicKeyX 公钥参数
     * @param publicKeyY 公钥参数
     * @param mode       加密方式
     * @return
     * @throws Exception
     */
    public static byte[] encrypt(byte[] input, String publicKeyX, String publicKeyY, SM2Engine.Mode mode) throws Exception {
        SM2Engine engine = new SM2Engine(mode);
        SM2 sm2 = SM2.Instance();
        ECPublicKeyParameters ecPublicKeyParameters = sm2.buildECPublicKeyParameters(Base64.decode(publicKeyX), Base64.decode(publicKeyY));
        ParametersWithRandom parametersWithRandom = new ParametersWithRandom(ecPublicKeyParameters, new SecureRandom());
        engine.init(true, parametersWithRandom);
        return engine.processBlock(input, 0, input.length);
    }

    /**
     * 公钥加密
     *
     * @param input      待加密数据
     * @param publicKeyX 公钥参数
     * @param publicKeyY 公钥参数
     * @return String Base64 encode过的
     * @throws Exception
     */
    public static String encrypt(String input, String publicKeyX, String publicKeyY) throws Exception {
        return Base64.toBase64String(encrypt(input.getBytes(StandardCharsets.UTF_8), publicKeyX, publicKeyY, SM2Engine.Mode.C1C2C3));

    }


    /**
     * 私钥签名
     *
     * @param input      待签名数据
     * @param privateKey 私钥数据
     * @param ID         用户标识
     * @return
     * @throws Exception
     */
    public static String sign(byte[] input, String privateKey, byte[] ID) throws Exception {
        SM2Signer signer = new SM2Signer();
        SM2 sm2 = SM2.Instance();
        ECPrivateKeyParameters ecPrivateKeyParameters = sm2.buildECPrivateKeyParameters(Base64.decode(privateKey));
        CipherParameters param;
        if (ID != null && ID.length > 0) {
            param = new ParametersWithID(ecPrivateKeyParameters, ID);
        } else {
            param = ecPrivateKeyParameters;
        }
        signer.init(true, param);
        signer.update(input, 0, input.length);
        byte[] sign = signer.generateSignature();
//        BigInteger[] bigIntegers =StandardDSAEncoding.INSTANCE.decode(SM2.ecc_n,sign);
//        byte[] signR = bigIntegers[0].toByteArray();
//        byte[] signS = bigIntegers[1].toByteArray();
        return new String(Base64.encode(sign));
    }


    /**
     * 公钥验证签名
     *
     * @param input      原始数据
     * @param signStr    签名 by Base64
     * @param publicKeyX 公钥参数
     * @param publicKeyY 公钥参数
     * @param ID         用户标识
     * @return
     */
    public static boolean verifySign(byte[] input, String signStr, String publicKeyX, String publicKeyY, byte[] ID) {
        byte[] sign = Base64.decode(signStr);

//        BigInteger signR = new BigInteger(1, sm2Sign.getSignR());
//        BigInteger signS = new BigInteger(1, sm2Sign.getSignS());
//        byte[] sign = StandardDSAEncoding.INSTANCE.encode(SM2.ecc_n, signR, signS);
        SM2 sm2 = SM2.Instance();
        ECPublicKeyParameters ecPublicKeyParameters = sm2.buildECPublicKeyParameters(Base64.decode(publicKeyX), Base64.decode(publicKeyY));

        SM2Signer signer = new SM2Signer();
        CipherParameters param;
        if (ID != null && ID.length > 0) {
            param = new ParametersWithID(ecPublicKeyParameters, ID);
        } else {
            param = ecPublicKeyParameters;
        }
        signer.init(false, param);
        signer.update(input, 0, input.length);
        return signer.verifySignature(sign);
    }

}
