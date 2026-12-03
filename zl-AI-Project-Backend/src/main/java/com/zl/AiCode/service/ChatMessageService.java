package com.zl.AiCode.service;

import com.mybatisflex.core.service.IService;
import com.zl.AiCode.entity.ChatMessage;
import com.zl.AiCode.entity.User;

import java.util.List;

/**
 * 对话消息 服务层。
 *
 * @author zl
 */
public interface ChatMessageService extends IService<ChatMessage> {

    /**
     * 保存一条对话消息
     *
     * @param appId       应用 id
     * @param userId      用户 id
     * @param messageType 消息类型：user / ai
     * @param content     消息内容
     */
    void saveMessage(Long appId, Long userId, String messageType, String content);

    /**
     * 查询应用的对话历史（仅创建者或管理员可查看）
     *
     * @param appId     应用 id
     * @param loginUser 当前登录用户
     * @return 按时间升序排列的消息列表
     */
    List<ChatMessage> listMessages(Long appId, User loginUser);
}
