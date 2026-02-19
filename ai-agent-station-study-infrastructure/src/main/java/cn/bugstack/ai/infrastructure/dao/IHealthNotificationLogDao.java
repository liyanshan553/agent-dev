package cn.bugstack.ai.infrastructure.dao;

import cn.bugstack.ai.infrastructure.dao.po.HealthNotificationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 健康预警通知日志表 DAO
 *
 * @author bugstack虫洞栈
 */
@Mapper
public interface IHealthNotificationLogDao {

    int insert(HealthNotificationLog log);

    int updateSendStatus(@Param("notificationId") String notificationId,
                         @Param("sendStatus") String sendStatus,
                         @Param("errorMessage") String errorMessage);

    HealthNotificationLog queryByNotificationId(String notificationId);

    List<HealthNotificationLog> queryByRecordId(String recordId);

    List<HealthNotificationLog> queryByStudentId(String studentId);

    List<HealthNotificationLog> queryBySendStatus(String sendStatus);

    List<HealthNotificationLog> queryFailedNotifications();

    List<HealthNotificationLog> queryAll();

}
