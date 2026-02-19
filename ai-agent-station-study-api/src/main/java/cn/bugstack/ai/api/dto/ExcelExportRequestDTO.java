package cn.bugstack.ai.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Excel导出请求DTO
 *
 * @author xiaofuge bugstack.cn @小傅哥
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ExcelExportRequestDTO {

    /** 需要导出的记录ID列表（为空则导出所有未导出记录） */
    private List<String> recordIds;

}
