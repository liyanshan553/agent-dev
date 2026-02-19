package cn.bugstack.ai.infrastructure.dao;

import cn.bugstack.ai.infrastructure.dao.po.StudentHealthRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 学生心理咨询记录表 DAO
 *
 * @author bugstack虫洞栈
 */
@Mapper
public interface IStudentHealthRecordDao {

    int insert(StudentHealthRecord record);

    int updateById(StudentHealthRecord record);

    int updateByRecordId(StudentHealthRecord record);

    StudentHealthRecord queryById(Long id);

    StudentHealthRecord queryByRecordId(String recordId);

    List<StudentHealthRecord> queryByStudentId(String studentId);

    List<StudentHealthRecord> queryByRiskLevel(String riskLevel);

    List<StudentHealthRecord> queryHighRiskUnnotified();

    List<StudentHealthRecord> queryUnexportedRecords();

    List<StudentHealthRecord> queryAll();

    int deleteById(Long id);

    int deleteByRecordId(String recordId);

}
