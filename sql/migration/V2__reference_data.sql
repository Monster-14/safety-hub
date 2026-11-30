-- 已确认的研究方向与项目名称，来自提供的导师资料。不填写未提供的姓名、论文或统计。
INSERT INTO research_directions (code, name, summary, description, sort_order, published) VALUES
('management', '安全管理', '关注企业安全生产管理与区域风险评估，探索安全管理水平提升的方法。', '关注企业安全生产管理水平提升与工业园区区域安全风险评估。项目列表不表示当前在研状态。', 1, 1),
('people', '人员安全', '关注大客流与火灾情境中的人员应激反应，从人的行为理解安全问题。', '关注大客流与火灾情境中的应激反应，连接人员行为与安全研究。项目列表不表示当前在研状态。', 2, 1),
('transit', '城市轨道交通安全', '聚焦地下轨道交通水灾风险与乘客安全，连接风险评估和防控研究。', '围绕城市地下轨道交通水灾风险脆弱性评估与防控技术开展研究，同时关注地铁乘客应激问题。项目列表不表示当前在研状态。', 3, 1),
('construction', '建筑安全', '围绕建筑施工安全管理，探索 VR 技术在安全管理体系中的应用。', '围绕建筑施工安全管理，探索 VR 技术支持下的安全管理体系构建。项目列表不表示当前在研状态。', 4, 1);

INSERT INTO research_projects (direction_id, title, sort_order, published)
SELECT id, '企业安全生产管理水平提升研究', 1, 1 FROM research_directions WHERE code = 'management';
INSERT INTO research_projects (direction_id, title, sort_order, published)
SELECT id, '工业园区区域安全风险评估与节能评估研究', 2, 1 FROM research_directions WHERE code = 'management';
INSERT INTO research_projects (direction_id, title, sort_order, published)
SELECT id, '常规大客流下地铁乘客应激反应规律解析', 1, 1 FROM research_directions WHERE code = 'people';
INSERT INTO research_projects (direction_id, title, sort_order, published)
SELECT id, '人因工程技术工作坊-火灾应激反应', 2, 1 FROM research_directions WHERE code = 'people';
INSERT INTO research_projects (direction_id, title, sort_order, published)
SELECT id, '城市地下轨道交通水灾风险脆弱性评估及防控技术研究', 1, 1 FROM research_directions WHERE code = 'transit';
INSERT INTO research_projects (direction_id, title, sort_order, published)
SELECT id, '常规大客流下地铁乘客应激反应规律解析', 2, 1 FROM research_directions WHERE code = 'transit';
INSERT INTO research_projects (direction_id, title, sort_order, published)
SELECT id, '基于VR技术的建筑施工安全管理体系构建', 1, 1 FROM research_directions WHERE code = 'construction';

INSERT INTO categories (name, sort_order) VALUES
('文献阅读', 1),
('论文写作', 2),
('科研绘图', 3),
('编程实践', 4),
('实验与仿真', 5),
('组会笔记', 6);

INSERT INTO home_settings (id, intro, footer_note, updated_at) VALUES
(1, '聚焦安全管理、人员安全、城市轨道交通安全与建筑安全。以真实问题推动研究，以经验分享连接彼此，让安全知识走进实践。', '安全科学研究与知识共享', CURRENT_TIMESTAMP(3));
