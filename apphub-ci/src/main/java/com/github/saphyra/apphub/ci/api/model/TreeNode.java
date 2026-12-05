package com.github.saphyra.apphub.ci.api.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class TreeNode {
    private String name;
    private List<TreeNode> children = new ArrayList<>();
}
