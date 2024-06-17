/**
 *
 */
package com.sunsheen.mom.navigation.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengfan
 * @date 2024年4月15日
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IamLoginDto {
	private String token;
	
	private String refreshToken;

}
