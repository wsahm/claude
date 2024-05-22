package com.sunsheen.mom.base.source.ddd.sceneunit.infrastructure;

import com.sunsheen.mom.base.source.ddd.sceneunit.SceneUnitId;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(SceneUnitId.class)
@MappedJdbcTypes(JdbcType.VARCHAR)
public class SceneUnitIdHandler extends BaseTypeHandler<SceneUnitId> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, SceneUnitId parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.id());
    }

    @Override
    public SceneUnitId getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return new SceneUnitId(rs.getString(columnName));
    }

    @Override
    public SceneUnitId getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return new SceneUnitId(rs.getString(columnIndex));
    }

    @Override
    public SceneUnitId getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return new SceneUnitId(cs.getString(columnIndex));
    }
}
