package io.github.portaldalaran.kalimdor.framework.orm.mybatis.typehandler.base;

import com.fasterxml.jackson.core.type.TypeReference;
import io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils;
import io.github.portaldalaran.kalimdor.framework.core.pojo.KeyValue;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandler;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * List<KeyValue<String, Object>> 的类型转换器实现类，对应数据库的 varchar 类型
 *
 * @author aohee@163.com
 */
public class KeyValueTypeHandler implements TypeHandler<List<KeyValue<String, Object>>> {
    @Override
    public void setParameter(PreparedStatement ps, int i, List<KeyValue<String, Object>> parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, JsonUtils.toJsonString(parameter));
    }

    @Override
    public List<KeyValue<String, Object>> getResult(ResultSet rs, String columnName) throws SQLException {
        String value = rs.getString(columnName);
        return getResult(value);
    }

    @Override
    public List<KeyValue<String, Object>> getResult(ResultSet rs, int columnIndex) throws SQLException {
        String value = rs.getString(columnIndex);
        return getResult(value);
    }

    @Override
    public List<KeyValue<String, Object>> getResult(CallableStatement cs, int columnIndex) throws SQLException {
        String value = cs.getString(columnIndex);
        return getResult(value);
    }

    private List<KeyValue<String, Object>> getResult(String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        return JsonUtils.parseObject(value, new TypeReference<>() {
        });
    }
}
