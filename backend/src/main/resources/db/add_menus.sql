USE qiyeoa;

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `path`, `component`, `icon`, `menu_type`, `permission`, `sort`, `status`) VALUES
(30, '知识库', 0, '/knowledge', '', 'Reading', 1, '', 8, 1);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `path`, `component`, `icon`, `menu_type`, `permission`, `sort`, `status`) VALUES
(31, '知识文章', 30, '/knowledge/index', 'knowledge/index', 'Document', 1, 'knowledge:article:list', 1, 1),
(32, '常见问题', 30, '/knowledge/faq', 'knowledge/faq', 'QuestionFilled', 1, 'knowledge:faq:list', 2, 1);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `path`, `component`, `icon`, `menu_type`, `permission`, `sort`, `status`) VALUES
(33, '文档管理', 0, '/document', '', 'FolderOpened', 1, '', 9, 1);

INSERT INTO `sys_menu` (`id`, `menu_name`, `parent_id`, `path`, `component`, `icon`, `menu_type`, `permission`, `sort`, `status`) VALUES
(34, '文档列表', 33, '/document/index', 'document/index', 'List', 1, 'document:list', 1, 1),
(35, '共享文档', 33, '/document/share', 'document/share', 'Share', 1, 'document:share:list', 2, 1);

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, 30), (1, 31), (1, 32), (1, 33), (1, 34), (1, 35),
(2, 30), (2, 31), (2, 32), (2, 33), (2, 34), (2, 35),
(3, 30), (3, 31), (3, 32), (3, 33), (3, 34);
