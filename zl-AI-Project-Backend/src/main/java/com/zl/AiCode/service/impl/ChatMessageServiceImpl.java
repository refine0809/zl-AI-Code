package com.zl.AiCode.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.zl.AiCode.constant.UserConstant;
import com.zl.AiCode.entity.App;
import com.zl.AiCode.entity.ChatMessage;
import com.zl.AiCode.entity.User;
import com.zl.AiCode.exception.ErrorCode;
import com.zl.AiCode.exception.ThrowUtils;
import com.zl.AiCode.mapper.AppMapper;
import com.zl.AiCode.mapper.ChatMessageMapper;
import com.zl.AiCode.service.ChatMessageService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 对话消息 服务层实现。
 *
 * @author zl
 */
@Service
public class ChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage>
        implements ChatMessageService {

    public static final String MESSAGE_TYPE_USER = "user";

    public static final String MESSAGE_TYPE_AI = "ai";

    @Resource
    private AppMapper appMapper;

    @Override
    public void saveMessage(Long appId, Long userId, String messageType, String content) {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setAppId(appId);
        chatMessage.setUserId(userId);
        chatMessage.setMessageType(messageType);
        chatMessage.setContent(content);
        this.save(chatMessage);
    }

    @Override
    public List<ChatMessage> listMessages(Long appId, User loginUser) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用 ID 无效");
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR);
        App app = appMapper.selectOneById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR, "应用不存在");
        // 仅创建者或管理员可查看对话历史
        boolean isOwner = app.getUserId().equals(loginUser.getId());
        boolean isAdmin = UserConstant.ADMIN_ROLE.equals(loginUser.getUserRole());
        if (!isOwner && !isAdmin) {
            return new ArrayList<>();
        }
        QueryWrapper queryWrapper = QueryWrapper.create()
                .where(ChatMessage::getAppId).eq(appId)
                .orderBy(ChatMessage::getId, true);
        return this.list(queryWrapper);
    }
}
