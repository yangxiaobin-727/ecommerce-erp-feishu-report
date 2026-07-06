package com.demo.ecommerce.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AiAskVO {
    private String intent;
    private String answer;
    private List<?> relatedData;
}
