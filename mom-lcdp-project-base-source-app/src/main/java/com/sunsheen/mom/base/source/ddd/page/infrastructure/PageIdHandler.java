package com.sunsheen.mom.base.source.ddd.page.infrastructure;

import com.sunsheen.mom.base.source.ddd.page.PageId;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(PageId.class)
@MappedJdbcTypes(JdbcType.VARCHAR)
public class PageIdHandler extends BaseTypeHandler<PageId> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, PageId parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.id());
    }

    @Override
    public PageId getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return new PageId(rs.getString(columnName));
    }

    @Override
    public PageId getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return new PageId(rs.getString(columnIndex));
    }

    @Override
    public PageId getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return new PageId(cs.getString(columnIndex));
    }
}
