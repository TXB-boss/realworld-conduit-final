package io.zoooohs.realworld.domain.tag.service;

import io.zoooohs.realworld.domain.article.repository.ArticleTagRelationRepository;
import io.zoooohs.realworld.domain.tag.dto.TagDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {
    private final ArticleTagRelationRepository tagRepository;

    @Override
    @Transactional(readOnly = true)
    public TagDto.Response getTags() {
        List<String> tags = tagRepository.findAllTags();
        return TagDto.Response.builder()
                .tags(tags)
                .build();
    }
}
