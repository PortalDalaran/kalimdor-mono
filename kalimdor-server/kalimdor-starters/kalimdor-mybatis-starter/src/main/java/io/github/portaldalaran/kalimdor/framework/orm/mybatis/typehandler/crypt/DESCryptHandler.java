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
 * DES
 *
 * @author aohee@163.com
 */
@Slf4j
@Component
public class DESCryptHandler extends BaseTypeHandler<String> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, String parameter, JdbcType jdbcType) throws SQLException {
        String value = String.valueOf(parameter);
        if (StringUtils.isBlank(value)) {
            ps.setString(i, "");
        } else {
            ps.setString(i, CryptHelper.encryptByDES(value));
        }
    }


    @Override
    public String getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String result = rs.getString(columnName);
        if (StringUtils.isBlank(result)) {
            return "";
        }
        return CryptHelper.decryptByDES(result);
    }

    @Override
    public String getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String result = rs.getString(columnIndex);
        if (StringUtils.isBlank(result)) {
            return result;
        }
        return CryptHelper.decryptByDES(result);
    }

    @Override
    public String getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String result = cs.getString(columnIndex);
        if (StringUtils.isBlank(result)) {
            return result;
        }
        return CryptHelper.decryptByDES(result);
    }
}
