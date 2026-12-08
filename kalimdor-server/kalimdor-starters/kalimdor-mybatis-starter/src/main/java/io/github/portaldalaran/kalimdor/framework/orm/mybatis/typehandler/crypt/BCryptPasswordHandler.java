package io.github.portaldalaran.kalimdor.framework.orm.mybatis.typehandler.crypt;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 使用spring security BCryptPasswordEncoder
 *
 * @author aohee@163.com
 */
@Slf4j
public class BCryptPasswordHandler extends BaseTypeHandler<String> {
    private final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, String parameter, JdbcType jdbcType) throws SQLException {
        String value = String.valueOf(parameter);
        if (StringUtils.isBlank(value)) {
            ps.setString(i, "");
        } else {
            ps.setString(i, bCryptPasswordEncoder.encode(value));
        }
    }

    @Override
    public String getNullableResult(ResultSet rs, String columnName) throws SQLException {

        return rs.getString(columnName);
    }

    @Override
    public String getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return rs.getString(columnIndex);
    }

    @Override
    public String getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return cs.getString(columnIndex);
    }
}
