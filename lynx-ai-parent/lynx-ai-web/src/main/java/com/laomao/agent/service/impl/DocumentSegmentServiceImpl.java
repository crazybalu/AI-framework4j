package com.laomao.agent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.laomao.agent.entity.DocumentSegment;
import com.laomao.agent.mapper.DocumentSegmentMapper;
import com.laomao.agent.service.DocumentSegmentService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 文档分片服务实现类
 */
@Service
public class DocumentSegmentServiceImpl extends ServiceImpl<DocumentSegmentMapper, DocumentSegment> implements DocumentSegmentService {

    @Override
    public List<DocumentSegment> getSegmentsByKnowledgeBaseId(Long knowledgeBaseId) {
        LambdaQueryWrapper<DocumentSegment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentSegment::getKnowledgeBaseId, knowledgeBaseId)
               .orderByAsc(DocumentSegment::getSegmentIndex);
        return this.list(wrapper);
    }

    @Override
    public boolean deleteByKnowledgeBaseId(Long knowledgeBaseId) {
        LambdaQueryWrapper<DocumentSegment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentSegment::getKnowledgeBaseId, knowledgeBaseId);
        return this.remove(wrapper);
    }
}
