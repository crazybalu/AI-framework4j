package com.laomao.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.laomao.agent.entity.Conversation;
import org.apache.ibatis.annotations.Mapper;

/**
 * 对话会话Mapper
 */
@Mapper
public interface ConversationMapper extends BaseMapper<Conversation> {
}
