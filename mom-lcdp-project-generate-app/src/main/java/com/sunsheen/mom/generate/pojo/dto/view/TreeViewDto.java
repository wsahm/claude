package com.sunsheen.mom.generate.pojo.dto.view;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TreeViewDto extends ViewBaseDto {

    private String code;

    private String name;

    private List<TreeViewDto> children;
    
    private TreeViewDto parent;
    
    public void setParent(TreeViewDto parent) {
    	this.parent = parent;
    	if (parent != null) {
    		if (parent.children == null) {
        		parent.children = new ArrayList<>();
        	}
        	parent.children.add(this);
    	}
    }
}
