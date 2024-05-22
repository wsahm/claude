package com.sunsheen.mom.base.source.ddd.pagelogic.infrastructure;

import com.sunsheen.mom.base.source.ddd.pagelogic.PageLogicId;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(PageLogicId.class)
@MappedJdbcTypes(JdbcType.VARCHAR)
public class PageLogicIdHandler extends BaseTypeHandler<PageLogicId> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, PageLogicId parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.id());
    }

    @Override
    public PageLogicId getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return new PageLogicId(rs.getString(columnName));
    }

    @Override
    public PageLogicId getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return new PageLogicId(rs.getString(columnIndex));
    }

    @Override
    public PageLogicId getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return new PageLogicId(cs.getString(columnIndex));
    }
}
