package com.sunsheen.mom.base.source.ddd.scene.infrastructure;

import com.sunsheen.mom.base.source.ddd.scene.SceneId;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(SceneId.class)
@MappedJdbcTypes(JdbcType.VARCHAR)
public class SceneIdHandler extends BaseTypeHandler<SceneId> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, SceneId parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.id());
    }

    @Override
    public SceneId getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return new SceneId(rs.getString(columnName));
    }

    @Override
    public SceneId getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return new SceneId(rs.getString(columnIndex));
    }

    @Override
    public SceneId getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return new SceneId(cs.getString(columnIndex));
    }
}
