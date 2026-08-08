package com.smartmall.operation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmall.common.api.PageResult;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.model.PageQuery;
import com.smartmall.common.service.impl.BaseServiceImpl;
import com.smartmall.common.utils.BeanCopyUtils;
import com.smartmall.operation.dto.NoticeDTO;
import com.smartmall.operation.entity.Notice;
import com.smartmall.operation.mapper.NoticeMapper;
import com.smartmall.operation.service.NoticeService;
import com.smartmall.operation.vo.NoticeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 公告服务实现
 */
@Service
@RequiredArgsConstructor
public class NoticeServiceImpl extends BaseServiceImpl<NoticeMapper, Notice> implements NoticeService {

    @Override
    public PageResult<NoticeVO> page(PageQuery query) {
        Page<Notice> result = baseMapper.selectPage(query.toPage(),
                new LambdaQueryWrapper<Notice>()
                        .orderByDesc(Notice::getCreateTime));
        List<NoticeVO> records = BeanCopyUtils.copyList(result.getRecords(), NoticeVO.class);
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public List<NoticeVO> listEnabled() {
        List<Notice> notices = baseMapper.selectList(new LambdaQueryWrapper<Notice>()
                .eq(Notice::getStatus, 1)
                .orderByDesc(Notice::getPublishTime)
                .last("LIMIT 10"));
        return BeanCopyUtils.copyList(notices, NoticeVO.class);
    }

    @Override
    public void add(NoticeDTO dto) {
        Notice notice = BeanCopyUtils.copy(dto, Notice.class);
        notice.setId(null);
        baseMapper.insert(notice);
    }

    @Override
    public void update(NoticeDTO dto) {
        AssertUtil.notNull(dto.getId(), "公告ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(dto.getId()), "公告不存在");
        Notice notice = BeanCopyUtils.copy(dto, Notice.class);
        baseMapper.updateById(notice);
    }

    @Override
    public void delete(Long id) {
        AssertUtil.notNull(id, "公告ID不能为空");
        AssertUtil.notNull(baseMapper.selectById(id), "公告不存在");
        baseMapper.deleteById(id);
    }
}
