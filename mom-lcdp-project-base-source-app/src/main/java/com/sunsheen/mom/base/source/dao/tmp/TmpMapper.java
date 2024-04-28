/**
 *
 */
package com.sunsheen.mom.base.source.dao.tmp;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.sunsheen.mom.base.source.pojo.tmp.MomBrTbTmp;

/**
 * @author zhengfan
 * @date 2024年4月9日
 */
public interface TmpMapper {
 
	int addTmps(@Param("tmps") List<MomBrTbTmp> tmps);
	
	@Select("select id, path from mom_br_tb_tmp where id = #{id}")
	MomBrTbTmp selecTbTmpById(@Param("id") String id);
	
	@Delete("delete from mom_br_tb_tmp where id = #{id}")
	int delTmp(@Param("id") String id);
	
	int delTmps(@Param("ids") List<String> ids);
}
