package com.mimile.mall.common.api;

import lombok.Data;

@Data
public class GameDrawResultDTO {
    private Boolean isWin;
    private Integer prizeType;
    private String prizeName;
    private String prizeValue;
    private String message;
}
