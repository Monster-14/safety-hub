-- 给已经建好的表补上字段和表注释。新库执行带注释的 V1 后再执行本脚本，结果相同。

ALTER TABLE users COMMENT = '账号';
ALTER TABLE users
    MODIFY id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户主键',
    MODIFY username VARCHAR(64) NOT NULL COMMENT '登录名，唯一',
    MODIFY password_hash VARCHAR(100) NOT NULL COMMENT '密码哈希，不明文保存',
    MODIFY display_name VARCHAR(64) NOT NULL COMMENT '显示名称',
    MODIFY role VARCHAR(16) NOT NULL COMMENT '角色：MEMBER 成员，ADMIN 管理员',
    MODIFY enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用：1 启用，0 停用',
    MODIFY token_version INT NOT NULL DEFAULT 0 COMMENT '登录令牌版本。退出、改密码、停用或变更角色时加一，旧令牌失效',
    MODIFY email VARCHAR(128) NULL COMMENT '邮箱',
    MODIFY bio VARCHAR(500) NULL COMMENT '个人简介',
    MODIFY created_at DATETIME(3) NOT NULL COMMENT '创建时间',
    MODIFY updated_at DATETIME(3) NOT NULL COMMENT '最近修改时间';

ALTER TABLE file_assets COMMENT = '上传文件本体';
ALTER TABLE file_assets
    MODIFY id BIGINT NOT NULL AUTO_INCREMENT COMMENT '文件主键',
    MODIFY storage_key CHAR(36) NOT NULL COMMENT '磁盘上的存储名，使用 UUID，避免暴露原始路径',
    MODIFY original_name VARCHAR(255) NOT NULL COMMENT '上传时的原始文件名',
    MODIFY content_type VARCHAR(127) NOT NULL COMMENT '文件的内容类型',
    MODIFY extension VARCHAR(16) NOT NULL COMMENT '允许的扩展名',
    MODIFY size_bytes BIGINT NOT NULL COMMENT '文件大小，单位字节',
    MODIFY checksum_sha256 CHAR(64) NOT NULL COMMENT '文件内容的 SHA-256',
    MODIFY uploader_id BIGINT NOT NULL COMMENT '上传人，对应 users.id',
    MODIFY created_at DATETIME(3) NOT NULL COMMENT '上传时间';

ALTER TABLE file_links COMMENT = '文件与文章、资源或成员的关联';
ALTER TABLE file_links
    MODIFY id BIGINT NOT NULL AUTO_INCREMENT COMMENT '关联主键',
    MODIFY file_id BIGINT NOT NULL COMMENT '文件，对应 file_assets.id',
    MODIFY owner_type VARCHAR(32) NOT NULL COMMENT '归属类型：POST_REVISION 文章版本，RESOURCE_REVISION 资源版本，TEAM_MEMBER 成员照片',
    MODIFY owner_id BIGINT NOT NULL COMMENT '归属对象的主键',
    MODIFY purpose VARCHAR(16) NOT NULL COMMENT '用途：COVER 封面，ATTACHMENT 附件，INLINE 正文图片，DOWNLOAD 下载文件，PHOTO 成员照片',
    MODIFY created_at DATETIME(3) NOT NULL COMMENT '关联时间';

ALTER TABLE categories COMMENT = '文章分类';
ALTER TABLE categories
    MODIFY id BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类主键',
    MODIFY name VARCHAR(64) NOT NULL COMMENT '分类名称，唯一',
    MODIFY sort_order INT NOT NULL DEFAULT 0 COMMENT '显示顺序，小的在前';

ALTER TABLE tags COMMENT = '文章标签';
ALTER TABLE tags
    MODIFY id BIGINT NOT NULL AUTO_INCREMENT COMMENT '标签主键',
    MODIFY name VARCHAR(64) NOT NULL COMMENT '标签名称，唯一';

ALTER TABLE research_directions COMMENT = '研究方向';
ALTER TABLE research_directions
    MODIFY id BIGINT NOT NULL AUTO_INCREMENT COMMENT '研究方向主键',
    MODIFY code VARCHAR(32) NOT NULL COMMENT '方向编码，用于网址，唯一',
    MODIFY name VARCHAR(64) NOT NULL COMMENT '方向名称',
    MODIFY summary VARCHAR(500) NOT NULL COMMENT '简短介绍',
    MODIFY description TEXT NOT NULL COMMENT '详细介绍',
    MODIFY sort_order INT NOT NULL DEFAULT 0 COMMENT '显示顺序，小的在前',
    MODIFY published TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否在公开网站显示：1 显示，0 隐藏';

ALTER TABLE research_projects COMMENT = '研究方向下的课题';
ALTER TABLE research_projects
    MODIFY id BIGINT NOT NULL AUTO_INCREMENT COMMENT '课题主键',
    MODIFY direction_id BIGINT NOT NULL COMMENT '所属研究方向，对应 research_directions.id',
    MODIFY title VARCHAR(200) NOT NULL COMMENT '课题标题',
    MODIFY summary VARCHAR(500) NULL COMMENT '课题摘要',
    MODIFY sort_order INT NOT NULL DEFAULT 0 COMMENT '同一方向内的显示顺序',
    MODIFY published TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否在公开网站显示：1 显示，0 隐藏';

ALTER TABLE team_members COMMENT = '课题组公开成员';
ALTER TABLE team_members
    MODIFY id BIGINT NOT NULL AUTO_INCREMENT COMMENT '成员主键',
    MODIFY name VARCHAR(64) NOT NULL COMMENT '姓名',
    MODIFY title VARCHAR(64) NULL COMMENT '职称或身份',
    MODIFY organization VARCHAR(128) NULL COMMENT '单位',
    MODIFY group_type VARCHAR(16) NOT NULL COMMENT '分组：ADVISOR 导师，CURRENT 在读，ALUMNI 毕业',
    MODIFY bio TEXT NULL COMMENT '简介',
    MODIFY research_interests VARCHAR(500) NULL COMMENT '研究兴趣',
    MODIFY email VARCHAR(128) NULL COMMENT '邮箱',
    MODIFY photo_file_id BIGINT NULL COMMENT '照片文件，对应 file_assets.id',
    MODIFY sort_order INT NOT NULL DEFAULT 0 COMMENT '显示顺序，小的在前',
    MODIFY published TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否在公开网站显示：1 显示，0 隐藏';

ALTER TABLE publications COMMENT = '论文与成果';
ALTER TABLE publications
    MODIFY id BIGINT NOT NULL AUTO_INCREMENT COMMENT '论文或成果主键',
    MODIFY title VARCHAR(300) NOT NULL COMMENT '标题',
    MODIFY authors VARCHAR(500) NOT NULL COMMENT '作者',
    MODIFY pub_year INT NOT NULL COMMENT '发表年份',
    MODIFY pub_type VARCHAR(32) NOT NULL COMMENT '类型，例如 PAPER',
    MODIFY venue VARCHAR(200) NULL COMMENT '刊物或会议',
    MODIFY url VARCHAR(500) NULL COMMENT '外部链接',
    MODIFY summary VARCHAR(500) NULL COMMENT '摘要',
    MODIFY direction_id BIGINT NULL COMMENT '关联研究方向，对应 research_directions.id',
    MODIFY featured TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否在首页推荐：1 推荐，0 不推荐',
    MODIFY published TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否在公开网站显示：1 显示，0 隐藏';

ALTER TABLE posts COMMENT = '文章。正文放在版本表，避免未审核的修改覆盖已发布内容';
ALTER TABLE posts
    MODIFY id BIGINT NOT NULL AUTO_INCREMENT COMMENT '文章主键',
    MODIFY author_id BIGINT NOT NULL COMMENT '作者，对应 users.id',
    MODIFY current_revision_id BIGINT NULL COMMENT '当前正在编辑的版本，对应 post_revisions.id',
    MODIFY published_revision_id BIGINT NULL COMMENT '已审核通过并对外展示的版本，对应 post_revisions.id',
    MODIFY published TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否上架：1 上架，0 下架。下架不删除已通过的版本',
    MODIFY published_at DATETIME(3) NULL COMMENT '最近一次上架时间',
    MODIFY created_at DATETIME(3) NOT NULL COMMENT '创建时间',
    MODIFY updated_at DATETIME(3) NOT NULL COMMENT '最近修改时间';

ALTER TABLE post_revisions COMMENT = '文章的一次编辑版本';
ALTER TABLE post_revisions
    MODIFY id BIGINT NOT NULL AUTO_INCREMENT COMMENT '文章版本主键',
    MODIFY post_id BIGINT NOT NULL COMMENT '所属文章，对应 posts.id',
    MODIFY title VARCHAR(200) NOT NULL COMMENT '标题',
    MODIFY summary VARCHAR(500) NOT NULL COMMENT '摘要',
    MODIFY content_md MEDIUMTEXT NOT NULL COMMENT 'Markdown 正文',
    MODIFY category_id BIGINT NULL COMMENT '分类，对应 categories.id',
    MODIFY visibility VARCHAR(16) NOT NULL COMMENT '可见范围：PUBLIC 公开，GROUP 登录后可见',
    MODIFY status VARCHAR(16) NOT NULL COMMENT '审核状态：DRAFT 草稿，PENDING 待审核，APPROVED 已通过，REJECTED 已退回，SUPERSEDED 已被新版本取代',
    MODIFY review_note VARCHAR(500) NULL COMMENT '退回原因或审核说明',
    MODIFY reviewer_id BIGINT NULL COMMENT '审核人，对应 users.id',
    MODIFY created_at DATETIME(3) NOT NULL COMMENT '该版本的创建时间',
    MODIFY reviewed_at DATETIME(3) NULL COMMENT '审核时间';

ALTER TABLE post_revision_tags COMMENT = '文章版本与标签的对应关系';
ALTER TABLE post_revision_tags
    MODIFY revision_id BIGINT NOT NULL COMMENT '文章版本，对应 post_revisions.id',
    MODIFY tag_id BIGINT NOT NULL COMMENT '标签，对应 tags.id';

ALTER TABLE resources COMMENT = '科研资源。说明和文件放在版本表';
ALTER TABLE resources
    MODIFY id BIGINT NOT NULL AUTO_INCREMENT COMMENT '资源主键',
    MODIFY author_id BIGINT NOT NULL COMMENT '提交人，对应 users.id',
    MODIFY current_revision_id BIGINT NULL COMMENT '当前正在编辑的版本，对应 resource_revisions.id',
    MODIFY published_revision_id BIGINT NULL COMMENT '已审核通过并对外展示的版本，对应 resource_revisions.id',
    MODIFY published TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否上架：1 上架，0 下架',
    MODIFY published_at DATETIME(3) NULL COMMENT '最近一次上架时间',
    MODIFY created_at DATETIME(3) NOT NULL COMMENT '创建时间',
    MODIFY updated_at DATETIME(3) NOT NULL COMMENT '最近修改时间';

ALTER TABLE resource_revisions COMMENT = '资源的一次编辑版本';
ALTER TABLE resource_revisions
    MODIFY id BIGINT NOT NULL AUTO_INCREMENT COMMENT '资源版本主键',
    MODIFY resource_id BIGINT NOT NULL COMMENT '所属资源，对应 resources.id',
    MODIFY name VARCHAR(200) NOT NULL COMMENT '资源名称',
    MODIFY summary VARCHAR(500) NOT NULL COMMENT '简介',
    MODIFY category VARCHAR(32) NOT NULL COMMENT '分类：SOFTWARE 软件，TUTORIAL 教程，PAPER_TEMPLATE 论文模板，DRAWING_TEMPLATE 绘图模板，SCRIPT 脚本，DATASET 数据集',
    MODIFY version_label VARCHAR(64) NULL COMMENT '版本号或版本说明',
    MODIFY platform VARCHAR(64) NULL COMMENT '适用平台',
    MODIFY source_note VARCHAR(500) NULL COMMENT '来源说明。商业软件应指向官方或学校渠道',
    MODIFY description_md MEDIUMTEXT NOT NULL COMMENT 'Markdown 使用说明',
    MODIFY external_url VARCHAR(500) NULL COMMENT '外部下载或介绍链接',
    MODIFY visibility VARCHAR(16) NOT NULL COMMENT '可见范围：PUBLIC 公开，GROUP 登录后可见',
    MODIFY status VARCHAR(16) NOT NULL COMMENT '审核状态：DRAFT 草稿，PENDING 待审核，APPROVED 已通过，REJECTED 已退回，SUPERSEDED 已被新版本取代',
    MODIFY review_note VARCHAR(500) NULL COMMENT '退回原因或审核说明',
    MODIFY reviewer_id BIGINT NULL COMMENT '审核人，对应 users.id',
    MODIFY created_at DATETIME(3) NOT NULL COMMENT '该版本的创建时间',
    MODIFY reviewed_at DATETIME(3) NULL COMMENT '审核时间';

ALTER TABLE home_settings COMMENT = '首页文案';
ALTER TABLE home_settings
    MODIFY id TINYINT NOT NULL COMMENT '固定为 1，全站只有一行首页文案',
    MODIFY intro VARCHAR(1000) NOT NULL COMMENT '首页介绍',
    MODIFY footer_note VARCHAR(200) NOT NULL COMMENT '页脚文字',
    MODIFY updated_at DATETIME(3) NOT NULL COMMENT '最近修改时间';

ALTER TABLE home_features COMMENT = '首页推荐内容';
ALTER TABLE home_features
    MODIFY id BIGINT NOT NULL AUTO_INCREMENT COMMENT '推荐项主键',
    MODIFY kind VARCHAR(16) NOT NULL COMMENT '推荐类型，目前为 POST 文章',
    MODIFY ref_id BIGINT NOT NULL COMMENT '被推荐对象的主键，文章时对应 posts.id',
    MODIFY sort_order INT NOT NULL DEFAULT 0 COMMENT '首页展示顺序，小的在前';

ALTER TABLE audit_logs COMMENT = '审核、发布和成员管理的操作记录';
ALTER TABLE audit_logs
    MODIFY id BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志主键',
    MODIFY actor_id BIGINT NULL COMMENT '操作人，对应 users.id。系统操作可为空',
    MODIFY action VARCHAR(64) NOT NULL COMMENT '动作，例如通过审核、下架、保存首页',
    MODIFY target_type VARCHAR(32) NOT NULL COMMENT '操作对象类型，例如 POST、RESOURCE、USER',
    MODIFY target_id BIGINT NULL COMMENT '操作对象主键',
    MODIFY detail VARCHAR(500) NULL COMMENT '补充说明，例如退回原因',
    MODIFY created_at DATETIME(3) NOT NULL COMMENT '操作时间';
