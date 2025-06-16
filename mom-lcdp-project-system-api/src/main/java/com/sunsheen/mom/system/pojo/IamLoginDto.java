/**
 *
 */
package com.sunsheen.mom.system.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ws
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IamLoginDto {
	private String token;
	
	private String refreshToken;

}
