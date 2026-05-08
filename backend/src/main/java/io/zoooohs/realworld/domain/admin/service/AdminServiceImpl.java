package io.zoooohs.realworld.domain.admin.service;

import io.zoooohs.realworld.domain.admin.dto.AdminDto;
import io.zoooohs.realworld.domain.article.entity.ArticleEntity;
import io.zoooohs.realworld.domain.article.entity.ArticleTagRelationEntity;
import io.zoooohs.realworld.domain.article.repository.ArticleRepository;
import io.zoooohs.realworld.domain.article.repository.CommentRepository;
import io.zoooohs.realworld.domain.article.repository.FavoriteRepository;
import io.zoooohs.realworld.domain.profile.repository.FollowRepository;
import io.zoooohs.realworld.domain.user.entity.UserEntity;
import io.zoooohs.realworld.domain.user.repository.UserRepository;
import io.zoooohs.realworld.exception.AppException;
import io.zoooohs.realworld.exception.ErrorMessages;
import io.zoooohs.realworld.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {
    private final UserRepository userRepository;
    private final ArticleRepository articleRepository;
    private final CommentRepository commentRepository;
    private final FavoriteRepository favoriteRepository;
    private final FollowRepository followRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    private static final Pattern NON_LATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("[\\s]");

    private static final String[] FIRST_NAMES = {"小明", "小红", "小刚", "小美", "小华", "小丽", "小强", "小芳", "小军", "小燕", "小龙", "小凤", "小虎", "小娟", "小虎", "小玲", "小伟", "小娜", "小敏", "小磊"};
    private static final String[] LAST_NAMES = {"张", "李", "王", "刘", "陈", "杨", "黄", "赵", "周", "吴", "徐", "孙", "马", "朱", "胡", "郭", "何", "高", "林", "罗"};
    private static final String[] TAGS = {"JavaScript", "Java", "Python", "React", "Vue", "Angular", "Spring", "Node.js", "TypeScript", "CSS", "HTML", "数据库", "API", "Web", "移动开发", "DevOps", "测试", "设计", "教程", "入门"};
    private static final String[] TITLE_PREFIXES = {"如何", "理解", "终极指南", "精通", "入门", "高级", "最佳实践", "学习", "构建", "探索"};
    private static final String[] TITLE_TOPICS = {"Web开发", "编程", "软件设计", "代码质量", "架构", "测试", "性能", "安全", "用户体验", "数据科学"};

    private final Random random = new Random();
    private int slugCounter = 0;

    @Override
    @Transactional
    public AdminDto.BatchCreateResponse batchCreate(AdminDto.BatchCreateRequest request) {
        int userCount = request.getUserCount() != null ? request.getUserCount() : 5;
        int articlesPerUser = request.getArticlesPerUser() != null ? request.getArticlesPerUser() : 3;
        int tagsPerArticle = request.getTagsPerArticle() != null ? request.getTagsPerArticle() : 2;

        List<AdminDto.UserInfo> createdUsers = new ArrayList<>();
        List<UserEntity> usersToSave = new ArrayList<>();
        List<ArticleEntity> articlesToSave = new ArrayList<>();

        // 第一步：创建所有用户（不保存）
        Map<String, UserEntity> userMap = new HashMap<>();
        Map<String, String> userPasswords = new HashMap<>();
        
        for (int i = 0; i < userCount; i++) {
            String username = generateUsername();
            String email = username.toLowerCase() + "@example.com";
            String password = "password123";

            UserEntity user = UserEntity.builder()
                    .username(username)
                    .email(email)
                    .password(passwordEncoder.encode(password))
                    .bio(generateBio(username))
                    .image(generateAvatarUrl())
                    .build();

            usersToSave.add(user);
            userMap.put(username, user);
            userPasswords.put(username, password);
        }

        // 批量保存用户
        List<UserEntity> savedUsers = userRepository.saveAll(usersToSave);
        
        // 第二步：为每个用户创建文章（不保存）
        for (UserEntity user : savedUsers) {
            for (int j = 0; j < articlesPerUser; j++) {
                ArticleEntity article = createArticleForUser(user, tagsPerArticle);
                articlesToSave.add(article);
            }
        }

        // 批量保存文章
        articleRepository.saveAll(articlesToSave);

        // 第三步：构建响应
        for (UserEntity user : savedUsers) {
            String token = jwtUtils.generateToken(user.getUsername(), user.getId());
            int articleCount = articlesPerUser;

            createdUsers.add(AdminDto.UserInfo.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .password(userPasswords.get(user.getUsername()))
                    .token(token)
                    .articleCount(articleCount)
                    .build());
        }

        return AdminDto.BatchCreateResponse.builder()
                .createdUsers(userCount)
                .createdArticles(userCount * articlesPerUser)
                .users(createdUsers)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDto.UserListResponse getAllUsers() {
        List<UserEntity> users = userRepository.findAllByOrderByCreatedAtDesc();
        List<AdminDto.UserInfo> userInfos = users.stream().map(user -> {
            String token = jwtUtils.generateToken(user.getUsername(), user.getId());
            int articleCount = articleRepository.countByAuthorId(user.getId());
            return AdminDto.UserInfo.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .password("password123")
                    .token(token)
                    .articleCount(articleCount)
                    .build();
        }).collect(Collectors.toList());

        return AdminDto.UserListResponse.builder()
                .users(userInfos)
                .total(userInfos.size())
                .build();
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.USER_NOT_FOUND, "not found"));
        
        // 先删除所有相关数据
        // 删除关注关系
        followRepository.deleteByFollowerId(userId);
        followRepository.deleteByFolloweeId(userId);
        
        // 删除收藏
        favoriteRepository.deleteByUserId(userId);
        
        // 删除评论
        commentRepository.deleteByAuthorId(userId);
        
        // 删除文章（会级联删除文章的标签、评论、收藏）
        articleRepository.deleteByAuthorId(userId);
        
        // 最后删除用户
        userRepository.delete(user);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDto.UserInfo loginAsUser(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.USER_NOT_FOUND, "not found"));
        String token = jwtUtils.generateToken(user.getUsername(), user.getId());
        int articleCount = articleRepository.countByAuthorId(user.getId());

        return AdminDto.UserInfo.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .password("password123")
                .token(token)
                .articleCount(articleCount)
                .build();
    }

    private String generateUsername() {
        String lastName = LAST_NAMES[random.nextInt(LAST_NAMES.length)];
        String firstName = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
        int number = random.nextInt(10000);
        return lastName + firstName + number;
    }

    private String generateBio(String username) {
        return "大家好，我是" + username + "！热爱编程，喜欢分享技术文章。";
    }

    private String generateAvatarUrl() {
        return "https://api.dicebear.com/7.x/avataaars/svg?seed=" + UUID.randomUUID().toString();
    }

    private ArticleEntity createArticleForUser(UserEntity author, int tagsPerArticle) {
        String title = generateTitle();
        String description = generateDescription();
        String body = generateBody();
        String slug = generateSlug(title);
        List<String> tagList = generateTags(tagsPerArticle);

        ArticleEntity article = ArticleEntity.builder()
                .slug(slug)
                .title(title)
                .description(description)
                .body(body)
                .author(author)
                .build();

        for (String tag : tagList) {
            ArticleTagRelationEntity tagEntity = ArticleTagRelationEntity.builder()
                    .tag(tag)
                    .build();
            article.addTag(tagEntity);
        }

        return article;
    }

    private String generateTitle() {
        String prefix = TITLE_PREFIXES[random.nextInt(TITLE_PREFIXES.length)];
        String topic = TITLE_TOPICS[random.nextInt(TITLE_TOPICS.length)];
        return prefix + topic;
    }

    private String generateDescription() {
        String[] descriptions = {
                "一份全面的指南，帮助您快速入门。",
                "学习基础知识和最佳实践。",
                "探索高级概念和技术。",
                "关于这个话题你需要知道的一切。",
                "实用示例和实际应用。"
        };
        return descriptions[random.nextInt(descriptions.length)];
    }

    private String generateBody() {
        String[] paragraphs = {
                "在这篇文章中，我们将探索每个开发者都应该知道的关键概念和技术。无论你是初学者还是经验丰富的专业人士，这里都有适合你的内容。",
                "让我们从基础开始。理解这些基础知识将为以后的高级主题打下坚实的基础。",
                "既然我们已经掌握了基础，让我们深入探讨一些更高级的概念。这些是真正让你脱颖而出的技术。",
                "练习是掌握任何技能的关键。尝试在你自己的项目中实施这些概念，以巩固你的理解。",
                "总之，我们在这篇文章中涵盖了很多内容。继续学习和实验，你将作为开发者继续成长。"
        };

        int paragraphCount = 2 + random.nextInt(3);
        StringBuilder body = new StringBuilder();
        for (int i = 0; i < paragraphCount; i++) {
            body.append(paragraphs[random.nextInt(paragraphs.length)]).append("\n\n");
        }
        return body.toString().trim();
    }

    private List<String> generateTags(int count) {
        List<String> tags = new ArrayList<>(Arrays.asList(TAGS));
        Collections.shuffle(tags);
        return tags.subList(0, Math.min(count, tags.size()));
    }

    private String generateSlug(String title) {
        String nowhitespace = WHITESPACE.matcher(title).replaceAll("-");
        String normalized = Normalizer.normalize(nowhitespace, Normalizer.Form.NFD);
        String slug = NON_LATIN.matcher(normalized).replaceAll("");
        slug = slug.toLowerCase(Locale.ENGLISH);
        
        // 使用计数器避免数据库查询，大幅提升性能
        slugCounter++;
        return slug + "-" + slugCounter + "-" + System.currentTimeMillis();
    }
}
