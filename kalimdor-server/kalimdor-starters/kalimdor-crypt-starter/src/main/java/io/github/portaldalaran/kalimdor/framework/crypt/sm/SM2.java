package io.github.portaldalaran.kalimdor.framework.crypt.sm;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.crypto.AsymmetricCipherKeyPair;
import org.bouncycastle.crypto.generators.ECKeyPairGenerator;
import org.bouncycastle.crypto.params.ECDomainParameters;
import org.bouncycastle.crypto.params.ECKeyGenerationParameters;
import org.bouncycastle.crypto.params.ECPrivateKeyParameters;
import org.bouncycastle.crypto.params.ECPublicKeyParameters;
import org.bouncycastle.math.ec.ECCurve;
import org.bouncycastle.math.ec.ECPoint;

import java.math.BigInteger;
import java.security.SecureRandom;

/**
 * 国密2加密算法
 *
 * @author aohee@163.com
 * @apiNote 国密2加密算法
 */
@Slf4j
@Data
public class SM2 {
    /**
     * 素数
     */
    private static final BigInteger ECC_P = new BigInteger(
            "FFFFFFFE" + "FFFFFFFF" + "FFFFFFFF" + "FFFFFFFF" + "FFFFFFFF" + "00000000" + "FFFFFFFF" + "FFFFFFFF",
            16);
    /**
     * 第一系数
     */
    private static final BigInteger ECC_A = new BigInteger(
            "FFFFFFFE" + "FFFFFFFF" + "FFFFFFFF" + "FFFFFFFF" + "FFFFFFFF" + "00000000" + "FFFFFFFF" + "FFFFFFFC",
            16);

    /**
     * 第二系数
     */
    private static final BigInteger ECC_B = new BigInteger(
            "28E9FA9E" + "9D9F5E34" + "4D5A9E4B" + "CF6509A7" + "F39789F5" + "15AB8F92" + "DDBCBD41" + "4D940E93",
            16);
    /**
     * 生产者顺序系数
     */
    public static final BigInteger ECC_N = new BigInteger(
            "FFFFFFFE" + "FFFFFFFF" + "FFFFFFFF" + "FFFFFFFF" + "7203DF6B" + "21C6052B" + "53BBF409" + "39D54123",
            16);
    /**
     * 曲线X系数
     */
    private static final BigInteger ECC_GX = new BigInteger(
            "32C4AE2C" + "1F198119" + "5F990446" + "6A39C994" + "8FE30BBF" + "F2660BE1" + "715A4589" + "334C74C7", 16);
    /**
     * 曲线Y系数
     */
    private static final BigInteger ECC_GY = new BigInteger(
            "BC3736A2" + "F4F6779C" + "59BDCEE3" + "6B692153" + "D0A9877C" + "C62A4740" + "02DF32E5" + "2139F0A0", 16);

    private ECDomainParameters ecc_bc_spec;

    private SecureRandom random = new SecureRandom();
    private ECCurve.Fp ecc_curve;
    private ECPoint ecc_point_g;

    public static SM2 Instance() {
        return new SM2();
    }

    public SM2() {
        this.ecc_curve = new ECCurve.Fp(ECC_P, ECC_A, ECC_B, null, null);
        this.ecc_point_g = this.ecc_curve.createPoint(ECC_GX, ECC_GY);
        this.ecc_bc_spec = new ECDomainParameters(this.ecc_curve, this.ecc_point_g, ECC_N);

    }

    //生成随机秘钥对
    public SM2KeyPair generateKeyPair() {
        ECKeyGenerationParameters keyGenerationParams = new ECKeyGenerationParameters(ecc_bc_spec,
                random);
        ECKeyPairGenerator keyGen = new ECKeyPairGenerator();
        keyGen.init(keyGenerationParams);
        AsymmetricCipherKeyPair keyPair = keyGen.generateKeyPair();
        ECPublicKeyParameters ecPublicKey = (ECPublicKeyParameters) keyPair.getPublic();
        ECPrivateKeyParameters ecPrivateKey = (ECPrivateKeyParameters) keyPair.getPrivate();
        byte[] publicKeyX = ecPublicKey.getQ().getAffineXCoord().getEncoded();
        byte[] publicKeyY = ecPublicKey.getQ().getAffineYCoord().getEncoded();
        byte[] privateKey = ecPrivateKey.getD().toByteArray();

        return new SM2KeyPair(publicKeyX, publicKeyY, privateKey);
    }

    /**
     * 构建公钥参数
     *
     * @param sm2KeyPair
     * @return
     */
    public ECPublicKeyParameters buildECPublicKeyParameters(SM2KeyPair sm2KeyPair) {
        return buildECPublicKeyParameters(sm2KeyPair.getPublicKeyX(), sm2KeyPair.getPublicKeyY());
    }

    /**
     * 构建公钥参数
     *
     * @param publicKeyX
     * @param publicKeyY
     * @return
     */
    public ECPublicKeyParameters buildECPublicKeyParameters(byte[] publicKeyX, byte[] publicKeyY) {
        ECPoint pointQ = ecc_curve.createPoint(new BigInteger(1, publicKeyX), new BigInteger(1, publicKeyY));
        return new ECPublicKeyParameters(pointQ, ecc_bc_spec);
    }

    /**
     * 构建私钥参数
     *
     * @param privateKey
     * @return
     */
    public ECPrivateKeyParameters buildECPrivateKeyParameters(byte[] privateKey) {
        BigInteger d = new BigInteger(1, privateKey);
        return new ECPrivateKeyParameters(d, ecc_bc_spec);
    }
}
