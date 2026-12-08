package io.github.portaldalaran.kalimdor.framework.orm.mybatis.typehandler.crypt;

import io.github.portaldalaran.kalimdor.framework.crypt.CryptHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.springframework.stereotype.Component;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * AES
 *
 * @author aohee@163.com
 */
@Slf4j
@Component
public class AESCryptHandler extends BaseTypeHandler<String> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, String parameter, JdbcType jdbcType) throws SQLException {
        if (StringUtils.isBlank(parameter)) {
            ps.setString(i, "");
        } else {
            ps.setString(i, CryptHelper.encryptByAES(parameter));
        }
    }

    @Override
    public String getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return decrypt(rs.getString(columnName));
    }

    @Override
    public String getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return decrypt(rs.getString(columnIndex));
    }

    @Override
    public String getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return decrypt(cs.getString(columnIndex));
    }

    private String decrypt(String value) {
        if (StringUtils.isBlank(value)) {
            return value;
        }
        // 兼容历史明文：AES 密文为偶数位十六进制字符串
        if (!isAesCipherText(value)) {
            return value;
        }
        try {
            return CryptHelper.decryptByAES(value);
        } catch (Exception e) {
            log.warn("AES decrypt failed, return raw value: {}", e.getMessage());
            return value;
        }
    }

    private boolean isAesCipherText(String value) {
        if (value.length() % 2 != 0 || value.length() < 32) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'A' && c <= 'F') || (c >= 'a' && c <= 'f'))) {
                return false;
            }
        }
        return true;
    }
}
