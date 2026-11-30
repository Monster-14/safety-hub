-- 安全枢纽初始表。字段说明写在 COMMENT 里，方便在数据库工具中直接查看。

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户主键',
    username VARCHAR(64) NOT NULL COMMENT '登录名，唯一',
    password_hash VARCHAR(100) NOT NULL COMMENT '密码哈希，不明文保存',
    display_name VARCHAR(64) NOT NULL COMMENT '显示名称',
    role VARCHAR(16) NOT NULL COMMENT '角色：MEMBER 成员，ADMIN 管理员',
    enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用：1 启用，0 停用',
    token_version INT NOT NULL DEFAULT 0 COMMENT '登录令牌版本。退出、改密码、停用或变更角色时加一，旧令牌失效',
    email VARCHAR(128) NULL COMMENT '邮箱',
    bio VARCHAR(500) NULL COMMENT '个人简介',
    created_at DATETIME(3) NOT NULL COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL COMMENT '最近修改时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='账号';

CREATE TABLE file_assets (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '文件主键',
    storage_key CHAR(36) NOT NULL COMMENT '磁盘上的存储名，使用 UUID，避免暴露原始路径',
    original_name VARCHAR(255) NOT NULL COMMENT '上传时的原始文件名',
    content_type VARCHAR(127) NOT NULL COMMENT '文件的内容类型',
    extension VARCHAR(16) NOT NULL COMMENT '允许的扩展名',
    size_bytes BIGINT NOT NULL COMMENT '文件大小，单位字节',
    checksum_sha256 CHAR(64) NOT NULL COMMENT '文件内容的 SHA-256',
    uploader_id BIGINT NOT NULL COMMENT '上传人，对应 users.id',
    created_at DATETIME(3) NOT NULL COMMENT '上传时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_file_storage_key (storage_key),
    CONSTRAINT fk_file_uploader FOREIGN KEY (uploader_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='上传文件本体';

CREATE TABLE file_links (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '关联主键',
    file_id BIGINT NOT NULL COMMENT '文件，对应 file_assets.id',
    owner_type VARCHAR(32) NOT NULL COMMENT '归属类型：POST_REVISION 文章版本，RESOURCE_REVISION 资源版本，TEAM_MEMBER 成员照片',
    owner_id BIGINT NOT NULL COMMENT '归属对象的主键',
    purpose VARCHAR(16) NOT NULL COMMENT '用途：COVER 封面，ATTACHMENT 附件，INLINE 正文图片，DOWNLOAD 下载文件，PHOTO 成员照片',
    created_at DATETIME(3) NOT NULL COMMENT '关联时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_file_link (file_id, owner_type, owner_id, purpose),
    KEY idx_file_link_owner (owner_type, owner_id),
    CONSTRAINT fk_file_links_file FOREIGN KEY (file_id) REFERENCES file_assets (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件与文章、资源或成员的关联';

CREATE TABLE categories (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类主键',
    name VARCHAR(64) NOT NULL COMMENT '分类名称，唯一',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '显示顺序，小的在前',
    PRIMARY KEY (id),
    UNIQUE KEY uk_categories_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章分类';

CREATE TABLE tags (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '标签主键',
    name VARCHAR(64) NOT NULL COMMENT '标签名称，唯一',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tags_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章标签';

CREATE TABLE research_directions (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '研究方向主键',
    code VARCHAR(32) NOT NULL COMMENT '方向编码，用于网址，唯一',
    name VARCHAR(64) NOT NULL COMMENT '方向名称',
    summary VARCHAR(500) NOT NULL COMMENT '简短介绍',
    description TEXT NOT NULL COMMENT '详细介绍',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '显示顺序，小的在前',
    published TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否在公开网站显示：1 显示，0 隐藏',
    PRIMARY KEY (id),
    UNIQUE KEY uk_direction_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='研究方向';

CREATE TABLE research_projects (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '课题主键',
    direction_id BIGINT NOT NULL COMMENT '所属研究方向，对应 research_directions.id',
    title VARCHAR(200) NOT NULL COMMENT '课题标题',
    summary VARCHAR(500) NULL COMMENT '课题摘要',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '同一方向内的显示顺序',
    published TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否在公开网站显示：1 显示，0 隐藏',
    PRIMARY KEY (id),
    CONSTRAINT fk_project_direction FOREIGN KEY (direction_id) REFERENCES research_directions (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='研究方向下的课题';

CREATE TABLE team_members (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '成员主键',
    name VARCHAR(64) NOT NULL COMMENT '姓名',
    title VARCHAR(64) NULL COMMENT '职称或身份',
    organization VARCHAR(128) NULL COMMENT '单位',
    group_type VARCHAR(16) NOT NULL COMMENT '分组：ADVISOR 导师，CURRENT 在读，ALUMNI 毕业',
    bio TEXT NULL COMMENT '简介',
    research_interests VARCHAR(500) NULL COMMENT '研究兴趣',
    email VARCHAR(128) NULL COMMENT '邮箱',
    photo_file_id BIGINT NULL COMMENT '照片文件，对应 file_assets.id',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '显示顺序，小的在前',
    published TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否在公开网站显示：1 显示，0 隐藏',
    PRIMARY KEY (id),
    CONSTRAINT fk_member_photo FOREIGN KEY (photo_file_id) REFERENCES file_assets (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课题组公开成员';

CREATE TABLE publications (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '论文或成果主键',
    title VARCHAR(300) NOT NULL COMMENT '标题',
    authors VARCHAR(500) NOT NULL COMMENT '作者',
    pub_year INT NOT NULL COMMENT '发表年份',
    pub_type VARCHAR(32) NOT NULL COMMENT '类型，例如 PAPER',
    venue VARCHAR(200) NULL COMMENT '刊物或会议',
    url VARCHAR(500) NULL COMMENT '外部链接',
    summary VARCHAR(500) NULL COMMENT '摘要',
    direction_id BIGINT NULL COMMENT '关联研究方向，对应 research_directions.id',
    featured TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否在首页推荐：1 推荐，0 不推荐',
    published TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否在公开网站显示：1 显示，0 隐藏',
    PRIMARY KEY (id),
    KEY idx_publications_year (pub_year, pub_type),
    CONSTRAINT fk_publication_direction FOREIGN KEY (direction_id) REFERENCES research_directions (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='论文与成果';

CREATE TABLE posts (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '文章主键',
    author_id BIGINT NOT NULL COMMENT '作者，对应 users.id',
    current_revision_id BIGINT NULL COMMENT '当前正在编辑的版本，对应 post_revisions.id',
    published_revision_id BIGINT NULL COMMENT '已审核通过并对外展示的版本，对应 post_revisions.id',
    published TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否上架：1 上架，0 下架。下架不删除已通过的版本',
    published_at DATETIME(3) NULL COMMENT '最近一次上架时间',
    created_at DATETIME(3) NOT NULL COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL COMMENT '最近修改时间',
    PRIMARY KEY (id),
    KEY idx_posts_author (author_id),
    CONSTRAINT fk_posts_author FOREIGN KEY (author_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章。正文放在版本表，避免未审核的修改覆盖已发布内容';

CREATE TABLE post_revisions (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '文章版本主键',
    post_id BIGINT NOT NULL COMMENT '所属文章，对应 posts.id',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    summary VARCHAR(500) NOT NULL COMMENT '摘要',
    content_md MEDIUMTEXT NOT NULL COMMENT 'Markdown 正文',
    category_id BIGINT NULL COMMENT '分类，对应 categories.id',
    visibility VARCHAR(16) NOT NULL COMMENT '可见范围：PUBLIC 公开，GROUP 登录后可见',
    status VARCHAR(16) NOT NULL COMMENT '审核状态：DRAFT 草稿，PENDING 待审核，APPROVED 已通过，REJECTED 已退回，SUPERSEDED 已被新版本取代',
    review_note VARCHAR(500) NULL COMMENT '退回原因或审核说明',
    reviewer_id BIGINT NULL COMMENT '审核人，对应 users.id',
    created_at DATETIME(3) NOT NULL COMMENT '该版本的创建时间',
    reviewed_at DATETIME(3) NULL COMMENT '审核时间',
    PRIMARY KEY (id),
    KEY idx_post_revisions_post (post_id, status),
    CONSTRAINT fk_post_revisions_post FOREIGN KEY (post_id) REFERENCES posts (id),
    CONSTRAINT fk_post_revisions_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT fk_post_revisions_reviewer FOREIGN KEY (reviewer_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章的一次编辑版本';

ALTER TABLE posts
    ADD CONSTRAINT fk_posts_current_revision FOREIGN KEY (current_revision_id) REFERENCES post_revisions (id),
    ADD CONSTRAINT fk_posts_published_revision FOREIGN KEY (published_revision_id) REFERENCES post_revisions (id);

CREATE TABLE post_revision_tags (
    revision_id BIGINT NOT NULL COMMENT '文章版本，对应 post_revisions.id',
    tag_id BIGINT NOT NULL COMMENT '标签，对应 tags.id',
    PRIMARY KEY (revision_id, tag_id),
    CONSTRAINT fk_prt_revision FOREIGN KEY (revision_id) REFERENCES post_revisions (id),
    CONSTRAINT fk_prt_tag FOREIGN KEY (tag_id) REFERENCES tags (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章版本与标签的对应关系';

CREATE TABLE resources (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '资源主键',
    author_id BIGINT NOT NULL COMMENT '提交人，对应 users.id',
    current_revision_id BIGINT NULL COMMENT '当前正在编辑的版本，对应 resource_revisions.id',
    published_revision_id BIGINT NULL COMMENT '已审核通过并对外展示的版本，对应 resource_revisions.id',
    published TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否上架：1 上架，0 下架',
    published_at DATETIME(3) NULL COMMENT '最近一次上架时间',
    created_at DATETIME(3) NOT NULL COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL COMMENT '最近修改时间',
    PRIMARY KEY (id),
    KEY idx_resources_author (author_id),
    CONSTRAINT fk_resources_author FOREIGN KEY (author_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='科研资源。说明和文件放在版本表';

CREATE TABLE resource_revisions (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '资源版本主键',
    resource_id BIGINT NOT NULL COMMENT '所属资源，对应 resources.id',
    name VARCHAR(200) NOT NULL COMMENT '资源名称',
    summary VARCHAR(500) NOT NULL COMMENT '简介',
    category VARCHAR(32) NOT NULL COMMENT '分类：SOFTWARE 软件，TUTORIAL 教程，PAPER_TEMPLATE 论文模板，DRAWING_TEMPLATE 绘图模板，SCRIPT 脚本，DATASET 数据集',
    version_label VARCHAR(64) NULL COMMENT '版本号或版本说明',
    platform VARCHAR(64) NULL COMMENT '适用平台',
    source_note VARCHAR(500) NULL COMMENT '来源说明。商业软件应指向官方或学校渠道',
    description_md MEDIUMTEXT NOT NULL COMMENT 'Markdown 使用说明',
    external_url VARCHAR(500) NULL COMMENT '外部下载或介绍链接',
    visibility VARCHAR(16) NOT NULL COMMENT '可见范围：PUBLIC 公开，GROUP 登录后可见',
    status VARCHAR(16) NOT NULL COMMENT '审核状态：DRAFT 草稿，PENDING 待审核，APPROVED 已通过，REJECTED 已退回，SUPERSEDED 已被新版本取代',
    review_note VARCHAR(500) NULL COMMENT '退回原因或审核说明',
    reviewer_id BIGINT NULL COMMENT '审核人，对应 users.id',
    created_at DATETIME(3) NOT NULL COMMENT '该版本的创建时间',
    reviewed_at DATETIME(3) NULL COMMENT '审核时间',
    PRIMARY KEY (id),
    KEY idx_resource_revisions_resource (resource_id, status),
    CONSTRAINT fk_resource_revisions_resource FOREIGN KEY (resource_id) REFERENCES resources (id),
    CONSTRAINT fk_resource_revisions_reviewer FOREIGN KEY (reviewer_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源的一次编辑版本';

ALTER TABLE resources
    ADD CONSTRAINT fk_resources_current_revision FOREIGN KEY (current_revision_id) REFERENCES resource_revisions (id),
    ADD CONSTRAINT fk_resources_published_revision FOREIGN KEY (published_revision_id) REFERENCES resource_revisions (id);

CREATE TABLE home_settings (
    id TINYINT NOT NULL COMMENT '固定为 1，全站只有一行首页文案',
    intro VARCHAR(1000) NOT NULL COMMENT '首页介绍',
    footer_note VARCHAR(200) NOT NULL COMMENT '页脚文字',
    updated_at DATETIME(3) NOT NULL COMMENT '最近修改时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='首页文案';

CREATE TABLE home_features (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '推荐项主键',
    kind VARCHAR(16) NOT NULL COMMENT '推荐类型，目前为 POST 文章',
    ref_id BIGINT NOT NULL COMMENT '被推荐对象的主键，文章时对应 posts.id',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '首页展示顺序，小的在前',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='首页推荐内容';

CREATE TABLE audit_logs (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志主键',
    actor_id BIGINT NULL COMMENT '操作人，对应 users.id。系统操作可为空',
    action VARCHAR(64) NOT NULL COMMENT '动作，例如通过审核、下架、保存首页',
    target_type VARCHAR(32) NOT NULL COMMENT '操作对象类型，例如 POST、RESOURCE、USER',
    target_id BIGINT NULL COMMENT '操作对象主键',
    detail VARCHAR(500) NULL COMMENT '补充说明，例如退回原因',
    created_at DATETIME(3) NOT NULL COMMENT '操作时间',
    PRIMARY KEY (id),
    KEY idx_audit_created (created_at),
    CONSTRAINT fk_audit_actor FOREIGN KEY (actor_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审核、发布和成员管理的操作记录';
