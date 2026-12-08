package io.github.portaldalaran.kalimdor.framework.crypt.sm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bouncycastle.util.encoders.Base64;

/**
 * 国密2密码类
 *
 * @author : wucheng
 * @date : 2020/2/16 17:07
 */
@Data
@NoArgsConstructor  //,为类提供一个无参的构造方法
@AllArgsConstructor //使用后添加一个构造函数,该构造函数含有所有已声明字段属性参数
public class SM2KeyPair {
    private byte[] publicKeyX;
    private byte[] publicKeyY;
    private byte[] privateKey;

    public SM2KeyPair(String publicKeyX, String publicKeyY, String privateKey) {
        this.publicKeyX = Base64.decode(publicKeyX);
        this.publicKeyY = Base64.decode(publicKeyY);
        this.privateKey = Base64.decode(privateKey);
    }

}
