package com.sunsheen.mom.task.dao;

import com.sunsheen.mom.task.pojo.entity.MessageInfo;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MessageMapper {
    @Insert("INSERT INTO portal_message_info (message_id, receiver_account, message_content, is_read, create_time) VALUES (#{messageId}, #{receiverAccount}, #{messageContent}, #{isRead}, #{createTime})")
    void insertMessage(MessageInfo messageInfo);

    @Select("SELECT * FROM portal_message_info WHERE receiver_account = #{receiverAccount} AND is_read = #{isRead} ORDER BY create_time DESC")
    List<MessageInfo> findByReceiverAndRead(@Param("receiverAccount") String receiverAccount, @Param("isRead") int isRead);

    @Select("SELECT * FROM portal_message_info WHERE receiver_account = #{receiverAccount} ORDER BY create_time DESC")
    List<MessageInfo> findAllByReceiver(@Param("receiverAccount") String receiverAccount);

    @Select("SELECT * FROM portal_message_info WHERE message_id = #{messageId}")
    MessageInfo findByMessageId(@Param("messageId") String messageId);

    @Update("UPDATE portal_message_info SET is_read = #{isRead} WHERE message_id = #{messageId}")
    void updateMessageRead(@Param("messageId") String messageId, @Param("isRead") int isRead);

    @Update("UPDATE portal_message_info SET is_read = #{isRead} WHERE receiver_account = #{receiverAccount}")
    void updateAllMessageRead(@Param("receiverAccount") String receiverAccount, @Param("isRead") int isRead);
}
